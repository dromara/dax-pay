import assert from 'node:assert/strict';
import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';
import test from 'node:test';
import { checkEntitySchema } from './check-entity-schema.mjs';

const ddl = `
CREATE TABLE public.pay_trade (
    id bigint NOT NULL,
    display_name character varying(32),
    pay_time timestamp(6) with time zone,
    payload jsonb,
    trade_no character varying(128),
    deleted boolean DEFAULT false NOT NULL,
    CONSTRAINT check_name CHECK ((display_name IS NOT NULL))
);
ALTER TABLE ONLY public.pay_trade
    ADD CONSTRAINT pk_trade PRIMARY KEY (id);
CREATE UNIQUE INDEX uk_trade ON public.pay_trade USING btree (trade_no) WHERE (deleted = false);
CREATE TABLE public.pay_close_retry (
    id bigint NOT NULL
);
ALTER TABLE ONLY public.pay_close_retry
    ADD CONSTRAINT pk_retry PRIMARY KEY (id);
`;

// 小型样本只断言目标表的诊断，完整索引和字段注释在真实仓库检查中覆盖。
function fixture(t, sql) {
  const server = fs.mkdtempSync(path.join(os.tmpdir(), 'entity-schema-'));
  t.after(() => fs.rmSync(server, { recursive: true, force: true }));
  const src = path.join(server, 'src/main/java');
  fs.mkdirSync(src, { recursive: true });
  const java = (file, text) => fs.writeFileSync(path.join(src, file + '.java'), text);
  java('Base', 'class Base { @TableId("id") private Long id; }');
  java('Order', `@TableName(value = "pay_trade", excludeProperty = {"ui"})
    class Order extends Base {
      @TableField(value = "display_name") private String title;
      private OffsetDateTime payTime;
      private String tradeNo;
      private boolean deleted;
      @TableField(typeHandler = JsonHandler.class) private List<String> payload;
      private String ui;
      @TableField(exist = false) private String preview;
      private transient String transientField;
      private static final String STATIC = "ignored";
      // private String comment;
      public void example() { String local = "string; }"; }
    }`);
  java('PayCloseRetry', 'class PayCloseRetry extends Base {}');
  java('RetryMapper', 'interface RetryMapper extends DaxJoinMapper<PayCloseRetry> {}');
  java('Preview', 'class Preview extends Base {}');
  return checkEntitySchema(sql, server);
}

test('继承主键、隐式 Mapper、字段排除、类型处理器与内联 CHECK', t => {
  const result = fixture(t, ddl);
  assert.equal(result.entities, 2);
  assert.equal(result.mapped, 7);
  assert.deepEqual(result.errors.filter(e => /^pay_(trade|close_retry)\./.test(e) && !e.includes('中文注释')), []);
  assert.deepEqual(result.errors.filter(e => /主键|无法解析|缺少实体|缺少表|^pay_trade 缺少关键唯一索引.* trade_no$/.test(e)), []);
});

test('列类型、缺列、额外列、错误主键、额外必填和部分唯一条件变更均失败', t => {
  const { errors } = fixture(t, ddl
    .replace('id bigint', 'id integer')
    .replace('display_name character', 'renamed character')
    .replace('PRIMARY KEY (id)', 'PRIMARY KEY (renamed)')
    .replace('CREATE TABLE public.pay_close_retry (', 'CREATE TABLE public.pay_close_retry (\n    notice_stage smallint NOT NULL,')
    .replace('deleted = false', 'deleted = true'));
  const log = errors.join('\n');
  assert.match(log, /pay_trade.id 类型不匹配/);
  assert.match(log, /pay_trade.display_name 缺少列/);
  assert.match(log, /pay_trade.renamed 未映射/);
  assert.match(log, /pay_trade 主键不匹配/);
  assert.match(log, /pay_close_retry.notice_stage 实体缺少无默认值的必填列/);
  assert.match(log, /pay_trade 缺少关键唯一索引或条件改变 trade_no/);
});

test('长度、时间精度与逻辑删除默认值属于静态契约', t => {
  const { errors } = fixture(t, ddl.replace('varying(128)', 'varying(32)')
    .replace('timestamp(6)', 'timestamp(3)').replace('DEFAULT false', 'DEFAULT true'));
  const log = errors.join('\n');
  assert.match(log, /trade_no 字段规范不符/);
  assert.match(log, /pay_time 字段规范不符/);
  assert.match(log, /deleted 逻辑删除列/);
});

test('空输入不能静默通过', t => {
  assert.throws(() => fixture(t, ''), /未发现表或实体/);
});

test('有效行约束保留通道商户号、默认协议、支付形态和转账通道的边界', t => {
  const sql = ddl + `
CREATE TABLE public.mch_channel_merchant (
    id bigint NOT NULL,
    channel_mch_no character varying(64),
    deleted boolean DEFAULT false NOT NULL,
    CONSTRAINT ck_no CHECK ((deleted OR ((channel_mch_no IS NOT NULL) AND ((channel_mch_no)::text ~ '[^[:space:]]'::text))))
);
CREATE UNIQUE INDEX uk_no ON public.mch_channel_merchant USING btree (channel_mch_no) WHERE (deleted = false);
CREATE UNIQUE INDEX uk_protocol ON public.base_user_protocol USING btree (type, client_type) WHERE ((deleted = false) AND (default_protocol = true));
CREATE UNIQUE INDEX uk_transfer ON public.pay_transfer_trade USING btree (container_id, container_channel) WHERE (deleted = false);
CREATE UNIQUE INDEX uk_container ON public.pay_trade USING btree (container_id, trade_type) WHERE ((deleted = false) AND ((trade_type)::text = ANY ((ARRAY['normal'::character varying, 'gateway'::character varying])::text[])));
`;
  const relevant = e => /非空白约束|唯一索引或条件改变 (channel_mch_no|type,client_type|container_id,)/.test(e);
  assert.deepEqual(fixture(t, sql).errors.filter(relevant), []);
  const changed = sql.replace('channel_mch_no IS NOT NULL', 'channel_mch_no IS NULL')
    .replace('UNIQUE INDEX uk_no', 'INDEX uk_no')
    .replace('default_protocol = true', 'default_protocol = false')
    .replace('container_id, container_channel', 'container_id')
    .replace("'gateway'", "'capture'");
  assert.equal(fixture(t, changed).errors.filter(relevant).length, 5);
});

test('带时区默认精度兼容，移除时区不兼容', t => {
  const implicit = fixture(t, ddl.replace('timestamp(6)', 'timestamp'));
  assert.ok(!implicit.errors.some(e => /pay_time (字段规范|类型不匹配)/.test(e)));
  const wrong = fixture(t, ddl.replace('with time zone', 'without time zone'));
  assert.ok(wrong.errors.some(e => /pay_time 类型不匹配/.test(e)));
});

test('演示数据列契约只读取列，跳过表级非空白约束', async () => {
  const { parseTableSql } = await import('./demo-gen.mjs')
  const table = parseTableSql("CREATE TABLE public.sample (\n    id bigint NOT NULL,\n    CONSTRAINT ck_id CHECK ((id IS NOT NULL))\n);").get('sample')
  assert.deepEqual([...table.keys()], ['id'])
  assert.equal(table.get('id').notNull, true)
})
