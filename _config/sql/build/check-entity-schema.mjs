// 对照本仓 src/main/java 与 pg_dump 导出的 public DDL，无需数据库连接或编译产物。
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const serverRoot = fileURLToPath(new URL('../../../', import.meta.url));
const sq = s => s.replace(/\s+/g, ' ').trim();
const annotationValue = a => a.match(/(?:\(\s*(?:value\s*=\s*)?|,\s*value\s*=\s*)"([^"]+)"/);

const SKIP_DIRS = new Set(['target', 'node_modules', '.git', 'build', 'dist', 'test']);
function walkJava(dir, out = []) {
  const ents = fs.readdirSync(dir, { withFileTypes: true });
  for (const e of ents) {
    const p = path.join(dir, e.name);
    if (e.isDirectory()) { if (!SKIP_DIRS.has(e.name)) walkJava(p, out); }
    else if (e.isFile() && e.name.endsWith('.java') && p.split(path.sep).join('/').includes('/src/main/java/')) out.push(p);
  }
  return out;
}

// 去注释; clean 保留字符串内容, mask 把字符串/字符字面量内容置空格(保留引号与换行)
function strip(src) {
  const clean = []; const mask = [];
  let st = 0; let i = 0; const n = src.length;
  while (i < n) {
    const c = src[i]; const d = src[i + 1];
    if (st === 0) {
      if (c === '/' && d === '/') { st = 1; clean.push('  '); mask.push('  '); i += 2; continue; }
      if (c === '/' && d === '*') { st = 2; clean.push('  '); mask.push('  '); i += 2; continue; }
      if (c === '"') st = 3; else if (c === "'") st = 4;
      clean.push(c); mask.push(c); i++; continue;
    }
    if (st === 1) { if (c === '\n') { st = 0; clean.push('\n'); mask.push('\n'); } else { clean.push(' '); mask.push(' '); } i++; continue; }
    if (st === 2) { if (c === '*' && d === '/') { st = 0; clean.push('  '); mask.push('  '); i += 2; } else { const nl = c === '\n' ? '\n' : ' '; clean.push(nl); mask.push(nl); i++; } continue; }
    if (c === '\\' && i + 1 < n) { clean.push(c, d); mask.push(' ', ' '); i += 2; continue; }
    const end = (st === 3 && c === '"') || (st === 4 && c === "'");
    clean.push(c); mask.push(end ? c : (c === '\n' ? '\n' : ' ')); i++;
    if (end) st = 0;
  }
  return { clean: clean.join(''), mask: mask.join('') };
}
function skipBalanced(s, open, close, pos) {
  let d = 0;
  for (let i = pos; i < s.length; i++) {
    if (s[i] === open) d++;
    else if (s[i] === close) { d--; if (d === 0) return i + 1; }
  }
  return s.length;
}
function splitAnnotations(seg) {
  const { mask } = strip(seg);
  const anns = []; let rest = ''; let i = 0;
  while (i < seg.length) {
    if (seg[i] === '@' && /[A-Za-z_]/.test(seg[i + 1] || '')) {
      let j = i + 1;
      while (j < seg.length && /[\w.]/.test(seg[j])) j++;
      if (mask[j] === '(') j = skipBalanced(mask, '(', ')', j);
      anns.push(sq(seg.slice(i, j)));
      i = j; continue;
    }
    rest += seg[i]; i++;
  }
  return { anns, rest: sq(rest) };
}
const MODS = '(?:(?:public|protected|private|static|final|transient|volatile|sealed|non-sealed|strictfp)\\s+)*';
const FIELD_HEAD = new RegExp(`^(${MODS})([A-Za-z_][\\w.]*(?:\\s*<.*>)?(?:\\s*\\[\\])*)\\s+(.+)$`, 's');
function classify(seg) {
  const s = splitAnnotations(seg).rest;
  if (!s || s === 'static') return 'block';
  if (/\b(?:class|interface|enum|record)\s+\w/.test(s)) return 'type';
  if (/\(/.test(s)) return 'method';
  if (/(^|[^=!<>])=(?!=)/.test(s)) return 'field-init';
  return 'other';
}
function splitTop(s, sep) {
  const parts = []; let d = 0; let cur = '';
  for (const c of s) {
    if (c === '<' || c === '(' || c === '[') d++;
    else if (c === '>' || c === ')' || c === ']') d--;
    if (c === sep && d === 0) { parts.push(cur); cur = ''; } else cur += c;
  }
  parts.push(cur);
  return parts.map((x) => x.trim()).filter(Boolean);
}
function parseField(seg) {
  const { anns, rest } = splitAnnotations(seg);
  if (!rest) return [];
  let d = 0; let eq = -1;
  for (let i = 0; i < rest.length; i++) {
    const c = rest[i];
    if (c === '<' || c === '(') d++;
    else if (c === '>' || c === ')') d--;
    else if (c === '=' && d === 0 && rest[i + 1] !== '=' && rest[i - 1] !== '!' && rest[i - 1] !== '<' && rest[i - 1] !== '>') { eq = i; break; }
  }
  const head = eq >= 0 ? rest.slice(0, eq) : rest;
  const m = head.match(FIELD_HEAD);
  if (!m) return [];
  const mods = (m[1] || '').split(/\s+/).filter(Boolean);
  const type = m[2].replace(/\s+/g, '');
  return splitTop(m[3], ',').map((x) => x.replace(/\[\]/g, '').trim()).map((name) => ({ name, type, mods, anns }));
}
function parseMembers(mask, clean, open) {
  const fields = []; const skipped = []; const stack = [];
  let depth = 1; let segStart = open + 1; let end = mask.length;
  for (let i = open + 1; i < mask.length; i++) {
    const ch = mask[i];
    if (depth === 1 && ch === '(') {
      i = skipBalanced(mask, '(', ')', i) - 1;
    } else if (ch === '{') {
      if (depth === 1) {
        const seg = clean.slice(segStart, i); const kind = classify(seg);
        stack.push(kind);
        if (kind === 'other' && splitAnnotations(seg).rest) skipped.push(splitAnnotations(seg).rest.slice(0, 100));
      } else stack.push('nested');
      depth++;
    } else if (ch === '}') {
      depth--; const kind = stack.pop();
      if (depth === 0) { end = i; break; }
      if (depth === 1 && kind !== 'field-init') segStart = i + 1;
    } else if (ch === ';' && depth === 1) {
      const member = clean.slice(segStart, i);
      const parsed = parseField(member);
      if (!parsed.length && member.trim() && !splitAnnotations(member).rest.includes('(')) skipped.push(member.trim());
      fields.push(...parsed);
      segStart = i + 1;
    }
  }
  return { fields, skipped, end };
}
const TYPE_RE = /(?:^|[\s;}])((?:(?:public|protected|private|static|abstract|final|sealed|non-sealed|strictfp)\s+)*)(class|interface|enum|record)\s+(\w+)/g;


function readEntities(server, errors) {
  const bySimple = new Map(); const byFqn = new Map(); const classesByFile = new Map();
  const allDefs = new Set(); const parsed = new Set();

  function parseFile(f) {
    if (parsed.has(f)) return;
    parsed.add(f);
    const src = fs.readFileSync(f, 'utf8');
    const { clean, mask } = strip(src);
    const pkg = (mask.match(/^\s*package\s+([\w.]+)\s*;/m) || [])[1] || '';
    const imports = [...mask.matchAll(/^\s*import\s+(?:static\s+)?([\w.]+(?:\.\*)?)\s*;/gm)].map((m) => m[1]);
    const ctx = { pkg, imports, file: f };
    const per = new Map(); classesByFile.set(f, per);
    TYPE_RE.lastIndex = 0;
    let m; let topEnd = -1; let topName = null;
    while ((m = TYPE_RE.exec(mask))) {
      const kw = m[2]; const name = m[3];
      const declStart = m.index + (m[0].length - m[0].replace(/^\s+/, '').length);
      const headerAnn = splitAnnotations(clean.slice(Math.max(topEnd + 1, mask.lastIndexOf(';', declStart) + 1), declStart)).anns;
      let pos = m.index + m[0].length;
      if (mask[pos] === '<') pos = skipBalanced(mask, '<', '>', pos);
      const brace = mask.indexOf('{', pos);
      const between = mask.slice(pos, brace < 0 ? mask.length : brace);
      const extM = between.match(/\bextends\s+([\s\S]*?)(?=\bimplements\b|$)/);
      const supers = extM ? [...extM[1].matchAll(/([\w.]+)\s*(?:<([^<>]*(?:<[^<>]*>)*[^<>]*)>)?/g)].map((x) => ({ name: x[1], arg: x[2] == null ? null : x[2].replace(/\s+/g, '') })) : [];
      const def = { name, kw, pkg, file: f, ctx, headerAnn, supers, fields: [], skipped: [], outer: topEnd > declStart ? topName : null, rel: path.relative(server, f).replace(/\\/g, '/') };
      if (brace >= 0) { const r = parseMembers(mask, clean, brace); def.fields = r.fields; def.skipped = r.skipped; if (!def.outer) { topName = name; topEnd = r.end; } }
      else if (!def.outer) { topName = name; topEnd = mask.length; }
      if (!def.outer) { per.set(name, def); allDefs.add(def); }
      if (!def.outer && pkg) byFqn.set(pkg + '.' + name, f);
    }
  }
  function resolve(name, ctx) {
    const last = name.split('.').pop();
    if (name.includes('.')) {
      if (byFqn.has(name)) return byFqn.get(name);
      if (ctx) for (const im of ctx.imports) if (im.endsWith('.' + name) && byFqn.has(im)) return byFqn.get(im);
      if (bySimple.has(last) && bySimple.get(last).length === 1) return bySimple.get(last)[0];
      return null;
    }
    if (ctx) {
      for (const im of ctx.imports) if (im.split('.').pop() === name && byFqn.has(im)) return byFqn.get(im);
      if (ctx.pkg && byFqn.has(ctx.pkg + '.' + name)) return byFqn.get(ctx.pkg + '.' + name);
      for (const im of ctx.imports) if (im.endsWith('.*') && byFqn.has(im.slice(0, -1) + name)) return byFqn.get(im.slice(0, -1) + name);
    }
    if (bySimple.has(name) && bySimple.get(name).length === 1) return bySimple.get(name)[0];
    return null;
  }
  const defCache = new Map();
  function defOf(name, ctx) {
    const key = (ctx ? ctx.file : '') + '|' + name;
    if (defCache.has(key)) return defCache.get(key);
    const f = resolve(name, ctx);
    let res = null;
    if (f) { parseFile(f); res = classesByFile.get(f)?.get(name.split('.').pop()) || null; }
    defCache.set(key, res);
    return res;
  }

  // MyBatis-Plus StringUtils.camelToUnderline 同款
  function camelToUnderline(name) {
    if (name === name.toUpperCase()) return name.toLowerCase();
    let s = '';
    for (let i = 0; i < name.length; i++) {
      const c = name[i];
      if (c >= 'A' && c <= 'Z' && i > 0) s += '_';
      s += c.toLowerCase();
    }
    return s;
  }
  function annColumn(anns) {
    for (const a of anns) { const m = /^@(?:TableField|TableId)\b/.test(a) && annotationValue(a); if (m) return m[1]; }
    return null;
  }
  function effectiveFields(def) {
    const chain = []; const seen = new Set(); const missing = []; let cur = def;
    while (cur && !seen.has(cur)) {
      seen.add(cur); chain.unshift(cur);
      const sup = cur.kw === 'class' && cur.supers.length ? cur.supers[0] : null;
      if (!sup) break;
      const p = defOf(sup.name, cur.ctx);
      if (!p) { missing.push(sup.name); break; }
      cur = p;
    }
    const tn = def.headerAnn.find((a) => /^@TableName\b/.test(a)) || '';
    const ex = tn.match(/excludeProperty\s*=\s*\{([^}]*)\}/);
    const excluded = new Set(ex ? [...ex[1].matchAll(/"([^"]+)"/g)].map((x) => x[1]) : []);
    const byName = new Map();
    for (const c of chain) for (const f of c.fields) {
      if (f.mods.includes('static') || f.mods.includes('transient') || excluded.has(f.name)) continue;
      byName.set(f.name, f);
    }
    const fields = [];
    for (const f of byName.values()) {
      if (f.anns.some((a) => /^@TableField\s*\([^)]*\bexist\s*=\s*false/.test(a))) continue;
      const explicit = annColumn(f.anns);
      fields.push({
        name: f.name, type: f.type, column: explicit || camelToUnderline(f.name),
        isId: f.anns.some(a => /^@TableId\b/.test(a)),
        handler: f.anns.some(a => /typeHandler\s*=/.test(a)),
      });
    }
    return { fields, missing, chain };
  }
  const javaFiles = walkJava(server);
  const entityFiles = []; const mapperLikeFiles = new Set();
  for (const f of javaFiles) {
    const src = fs.readFileSync(f, 'utf8');
    const simple = path.basename(f, '.java');
    if (!bySimple.has(simple)) bySimple.set(simple, []);
    bySimple.get(simple).push(f);
    const pkg = src.match(/^\s*package\s+([\w.]+)\s*;/m)?.[1];
    if (pkg) byFqn.set(pkg + '.' + simple, f);
    if (/@TableName\b/.test(src)) entityFiles.push(f);
    if (/extends\s+[\w.]*Mapper\s*</.test(src)) mapperLikeFiles.add(f);
  }
  for (const f of entityFiles) parseFile(f);
  for (const f of mapperLikeFiles) parseFile(f);

  // 只把具有表注解或被 Mapper 泛型引用的类作为实体，排除继承审计基类的 DTO。
  const targets = new Set();
  for (const def of allDefs) {
    if (def.headerAnn.some(a => /^@TableName\b/.test(a))) targets.add(def);
    if (def.kw !== 'interface') continue;
    for (const parent of def.supers) {
      if (!/Mapper$/.test(parent.name) || !parent.arg || parent.arg === 'T') continue;
      const entity = defOf(parent.arg, def.ctx);
      if (entity) targets.add(entity);
      else errors.push(def.rel + ' 无法解析 Mapper 实体 ' + parent.arg);
    }
  }
  const entities = new Map();
  for (const def of targets) {
    const ann = def.headerAnn.find(a => /^@TableName\b/.test(a));
    const name = annotationValue(ann || '')?.[1] || camelToUnderline(def.name);
    const { fields, missing, chain } = effectiveFields(def);
    if (missing.length) errors.push(def.rel + ' 无法解析父类 ' + missing.join(', '));
    if (chain.some(c => c.skipped.length)) errors.push(def.rel + ' 存在无法解析的成员');
    if (entities.has(name)) errors.push(name + ' 重复的实体映射');
    entities.set(name, { fields, file: def.rel });
  }
  return entities;
}

// 仅接受导出器的逐行列定义。CHECK 是约束，不是字段。
function parseTables(sql) {
  const tables = new Map();
  for (const [, name, body] of sql.matchAll(/^CREATE TABLE public\.(\w+) \(\n([\s\S]*?)\n\);/gm)) {
    if (tables.has(name)) throw Error('重复建表 ' + name);
    const columns = new Map();
    for (const line of body.split('\n')) {
      const [, column, spec] = line.trim().match(/^(\w+)\s+(.+)$/) || [];
      if (!column || columns.has(column)) throw Error(name + ' 无法解析列或列名重复 ' + line);
      if (column === 'CONSTRAINT') continue;
      const declaration = spec.replace(/,$/, '').split(/\s+(?:NOT NULL|DEFAULT|COLLATE|GENERATED|CONSTRAINT)\b/)[0]
        .replace(/^character varying/, 'varchar')
        .replace(/^timestamp with time zone$/, 'timestamptz(6)')
        .replace(/^timestamp(\(\d+\)) with time zone$/, 'timestamptz$1');
      const type = declaration.replace(/\([\d, ]+\)$/, '');
      const required = /\bNOT NULL\b/.test(spec) && !/\b(?:DEFAULT (?!NULL\b)|GENERATED )/.test(spec);
      columns.set(column, { type, required, declaration, spec });
    }
    tables.set(name, { columns });
  }
  for (const [, name, key] of sql.matchAll(/^ALTER TABLE ONLY public\.(\w+)\s+ADD CONSTRAINT \w+ PRIMARY KEY \(([^)]+)\);/gm)) {
    if (tables.has(name)) tables.get(name).key = key;
  }
  return tables;
}

const compatible = {
  bigint: ['long', 'Long'], integer: ['int', 'Integer'], smallint: ['short', 'Short', 'Integer'],
  boolean: ['boolean', 'Boolean'], timestamptz: ['OffsetDateTime'], date: ['LocalDate'], time: ['LocalTime'],
  varchar: ['String'], text: ['String'], numeric: ['BigDecimal'], bytea: ['byte[]'], 'double precision': ['Double', 'double'],
};

// 只约束明确的业务字段，外部平台状态、HTTP 状态码等不按内部 status 处理。
function checkColumn(table, name, { declaration, spec }, errors) {
  const key = table + '.' + name;
  let expected;
  if (['mch_no', 'channel_mch_no', 'app_id'].includes(name)) expected = 'varchar(64)';
  if (['trade_no', 'biz_order_no'].includes(name)) expected = 'varchar(128)';
  if (/(^|_)amount$/.test(name)) expected = 'bigint';
  if (name === 'status') {
    expected = ['easy_pay_order', 'easy_pay_refund_order'].includes(table) ? 'integer' : 'varchar(32)';
  }
  if (declaration.startsWith('timestamp')) expected = 'timestamptz(6)';
  if (expected && declaration !== expected) errors.push(key + ' 字段规范不符，当前为 ' + declaration + '，应为 ' + expected);
  if (name === 'deleted' && !/^boolean DEFAULT false NOT NULL\b/.test(spec)) errors.push(key + ' 逻辑删除列必须非空且默认 false');
  if (name === 'id' && !/^bigint NOT NULL\b/.test(spec)) errors.push(key + ' 主键应为 bigint NOT NULL');
}

// 比对作用域、列顺序和条件，不依赖索引名。忽略 pg_dump 对布尔条件及字符串数组附加的括号和类型转换。
const active = 'deleted = false';
const uniqueKeys = [
  ['mch_channel_merchant', 'channel_mch_no'],
  ['base_user_protocol', 'type,client_type', 'deleted = false AND default_protocol = true'],
  ['pay_trade', 'trade_no'],
  ['pay_transfer_trade', 'trade_no'], ['pay_transfer_trade', 'container_id,container_channel'],
  ...['wechat', 'alipay', 'douyin'].flatMap(channel => [
    ['pay_transfer_order_' + channel, 'mch_no,biz_transfer_no'],
    ['pay_transfer_order_' + channel, 'transfer_no'],
  ]),
  ['mch_app_info', 'mch_no', 'default_app = true AND deleted = false'],
  ['mch_store_info', 'mch_no', 'default_store = true AND deleted = false'],
  ['base_user_protocol_version', 'protocol_id,language', "status = 'PUBLISHED' AND deleted = false"],
  ['mch_notice_task', 'mch_no,app_id,event,biz_no,transport,format,source'],
  ['pay_fund_flow', 'trade_no', "deleted = false AND flow_type = 'pay'"],
  ['pay_fund_flow', 'refund_no', "deleted = false AND flow_type = 'refund'"],
  ['pay_trade', 'container_id,trade_type', "deleted = false AND trade_type = ANY (ARRAY['normal', 'gateway'])"],
  ['mch_app_info', 'app_id'], ['mch_info', 'mch_no'],
  ['pay_normal_order', 'mch_no,biz_order_no'], ['pay_normal_order', 'order_no'],
  ['pay_gateway_order', 'mch_no,biz_order_no'], ['pay_gateway_order', 'order_no'],
  ['pay_refund_order', 'mch_no,biz_refund_no', 'biz_refund_no IS NOT NULL AND deleted = false'],
  ['pay_refund_order', 'refund_no'], ['pay_close_retry', 'trade_no'],
  ['pay_alloc_order', 'alloc_no'], ['pay_alloc_order', 'mch_no,biz_alloc_no'],
];

function checkUnique(sql, errors) {
  const normalize = where => where.replace(/::(?:character varying|text)(?:\[\])?/g, '').replace(/[()\s]/g, '');
  const indexes = new Set();
  for (const [, table, cols, where] of sql.matchAll(/^CREATE UNIQUE INDEX \w+ ON public\.(\w+) USING btree \(([\w, ]+)\) WHERE ([^;]+);/gm)) {
    indexes.add([table, cols.replaceAll(' ', ''), normalize(where)].join('|'));
  }
  for (const [table, cols, where = active] of uniqueKeys) {
    if (!indexes.has([table, cols, normalize(where)].join('|'))) errors.push(table + ' 缺少关键唯一索引或条件改变 ' + cols);
  }
}

// 四级行政区划使用各自长度的自然键，其余表使用雪花主键。
function checkMetadata(sql, tables, errors) {
  const regions = new Map([['base_province', 2], ['base_city', 4], ['base_area', 6], ['base_street', 9]]);
  if (/^\s*CREATE SEQUENCE\b|\bDEFAULT nextval\(/m.test(sql)) errors.push('禁止使用自增序列');
  const comments = new Map();
  for (const [, name, value] of sql.matchAll(/^COMMENT ON (?:TABLE|COLUMN|INDEX) public\.([\w.]+) IS '((?:[^']|'')*)';/gm)) {
    comments.set(name, value.replaceAll("''", "'"));
  }
  function checkComment(key) {
    const comment = comments.get(key);
    if (!comment || !/\p{Script=Han}/u.test(comment) || [...comment].length > 20 || /[()（）]/.test(comment)) {
      errors.push(key + ' 需提供不超过 20 字、不带括号的中文注释');
    }
  }
  for (const [name, { key, columns }] of tables) {
    if (regions.has(name)) {
      if (key !== 'code' || columns.get(key)?.declaration !== 'varchar(' + regions.get(name) + ')') {
        errors.push(name + ' 行政区划编码主键不符');
      }
    } else if (key !== 'id') errors.push(name + ' 主键应为 id');
    checkComment(name);
    for (const column of columns.keys()) checkComment(name + '.' + column);
  }
  for (const [, index] of sql.matchAll(/^CREATE (?:UNIQUE )?INDEX (\w+) ON public\./gm)) checkComment(index);
  const condition = sql.match(/CREATE TABLE public\.mch_channel_merchant \(\n([\s\S]*?)\n\);/)?.[1]
    .match(/CONSTRAINT \w+ CHECK (.*channel_mch_no.*)/)?.[1];
  if (condition?.replace(/::text|[()\s]/g, '') !== "deletedORchannel_mch_noISNOTNULLANDchannel_mch_no~'[^[:space:]]'") {
    errors.push('mch_channel_merchant 缺少有效通道商户号非空白约束');
  }
}


export function checkEntitySchema(sql, server = serverRoot) {
  const errors = [];
  sql = sql.replaceAll('\r', '');
  const tables = parseTables(sql);
  const entities = readEntities(server, errors);
  if (!tables.size || !entities.size) throw Error('未发现表或实体，请检查输入与源码路径');
  checkMetadata(sql, tables, errors);
  let mapped = 0;
  for (const [name, { fields, file }] of entities) {
    const table = tables.get(name);
    if (!table) {
      errors.push(file + ' 缺少表 ' + name);
      continue;
    }
    const explicit = fields.filter(f => f.isId);
    const ids = explicit.length ? explicit : fields.filter(f => f.name === 'id');
    if (!table.key || ids.length !== 1 || ids[0].column !== table.key) errors.push(name + ' 主键不匹配');
    const seen = new Set();
    for (const f of fields) {
      const key = name + '.' + f.column;
      if (seen.has(f.column)) errors.push(key + ' 重复字段映射');
      seen.add(f.column);
      const column = table.columns.get(f.column);
      if (!column) {
        errors.push(key + ' 缺少列 ' + file);
        continue;
      }
      mapped++;
      const { type } = column;
      if (f.handler && ['jsonb', 'text', 'varchar'].includes(type)) continue;
      if (!compatible[type]?.includes(f.type.split('.').pop())) errors.push(key + ' 类型不匹配 ' + f.type + ' / ' + type);
    }
    for (const [column, spec] of table.columns) {
      checkColumn(name, column, spec, errors);
      if (seen.has(column)) continue;
      const key = name + '.' + column;
      if (spec.required) errors.push(key + ' 实体缺少无默认值的必填列');
      else errors.push(key + ' 未映射');
    }
  }
  for (const name of tables.keys()) if (!entities.has(name)) errors.push(name + ' 缺少实体');
  checkUnique(sql, errors);
  return { tables: tables.size, entities: entities.size, mapped, errors };
}

if (process.argv[1] && path.resolve(process.argv[1]) === fileURLToPath(import.meta.url)) {
  const input = process.argv[2] || path.join(serverRoot, '_config/sql/table.sql');
  const result = checkEntitySchema(fs.readFileSync(input, 'utf8'));
  console.log('结构检查', result.tables, '张表', result.entities, '个实体', result.mapped, '个映射字段');
  for (const error of result.errors) console.error(error);
  if (result.errors.length) process.exitCode = 1;
}
