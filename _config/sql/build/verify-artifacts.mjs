// 产物安全守卫: 校验数据产物不含敏感配置表数据与密钥字面量
//
// 背景: system_platform_encrypt_config 存 OSS/邮件/AI 等密钥密文,
// 当前靠 redact-data.mjs 的 KEEP_TABLES 白名单整表排除, 本脚本提供自动化兜底断言.
// 用法: node build/verify-artifacts.mjs  (在 _config/sql 下执行, 导出链跑完后运行)
// 说明: table.sql 必须包含该表 DDL(建表需要), 因此只校验 data.sql / data-demo.sql.
import fs from 'node:fs';
import path from 'node:path';

const SQL_DIR = path.resolve(import.meta.dirname, '..');

const FILES = ['data.sql', 'data-demo.sql'];

const CHECKS = [
  {
    pattern: /system_platform_encrypt_config/,
    reason: '敏感配置表(system_platform_encrypt_config)数据不得进入数据产物',
  },
  {
    pattern: /\bsk-[A-Za-z0-9]{8,}/,
    reason: '疑似 API Key 字面量(sk- 前缀)',
  },
  {
    pattern: /"apiKey"\s*:/,
    reason: '敏感字段 apiKey 不得出现在数据产物',
  },
];

let failed = false;
for (const file of FILES) {
  const full = path.join(SQL_DIR, file);
  if (!fs.existsSync(full)) {
    console.warn(`[SKIP] ${file} 不存在, 跳过`);
    continue;
  }
  const text = fs.readFileSync(full, 'utf8');
  for (const { pattern, reason } of CHECKS) {
    const match = text.match(pattern);
    if (!match) {
      continue;
    }
    failed = true;
    // 命中现场前后各 40 字符, 打印便于定位(密钥片段本身已在产物中, 此处只做截断)
    const idx = match.index ?? 0;
    const snippet = text.slice(Math.max(0, idx - 40), idx + 40).replaceAll(/\s+/g, ' ');
    console.error(`[FAIL] ${file}: ${reason}`);
    console.error(`       片段: ...${snippet}...`);
  }
  if (!failed) {
    console.log(`[OK] ${file}`);
  }
}

if (failed) {
  console.error('产物安全校验失败: 请检查导出链白名单/脱敏规则后再发布');
  process.exit(1);
}
console.log('产物安全校验通过: 无敏感配置表数据与密钥字面量');
