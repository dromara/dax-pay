import fs from 'node:fs'
import path from 'node:path'
import { fileURLToPath } from 'node:url'
import { spawnSync } from 'node:child_process'

// 只比较 public 业务对象。按物理顺序重新编号，排除开发库删列后 pg_attribute 的空位。
export const catalogSql = `
WITH tables AS (
  SELECT oid, relname FROM pg_class
  WHERE relnamespace='public'::regnamespace AND relkind IN ('r','p')
), objects AS (
  SELECT 'table/'||relname AS name, jsonb_build_array(obj_description(oid,'pg_class')) AS def FROM tables
  UNION ALL
  SELECT 'column/'||t.relname||'/'||a.attname,
         jsonb_build_array(row_number() over (partition by t.oid order by a.attnum),
           format_type(a.atttypid,a.atttypmod), a.attnotnull, a.attidentity, a.attgenerated,
           pg_get_expr(d.adbin,d.adrelid), col_description(t.oid,a.attnum))
    FROM tables t JOIN pg_attribute a ON a.attrelid=t.oid
    LEFT JOIN pg_attrdef d ON d.adrelid=t.oid AND d.adnum=a.attnum
   WHERE a.attnum>0 AND NOT a.attisdropped
  UNION ALL
  SELECT 'constraint/'||t.relname||'/'||c.conname, jsonb_build_array(pg_get_constraintdef(c.oid),c.convalidated)
    FROM tables t JOIN pg_constraint c ON c.conrelid=t.oid
  UNION ALL
  SELECT 'index/'||t.relname||'/'||i.relname,
         jsonb_build_array(pg_get_indexdef(i.oid), x.indisvalid, x.indisready, obj_description(i.oid,'pg_class'))
    FROM tables t JOIN pg_index x ON x.indrelid=t.oid JOIN pg_class i ON i.oid=x.indexrelid
)
SELECT jsonb_object_agg(name,def) FROM objects`

function docker(args, input) {
  const wsl = process.platform === 'win32'
  const r = spawnSync(wsl ? 'wsl' : 'docker', wsl ? ['docker', ...args] : args, {
    input, encoding: 'utf8', timeout: 180000, maxBuffer: 64 * 1024 * 1024,
  })
  if (r.status !== 0) {
    // psql 的 DETAIL 和语句上下文可能含有种子数据，只报行号和 SQLSTATE。
    const location = r.stderr?.match(/psql:<stdin>:\d+:[^\n]*?\b[A-Z0-9]{5}:/)?.[0]
    throw new Error(`隔离安装失败，docker ${args[0]}，${location ?? r.error?.code ?? r.status}`)
  }
  return r.stdout.trim()
}

// 同一 varchar 常量列表在 pg_dump 还原后，可能从整组转 text[] 变为逐项转 text。
// 只归一化这一种字面量表达式，不忽略其他转换、条件或常量的变化。
function definition(name, value) {
  if (!value || !/^(index|constraint)\//.test(name)) return value
  const sql = value[0].replace(/\(ARRAY\[('[\w-]+'::character varying(?:, '[\w-]+'::character varying)*)\]\)::text\[\]/g,
    (_, list) => 'ARRAY[' + list.split(', ').map(item => '(' + item + ')::text').join(', ') + ']')
  return [sql, ...value.slice(1)]
}

export function compareCatalog(expected, actual) {
  if (!expected || !actual || !Object.keys(expected).length || !Object.keys(actual).length) throw new Error('数据库对象清单为空')
  const names = new Set([...Object.keys(expected), ...Object.keys(actual)])
  const diff = [...names].filter(k => JSON.stringify(definition(k, expected[k])) !== JSON.stringify(definition(k, actual[k])))
  if (diff.length) throw new Error(`安装结构差异 ${diff.length} 项，前 20 项为 ${diff.slice(0, 20).join(', ')}`)
  return names.size
}

export function verifyInstall(expected, tableSql, pureSql, demoSql) {
  // 不映射端口、宿主目录或外部网络。两套种子各自从空数据库安装。
  if (![tableSql, pureSql, demoSql].every(s => s?.trim())) throw new Error('安装 SQL 不能为空')
  const id = docker(['run', '--pull=never', '--rm', '--network', 'none', '-d', '-e', 'POSTGRES_HOST_AUTH_METHOD=trust', 'postgres:16'])
  if (!/^[a-f0-9]{64}$/.test(id)) throw new Error('无法确认临时 PostgreSQL 容器')
  try {
    docker(['exec', id, 'sh', '-ec', 'until pg_isready -h 127.0.0.1 -U postgres; do sleep 1; done'])
    // CLI 以仅安装 DDL 的第三个空库作基准，也可由导出流程传入开发库元数据。
    const installs = [['pure', pureSql], ['demo', demoSql]]
    if (!expected) installs.unshift(['baseline', ''])
    for (const [db, seed] of installs) {
      docker(['exec', id, 'createdb', '-U', 'postgres', db])
      const psql = ['exec', '-i', id, 'psql', '-XqAt', '-U', 'postgres', '-d', db,
        '-v', 'ON_ERROR_STOP=1', '-v', 'VERBOSITY=verbose', '-1', '-f', '-']
      docker(psql, tableSql + '\n' + seed)
      const installed = JSON.parse(docker(psql, catalogSql + ';\n'))
      if (db === 'baseline') {
        expected = installed
        continue
      }
      const seedOk = docker(psql, "SELECT EXISTS (SELECT 1 FROM iam_perm_menu) AND " +
        (db === 'pure' ? 'NOT ' : '') + "EXISTS (SELECT 1 FROM pay_trade);\n")
      if (seedOk !== 't') throw new Error(db + ' 菜单或交易种子检查失败')
      const count = compareCatalog(expected, installed)
      console.log(`[隔离安装] ${db} 通过，${count} 个结构对象与基准一致`)
    }
  } finally {
    docker(['stop', '-t', '3', id])
  }
}

if (process.argv[1] && path.resolve(process.argv[1]) === fileURLToPath(import.meta.url)) {
  const dir = process.argv[2] || path.resolve(import.meta.dirname, '..')
  const files = ['table.sql', 'data.sql', 'data-demo.sql']
  verifyInstall(null, ...files.map(name => fs.readFileSync(path.join(dir, name), 'utf8')))
}
