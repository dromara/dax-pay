import assert from 'node:assert/strict'
import test from 'node:test'
import { compareCatalog } from './verify-install.mjs'

test('还原前后的枚举数组转换等价，成员和索引有效性仍须匹配', () => {
  const k = 'index/pay_trade/uk_container'
  const a = { [k]: ["ANY ((ARRAY['normal'::character varying, 'gateway'::character varying])::text[])", true] }
  const b = { [k]: ["ANY (ARRAY[('normal'::character varying)::text, ('gateway'::character varying)::text])", true] }
  assert.equal(compareCatalog(a, b), 1)
  assert.throws(() => compareCatalog(a, { [k]: [b[k][0].replace('gateway', 'capture'), true] }), /uk_container/)
  assert.throws(() => compareCatalog(a, { [k]: [b[k][0], false] }), /uk_container/)
})

test('缺失约束、额外列、精度及条件变化必须阻断发布', () => {
  const a = { 'constraint/t/ck': ['CHECK (amount > 0)'], 'column/t/no': ['varchar(128)'] }
  assert.throws(() => compareCatalog(a, { ...a, 'column/t/extra': ['text'] }), /extra/)
  assert.throws(() => compareCatalog(a, { ...a, 'column/t/no': ['varchar(64)'] }), /column\/t\/no/)
  assert.throws(() => compareCatalog(a, { 'column/t/no': ['varchar(128)'] }), /constraint\/t\/ck/)
  assert.throws(() => compareCatalog(a, { ...a, 'constraint/t/ck': ['CHECK (amount >= 0)'] }), /constraint\/t\/ck/)
})
