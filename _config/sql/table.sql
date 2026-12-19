-- ============================================================================
-- table.sql — DaxPay 表结构脚本（纯净版与演示版共用） | 工具 build/export-sql.mjs | 时间 2026-12-19T13:07:00.074Z
-- 来源: daxpay-dev @ 192.168.1.229:5432
-- 内容: [1] 表结构 182 张表（建表 / 主键 / 索引 / 注释）
-- 用法: 空库先执行本文件，再执行 data.sql（纯净版）或 data-demo.sql（演示版，阶段 B）
-- 说明: 只建表不插数据；执行前库须为空，重复执行会主键冲突
-- 警告: 构建产物，禁止手编；改表结构改 dev 库后重跑脚本
-- ============================================================================

-- ============================================================================
-- [1] 表结构（182 张表：建表 / 主键 / 索引 / 注释）
-- ============================================================================

--
--

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

--
-- Name: public; Type: SCHEMA; Schema: -; Owner: -
--

--
-- Name: SCHEMA public; Type: COMMENT; Schema: -; Owner: -
--

COMMENT ON SCHEMA public IS 'standard public schema';

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: adapay_direct_key_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.adapay_direct_key_config (
    id bigint NOT NULL,
    mch_no character varying(64),
    channel_mch_no character varying(64),
    adapay_app_id character varying(64),
    api_key text,
    private_key text,
    public_key text,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE adapay_direct_key_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.adapay_direct_key_config IS 'Adapay 直连密钥配置';

--
-- Name: COLUMN adapay_direct_key_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.adapay_direct_key_config.id IS '主键';

--
-- Name: COLUMN adapay_direct_key_config.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.adapay_direct_key_config.mch_no IS '商户编号';

--
-- Name: COLUMN adapay_direct_key_config.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.adapay_direct_key_config.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN adapay_direct_key_config.adapay_app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.adapay_direct_key_config.adapay_app_id IS 'Adapay 应用ID';

--
-- Name: COLUMN adapay_direct_key_config.api_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.adapay_direct_key_config.api_key IS '接口密钥';

--
-- Name: COLUMN adapay_direct_key_config.private_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.adapay_direct_key_config.private_key IS '商户RSA私钥';

--
-- Name: COLUMN adapay_direct_key_config.public_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.adapay_direct_key_config.public_key IS 'Adapay平台公钥';

--
-- Name: COLUMN adapay_direct_key_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.adapay_direct_key_config.creator IS '创建者ID';

--
-- Name: COLUMN adapay_direct_key_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.adapay_direct_key_config.create_time IS '创建时间';

--
-- Name: COLUMN adapay_direct_key_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.adapay_direct_key_config.last_modifier IS '最后修改者ID';

--
-- Name: COLUMN adapay_direct_key_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.adapay_direct_key_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN adapay_direct_key_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.adapay_direct_key_config.version IS '版本号';

--
-- Name: COLUMN adapay_direct_key_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.adapay_direct_key_config.deleted IS '删除标志';

--
-- Name: ai_chat_message; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ai_chat_message (
    id bigint NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0,
    deleted boolean DEFAULT false NOT NULL,
    session_id bigint NOT NULL,
    user_id bigint NOT NULL,
    role character varying(16) NOT NULL,
    content text NOT NULL,
    reasoning text
);

--
-- Name: TABLE ai_chat_message; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.ai_chat_message IS 'AI对话消息';

--
-- Name: COLUMN ai_chat_message.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ai_chat_message.id IS '主键';

--
-- Name: COLUMN ai_chat_message.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ai_chat_message.creator IS '创建者ID';

--
-- Name: COLUMN ai_chat_message.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ai_chat_message.create_time IS '创建时间';

--
-- Name: COLUMN ai_chat_message.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ai_chat_message.last_modifier IS '最后修改ID';

--
-- Name: COLUMN ai_chat_message.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ai_chat_message.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN ai_chat_message.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ai_chat_message.version IS '版本号';

--
-- Name: COLUMN ai_chat_message.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ai_chat_message.deleted IS '删除标志';

--
-- Name: COLUMN ai_chat_message.session_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ai_chat_message.session_id IS '会话ID';

--
-- Name: COLUMN ai_chat_message.user_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ai_chat_message.user_id IS '用户ID';

--
-- Name: COLUMN ai_chat_message.role; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ai_chat_message.role IS '消息角色';

--
-- Name: COLUMN ai_chat_message.content; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ai_chat_message.content IS '消息内容';

--
-- Name: COLUMN ai_chat_message.reasoning; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ai_chat_message.reasoning IS '思考过程';

--
-- Name: ai_chat_session; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ai_chat_session (
    id bigint NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0,
    deleted boolean DEFAULT false NOT NULL,
    user_id bigint NOT NULL,
    title character varying(100) NOT NULL,
    message_count integer DEFAULT 0 NOT NULL,
    last_message_time timestamp(6) with time zone
);

--
-- Name: TABLE ai_chat_session; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.ai_chat_session IS 'AI对话会话';

--
-- Name: COLUMN ai_chat_session.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ai_chat_session.id IS '主键';

--
-- Name: COLUMN ai_chat_session.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ai_chat_session.creator IS '创建者ID';

--
-- Name: COLUMN ai_chat_session.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ai_chat_session.create_time IS '创建时间';

--
-- Name: COLUMN ai_chat_session.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ai_chat_session.last_modifier IS '最后修改ID';

--
-- Name: COLUMN ai_chat_session.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ai_chat_session.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN ai_chat_session.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ai_chat_session.version IS '版本号';

--
-- Name: COLUMN ai_chat_session.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ai_chat_session.deleted IS '删除标志';

--
-- Name: COLUMN ai_chat_session.user_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ai_chat_session.user_id IS '用户ID';

--
-- Name: COLUMN ai_chat_session.title; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ai_chat_session.title IS '会话标题';

--
-- Name: COLUMN ai_chat_session.message_count; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ai_chat_session.message_count IS '消息数量';

--
-- Name: COLUMN ai_chat_session.last_message_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ai_chat_session.last_message_time IS '最后消息时间';

--
-- Name: alipay_direct_alloc_receiver; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.alipay_direct_alloc_receiver (
    id bigint NOT NULL,
    mch_no character varying(64) NOT NULL,
    channel_mch_no character varying(64) NOT NULL,
    receiver_type character varying(32) NOT NULL,
    receiver_account character varying(256) NOT NULL,
    account_hash character varying(64) NOT NULL,
    receiver_name character varying(256),
    direct_app_ref_id bigint,
    status character varying(32) NOT NULL,
    error_msg text,
    bind_time timestamp(6) with time zone,
    unbind_time timestamp(6) with time zone,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    alias character varying(50)
);

--
-- Name: TABLE alipay_direct_alloc_receiver; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.alipay_direct_alloc_receiver IS '支付宝直连分账接收方';

--
-- Name: COLUMN alipay_direct_alloc_receiver.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_alloc_receiver.id IS '主键';

--
-- Name: COLUMN alipay_direct_alloc_receiver.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_alloc_receiver.mch_no IS '商户编号';

--
-- Name: COLUMN alipay_direct_alloc_receiver.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_alloc_receiver.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN alipay_direct_alloc_receiver.receiver_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_alloc_receiver.receiver_type IS '接收方类型';

--
-- Name: COLUMN alipay_direct_alloc_receiver.receiver_account; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_alloc_receiver.receiver_account IS '接收方账号';

--
-- Name: COLUMN alipay_direct_alloc_receiver.account_hash; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_alloc_receiver.account_hash IS '接收方账号SHA-256哈希';

--
-- Name: COLUMN alipay_direct_alloc_receiver.receiver_name; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_alloc_receiver.receiver_name IS '接收方名称';

--
-- Name: COLUMN alipay_direct_alloc_receiver.direct_app_ref_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_alloc_receiver.direct_app_ref_id IS '支付宝应用引用';

--
-- Name: COLUMN alipay_direct_alloc_receiver.status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_alloc_receiver.status IS '绑定状态';

--
-- Name: COLUMN alipay_direct_alloc_receiver.error_msg; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_alloc_receiver.error_msg IS '最近一次绑定/解绑失败原因';

--
-- Name: COLUMN alipay_direct_alloc_receiver.bind_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_alloc_receiver.bind_time IS '绑定成功时间';

--
-- Name: COLUMN alipay_direct_alloc_receiver.unbind_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_alloc_receiver.unbind_time IS '解绑成功时间';

--
-- Name: COLUMN alipay_direct_alloc_receiver.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_alloc_receiver.creator IS '创建人';

--
-- Name: COLUMN alipay_direct_alloc_receiver.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_alloc_receiver.create_time IS '创建时间';

--
-- Name: COLUMN alipay_direct_alloc_receiver.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_alloc_receiver.last_modifier IS '最后修改人';

--
-- Name: COLUMN alipay_direct_alloc_receiver.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_alloc_receiver.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN alipay_direct_alloc_receiver.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_alloc_receiver.version IS '乐观锁版本号';

--
-- Name: COLUMN alipay_direct_alloc_receiver.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_alloc_receiver.deleted IS '逻辑删除标志';

--
-- Name: COLUMN alipay_direct_alloc_receiver.alias; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_alloc_receiver.alias IS '接收方别名';

--
-- Name: alipay_direct_app; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.alipay_direct_app (
    id bigint NOT NULL,
    mch_no character varying(64) NOT NULL,
    channel_mch_no character varying(64) NOT NULL,
    app_name character varying(64),
    ali_app_id character varying(64),
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    app_type character varying(32)
);

--
-- Name: TABLE alipay_direct_app; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.alipay_direct_app IS '支付宝直连商户应用';

--
-- Name: COLUMN alipay_direct_app.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_app.id IS '主键';

--
-- Name: COLUMN alipay_direct_app.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_app.mch_no IS '商户编号';

--
-- Name: COLUMN alipay_direct_app.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_app.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN alipay_direct_app.app_name; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_app.app_name IS '应用名称';

--
-- Name: COLUMN alipay_direct_app.ali_app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_app.ali_app_id IS '支付宝应用ID';

--
-- Name: COLUMN alipay_direct_app.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_app.creator IS '创建人';

--
-- Name: COLUMN alipay_direct_app.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_app.create_time IS '创建时间';

--
-- Name: COLUMN alipay_direct_app.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_app.last_modifier IS '最后修改人';

--
-- Name: COLUMN alipay_direct_app.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_app.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN alipay_direct_app.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_app.version IS '乐观锁版本号';

--
-- Name: COLUMN alipay_direct_app.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_app.deleted IS '逻辑删除标志';

--
-- Name: COLUMN alipay_direct_app.app_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_app.app_type IS '应用类型';

--
-- Name: alipay_direct_app_capability; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.alipay_direct_app_capability (
    id bigint NOT NULL,
    mch_no character varying(64) NOT NULL,
    channel_mch_no character varying(64) NOT NULL,
    capability character varying(32) NOT NULL,
    alipay_direct_app_id bigint NOT NULL,
    create_time timestamp(6) with time zone DEFAULT now(),
    deleted boolean DEFAULT false NOT NULL,
    creator bigint,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0
);

--
-- Name: TABLE alipay_direct_app_capability; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.alipay_direct_app_capability IS '支付宝直连商户应用支付能力关联';

--
-- Name: COLUMN alipay_direct_app_capability.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_app_capability.id IS '主键';

--
-- Name: COLUMN alipay_direct_app_capability.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_app_capability.mch_no IS '商户编号';

--
-- Name: COLUMN alipay_direct_app_capability.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_app_capability.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN alipay_direct_app_capability.capability; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_app_capability.capability IS '支付能力编码';

--
-- Name: COLUMN alipay_direct_app_capability.alipay_direct_app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_app_capability.alipay_direct_app_id IS '关联支付宝直连应用ID';

--
-- Name: COLUMN alipay_direct_app_capability.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_app_capability.create_time IS '创建时间';

--
-- Name: COLUMN alipay_direct_app_capability.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_app_capability.deleted IS '删除标志';

--
-- Name: COLUMN alipay_direct_app_capability.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_app_capability.creator IS '创建者ID';

--
-- Name: COLUMN alipay_direct_app_capability.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_app_capability.last_modifier IS '最后修改者ID';

--
-- Name: COLUMN alipay_direct_app_capability.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_app_capability.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN alipay_direct_app_capability.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_app_capability.version IS '乐观锁版本号';

--
-- Name: alipay_direct_app_key_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.alipay_direct_app_key_config (
    id bigint NOT NULL,
    mch_no character varying(64) NOT NULL,
    channel_mch_no character varying(64) NOT NULL,
    alipay_direct_app_id bigint,
    auth_type character varying(32),
    alipay_public_key text,
    private_key text,
    app_cert text,
    alipay_cert text,
    alipay_root_cert text,
    secret_key text,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    sandbox boolean DEFAULT false,
    server_url character varying(512)
);

--
-- Name: TABLE alipay_direct_app_key_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.alipay_direct_app_key_config IS '支付宝直连商户应用密钥配置';

--
-- Name: COLUMN alipay_direct_app_key_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_app_key_config.id IS '主键';

--
-- Name: COLUMN alipay_direct_app_key_config.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_app_key_config.mch_no IS '商户编号';

--
-- Name: COLUMN alipay_direct_app_key_config.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_app_key_config.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN alipay_direct_app_key_config.alipay_direct_app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_app_key_config.alipay_direct_app_id IS '关联应用 ID';

--
-- Name: COLUMN alipay_direct_app_key_config.auth_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_app_key_config.auth_type IS '认证类型';

--
-- Name: COLUMN alipay_direct_app_key_config.alipay_public_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_app_key_config.alipay_public_key IS '支付宝公钥';

--
-- Name: COLUMN alipay_direct_app_key_config.private_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_app_key_config.private_key IS '应用私钥';

--
-- Name: COLUMN alipay_direct_app_key_config.app_cert; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_app_key_config.app_cert IS '应用公钥证书';

--
-- Name: COLUMN alipay_direct_app_key_config.alipay_cert; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_app_key_config.alipay_cert IS '支付宝公钥证书';

--
-- Name: COLUMN alipay_direct_app_key_config.alipay_root_cert; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_app_key_config.alipay_root_cert IS '支付宝CA根证书';

--
-- Name: COLUMN alipay_direct_app_key_config.secret_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_app_key_config.secret_key IS 'AES通信密钥';

--
-- Name: COLUMN alipay_direct_app_key_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_app_key_config.creator IS '创建人';

--
-- Name: COLUMN alipay_direct_app_key_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_app_key_config.create_time IS '创建时间';

--
-- Name: COLUMN alipay_direct_app_key_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_app_key_config.last_modifier IS '最后修改人';

--
-- Name: COLUMN alipay_direct_app_key_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_app_key_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN alipay_direct_app_key_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_app_key_config.version IS '乐观锁版本号';

--
-- Name: COLUMN alipay_direct_app_key_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_app_key_config.deleted IS '逻辑删除标志';

--
-- Name: COLUMN alipay_direct_app_key_config.sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_app_key_config.sandbox IS '是否沙箱环境';

--
-- Name: COLUMN alipay_direct_app_key_config.server_url; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_app_key_config.server_url IS '网关地址';

--
-- Name: alipay_direct_channel_merchant; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.alipay_direct_channel_merchant (
    id bigint NOT NULL,
    mch_no character varying(64) NOT NULL,
    channel_mch_no character varying(64) NOT NULL,
    product character varying(32) NOT NULL,
    alipay_user_id character varying(64),
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    sandbox boolean DEFAULT false,
    qr_product_code character varying(32)
);

--
-- Name: TABLE alipay_direct_channel_merchant; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.alipay_direct_channel_merchant IS '支付宝直连通道商户绑定';

--
-- Name: COLUMN alipay_direct_channel_merchant.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_channel_merchant.id IS '主键';

--
-- Name: COLUMN alipay_direct_channel_merchant.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_channel_merchant.mch_no IS '商户编号';

--
-- Name: COLUMN alipay_direct_channel_merchant.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_channel_merchant.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN alipay_direct_channel_merchant.product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_channel_merchant.product IS '所属支付产品';

--
-- Name: COLUMN alipay_direct_channel_merchant.alipay_user_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_channel_merchant.alipay_user_id IS '支付宝商家识别码';

--
-- Name: COLUMN alipay_direct_channel_merchant.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_channel_merchant.creator IS '创建人';

--
-- Name: COLUMN alipay_direct_channel_merchant.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_channel_merchant.create_time IS '创建时间';

--
-- Name: COLUMN alipay_direct_channel_merchant.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_channel_merchant.last_modifier IS '最后修改人';

--
-- Name: COLUMN alipay_direct_channel_merchant.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_channel_merchant.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN alipay_direct_channel_merchant.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_channel_merchant.version IS '乐观锁版本号';

--
-- Name: COLUMN alipay_direct_channel_merchant.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_channel_merchant.deleted IS '逻辑删除标志';

--
-- Name: COLUMN alipay_direct_channel_merchant.sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_channel_merchant.sandbox IS '是否沙箱环境商户';

--
-- Name: COLUMN alipay_direct_channel_merchant.qr_product_code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_direct_channel_merchant.qr_product_code IS '扫码支付产品码';

--
-- Name: alipay_isv_alloc_receiver; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.alipay_isv_alloc_receiver (
    id bigint NOT NULL,
    mch_no character varying(64) NOT NULL,
    channel_mch_no character varying(64) NOT NULL,
    receiver_type character varying(32) NOT NULL,
    receiver_account character varying(256) NOT NULL,
    account_hash character varying(64) NOT NULL,
    receiver_name character varying(256),
    status character varying(32) NOT NULL,
    error_msg text,
    bind_time timestamp(6) with time zone,
    unbind_time timestamp(6) with time zone,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    alias character varying(50)
);

--
-- Name: TABLE alipay_isv_alloc_receiver; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.alipay_isv_alloc_receiver IS '支付宝服务商分账接收方';

--
-- Name: COLUMN alipay_isv_alloc_receiver.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_alloc_receiver.id IS '主键';

--
-- Name: COLUMN alipay_isv_alloc_receiver.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_alloc_receiver.mch_no IS '商户编号';

--
-- Name: COLUMN alipay_isv_alloc_receiver.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_alloc_receiver.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN alipay_isv_alloc_receiver.receiver_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_alloc_receiver.receiver_type IS '接收方类型';

--
-- Name: COLUMN alipay_isv_alloc_receiver.receiver_account; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_alloc_receiver.receiver_account IS '接收方账号';

--
-- Name: COLUMN alipay_isv_alloc_receiver.account_hash; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_alloc_receiver.account_hash IS '接收方账号SHA-256哈希';

--
-- Name: COLUMN alipay_isv_alloc_receiver.receiver_name; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_alloc_receiver.receiver_name IS '接收方名称';

--
-- Name: COLUMN alipay_isv_alloc_receiver.status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_alloc_receiver.status IS '绑定状态';

--
-- Name: COLUMN alipay_isv_alloc_receiver.error_msg; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_alloc_receiver.error_msg IS '最近一次绑定/解绑失败原因';

--
-- Name: COLUMN alipay_isv_alloc_receiver.bind_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_alloc_receiver.bind_time IS '绑定成功时间';

--
-- Name: COLUMN alipay_isv_alloc_receiver.unbind_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_alloc_receiver.unbind_time IS '解绑成功时间';

--
-- Name: COLUMN alipay_isv_alloc_receiver.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_alloc_receiver.creator IS '创建人';

--
-- Name: COLUMN alipay_isv_alloc_receiver.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_alloc_receiver.create_time IS '创建时间';

--
-- Name: COLUMN alipay_isv_alloc_receiver.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_alloc_receiver.last_modifier IS '最后修改人';

--
-- Name: COLUMN alipay_isv_alloc_receiver.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_alloc_receiver.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN alipay_isv_alloc_receiver.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_alloc_receiver.version IS '乐观锁版本号';

--
-- Name: COLUMN alipay_isv_alloc_receiver.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_alloc_receiver.deleted IS '逻辑删除标志';

--
-- Name: COLUMN alipay_isv_alloc_receiver.alias; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_alloc_receiver.alias IS '接收方别名';

--
-- Name: alipay_isv_app; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.alipay_isv_app (
    id bigint NOT NULL,
    app_name character varying(64),
    ali_app_id character varying(64),
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE alipay_isv_app; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.alipay_isv_app IS '支付宝服务商应用';

--
-- Name: COLUMN alipay_isv_app.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_app.id IS '主键';

--
-- Name: COLUMN alipay_isv_app.app_name; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_app.app_name IS '应用名称';

--
-- Name: COLUMN alipay_isv_app.ali_app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_app.ali_app_id IS '支付宝应用ID';

--
-- Name: COLUMN alipay_isv_app.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_app.creator IS '创建人';

--
-- Name: COLUMN alipay_isv_app.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_app.create_time IS '创建时间';

--
-- Name: COLUMN alipay_isv_app.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_app.last_modifier IS '最后修改人';

--
-- Name: COLUMN alipay_isv_app.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_app.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN alipay_isv_app.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_app.version IS '乐观锁版本号';

--
-- Name: COLUMN alipay_isv_app.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_app.deleted IS '逻辑删除标志';

--
-- Name: alipay_isv_app_key_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.alipay_isv_app_key_config (
    id bigint NOT NULL,
    alipay_isv_app_id bigint,
    auth_type character varying(32),
    alipay_public_key text,
    private_key text,
    app_cert text,
    alipay_cert text,
    alipay_root_cert text,
    secret_key text,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    server_url character varying(512)
);

--
-- Name: TABLE alipay_isv_app_key_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.alipay_isv_app_key_config IS '支付宝服务商应用密钥配置';

--
-- Name: COLUMN alipay_isv_app_key_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_app_key_config.id IS '主键';

--
-- Name: COLUMN alipay_isv_app_key_config.alipay_isv_app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_app_key_config.alipay_isv_app_id IS '支付宝服务商应用 ID';

--
-- Name: COLUMN alipay_isv_app_key_config.auth_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_app_key_config.auth_type IS '认证类型';

--
-- Name: COLUMN alipay_isv_app_key_config.alipay_public_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_app_key_config.alipay_public_key IS '支付宝公钥';

--
-- Name: COLUMN alipay_isv_app_key_config.private_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_app_key_config.private_key IS '应用私钥';

--
-- Name: COLUMN alipay_isv_app_key_config.app_cert; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_app_key_config.app_cert IS '应用公钥证书';

--
-- Name: COLUMN alipay_isv_app_key_config.alipay_cert; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_app_key_config.alipay_cert IS '支付宝公钥证书';

--
-- Name: COLUMN alipay_isv_app_key_config.alipay_root_cert; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_app_key_config.alipay_root_cert IS '支付宝CA根证书';

--
-- Name: COLUMN alipay_isv_app_key_config.secret_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_app_key_config.secret_key IS 'AES通信密钥';

--
-- Name: COLUMN alipay_isv_app_key_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_app_key_config.creator IS '创建人';

--
-- Name: COLUMN alipay_isv_app_key_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_app_key_config.create_time IS '创建时间';

--
-- Name: COLUMN alipay_isv_app_key_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_app_key_config.last_modifier IS '最后修改人';

--
-- Name: COLUMN alipay_isv_app_key_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_app_key_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN alipay_isv_app_key_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_app_key_config.version IS '乐观锁版本号';

--
-- Name: COLUMN alipay_isv_app_key_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_app_key_config.deleted IS '逻辑删除标志';

--
-- Name: COLUMN alipay_isv_app_key_config.server_url; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_app_key_config.server_url IS '网关地址';

--
-- Name: alipay_isv_channel_merchant; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.alipay_isv_channel_merchant (
    id bigint NOT NULL,
    mch_no character varying(64) NOT NULL,
    channel_mch_no character varying(64) NOT NULL,
    product character varying(32) NOT NULL,
    isv_app_id bigint,
    alipay_user_id character varying(64),
    app_auth_token character varying(128),
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    qr_product_code character varying(32)
);

--
-- Name: TABLE alipay_isv_channel_merchant; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.alipay_isv_channel_merchant IS '支付宝服务商通道商户绑定';

--
-- Name: COLUMN alipay_isv_channel_merchant.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_channel_merchant.id IS '主键';

--
-- Name: COLUMN alipay_isv_channel_merchant.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_channel_merchant.mch_no IS '商户编号';

--
-- Name: COLUMN alipay_isv_channel_merchant.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_channel_merchant.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN alipay_isv_channel_merchant.product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_channel_merchant.product IS '所属支付产品';

--
-- Name: COLUMN alipay_isv_channel_merchant.isv_app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_channel_merchant.isv_app_id IS '关联服务商应用 ID';

--
-- Name: COLUMN alipay_isv_channel_merchant.alipay_user_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_channel_merchant.alipay_user_id IS '子商户支付宝识别码';

--
-- Name: COLUMN alipay_isv_channel_merchant.app_auth_token; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_channel_merchant.app_auth_token IS '应用授权令牌';

--
-- Name: COLUMN alipay_isv_channel_merchant.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_channel_merchant.creator IS '创建人';

--
-- Name: COLUMN alipay_isv_channel_merchant.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_channel_merchant.create_time IS '创建时间';

--
-- Name: COLUMN alipay_isv_channel_merchant.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_channel_merchant.last_modifier IS '最后修改人';

--
-- Name: COLUMN alipay_isv_channel_merchant.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_channel_merchant.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN alipay_isv_channel_merchant.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_channel_merchant.version IS '乐观锁版本号';

--
-- Name: COLUMN alipay_isv_channel_merchant.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_channel_merchant.deleted IS '逻辑删除标志';

--
-- Name: COLUMN alipay_isv_channel_merchant.qr_product_code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_isv_channel_merchant.qr_product_code IS '扫码支付产品码';

--
-- Name: alipay_transfer_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.alipay_transfer_config (
    id bigint NOT NULL,
    mch_no character varying(64) NOT NULL,
    channel_mch_no character varying(64) NOT NULL,
    transfer_app_ref_id bigint NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE alipay_transfer_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.alipay_transfer_config IS '支付宝转账配置';

--
-- Name: COLUMN alipay_transfer_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_transfer_config.id IS '主键';

--
-- Name: COLUMN alipay_transfer_config.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_transfer_config.mch_no IS '商户编号';

--
-- Name: COLUMN alipay_transfer_config.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_transfer_config.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN alipay_transfer_config.transfer_app_ref_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_transfer_config.transfer_app_ref_id IS '转账转出应用引用';

--
-- Name: COLUMN alipay_transfer_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_transfer_config.creator IS '创建人ID';

--
-- Name: COLUMN alipay_transfer_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_transfer_config.create_time IS '创建时间';

--
-- Name: COLUMN alipay_transfer_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_transfer_config.last_modifier IS '最后修改人ID';

--
-- Name: COLUMN alipay_transfer_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_transfer_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN alipay_transfer_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_transfer_config.version IS '乐观锁版本号';

--
-- Name: COLUMN alipay_transfer_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_transfer_config.deleted IS '逻辑删除标志';

--
-- Name: alipay_transfer_scene_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.alipay_transfer_scene_config (
    id bigint NOT NULL,
    mch_no character varying(64) NOT NULL,
    channel_mch_no character varying(64) NOT NULL,
    scene_name character varying(64) NOT NULL,
    enabled boolean DEFAULT false NOT NULL,
    is_default boolean DEFAULT false NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE alipay_transfer_scene_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.alipay_transfer_scene_config IS '支付宝转账场景配置';

--
-- Name: COLUMN alipay_transfer_scene_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_transfer_scene_config.id IS '主键';

--
-- Name: COLUMN alipay_transfer_scene_config.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_transfer_scene_config.mch_no IS '商户编号';

--
-- Name: COLUMN alipay_transfer_scene_config.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_transfer_scene_config.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN alipay_transfer_scene_config.scene_name; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_transfer_scene_config.scene_name IS '转账场景名称';

--
-- Name: COLUMN alipay_transfer_scene_config.enabled; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_transfer_scene_config.enabled IS '是否启用';

--
-- Name: COLUMN alipay_transfer_scene_config.is_default; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_transfer_scene_config.is_default IS '是否默认场景';

--
-- Name: COLUMN alipay_transfer_scene_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_transfer_scene_config.creator IS '创建人ID';

--
-- Name: COLUMN alipay_transfer_scene_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_transfer_scene_config.create_time IS '创建时间';

--
-- Name: COLUMN alipay_transfer_scene_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_transfer_scene_config.last_modifier IS '最后修改人ID';

--
-- Name: COLUMN alipay_transfer_scene_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_transfer_scene_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN alipay_transfer_scene_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_transfer_scene_config.version IS '乐观锁版本号';

--
-- Name: COLUMN alipay_transfer_scene_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.alipay_transfer_scene_config.deleted IS '逻辑删除标志';

--
-- Name: baofu_direct_key_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.baofu_direct_key_config (
    id bigint NOT NULL,
    mch_no character varying(64),
    channel_mch_no character varying(64),
    mer_id character varying(64),
    ter_id character varying(64),
    sub_mch_id character varying(64),
    merchant_cert_pfx text,
    merchant_cert_password text,
    platform_cert text,
    sandbox boolean DEFAULT false,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE baofu_direct_key_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.baofu_direct_key_config IS '宝付直连配置';

--
-- Name: COLUMN baofu_direct_key_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.baofu_direct_key_config.id IS '主键';

--
-- Name: COLUMN baofu_direct_key_config.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.baofu_direct_key_config.mch_no IS '商户编号';

--
-- Name: COLUMN baofu_direct_key_config.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.baofu_direct_key_config.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN baofu_direct_key_config.mer_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.baofu_direct_key_config.mer_id IS '宝付商户号';

--
-- Name: COLUMN baofu_direct_key_config.ter_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.baofu_direct_key_config.ter_id IS '宝付终端号';

--
-- Name: COLUMN baofu_direct_key_config.sub_mch_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.baofu_direct_key_config.sub_mch_id IS '聚合交易商户号';

--
-- Name: COLUMN baofu_direct_key_config.merchant_cert_pfx; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.baofu_direct_key_config.merchant_cert_pfx IS '商户证书pfx';

--
-- Name: COLUMN baofu_direct_key_config.merchant_cert_password; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.baofu_direct_key_config.merchant_cert_password IS '商户证书密码';

--
-- Name: COLUMN baofu_direct_key_config.platform_cert; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.baofu_direct_key_config.platform_cert IS '宝付平台证书';

--
-- Name: COLUMN baofu_direct_key_config.sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.baofu_direct_key_config.sandbox IS '是否沙箱环境';

--
-- Name: COLUMN baofu_direct_key_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.baofu_direct_key_config.creator IS '创建者ID';

--
-- Name: COLUMN baofu_direct_key_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.baofu_direct_key_config.create_time IS '创建时间';

--
-- Name: COLUMN baofu_direct_key_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.baofu_direct_key_config.last_modifier IS '最后修改者ID';

--
-- Name: COLUMN baofu_direct_key_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.baofu_direct_key_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN baofu_direct_key_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.baofu_direct_key_config.version IS '版本号';

--
-- Name: COLUMN baofu_direct_key_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.baofu_direct_key_config.deleted IS '删除标志';

--
-- Name: base_area; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.base_area (
    code character varying(6) NOT NULL,
    name character varying(60) NOT NULL,
    city_code character varying(4) NOT NULL
);

--
-- Name: TABLE base_area; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.base_area IS '县区表';

--
-- Name: COLUMN base_area.code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.base_area.code IS '区域编码';

--
-- Name: COLUMN base_area.name; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.base_area.name IS '区域名称';

--
-- Name: COLUMN base_area.city_code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.base_area.city_code IS '城市编码';

--
-- Name: base_city; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.base_city (
    code character varying(4) NOT NULL,
    name character varying(60) NOT NULL,
    province_code character varying(2) NOT NULL
);

--
-- Name: TABLE base_city; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.base_city IS '城市表';

--
-- Name: COLUMN base_city.code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.base_city.code IS '城市编码';

--
-- Name: COLUMN base_city.name; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.base_city.name IS '城市名称';

--
-- Name: COLUMN base_city.province_code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.base_city.province_code IS '省份编码';

--
-- Name: base_province; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.base_province (
    code character varying(2) NOT NULL,
    name character varying(30) NOT NULL
);

--
-- Name: TABLE base_province; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.base_province IS '省份表';

--
-- Name: COLUMN base_province.code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.base_province.code IS '省份编码';

--
-- Name: COLUMN base_province.name; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.base_province.name IS '省份名称';

--
-- Name: base_street; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.base_street (
    code character varying(9) NOT NULL,
    name character varying(60) NOT NULL,
    area_code character varying(6) NOT NULL
);

--
-- Name: TABLE base_street; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.base_street IS '街道表';

--
-- Name: COLUMN base_street.code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.base_street.code IS '编码';

--
-- Name: COLUMN base_street.name; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.base_street.name IS '街道名称';

--
-- Name: COLUMN base_street.area_code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.base_street.area_code IS '县区编码';

--
-- Name: base_user_protocol; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.base_user_protocol (
    id bigint NOT NULL,
    name character varying(100) NOT NULL,
    show_name character varying(100),
    type character varying(50) NOT NULL,
    client_type character varying(50) NOT NULL,
    default_protocol boolean DEFAULT false NOT NULL,
    default_language character varying(10) DEFAULT 'zh-CN'::character varying NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE base_user_protocol; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.base_user_protocol IS '用户协议';

--
-- Name: COLUMN base_user_protocol.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.base_user_protocol.id IS '主键';

--
-- Name: COLUMN base_user_protocol.name; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.base_user_protocol.name IS '名称';

--
-- Name: COLUMN base_user_protocol.show_name; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.base_user_protocol.show_name IS '显示名称';

--
-- Name: COLUMN base_user_protocol.type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.base_user_protocol.type IS '协议类型';

--
-- Name: COLUMN base_user_protocol.client_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.base_user_protocol.client_type IS '端类型';

--
-- Name: COLUMN base_user_protocol.default_protocol; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.base_user_protocol.default_protocol IS '是否默认协议';

--
-- Name: COLUMN base_user_protocol.default_language; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.base_user_protocol.default_language IS '默认语言';

--
-- Name: COLUMN base_user_protocol.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.base_user_protocol.creator IS '创建者ID';

--
-- Name: COLUMN base_user_protocol.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.base_user_protocol.create_time IS '创建时间';

--
-- Name: COLUMN base_user_protocol.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.base_user_protocol.last_modifier IS '最后修改ID';

--
-- Name: COLUMN base_user_protocol.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.base_user_protocol.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN base_user_protocol.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.base_user_protocol.version IS '乐观锁版本号';

--
-- Name: COLUMN base_user_protocol.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.base_user_protocol.deleted IS '逻辑删除标志';

--
-- Name: base_user_protocol_item; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.base_user_protocol_item (
    id bigint NOT NULL,
    protocol_id bigint NOT NULL,
    sort_no double precision,
    content text NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE base_user_protocol_item; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.base_user_protocol_item IS '用户协议条款项';

--
-- Name: COLUMN base_user_protocol_item.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.base_user_protocol_item.id IS '主键';

--
-- Name: COLUMN base_user_protocol_item.protocol_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.base_user_protocol_item.protocol_id IS '协议ID';

--
-- Name: COLUMN base_user_protocol_item.sort_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.base_user_protocol_item.sort_no IS '排序号';

--
-- Name: COLUMN base_user_protocol_item.content; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.base_user_protocol_item.content IS '协议内容';

--
-- Name: COLUMN base_user_protocol_item.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.base_user_protocol_item.creator IS '创建者ID';

--
-- Name: COLUMN base_user_protocol_item.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.base_user_protocol_item.create_time IS '创建时间';

--
-- Name: COLUMN base_user_protocol_item.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.base_user_protocol_item.last_modifier IS '最后修改ID';

--
-- Name: COLUMN base_user_protocol_item.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.base_user_protocol_item.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN base_user_protocol_item.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.base_user_protocol_item.version IS '版本号, 使用乐观锁';

--
-- Name: COLUMN base_user_protocol_item.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.base_user_protocol_item.deleted IS '逻辑删除标志';

--
-- Name: base_user_protocol_version; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.base_user_protocol_version (
    id bigint NOT NULL,
    protocol_id bigint NOT NULL,
    language character varying(10) NOT NULL,
    version_no integer,
    version_label character varying(32),
    title character varying(200) NOT NULL,
    content text NOT NULL,
    content_html text,
    content_format character varying(20) DEFAULT 'MARKDOWN'::character varying,
    status character varying(32) DEFAULT 'DRAFT'::character varying NOT NULL,
    effective_time timestamp(6) with time zone,
    summary character varying(500),
    creator bigint,
    create_time timestamp(6) with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE base_user_protocol_version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.base_user_protocol_version IS '用户协议版本';

--
-- Name: COLUMN base_user_protocol_version.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.base_user_protocol_version.id IS '主键';

--
-- Name: COLUMN base_user_protocol_version.protocol_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.base_user_protocol_version.protocol_id IS '协议ID';

--
-- Name: COLUMN base_user_protocol_version.language; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.base_user_protocol_version.language IS '语言';

--
-- Name: COLUMN base_user_protocol_version.version_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.base_user_protocol_version.version_no IS '版本号';

--
-- Name: COLUMN base_user_protocol_version.version_label; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.base_user_protocol_version.version_label IS '版本标签, 如 v1.0.0';

--
-- Name: COLUMN base_user_protocol_version.title; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.base_user_protocol_version.title IS '标题';

--
-- Name: COLUMN base_user_protocol_version.content; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.base_user_protocol_version.content IS '协议内容';

--
-- Name: COLUMN base_user_protocol_version.content_html; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.base_user_protocol_version.content_html IS '渲染后的HTML';

--
-- Name: COLUMN base_user_protocol_version.content_format; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.base_user_protocol_version.content_format IS '内容格式';

--
-- Name: COLUMN base_user_protocol_version.status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.base_user_protocol_version.status IS '状态';

--
-- Name: COLUMN base_user_protocol_version.effective_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.base_user_protocol_version.effective_time IS '生效时间';

--
-- Name: COLUMN base_user_protocol_version.summary; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.base_user_protocol_version.summary IS '变更说明';

--
-- Name: COLUMN base_user_protocol_version.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.base_user_protocol_version.creator IS '创建者ID';

--
-- Name: COLUMN base_user_protocol_version.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.base_user_protocol_version.create_time IS '创建时间';

--
-- Name: COLUMN base_user_protocol_version.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.base_user_protocol_version.last_modifier IS '最后修改ID';

--
-- Name: COLUMN base_user_protocol_version.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.base_user_protocol_version.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN base_user_protocol_version.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.base_user_protocol_version.version IS '乐观锁版本号';

--
-- Name: COLUMN base_user_protocol_version.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.base_user_protocol_version.deleted IS '逻辑删除标志';

--
-- Name: cpcn_direct_key_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.cpcn_direct_key_config (
    id bigint NOT NULL,
    mch_no character varying(64),
    channel_mch_no character varying(64),
    institution_id character varying(64),
    gateway_url character varying(255),
    appoint_merchant_ids character varying(512),
    merchant_cert_pfx text,
    merchant_cert_password character varying(255),
    platform_cert text,
    sandbox boolean DEFAULT false,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE cpcn_direct_key_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.cpcn_direct_key_config IS '中金直连配置';

--
-- Name: COLUMN cpcn_direct_key_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.cpcn_direct_key_config.id IS '主键';

--
-- Name: COLUMN cpcn_direct_key_config.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.cpcn_direct_key_config.mch_no IS '商户编号';

--
-- Name: COLUMN cpcn_direct_key_config.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.cpcn_direct_key_config.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN cpcn_direct_key_config.institution_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.cpcn_direct_key_config.institution_id IS '中金机构编号';

--
-- Name: COLUMN cpcn_direct_key_config.gateway_url; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.cpcn_direct_key_config.gateway_url IS '中金网关地址';

--
-- Name: COLUMN cpcn_direct_key_config.appoint_merchant_ids; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.cpcn_direct_key_config.appoint_merchant_ids IS '指定分账子商户号';

--
-- Name: COLUMN cpcn_direct_key_config.merchant_cert_pfx; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.cpcn_direct_key_config.merchant_cert_pfx IS '商户证书pfx';

--
-- Name: COLUMN cpcn_direct_key_config.merchant_cert_password; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.cpcn_direct_key_config.merchant_cert_password IS '商户证书密码';

--
-- Name: COLUMN cpcn_direct_key_config.platform_cert; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.cpcn_direct_key_config.platform_cert IS '中金平台证书';

--
-- Name: COLUMN cpcn_direct_key_config.sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.cpcn_direct_key_config.sandbox IS '是否沙箱环境';

--
-- Name: COLUMN cpcn_direct_key_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.cpcn_direct_key_config.creator IS '创建者ID';

--
-- Name: COLUMN cpcn_direct_key_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.cpcn_direct_key_config.create_time IS '创建时间';

--
-- Name: COLUMN cpcn_direct_key_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.cpcn_direct_key_config.last_modifier IS '最后修改者ID';

--
-- Name: COLUMN cpcn_direct_key_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.cpcn_direct_key_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN cpcn_direct_key_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.cpcn_direct_key_config.version IS '版本号';

--
-- Name: COLUMN cpcn_direct_key_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.cpcn_direct_key_config.deleted IS '删除标志';

--
-- Name: device_channel_terminal; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.device_channel_terminal (
    id bigint NOT NULL,
    channel_mch_no character varying(64) NOT NULL,
    product character varying(64) NOT NULL,
    channel character varying(64) NOT NULL,
    type character varying(32) NOT NULL,
    name character varying(100) NOT NULL,
    out_terminal_no character varying(64),
    status character varying(32) DEFAULT 'init'::character varying NOT NULL,
    error_msg character varying(255),
    remark character varying(255),
    mch_no character varying(64) NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    extra text
);

--
-- Name: TABLE device_channel_terminal; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.device_channel_terminal IS '通道终端台账';

--
-- Name: COLUMN device_channel_terminal.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_channel_terminal.id IS '主键';

--
-- Name: COLUMN device_channel_terminal.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_channel_terminal.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN device_channel_terminal.product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_channel_terminal.product IS '所属支付产品';

--
-- Name: COLUMN device_channel_terminal.channel; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_channel_terminal.channel IS '所属通道编码';

--
-- Name: COLUMN device_channel_terminal.type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_channel_terminal.type IS '报送类型';

--
-- Name: COLUMN device_channel_terminal.name; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_channel_terminal.name IS '终端名称';

--
-- Name: COLUMN device_channel_terminal.out_terminal_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_channel_terminal.out_terminal_no IS '通道侧终端号';

--
-- Name: COLUMN device_channel_terminal.status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_channel_terminal.status IS '登记状态';

--
-- Name: COLUMN device_channel_terminal.error_msg; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_channel_terminal.error_msg IS '错误信息';

--
-- Name: COLUMN device_channel_terminal.remark; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_channel_terminal.remark IS '备注';

--
-- Name: COLUMN device_channel_terminal.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_channel_terminal.mch_no IS '商户编号';

--
-- Name: COLUMN device_channel_terminal.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_channel_terminal.creator IS '创建者ID';

--
-- Name: COLUMN device_channel_terminal.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_channel_terminal.create_time IS '创建时间';

--
-- Name: COLUMN device_channel_terminal.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_channel_terminal.last_modifier IS '最后修改者ID';

--
-- Name: COLUMN device_channel_terminal.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_channel_terminal.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN device_channel_terminal.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_channel_terminal.version IS '乐观锁版本号';

--
-- Name: COLUMN device_channel_terminal.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_channel_terminal.deleted IS '删除标志';

--
-- Name: COLUMN device_channel_terminal.extra; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_channel_terminal.extra IS '通道报备参数';

--
-- Name: device_mch_app_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.device_mch_app_config (
    id bigint NOT NULL,
    mch_no character varying(64) NOT NULL,
    app_id character varying(64) NOT NULL,
    broadcast_enable boolean DEFAULT true NOT NULL,
    print_enable boolean DEFAULT true NOT NULL,
    template_code character varying(32) DEFAULT 'standard'::character varying NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone DEFAULT now(),
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE device_mch_app_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.device_mch_app_config IS '商户应用设备联动配置';

--
-- Name: COLUMN device_mch_app_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_mch_app_config.id IS '主键';

--
-- Name: COLUMN device_mch_app_config.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_mch_app_config.mch_no IS '所属商户编号';

--
-- Name: COLUMN device_mch_app_config.app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_mch_app_config.app_id IS '应用号';

--
-- Name: COLUMN device_mch_app_config.broadcast_enable; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_mch_app_config.broadcast_enable IS '是否播报';

--
-- Name: COLUMN device_mch_app_config.print_enable; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_mch_app_config.print_enable IS '是否允许打印';

--
-- Name: COLUMN device_mch_app_config.template_code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_mch_app_config.template_code IS '打印版式代码';

--
-- Name: COLUMN device_mch_app_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_mch_app_config.creator IS '创建者ID';

--
-- Name: COLUMN device_mch_app_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_mch_app_config.create_time IS '创建时间';

--
-- Name: COLUMN device_mch_app_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_mch_app_config.last_modifier IS '最后修改者ID';

--
-- Name: COLUMN device_mch_app_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_mch_app_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN device_mch_app_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_mch_app_config.version IS '版本号';

--
-- Name: COLUMN device_mch_app_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_mch_app_config.deleted IS '删除标志';

--
-- Name: device_qr_code; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.device_qr_code (
    id bigint NOT NULL,
    code character varying(64) NOT NULL,
    name character varying(100),
    batch_no character varying(64),
    mch_no character varying(64),
    app_id character varying(64),
    program_type character varying(20) DEFAULT 'h5'::character varying NOT NULL,
    amount_type character varying(20) NOT NULL,
    fixed_amount bigint,
    status character varying(32) NOT NULL,
    remark character varying(500),
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    store_no character varying(64)
);

--
-- Name: TABLE device_qr_code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.device_qr_code IS '支付码牌';

--
-- Name: COLUMN device_qr_code.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_qr_code.id IS '主键';

--
-- Name: COLUMN device_qr_code.code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_qr_code.code IS '码牌编码';

--
-- Name: COLUMN device_qr_code.name; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_qr_code.name IS '码牌名称';

--
-- Name: COLUMN device_qr_code.batch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_qr_code.batch_no IS '批次号';

--
-- Name: COLUMN device_qr_code.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_qr_code.mch_no IS '所属商户编号';

--
-- Name: COLUMN device_qr_code.app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_qr_code.app_id IS '关联应用号';

--
-- Name: COLUMN device_qr_code.program_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_qr_code.program_type IS '落地程序类型';

--
-- Name: COLUMN device_qr_code.amount_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_qr_code.amount_type IS '金额类型';

--
-- Name: COLUMN device_qr_code.fixed_amount; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_qr_code.fixed_amount IS '固定金额';

--
-- Name: COLUMN device_qr_code.status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_qr_code.status IS '状态';

--
-- Name: COLUMN device_qr_code.remark; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_qr_code.remark IS '备注';

--
-- Name: COLUMN device_qr_code.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_qr_code.creator IS '创建者ID';

--
-- Name: COLUMN device_qr_code.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_qr_code.create_time IS '创建时间';

--
-- Name: COLUMN device_qr_code.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_qr_code.last_modifier IS '最后修改者ID';

--
-- Name: COLUMN device_qr_code.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_qr_code.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN device_qr_code.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_qr_code.version IS '版本号';

--
-- Name: COLUMN device_qr_code.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_qr_code.deleted IS '逻辑删除标识';

--
-- Name: COLUMN device_qr_code.store_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_qr_code.store_no IS '绑定门店号';

--
-- Name: device_terminal; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.device_terminal (
    id bigint NOT NULL,
    terminal_no character varying(32) NOT NULL,
    name character varying(100) NOT NULL,
    store_no character varying(64),
    enable boolean DEFAULT true NOT NULL,
    remark character varying(255),
    mch_no character varying(64) NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    default_terminal boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE device_terminal; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.device_terminal IS '商户终端';

--
-- Name: COLUMN device_terminal.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_terminal.id IS '主键';

--
-- Name: COLUMN device_terminal.terminal_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_terminal.terminal_no IS '商户终端编码';

--
-- Name: COLUMN device_terminal.name; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_terminal.name IS '终端名称';

--
-- Name: COLUMN device_terminal.store_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_terminal.store_no IS '绑定门店号';

--
-- Name: COLUMN device_terminal.enable; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_terminal.enable IS '是否启用';

--
-- Name: COLUMN device_terminal.remark; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_terminal.remark IS '备注';

--
-- Name: COLUMN device_terminal.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_terminal.mch_no IS '商户编号';

--
-- Name: COLUMN device_terminal.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_terminal.creator IS '创建者ID';

--
-- Name: COLUMN device_terminal.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_terminal.create_time IS '创建时间';

--
-- Name: COLUMN device_terminal.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_terminal.last_modifier IS '最后修改者ID';

--
-- Name: COLUMN device_terminal.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_terminal.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN device_terminal.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_terminal.version IS '乐观锁版本号';

--
-- Name: COLUMN device_terminal.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_terminal.deleted IS '删除标志';

--
-- Name: COLUMN device_terminal.default_terminal; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_terminal.default_terminal IS '是否门店默认终端';

--
-- Name: device_terminal_channel_bind; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.device_terminal_channel_bind (
    id bigint NOT NULL,
    system_terminal_no character varying(32) NOT NULL,
    channel_terminal_id bigint NOT NULL,
    mch_no character varying(64) NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    channel_mch_no character varying(64),
    channel character varying(32),
    type character varying(32)
);

--
-- Name: TABLE device_terminal_channel_bind; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.device_terminal_channel_bind IS '商户终端与通道终端多对多绑定';

--
-- Name: COLUMN device_terminal_channel_bind.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_terminal_channel_bind.id IS '主键';

--
-- Name: COLUMN device_terminal_channel_bind.system_terminal_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_terminal_channel_bind.system_terminal_no IS '商户终端编码';

--
-- Name: COLUMN device_terminal_channel_bind.channel_terminal_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_terminal_channel_bind.channel_terminal_id IS '通道终端主键';

--
-- Name: COLUMN device_terminal_channel_bind.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_terminal_channel_bind.mch_no IS '商户编号';

--
-- Name: COLUMN device_terminal_channel_bind.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_terminal_channel_bind.creator IS '创建者ID';

--
-- Name: COLUMN device_terminal_channel_bind.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_terminal_channel_bind.create_time IS '创建时间';

--
-- Name: COLUMN device_terminal_channel_bind.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_terminal_channel_bind.last_modifier IS '最后修改者ID';

--
-- Name: COLUMN device_terminal_channel_bind.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_terminal_channel_bind.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN device_terminal_channel_bind.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_terminal_channel_bind.version IS '乐观锁版本号';

--
-- Name: COLUMN device_terminal_channel_bind.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_terminal_channel_bind.deleted IS '删除标志';

--
-- Name: COLUMN device_terminal_channel_bind.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_terminal_channel_bind.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN device_terminal_channel_bind.channel; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_terminal_channel_bind.channel IS '通道编码';

--
-- Name: COLUMN device_terminal_channel_bind.type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_terminal_channel_bind.type IS '报送类型';

--
-- Name: device_virtual; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.device_virtual (
    id bigint NOT NULL,
    name character varying(128),
    device_no character varying(64),
    batch_no character varying(64),
    mch_no character varying(64),
    app_id character varying(64),
    store_no character varying(32),
    enable boolean DEFAULT true NOT NULL,
    secret character varying(64),
    last_pay_ack_time timestamp(6) with time zone,
    last_pay_ack_msg_id character varying(64),
    last_pay_ack_ok boolean,
    last_online_time timestamp(6) with time zone,
    creator bigint,
    create_time timestamp(6) with time zone DEFAULT now(),
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    activated_time timestamp(6) with time zone
);

--
-- Name: TABLE device_virtual; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.device_virtual IS '虚拟设备';

--
-- Name: COLUMN device_virtual.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_virtual.id IS '主键';

--
-- Name: COLUMN device_virtual.name; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_virtual.name IS '设备名称';

--
-- Name: COLUMN device_virtual.device_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_virtual.device_no IS '设备号';

--
-- Name: COLUMN device_virtual.batch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_virtual.batch_no IS '批次号';

--
-- Name: COLUMN device_virtual.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_virtual.mch_no IS '所属商户编号';

--
-- Name: COLUMN device_virtual.app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_virtual.app_id IS '关联应用号';

--
-- Name: COLUMN device_virtual.store_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_virtual.store_no IS '使用门店号';

--
-- Name: COLUMN device_virtual.enable; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_virtual.enable IS '是否启用';

--
-- Name: COLUMN device_virtual.secret; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_virtual.secret IS '播报加密密钥';

--
-- Name: COLUMN device_virtual.last_pay_ack_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_virtual.last_pay_ack_time IS '最近一次收款播报回执时间';

--
-- Name: COLUMN device_virtual.last_pay_ack_msg_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_virtual.last_pay_ack_msg_id IS '最近一次收款播报回执消息ID';

--
-- Name: COLUMN device_virtual.last_pay_ack_ok; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_virtual.last_pay_ack_ok IS '最近一次收款播报回执结果';

--
-- Name: COLUMN device_virtual.last_online_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_virtual.last_online_time IS '设备最后在线时间';

--
-- Name: COLUMN device_virtual.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_virtual.creator IS '创建者ID';

--
-- Name: COLUMN device_virtual.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_virtual.create_time IS '创建时间';

--
-- Name: COLUMN device_virtual.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_virtual.last_modifier IS '最后修改者ID';

--
-- Name: COLUMN device_virtual.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_virtual.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN device_virtual.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_virtual.version IS '版本号';

--
-- Name: COLUMN device_virtual.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_virtual.deleted IS '删除标志';

--
-- Name: COLUMN device_virtual.activated_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.device_virtual.activated_time IS '最近一次成功激活时间';

--
-- Name: dougong_isv_channel_merchant; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.dougong_isv_channel_merchant (
    id bigint NOT NULL,
    mch_no character varying(64) NOT NULL,
    channel_mch_no character varying(64) NOT NULL,
    product character varying(32) NOT NULL,
    merchant_no character varying(64) NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE dougong_isv_channel_merchant; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.dougong_isv_channel_merchant IS '斗拱通道商户绑定';

--
-- Name: COLUMN dougong_isv_channel_merchant.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dougong_isv_channel_merchant.id IS '主键';

--
-- Name: COLUMN dougong_isv_channel_merchant.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dougong_isv_channel_merchant.mch_no IS '商户编号';

--
-- Name: COLUMN dougong_isv_channel_merchant.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dougong_isv_channel_merchant.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN dougong_isv_channel_merchant.product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dougong_isv_channel_merchant.product IS '产品编码';

--
-- Name: COLUMN dougong_isv_channel_merchant.merchant_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dougong_isv_channel_merchant.merchant_no IS '汇付商户号';

--
-- Name: COLUMN dougong_isv_channel_merchant.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dougong_isv_channel_merchant.creator IS '创建人ID';

--
-- Name: COLUMN dougong_isv_channel_merchant.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dougong_isv_channel_merchant.create_time IS '创建时间';

--
-- Name: COLUMN dougong_isv_channel_merchant.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dougong_isv_channel_merchant.last_modifier IS '最后修改人ID';

--
-- Name: COLUMN dougong_isv_channel_merchant.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dougong_isv_channel_merchant.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN dougong_isv_channel_merchant.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dougong_isv_channel_merchant.version IS '乐观锁版本号';

--
-- Name: COLUMN dougong_isv_channel_merchant.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dougong_isv_channel_merchant.deleted IS '逻辑删除标志';

--
-- Name: dougong_isv_key_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.dougong_isv_key_config (
    id bigint NOT NULL,
    product character varying(32) NOT NULL,
    sys_id character varying(64),
    product_id character varying(64),
    private_key text,
    dg_public_key text,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE dougong_isv_key_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.dougong_isv_key_config IS '斗拱服务商密钥配置';

--
-- Name: COLUMN dougong_isv_key_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dougong_isv_key_config.id IS '主键';

--
-- Name: COLUMN dougong_isv_key_config.product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dougong_isv_key_config.product IS '产品编码';

--
-- Name: COLUMN dougong_isv_key_config.sys_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dougong_isv_key_config.sys_id IS '服务商系统ID';

--
-- Name: COLUMN dougong_isv_key_config.product_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dougong_isv_key_config.product_id IS '汇付产品号';

--
-- Name: COLUMN dougong_isv_key_config.private_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dougong_isv_key_config.private_key IS '商户RSA私钥';

--
-- Name: COLUMN dougong_isv_key_config.dg_public_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dougong_isv_key_config.dg_public_key IS '斗拱RSA公钥';

--
-- Name: COLUMN dougong_isv_key_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dougong_isv_key_config.creator IS '创建人ID';

--
-- Name: COLUMN dougong_isv_key_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dougong_isv_key_config.create_time IS '创建时间';

--
-- Name: COLUMN dougong_isv_key_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dougong_isv_key_config.last_modifier IS '最后修改人ID';

--
-- Name: COLUMN dougong_isv_key_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dougong_isv_key_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN dougong_isv_key_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dougong_isv_key_config.version IS '乐观锁版本号';

--
-- Name: COLUMN dougong_isv_key_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dougong_isv_key_config.deleted IS '逻辑删除标志';

--
-- Name: douyin_direct_alloc_receiver; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.douyin_direct_alloc_receiver (
    id bigint NOT NULL,
    mch_no character varying(64) NOT NULL,
    channel_mch_no character varying(64) NOT NULL,
    receiver_type character varying(32) NOT NULL,
    receiver_account character varying(256) NOT NULL,
    account_hash character varying(64) NOT NULL,
    receiver_name character varying(256),
    relation_type character varying(32) NOT NULL,
    custom_relation character varying(64),
    channel_app_id character varying(64) NOT NULL,
    status character varying(32) NOT NULL,
    error_msg text,
    bind_time timestamp(6) with time zone,
    unbind_time timestamp(6) with time zone,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    alias character varying(50)
);

--
-- Name: TABLE douyin_direct_alloc_receiver; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.douyin_direct_alloc_receiver IS '抖音直连分账接收方';

--
-- Name: COLUMN douyin_direct_alloc_receiver.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.douyin_direct_alloc_receiver.id IS '主键';

--
-- Name: COLUMN douyin_direct_alloc_receiver.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.douyin_direct_alloc_receiver.mch_no IS '商户编号';

--
-- Name: COLUMN douyin_direct_alloc_receiver.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.douyin_direct_alloc_receiver.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN douyin_direct_alloc_receiver.receiver_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.douyin_direct_alloc_receiver.receiver_type IS '接收方类型';

--
-- Name: COLUMN douyin_direct_alloc_receiver.receiver_account; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.douyin_direct_alloc_receiver.receiver_account IS '接收方账号';

--
-- Name: COLUMN douyin_direct_alloc_receiver.account_hash; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.douyin_direct_alloc_receiver.account_hash IS '接收方账号SHA-256哈希';

--
-- Name: COLUMN douyin_direct_alloc_receiver.receiver_name; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.douyin_direct_alloc_receiver.receiver_name IS '接收方名称';

--
-- Name: COLUMN douyin_direct_alloc_receiver.relation_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.douyin_direct_alloc_receiver.relation_type IS '分账关系类型';

--
-- Name: COLUMN douyin_direct_alloc_receiver.custom_relation; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.douyin_direct_alloc_receiver.custom_relation IS '自定义分账关系名';

--
-- Name: COLUMN douyin_direct_alloc_receiver.channel_app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.douyin_direct_alloc_receiver.channel_app_id IS '商户档抖音应用appid';

--
-- Name: COLUMN douyin_direct_alloc_receiver.status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.douyin_direct_alloc_receiver.status IS '绑定状态';

--
-- Name: COLUMN douyin_direct_alloc_receiver.error_msg; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.douyin_direct_alloc_receiver.error_msg IS '最近一次绑定/解绑失败原因';

--
-- Name: COLUMN douyin_direct_alloc_receiver.bind_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.douyin_direct_alloc_receiver.bind_time IS '绑定成功时间';

--
-- Name: COLUMN douyin_direct_alloc_receiver.unbind_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.douyin_direct_alloc_receiver.unbind_time IS '解绑成功时间';

--
-- Name: COLUMN douyin_direct_alloc_receiver.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.douyin_direct_alloc_receiver.creator IS '创建人';

--
-- Name: COLUMN douyin_direct_alloc_receiver.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.douyin_direct_alloc_receiver.create_time IS '创建时间';

--
-- Name: COLUMN douyin_direct_alloc_receiver.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.douyin_direct_alloc_receiver.last_modifier IS '最后修改人';

--
-- Name: COLUMN douyin_direct_alloc_receiver.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.douyin_direct_alloc_receiver.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN douyin_direct_alloc_receiver.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.douyin_direct_alloc_receiver.version IS '乐观锁版本号';

--
-- Name: COLUMN douyin_direct_alloc_receiver.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.douyin_direct_alloc_receiver.deleted IS '逻辑删除标志';

--
-- Name: COLUMN douyin_direct_alloc_receiver.alias; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.douyin_direct_alloc_receiver.alias IS '接收方别名';

--
-- Name: douyin_direct_channel_merchant; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.douyin_direct_channel_merchant (
    id bigint NOT NULL,
    mch_no character varying(64) NOT NULL,
    channel_mch_no character varying(64) NOT NULL,
    product character varying(32) NOT NULL,
    dy_mch_id character varying(64),
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE douyin_direct_channel_merchant; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.douyin_direct_channel_merchant IS '抖音直连通道商户绑定';

--
-- Name: COLUMN douyin_direct_channel_merchant.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.douyin_direct_channel_merchant.id IS '主键';

--
-- Name: COLUMN douyin_direct_channel_merchant.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.douyin_direct_channel_merchant.mch_no IS '商户编号';

--
-- Name: COLUMN douyin_direct_channel_merchant.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.douyin_direct_channel_merchant.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN douyin_direct_channel_merchant.product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.douyin_direct_channel_merchant.product IS '所属支付产品';

--
-- Name: COLUMN douyin_direct_channel_merchant.dy_mch_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.douyin_direct_channel_merchant.dy_mch_id IS '抖音商户号';

--
-- Name: COLUMN douyin_direct_channel_merchant.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.douyin_direct_channel_merchant.creator IS '创建人ID';

--
-- Name: COLUMN douyin_direct_channel_merchant.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.douyin_direct_channel_merchant.create_time IS '创建时间';

--
-- Name: COLUMN douyin_direct_channel_merchant.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.douyin_direct_channel_merchant.last_modifier IS '最后修改人ID';

--
-- Name: COLUMN douyin_direct_channel_merchant.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.douyin_direct_channel_merchant.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN douyin_direct_channel_merchant.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.douyin_direct_channel_merchant.version IS '乐观锁版本号';

--
-- Name: COLUMN douyin_direct_channel_merchant.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.douyin_direct_channel_merchant.deleted IS '逻辑删除标志';

--
-- Name: douyin_direct_key_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.douyin_direct_key_config (
    id bigint NOT NULL,
    mch_no character varying(64) NOT NULL,
    channel_mch_no character varying(64) NOT NULL,
    merchant_private_key text,
    merchant_serial_number character varying(64),
    encrypt_key text,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE douyin_direct_key_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.douyin_direct_key_config IS '抖音直连密钥配置';

--
-- Name: COLUMN douyin_direct_key_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.douyin_direct_key_config.id IS '主键';

--
-- Name: COLUMN douyin_direct_key_config.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.douyin_direct_key_config.mch_no IS '商户编号';

--
-- Name: COLUMN douyin_direct_key_config.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.douyin_direct_key_config.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN douyin_direct_key_config.merchant_private_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.douyin_direct_key_config.merchant_private_key IS '商户私钥';

--
-- Name: COLUMN douyin_direct_key_config.merchant_serial_number; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.douyin_direct_key_config.merchant_serial_number IS '商家公钥证书序列号';

--
-- Name: COLUMN douyin_direct_key_config.encrypt_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.douyin_direct_key_config.encrypt_key IS '接口加密密钥';

--
-- Name: COLUMN douyin_direct_key_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.douyin_direct_key_config.creator IS '创建人ID';

--
-- Name: COLUMN douyin_direct_key_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.douyin_direct_key_config.create_time IS '创建时间';

--
-- Name: COLUMN douyin_direct_key_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.douyin_direct_key_config.last_modifier IS '最后修改人ID';

--
-- Name: COLUMN douyin_direct_key_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.douyin_direct_key_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN douyin_direct_key_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.douyin_direct_key_config.version IS '乐观锁版本号';

--
-- Name: COLUMN douyin_direct_key_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.douyin_direct_key_config.deleted IS '逻辑删除标志';

--
-- Name: douyin_transfer_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.douyin_transfer_config (
    id bigint NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    mch_no character varying(64) NOT NULL,
    channel_mch_no character varying(64) NOT NULL,
    transfer_app_ref_id bigint
);

--
-- Name: TABLE douyin_transfer_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.douyin_transfer_config IS '抖音转账配置';

--
-- Name: COLUMN douyin_transfer_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.douyin_transfer_config.id IS '主键';

--
-- Name: COLUMN douyin_transfer_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.douyin_transfer_config.creator IS '创建者ID';

--
-- Name: COLUMN douyin_transfer_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.douyin_transfer_config.create_time IS '创建时间';

--
-- Name: COLUMN douyin_transfer_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.douyin_transfer_config.last_modifier IS '最后修改ID';

--
-- Name: COLUMN douyin_transfer_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.douyin_transfer_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN douyin_transfer_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.douyin_transfer_config.version IS '版本号';

--
-- Name: COLUMN douyin_transfer_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.douyin_transfer_config.deleted IS '删除标志';

--
-- Name: COLUMN douyin_transfer_config.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.douyin_transfer_config.mch_no IS '商户编号';

--
-- Name: COLUMN douyin_transfer_config.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.douyin_transfer_config.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN douyin_transfer_config.transfer_app_ref_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.douyin_transfer_config.transfer_app_ref_id IS '转账发起应用引用';

--
-- Name: duolabao_direct_key_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.duolabao_direct_key_config (
    id bigint NOT NULL,
    mch_no character varying(64),
    channel_mch_no character varying(64),
    customer_num character varying(64),
    shop_num character varying(64),
    agent_num character varying(64),
    access_key text,
    secret_key text,
    sandbox boolean DEFAULT false,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE duolabao_direct_key_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.duolabao_direct_key_config IS '哆啦宝直连配置';

--
-- Name: COLUMN duolabao_direct_key_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.duolabao_direct_key_config.id IS '主键';

--
-- Name: COLUMN duolabao_direct_key_config.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.duolabao_direct_key_config.mch_no IS '商户编号';

--
-- Name: COLUMN duolabao_direct_key_config.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.duolabao_direct_key_config.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN duolabao_direct_key_config.customer_num; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.duolabao_direct_key_config.customer_num IS '哆啦宝商户编号';

--
-- Name: COLUMN duolabao_direct_key_config.shop_num; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.duolabao_direct_key_config.shop_num IS '店铺编号';

--
-- Name: COLUMN duolabao_direct_key_config.agent_num; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.duolabao_direct_key_config.agent_num IS '代理商编号';

--
-- Name: COLUMN duolabao_direct_key_config.access_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.duolabao_direct_key_config.access_key IS '公钥';

--
-- Name: COLUMN duolabao_direct_key_config.secret_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.duolabao_direct_key_config.secret_key IS '私钥';

--
-- Name: COLUMN duolabao_direct_key_config.sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.duolabao_direct_key_config.sandbox IS '是否沙箱环境';

--
-- Name: COLUMN duolabao_direct_key_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.duolabao_direct_key_config.creator IS '创建者ID';

--
-- Name: COLUMN duolabao_direct_key_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.duolabao_direct_key_config.create_time IS '创建时间';

--
-- Name: COLUMN duolabao_direct_key_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.duolabao_direct_key_config.last_modifier IS '最后修改者ID';

--
-- Name: COLUMN duolabao_direct_key_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.duolabao_direct_key_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN duolabao_direct_key_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.duolabao_direct_key_config.version IS '版本号';

--
-- Name: COLUMN duolabao_direct_key_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.duolabao_direct_key_config.deleted IS '删除标志';

--
-- Name: dy_channel_app_capability; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.dy_channel_app_capability (
    id bigint NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    mch_no character varying(64) NOT NULL,
    channel_mch_no character varying(64) NOT NULL,
    capability character varying(64) NOT NULL,
    app_scope character varying(16) NOT NULL,
    dy_app_ref_id bigint NOT NULL
);

--
-- Name: TABLE dy_channel_app_capability; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.dy_channel_app_capability IS '通道商户抖音应用能力绑定';

--
-- Name: COLUMN dy_channel_app_capability.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dy_channel_app_capability.id IS '主键';

--
-- Name: COLUMN dy_channel_app_capability.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dy_channel_app_capability.creator IS '创建者ID';

--
-- Name: COLUMN dy_channel_app_capability.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dy_channel_app_capability.create_time IS '创建时间';

--
-- Name: COLUMN dy_channel_app_capability.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dy_channel_app_capability.last_modifier IS '最后修改ID';

--
-- Name: COLUMN dy_channel_app_capability.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dy_channel_app_capability.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN dy_channel_app_capability.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dy_channel_app_capability.version IS '版本号';

--
-- Name: COLUMN dy_channel_app_capability.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dy_channel_app_capability.deleted IS '删除标志';

--
-- Name: COLUMN dy_channel_app_capability.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dy_channel_app_capability.mch_no IS '商户编号';

--
-- Name: COLUMN dy_channel_app_capability.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dy_channel_app_capability.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN dy_channel_app_capability.capability; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dy_channel_app_capability.capability IS '支付能力编码';

--
-- Name: COLUMN dy_channel_app_capability.app_scope; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dy_channel_app_capability.app_scope IS '应用档位';

--
-- Name: COLUMN dy_channel_app_capability.dy_app_ref_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dy_channel_app_capability.dy_app_ref_id IS '抖音应用主数据主键';

--
-- Name: dy_mch_app; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.dy_mch_app (
    id bigint NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    mch_no character varying(64) NOT NULL,
    app_name character varying(64) NOT NULL,
    app_type character varying(32) NOT NULL,
    douyin_app_id character varying(64) NOT NULL,
    app_secret character varying(512)
);

--
-- Name: TABLE dy_mch_app; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.dy_mch_app IS '商户抖音应用';

--
-- Name: COLUMN dy_mch_app.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dy_mch_app.id IS '主键';

--
-- Name: COLUMN dy_mch_app.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dy_mch_app.creator IS '创建者ID';

--
-- Name: COLUMN dy_mch_app.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dy_mch_app.create_time IS '创建时间';

--
-- Name: COLUMN dy_mch_app.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dy_mch_app.last_modifier IS '最后修改ID';

--
-- Name: COLUMN dy_mch_app.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dy_mch_app.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN dy_mch_app.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dy_mch_app.version IS '版本号';

--
-- Name: COLUMN dy_mch_app.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dy_mch_app.deleted IS '删除标志';

--
-- Name: COLUMN dy_mch_app.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dy_mch_app.mch_no IS '商户编号';

--
-- Name: COLUMN dy_mch_app.app_name; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dy_mch_app.app_name IS '应用名称';

--
-- Name: COLUMN dy_mch_app.app_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dy_mch_app.app_type IS '应用类型';

--
-- Name: COLUMN dy_mch_app.douyin_app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dy_mch_app.douyin_app_id IS '抖音应用AppId';

--
-- Name: COLUMN dy_mch_app.app_secret; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dy_mch_app.app_secret IS '应用密钥';

--
-- Name: dy_platform_app; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.dy_platform_app (
    id bigint NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    app_name character varying(64) NOT NULL,
    app_type character varying(32) NOT NULL,
    douyin_app_id character varying(64) NOT NULL,
    app_secret character varying(512)
);

--
-- Name: TABLE dy_platform_app; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.dy_platform_app IS '平台抖音应用';

--
-- Name: COLUMN dy_platform_app.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dy_platform_app.id IS '主键';

--
-- Name: COLUMN dy_platform_app.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dy_platform_app.creator IS '创建者ID';

--
-- Name: COLUMN dy_platform_app.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dy_platform_app.create_time IS '创建时间';

--
-- Name: COLUMN dy_platform_app.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dy_platform_app.last_modifier IS '最后修改ID';

--
-- Name: COLUMN dy_platform_app.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dy_platform_app.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN dy_platform_app.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dy_platform_app.version IS '版本号';

--
-- Name: COLUMN dy_platform_app.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dy_platform_app.deleted IS '删除标志';

--
-- Name: COLUMN dy_platform_app.app_name; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dy_platform_app.app_name IS '应用名称';

--
-- Name: COLUMN dy_platform_app.app_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dy_platform_app.app_type IS '应用类型';

--
-- Name: COLUMN dy_platform_app.douyin_app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dy_platform_app.douyin_app_id IS '抖音应用AppId';

--
-- Name: COLUMN dy_platform_app.app_secret; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dy_platform_app.app_secret IS '应用密钥';

--
-- Name: dy_platform_app_capability; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.dy_platform_app_capability (
    id bigint NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    capability character varying(64) NOT NULL,
    dy_platform_app_id bigint NOT NULL,
    product character varying(64) NOT NULL
);

--
-- Name: TABLE dy_platform_app_capability; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.dy_platform_app_capability IS '平台抖音应用默认能力绑定';

--
-- Name: COLUMN dy_platform_app_capability.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dy_platform_app_capability.id IS '主键';

--
-- Name: COLUMN dy_platform_app_capability.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dy_platform_app_capability.creator IS '创建者ID';

--
-- Name: COLUMN dy_platform_app_capability.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dy_platform_app_capability.create_time IS '创建时间';

--
-- Name: COLUMN dy_platform_app_capability.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dy_platform_app_capability.last_modifier IS '最后修改ID';

--
-- Name: COLUMN dy_platform_app_capability.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dy_platform_app_capability.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN dy_platform_app_capability.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dy_platform_app_capability.version IS '版本号';

--
-- Name: COLUMN dy_platform_app_capability.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dy_platform_app_capability.deleted IS '删除标志';

--
-- Name: COLUMN dy_platform_app_capability.capability; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dy_platform_app_capability.capability IS '支付能力编码';

--
-- Name: COLUMN dy_platform_app_capability.dy_platform_app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dy_platform_app_capability.dy_platform_app_id IS '平台抖音应用ID';

--
-- Name: COLUMN dy_platform_app_capability.product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.dy_platform_app_capability.product IS '产品编码';

--
-- Name: easy_pay_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.easy_pay_config (
    id bigint NOT NULL,
    pid integer NOT NULL,
    app_id character varying(64) NOT NULL,
    limit_pay character varying(64),
    mch_no character varying(64) NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE easy_pay_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.easy_pay_config IS '易支付场景配置表';

--
-- Name: COLUMN easy_pay_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_config.id IS '主键';

--
-- Name: COLUMN easy_pay_config.pid; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_config.pid IS '易支付商户号';

--
-- Name: COLUMN easy_pay_config.app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_config.app_id IS '应用号';

--
-- Name: COLUMN easy_pay_config.limit_pay; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_config.limit_pay IS '限制支付方式';

--
-- Name: COLUMN easy_pay_config.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_config.mch_no IS '商户编号';

--
-- Name: COLUMN easy_pay_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_config.creator IS '创建人';

--
-- Name: COLUMN easy_pay_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_config.create_time IS '创建时间';

--
-- Name: COLUMN easy_pay_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_config.last_modifier IS '最后修改人';

--
-- Name: COLUMN easy_pay_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN easy_pay_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_config.version IS '乐观锁版本';

--
-- Name: COLUMN easy_pay_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_config.deleted IS '逻辑删除';

--
-- Name: easy_pay_credential; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.easy_pay_credential (
    id bigint NOT NULL,
    pid integer NOT NULL,
    app_id character varying(64) NOT NULL,
    enable boolean DEFAULT false NOT NULL,
    enable_v1 boolean DEFAULT false NOT NULL,
    enable_v2 boolean DEFAULT true NOT NULL,
    md5_key character varying(128),
    use_system_key boolean DEFAULT true NOT NULL,
    public_key text,
    mch_no character varying(64) NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE easy_pay_credential; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.easy_pay_credential IS '易支付凭证配置表';

--
-- Name: COLUMN easy_pay_credential.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_credential.id IS '主键';

--
-- Name: COLUMN easy_pay_credential.pid; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_credential.pid IS '易支付商户号';

--
-- Name: COLUMN easy_pay_credential.app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_credential.app_id IS '应用号';

--
-- Name: COLUMN easy_pay_credential.enable; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_credential.enable IS '是否启用';

--
-- Name: COLUMN easy_pay_credential.enable_v1; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_credential.enable_v1 IS '是否开启V1接口';

--
-- Name: COLUMN easy_pay_credential.enable_v2; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_credential.enable_v2 IS '是否开启V2接口';

--
-- Name: COLUMN easy_pay_credential.md5_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_credential.md5_key IS 'V1 MD5密钥';

--
-- Name: COLUMN easy_pay_credential.use_system_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_credential.use_system_key IS 'V2是否使用系统公私钥';

--
-- Name: COLUMN easy_pay_credential.public_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_credential.public_key IS '商户RSA公钥';

--
-- Name: COLUMN easy_pay_credential.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_credential.mch_no IS '商户编号';

--
-- Name: COLUMN easy_pay_credential.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_credential.creator IS '创建人';

--
-- Name: COLUMN easy_pay_credential.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_credential.create_time IS '创建时间';

--
-- Name: COLUMN easy_pay_credential.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_credential.last_modifier IS '最后修改人';

--
-- Name: COLUMN easy_pay_credential.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_credential.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN easy_pay_credential.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_credential.version IS '乐观锁版本';

--
-- Name: COLUMN easy_pay_credential.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_credential.deleted IS '逻辑删除';

--
-- Name: easy_pay_key_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.easy_pay_key_config (
    id bigint NOT NULL,
    mch_no character varying(64) NOT NULL,
    channel_mch_no character varying(64) NOT NULL,
    server_url character varying(255) NOT NULL,
    partner_id character varying(32) NOT NULL,
    merchant_private_key text,
    platform_public_key text,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE easy_pay_key_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.easy_pay_key_config IS '易支付通道密钥配置';

--
-- Name: COLUMN easy_pay_key_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_key_config.id IS '主键';

--
-- Name: COLUMN easy_pay_key_config.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_key_config.mch_no IS '商户编号';

--
-- Name: COLUMN easy_pay_key_config.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_key_config.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN easy_pay_key_config.server_url; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_key_config.server_url IS '易支付平台网关地址';

--
-- Name: COLUMN easy_pay_key_config.partner_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_key_config.partner_id IS '易支付商户ID';

--
-- Name: COLUMN easy_pay_key_config.merchant_private_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_key_config.merchant_private_key IS '商户RSA私钥';

--
-- Name: COLUMN easy_pay_key_config.platform_public_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_key_config.platform_public_key IS '易支付平台验签公钥';

--
-- Name: COLUMN easy_pay_key_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_key_config.creator IS '创建人ID';

--
-- Name: COLUMN easy_pay_key_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_key_config.create_time IS '创建时间';

--
-- Name: COLUMN easy_pay_key_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_key_config.last_modifier IS '最后修改人ID';

--
-- Name: COLUMN easy_pay_key_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_key_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN easy_pay_key_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_key_config.version IS '乐观锁版本号';

--
-- Name: COLUMN easy_pay_key_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_key_config.deleted IS '逻辑删除标志';

--
-- Name: easy_pay_order; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.easy_pay_order (
    id bigint NOT NULL,
    order_id bigint,
    pid integer NOT NULL,
    app_id character varying(64) NOT NULL,
    trade_no character varying(128),
    out_trade_no character varying(100) NOT NULL,
    api_trade_no character varying(64),
    type character varying(32),
    status integer DEFAULT 0 NOT NULL,
    add_time timestamp(6) with time zone,
    end_time timestamp(6) with time zone,
    name character varying(200),
    money bigint NOT NULL,
    refund_money bigint DEFAULT 0,
    notify_url character varying(500),
    return_url character varying(500),
    param character varying(500),
    buyer character varying(128),
    client_ip character varying(64),
    api_version character varying(8),
    pc_call_type character varying(32),
    pay_url character varying(1000),
    pay_body text,
    mch_no character varying(64) NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE easy_pay_order; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.easy_pay_order IS '易支付协议订单表';

--
-- Name: COLUMN easy_pay_order.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_order.id IS '主键';

--
-- Name: COLUMN easy_pay_order.order_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_order.order_id IS '关联内核容器ID';

--
-- Name: COLUMN easy_pay_order.pid; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_order.pid IS '易支付商户号';

--
-- Name: COLUMN easy_pay_order.app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_order.app_id IS '应用号';

--
-- Name: COLUMN easy_pay_order.trade_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_order.trade_no IS '平台业务单号';

--
-- Name: COLUMN easy_pay_order.out_trade_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_order.out_trade_no IS '商户订单号';

--
-- Name: COLUMN easy_pay_order.api_trade_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_order.api_trade_no IS '通道订单号';

--
-- Name: COLUMN easy_pay_order.type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_order.type IS '协议支付方式';

--
-- Name: COLUMN easy_pay_order.status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_order.status IS '协议状态 0待付 1成功';

--
-- Name: COLUMN easy_pay_order.add_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_order.add_time IS '创建时间';

--
-- Name: COLUMN easy_pay_order.end_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_order.end_time IS '完成时间';

--
-- Name: COLUMN easy_pay_order.name; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_order.name IS '商品名称';

--
-- Name: COLUMN easy_pay_order.money; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_order.money IS '订单金额';

--
-- Name: COLUMN easy_pay_order.refund_money; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_order.refund_money IS '已退款金额';

--
-- Name: COLUMN easy_pay_order.notify_url; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_order.notify_url IS '异步通知地址';

--
-- Name: COLUMN easy_pay_order.return_url; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_order.return_url IS '同步跳转地址';

--
-- Name: COLUMN easy_pay_order.param; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_order.param IS '业务扩展参数';

--
-- Name: COLUMN easy_pay_order.buyer; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_order.buyer IS '支付用户标识';

--
-- Name: COLUMN easy_pay_order.client_ip; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_order.client_ip IS '客户端IP';

--
-- Name: COLUMN easy_pay_order.api_version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_order.api_version IS 'API版本 v1/v2';

--
-- Name: COLUMN easy_pay_order.pc_call_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_order.pc_call_type IS '支付调用方式';

--
-- Name: COLUMN easy_pay_order.pay_url; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_order.pay_url IS '支付链接';

--
-- Name: COLUMN easy_pay_order.pay_body; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_order.pay_body IS '支付参数体';

--
-- Name: COLUMN easy_pay_order.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_order.mch_no IS '商户编号';

--
-- Name: COLUMN easy_pay_order.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_order.creator IS '创建人';

--
-- Name: COLUMN easy_pay_order.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_order.create_time IS '创建时间';

--
-- Name: COLUMN easy_pay_order.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_order.last_modifier IS '最后修改人';

--
-- Name: COLUMN easy_pay_order.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_order.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN easy_pay_order.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_order.version IS '乐观锁版本';

--
-- Name: COLUMN easy_pay_order.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_order.deleted IS '逻辑删除';

--
-- Name: easy_pay_refund_order; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.easy_pay_refund_order (
    id bigint NOT NULL,
    mch_no character varying(64),
    refund_id bigint,
    easy_pay_order_id bigint,
    pid integer,
    app_id character varying(64),
    refund_no character varying(64),
    biz_refund_no character varying(64),
    trade_no character varying(128),
    out_trade_no character varying(64),
    money bigint,
    status integer,
    api_version character varying(20),
    add_time timestamp(6) with time zone,
    end_time timestamp(6) with time zone,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE easy_pay_refund_order; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.easy_pay_refund_order IS '易支付协议退款订单表';

--
-- Name: COLUMN easy_pay_refund_order.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_refund_order.id IS '主键ID';

--
-- Name: COLUMN easy_pay_refund_order.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_refund_order.mch_no IS '商户编号';

--
-- Name: COLUMN easy_pay_refund_order.refund_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_refund_order.refund_id IS '关联内核退款单ID';

--
-- Name: COLUMN easy_pay_refund_order.easy_pay_order_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_refund_order.easy_pay_order_id IS '关联易支付订单ID';

--
-- Name: COLUMN easy_pay_refund_order.pid; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_refund_order.pid IS '易支付商户号';

--
-- Name: COLUMN easy_pay_refund_order.app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_refund_order.app_id IS '应用号';

--
-- Name: COLUMN easy_pay_refund_order.refund_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_refund_order.refund_no IS '平台退款单号';

--
-- Name: COLUMN easy_pay_refund_order.biz_refund_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_refund_order.biz_refund_no IS '商户退款单号';

--
-- Name: COLUMN easy_pay_refund_order.trade_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_refund_order.trade_no IS '平台业务单号';

--
-- Name: COLUMN easy_pay_refund_order.out_trade_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_refund_order.out_trade_no IS '商户订单号';

--
-- Name: COLUMN easy_pay_refund_order.money; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_refund_order.money IS '退款金额';

--
-- Name: COLUMN easy_pay_refund_order.status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_refund_order.status IS '协议退款状态';

--
-- Name: COLUMN easy_pay_refund_order.api_version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_refund_order.api_version IS 'API版本 v1/v2';

--
-- Name: COLUMN easy_pay_refund_order.add_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_refund_order.add_time IS '退款发起时间';

--
-- Name: COLUMN easy_pay_refund_order.end_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_refund_order.end_time IS '退款完成时间';

--
-- Name: COLUMN easy_pay_refund_order.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_refund_order.creator IS '创建者ID';

--
-- Name: COLUMN easy_pay_refund_order.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_refund_order.create_time IS '创建时间';

--
-- Name: COLUMN easy_pay_refund_order.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_refund_order.last_modifier IS '最后修改者ID';

--
-- Name: COLUMN easy_pay_refund_order.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_refund_order.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN easy_pay_refund_order.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_refund_order.version IS '版本号';

--
-- Name: COLUMN easy_pay_refund_order.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.easy_pay_refund_order.deleted IS '删除标志';

--
-- Name: epaylinks_direct_key_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.epaylinks_direct_key_config (
    id bigint NOT NULL,
    mch_no character varying(64),
    channel_mch_no character varying(64),
    customer_code character varying(64),
    channel_mcht_no character varying(64),
    sign_no text,
    merchant_private_key text,
    platform_cert text,
    sandbox boolean DEFAULT false,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE epaylinks_direct_key_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.epaylinks_direct_key_config IS '易票联直连配置';

--
-- Name: COLUMN epaylinks_direct_key_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.epaylinks_direct_key_config.id IS '主键';

--
-- Name: COLUMN epaylinks_direct_key_config.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.epaylinks_direct_key_config.mch_no IS '商户编号';

--
-- Name: COLUMN epaylinks_direct_key_config.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.epaylinks_direct_key_config.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN epaylinks_direct_key_config.customer_code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.epaylinks_direct_key_config.customer_code IS '易票联商户编号';

--
-- Name: COLUMN epaylinks_direct_key_config.channel_mcht_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.epaylinks_direct_key_config.channel_mcht_no IS '上游商户号';

--
-- Name: COLUMN epaylinks_direct_key_config.sign_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.epaylinks_direct_key_config.sign_no IS '证书序列号';

--
-- Name: COLUMN epaylinks_direct_key_config.merchant_private_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.epaylinks_direct_key_config.merchant_private_key IS '商户私钥';

--
-- Name: COLUMN epaylinks_direct_key_config.platform_cert; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.epaylinks_direct_key_config.platform_cert IS '易票联平台公钥证书';

--
-- Name: COLUMN epaylinks_direct_key_config.sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.epaylinks_direct_key_config.sandbox IS '是否沙箱环境';

--
-- Name: COLUMN epaylinks_direct_key_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.epaylinks_direct_key_config.creator IS '创建者ID';

--
-- Name: COLUMN epaylinks_direct_key_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.epaylinks_direct_key_config.create_time IS '创建时间';

--
-- Name: COLUMN epaylinks_direct_key_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.epaylinks_direct_key_config.last_modifier IS '最后修改者ID';

--
-- Name: COLUMN epaylinks_direct_key_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.epaylinks_direct_key_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN epaylinks_direct_key_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.epaylinks_direct_key_config.version IS '版本号';

--
-- Name: COLUMN epaylinks_direct_key_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.epaylinks_direct_key_config.deleted IS '删除标志';

--
-- Name: fubei_direct_key_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.fubei_direct_key_config (
    id bigint NOT NULL,
    mch_no character varying(64),
    channel_mch_no character varying(64),
    app_id character varying(64),
    merchant_id character varying(64),
    store_id character varying(64),
    app_secret text,
    sandbox boolean DEFAULT false,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE fubei_direct_key_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.fubei_direct_key_config IS '付呗直连密钥配置';

--
-- Name: COLUMN fubei_direct_key_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fubei_direct_key_config.id IS '主键';

--
-- Name: COLUMN fubei_direct_key_config.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fubei_direct_key_config.mch_no IS '商户编号';

--
-- Name: COLUMN fubei_direct_key_config.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fubei_direct_key_config.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN fubei_direct_key_config.app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fubei_direct_key_config.app_id IS '付呗开放平台应用ID';

--
-- Name: COLUMN fubei_direct_key_config.merchant_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fubei_direct_key_config.merchant_id IS '付呗商户ID';

--
-- Name: COLUMN fubei_direct_key_config.store_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fubei_direct_key_config.store_id IS '付呗门店ID';

--
-- Name: COLUMN fubei_direct_key_config.app_secret; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fubei_direct_key_config.app_secret IS '接口密钥';

--
-- Name: COLUMN fubei_direct_key_config.sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fubei_direct_key_config.sandbox IS '是否沙箱环境';

--
-- Name: COLUMN fubei_direct_key_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fubei_direct_key_config.creator IS '创建者ID';

--
-- Name: COLUMN fubei_direct_key_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fubei_direct_key_config.create_time IS '创建时间';

--
-- Name: COLUMN fubei_direct_key_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fubei_direct_key_config.last_modifier IS '最后修改者ID';

--
-- Name: COLUMN fubei_direct_key_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fubei_direct_key_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN fubei_direct_key_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fubei_direct_key_config.version IS '版本号';

--
-- Name: COLUMN fubei_direct_key_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fubei_direct_key_config.deleted IS '删除标志';

--
-- Name: fuyou_direct_key_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.fuyou_direct_key_config (
    id bigint NOT NULL,
    mch_no character varying(64),
    channel_mch_no character varying(64),
    product character varying(32),
    sandbox boolean DEFAULT false,
    mchnt_cd character varying(64),
    mchnt_key text,
    term_no character varying(64),
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE fuyou_direct_key_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.fuyou_direct_key_config IS '富友直连商户密钥配置';

--
-- Name: COLUMN fuyou_direct_key_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fuyou_direct_key_config.id IS '主键';

--
-- Name: COLUMN fuyou_direct_key_config.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fuyou_direct_key_config.mch_no IS '商户编号';

--
-- Name: COLUMN fuyou_direct_key_config.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fuyou_direct_key_config.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN fuyou_direct_key_config.product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fuyou_direct_key_config.product IS '所属支付产品';

--
-- Name: COLUMN fuyou_direct_key_config.sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fuyou_direct_key_config.sandbox IS '是否沙箱环境商户';

--
-- Name: COLUMN fuyou_direct_key_config.mchnt_cd; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fuyou_direct_key_config.mchnt_cd IS '富友商户号';

--
-- Name: COLUMN fuyou_direct_key_config.mchnt_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fuyou_direct_key_config.mchnt_key IS '商户密钥';

--
-- Name: COLUMN fuyou_direct_key_config.term_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fuyou_direct_key_config.term_no IS '终端号';

--
-- Name: COLUMN fuyou_direct_key_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fuyou_direct_key_config.creator IS '创建者ID';

--
-- Name: COLUMN fuyou_direct_key_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fuyou_direct_key_config.create_time IS '创建时间';

--
-- Name: COLUMN fuyou_direct_key_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fuyou_direct_key_config.last_modifier IS '最后修改者ID';

--
-- Name: COLUMN fuyou_direct_key_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fuyou_direct_key_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN fuyou_direct_key_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fuyou_direct_key_config.version IS '版本号';

--
-- Name: COLUMN fuyou_direct_key_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fuyou_direct_key_config.deleted IS '删除标志';

--
-- Name: fuyou_isv_channel_merchant; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.fuyou_isv_channel_merchant (
    id bigint NOT NULL,
    mch_no character varying(64),
    channel_mch_no character varying(64),
    product character varying(32),
    sandbox boolean DEFAULT false,
    fuyou_mch_no character varying(64),
    term_no character varying(64),
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE fuyou_isv_channel_merchant; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.fuyou_isv_channel_merchant IS '富友通道商户绑定';

--
-- Name: COLUMN fuyou_isv_channel_merchant.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fuyou_isv_channel_merchant.id IS '主键';

--
-- Name: COLUMN fuyou_isv_channel_merchant.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fuyou_isv_channel_merchant.mch_no IS '商户编号';

--
-- Name: COLUMN fuyou_isv_channel_merchant.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fuyou_isv_channel_merchant.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN fuyou_isv_channel_merchant.product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fuyou_isv_channel_merchant.product IS '所属支付产品';

--
-- Name: COLUMN fuyou_isv_channel_merchant.sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fuyou_isv_channel_merchant.sandbox IS '是否沙箱环境商户';

--
-- Name: COLUMN fuyou_isv_channel_merchant.fuyou_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fuyou_isv_channel_merchant.fuyou_mch_no IS '富友商户号';

--
-- Name: COLUMN fuyou_isv_channel_merchant.term_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fuyou_isv_channel_merchant.term_no IS '终端号';

--
-- Name: COLUMN fuyou_isv_channel_merchant.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fuyou_isv_channel_merchant.creator IS '创建者ID';

--
-- Name: COLUMN fuyou_isv_channel_merchant.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fuyou_isv_channel_merchant.create_time IS '创建时间';

--
-- Name: COLUMN fuyou_isv_channel_merchant.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fuyou_isv_channel_merchant.last_modifier IS '最后修改者ID';

--
-- Name: COLUMN fuyou_isv_channel_merchant.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fuyou_isv_channel_merchant.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN fuyou_isv_channel_merchant.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fuyou_isv_channel_merchant.version IS '版本号';

--
-- Name: COLUMN fuyou_isv_channel_merchant.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fuyou_isv_channel_merchant.deleted IS '删除标志';

--
-- Name: fuyou_isv_key_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.fuyou_isv_key_config (
    id bigint NOT NULL,
    product character varying(32) NOT NULL,
    fy_app_id character varying(64),
    order_prefix character varying(64),
    private_key text,
    public_key text,
    sandbox boolean DEFAULT false,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE fuyou_isv_key_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.fuyou_isv_key_config IS '富友服务商密钥配置';

--
-- Name: COLUMN fuyou_isv_key_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fuyou_isv_key_config.id IS '主键';

--
-- Name: COLUMN fuyou_isv_key_config.product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fuyou_isv_key_config.product IS '产品编码';

--
-- Name: COLUMN fuyou_isv_key_config.fy_app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fuyou_isv_key_config.fy_app_id IS '富友应用编号';

--
-- Name: COLUMN fuyou_isv_key_config.order_prefix; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fuyou_isv_key_config.order_prefix IS '富友订单号前缀';

--
-- Name: COLUMN fuyou_isv_key_config.private_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fuyou_isv_key_config.private_key IS '商户RSA私钥';

--
-- Name: COLUMN fuyou_isv_key_config.public_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fuyou_isv_key_config.public_key IS '富友RSA公钥';

--
-- Name: COLUMN fuyou_isv_key_config.sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fuyou_isv_key_config.sandbox IS '是否沙箱环境';

--
-- Name: COLUMN fuyou_isv_key_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fuyou_isv_key_config.creator IS '创建者ID';

--
-- Name: COLUMN fuyou_isv_key_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fuyou_isv_key_config.create_time IS '创建时间';

--
-- Name: COLUMN fuyou_isv_key_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fuyou_isv_key_config.last_modifier IS '最后修改者ID';

--
-- Name: COLUMN fuyou_isv_key_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fuyou_isv_key_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN fuyou_isv_key_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fuyou_isv_key_config.version IS '版本号';

--
-- Name: COLUMN fuyou_isv_key_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fuyou_isv_key_config.deleted IS '删除标志';

--
-- Name: fuyou_rsa_key_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.fuyou_rsa_key_config (
    id bigint NOT NULL,
    mch_no character varying(64),
    channel_mch_no character varying(64),
    product character varying(32),
    sandbox boolean DEFAULT false,
    mchnt_cd character varying(64),
    private_key text,
    public_key text,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE fuyou_rsa_key_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.fuyou_rsa_key_config IS '富友RSA密钥对配置';

--
-- Name: COLUMN fuyou_rsa_key_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fuyou_rsa_key_config.id IS '主键';

--
-- Name: COLUMN fuyou_rsa_key_config.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fuyou_rsa_key_config.mch_no IS '商户编号';

--
-- Name: COLUMN fuyou_rsa_key_config.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fuyou_rsa_key_config.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN fuyou_rsa_key_config.product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fuyou_rsa_key_config.product IS '所属支付产品';

--
-- Name: COLUMN fuyou_rsa_key_config.sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fuyou_rsa_key_config.sandbox IS '是否沙箱环境商户';

--
-- Name: COLUMN fuyou_rsa_key_config.mchnt_cd; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fuyou_rsa_key_config.mchnt_cd IS '富友商户号';

--
-- Name: COLUMN fuyou_rsa_key_config.private_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fuyou_rsa_key_config.private_key IS '商户RSA私钥';

--
-- Name: COLUMN fuyou_rsa_key_config.public_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fuyou_rsa_key_config.public_key IS '富友平台RSA公钥';

--
-- Name: COLUMN fuyou_rsa_key_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fuyou_rsa_key_config.creator IS '创建者ID';

--
-- Name: COLUMN fuyou_rsa_key_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fuyou_rsa_key_config.create_time IS '创建时间';

--
-- Name: COLUMN fuyou_rsa_key_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fuyou_rsa_key_config.last_modifier IS '最后修改者ID';

--
-- Name: COLUMN fuyou_rsa_key_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fuyou_rsa_key_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN fuyou_rsa_key_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fuyou_rsa_key_config.version IS '版本号';

--
-- Name: COLUMN fuyou_rsa_key_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.fuyou_rsa_key_config.deleted IS '删除标志';

--
-- Name: helipay_key_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.helipay_key_config (
    id bigint NOT NULL,
    mch_no character varying(64),
    channel_mch_no character varying(64),
    customer_number character varying(64),
    sub_customer_number character varying(64),
    sign_key text,
    public_app_id character varying(64),
    h5_app_id character varying(64),
    report_id character varying(128),
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE helipay_key_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.helipay_key_config IS '合利宝通道密钥配置';

--
-- Name: COLUMN helipay_key_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.helipay_key_config.id IS '主键';

--
-- Name: COLUMN helipay_key_config.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.helipay_key_config.mch_no IS '商户编号';

--
-- Name: COLUMN helipay_key_config.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.helipay_key_config.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN helipay_key_config.customer_number; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.helipay_key_config.customer_number IS '合利宝商户编号';

--
-- Name: COLUMN helipay_key_config.sub_customer_number; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.helipay_key_config.sub_customer_number IS '子商户号';

--
-- Name: COLUMN helipay_key_config.sign_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.helipay_key_config.sign_key IS '扫码产品签名密钥';

--
-- Name: COLUMN helipay_key_config.public_app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.helipay_key_config.public_app_id IS '公众号/生活号AppId';

--
-- Name: COLUMN helipay_key_config.h5_app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.helipay_key_config.h5_app_id IS 'H5支付AppId';

--
-- Name: COLUMN helipay_key_config.report_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.helipay_key_config.report_id IS '扫码支付报备ID';

--
-- Name: COLUMN helipay_key_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.helipay_key_config.creator IS '创建者ID';

--
-- Name: COLUMN helipay_key_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.helipay_key_config.create_time IS '创建时间';

--
-- Name: COLUMN helipay_key_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.helipay_key_config.last_modifier IS '最后修改者ID';

--
-- Name: COLUMN helipay_key_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.helipay_key_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN helipay_key_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.helipay_key_config.version IS '版本号';

--
-- Name: COLUMN helipay_key_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.helipay_key_config.deleted IS '删除标志';

--
-- Name: hkrt_isv_channel_merchant; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.hkrt_isv_channel_merchant (
    id bigint NOT NULL,
    mch_no character varying(64) NOT NULL,
    channel_mch_no character varying(64) NOT NULL,
    product character varying(64) NOT NULL,
    merch_no character varying(64),
    pn character varying(64),
    deleted boolean DEFAULT false NOT NULL,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    sandbox boolean DEFAULT false
);

--
-- Name: TABLE hkrt_isv_channel_merchant; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.hkrt_isv_channel_merchant IS '海科融通通道商户绑定';

--
-- Name: COLUMN hkrt_isv_channel_merchant.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.hkrt_isv_channel_merchant.id IS '主键';

--
-- Name: COLUMN hkrt_isv_channel_merchant.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.hkrt_isv_channel_merchant.mch_no IS '平台商户编号';

--
-- Name: COLUMN hkrt_isv_channel_merchant.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.hkrt_isv_channel_merchant.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN hkrt_isv_channel_merchant.product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.hkrt_isv_channel_merchant.product IS '所属支付产品';

--
-- Name: COLUMN hkrt_isv_channel_merchant.merch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.hkrt_isv_channel_merchant.merch_no IS '海科商户号';

--
-- Name: COLUMN hkrt_isv_channel_merchant.pn; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.hkrt_isv_channel_merchant.pn IS 'SAAS 终端号';

--
-- Name: COLUMN hkrt_isv_channel_merchant.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.hkrt_isv_channel_merchant.deleted IS '删除标志';

--
-- Name: COLUMN hkrt_isv_channel_merchant.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.hkrt_isv_channel_merchant.last_modifier IS '最后修改者';

--
-- Name: COLUMN hkrt_isv_channel_merchant.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.hkrt_isv_channel_merchant.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN hkrt_isv_channel_merchant.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.hkrt_isv_channel_merchant.version IS '乐观锁版本号';

--
-- Name: COLUMN hkrt_isv_channel_merchant.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.hkrt_isv_channel_merchant.creator IS '创建者';

--
-- Name: COLUMN hkrt_isv_channel_merchant.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.hkrt_isv_channel_merchant.create_time IS '创建时间';

--
-- Name: COLUMN hkrt_isv_channel_merchant.sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.hkrt_isv_channel_merchant.sandbox IS '是否沙箱环境商户';

--
-- Name: hkrt_isv_key_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.hkrt_isv_key_config (
    id bigint NOT NULL,
    product character varying(64) NOT NULL,
    agent_no character varying(64),
    access_id character varying(128),
    access_key text,
    deleted boolean DEFAULT false NOT NULL,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    sandbox boolean DEFAULT false
);

--
-- Name: TABLE hkrt_isv_key_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.hkrt_isv_key_config IS '海科融通服务商密钥配置';

--
-- Name: COLUMN hkrt_isv_key_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.hkrt_isv_key_config.id IS '主键';

--
-- Name: COLUMN hkrt_isv_key_config.product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.hkrt_isv_key_config.product IS '产品编码';

--
-- Name: COLUMN hkrt_isv_key_config.agent_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.hkrt_isv_key_config.agent_no IS '服务商编号';

--
-- Name: COLUMN hkrt_isv_key_config.access_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.hkrt_isv_key_config.access_id IS '接入机构标识';

--
-- Name: COLUMN hkrt_isv_key_config.access_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.hkrt_isv_key_config.access_key IS '签名密钥';

--
-- Name: COLUMN hkrt_isv_key_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.hkrt_isv_key_config.deleted IS '删除标志';

--
-- Name: COLUMN hkrt_isv_key_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.hkrt_isv_key_config.last_modifier IS '最后修改者';

--
-- Name: COLUMN hkrt_isv_key_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.hkrt_isv_key_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN hkrt_isv_key_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.hkrt_isv_key_config.version IS '乐观锁版本号';

--
-- Name: COLUMN hkrt_isv_key_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.hkrt_isv_key_config.creator IS '创建者';

--
-- Name: COLUMN hkrt_isv_key_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.hkrt_isv_key_config.create_time IS '创建时间';

--
-- Name: COLUMN hkrt_isv_key_config.sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.hkrt_isv_key_config.sandbox IS '是否沙箱环境';

--
-- Name: hmpay_isv_channel_merchant; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.hmpay_isv_channel_merchant (
    id bigint NOT NULL,
    mch_no character varying(64),
    channel_mch_no character varying(64),
    product character varying(32),
    merchant_no character varying(64),
    store_id character varying(64),
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0,
    deleted boolean DEFAULT false NOT NULL,
    sandbox boolean DEFAULT false
);

--
-- Name: TABLE hmpay_isv_channel_merchant; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.hmpay_isv_channel_merchant IS '河马付通道商户绑定';

--
-- Name: COLUMN hmpay_isv_channel_merchant.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.hmpay_isv_channel_merchant.id IS '主键';

--
-- Name: COLUMN hmpay_isv_channel_merchant.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.hmpay_isv_channel_merchant.mch_no IS '商户编号';

--
-- Name: COLUMN hmpay_isv_channel_merchant.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.hmpay_isv_channel_merchant.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN hmpay_isv_channel_merchant.product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.hmpay_isv_channel_merchant.product IS '所属支付产品';

--
-- Name: COLUMN hmpay_isv_channel_merchant.merchant_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.hmpay_isv_channel_merchant.merchant_no IS '杉德商户编号';

--
-- Name: COLUMN hmpay_isv_channel_merchant.store_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.hmpay_isv_channel_merchant.store_id IS '门店号';

--
-- Name: COLUMN hmpay_isv_channel_merchant.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.hmpay_isv_channel_merchant.creator IS '创建者ID';

--
-- Name: COLUMN hmpay_isv_channel_merchant.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.hmpay_isv_channel_merchant.create_time IS '创建时间';

--
-- Name: COLUMN hmpay_isv_channel_merchant.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.hmpay_isv_channel_merchant.last_modifier IS '最后修改者ID';

--
-- Name: COLUMN hmpay_isv_channel_merchant.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.hmpay_isv_channel_merchant.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN hmpay_isv_channel_merchant.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.hmpay_isv_channel_merchant.version IS '版本号';

--
-- Name: COLUMN hmpay_isv_channel_merchant.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.hmpay_isv_channel_merchant.deleted IS '删除标志';

--
-- Name: COLUMN hmpay_isv_channel_merchant.sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.hmpay_isv_channel_merchant.sandbox IS '是否沙箱环境商户';

--
-- Name: hmpay_isv_key_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.hmpay_isv_key_config (
    id bigint NOT NULL,
    product character varying(32),
    sand_app_id character varying(64),
    private_key text,
    public_key text,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0,
    deleted boolean DEFAULT false NOT NULL,
    sandbox boolean DEFAULT false
);

--
-- Name: TABLE hmpay_isv_key_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.hmpay_isv_key_config IS '河马付服务商密钥配置';

--
-- Name: COLUMN hmpay_isv_key_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.hmpay_isv_key_config.id IS '主键';

--
-- Name: COLUMN hmpay_isv_key_config.product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.hmpay_isv_key_config.product IS '产品编码';

--
-- Name: COLUMN hmpay_isv_key_config.sand_app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.hmpay_isv_key_config.sand_app_id IS '杉德代理号';

--
-- Name: COLUMN hmpay_isv_key_config.private_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.hmpay_isv_key_config.private_key IS '商户RSA私钥';

--
-- Name: COLUMN hmpay_isv_key_config.public_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.hmpay_isv_key_config.public_key IS '杉德RSA公钥';

--
-- Name: COLUMN hmpay_isv_key_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.hmpay_isv_key_config.creator IS '创建者ID';

--
-- Name: COLUMN hmpay_isv_key_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.hmpay_isv_key_config.create_time IS '创建时间';

--
-- Name: COLUMN hmpay_isv_key_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.hmpay_isv_key_config.last_modifier IS '最后修改者ID';

--
-- Name: COLUMN hmpay_isv_key_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.hmpay_isv_key_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN hmpay_isv_key_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.hmpay_isv_key_config.version IS '版本号';

--
-- Name: COLUMN hmpay_isv_key_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.hmpay_isv_key_config.deleted IS '删除标志';

--
-- Name: COLUMN hmpay_isv_key_config.sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.hmpay_isv_key_config.sandbox IS '是否沙箱环境';

--
-- Name: iam_mail_template; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.iam_mail_template (
    id bigint NOT NULL,
    template_code character varying(50) NOT NULL,
    language character varying(10) NOT NULL,
    subject character varying(200) NOT NULL,
    title character varying(100) NOT NULL,
    content text NOT NULL,
    tip text,
    footer character varying(500),
    creator bigint,
    last_modifier bigint,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    create_time timestamp(6) with time zone,
    last_modified_time timestamp(6) with time zone
);

--
-- Name: TABLE iam_mail_template; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.iam_mail_template IS '邮件模板自定义';

--
-- Name: COLUMN iam_mail_template.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_mail_template.id IS '主键';

--
-- Name: COLUMN iam_mail_template.template_code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_mail_template.template_code IS '模板编码';

--
-- Name: COLUMN iam_mail_template.language; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_mail_template.language IS '语言';

--
-- Name: COLUMN iam_mail_template.subject; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_mail_template.subject IS '邮件主题';

--
-- Name: COLUMN iam_mail_template.title; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_mail_template.title IS '邮件标题';

--
-- Name: COLUMN iam_mail_template.content; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_mail_template.content IS '正文文案';

--
-- Name: COLUMN iam_mail_template.tip; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_mail_template.tip IS '提示行文案';

--
-- Name: COLUMN iam_mail_template.footer; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_mail_template.footer IS '页脚文案';

--
-- Name: COLUMN iam_mail_template.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_mail_template.creator IS '创建人';

--
-- Name: COLUMN iam_mail_template.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_mail_template.last_modifier IS '最后修改人';

--
-- Name: COLUMN iam_mail_template.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_mail_template.version IS '版本号, 使用乐观锁';

--
-- Name: COLUMN iam_mail_template.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_mail_template.deleted IS '删除标识';

--
-- Name: COLUMN iam_mail_template.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_mail_template.create_time IS '创建时间';

--
-- Name: COLUMN iam_mail_template.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_mail_template.last_modified_time IS '最后修改时间';

--
-- Name: iam_perm_code; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.iam_perm_code (
    id bigint NOT NULL,
    code character varying(100) NOT NULL,
    menu_code character varying(100),
    internal boolean DEFAULT false,
    remark character varying(500),
    creator bigint,
    last_modifier bigint,
    version integer DEFAULT 0,
    deleted boolean DEFAULT false NOT NULL,
    create_time timestamp with time zone,
    last_modified_time timestamp with time zone,
    i18n_key character varying(200)
);

--
-- Name: TABLE iam_perm_code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.iam_perm_code IS '权限码';

--
-- Name: COLUMN iam_perm_code.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_perm_code.id IS '主键';

--
-- Name: COLUMN iam_perm_code.code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_perm_code.code IS '权限码编码';

--
-- Name: COLUMN iam_perm_code.menu_code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_perm_code.menu_code IS '菜单编码';

--
-- Name: COLUMN iam_perm_code.internal; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_perm_code.internal IS '是否系统内置';

--
-- Name: COLUMN iam_perm_code.remark; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_perm_code.remark IS '备注';

--
-- Name: COLUMN iam_perm_code.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_perm_code.creator IS '创建者ID';

--
-- Name: COLUMN iam_perm_code.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_perm_code.last_modifier IS '最后修改ID';

--
-- Name: COLUMN iam_perm_code.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_perm_code.version IS '版本号';

--
-- Name: COLUMN iam_perm_code.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_perm_code.deleted IS '删除标志';

--
-- Name: COLUMN iam_perm_code.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_perm_code.create_time IS '创建时间';

--
-- Name: COLUMN iam_perm_code.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_perm_code.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN iam_perm_code.i18n_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_perm_code.i18n_key IS '国际化key';

--
-- Name: iam_perm_menu; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.iam_perm_menu (
    id bigint NOT NULL,
    pid bigint,
    menu_code character varying(100),
    client_code character varying(100),
    i18n_key character varying(200),
    icon character varying(200),
    hidden boolean DEFAULT false,
    hide_children_menu boolean DEFAULT false,
    component character varying(500),
    path character varying(500),
    redirect character varying(500),
    sort_no double precision,
    keep_alive boolean DEFAULT false,
    affix_tab boolean DEFAULT false,
    creator bigint,
    last_modifier bigint,
    version integer DEFAULT 0,
    deleted boolean DEFAULT false NOT NULL,
    menu_type character varying(20),
    badge character varying(50),
    badge_type character varying(20),
    badge_variants character varying(50),
    iframe_src character varying(500),
    link character varying(500),
    create_time timestamp(6) with time zone,
    last_modified_time timestamp(6) with time zone,
    query_sync boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE iam_perm_menu; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.iam_perm_menu IS '菜单权限配置';

--
-- Name: COLUMN iam_perm_menu.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_perm_menu.id IS '主键';

--
-- Name: COLUMN iam_perm_menu.pid; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_perm_menu.pid IS '父菜单ID,0表示根菜单';

--
-- Name: COLUMN iam_perm_menu.menu_code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_perm_menu.menu_code IS '菜单编码';

--
-- Name: COLUMN iam_perm_menu.client_code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_perm_menu.client_code IS '关联终端code';

--
-- Name: COLUMN iam_perm_menu.i18n_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_perm_menu.i18n_key IS '国际化key';

--
-- Name: COLUMN iam_perm_menu.icon; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_perm_menu.icon IS '菜单图标';

--
-- Name: COLUMN iam_perm_menu.hidden; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_perm_menu.hidden IS '是否隐藏';

--
-- Name: COLUMN iam_perm_menu.hide_children_menu; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_perm_menu.hide_children_menu IS '是否隐藏子菜单';

--
-- Name: COLUMN iam_perm_menu.component; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_perm_menu.component IS '组件';

--
-- Name: COLUMN iam_perm_menu.path; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_perm_menu.path IS '访问路径';

--
-- Name: COLUMN iam_perm_menu.redirect; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_perm_menu.redirect IS '菜单跳转地址';

--
-- Name: COLUMN iam_perm_menu.sort_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_perm_menu.sort_no IS '菜单排序';

--
-- Name: COLUMN iam_perm_menu.keep_alive; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_perm_menu.keep_alive IS '是否开启页面缓存';

--
-- Name: COLUMN iam_perm_menu.affix_tab; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_perm_menu.affix_tab IS '是否固定标签页';

--
-- Name: COLUMN iam_perm_menu.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_perm_menu.creator IS '创建者ID';

--
-- Name: COLUMN iam_perm_menu.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_perm_menu.last_modifier IS '最后修改ID';

--
-- Name: COLUMN iam_perm_menu.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_perm_menu.version IS '版本号';

--
-- Name: COLUMN iam_perm_menu.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_perm_menu.deleted IS '删除标志';

--
-- Name: COLUMN iam_perm_menu.menu_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_perm_menu.menu_type IS '菜单类型';

--
-- Name: COLUMN iam_perm_menu.badge; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_perm_menu.badge IS '徽章显示文本';

--
-- Name: COLUMN iam_perm_menu.badge_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_perm_menu.badge_type IS '徽章类型';

--
-- Name: COLUMN iam_perm_menu.badge_variants; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_perm_menu.badge_variants IS '徽章样式变体';

--
-- Name: COLUMN iam_perm_menu.iframe_src; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_perm_menu.iframe_src IS '内嵌页面URL地址';

--
-- Name: COLUMN iam_perm_menu.link; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_perm_menu.link IS '外部链接URL地址';

--
-- Name: COLUMN iam_perm_menu.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_perm_menu.create_time IS '创建时间';

--
-- Name: COLUMN iam_perm_menu.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_perm_menu.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN iam_perm_menu.query_sync; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_perm_menu.query_sync IS 'query参数同步页签';

--
-- Name: iam_role; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.iam_role (
    id bigint NOT NULL,
    code character varying(100) NOT NULL,
    client_code character varying(100) NOT NULL,
    internal boolean DEFAULT false,
    remark character varying(500),
    creator bigint,
    last_modifier bigint,
    version integer DEFAULT 0,
    deleted boolean DEFAULT false NOT NULL,
    create_time timestamp with time zone,
    last_modified_time timestamp with time zone,
    i18n_key character varying(200)
);

--
-- Name: TABLE iam_role; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.iam_role IS '角色';

--
-- Name: COLUMN iam_role.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_role.id IS '主键';

--
-- Name: COLUMN iam_role.code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_role.code IS '角色编码';

--
-- Name: COLUMN iam_role.client_code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_role.client_code IS '终端编码';

--
-- Name: COLUMN iam_role.internal; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_role.internal IS '是否系统内置';

--
-- Name: COLUMN iam_role.remark; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_role.remark IS '备注';

--
-- Name: COLUMN iam_role.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_role.creator IS '创建者ID';

--
-- Name: COLUMN iam_role.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_role.last_modifier IS '最后修改ID';

--
-- Name: COLUMN iam_role.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_role.version IS '版本号';

--
-- Name: COLUMN iam_role.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_role.deleted IS '删除标志';

--
-- Name: COLUMN iam_role.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_role.create_time IS '创建时间';

--
-- Name: COLUMN iam_role.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_role.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN iam_role.i18n_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_role.i18n_key IS '国际化key';

--
-- Name: iam_role_code; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.iam_role_code (
    id bigint NOT NULL,
    role_id bigint NOT NULL,
    code_id bigint NOT NULL
);

--
-- Name: TABLE iam_role_code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.iam_role_code IS '角色权限码关系';

--
-- Name: COLUMN iam_role_code.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_role_code.id IS '主键';

--
-- Name: COLUMN iam_role_code.role_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_role_code.role_id IS '角色ID';

--
-- Name: COLUMN iam_role_code.code_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_role_code.code_id IS '权限码ID';

--
-- Name: iam_role_menu; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.iam_role_menu (
    id bigint NOT NULL,
    role_id bigint NOT NULL,
    menu_id bigint NOT NULL
);

--
-- Name: TABLE iam_role_menu; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.iam_role_menu IS '角色-菜单关联表';

--
-- Name: COLUMN iam_role_menu.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_role_menu.id IS '主键';

--
-- Name: COLUMN iam_role_menu.role_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_role_menu.role_id IS '角色ID';

--
-- Name: COLUMN iam_role_menu.menu_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_role_menu.menu_id IS '菜单ID';

--
-- Name: iam_social_login_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.iam_social_login_config (
    id bigint NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0,
    deleted boolean DEFAULT false NOT NULL,
    source character varying(32) NOT NULL,
    client_id character varying(128),
    client_secret character varying(256),
    extra jsonb DEFAULT '{}'::jsonb,
    configured boolean DEFAULT false,
    enabled boolean DEFAULT false
);

--
-- Name: TABLE iam_social_login_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.iam_social_login_config IS '第三方平台登录配置表';

--
-- Name: COLUMN iam_social_login_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_social_login_config.id IS '主键';

--
-- Name: COLUMN iam_social_login_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_social_login_config.creator IS '创建人';

--
-- Name: COLUMN iam_social_login_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_social_login_config.create_time IS '创建时间';

--
-- Name: COLUMN iam_social_login_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_social_login_config.last_modifier IS '最后修改人';

--
-- Name: COLUMN iam_social_login_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_social_login_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN iam_social_login_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_social_login_config.version IS '乐观锁';

--
-- Name: COLUMN iam_social_login_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_social_login_config.deleted IS '逻辑删除';

--
-- Name: COLUMN iam_social_login_config.source; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_social_login_config.source IS '平台编码';

--
-- Name: COLUMN iam_social_login_config.client_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_social_login_config.client_id IS '客户端ID';

--
-- Name: COLUMN iam_social_login_config.client_secret; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_social_login_config.client_secret IS '客户端密钥';

--
-- Name: COLUMN iam_social_login_config.extra; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_social_login_config.extra IS '平台特有配置';

--
-- Name: COLUMN iam_social_login_config.configured; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_social_login_config.configured IS '是否已完成配置';

--
-- Name: COLUMN iam_social_login_config.enabled; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_social_login_config.enabled IS '是否启用';

--
-- Name: iam_user_dashboard_preference; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.iam_user_dashboard_preference (
    id bigint NOT NULL,
    user_id bigint NOT NULL,
    client_code character varying(32) NOT NULL,
    entries jsonb DEFAULT '[]'::jsonb NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    terminal character varying(16) DEFAULT 'web'::character varying NOT NULL
);

--
-- Name: TABLE iam_user_dashboard_preference; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.iam_user_dashboard_preference IS '用户工作台快捷入口偏好';

--
-- Name: COLUMN iam_user_dashboard_preference.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_dashboard_preference.id IS '主键';

--
-- Name: COLUMN iam_user_dashboard_preference.user_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_dashboard_preference.user_id IS '用户ID';

--
-- Name: COLUMN iam_user_dashboard_preference.client_code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_dashboard_preference.client_code IS '终端编码';

--
-- Name: COLUMN iam_user_dashboard_preference.entries; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_dashboard_preference.entries IS '已选快捷入口有序序列';

--
-- Name: COLUMN iam_user_dashboard_preference.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_dashboard_preference.creator IS '创建人ID';

--
-- Name: COLUMN iam_user_dashboard_preference.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_dashboard_preference.create_time IS '创建时间';

--
-- Name: COLUMN iam_user_dashboard_preference.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_dashboard_preference.last_modifier IS '最后修改人ID';

--
-- Name: COLUMN iam_user_dashboard_preference.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_dashboard_preference.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN iam_user_dashboard_preference.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_dashboard_preference.version IS '乐观锁版本号';

--
-- Name: COLUMN iam_user_dashboard_preference.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_dashboard_preference.deleted IS '逻辑删除标志';

--
-- Name: COLUMN iam_user_dashboard_preference.terminal; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_dashboard_preference.terminal IS '请求终端';

--
-- Name: iam_user_expand_info; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.iam_user_expand_info (
    id bigint NOT NULL,
    sex character varying(10),
    avatar character varying(500),
    birthday date,
    last_login_ip character varying(100),
    login_count integer,
    register_source character varying(100),
    register_channel character varying(100),
    creator bigint,
    last_modifier bigint,
    version integer DEFAULT 0,
    deleted boolean DEFAULT false NOT NULL,
    create_time timestamp with time zone,
    last_modified_time timestamp with time zone,
    last_login_time timestamp with time zone,
    register_time timestamp with time zone,
    current_login_time timestamp with time zone
);

--
-- Name: TABLE iam_user_expand_info; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.iam_user_expand_info IS '用户扩展信息';

--
-- Name: COLUMN iam_user_expand_info.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_expand_info.id IS '主键';

--
-- Name: COLUMN iam_user_expand_info.sex; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_expand_info.sex IS '性别';

--
-- Name: COLUMN iam_user_expand_info.avatar; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_expand_info.avatar IS '头像图片ID';

--
-- Name: COLUMN iam_user_expand_info.birthday; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_expand_info.birthday IS '生日';

--
-- Name: COLUMN iam_user_expand_info.last_login_ip; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_expand_info.last_login_ip IS '最后登录IP';

--
-- Name: COLUMN iam_user_expand_info.login_count; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_expand_info.login_count IS '登录次数';

--
-- Name: COLUMN iam_user_expand_info.register_source; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_expand_info.register_source IS '注册来源';

--
-- Name: COLUMN iam_user_expand_info.register_channel; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_expand_info.register_channel IS '注册渠道';

--
-- Name: COLUMN iam_user_expand_info.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_expand_info.creator IS '创建者ID';

--
-- Name: COLUMN iam_user_expand_info.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_expand_info.last_modifier IS '最后修改ID';

--
-- Name: COLUMN iam_user_expand_info.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_expand_info.version IS '版本号';

--
-- Name: COLUMN iam_user_expand_info.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_expand_info.deleted IS '删除标志';

--
-- Name: COLUMN iam_user_expand_info.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_expand_info.create_time IS '创建时间';

--
-- Name: COLUMN iam_user_expand_info.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_expand_info.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN iam_user_expand_info.last_login_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_expand_info.last_login_time IS '上次登录时间';

--
-- Name: COLUMN iam_user_expand_info.register_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_expand_info.register_time IS '注册时间';

--
-- Name: COLUMN iam_user_expand_info.current_login_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_expand_info.current_login_time IS '本次登录时间';

--
-- Name: iam_user_info; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.iam_user_info (
    id bigint NOT NULL,
    name character varying(100) NOT NULL,
    client_code character varying(100) NOT NULL,
    account character varying(100) NOT NULL,
    password character varying(200) NOT NULL,
    phone character varying(50),
    email character varying(100),
    administrator boolean DEFAULT false,
    status character varying(32) DEFAULT 'normal'::character varying,
    creator bigint,
    last_modifier bigint,
    version integer DEFAULT 0,
    deleted boolean DEFAULT false NOT NULL,
    create_time timestamp with time zone,
    last_modified_time timestamp with time zone
);

--
-- Name: TABLE iam_user_info; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.iam_user_info IS '用户核心信息';

--
-- Name: COLUMN iam_user_info.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_info.id IS '主键';

--
-- Name: COLUMN iam_user_info.name; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_info.name IS '名称';

--
-- Name: COLUMN iam_user_info.client_code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_info.client_code IS '终端编码';

--
-- Name: COLUMN iam_user_info.account; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_info.account IS '账号';

--
-- Name: COLUMN iam_user_info.password; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_info.password IS '密码';

--
-- Name: COLUMN iam_user_info.phone; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_info.phone IS '手机号';

--
-- Name: COLUMN iam_user_info.email; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_info.email IS '邮箱';

--
-- Name: COLUMN iam_user_info.administrator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_info.administrator IS '是否管理员';

--
-- Name: COLUMN iam_user_info.status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_info.status IS '账号状态';

--
-- Name: COLUMN iam_user_info.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_info.creator IS '创建者ID';

--
-- Name: COLUMN iam_user_info.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_info.last_modifier IS '最后修改ID';

--
-- Name: COLUMN iam_user_info.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_info.version IS '版本号';

--
-- Name: COLUMN iam_user_info.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_info.deleted IS '删除标志';

--
-- Name: COLUMN iam_user_info.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_info.create_time IS '创建时间';

--
-- Name: COLUMN iam_user_info.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_info.last_modified_time IS '最后修改时间';

--
-- Name: iam_user_passkey; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.iam_user_passkey (
    id bigint NOT NULL,
    user_id bigint NOT NULL,
    client_code character varying(32) NOT NULL,
    credential_id character varying(512) NOT NULL,
    public_key character varying(1024) NOT NULL,
    sign_count bigint DEFAULT 0 NOT NULL,
    device_name character varying(128),
    transports character varying(128),
    backup_eligible boolean DEFAULT false NOT NULL,
    backup_state boolean DEFAULT false NOT NULL,
    last_used_time timestamp(6) with time zone,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE iam_user_passkey; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.iam_user_passkey IS '用户通行密钥';

--
-- Name: COLUMN iam_user_passkey.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_passkey.id IS '主键';

--
-- Name: COLUMN iam_user_passkey.user_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_passkey.user_id IS '用户ID';

--
-- Name: COLUMN iam_user_passkey.client_code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_passkey.client_code IS '终端编码';

--
-- Name: COLUMN iam_user_passkey.credential_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_passkey.credential_id IS 'WebAuthn凭据ID';

--
-- Name: COLUMN iam_user_passkey.public_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_passkey.public_key IS 'COSE 公钥';

--
-- Name: COLUMN iam_user_passkey.sign_count; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_passkey.sign_count IS '签名计数';

--
-- Name: COLUMN iam_user_passkey.device_name; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_passkey.device_name IS '设备可辨识名';

--
-- Name: COLUMN iam_user_passkey.transports; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_passkey.transports IS '凭据传输方式';

--
-- Name: COLUMN iam_user_passkey.backup_eligible; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_passkey.backup_eligible IS '凭据是否可多设备同步';

--
-- Name: COLUMN iam_user_passkey.backup_state; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_passkey.backup_state IS '凭据当前是否处于同步状态';

--
-- Name: COLUMN iam_user_passkey.last_used_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_passkey.last_used_time IS '最后使用时间';

--
-- Name: COLUMN iam_user_passkey.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_passkey.creator IS '创建者ID';

--
-- Name: COLUMN iam_user_passkey.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_passkey.create_time IS '创建时间';

--
-- Name: COLUMN iam_user_passkey.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_passkey.last_modifier IS '最后修改者ID';

--
-- Name: COLUMN iam_user_passkey.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_passkey.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN iam_user_passkey.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_passkey.version IS '版本号';

--
-- Name: COLUMN iam_user_passkey.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_passkey.deleted IS '逻辑删除标志';

--
-- Name: iam_user_password_history; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.iam_user_password_history (
    id bigint NOT NULL,
    user_id bigint NOT NULL,
    password character varying(200) NOT NULL,
    creator bigint,
    create_time timestamp with time zone
);

--
-- Name: TABLE iam_user_password_history; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.iam_user_password_history IS '用户密码历史表';

--
-- Name: COLUMN iam_user_password_history.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_password_history.id IS '主键';

--
-- Name: COLUMN iam_user_password_history.user_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_password_history.user_id IS '用户ID';

--
-- Name: COLUMN iam_user_password_history.password; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_password_history.password IS '密码';

--
-- Name: COLUMN iam_user_password_history.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_password_history.creator IS '创建者ID';

--
-- Name: COLUMN iam_user_password_history.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_password_history.create_time IS '创建时间';

--
-- Name: iam_user_password_security; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.iam_user_password_security (
    id bigint NOT NULL,
    password_error_count integer,
    lock_time timestamp(6) with time zone,
    password_expire_time timestamp(6) with time zone,
    last_change_password_time timestamp(6) with time zone,
    initial_password boolean DEFAULT false,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0,
    deleted boolean DEFAULT false NOT NULL,
    last_failure_time timestamp with time zone
);

--
-- Name: TABLE iam_user_password_security; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.iam_user_password_security IS '用户密码安全信息';

--
-- Name: COLUMN iam_user_password_security.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_password_security.id IS '主键';

--
-- Name: COLUMN iam_user_password_security.password_error_count; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_password_security.password_error_count IS '密码错误次数';

--
-- Name: COLUMN iam_user_password_security.lock_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_password_security.lock_time IS '锁定结束时间';

--
-- Name: COLUMN iam_user_password_security.password_expire_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_password_security.password_expire_time IS '密码过期时间';

--
-- Name: COLUMN iam_user_password_security.last_change_password_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_password_security.last_change_password_time IS '上次修改密码时间';

--
-- Name: COLUMN iam_user_password_security.initial_password; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_password_security.initial_password IS '是否初始密码';

--
-- Name: COLUMN iam_user_password_security.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_password_security.creator IS '创建者ID';

--
-- Name: COLUMN iam_user_password_security.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_password_security.create_time IS '创建时间';

--
-- Name: COLUMN iam_user_password_security.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_password_security.last_modifier IS '最后修改ID';

--
-- Name: COLUMN iam_user_password_security.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_password_security.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN iam_user_password_security.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_password_security.version IS '版本号';

--
-- Name: COLUMN iam_user_password_security.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_password_security.deleted IS '删除标志';

--
-- Name: COLUMN iam_user_password_security.last_failure_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_password_security.last_failure_time IS '上次登录失败时间';

--
-- Name: iam_user_role; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.iam_user_role (
    id bigint NOT NULL,
    user_id bigint NOT NULL,
    role_id bigint NOT NULL
);

--
-- Name: TABLE iam_user_role; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.iam_user_role IS '用户角色关系';

--
-- Name: COLUMN iam_user_role.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_role.id IS '主键';

--
-- Name: COLUMN iam_user_role.user_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_role.user_id IS '用户ID';

--
-- Name: COLUMN iam_user_role.role_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_role.role_id IS '角色ID';

--
-- Name: iam_user_social; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.iam_user_social (
    id bigint NOT NULL,
    user_id bigint NOT NULL,
    client_code character varying(32) DEFAULT 'admin'::character varying NOT NULL,
    source character varying(32) NOT NULL,
    open_id character varying(128) NOT NULL,
    username character varying(128),
    avatar character varying(512),
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE iam_user_social; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.iam_user_social IS '用户第三方账号绑定';

--
-- Name: COLUMN iam_user_social.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_social.id IS '主键';

--
-- Name: COLUMN iam_user_social.user_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_social.user_id IS '本地用户ID';

--
-- Name: COLUMN iam_user_social.client_code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_social.client_code IS '终端编码';

--
-- Name: COLUMN iam_user_social.source; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_social.source IS '平台编码';

--
-- Name: COLUMN iam_user_social.open_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_social.open_id IS '平台用户ID';

--
-- Name: COLUMN iam_user_social.username; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_social.username IS '平台昵称';

--
-- Name: COLUMN iam_user_social.avatar; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_social.avatar IS '平台头像';

--
-- Name: COLUMN iam_user_social.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_social.creator IS '创建者ID';

--
-- Name: COLUMN iam_user_social.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_social.create_time IS '创建时间';

--
-- Name: COLUMN iam_user_social.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_social.last_modifier IS '最后修改者ID';

--
-- Name: COLUMN iam_user_social.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_social.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN iam_user_social.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_social.version IS '版本号';

--
-- Name: COLUMN iam_user_social.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_social.deleted IS '删除标志';

--
-- Name: iam_user_two_factor; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.iam_user_two_factor (
    id bigint NOT NULL,
    user_id bigint NOT NULL,
    secret character varying(512) NOT NULL,
    backup_codes jsonb,
    backup_codes_remaining integer DEFAULT 0 NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE iam_user_two_factor; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.iam_user_two_factor IS '用户双因素认证绑定记录';

--
-- Name: COLUMN iam_user_two_factor.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_two_factor.id IS '主键';

--
-- Name: COLUMN iam_user_two_factor.user_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_two_factor.user_id IS '用户ID';

--
-- Name: COLUMN iam_user_two_factor.secret; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_two_factor.secret IS 'TOTP 密钥';

--
-- Name: COLUMN iam_user_two_factor.backup_codes; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_two_factor.backup_codes IS '备用验证码';

--
-- Name: COLUMN iam_user_two_factor.backup_codes_remaining; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_two_factor.backup_codes_remaining IS '剩余可用备用验证码数量';

--
-- Name: COLUMN iam_user_two_factor.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_two_factor.creator IS '创建人ID';

--
-- Name: COLUMN iam_user_two_factor.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_two_factor.create_time IS '创建时间';

--
-- Name: COLUMN iam_user_two_factor.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_two_factor.last_modifier IS '最后修改人ID';

--
-- Name: COLUMN iam_user_two_factor.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_two_factor.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN iam_user_two_factor.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_two_factor.version IS '版本号';

--
-- Name: COLUMN iam_user_two_factor.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.iam_user_two_factor.deleted IS '逻辑删除标志';

--
-- Name: jee_pay_key_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.jee_pay_key_config (
    id bigint NOT NULL,
    mch_no character varying(64),
    channel_mch_no character varying(64),
    server_url character varying(255),
    jeepay_mch_no character varying(64),
    app_id character varying(64),
    app_secret text,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE jee_pay_key_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.jee_pay_key_config IS 'Jeepay计全通道密钥配置';

--
-- Name: COLUMN jee_pay_key_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.jee_pay_key_config.id IS '主键';

--
-- Name: COLUMN jee_pay_key_config.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.jee_pay_key_config.mch_no IS '商户编号';

--
-- Name: COLUMN jee_pay_key_config.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.jee_pay_key_config.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN jee_pay_key_config.server_url; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.jee_pay_key_config.server_url IS 'Jeepay平台网关地址';

--
-- Name: COLUMN jee_pay_key_config.jeepay_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.jee_pay_key_config.jeepay_mch_no IS 'Jeepay商户号';

--
-- Name: COLUMN jee_pay_key_config.app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.jee_pay_key_config.app_id IS 'Jeepay应用ID';

--
-- Name: COLUMN jee_pay_key_config.app_secret; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.jee_pay_key_config.app_secret IS '应用密钥';

--
-- Name: COLUMN jee_pay_key_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.jee_pay_key_config.creator IS '创建者ID';

--
-- Name: COLUMN jee_pay_key_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.jee_pay_key_config.create_time IS '创建时间';

--
-- Name: COLUMN jee_pay_key_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.jee_pay_key_config.last_modifier IS '最后修改者ID';

--
-- Name: COLUMN jee_pay_key_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.jee_pay_key_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN jee_pay_key_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.jee_pay_key_config.version IS '版本号';

--
-- Name: COLUMN jee_pay_key_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.jee_pay_key_config.deleted IS '删除标志';

--
-- Name: jlpay_direct_key_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.jlpay_direct_key_config (
    id bigint NOT NULL,
    mch_no character varying(64),
    channel_mch_no character varying(64),
    app_id character varying(64),
    mch_id character varying(64),
    term_no character varying(64),
    merchant_private_key text,
    platform_public_key text,
    sandbox boolean DEFAULT false,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE jlpay_direct_key_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.jlpay_direct_key_config IS '嘉联直连配置';

--
-- Name: COLUMN jlpay_direct_key_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.jlpay_direct_key_config.id IS '主键';

--
-- Name: COLUMN jlpay_direct_key_config.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.jlpay_direct_key_config.mch_no IS '商户编号';

--
-- Name: COLUMN jlpay_direct_key_config.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.jlpay_direct_key_config.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN jlpay_direct_key_config.app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.jlpay_direct_key_config.app_id IS '嘉联开放平台应用appid';

--
-- Name: COLUMN jlpay_direct_key_config.mch_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.jlpay_direct_key_config.mch_id IS '嘉联商户号';

--
-- Name: COLUMN jlpay_direct_key_config.term_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.jlpay_direct_key_config.term_no IS '嘉联终端号';

--
-- Name: COLUMN jlpay_direct_key_config.merchant_private_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.jlpay_direct_key_config.merchant_private_key IS '商户SM2私钥';

--
-- Name: COLUMN jlpay_direct_key_config.platform_public_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.jlpay_direct_key_config.platform_public_key IS '嘉联平台SM2公钥';

--
-- Name: COLUMN jlpay_direct_key_config.sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.jlpay_direct_key_config.sandbox IS '是否沙箱环境';

--
-- Name: COLUMN jlpay_direct_key_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.jlpay_direct_key_config.creator IS '创建者ID';

--
-- Name: COLUMN jlpay_direct_key_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.jlpay_direct_key_config.create_time IS '创建时间';

--
-- Name: COLUMN jlpay_direct_key_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.jlpay_direct_key_config.last_modifier IS '最后修改者ID';

--
-- Name: COLUMN jlpay_direct_key_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.jlpay_direct_key_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN jlpay_direct_key_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.jlpay_direct_key_config.version IS '版本号';

--
-- Name: COLUMN jlpay_direct_key_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.jlpay_direct_key_config.deleted IS '删除标志';

--
-- Name: kuaiqian_direct_key_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.kuaiqian_direct_key_config (
    id bigint NOT NULL,
    mch_no character varying(64),
    channel_mch_no character varying(64),
    member_code character varying(64),
    vendor_member_code character varying(64),
    merchant_id character varying(64),
    terminal_id character varying(64),
    merchant_cert_pfx text,
    merchant_cert_password text,
    platform_cert text,
    ssl_cert_p12 text,
    ssl_cert_password text,
    sandbox boolean DEFAULT false,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE kuaiqian_direct_key_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.kuaiqian_direct_key_config IS '快钱直连配置';

--
-- Name: COLUMN kuaiqian_direct_key_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.kuaiqian_direct_key_config.id IS '主键';

--
-- Name: COLUMN kuaiqian_direct_key_config.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.kuaiqian_direct_key_config.mch_no IS '商户编号';

--
-- Name: COLUMN kuaiqian_direct_key_config.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.kuaiqian_direct_key_config.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN kuaiqian_direct_key_config.member_code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.kuaiqian_direct_key_config.member_code IS '快钱会员号/账户号';

--
-- Name: COLUMN kuaiqian_direct_key_config.vendor_member_code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.kuaiqian_direct_key_config.vendor_member_code IS '服务商快钱子账户号';

--
-- Name: COLUMN kuaiqian_direct_key_config.merchant_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.kuaiqian_direct_key_config.merchant_id IS '当面付商户号';

--
-- Name: COLUMN kuaiqian_direct_key_config.terminal_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.kuaiqian_direct_key_config.terminal_id IS '当面付终端号';

--
-- Name: COLUMN kuaiqian_direct_key_config.merchant_cert_pfx; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.kuaiqian_direct_key_config.merchant_cert_pfx IS '商户证书pfx';

--
-- Name: COLUMN kuaiqian_direct_key_config.merchant_cert_password; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.kuaiqian_direct_key_config.merchant_cert_password IS '商户证书密码';

--
-- Name: COLUMN kuaiqian_direct_key_config.platform_cert; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.kuaiqian_direct_key_config.platform_cert IS '快钱平台证书';

--
-- Name: COLUMN kuaiqian_direct_key_config.ssl_cert_p12; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.kuaiqian_direct_key_config.ssl_cert_p12 IS 'SSL客户端证书p12';

--
-- Name: COLUMN kuaiqian_direct_key_config.ssl_cert_password; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.kuaiqian_direct_key_config.ssl_cert_password IS 'SSL 客户端证书密码';

--
-- Name: COLUMN kuaiqian_direct_key_config.sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.kuaiqian_direct_key_config.sandbox IS '是否沙箱环境';

--
-- Name: COLUMN kuaiqian_direct_key_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.kuaiqian_direct_key_config.creator IS '创建者ID';

--
-- Name: COLUMN kuaiqian_direct_key_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.kuaiqian_direct_key_config.create_time IS '创建时间';

--
-- Name: COLUMN kuaiqian_direct_key_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.kuaiqian_direct_key_config.last_modifier IS '最后修改者ID';

--
-- Name: COLUMN kuaiqian_direct_key_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.kuaiqian_direct_key_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN kuaiqian_direct_key_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.kuaiqian_direct_key_config.version IS '版本号';

--
-- Name: COLUMN kuaiqian_direct_key_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.kuaiqian_direct_key_config.deleted IS '删除标志';

--
-- Name: lakala_isv_channel_merchant; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.lakala_isv_channel_merchant (
    id bigint NOT NULL,
    mch_no character varying(64) NOT NULL,
    channel_mch_no character varying(64) NOT NULL,
    product character varying(32) NOT NULL,
    lakala_mch_no character varying(64) NOT NULL,
    term_no character varying(64),
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    sandbox boolean DEFAULT false
);

--
-- Name: TABLE lakala_isv_channel_merchant; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.lakala_isv_channel_merchant IS '拉卡拉通道商户绑定';

--
-- Name: COLUMN lakala_isv_channel_merchant.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.lakala_isv_channel_merchant.id IS '主键';

--
-- Name: COLUMN lakala_isv_channel_merchant.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.lakala_isv_channel_merchant.mch_no IS '平台商户编号';

--
-- Name: COLUMN lakala_isv_channel_merchant.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.lakala_isv_channel_merchant.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN lakala_isv_channel_merchant.product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.lakala_isv_channel_merchant.product IS '所属支付产品';

--
-- Name: COLUMN lakala_isv_channel_merchant.lakala_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.lakala_isv_channel_merchant.lakala_mch_no IS '拉卡拉商户编号';

--
-- Name: COLUMN lakala_isv_channel_merchant.term_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.lakala_isv_channel_merchant.term_no IS '终端号';

--
-- Name: COLUMN lakala_isv_channel_merchant.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.lakala_isv_channel_merchant.creator IS '创建人ID';

--
-- Name: COLUMN lakala_isv_channel_merchant.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.lakala_isv_channel_merchant.create_time IS '创建时间';

--
-- Name: COLUMN lakala_isv_channel_merchant.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.lakala_isv_channel_merchant.last_modifier IS '最后修改人ID';

--
-- Name: COLUMN lakala_isv_channel_merchant.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.lakala_isv_channel_merchant.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN lakala_isv_channel_merchant.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.lakala_isv_channel_merchant.version IS '乐观锁版本号';

--
-- Name: COLUMN lakala_isv_channel_merchant.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.lakala_isv_channel_merchant.deleted IS '逻辑删除标志';

--
-- Name: COLUMN lakala_isv_channel_merchant.sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.lakala_isv_channel_merchant.sandbox IS '是否沙箱环境商户';

--
-- Name: lakala_isv_key_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.lakala_isv_key_config (
    id bigint NOT NULL,
    product character varying(32) NOT NULL,
    lkl_app_id character varying(64),
    mch_serial_no character varying(128),
    private_key text,
    public_key text,
    sm4_key character varying(128),
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    org_code character varying(64),
    sandbox boolean DEFAULT false
);

--
-- Name: TABLE lakala_isv_key_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.lakala_isv_key_config IS '拉卡拉服务商密钥配置';

--
-- Name: COLUMN lakala_isv_key_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.lakala_isv_key_config.id IS '主键';

--
-- Name: COLUMN lakala_isv_key_config.product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.lakala_isv_key_config.product IS '产品编码';

--
-- Name: COLUMN lakala_isv_key_config.lkl_app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.lakala_isv_key_config.lkl_app_id IS '拉卡拉应用编号';

--
-- Name: COLUMN lakala_isv_key_config.mch_serial_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.lakala_isv_key_config.mch_serial_no IS '商户证书序列号';

--
-- Name: COLUMN lakala_isv_key_config.private_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.lakala_isv_key_config.private_key IS '商户RSA私钥PEM';

--
-- Name: COLUMN lakala_isv_key_config.public_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.lakala_isv_key_config.public_key IS '拉卡拉RSA公钥PEM';

--
-- Name: COLUMN lakala_isv_key_config.sm4_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.lakala_isv_key_config.sm4_key IS 'SM4对称密钥';

--
-- Name: COLUMN lakala_isv_key_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.lakala_isv_key_config.creator IS '创建人ID';

--
-- Name: COLUMN lakala_isv_key_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.lakala_isv_key_config.create_time IS '创建时间';

--
-- Name: COLUMN lakala_isv_key_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.lakala_isv_key_config.last_modifier IS '最后修改人ID';

--
-- Name: COLUMN lakala_isv_key_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.lakala_isv_key_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN lakala_isv_key_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.lakala_isv_key_config.version IS '乐观锁版本号';

--
-- Name: COLUMN lakala_isv_key_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.lakala_isv_key_config.deleted IS '逻辑删除标志';

--
-- Name: COLUMN lakala_isv_key_config.org_code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.lakala_isv_key_config.org_code IS '机构代码';

--
-- Name: COLUMN lakala_isv_key_config.sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.lakala_isv_key_config.sandbox IS '是否沙箱环境';

--
-- Name: leshua_isv_channel_merchant; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.leshua_isv_channel_merchant (
    id bigint NOT NULL,
    mch_no character varying(64),
    channel_mch_no character varying(64),
    product character varying(32),
    sandbox boolean DEFAULT false,
    ls_mch_no character varying(64),
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE leshua_isv_channel_merchant; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.leshua_isv_channel_merchant IS '乐刷通道商户绑定';

--
-- Name: COLUMN leshua_isv_channel_merchant.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.leshua_isv_channel_merchant.id IS '主键';

--
-- Name: COLUMN leshua_isv_channel_merchant.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.leshua_isv_channel_merchant.mch_no IS '商户编号';

--
-- Name: COLUMN leshua_isv_channel_merchant.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.leshua_isv_channel_merchant.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN leshua_isv_channel_merchant.product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.leshua_isv_channel_merchant.product IS '所属支付产品';

--
-- Name: COLUMN leshua_isv_channel_merchant.sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.leshua_isv_channel_merchant.sandbox IS '是否沙箱环境商户';

--
-- Name: COLUMN leshua_isv_channel_merchant.ls_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.leshua_isv_channel_merchant.ls_mch_no IS '乐刷商户编号';

--
-- Name: COLUMN leshua_isv_channel_merchant.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.leshua_isv_channel_merchant.creator IS '创建者ID';

--
-- Name: COLUMN leshua_isv_channel_merchant.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.leshua_isv_channel_merchant.create_time IS '创建时间';

--
-- Name: COLUMN leshua_isv_channel_merchant.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.leshua_isv_channel_merchant.last_modifier IS '最后修改者ID';

--
-- Name: COLUMN leshua_isv_channel_merchant.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.leshua_isv_channel_merchant.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN leshua_isv_channel_merchant.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.leshua_isv_channel_merchant.version IS '版本号';

--
-- Name: COLUMN leshua_isv_channel_merchant.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.leshua_isv_channel_merchant.deleted IS '删除标志';

--
-- Name: leshua_isv_key_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.leshua_isv_key_config (
    id bigint NOT NULL,
    product character varying(32) NOT NULL,
    trade_key text,
    notify_key text,
    sign_type character varying(16),
    ls_isv_no character varying(64),
    sandbox boolean DEFAULT false,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE leshua_isv_key_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.leshua_isv_key_config IS '乐刷服务商密钥配置';

--
-- Name: COLUMN leshua_isv_key_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.leshua_isv_key_config.id IS '主键';

--
-- Name: COLUMN leshua_isv_key_config.product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.leshua_isv_key_config.product IS '产品编码';

--
-- Name: COLUMN leshua_isv_key_config.trade_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.leshua_isv_key_config.trade_key IS '交易密钥';

--
-- Name: COLUMN leshua_isv_key_config.notify_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.leshua_isv_key_config.notify_key IS '异步通知密钥';

--
-- Name: COLUMN leshua_isv_key_config.sign_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.leshua_isv_key_config.sign_type IS '签名类型';

--
-- Name: COLUMN leshua_isv_key_config.ls_isv_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.leshua_isv_key_config.ls_isv_no IS '乐刷服务商号';

--
-- Name: COLUMN leshua_isv_key_config.sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.leshua_isv_key_config.sandbox IS '是否沙箱环境';

--
-- Name: COLUMN leshua_isv_key_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.leshua_isv_key_config.creator IS '创建者ID';

--
-- Name: COLUMN leshua_isv_key_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.leshua_isv_key_config.create_time IS '创建时间';

--
-- Name: COLUMN leshua_isv_key_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.leshua_isv_key_config.last_modifier IS '最后修改者ID';

--
-- Name: COLUMN leshua_isv_key_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.leshua_isv_key_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN leshua_isv_key_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.leshua_isv_key_config.version IS '版本号';

--
-- Name: COLUMN leshua_isv_key_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.leshua_isv_key_config.deleted IS '删除标志';

--
-- Name: llianpay_direct_key_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.llianpay_direct_key_config (
    id bigint NOT NULL,
    mch_no character varying(64),
    channel_mch_no character varying(64),
    mch_id character varying(64),
    sub_mchid character varying(64),
    payee_uid character varying(64),
    busi_type character varying(16),
    merchant_private_key text,
    llianpay_public_key text,
    sandbox boolean DEFAULT false,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE llianpay_direct_key_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.llianpay_direct_key_config IS '连连支付直连配置';

--
-- Name: COLUMN llianpay_direct_key_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.llianpay_direct_key_config.id IS '主键';

--
-- Name: COLUMN llianpay_direct_key_config.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.llianpay_direct_key_config.mch_no IS '商户编号';

--
-- Name: COLUMN llianpay_direct_key_config.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.llianpay_direct_key_config.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN llianpay_direct_key_config.mch_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.llianpay_direct_key_config.mch_id IS '连连商户编号';

--
-- Name: COLUMN llianpay_direct_key_config.sub_mchid; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.llianpay_direct_key_config.sub_mchid IS '二级商户号';

--
-- Name: COLUMN llianpay_direct_key_config.payee_uid; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.llianpay_direct_key_config.payee_uid IS '收款方用户ID';

--
-- Name: COLUMN llianpay_direct_key_config.busi_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.llianpay_direct_key_config.busi_type IS '业务属性';

--
-- Name: COLUMN llianpay_direct_key_config.merchant_private_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.llianpay_direct_key_config.merchant_private_key IS '商户私钥';

--
-- Name: COLUMN llianpay_direct_key_config.llianpay_public_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.llianpay_direct_key_config.llianpay_public_key IS '连连平台公钥';

--
-- Name: COLUMN llianpay_direct_key_config.sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.llianpay_direct_key_config.sandbox IS '是否沙箱环境';

--
-- Name: COLUMN llianpay_direct_key_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.llianpay_direct_key_config.creator IS '创建者ID';

--
-- Name: COLUMN llianpay_direct_key_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.llianpay_direct_key_config.create_time IS '创建时间';

--
-- Name: COLUMN llianpay_direct_key_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.llianpay_direct_key_config.last_modifier IS '最后修改者ID';

--
-- Name: COLUMN llianpay_direct_key_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.llianpay_direct_key_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN llianpay_direct_key_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.llianpay_direct_key_config.version IS '版本号';

--
-- Name: COLUMN llianpay_direct_key_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.llianpay_direct_key_config.deleted IS '删除标志';

--
-- Name: long_pay_direct_key_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.long_pay_direct_key_config (
    id bigint NOT NULL,
    mch_no character varying(64),
    channel_mch_no character varying(64),
    merchant_id character varying(64),
    pos_id character varying(64),
    branch_id character varying(64),
    merchant_public_key text,
    ccb_public_key text,
    sandbox boolean DEFAULT false,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE long_pay_direct_key_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.long_pay_direct_key_config IS '建行龙支付直连配置';

--
-- Name: COLUMN long_pay_direct_key_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.long_pay_direct_key_config.id IS '主键';

--
-- Name: COLUMN long_pay_direct_key_config.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.long_pay_direct_key_config.mch_no IS '商户编号';

--
-- Name: COLUMN long_pay_direct_key_config.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.long_pay_direct_key_config.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN long_pay_direct_key_config.merchant_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.long_pay_direct_key_config.merchant_id IS '建行商户号';

--
-- Name: COLUMN long_pay_direct_key_config.pos_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.long_pay_direct_key_config.pos_id IS '建行柜台号';

--
-- Name: COLUMN long_pay_direct_key_config.branch_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.long_pay_direct_key_config.branch_id IS '建行分行号';

--
-- Name: COLUMN long_pay_direct_key_config.merchant_public_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.long_pay_direct_key_config.merchant_public_key IS '柜台公钥';

--
-- Name: COLUMN long_pay_direct_key_config.ccb_public_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.long_pay_direct_key_config.ccb_public_key IS '建行公钥';

--
-- Name: COLUMN long_pay_direct_key_config.sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.long_pay_direct_key_config.sandbox IS '是否沙箱环境';

--
-- Name: COLUMN long_pay_direct_key_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.long_pay_direct_key_config.creator IS '创建者ID';

--
-- Name: COLUMN long_pay_direct_key_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.long_pay_direct_key_config.create_time IS '创建时间';

--
-- Name: COLUMN long_pay_direct_key_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.long_pay_direct_key_config.last_modifier IS '最后修改者ID';

--
-- Name: COLUMN long_pay_direct_key_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.long_pay_direct_key_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN long_pay_direct_key_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.long_pay_direct_key_config.version IS '版本号';

--
-- Name: COLUMN long_pay_direct_key_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.long_pay_direct_key_config.deleted IS '删除标志';

--
-- Name: mch_app_info; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.mch_app_info (
    id bigint NOT NULL,
    mch_no character varying(64) NOT NULL,
    app_id character varying(64) NOT NULL,
    app_name character varying(64) NOT NULL,
    status character varying(32) NOT NULL,
    default_app boolean DEFAULT false NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0,
    deleted boolean DEFAULT false NOT NULL,
    allocation boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE mch_app_info; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.mch_app_info IS '商户应用信息';

--
-- Name: COLUMN mch_app_info.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_app_info.id IS '主键';

--
-- Name: COLUMN mch_app_info.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_app_info.mch_no IS '商户编号';

--
-- Name: COLUMN mch_app_info.app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_app_info.app_id IS '应用号';

--
-- Name: COLUMN mch_app_info.app_name; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_app_info.app_name IS '应用名称';

--
-- Name: COLUMN mch_app_info.status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_app_info.status IS '应用状态';

--
-- Name: COLUMN mch_app_info.default_app; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_app_info.default_app IS '是否默认应用';

--
-- Name: COLUMN mch_app_info.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_app_info.creator IS '创建者';

--
-- Name: COLUMN mch_app_info.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_app_info.create_time IS '创建时间';

--
-- Name: COLUMN mch_app_info.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_app_info.last_modifier IS '最后修改者';

--
-- Name: COLUMN mch_app_info.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_app_info.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN mch_app_info.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_app_info.version IS '版本号';

--
-- Name: COLUMN mch_app_info.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_app_info.deleted IS '逻辑删除';

--
-- Name: COLUMN mch_app_info.allocation; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_app_info.allocation IS '扫码付默认分账';

--
-- Name: mch_channel_merchant; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.mch_channel_merchant (
    id bigint NOT NULL,
    mch_no character varying(64),
    channel_mch_no character varying(64),
    channel_merchant_name character varying(200),
    product character varying(32),
    enable boolean DEFAULT false,
    source character varying(32),
    apply_id bigint,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0,
    deleted boolean DEFAULT false NOT NULL,
    sandbox boolean DEFAULT false,
    CONSTRAINT ck_mch_channel_merchant_active_no CHECK ((deleted OR ((channel_mch_no IS NOT NULL) AND ((channel_mch_no)::text ~ '[^[:space:]]'::text))))
);

--
-- Name: TABLE mch_channel_merchant; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.mch_channel_merchant IS '通道商户信息';

--
-- Name: COLUMN mch_channel_merchant.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_channel_merchant.id IS '主键';

--
-- Name: COLUMN mch_channel_merchant.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_channel_merchant.mch_no IS '商户编号';

--
-- Name: COLUMN mch_channel_merchant.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_channel_merchant.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN mch_channel_merchant.channel_merchant_name; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_channel_merchant.channel_merchant_name IS '商户名称';

--
-- Name: COLUMN mch_channel_merchant.product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_channel_merchant.product IS '所属支付产品';

--
-- Name: COLUMN mch_channel_merchant.enable; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_channel_merchant.enable IS '是否启用';

--
-- Name: COLUMN mch_channel_merchant.source; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_channel_merchant.source IS '创建来源';

--
-- Name: COLUMN mch_channel_merchant.apply_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_channel_merchant.apply_id IS '申请单ID';

--
-- Name: COLUMN mch_channel_merchant.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_channel_merchant.creator IS '创建者ID';

--
-- Name: COLUMN mch_channel_merchant.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_channel_merchant.create_time IS '创建时间';

--
-- Name: COLUMN mch_channel_merchant.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_channel_merchant.last_modifier IS '最后修改ID';

--
-- Name: COLUMN mch_channel_merchant.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_channel_merchant.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN mch_channel_merchant.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_channel_merchant.version IS '版本号';

--
-- Name: COLUMN mch_channel_merchant.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_channel_merchant.deleted IS '删除标志';

--
-- Name: COLUMN mch_channel_merchant.sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_channel_merchant.sandbox IS '是否沙箱环境商户';

--
-- Name: CONSTRAINT ck_mch_channel_merchant_active_no ON mch_channel_merchant; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON CONSTRAINT ck_mch_channel_merchant_active_no ON public.mch_channel_merchant IS '有效通道商户号非空白';

--
-- Name: mch_credential; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.mch_credential (
    id bigint NOT NULL,
    mch_no character varying(64),
    public_key text,
    secret_key text,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE mch_credential; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.mch_credential IS '商户对接配置';

--
-- Name: COLUMN mch_credential.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_credential.id IS '主键';

--
-- Name: COLUMN mch_credential.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_credential.mch_no IS '商户编号';

--
-- Name: COLUMN mch_credential.public_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_credential.public_key IS '商户公钥';

--
-- Name: COLUMN mch_credential.secret_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_credential.secret_key IS '通信密钥';

--
-- Name: COLUMN mch_credential.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_credential.creator IS '创建者';

--
-- Name: COLUMN mch_credential.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_credential.create_time IS '创建时间';

--
-- Name: COLUMN mch_credential.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_credential.last_modifier IS '最后修改者';

--
-- Name: COLUMN mch_credential.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_credential.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN mch_credential.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_credential.version IS '版本号';

--
-- Name: COLUMN mch_credential.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_credential.deleted IS '逻辑删除';

--
-- Name: mch_info; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.mch_info (
    id bigint NOT NULL,
    mch_no character varying(64) NOT NULL,
    mch_name character varying(128),
    mch_short_name character varying(64),
    admin_user_id bigint,
    status character varying(32),
    subject_type character varying(32),
    deleted boolean DEFAULT false NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL
);

--
-- Name: TABLE mch_info; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.mch_info IS '商户信息表';

--
-- Name: COLUMN mch_info.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_info.id IS '主键';

--
-- Name: COLUMN mch_info.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_info.mch_no IS '商户编号';

--
-- Name: COLUMN mch_info.mch_name; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_info.mch_name IS '商户名称';

--
-- Name: COLUMN mch_info.mch_short_name; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_info.mch_short_name IS '商户简称';

--
-- Name: COLUMN mch_info.admin_user_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_info.admin_user_id IS '关联管理员用户ID';

--
-- Name: COLUMN mch_info.status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_info.status IS '状态';

--
-- Name: COLUMN mch_info.subject_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_info.subject_type IS '主体类型';

--
-- Name: COLUMN mch_info.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_info.deleted IS '删除标志';

--
-- Name: COLUMN mch_info.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_info.creator IS '创建者ID';

--
-- Name: COLUMN mch_info.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_info.create_time IS '创建时间';

--
-- Name: COLUMN mch_info.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_info.last_modifier IS '最后修改者ID';

--
-- Name: COLUMN mch_info.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_info.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN mch_info.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_info.version IS '版本号';

--
-- Name: mch_notice_record; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.mch_notice_record (
    id bigint NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    mch_no character varying(64) NOT NULL,
    task_id bigint NOT NULL,
    req_count integer NOT NULL,
    send_type character varying(16) NOT NULL,
    success boolean DEFAULT false NOT NULL,
    http_status integer,
    error_msg character varying(300),
    request_digest character varying(500)
);

--
-- Name: TABLE mch_notice_record; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.mch_notice_record IS '商户出站通知发送记录';

--
-- Name: COLUMN mch_notice_record.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_notice_record.id IS '主键';

--
-- Name: COLUMN mch_notice_record.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_notice_record.creator IS '创建者ID';

--
-- Name: COLUMN mch_notice_record.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_notice_record.create_time IS '创建时间';

--
-- Name: COLUMN mch_notice_record.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_notice_record.last_modifier IS '最后修改ID';

--
-- Name: COLUMN mch_notice_record.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_notice_record.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN mch_notice_record.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_notice_record.version IS '版本号';

--
-- Name: COLUMN mch_notice_record.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_notice_record.deleted IS '删除标志';

--
-- Name: COLUMN mch_notice_record.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_notice_record.mch_no IS '商户编号';

--
-- Name: COLUMN mch_notice_record.task_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_notice_record.task_id IS '通知任务ID';

--
-- Name: COLUMN mch_notice_record.req_count; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_notice_record.req_count IS '本次对应的发送序号';

--
-- Name: COLUMN mch_notice_record.send_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_notice_record.send_type IS '发送类型';

--
-- Name: COLUMN mch_notice_record.success; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_notice_record.success IS '是否成功';

--
-- Name: COLUMN mch_notice_record.http_status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_notice_record.http_status IS 'HTTP状态码';

--
-- Name: COLUMN mch_notice_record.error_msg; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_notice_record.error_msg IS '错误摘要';

--
-- Name: COLUMN mch_notice_record.request_digest; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_notice_record.request_digest IS '请求摘要';

--
-- Name: mch_notice_task; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.mch_notice_task (
    id bigint NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    mch_no character varying(64) NOT NULL,
    app_id character varying(64) NOT NULL,
    biz_id bigint,
    biz_no character varying(64) NOT NULL,
    event character varying(64) NOT NULL,
    source character varying(16) NOT NULL,
    content_mode character varying(16) NOT NULL,
    content text,
    url character varying(512) NOT NULL,
    success boolean DEFAULT false NOT NULL,
    send_count integer DEFAULT 0 NOT NULL,
    delay_count integer DEFAULT 0 NOT NULL,
    next_time timestamp(6) with time zone,
    latest_time timestamp(6) with time zone,
    error_msg character varying(300),
    transport character varying(8) NOT NULL,
    format character varying(16) NOT NULL
);

--
-- Name: TABLE mch_notice_task; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.mch_notice_task IS '商户出站通知任务';

--
-- Name: COLUMN mch_notice_task.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_notice_task.id IS '主键';

--
-- Name: COLUMN mch_notice_task.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_notice_task.creator IS '创建者ID';

--
-- Name: COLUMN mch_notice_task.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_notice_task.create_time IS '创建时间';

--
-- Name: COLUMN mch_notice_task.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_notice_task.last_modifier IS '最后修改ID';

--
-- Name: COLUMN mch_notice_task.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_notice_task.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN mch_notice_task.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_notice_task.version IS '版本号';

--
-- Name: COLUMN mch_notice_task.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_notice_task.deleted IS '删除标志';

--
-- Name: COLUMN mch_notice_task.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_notice_task.mch_no IS '商户编号';

--
-- Name: COLUMN mch_notice_task.app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_notice_task.app_id IS '应用号';

--
-- Name: COLUMN mch_notice_task.biz_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_notice_task.biz_id IS '业务主键ID';

--
-- Name: COLUMN mch_notice_task.biz_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_notice_task.biz_no IS '业务单号';

--
-- Name: COLUMN mch_notice_task.event; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_notice_task.event IS '通知事件码';

--
-- Name: COLUMN mch_notice_task.source; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_notice_task.source IS '来源';

--
-- Name: COLUMN mch_notice_task.content_mode; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_notice_task.content_mode IS '内容策略';

--
-- Name: COLUMN mch_notice_task.content; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_notice_task.content IS '通知内容';

--
-- Name: COLUMN mch_notice_task.url; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_notice_task.url IS '目标地址';

--
-- Name: COLUMN mch_notice_task.success; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_notice_task.success IS '是否发送成功';

--
-- Name: COLUMN mch_notice_task.send_count; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_notice_task.send_count IS '已发送次数';

--
-- Name: COLUMN mch_notice_task.delay_count; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_notice_task.delay_count IS '延迟重试次数';

--
-- Name: COLUMN mch_notice_task.next_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_notice_task.next_time IS '下次发送时间';

--
-- Name: COLUMN mch_notice_task.latest_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_notice_task.latest_time IS '最后发送时间';

--
-- Name: COLUMN mch_notice_task.error_msg; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_notice_task.error_msg IS '最近一次错误摘要';

--
-- Name: COLUMN mch_notice_task.transport; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_notice_task.transport IS '传输通道';

--
-- Name: COLUMN mch_notice_task.format; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_notice_task.format IS '报文格式';

--
-- Name: mch_store_info; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.mch_store_info (
    id bigint NOT NULL,
    mch_no character varying(64) NOT NULL,
    store_no character varying(32) NOT NULL,
    store_name character varying(128) NOT NULL,
    contact_phone character varying(32),
    logo_url character varying(512),
    facade_url character varying(512),
    interior_url character varying(512),
    region_code character varying(12),
    address character varying(256),
    longitude numeric(10,7),
    latitude numeric(10,7),
    status character varying(32) DEFAULT 'enable'::character varying NOT NULL,
    remark character varying(512),
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    default_store boolean DEFAULT false NOT NULL,
    app_id character varying(64)
);

--
-- Name: TABLE mch_store_info; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.mch_store_info IS '商户门店';

--
-- Name: COLUMN mch_store_info.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_store_info.id IS '主键';

--
-- Name: COLUMN mch_store_info.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_store_info.mch_no IS '商户编号';

--
-- Name: COLUMN mch_store_info.store_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_store_info.store_no IS '门店号';

--
-- Name: COLUMN mch_store_info.store_name; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_store_info.store_name IS '门店名称';

--
-- Name: COLUMN mch_store_info.contact_phone; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_store_info.contact_phone IS '联系人电话';

--
-- Name: COLUMN mch_store_info.logo_url; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_store_info.logo_url IS '门店LOGO';

--
-- Name: COLUMN mch_store_info.facade_url; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_store_info.facade_url IS '门头照';

--
-- Name: COLUMN mch_store_info.interior_url; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_store_info.interior_url IS '门店内景照';

--
-- Name: COLUMN mch_store_info.region_code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_store_info.region_code IS '行政区划代码';

--
-- Name: COLUMN mch_store_info.address; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_store_info.address IS '详细地址';

--
-- Name: COLUMN mch_store_info.longitude; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_store_info.longitude IS '经度';

--
-- Name: COLUMN mch_store_info.latitude; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_store_info.latitude IS '纬度';

--
-- Name: COLUMN mch_store_info.status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_store_info.status IS '状态';

--
-- Name: COLUMN mch_store_info.remark; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_store_info.remark IS '备注';

--
-- Name: COLUMN mch_store_info.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_store_info.creator IS '创建人ID';

--
-- Name: COLUMN mch_store_info.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_store_info.create_time IS '创建时间';

--
-- Name: COLUMN mch_store_info.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_store_info.last_modifier IS '最后修改人ID';

--
-- Name: COLUMN mch_store_info.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_store_info.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN mch_store_info.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_store_info.version IS '版本号';

--
-- Name: COLUMN mch_store_info.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_store_info.deleted IS '逻辑删除标志';

--
-- Name: COLUMN mch_store_info.default_store; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_store_info.default_store IS '是否默认门店';

--
-- Name: COLUMN mch_store_info.app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_store_info.app_id IS '门店默认支付应用号';

--
-- Name: mch_user; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.mch_user (
    id bigint NOT NULL,
    user_id bigint NOT NULL,
    mch_no character varying(64) NOT NULL,
    administrator boolean DEFAULT false,
    creator bigint,
    create_time timestamp(6) with time zone DEFAULT CURRENT_TIMESTAMP
);

--
-- Name: TABLE mch_user; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.mch_user IS '商户用户关联表';

--
-- Name: COLUMN mch_user.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_user.id IS '主键';

--
-- Name: COLUMN mch_user.user_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_user.user_id IS '用户ID';

--
-- Name: COLUMN mch_user.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_user.mch_no IS '商户编号';

--
-- Name: COLUMN mch_user.administrator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_user.administrator IS '是否管理员';

--
-- Name: COLUMN mch_user.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_user.creator IS '创建者';

--
-- Name: COLUMN mch_user.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_user.create_time IS '创建时间';

--
-- Name: mch_wx_domain_verify; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.mch_wx_domain_verify (
    id bigint NOT NULL,
    mch_no character varying(64) NOT NULL,
    platform boolean DEFAULT false NOT NULL,
    file_name character varying(100) NOT NULL,
    verify_code character varying(64) NOT NULL,
    file_content character varying(200) NOT NULL,
    remark character varying(200),
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE mch_wx_domain_verify; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.mch_wx_domain_verify IS '商户微信域名验证文件';

--
-- Name: COLUMN mch_wx_domain_verify.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_wx_domain_verify.id IS '主键';

--
-- Name: COLUMN mch_wx_domain_verify.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_wx_domain_verify.mch_no IS '商户编号';

--
-- Name: COLUMN mch_wx_domain_verify.platform; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_wx_domain_verify.platform IS '平台级';

--
-- Name: COLUMN mch_wx_domain_verify.file_name; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_wx_domain_verify.file_name IS '完整文件名';

--
-- Name: COLUMN mch_wx_domain_verify.verify_code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_wx_domain_verify.verify_code IS '验证码';

--
-- Name: COLUMN mch_wx_domain_verify.file_content; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_wx_domain_verify.file_content IS '文件内容';

--
-- Name: COLUMN mch_wx_domain_verify.remark; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_wx_domain_verify.remark IS '备注';

--
-- Name: COLUMN mch_wx_domain_verify.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_wx_domain_verify.creator IS '创建者ID';

--
-- Name: COLUMN mch_wx_domain_verify.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_wx_domain_verify.create_time IS '创建时间';

--
-- Name: COLUMN mch_wx_domain_verify.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_wx_domain_verify.last_modifier IS '最后修改者ID';

--
-- Name: COLUMN mch_wx_domain_verify.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_wx_domain_verify.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN mch_wx_domain_verify.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_wx_domain_verify.version IS '版本号';

--
-- Name: COLUMN mch_wx_domain_verify.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mch_wx_domain_verify.deleted IS '逻辑删除标记';

--
-- Name: mock_alloc_receiver; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.mock_alloc_receiver (
    id bigint NOT NULL,
    mch_no character varying(64) NOT NULL,
    channel_mch_no character varying(64) NOT NULL,
    product character varying(32) NOT NULL,
    receiver_type character varying(32) NOT NULL,
    receiver_account character varying(256) NOT NULL,
    account_hash character varying(64) NOT NULL,
    receiver_name character varying(256),
    alias character varying(50),
    status character varying(32) NOT NULL,
    error_msg text,
    bind_time timestamp(6) with time zone,
    unbind_time timestamp(6) with time zone,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE mock_alloc_receiver; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.mock_alloc_receiver IS 'Mock 分账接收方绑定档案';

--
-- Name: COLUMN mock_alloc_receiver.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_alloc_receiver.id IS '主键';

--
-- Name: COLUMN mock_alloc_receiver.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_alloc_receiver.mch_no IS '商户编号';

--
-- Name: COLUMN mock_alloc_receiver.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_alloc_receiver.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN mock_alloc_receiver.product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_alloc_receiver.product IS '所属支付产品';

--
-- Name: COLUMN mock_alloc_receiver.receiver_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_alloc_receiver.receiver_type IS '接收方类型';

--
-- Name: COLUMN mock_alloc_receiver.receiver_account; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_alloc_receiver.receiver_account IS '接收方账号';

--
-- Name: COLUMN mock_alloc_receiver.account_hash; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_alloc_receiver.account_hash IS '接收方账号SHA-256哈希';

--
-- Name: COLUMN mock_alloc_receiver.receiver_name; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_alloc_receiver.receiver_name IS '接收方名称';

--
-- Name: COLUMN mock_alloc_receiver.alias; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_alloc_receiver.alias IS '接收方别名';

--
-- Name: COLUMN mock_alloc_receiver.status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_alloc_receiver.status IS '绑定状态';

--
-- Name: COLUMN mock_alloc_receiver.error_msg; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_alloc_receiver.error_msg IS '最近一次绑定/解绑失败原因';

--
-- Name: COLUMN mock_alloc_receiver.bind_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_alloc_receiver.bind_time IS '绑定成功时间';

--
-- Name: COLUMN mock_alloc_receiver.unbind_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_alloc_receiver.unbind_time IS '解绑成功时间';

--
-- Name: COLUMN mock_alloc_receiver.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_alloc_receiver.creator IS '创建人';

--
-- Name: COLUMN mock_alloc_receiver.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_alloc_receiver.create_time IS '创建时间';

--
-- Name: COLUMN mock_alloc_receiver.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_alloc_receiver.last_modifier IS '最后修改人';

--
-- Name: COLUMN mock_alloc_receiver.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_alloc_receiver.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN mock_alloc_receiver.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_alloc_receiver.version IS '乐观锁版本号';

--
-- Name: COLUMN mock_alloc_receiver.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_alloc_receiver.deleted IS '逻辑删除标志';

--
-- Name: mock_gateway_credential; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.mock_gateway_credential (
    id bigint NOT NULL,
    merchant_private_key text,
    platform_public_key text,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE mock_gateway_credential; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.mock_gateway_credential IS 'Mock 通道网关签名密钥';

--
-- Name: COLUMN mock_gateway_credential.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_gateway_credential.id IS '主键';

--
-- Name: COLUMN mock_gateway_credential.merchant_private_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_gateway_credential.merchant_private_key IS '商户私钥';

--
-- Name: COLUMN mock_gateway_credential.platform_public_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_gateway_credential.platform_public_key IS '平台公钥';

--
-- Name: COLUMN mock_gateway_credential.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_gateway_credential.creator IS '创建人';

--
-- Name: COLUMN mock_gateway_credential.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_gateway_credential.create_time IS '创建时间';

--
-- Name: COLUMN mock_gateway_credential.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_gateway_credential.last_modifier IS '最后修改人';

--
-- Name: COLUMN mock_gateway_credential.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_gateway_credential.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN mock_gateway_credential.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_gateway_credential.version IS '乐观锁版本号';

--
-- Name: COLUMN mock_gateway_credential.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_gateway_credential.deleted IS '逻辑删除标志';

--
-- Name: mock_isv_channel_merchant; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.mock_isv_channel_merchant (
    id bigint NOT NULL,
    mch_no character varying(64) NOT NULL,
    channel_mch_no character varying(64) NOT NULL,
    product character varying(32) NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    isv_id bigint
);

--
-- Name: TABLE mock_isv_channel_merchant; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.mock_isv_channel_merchant IS 'Mock 服务商通道商户绑定';

--
-- Name: COLUMN mock_isv_channel_merchant.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_isv_channel_merchant.id IS '主键';

--
-- Name: COLUMN mock_isv_channel_merchant.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_isv_channel_merchant.mch_no IS '商户编号';

--
-- Name: COLUMN mock_isv_channel_merchant.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_isv_channel_merchant.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN mock_isv_channel_merchant.product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_isv_channel_merchant.product IS '所属支付产品';

--
-- Name: COLUMN mock_isv_channel_merchant.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_isv_channel_merchant.creator IS '创建人';

--
-- Name: COLUMN mock_isv_channel_merchant.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_isv_channel_merchant.create_time IS '创建时间';

--
-- Name: COLUMN mock_isv_channel_merchant.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_isv_channel_merchant.last_modifier IS '最后修改人';

--
-- Name: COLUMN mock_isv_channel_merchant.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_isv_channel_merchant.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN mock_isv_channel_merchant.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_isv_channel_merchant.version IS '乐观锁版本号';

--
-- Name: COLUMN mock_isv_channel_merchant.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_isv_channel_merchant.deleted IS '逻辑删除标志';

--
-- Name: COLUMN mock_isv_channel_merchant.isv_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_isv_channel_merchant.isv_id IS '归属模拟服务商ID';

--
-- Name: mock_isv_info; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.mock_isv_info (
    id bigint NOT NULL,
    isv_no character varying(32) NOT NULL,
    isv_name character varying(64) NOT NULL,
    enable boolean DEFAULT true NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    pay_enable boolean DEFAULT true NOT NULL
);

--
-- Name: TABLE mock_isv_info; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.mock_isv_info IS 'Mock 模拟服务商主数据';

--
-- Name: COLUMN mock_isv_info.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_isv_info.id IS '主键';

--
-- Name: COLUMN mock_isv_info.isv_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_isv_info.isv_no IS '服务商编号';

--
-- Name: COLUMN mock_isv_info.isv_name; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_isv_info.isv_name IS '服务商名称';

--
-- Name: COLUMN mock_isv_info.enable; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_isv_info.enable IS '是否允许新建服务商通道商户';

--
-- Name: COLUMN mock_isv_info.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_isv_info.creator IS '创建人';

--
-- Name: COLUMN mock_isv_info.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_isv_info.create_time IS '创建时间';

--
-- Name: COLUMN mock_isv_info.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_isv_info.last_modifier IS '最后修改人';

--
-- Name: COLUMN mock_isv_info.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_isv_info.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN mock_isv_info.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_isv_info.version IS '乐观锁版本号';

--
-- Name: COLUMN mock_isv_info.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_isv_info.deleted IS '逻辑删除标志';

--
-- Name: COLUMN mock_isv_info.pay_enable; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_isv_info.pay_enable IS '是否启用服务商支付';

--
-- Name: mock_pay_credential; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.mock_pay_credential (
    id bigint NOT NULL,
    channel_mch_no character varying(64) NOT NULL,
    merchant_private_key text,
    platform_public_key text,
    gateway_base_url character varying(256),
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE mock_pay_credential; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.mock_pay_credential IS 'Mock 直连商户接入密钥';

--
-- Name: COLUMN mock_pay_credential.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_pay_credential.id IS '主键';

--
-- Name: COLUMN mock_pay_credential.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_pay_credential.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN mock_pay_credential.merchant_private_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_pay_credential.merchant_private_key IS '商户私钥';

--
-- Name: COLUMN mock_pay_credential.platform_public_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_pay_credential.platform_public_key IS '平台公钥';

--
-- Name: COLUMN mock_pay_credential.gateway_base_url; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_pay_credential.gateway_base_url IS '商户接入网关地址';

--
-- Name: COLUMN mock_pay_credential.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_pay_credential.creator IS '创建人';

--
-- Name: COLUMN mock_pay_credential.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_pay_credential.create_time IS '创建时间';

--
-- Name: COLUMN mock_pay_credential.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_pay_credential.last_modifier IS '最后修改人';

--
-- Name: COLUMN mock_pay_credential.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_pay_credential.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN mock_pay_credential.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_pay_credential.version IS '乐观锁版本号';

--
-- Name: COLUMN mock_pay_credential.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.mock_pay_credential.deleted IS '逻辑删除标志';

--
-- Name: notify_mail_record; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.notify_mail_record (
    id bigint NOT NULL,
    receiver_email character varying(255) NOT NULL,
    subject character varying(500) NOT NULL,
    content text,
    business_type character varying(50) NOT NULL,
    status character varying(32) NOT NULL,
    error_msg character varying(2000),
    retry_count integer DEFAULT 0 NOT NULL,
    send_time timestamp(6) with time zone,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE notify_mail_record; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.notify_mail_record IS '邮件发送记录';

--
-- Name: COLUMN notify_mail_record.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_mail_record.id IS '主键';

--
-- Name: COLUMN notify_mail_record.receiver_email; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_mail_record.receiver_email IS '收件邮箱';

--
-- Name: COLUMN notify_mail_record.subject; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_mail_record.subject IS '邮件主题';

--
-- Name: COLUMN notify_mail_record.content; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_mail_record.content IS '邮件正文';

--
-- Name: COLUMN notify_mail_record.business_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_mail_record.business_type IS '业务场景';

--
-- Name: COLUMN notify_mail_record.status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_mail_record.status IS '发送状态';

--
-- Name: COLUMN notify_mail_record.error_msg; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_mail_record.error_msg IS '失败原因';

--
-- Name: COLUMN notify_mail_record.retry_count; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_mail_record.retry_count IS '重试次数';

--
-- Name: COLUMN notify_mail_record.send_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_mail_record.send_time IS '实际发送时间';

--
-- Name: COLUMN notify_mail_record.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_mail_record.creator IS '创建人ID';

--
-- Name: COLUMN notify_mail_record.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_mail_record.create_time IS '创建时间';

--
-- Name: COLUMN notify_mail_record.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_mail_record.last_modifier IS '最后修改人ID';

--
-- Name: COLUMN notify_mail_record.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_mail_record.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN notify_mail_record.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_mail_record.version IS '版本号';

--
-- Name: COLUMN notify_mail_record.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_mail_record.deleted IS '逻辑删除标志';

--
-- Name: notify_message; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.notify_message (
    id bigint NOT NULL,
    user_id bigint NOT NULL,
    title character varying(128) NOT NULL,
    content character varying(1024),
    source character varying(32),
    link character varying(255),
    is_read boolean DEFAULT false NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    biz_type character varying(64),
    biz_no character varying(128),
    biz_id bigint,
    level character varying(16) DEFAULT 'normal'::character varying NOT NULL,
    read_time timestamp(6) with time zone,
    dedup_key character varying(191),
    client_code character varying(32),
    biz_count integer DEFAULT 1 NOT NULL,
    sender_id bigint,
    sender_client character varying(32),
    revoked boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE notify_message; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.notify_message IS '个人消息';

--
-- Name: COLUMN notify_message.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_message.id IS '主键';

--
-- Name: COLUMN notify_message.user_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_message.user_id IS '接收用户ID';

--
-- Name: COLUMN notify_message.title; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_message.title IS '标题';

--
-- Name: COLUMN notify_message.content; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_message.content IS '正文内容';

--
-- Name: COLUMN notify_message.source; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_message.source IS '业务来源';

--
-- Name: COLUMN notify_message.link; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_message.link IS '跳转链接';

--
-- Name: COLUMN notify_message.is_read; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_message.is_read IS '是否已读';

--
-- Name: COLUMN notify_message.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_message.creator IS '创建人ID';

--
-- Name: COLUMN notify_message.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_message.create_time IS '创建时间';

--
-- Name: COLUMN notify_message.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_message.last_modifier IS '最后修改人ID';

--
-- Name: COLUMN notify_message.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_message.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN notify_message.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_message.version IS '版本号';

--
-- Name: COLUMN notify_message.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_message.deleted IS '逻辑删除标志';

--
-- Name: COLUMN notify_message.biz_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_message.biz_type IS '业务事件码';

--
-- Name: COLUMN notify_message.biz_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_message.biz_no IS '业务单号';

--
-- Name: COLUMN notify_message.biz_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_message.biz_id IS '业务主键ID';

--
-- Name: COLUMN notify_message.level; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_message.level IS '消息级别';

--
-- Name: COLUMN notify_message.read_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_message.read_time IS '阅读时间';

--
-- Name: COLUMN notify_message.dedup_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_message.dedup_key IS '幂等键';

--
-- Name: COLUMN notify_message.client_code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_message.client_code IS '接收方端';

--
-- Name: COLUMN notify_message.biz_count; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_message.biz_count IS '聚合计数';

--
-- Name: COLUMN notify_message.sender_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_message.sender_id IS '发送人用户ID';

--
-- Name: COLUMN notify_message.sender_client; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_message.sender_client IS '发送人端编码';

--
-- Name: COLUMN notify_message.revoked; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_message.revoked IS '是否撤回';

--
-- Name: notify_notice; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.notify_notice (
    id bigint NOT NULL,
    title character varying(128) NOT NULL,
    content text NOT NULL,
    severity character varying(16) DEFAULT 'normal'::character varying NOT NULL,
    is_top boolean DEFAULT false NOT NULL,
    effective_time timestamp(6) with time zone,
    expire_time timestamp(6) with time zone,
    status character varying(32) DEFAULT 'draft'::character varying NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    audience character varying(32) DEFAULT 'ALL'::character varying NOT NULL
);

--
-- Name: TABLE notify_notice; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.notify_notice IS '公告通知';

--
-- Name: COLUMN notify_notice.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_notice.id IS '主键';

--
-- Name: COLUMN notify_notice.title; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_notice.title IS '标题';

--
-- Name: COLUMN notify_notice.content; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_notice.content IS '正文';

--
-- Name: COLUMN notify_notice.severity; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_notice.severity IS '重要程度';

--
-- Name: COLUMN notify_notice.is_top; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_notice.is_top IS '是否置顶';

--
-- Name: COLUMN notify_notice.effective_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_notice.effective_time IS '生效时间';

--
-- Name: COLUMN notify_notice.expire_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_notice.expire_time IS '过期时间';

--
-- Name: COLUMN notify_notice.status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_notice.status IS '状态';

--
-- Name: COLUMN notify_notice.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_notice.creator IS '创建人ID';

--
-- Name: COLUMN notify_notice.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_notice.create_time IS '创建时间';

--
-- Name: COLUMN notify_notice.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_notice.last_modifier IS '最后修改人ID';

--
-- Name: COLUMN notify_notice.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_notice.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN notify_notice.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_notice.version IS '版本号';

--
-- Name: COLUMN notify_notice.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_notice.deleted IS '逻辑删除标志';

--
-- Name: COLUMN notify_notice.audience; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_notice.audience IS '发布范围';

--
-- Name: notify_notice_read; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.notify_notice_read (
    id bigint NOT NULL,
    user_id bigint NOT NULL,
    notice_id bigint NOT NULL,
    read_time timestamp(6) with time zone,
    creator bigint,
    create_time timestamp(6) with time zone
);

--
-- Name: TABLE notify_notice_read; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.notify_notice_read IS '公告已读记录';

--
-- Name: COLUMN notify_notice_read.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_notice_read.id IS '主键';

--
-- Name: COLUMN notify_notice_read.user_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_notice_read.user_id IS '用户ID';

--
-- Name: COLUMN notify_notice_read.notice_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_notice_read.notice_id IS '公告ID';

--
-- Name: COLUMN notify_notice_read.read_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_notice_read.read_time IS '阅读时间';

--
-- Name: COLUMN notify_notice_read.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_notice_read.creator IS '创建人ID';

--
-- Name: COLUMN notify_notice_read.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.notify_notice_read.create_time IS '创建时间';

--
-- Name: pay_abnormal_order; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.pay_abnormal_order (
    id bigint NOT NULL,
    mch_no character varying(64) NOT NULL,
    app_id character varying(64),
    trade_no character varying(128) NOT NULL,
    biz_order_no character varying(128),
    trade_type character varying(32),
    title character varying(100),
    amount bigint,
    currency character varying(8),
    trade_status character varying(32),
    abnormal_type character varying(32) NOT NULL,
    source character varying(32) NOT NULL,
    channel character varying(32),
    provider character varying(32),
    channel_mch_no character varying(64),
    out_order_no character varying(150),
    channel_status character varying(32),
    callback_notify_info text,
    handle_status character varying(32) DEFAULT 'pending'::character varying NOT NULL,
    handle_action character varying(32),
    handler character varying(64),
    handle_time timestamp(6) with time zone,
    handle_remark character varying(300),
    creator bigint,
    create_time timestamp(6) with time zone DEFAULT now(),
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    channel_amount bigint,
    container_order_no character varying(128),
    last_recheck_time timestamp(6) with time zone
);

--
-- Name: TABLE pay_abnormal_order; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.pay_abnormal_order IS '异常订单';

--
-- Name: COLUMN pay_abnormal_order.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_abnormal_order.id IS '主键';

--
-- Name: COLUMN pay_abnormal_order.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_abnormal_order.mch_no IS '商户编号';

--
-- Name: COLUMN pay_abnormal_order.app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_abnormal_order.app_id IS '应用号';

--
-- Name: COLUMN pay_abnormal_order.trade_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_abnormal_order.trade_no IS '平台交易号';

--
-- Name: COLUMN pay_abnormal_order.biz_order_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_abnormal_order.biz_order_no IS '商户业务单号';

--
-- Name: COLUMN pay_abnormal_order.trade_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_abnormal_order.trade_type IS '交易形态';

--
-- Name: COLUMN pay_abnormal_order.title; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_abnormal_order.title IS '订单标题';

--
-- Name: COLUMN pay_abnormal_order.amount; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_abnormal_order.amount IS '交易金额';

--
-- Name: COLUMN pay_abnormal_order.currency; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_abnormal_order.currency IS '币种';

--
-- Name: COLUMN pay_abnormal_order.trade_status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_abnormal_order.trade_status IS '资金状态';

--
-- Name: COLUMN pay_abnormal_order.abnormal_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_abnormal_order.abnormal_type IS '异常类型';

--
-- Name: COLUMN pay_abnormal_order.source; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_abnormal_order.source IS '发现来源';

--
-- Name: COLUMN pay_abnormal_order.channel; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_abnormal_order.channel IS '支付通道';

--
-- Name: COLUMN pay_abnormal_order.provider; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_abnormal_order.provider IS '支付渠道';

--
-- Name: COLUMN pay_abnormal_order.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_abnormal_order.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN pay_abnormal_order.out_order_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_abnormal_order.out_order_no IS '通道交易号';

--
-- Name: COLUMN pay_abnormal_order.channel_status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_abnormal_order.channel_status IS '通道侧订单状态';

--
-- Name: COLUMN pay_abnormal_order.callback_notify_info; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_abnormal_order.callback_notify_info IS '通道回调报文快照';

--
-- Name: COLUMN pay_abnormal_order.handle_status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_abnormal_order.handle_status IS '处理状态';

--
-- Name: COLUMN pay_abnormal_order.handle_action; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_abnormal_order.handle_action IS '处置动作';

--
-- Name: COLUMN pay_abnormal_order.handler; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_abnormal_order.handler IS '处理人账号';

--
-- Name: COLUMN pay_abnormal_order.handle_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_abnormal_order.handle_time IS '处置时间';

--
-- Name: COLUMN pay_abnormal_order.handle_remark; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_abnormal_order.handle_remark IS '处置备注';

--
-- Name: COLUMN pay_abnormal_order.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_abnormal_order.creator IS '创建人';

--
-- Name: COLUMN pay_abnormal_order.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_abnormal_order.create_time IS '创建时间';

--
-- Name: COLUMN pay_abnormal_order.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_abnormal_order.last_modifier IS '最后修改人';

--
-- Name: COLUMN pay_abnormal_order.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_abnormal_order.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN pay_abnormal_order.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_abnormal_order.version IS '乐观锁版本号';

--
-- Name: COLUMN pay_abnormal_order.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_abnormal_order.deleted IS '逻辑删除标志';

--
-- Name: COLUMN pay_abnormal_order.channel_amount; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_abnormal_order.channel_amount IS '通道侧金额';

--
-- Name: COLUMN pay_abnormal_order.container_order_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_abnormal_order.container_order_no IS '容器订单号';

--
-- Name: COLUMN pay_abnormal_order.last_recheck_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_abnormal_order.last_recheck_time IS '最近复查时间';

--
-- Name: pay_alloc_auto_rule; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.pay_alloc_auto_rule (
    id bigint NOT NULL,
    mch_no character varying(64) NOT NULL,
    app_id character varying(64) NOT NULL,
    channel_mch_no character varying(64) NOT NULL,
    group_id bigint NOT NULL,
    enabled boolean DEFAULT false NOT NULL,
    delay_seconds integer DEFAULT 1800 NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE pay_alloc_auto_rule; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.pay_alloc_auto_rule IS '自动分账规则';

--
-- Name: COLUMN pay_alloc_auto_rule.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_auto_rule.id IS '主键';

--
-- Name: COLUMN pay_alloc_auto_rule.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_auto_rule.mch_no IS '商户号';

--
-- Name: COLUMN pay_alloc_auto_rule.app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_auto_rule.app_id IS '应用号';

--
-- Name: COLUMN pay_alloc_auto_rule.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_auto_rule.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN pay_alloc_auto_rule.group_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_auto_rule.group_id IS '分账组ID';

--
-- Name: COLUMN pay_alloc_auto_rule.enabled; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_auto_rule.enabled IS '是否启用';

--
-- Name: COLUMN pay_alloc_auto_rule.delay_seconds; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_auto_rule.delay_seconds IS '延迟分账秒数';

--
-- Name: COLUMN pay_alloc_auto_rule.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_auto_rule.creator IS '创建人';

--
-- Name: COLUMN pay_alloc_auto_rule.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_auto_rule.create_time IS '创建时间';

--
-- Name: COLUMN pay_alloc_auto_rule.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_auto_rule.last_modifier IS '最后修改人';

--
-- Name: COLUMN pay_alloc_auto_rule.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_auto_rule.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN pay_alloc_auto_rule.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_auto_rule.version IS '乐观锁版本';

--
-- Name: COLUMN pay_alloc_auto_rule.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_auto_rule.deleted IS '逻辑删除';

--
-- Name: pay_alloc_auto_task; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.pay_alloc_auto_task (
    id bigint NOT NULL,
    mch_no character varying(64) NOT NULL,
    trade_no character varying(128) NOT NULL,
    channel_mch_no character varying(64),
    rule_id bigint,
    group_id bigint,
    status character varying(32) NOT NULL,
    plan_time timestamp(6) with time zone,
    finish_time timestamp(6) with time zone,
    exec_count integer DEFAULT 0 NOT NULL,
    alloc_no character varying(100),
    reason character varying(255),
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE pay_alloc_auto_task; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.pay_alloc_auto_task IS '自动分账任务';

--
-- Name: COLUMN pay_alloc_auto_task.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_auto_task.id IS '主键';

--
-- Name: COLUMN pay_alloc_auto_task.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_auto_task.mch_no IS '商户号';

--
-- Name: COLUMN pay_alloc_auto_task.trade_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_auto_task.trade_no IS '交易号';

--
-- Name: COLUMN pay_alloc_auto_task.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_auto_task.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN pay_alloc_auto_task.rule_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_auto_task.rule_id IS '规则ID';

--
-- Name: COLUMN pay_alloc_auto_task.group_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_auto_task.group_id IS '分账组ID';

--
-- Name: COLUMN pay_alloc_auto_task.status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_auto_task.status IS '任务状态';

--
-- Name: COLUMN pay_alloc_auto_task.plan_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_auto_task.plan_time IS '计划执行时间';

--
-- Name: COLUMN pay_alloc_auto_task.finish_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_auto_task.finish_time IS '处理完成时间';

--
-- Name: COLUMN pay_alloc_auto_task.exec_count; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_auto_task.exec_count IS '执行次数';

--
-- Name: COLUMN pay_alloc_auto_task.alloc_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_auto_task.alloc_no IS '分账单号';

--
-- Name: COLUMN pay_alloc_auto_task.reason; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_auto_task.reason IS '处理说明';

--
-- Name: COLUMN pay_alloc_auto_task.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_auto_task.creator IS '创建人';

--
-- Name: COLUMN pay_alloc_auto_task.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_auto_task.create_time IS '创建时间';

--
-- Name: COLUMN pay_alloc_auto_task.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_auto_task.last_modifier IS '最后修改人';

--
-- Name: COLUMN pay_alloc_auto_task.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_auto_task.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN pay_alloc_auto_task.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_auto_task.version IS '乐观锁版本';

--
-- Name: COLUMN pay_alloc_auto_task.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_auto_task.deleted IS '逻辑删除';

--
-- Name: pay_alloc_detail; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.pay_alloc_detail (
    id bigint NOT NULL,
    alloc_no character varying(100) NOT NULL,
    receiver_type character varying(32) NOT NULL,
    receiver_account character varying(256) NOT NULL,
    receiver_name character varying(256),
    amount bigint NOT NULL,
    result character varying(32) DEFAULT 'pending'::character varying NOT NULL,
    out_detail_id character varying(150),
    error_code character varying(64),
    error_msg character varying(500),
    finish_time timestamp(6) with time zone,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    error_key character varying(128),
    error_args jsonb,
    ratio integer
);

--
-- Name: TABLE pay_alloc_detail; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.pay_alloc_detail IS '分账明细';

--
-- Name: COLUMN pay_alloc_detail.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_detail.id IS '主键';

--
-- Name: COLUMN pay_alloc_detail.alloc_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_detail.alloc_no IS '分账单号';

--
-- Name: COLUMN pay_alloc_detail.receiver_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_detail.receiver_type IS '接收方类型';

--
-- Name: COLUMN pay_alloc_detail.receiver_account; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_detail.receiver_account IS '接收方账号';

--
-- Name: COLUMN pay_alloc_detail.receiver_name; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_detail.receiver_name IS '接收方姓名';

--
-- Name: COLUMN pay_alloc_detail.amount; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_detail.amount IS '分账金额';

--
-- Name: COLUMN pay_alloc_detail.result; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_detail.result IS '明细结果';

--
-- Name: COLUMN pay_alloc_detail.out_detail_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_detail.out_detail_id IS '通道侧明细ID';

--
-- Name: COLUMN pay_alloc_detail.error_code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_detail.error_code IS '错误码';

--
-- Name: COLUMN pay_alloc_detail.error_msg; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_detail.error_msg IS '错误信息';

--
-- Name: COLUMN pay_alloc_detail.finish_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_detail.finish_time IS '明细完成时间';

--
-- Name: COLUMN pay_alloc_detail.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_detail.creator IS '创建人';

--
-- Name: COLUMN pay_alloc_detail.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_detail.create_time IS '创建时间';

--
-- Name: COLUMN pay_alloc_detail.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_detail.last_modifier IS '最后修改人';

--
-- Name: COLUMN pay_alloc_detail.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_detail.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN pay_alloc_detail.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_detail.version IS '乐观锁版本';

--
-- Name: COLUMN pay_alloc_detail.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_detail.deleted IS '逻辑删除';

--
-- Name: COLUMN pay_alloc_detail.error_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_detail.error_key IS '错误消息key';

--
-- Name: COLUMN pay_alloc_detail.error_args; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_detail.error_args IS '错误消息参数';

--
-- Name: COLUMN pay_alloc_detail.ratio; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_detail.ratio IS '分账比例万分比';

--
-- Name: pay_alloc_group; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.pay_alloc_group (
    id bigint NOT NULL,
    mch_no character varying(64) NOT NULL,
    channel_mch_no character varying(64) NOT NULL,
    group_no character varying(32) NOT NULL,
    name character varying(64) NOT NULL,
    total_ratio integer DEFAULT 0 NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE pay_alloc_group; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.pay_alloc_group IS '分账组';

--
-- Name: COLUMN pay_alloc_group.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_group.id IS '主键';

--
-- Name: COLUMN pay_alloc_group.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_group.mch_no IS '商户号';

--
-- Name: COLUMN pay_alloc_group.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_group.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN pay_alloc_group.group_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_group.group_no IS '分账组编号';

--
-- Name: COLUMN pay_alloc_group.name; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_group.name IS '分账组名称';

--
-- Name: COLUMN pay_alloc_group.total_ratio; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_group.total_ratio IS '分账比例合计万分比';

--
-- Name: COLUMN pay_alloc_group.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_group.creator IS '创建人';

--
-- Name: COLUMN pay_alloc_group.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_group.create_time IS '创建时间';

--
-- Name: COLUMN pay_alloc_group.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_group.last_modifier IS '最后修改人';

--
-- Name: COLUMN pay_alloc_group.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_group.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN pay_alloc_group.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_group.version IS '乐观锁版本';

--
-- Name: COLUMN pay_alloc_group.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_group.deleted IS '逻辑删除';

--
-- Name: pay_alloc_group_member; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.pay_alloc_group_member (
    id bigint NOT NULL,
    group_id bigint NOT NULL,
    receiver_ref_id bigint NOT NULL,
    receiver_type character varying(32) NOT NULL,
    receiver_account character varying(256) NOT NULL,
    receiver_name character varying(256),
    channel_app_id character varying(64),
    ratio integer DEFAULT 0 NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE pay_alloc_group_member; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.pay_alloc_group_member IS '分账组成员';

--
-- Name: COLUMN pay_alloc_group_member.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_group_member.id IS '主键';

--
-- Name: COLUMN pay_alloc_group_member.group_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_group_member.group_id IS '分账组ID';

--
-- Name: COLUMN pay_alloc_group_member.receiver_ref_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_group_member.receiver_ref_id IS '接收方引用ID';

--
-- Name: COLUMN pay_alloc_group_member.receiver_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_group_member.receiver_type IS '接收方类型';

--
-- Name: COLUMN pay_alloc_group_member.receiver_account; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_group_member.receiver_account IS '接收方账号';

--
-- Name: COLUMN pay_alloc_group_member.receiver_name; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_group_member.receiver_name IS '接收方姓名';

--
-- Name: COLUMN pay_alloc_group_member.channel_app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_group_member.channel_app_id IS '通道应用ID';

--
-- Name: COLUMN pay_alloc_group_member.ratio; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_group_member.ratio IS '分账比例万分比';

--
-- Name: COLUMN pay_alloc_group_member.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_group_member.creator IS '创建人';

--
-- Name: COLUMN pay_alloc_group_member.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_group_member.create_time IS '创建时间';

--
-- Name: COLUMN pay_alloc_group_member.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_group_member.last_modifier IS '最后修改人';

--
-- Name: COLUMN pay_alloc_group_member.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_group_member.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN pay_alloc_group_member.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_group_member.version IS '乐观锁版本';

--
-- Name: COLUMN pay_alloc_group_member.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_group_member.deleted IS '逻辑删除';

--
-- Name: pay_alloc_order; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.pay_alloc_order (
    id bigint NOT NULL,
    app_id character varying(64) NOT NULL,
    alloc_no character varying(100) NOT NULL,
    biz_alloc_no character varying(100) NOT NULL,
    title character varying(100),
    description character varying(500),
    trade_no character varying(128) NOT NULL,
    trade_type character varying(32),
    biz_order_no character varying(128),
    out_order_no character varying(150),
    out_alloc_no character varying(150),
    amount bigint NOT NULL,
    order_amount bigint,
    currency character varying(8) DEFAULT 'CNY'::character varying NOT NULL,
    status character varying(32) NOT NULL,
    finish_time timestamp(6) with time zone,
    channel character varying(32),
    provider character varying(32),
    product character varying(32),
    channel_mch_no character varying(64),
    capability character varying(64),
    channel_app_id character varying(128),
    notify_url character varying(200),
    attach character varying(500),
    client_ip character varying(64),
    error_code character varying(64),
    error_msg character varying(500),
    mch_no character varying(64) NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    alloc_type character varying(32) DEFAULT 'alloc'::character varying NOT NULL,
    finish_mode character varying(32) DEFAULT 'auto'::character varying NOT NULL,
    error_key character varying(128),
    error_args jsonb,
    group_id bigint,
    request_channel_app_id character varying(128),
    sp_app_id character varying(128),
    sub_app_id character varying(128)
);

--
-- Name: TABLE pay_alloc_order; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.pay_alloc_order IS '分账订单';

--
-- Name: COLUMN pay_alloc_order.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_order.id IS '主键';

--
-- Name: COLUMN pay_alloc_order.app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_order.app_id IS '应用号';

--
-- Name: COLUMN pay_alloc_order.alloc_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_order.alloc_no IS '分账单号';

--
-- Name: COLUMN pay_alloc_order.biz_alloc_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_order.biz_alloc_no IS '商户分账单号';

--
-- Name: COLUMN pay_alloc_order.title; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_order.title IS '标题';

--
-- Name: COLUMN pay_alloc_order.description; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_order.description IS '分账描述';

--
-- Name: COLUMN pay_alloc_order.trade_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_order.trade_no IS '原支付资金交易号';

--
-- Name: COLUMN pay_alloc_order.trade_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_order.trade_type IS '原支付交易形态';

--
-- Name: COLUMN pay_alloc_order.biz_order_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_order.biz_order_no IS '商户业务订单号';

--
-- Name: COLUMN pay_alloc_order.out_order_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_order.out_order_no IS '通道支付订单号';

--
-- Name: COLUMN pay_alloc_order.out_alloc_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_order.out_alloc_no IS '通道分账单号';

--
-- Name: COLUMN pay_alloc_order.amount; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_order.amount IS '分账总金额';

--
-- Name: COLUMN pay_alloc_order.order_amount; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_order.order_amount IS '原订单总金额';

--
-- Name: COLUMN pay_alloc_order.currency; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_order.currency IS '币种';

--
-- Name: COLUMN pay_alloc_order.status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_order.status IS '分账状态';

--
-- Name: COLUMN pay_alloc_order.finish_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_order.finish_time IS '分账完成时间';

--
-- Name: COLUMN pay_alloc_order.channel; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_order.channel IS '支付通道';

--
-- Name: COLUMN pay_alloc_order.provider; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_order.provider IS '支付渠道';

--
-- Name: COLUMN pay_alloc_order.product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_order.product IS '支付产品编码';

--
-- Name: COLUMN pay_alloc_order.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_order.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN pay_alloc_order.capability; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_order.capability IS '支付能力编码';

--
-- Name: COLUMN pay_alloc_order.channel_app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_order.channel_app_id IS '通道应用AppId快照';

--
-- Name: COLUMN pay_alloc_order.notify_url; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_order.notify_url IS '异步通知地址';

--
-- Name: COLUMN pay_alloc_order.attach; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_order.attach IS '商户附加参数';

--
-- Name: COLUMN pay_alloc_order.client_ip; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_order.client_ip IS '客户端 IP';

--
-- Name: COLUMN pay_alloc_order.error_code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_order.error_code IS '错误码';

--
-- Name: COLUMN pay_alloc_order.error_msg; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_order.error_msg IS '错误信息';

--
-- Name: COLUMN pay_alloc_order.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_order.mch_no IS '商户编号';

--
-- Name: COLUMN pay_alloc_order.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_order.creator IS '创建人';

--
-- Name: COLUMN pay_alloc_order.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_order.create_time IS '创建时间';

--
-- Name: COLUMN pay_alloc_order.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_order.last_modifier IS '最后修改人';

--
-- Name: COLUMN pay_alloc_order.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_order.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN pay_alloc_order.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_order.version IS '乐观锁版本';

--
-- Name: COLUMN pay_alloc_order.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_order.deleted IS '逻辑删除';

--
-- Name: COLUMN pay_alloc_order.alloc_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_order.alloc_type IS '分账单类型';

--
-- Name: COLUMN pay_alloc_order.finish_mode; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_order.finish_mode IS '完结模式';

--
-- Name: COLUMN pay_alloc_order.error_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_order.error_key IS '错误消息key';

--
-- Name: COLUMN pay_alloc_order.error_args; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_order.error_args IS '错误消息参数';

--
-- Name: COLUMN pay_alloc_order.group_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_order.group_id IS '分账组ID';

--
-- Name: COLUMN pay_alloc_order.request_channel_app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_order.request_channel_app_id IS '原支付请求通道应用标识';

--
-- Name: COLUMN pay_alloc_order.sp_app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_order.sp_app_id IS '服务商应用标识快照';

--
-- Name: COLUMN pay_alloc_order.sub_app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_alloc_order.sub_app_id IS '子商户应用标识快照';

--
-- Name: pay_blacklist; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.pay_blacklist (
    id bigint NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0,
    deleted boolean DEFAULT false NOT NULL,
    type character varying(32) NOT NULL,
    value character varying(128) NOT NULL,
    wx_app_id character varying(64),
    status character varying(32) DEFAULT 'enable'::character varying NOT NULL,
    reason character varying(255),
    expire_time timestamp(6) with time zone,
    remark character varying(255)
);

--
-- Name: TABLE pay_blacklist; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.pay_blacklist IS '支付黑名单';

--
-- Name: COLUMN pay_blacklist.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_blacklist.id IS '主键';

--
-- Name: COLUMN pay_blacklist.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_blacklist.creator IS '创建者ID';

--
-- Name: COLUMN pay_blacklist.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_blacklist.create_time IS '创建时间';

--
-- Name: COLUMN pay_blacklist.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_blacklist.last_modifier IS '最后修改ID';

--
-- Name: COLUMN pay_blacklist.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_blacklist.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN pay_blacklist.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_blacklist.version IS '版本号';

--
-- Name: COLUMN pay_blacklist.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_blacklist.deleted IS '删除标志';

--
-- Name: COLUMN pay_blacklist.type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_blacklist.type IS '名单类型';

--
-- Name: COLUMN pay_blacklist.value; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_blacklist.value IS '名单值';

--
-- Name: COLUMN pay_blacklist.wx_app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_blacklist.wx_app_id IS '微信平台支付应用AppId';

--
-- Name: COLUMN pay_blacklist.status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_blacklist.status IS '状态';

--
-- Name: COLUMN pay_blacklist.reason; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_blacklist.reason IS '拉黑原因';

--
-- Name: COLUMN pay_blacklist.expire_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_blacklist.expire_time IS '过期时间';

--
-- Name: COLUMN pay_blacklist.remark; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_blacklist.remark IS '备注';

--
-- Name: pay_callback_record; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.pay_callback_record (
    id bigint NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    mch_no character varying(64) NOT NULL,
    app_id character varying(64),
    channel_mch_no character varying(64),
    trade_no character varying(128),
    out_trade_no character varying(150),
    product character varying(32),
    callback_type character varying(20) NOT NULL,
    notify_info text NOT NULL,
    status character varying(32) NOT NULL,
    error_msg character varying(500),
    error_key character varying(128),
    error_args jsonb
);

--
-- Name: TABLE pay_callback_record; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.pay_callback_record IS '通道入站回调记录';

--
-- Name: COLUMN pay_callback_record.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_callback_record.id IS '主键';

--
-- Name: COLUMN pay_callback_record.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_callback_record.creator IS '创建者ID';

--
-- Name: COLUMN pay_callback_record.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_callback_record.create_time IS '创建时间';

--
-- Name: COLUMN pay_callback_record.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_callback_record.last_modifier IS '最后修改ID';

--
-- Name: COLUMN pay_callback_record.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_callback_record.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN pay_callback_record.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_callback_record.version IS '版本号';

--
-- Name: COLUMN pay_callback_record.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_callback_record.deleted IS '删除标志';

--
-- Name: COLUMN pay_callback_record.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_callback_record.mch_no IS '商户编号';

--
-- Name: COLUMN pay_callback_record.app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_callback_record.app_id IS '应用号';

--
-- Name: COLUMN pay_callback_record.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_callback_record.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN pay_callback_record.trade_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_callback_record.trade_no IS '平台交易号';

--
-- Name: COLUMN pay_callback_record.out_trade_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_callback_record.out_trade_no IS '通道交易号';

--
-- Name: COLUMN pay_callback_record.product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_callback_record.product IS '支付产品';

--
-- Name: COLUMN pay_callback_record.callback_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_callback_record.callback_type IS '回调类型';

--
-- Name: COLUMN pay_callback_record.notify_info; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_callback_record.notify_info IS '通知消息内容';

--
-- Name: COLUMN pay_callback_record.status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_callback_record.status IS '回调处理状态';

--
-- Name: COLUMN pay_callback_record.error_msg; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_callback_record.error_msg IS '错误信息';

--
-- Name: COLUMN pay_callback_record.error_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_callback_record.error_key IS '错误消息key';

--
-- Name: COLUMN pay_callback_record.error_args; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_callback_record.error_args IS '错误消息参数';

--
-- Name: pay_close_record; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.pay_close_record (
    id bigint NOT NULL,
    mch_no character varying(64) NOT NULL,
    app_id character varying(64),
    trade_no character varying(128) NOT NULL,
    biz_trade_no character varying(64),
    product character varying(32),
    channel character varying(32),
    closed boolean DEFAULT false NOT NULL,
    close_type character varying(32),
    error_code character varying(128),
    error_msg character varying(300),
    client_ip character varying(64),
    creator bigint,
    create_time timestamp(6) with time zone DEFAULT now(),
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    error_key character varying(128),
    error_args jsonb
);

--
-- Name: TABLE pay_close_record; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.pay_close_record IS '支付关闭记录';

--
-- Name: COLUMN pay_close_record.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_close_record.id IS '主键';

--
-- Name: COLUMN pay_close_record.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_close_record.mch_no IS '商户编号';

--
-- Name: COLUMN pay_close_record.app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_close_record.app_id IS '应用号';

--
-- Name: COLUMN pay_close_record.trade_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_close_record.trade_no IS '平台交易号';

--
-- Name: COLUMN pay_close_record.biz_trade_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_close_record.biz_trade_no IS '商户业务单号';

--
-- Name: COLUMN pay_close_record.product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_close_record.product IS '支付产品编码';

--
-- Name: COLUMN pay_close_record.channel; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_close_record.channel IS '支付通道';

--
-- Name: COLUMN pay_close_record.closed; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_close_record.closed IS '是否关闭成功';

--
-- Name: COLUMN pay_close_record.close_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_close_record.close_type IS '关闭类型';

--
-- Name: COLUMN pay_close_record.error_code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_close_record.error_code IS '错误码';

--
-- Name: COLUMN pay_close_record.error_msg; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_close_record.error_msg IS '错误信息';

--
-- Name: COLUMN pay_close_record.client_ip; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_close_record.client_ip IS '客户端 IP';

--
-- Name: COLUMN pay_close_record.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_close_record.creator IS '创建人';

--
-- Name: COLUMN pay_close_record.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_close_record.create_time IS '创建时间';

--
-- Name: COLUMN pay_close_record.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_close_record.last_modifier IS '最后修改人';

--
-- Name: COLUMN pay_close_record.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_close_record.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN pay_close_record.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_close_record.version IS '乐观锁版本号';

--
-- Name: COLUMN pay_close_record.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_close_record.deleted IS '逻辑删除标志';

--
-- Name: COLUMN pay_close_record.error_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_close_record.error_key IS '错误消息key';

--
-- Name: COLUMN pay_close_record.error_args; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_close_record.error_args IS '错误消息参数';

--
-- Name: pay_close_retry; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.pay_close_retry (
    id bigint NOT NULL,
    mch_no character varying(64) NOT NULL,
    trade_no character varying(128) NOT NULL,
    trade_type character varying(32) NOT NULL,
    status character varying(32) NOT NULL,
    first_failure_time timestamp(6) with time zone NOT NULL,
    next_retry_time timestamp(6) with time zone,
    retry_stage integer DEFAULT 0 NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone DEFAULT now(),
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE pay_close_retry; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.pay_close_retry IS '支付超时关单重试';

--
-- Name: COLUMN pay_close_retry.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_close_retry.id IS '主键';

--
-- Name: COLUMN pay_close_retry.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_close_retry.mch_no IS '商户号';

--
-- Name: COLUMN pay_close_retry.trade_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_close_retry.trade_no IS '交易号';

--
-- Name: COLUMN pay_close_retry.trade_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_close_retry.trade_type IS '交易类型';

--
-- Name: COLUMN pay_close_retry.status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_close_retry.status IS '重试状态';

--
-- Name: COLUMN pay_close_retry.first_failure_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_close_retry.first_failure_time IS '首次失败时间';

--
-- Name: COLUMN pay_close_retry.next_retry_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_close_retry.next_retry_time IS '下次重试时间';

--
-- Name: COLUMN pay_close_retry.retry_stage; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_close_retry.retry_stage IS '已认领阶段';

--
-- Name: COLUMN pay_close_retry.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_close_retry.creator IS '创建人';

--
-- Name: COLUMN pay_close_retry.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_close_retry.create_time IS '创建时间';

--
-- Name: COLUMN pay_close_retry.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_close_retry.last_modifier IS '最后修改人';

--
-- Name: COLUMN pay_close_retry.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_close_retry.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN pay_close_retry.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_close_retry.version IS '版本号';

--
-- Name: COLUMN pay_close_retry.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_close_retry.deleted IS '删除标志';

--
-- Name: pay_complaint; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.pay_complaint (
    id bigint NOT NULL,
    complaint_no character varying(32) NOT NULL,
    channel character varying(32) NOT NULL,
    platform character varying(32) NOT NULL,
    product character varying(32),
    channel_mch_no character varying(64) NOT NULL,
    channel_complaint_id character varying(64) NOT NULL,
    trade_no character varying(128),
    out_trade_no character varying(150),
    out_order_no character varying(150),
    amount bigint,
    complaint_type character varying(64),
    complaint_reason character varying(255),
    complaint_content text,
    payer_name character varying(128),
    payer_contact character varying(255),
    status character varying(32) NOT NULL,
    channel_status character varying(64),
    deadline timestamp(6) with time zone,
    overdue boolean DEFAULT false NOT NULL,
    reply_count integer DEFAULT 0 NOT NULL,
    finish_time timestamp(6) with time zone,
    payer_image_ids text,
    raw_json text,
    sync_time timestamp(6) with time zone,
    mch_no character varying(64) NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone DEFAULT now(),
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    complaint_time timestamp(6) with time zone,
    app_id character varying(64),
    upgrade_content text,
    complain_url character varying(512),
    first_reply_deadline timestamp(6) with time zone,
    first_reply_time timestamp(6) with time zone,
    first_reply_overdue boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE pay_complaint; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.pay_complaint IS '投诉工单';

--
-- Name: COLUMN pay_complaint.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint.id IS '主键';

--
-- Name: COLUMN pay_complaint.complaint_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint.complaint_no IS '投诉单号';

--
-- Name: COLUMN pay_complaint.channel; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint.channel IS '支付通道';

--
-- Name: COLUMN pay_complaint.platform; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint.platform IS '投诉平台';

--
-- Name: COLUMN pay_complaint.product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint.product IS '支付产品';

--
-- Name: COLUMN pay_complaint.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint.channel_mch_no IS '渠道商户号';

--
-- Name: COLUMN pay_complaint.channel_complaint_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint.channel_complaint_id IS '渠道投诉单号';

--
-- Name: COLUMN pay_complaint.trade_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint.trade_no IS '平台交易号';

--
-- Name: COLUMN pay_complaint.out_trade_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint.out_trade_no IS '商户交易号';

--
-- Name: COLUMN pay_complaint.out_order_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint.out_order_no IS '通道交易号';

--
-- Name: COLUMN pay_complaint.amount; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint.amount IS '投诉金额';

--
-- Name: COLUMN pay_complaint.complaint_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint.complaint_type IS '投诉类型';

--
-- Name: COLUMN pay_complaint.complaint_reason; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint.complaint_reason IS '投诉原因';

--
-- Name: COLUMN pay_complaint.complaint_content; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint.complaint_content IS '投诉内容';

--
-- Name: COLUMN pay_complaint.payer_name; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint.payer_name IS '投诉人名称';

--
-- Name: COLUMN pay_complaint.payer_contact; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint.payer_contact IS '投诉人联系方式';

--
-- Name: COLUMN pay_complaint.status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint.status IS '投诉状态';

--
-- Name: COLUMN pay_complaint.channel_status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint.channel_status IS '通道原始状态';

--
-- Name: COLUMN pay_complaint.deadline; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint.deadline IS '处理时限';

--
-- Name: COLUMN pay_complaint.overdue; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint.overdue IS '是否超时';

--
-- Name: COLUMN pay_complaint.reply_count; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint.reply_count IS '回复次数';

--
-- Name: COLUMN pay_complaint.finish_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint.finish_time IS '完结时间';

--
-- Name: COLUMN pay_complaint.payer_image_ids; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint.payer_image_ids IS '投诉图片';

--
-- Name: COLUMN pay_complaint.raw_json; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint.raw_json IS '原始报文';

--
-- Name: COLUMN pay_complaint.sync_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint.sync_time IS '同步时间';

--
-- Name: COLUMN pay_complaint.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint.mch_no IS '商户编号';

--
-- Name: COLUMN pay_complaint.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint.creator IS '创建人';

--
-- Name: COLUMN pay_complaint.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint.create_time IS '创建时间';

--
-- Name: COLUMN pay_complaint.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint.last_modifier IS '最后修改人';

--
-- Name: COLUMN pay_complaint.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN pay_complaint.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint.version IS '乐观锁版本号';

--
-- Name: COLUMN pay_complaint.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint.deleted IS '逻辑删除标志';

--
-- Name: COLUMN pay_complaint.complaint_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint.complaint_time IS '投诉时间';

--
-- Name: COLUMN pay_complaint.app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint.app_id IS '应用编号';

--
-- Name: COLUMN pay_complaint.upgrade_content; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint.upgrade_content IS '顾客升级内容';

--
-- Name: COLUMN pay_complaint.complain_url; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint.complain_url IS '通道投诉详情链接';

--
-- Name: COLUMN pay_complaint.first_reply_deadline; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint.first_reply_deadline IS '首响截止时间';

--
-- Name: COLUMN pay_complaint.first_reply_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint.first_reply_time IS '首次回复时间';

--
-- Name: COLUMN pay_complaint.first_reply_overdue; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint.first_reply_overdue IS '首响是否已超时';

--
-- Name: pay_complaint_nego; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.pay_complaint_nego (
    id bigint NOT NULL,
    complaint_id bigint NOT NULL,
    direction character varying(16) NOT NULL,
    content text,
    image_ids text,
    source character varying(16) DEFAULT 'sync'::character varying NOT NULL,
    channel_nego_id character varying(64),
    operator_id bigint,
    operator_name character varying(64),
    nego_time timestamp(6) with time zone,
    mch_no character varying(64),
    creator bigint,
    create_time timestamp(6) with time zone DEFAULT now(),
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE pay_complaint_nego; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.pay_complaint_nego IS '投诉协商记录';

--
-- Name: COLUMN pay_complaint_nego.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_nego.id IS '主键';

--
-- Name: COLUMN pay_complaint_nego.complaint_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_nego.complaint_id IS '投诉单ID';

--
-- Name: COLUMN pay_complaint_nego.direction; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_nego.direction IS '协商方向';

--
-- Name: COLUMN pay_complaint_nego.content; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_nego.content IS '留言内容';

--
-- Name: COLUMN pay_complaint_nego.image_ids; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_nego.image_ids IS '图片凭证';

--
-- Name: COLUMN pay_complaint_nego.source; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_nego.source IS '记录来源';

--
-- Name: COLUMN pay_complaint_nego.channel_nego_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_nego.channel_nego_id IS '渠道协商记录号';

--
-- Name: COLUMN pay_complaint_nego.operator_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_nego.operator_id IS '处理人ID';

--
-- Name: COLUMN pay_complaint_nego.operator_name; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_nego.operator_name IS '处理人名称';

--
-- Name: COLUMN pay_complaint_nego.nego_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_nego.nego_time IS '协商时间';

--
-- Name: COLUMN pay_complaint_nego.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_nego.mch_no IS '商户编号';

--
-- Name: COLUMN pay_complaint_nego.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_nego.creator IS '创建人';

--
-- Name: COLUMN pay_complaint_nego.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_nego.create_time IS '创建时间';

--
-- Name: COLUMN pay_complaint_nego.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_nego.last_modifier IS '最后修改人';

--
-- Name: COLUMN pay_complaint_nego.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_nego.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN pay_complaint_nego.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_nego.version IS '乐观锁版本号';

--
-- Name: COLUMN pay_complaint_nego.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_nego.deleted IS '逻辑删除标志';

--
-- Name: pay_complaint_notify_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.pay_complaint_notify_config (
    id bigint NOT NULL,
    mch_no character varying(64) NOT NULL,
    channel character varying(32) NOT NULL,
    platform character varying(32) NOT NULL,
    product character varying(32),
    channel_mch_no character varying(64),
    enabled boolean DEFAULT false NOT NULL,
    notify_url character varying(255),
    register_status character varying(32),
    last_register_time timestamp(6) with time zone,
    last_error character varying(500),
    creator bigint,
    create_time timestamp(6) with time zone DEFAULT now(),
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE pay_complaint_notify_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.pay_complaint_notify_config IS '投诉回调配置';

--
-- Name: COLUMN pay_complaint_notify_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_notify_config.id IS '主键';

--
-- Name: COLUMN pay_complaint_notify_config.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_notify_config.mch_no IS '商户编号';

--
-- Name: COLUMN pay_complaint_notify_config.channel; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_notify_config.channel IS '支付通道';

--
-- Name: COLUMN pay_complaint_notify_config.platform; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_notify_config.platform IS '投诉平台';

--
-- Name: COLUMN pay_complaint_notify_config.product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_notify_config.product IS '支付产品';

--
-- Name: COLUMN pay_complaint_notify_config.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_notify_config.channel_mch_no IS '渠道商户号';

--
-- Name: COLUMN pay_complaint_notify_config.enabled; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_notify_config.enabled IS '是否启用';

--
-- Name: COLUMN pay_complaint_notify_config.notify_url; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_notify_config.notify_url IS '回调通知地址';

--
-- Name: COLUMN pay_complaint_notify_config.register_status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_notify_config.register_status IS '注册状态';

--
-- Name: COLUMN pay_complaint_notify_config.last_register_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_notify_config.last_register_time IS '最近注册时间';

--
-- Name: COLUMN pay_complaint_notify_config.last_error; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_notify_config.last_error IS '最近失败原因';

--
-- Name: COLUMN pay_complaint_notify_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_notify_config.creator IS '创建人';

--
-- Name: COLUMN pay_complaint_notify_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_notify_config.create_time IS '创建时间';

--
-- Name: COLUMN pay_complaint_notify_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_notify_config.last_modifier IS '最后修改人';

--
-- Name: COLUMN pay_complaint_notify_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_notify_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN pay_complaint_notify_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_notify_config.version IS '乐观锁版本';

--
-- Name: COLUMN pay_complaint_notify_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_notify_config.deleted IS '逻辑删除';

--
-- Name: pay_complaint_notify_record; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.pay_complaint_notify_record (
    id bigint NOT NULL,
    mch_no character varying(64),
    channel character varying(32) NOT NULL,
    platform character varying(32) NOT NULL,
    product character varying(32),
    channel_mch_no character varying(64),
    notify_id character varying(64),
    event_type character varying(64),
    action_type character varying(64),
    channel_complaint_id character varying(64),
    status character varying(32) NOT NULL,
    task_id bigint,
    error_msg character varying(500),
    raw_body text,
    creator bigint,
    create_time timestamp(6) with time zone DEFAULT now(),
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE pay_complaint_notify_record; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.pay_complaint_notify_record IS '投诉回调记录';

--
-- Name: COLUMN pay_complaint_notify_record.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_notify_record.id IS '主键';

--
-- Name: COLUMN pay_complaint_notify_record.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_notify_record.mch_no IS '商户编号';

--
-- Name: COLUMN pay_complaint_notify_record.channel; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_notify_record.channel IS '支付通道';

--
-- Name: COLUMN pay_complaint_notify_record.platform; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_notify_record.platform IS '投诉平台';

--
-- Name: COLUMN pay_complaint_notify_record.product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_notify_record.product IS '支付产品';

--
-- Name: COLUMN pay_complaint_notify_record.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_notify_record.channel_mch_no IS '渠道商户号';

--
-- Name: COLUMN pay_complaint_notify_record.notify_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_notify_record.notify_id IS '回调通知号';

--
-- Name: COLUMN pay_complaint_notify_record.event_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_notify_record.event_type IS '回调事件类型';

--
-- Name: COLUMN pay_complaint_notify_record.action_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_notify_record.action_type IS '回调动作类型';

--
-- Name: COLUMN pay_complaint_notify_record.channel_complaint_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_notify_record.channel_complaint_id IS '通道投诉单号';

--
-- Name: COLUMN pay_complaint_notify_record.status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_notify_record.status IS '处理状态';

--
-- Name: COLUMN pay_complaint_notify_record.task_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_notify_record.task_id IS '同步任务号';

--
-- Name: COLUMN pay_complaint_notify_record.error_msg; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_notify_record.error_msg IS '失败原因';

--
-- Name: COLUMN pay_complaint_notify_record.raw_body; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_notify_record.raw_body IS '回调原始报文';

--
-- Name: COLUMN pay_complaint_notify_record.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_notify_record.creator IS '创建人';

--
-- Name: COLUMN pay_complaint_notify_record.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_notify_record.create_time IS '创建时间';

--
-- Name: COLUMN pay_complaint_notify_record.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_notify_record.last_modifier IS '最后修改人';

--
-- Name: COLUMN pay_complaint_notify_record.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_notify_record.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN pay_complaint_notify_record.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_notify_record.version IS '乐观锁版本';

--
-- Name: COLUMN pay_complaint_notify_record.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_notify_record.deleted IS '逻辑删除';

--
-- Name: pay_complaint_sync_record; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.pay_complaint_sync_record (
    id bigint NOT NULL,
    task_id bigint NOT NULL,
    mch_no character varying(64) NOT NULL,
    channel_mch_no character varying(64) NOT NULL,
    channel character varying(32) NOT NULL,
    product character varying(32) NOT NULL,
    status character varying(32) NOT NULL,
    fetched_count integer DEFAULT 0 NOT NULL,
    saved_count integer DEFAULT 0 NOT NULL,
    cost_ms bigint,
    error_msg character varying(500),
    creator bigint,
    create_time timestamp(6) with time zone DEFAULT now(),
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE pay_complaint_sync_record; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.pay_complaint_sync_record IS '投诉同步明细';

--
-- Name: COLUMN pay_complaint_sync_record.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_sync_record.id IS '主键';

--
-- Name: COLUMN pay_complaint_sync_record.task_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_sync_record.task_id IS '任务ID';

--
-- Name: COLUMN pay_complaint_sync_record.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_sync_record.mch_no IS '商户编号';

--
-- Name: COLUMN pay_complaint_sync_record.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_sync_record.channel_mch_no IS '渠道商户号';

--
-- Name: COLUMN pay_complaint_sync_record.channel; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_sync_record.channel IS '支付通道';

--
-- Name: COLUMN pay_complaint_sync_record.product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_sync_record.product IS '支付产品';

--
-- Name: COLUMN pay_complaint_sync_record.status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_sync_record.status IS '同步状态';

--
-- Name: COLUMN pay_complaint_sync_record.fetched_count; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_sync_record.fetched_count IS '拉取条数';

--
-- Name: COLUMN pay_complaint_sync_record.saved_count; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_sync_record.saved_count IS '落库条数';

--
-- Name: COLUMN pay_complaint_sync_record.cost_ms; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_sync_record.cost_ms IS '耗时毫秒';

--
-- Name: COLUMN pay_complaint_sync_record.error_msg; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_sync_record.error_msg IS '错误信息';

--
-- Name: COLUMN pay_complaint_sync_record.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_sync_record.creator IS '创建人';

--
-- Name: COLUMN pay_complaint_sync_record.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_sync_record.create_time IS '创建时间';

--
-- Name: COLUMN pay_complaint_sync_record.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_sync_record.last_modifier IS '最后修改人';

--
-- Name: COLUMN pay_complaint_sync_record.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_sync_record.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN pay_complaint_sync_record.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_sync_record.version IS '乐观锁版本';

--
-- Name: COLUMN pay_complaint_sync_record.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_sync_record.deleted IS '逻辑删除';

--
-- Name: pay_complaint_sync_task; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.pay_complaint_sync_task (
    id bigint NOT NULL,
    trigger_type character varying(32) NOT NULL,
    operator character varying(64),
    mch_no character varying(64),
    channel_mch_no character varying(64),
    channel character varying(32),
    product character varying(32),
    window_start timestamp(6) with time zone NOT NULL,
    window_end timestamp(6) with time zone NOT NULL,
    start_time timestamp(6) with time zone NOT NULL,
    end_time timestamp(6) with time zone,
    status character varying(32) NOT NULL,
    total_count integer DEFAULT 0 NOT NULL,
    success_count integer DEFAULT 0 NOT NULL,
    fail_count integer DEFAULT 0 NOT NULL,
    skip_count integer DEFAULT 0 NOT NULL,
    fetched_count integer DEFAULT 0 NOT NULL,
    saved_count integer DEFAULT 0 NOT NULL,
    cost_ms bigint,
    error_msg character varying(500),
    creator bigint,
    create_time timestamp(6) with time zone DEFAULT now(),
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    channel_complaint_id character varying(64)
);

--
-- Name: TABLE pay_complaint_sync_task; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.pay_complaint_sync_task IS '投诉同步任务';

--
-- Name: COLUMN pay_complaint_sync_task.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_sync_task.id IS '主键';

--
-- Name: COLUMN pay_complaint_sync_task.trigger_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_sync_task.trigger_type IS '触发方式';

--
-- Name: COLUMN pay_complaint_sync_task.operator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_sync_task.operator IS '操作人';

--
-- Name: COLUMN pay_complaint_sync_task.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_sync_task.mch_no IS '商户编号';

--
-- Name: COLUMN pay_complaint_sync_task.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_sync_task.channel_mch_no IS '渠道商户号';

--
-- Name: COLUMN pay_complaint_sync_task.channel; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_sync_task.channel IS '支付通道';

--
-- Name: COLUMN pay_complaint_sync_task.product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_sync_task.product IS '支付产品';

--
-- Name: COLUMN pay_complaint_sync_task.window_start; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_sync_task.window_start IS '同步窗口开始';

--
-- Name: COLUMN pay_complaint_sync_task.window_end; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_sync_task.window_end IS '同步窗口结束';

--
-- Name: COLUMN pay_complaint_sync_task.start_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_sync_task.start_time IS '开始时间';

--
-- Name: COLUMN pay_complaint_sync_task.end_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_sync_task.end_time IS '结束时间';

--
-- Name: COLUMN pay_complaint_sync_task.status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_sync_task.status IS '同步状态';

--
-- Name: COLUMN pay_complaint_sync_task.total_count; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_sync_task.total_count IS '商户总数';

--
-- Name: COLUMN pay_complaint_sync_task.success_count; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_sync_task.success_count IS '成功数';

--
-- Name: COLUMN pay_complaint_sync_task.fail_count; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_sync_task.fail_count IS '失败数';

--
-- Name: COLUMN pay_complaint_sync_task.skip_count; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_sync_task.skip_count IS '跳过数';

--
-- Name: COLUMN pay_complaint_sync_task.fetched_count; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_sync_task.fetched_count IS '拉取条数';

--
-- Name: COLUMN pay_complaint_sync_task.saved_count; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_sync_task.saved_count IS '落库条数';

--
-- Name: COLUMN pay_complaint_sync_task.cost_ms; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_sync_task.cost_ms IS '耗时毫秒';

--
-- Name: COLUMN pay_complaint_sync_task.error_msg; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_sync_task.error_msg IS '错误信息';

--
-- Name: COLUMN pay_complaint_sync_task.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_sync_task.creator IS '创建人';

--
-- Name: COLUMN pay_complaint_sync_task.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_sync_task.create_time IS '创建时间';

--
-- Name: COLUMN pay_complaint_sync_task.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_sync_task.last_modifier IS '最后修改人';

--
-- Name: COLUMN pay_complaint_sync_task.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_sync_task.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN pay_complaint_sync_task.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_sync_task.version IS '乐观锁版本';

--
-- Name: COLUMN pay_complaint_sync_task.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_sync_task.deleted IS '逻辑删除';

--
-- Name: COLUMN pay_complaint_sync_task.channel_complaint_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_complaint_sync_task.channel_complaint_id IS '通道投诉单号';

--
-- Name: pay_fund_flow; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.pay_fund_flow (
    id bigint NOT NULL,
    mch_no character varying(64) NOT NULL,
    app_id character varying(64),
    flow_type character varying(32) NOT NULL,
    trade_no character varying(128) NOT NULL,
    refund_no character varying(64),
    biz_order_no character varying(128),
    title character varying(100),
    amount bigint NOT NULL,
    currency character varying(8),
    channel character varying(32),
    provider character varying(32),
    channel_mch_no character varying(64),
    out_order_no character varying(150),
    finish_time timestamp(6) with time zone,
    creator bigint,
    create_time timestamp(6) with time zone DEFAULT now(),
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE pay_fund_flow; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.pay_fund_flow IS '资金流水表';

--
-- Name: COLUMN pay_fund_flow.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_fund_flow.id IS '主键';

--
-- Name: COLUMN pay_fund_flow.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_fund_flow.mch_no IS '商户编号';

--
-- Name: COLUMN pay_fund_flow.app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_fund_flow.app_id IS '应用号';

--
-- Name: COLUMN pay_fund_flow.flow_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_fund_flow.flow_type IS '流水类型';

--
-- Name: COLUMN pay_fund_flow.trade_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_fund_flow.trade_no IS '原支付交易号';

--
-- Name: COLUMN pay_fund_flow.refund_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_fund_flow.refund_no IS '退款单号';

--
-- Name: COLUMN pay_fund_flow.biz_order_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_fund_flow.biz_order_no IS '商户业务单号';

--
-- Name: COLUMN pay_fund_flow.title; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_fund_flow.title IS '订单标题';

--
-- Name: COLUMN pay_fund_flow.amount; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_fund_flow.amount IS '流水金额';

--
-- Name: COLUMN pay_fund_flow.currency; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_fund_flow.currency IS '币种';

--
-- Name: COLUMN pay_fund_flow.channel; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_fund_flow.channel IS '支付通道';

--
-- Name: COLUMN pay_fund_flow.provider; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_fund_flow.provider IS '支付渠道';

--
-- Name: COLUMN pay_fund_flow.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_fund_flow.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN pay_fund_flow.out_order_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_fund_flow.out_order_no IS '通道交易号';

--
-- Name: COLUMN pay_fund_flow.finish_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_fund_flow.finish_time IS '资金完成时间';

--
-- Name: COLUMN pay_fund_flow.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_fund_flow.creator IS '创建人';

--
-- Name: COLUMN pay_fund_flow.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_fund_flow.create_time IS '创建时间';

--
-- Name: COLUMN pay_fund_flow.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_fund_flow.last_modifier IS '最后修改人';

--
-- Name: COLUMN pay_fund_flow.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_fund_flow.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN pay_fund_flow.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_fund_flow.version IS '乐观锁版本号';

--
-- Name: COLUMN pay_fund_flow.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_fund_flow.deleted IS '逻辑删除标志';

--
-- Name: pay_gateway_cashier_item; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.pay_gateway_cashier_item (
    id bigint NOT NULL,
    app_id character varying(64) NOT NULL,
    cashier_type character varying(16) NOT NULL,
    client_env character varying(32),
    name character varying(64) NOT NULL,
    icon character varying(32),
    recommend boolean DEFAULT false NOT NULL,
    sort_no integer DEFAULT 0 NOT NULL,
    resolve_mode character varying(16) NOT NULL,
    method character varying(32),
    channel_mch_no character varying(64),
    capability character varying(64),
    mch_no character varying(64) NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE pay_gateway_cashier_item; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.pay_gateway_cashier_item IS '网关收银台支付项配置';

--
-- Name: COLUMN pay_gateway_cashier_item.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_cashier_item.id IS '主键';

--
-- Name: COLUMN pay_gateway_cashier_item.app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_cashier_item.app_id IS '应用号';

--
-- Name: COLUMN pay_gateway_cashier_item.cashier_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_cashier_item.cashier_type IS '收银台类型';

--
-- Name: COLUMN pay_gateway_cashier_item.client_env; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_cashier_item.client_env IS '客户端环境';

--
-- Name: COLUMN pay_gateway_cashier_item.name; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_cashier_item.name IS '前台展示名称';

--
-- Name: COLUMN pay_gateway_cashier_item.icon; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_cashier_item.icon IS '图标编码';

--
-- Name: COLUMN pay_gateway_cashier_item.recommend; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_cashier_item.recommend IS '是否推荐';

--
-- Name: COLUMN pay_gateway_cashier_item.sort_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_cashier_item.sort_no IS '排序号';

--
-- Name: COLUMN pay_gateway_cashier_item.resolve_mode; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_cashier_item.resolve_mode IS '解析模式';

--
-- Name: COLUMN pay_gateway_cashier_item.method; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_cashier_item.method IS '支付方式';

--
-- Name: COLUMN pay_gateway_cashier_item.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_cashier_item.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN pay_gateway_cashier_item.capability; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_cashier_item.capability IS '支付能力';

--
-- Name: COLUMN pay_gateway_cashier_item.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_cashier_item.mch_no IS '商户编号';

--
-- Name: COLUMN pay_gateway_cashier_item.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_cashier_item.creator IS '创建人';

--
-- Name: COLUMN pay_gateway_cashier_item.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_cashier_item.create_time IS '创建时间';

--
-- Name: COLUMN pay_gateway_cashier_item.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_cashier_item.last_modifier IS '最后修改人';

--
-- Name: COLUMN pay_gateway_cashier_item.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_cashier_item.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN pay_gateway_cashier_item.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_cashier_item.version IS '乐观锁版本';

--
-- Name: COLUMN pay_gateway_cashier_item.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_cashier_item.deleted IS '逻辑删除';

--
-- Name: pay_gateway_order; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.pay_gateway_order (
    id bigint NOT NULL,
    order_no character varying(100) NOT NULL,
    biz_order_no character varying(128),
    gateway_type character varying(32),
    source character varying(32),
    title character varying(100),
    description character varying(500),
    status character varying(32),
    notify_url character varying(200),
    return_url character varying(200),
    attach character varying(500),
    expired_time timestamp(6) with time zone,
    amount bigint,
    currency character varying(16),
    channel character varying(32),
    method character varying(32),
    limit_pay character varying(32),
    product character varying(64),
    openid character varying(128),
    client_env character varying(32),
    device character varying(16),
    pay_time timestamp(6) with time zone,
    close_time timestamp(6) with time zone,
    channel_mch_no character varying(64),
    capability character varying(64),
    channel_app_id character varying(128),
    provider character varying(32),
    buyer_id character varying(128),
    trade_product character varying(64),
    trade_way character varying(64),
    bank_type character varying(32),
    promotion_type character varying(64),
    pay_body text,
    pay_body_type character varying(32),
    trans_order_no character varying(150),
    relation_order_no character varying(150),
    extra_param character varying(2048),
    app_id character varying(64),
    goods_detail jsonb,
    client_ip character varying(64),
    store_no character varying(32),
    error_msg character varying(500),
    mch_no character varying(64) NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    allocation boolean,
    error_key character varying(128),
    error_args jsonb,
    request_channel_app_id character varying(128),
    sp_app_id character varying(128),
    sub_app_id character varying(128)
);

--
-- Name: TABLE pay_gateway_order; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.pay_gateway_order IS '网关支付业务单';

--
-- Name: COLUMN pay_gateway_order.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.id IS '主键';

--
-- Name: COLUMN pay_gateway_order.order_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.order_no IS '平台业务单号';

--
-- Name: COLUMN pay_gateway_order.biz_order_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.biz_order_no IS '商户业务单号';

--
-- Name: COLUMN pay_gateway_order.gateway_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.gateway_type IS '网关支付类型';

--
-- Name: COLUMN pay_gateway_order.source; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.source IS '订单来源';

--
-- Name: COLUMN pay_gateway_order.title; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.title IS '标题';

--
-- Name: COLUMN pay_gateway_order.description; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.description IS '描述';

--
-- Name: COLUMN pay_gateway_order.status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.status IS '业务状态';

--
-- Name: COLUMN pay_gateway_order.notify_url; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.notify_url IS '异步通知地址';

--
-- Name: COLUMN pay_gateway_order.return_url; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.return_url IS '同步跳转地址';

--
-- Name: COLUMN pay_gateway_order.attach; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.attach IS '商户附加参数';

--
-- Name: COLUMN pay_gateway_order.expired_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.expired_time IS '业务单过期时间';

--
-- Name: COLUMN pay_gateway_order.amount; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.amount IS '业务单金额';

--
-- Name: COLUMN pay_gateway_order.currency; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.currency IS '币种';

--
-- Name: COLUMN pay_gateway_order.channel; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.channel IS '支付通道编码';

--
-- Name: COLUMN pay_gateway_order.method; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.method IS '支付方式';

--
-- Name: COLUMN pay_gateway_order.limit_pay; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.limit_pay IS '限制支付类型';

--
-- Name: COLUMN pay_gateway_order.product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.product IS '支付产品编码';

--
-- Name: COLUMN pay_gateway_order.openid; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.openid IS '微信openid';

--
-- Name: COLUMN pay_gateway_order.client_env; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.client_env IS '客户端环境';

--
-- Name: COLUMN pay_gateway_order.device; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.device IS '最后发起设备';

--
-- Name: COLUMN pay_gateway_order.pay_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.pay_time IS '支付成功时间';

--
-- Name: COLUMN pay_gateway_order.close_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.close_time IS '关闭时间';

--
-- Name: COLUMN pay_gateway_order.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN pay_gateway_order.capability; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.capability IS '支付能力编码';

--
-- Name: COLUMN pay_gateway_order.channel_app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.channel_app_id IS '通道应用 AppId 快照';

--
-- Name: COLUMN pay_gateway_order.provider; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.provider IS '支付渠道';

--
-- Name: COLUMN pay_gateway_order.buyer_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.buyer_id IS '付款用户标识';

--
-- Name: COLUMN pay_gateway_order.trade_product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.trade_product IS '通道方记录的支付产品';

--
-- Name: COLUMN pay_gateway_order.trade_way; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.trade_way IS '通道方记录的交易方式';

--
-- Name: COLUMN pay_gateway_order.bank_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.bank_type IS '银行卡类型';

--
-- Name: COLUMN pay_gateway_order.promotion_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.promotion_type IS '活动类型';

--
-- Name: COLUMN pay_gateway_order.pay_body; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.pay_body IS '支付参数体';

--
-- Name: COLUMN pay_gateway_order.pay_body_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.pay_body_type IS '支付参数体类型';

--
-- Name: COLUMN pay_gateway_order.trans_order_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.trans_order_no IS '透传订单号';

--
-- Name: COLUMN pay_gateway_order.relation_order_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.relation_order_no IS '实际上送通道的商户订单号';

--
-- Name: COLUMN pay_gateway_order.extra_param; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.extra_param IS '通道附加参数';

--
-- Name: COLUMN pay_gateway_order.app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.app_id IS '应用号';

--
-- Name: COLUMN pay_gateway_order.goods_detail; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.goods_detail IS '订单商品明细列表';

--
-- Name: COLUMN pay_gateway_order.client_ip; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.client_ip IS '下单客户端 IP';

--
-- Name: COLUMN pay_gateway_order.store_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.store_no IS '门店号';

--
-- Name: COLUMN pay_gateway_order.error_msg; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.error_msg IS '错误信息';

--
-- Name: COLUMN pay_gateway_order.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.mch_no IS '商户编号';

--
-- Name: COLUMN pay_gateway_order.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.creator IS '创建人';

--
-- Name: COLUMN pay_gateway_order.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.create_time IS '创建时间';

--
-- Name: COLUMN pay_gateway_order.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.last_modifier IS '最后修改人';

--
-- Name: COLUMN pay_gateway_order.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN pay_gateway_order.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.version IS '乐观锁版本';

--
-- Name: COLUMN pay_gateway_order.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.deleted IS '逻辑删除';

--
-- Name: COLUMN pay_gateway_order.allocation; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.allocation IS '是否分账订单';

--
-- Name: COLUMN pay_gateway_order.error_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.error_key IS '错误消息key';

--
-- Name: COLUMN pay_gateway_order.error_args; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.error_args IS '错误消息参数';

--
-- Name: COLUMN pay_gateway_order.request_channel_app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.request_channel_app_id IS '预下单指定通道应用标识';

--
-- Name: COLUMN pay_gateway_order.sp_app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.sp_app_id IS '服务商应用标识快照';

--
-- Name: COLUMN pay_gateway_order.sub_app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_order.sub_app_id IS '子商户应用标识快照';

--
-- Name: pay_gateway_pay_client_env; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.pay_gateway_pay_client_env (
    id bigint NOT NULL,
    mch_no character varying(64) NOT NULL,
    config_id bigint NOT NULL,
    client_env character varying(32) NOT NULL,
    pay_form character varying(16) NOT NULL,
    method character varying(32),
    channel_mch_no character varying(64),
    capability character varying(64),
    deleted boolean DEFAULT false NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL
);

--
-- Name: TABLE pay_gateway_pay_client_env; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.pay_gateway_pay_client_env IS '网关支付客户端环境配置';

--
-- Name: COLUMN pay_gateway_pay_client_env.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_pay_client_env.id IS '主键';

--
-- Name: COLUMN pay_gateway_pay_client_env.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_pay_client_env.mch_no IS '商户编号';

--
-- Name: COLUMN pay_gateway_pay_client_env.config_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_pay_client_env.config_id IS '网关支付配置主表ID';

--
-- Name: COLUMN pay_gateway_pay_client_env.client_env; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_pay_client_env.client_env IS '客户端环境';

--
-- Name: COLUMN pay_gateway_pay_client_env.pay_form; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_pay_client_env.pay_form IS '支付形态';

--
-- Name: COLUMN pay_gateway_pay_client_env.method; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_pay_client_env.method IS '支付方式';

--
-- Name: COLUMN pay_gateway_pay_client_env.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_pay_client_env.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN pay_gateway_pay_client_env.capability; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_pay_client_env.capability IS '支付能力';

--
-- Name: COLUMN pay_gateway_pay_client_env.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_pay_client_env.deleted IS '逻辑删除';

--
-- Name: COLUMN pay_gateway_pay_client_env.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_pay_client_env.creator IS '创建者ID';

--
-- Name: COLUMN pay_gateway_pay_client_env.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_pay_client_env.create_time IS '创建时间';

--
-- Name: COLUMN pay_gateway_pay_client_env.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_pay_client_env.last_modifier IS '最后修改者ID';

--
-- Name: COLUMN pay_gateway_pay_client_env.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_pay_client_env.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN pay_gateway_pay_client_env.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_pay_client_env.version IS '版本号';

--
-- Name: pay_gateway_pay_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.pay_gateway_pay_config (
    id bigint NOT NULL,
    mch_no character varying(64) NOT NULL,
    app_id character varying(64) NOT NULL,
    level character varying(16) DEFAULT 'auto'::character varying NOT NULL,
    auto_launch boolean DEFAULT false NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL
);

--
-- Name: TABLE pay_gateway_pay_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.pay_gateway_pay_config IS '网关支付配置';

--
-- Name: COLUMN pay_gateway_pay_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_pay_config.id IS '主键';

--
-- Name: COLUMN pay_gateway_pay_config.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_pay_config.mch_no IS '商户编号';

--
-- Name: COLUMN pay_gateway_pay_config.app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_pay_config.app_id IS '应用号';

--
-- Name: COLUMN pay_gateway_pay_config.level; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_pay_config.level IS '配置深度';

--
-- Name: COLUMN pay_gateway_pay_config.auto_launch; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_pay_config.auto_launch IS '是否自动拉起支付';

--
-- Name: COLUMN pay_gateway_pay_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_pay_config.deleted IS '逻辑删除';

--
-- Name: COLUMN pay_gateway_pay_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_pay_config.creator IS '创建者ID';

--
-- Name: COLUMN pay_gateway_pay_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_pay_config.create_time IS '创建时间';

--
-- Name: COLUMN pay_gateway_pay_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_pay_config.last_modifier IS '最后修改者ID';

--
-- Name: COLUMN pay_gateway_pay_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_pay_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN pay_gateway_pay_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_gateway_pay_config.version IS '版本号';

--
-- Name: pay_md_capability; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.pay_md_capability (
    id bigint NOT NULL,
    code character varying(64) NOT NULL,
    sort_no integer DEFAULT 0 NOT NULL,
    description character varying(512),
    deleted boolean DEFAULT false NOT NULL,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone
);

--
-- Name: TABLE pay_md_capability; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.pay_md_capability IS '支付能力主数据';

--
-- Name: COLUMN pay_md_capability.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_capability.id IS '主键';

--
-- Name: COLUMN pay_md_capability.code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_capability.code IS '支付能力编码';

--
-- Name: COLUMN pay_md_capability.sort_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_capability.sort_no IS '全局排序';

--
-- Name: COLUMN pay_md_capability.description; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_capability.description IS '说明';

--
-- Name: COLUMN pay_md_capability.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_capability.deleted IS '逻辑删除';

--
-- Name: COLUMN pay_md_capability.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_capability.last_modifier IS '最后修改者ID';

--
-- Name: COLUMN pay_md_capability.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_capability.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN pay_md_capability.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_capability.version IS '版本号';

--
-- Name: COLUMN pay_md_capability.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_capability.creator IS '创建者ID';

--
-- Name: COLUMN pay_md_capability.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_capability.create_time IS '创建时间';

--
-- Name: pay_md_channel; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.pay_md_channel (
    id bigint NOT NULL,
    code character varying(50) NOT NULL,
    sort_no integer DEFAULT 0,
    icon character varying(200),
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE pay_md_channel; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.pay_md_channel IS '支付通道';

--
-- Name: COLUMN pay_md_channel.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_channel.id IS '主键';

--
-- Name: COLUMN pay_md_channel.code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_channel.code IS '通道编码';

--
-- Name: COLUMN pay_md_channel.sort_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_channel.sort_no IS '排序';

--
-- Name: COLUMN pay_md_channel.icon; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_channel.icon IS '图标';

--
-- Name: COLUMN pay_md_channel.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_channel.creator IS '创建者ID';

--
-- Name: COLUMN pay_md_channel.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_channel.create_time IS '创建时间';

--
-- Name: COLUMN pay_md_channel.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_channel.last_modifier IS '最后修改ID';

--
-- Name: COLUMN pay_md_channel.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_channel.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN pay_md_channel.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_channel.version IS '版本号';

--
-- Name: COLUMN pay_md_channel.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_channel.deleted IS '删除标志';

--
-- Name: pay_md_method; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.pay_md_method (
    id bigint NOT NULL,
    code character varying(32) NOT NULL,
    sort_no integer DEFAULT 0 NOT NULL,
    description character varying(512),
    deleted boolean DEFAULT false NOT NULL,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone
);

--
-- Name: TABLE pay_md_method; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.pay_md_method IS '支付方式';

--
-- Name: COLUMN pay_md_method.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_method.id IS '主键';

--
-- Name: COLUMN pay_md_method.code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_method.code IS '支付方式编码';

--
-- Name: COLUMN pay_md_method.sort_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_method.sort_no IS '全局排序';

--
-- Name: COLUMN pay_md_method.description; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_method.description IS '说明';

--
-- Name: COLUMN pay_md_method.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_method.deleted IS '逻辑删除';

--
-- Name: COLUMN pay_md_method.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_method.last_modifier IS '最后修改者ID';

--
-- Name: COLUMN pay_md_method.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_method.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN pay_md_method.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_method.version IS '乐观锁版本号';

--
-- Name: COLUMN pay_md_method.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_method.creator IS '创建者ID';

--
-- Name: COLUMN pay_md_method.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_method.create_time IS '创建时间';

--
-- Name: pay_md_product; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.pay_md_product (
    id bigint NOT NULL,
    code character varying(32) NOT NULL,
    channel character varying(32) NOT NULL,
    sort_no integer DEFAULT 0,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0,
    deleted boolean DEFAULT false NOT NULL,
    sandbox boolean DEFAULT false,
    enabled boolean DEFAULT true NOT NULL
);

--
-- Name: TABLE pay_md_product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.pay_md_product IS '支付产品';

--
-- Name: COLUMN pay_md_product.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_product.id IS '主键';

--
-- Name: COLUMN pay_md_product.code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_product.code IS '产品编码';

--
-- Name: COLUMN pay_md_product.channel; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_product.channel IS '关联通道编码';

--
-- Name: COLUMN pay_md_product.sort_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_product.sort_no IS '排序';

--
-- Name: COLUMN pay_md_product.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_product.creator IS '创建者';

--
-- Name: COLUMN pay_md_product.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_product.create_time IS '创建时间';

--
-- Name: COLUMN pay_md_product.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_product.last_modifier IS '最后修改者';

--
-- Name: COLUMN pay_md_product.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_product.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN pay_md_product.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_product.version IS '版本号';

--
-- Name: COLUMN pay_md_product.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_product.deleted IS '逻辑删除';

--
-- Name: COLUMN pay_md_product.sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_product.sandbox IS '是否支持沙箱环境';

--
-- Name: COLUMN pay_md_product.enabled; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_product.enabled IS '是否启用该通道';

--
-- Name: pay_md_product_capability; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.pay_md_product_capability (
    id bigint NOT NULL,
    product_code character varying(32) NOT NULL,
    capability_code character varying(64) NOT NULL,
    sort_no integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone
);

--
-- Name: TABLE pay_md_product_capability; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.pay_md_product_capability IS '支付产品与支付能力关联';

--
-- Name: COLUMN pay_md_product_capability.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_product_capability.id IS '主键';

--
-- Name: COLUMN pay_md_product_capability.product_code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_product_capability.product_code IS '支付产品编码';

--
-- Name: COLUMN pay_md_product_capability.capability_code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_product_capability.capability_code IS '支付能力编码';

--
-- Name: COLUMN pay_md_product_capability.sort_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_product_capability.sort_no IS '排序';

--
-- Name: COLUMN pay_md_product_capability.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_product_capability.deleted IS '逻辑删除标志';

--
-- Name: COLUMN pay_md_product_capability.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_product_capability.last_modifier IS '最后修改者ID';

--
-- Name: COLUMN pay_md_product_capability.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_product_capability.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN pay_md_product_capability.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_product_capability.version IS '乐观锁版本号';

--
-- Name: COLUMN pay_md_product_capability.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_product_capability.creator IS '创建者ID';

--
-- Name: COLUMN pay_md_product_capability.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_product_capability.create_time IS '创建时间';

--
-- Name: pay_md_product_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.pay_md_product_config (
    id bigint NOT NULL,
    product character varying(32) NOT NULL,
    channel character varying(32) NOT NULL,
    active_env character varying(32) DEFAULT 'prod'::character varying,
    remark character varying(255),
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE pay_md_product_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.pay_md_product_config IS '支付产品配置';

--
-- Name: COLUMN pay_md_product_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_product_config.id IS '主键';

--
-- Name: COLUMN pay_md_product_config.product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_product_config.product IS '产品编码';

--
-- Name: COLUMN pay_md_product_config.channel; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_product_config.channel IS '通道编码';

--
-- Name: COLUMN pay_md_product_config.active_env; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_product_config.active_env IS '生效环境';

--
-- Name: COLUMN pay_md_product_config.remark; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_product_config.remark IS '备注';

--
-- Name: COLUMN pay_md_product_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_product_config.creator IS '创建者ID';

--
-- Name: COLUMN pay_md_product_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_product_config.create_time IS '创建时间';

--
-- Name: COLUMN pay_md_product_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_product_config.last_modifier IS '最后修改ID';

--
-- Name: COLUMN pay_md_product_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_product_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN pay_md_product_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_product_config.version IS '版本号';

--
-- Name: COLUMN pay_md_product_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_product_config.deleted IS '删除标志';

--
-- Name: pay_md_provider; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.pay_md_provider (
    id bigint NOT NULL,
    code character varying(32) NOT NULL,
    icon character varying(255),
    sort_no integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    enabled boolean DEFAULT true NOT NULL,
    description character varying(500)
);

--
-- Name: TABLE pay_md_provider; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.pay_md_provider IS '支付渠道';

--
-- Name: COLUMN pay_md_provider.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_provider.id IS '主键';

--
-- Name: COLUMN pay_md_provider.code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_provider.code IS '渠道编码';

--
-- Name: COLUMN pay_md_provider.icon; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_provider.icon IS '图标';

--
-- Name: COLUMN pay_md_provider.sort_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_provider.sort_no IS '排序';

--
-- Name: COLUMN pay_md_provider.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_provider.deleted IS '删除标志';

--
-- Name: COLUMN pay_md_provider.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_provider.last_modifier IS '最后修改者ID';

--
-- Name: COLUMN pay_md_provider.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_provider.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN pay_md_provider.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_provider.version IS '版本号';

--
-- Name: COLUMN pay_md_provider.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_provider.creator IS '创建者ID';

--
-- Name: COLUMN pay_md_provider.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_provider.create_time IS '创建时间';

--
-- Name: COLUMN pay_md_provider.enabled; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_provider.enabled IS '是否启用';

--
-- Name: COLUMN pay_md_provider.description; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_provider.description IS '描述';

--
-- Name: pay_md_provider_method; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.pay_md_provider_method (
    id bigint NOT NULL,
    provider character varying(32) NOT NULL,
    method character varying(32) NOT NULL,
    sort_no integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    description character varying(500)
);

--
-- Name: TABLE pay_md_provider_method; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.pay_md_provider_method IS '支付渠道和方式关联';

--
-- Name: COLUMN pay_md_provider_method.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_provider_method.id IS '主键';

--
-- Name: COLUMN pay_md_provider_method.provider; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_provider_method.provider IS '支付渠道编码';

--
-- Name: COLUMN pay_md_provider_method.method; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_provider_method.method IS '支付方式编码';

--
-- Name: COLUMN pay_md_provider_method.sort_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_provider_method.sort_no IS '渠道内排序';

--
-- Name: COLUMN pay_md_provider_method.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_provider_method.deleted IS '删除标志';

--
-- Name: COLUMN pay_md_provider_method.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_provider_method.last_modifier IS '最后修改者ID';

--
-- Name: COLUMN pay_md_provider_method.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_provider_method.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN pay_md_provider_method.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_provider_method.version IS '版本号';

--
-- Name: COLUMN pay_md_provider_method.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_provider_method.creator IS '创建者ID';

--
-- Name: COLUMN pay_md_provider_method.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_provider_method.create_time IS '创建时间';

--
-- Name: COLUMN pay_md_provider_method.description; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_md_provider_method.description IS '目录项说明';

--
-- Name: pay_normal_order; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.pay_normal_order (
    id bigint NOT NULL,
    order_no character varying(100) NOT NULL,
    biz_order_no character varying(128) NOT NULL,
    source character varying(32),
    title character varying(100) NOT NULL,
    description character varying(500),
    status character varying(32) NOT NULL,
    notify_url character varying(200),
    return_url character varying(200),
    attach character varying(500),
    expired_time timestamp(6) with time zone,
    amount bigint NOT NULL,
    currency character varying(8) DEFAULT 'CNY'::character varying NOT NULL,
    channel character varying(32),
    method character varying(32),
    limit_pay character varying(32),
    product character varying(32),
    openid character varying(128),
    auth_code character varying(128),
    pay_time timestamp(6) with time zone,
    close_time timestamp(6) with time zone,
    channel_mch_no character varying(64),
    capability character varying(64),
    channel_app_id character varying(128),
    provider character varying(32),
    buyer_id character varying(64),
    trade_product character varying(64),
    trade_way character varying(64),
    bank_type character varying(64),
    promotion_type character varying(64),
    pay_body text,
    pay_body_type character varying(32),
    trans_order_no character varying(150),
    relation_order_no character varying(150),
    extra_param character varying(2048),
    app_id character varying(64) NOT NULL,
    goods_detail jsonb,
    client_ip character varying(64),
    terminal_no character varying(128),
    store_no character varying(32),
    error_msg character varying(500),
    mch_no character varying(64) NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    allocation boolean DEFAULT false,
    out_terminal_no character varying(64),
    qr_code character varying(64),
    error_key character varying(128),
    error_args jsonb,
    request_channel_app_id character varying(128),
    sp_app_id character varying(128),
    sub_app_id character varying(128)
);

--
-- Name: TABLE pay_normal_order; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.pay_normal_order IS '普通支付业务单容器';

--
-- Name: COLUMN pay_normal_order.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.id IS '主键';

--
-- Name: COLUMN pay_normal_order.order_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.order_no IS '平台业务单号';

--
-- Name: COLUMN pay_normal_order.biz_order_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.biz_order_no IS '商户业务单号';

--
-- Name: COLUMN pay_normal_order.source; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.source IS '订单来源';

--
-- Name: COLUMN pay_normal_order.title; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.title IS '标题';

--
-- Name: COLUMN pay_normal_order.description; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.description IS '描述';

--
-- Name: COLUMN pay_normal_order.status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.status IS '业务状态';

--
-- Name: COLUMN pay_normal_order.notify_url; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.notify_url IS '异步通知地址';

--
-- Name: COLUMN pay_normal_order.return_url; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.return_url IS '同步跳转地址';

--
-- Name: COLUMN pay_normal_order.attach; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.attach IS '商户附加参数';

--
-- Name: COLUMN pay_normal_order.expired_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.expired_time IS '业务单过期时间';

--
-- Name: COLUMN pay_normal_order.amount; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.amount IS '业务单金额';

--
-- Name: COLUMN pay_normal_order.currency; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.currency IS '币种';

--
-- Name: COLUMN pay_normal_order.channel; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.channel IS '支付通道编码';

--
-- Name: COLUMN pay_normal_order.method; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.method IS '支付方式';

--
-- Name: COLUMN pay_normal_order.limit_pay; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.limit_pay IS '限制支付类型';

--
-- Name: COLUMN pay_normal_order.product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.product IS '支付产品编码';

--
-- Name: COLUMN pay_normal_order.openid; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.openid IS '微信 openid';

--
-- Name: COLUMN pay_normal_order.auth_code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.auth_code IS '付款码';

--
-- Name: COLUMN pay_normal_order.pay_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.pay_time IS '支付成功时间';

--
-- Name: COLUMN pay_normal_order.close_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.close_time IS '关闭时间';

--
-- Name: COLUMN pay_normal_order.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN pay_normal_order.capability; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.capability IS '支付能力编码';

--
-- Name: COLUMN pay_normal_order.channel_app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.channel_app_id IS '通道应用 AppId 快照';

--
-- Name: COLUMN pay_normal_order.provider; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.provider IS '支付渠道';

--
-- Name: COLUMN pay_normal_order.buyer_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.buyer_id IS '付款用户标识';

--
-- Name: COLUMN pay_normal_order.trade_product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.trade_product IS '通道方记录的支付产品';

--
-- Name: COLUMN pay_normal_order.trade_way; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.trade_way IS '通道方记录的交易方式';

--
-- Name: COLUMN pay_normal_order.bank_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.bank_type IS '银行卡类型';

--
-- Name: COLUMN pay_normal_order.promotion_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.promotion_type IS '活动类型';

--
-- Name: COLUMN pay_normal_order.pay_body; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.pay_body IS '支付参数体';

--
-- Name: COLUMN pay_normal_order.pay_body_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.pay_body_type IS '支付参数体类型';

--
-- Name: COLUMN pay_normal_order.trans_order_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.trans_order_no IS '透传订单号';

--
-- Name: COLUMN pay_normal_order.relation_order_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.relation_order_no IS '实际上送通道的商户订单号';

--
-- Name: COLUMN pay_normal_order.extra_param; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.extra_param IS '通道附加参数';

--
-- Name: COLUMN pay_normal_order.app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.app_id IS '应用号';

--
-- Name: COLUMN pay_normal_order.goods_detail; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.goods_detail IS '订单商品明细';

--
-- Name: COLUMN pay_normal_order.client_ip; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.client_ip IS '下单客户端 IP';

--
-- Name: COLUMN pay_normal_order.terminal_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.terminal_no IS '终端设备编码';

--
-- Name: COLUMN pay_normal_order.store_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.store_no IS '门店号';

--
-- Name: COLUMN pay_normal_order.error_msg; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.error_msg IS '错误信息';

--
-- Name: COLUMN pay_normal_order.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.mch_no IS '商户编号';

--
-- Name: COLUMN pay_normal_order.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.creator IS '创建人';

--
-- Name: COLUMN pay_normal_order.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.create_time IS '创建时间';

--
-- Name: COLUMN pay_normal_order.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.last_modifier IS '最后修改人';

--
-- Name: COLUMN pay_normal_order.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN pay_normal_order.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.version IS '乐观锁版本';

--
-- Name: COLUMN pay_normal_order.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.deleted IS '逻辑删除';

--
-- Name: COLUMN pay_normal_order.allocation; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.allocation IS '是否分账订单';

--
-- Name: COLUMN pay_normal_order.out_terminal_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.out_terminal_no IS '通道侧终端号';

--
-- Name: COLUMN pay_normal_order.qr_code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.qr_code IS '码牌编码';

--
-- Name: COLUMN pay_normal_order.error_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.error_key IS '错误消息key';

--
-- Name: COLUMN pay_normal_order.error_args; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.error_args IS '错误消息参数';

--
-- Name: COLUMN pay_normal_order.request_channel_app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.request_channel_app_id IS '原支付请求通道应用标识';

--
-- Name: COLUMN pay_normal_order.sp_app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.sp_app_id IS '服务商应用标识快照';

--
-- Name: COLUMN pay_normal_order.sub_app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_normal_order.sub_app_id IS '子商户应用标识快照';

--
-- Name: pay_platform_mobile_app; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.pay_platform_mobile_app (
    id bigint NOT NULL,
    app_type character varying(20) NOT NULL,
    platform character varying(20) NOT NULL,
    app_config text,
    notify_config jsonb,
    binding_enabled boolean DEFAULT false NOT NULL,
    enabled boolean DEFAULT true NOT NULL,
    remark character varying(500),
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE pay_platform_mobile_app; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.pay_platform_mobile_app IS '平台级移动端应用配置';

--
-- Name: COLUMN pay_platform_mobile_app.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_platform_mobile_app.id IS '主键';

--
-- Name: COLUMN pay_platform_mobile_app.app_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_platform_mobile_app.app_type IS '端类型';

--
-- Name: COLUMN pay_platform_mobile_app.platform; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_platform_mobile_app.platform IS '移动平台';

--
-- Name: COLUMN pay_platform_mobile_app.app_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_platform_mobile_app.app_config IS '平台特有密钥配置';

--
-- Name: COLUMN pay_platform_mobile_app.notify_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_platform_mobile_app.notify_config IS '消息通知配置';

--
-- Name: COLUMN pay_platform_mobile_app.binding_enabled; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_platform_mobile_app.binding_enabled IS '是否启用第三方账号用户绑定';

--
-- Name: COLUMN pay_platform_mobile_app.enabled; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_platform_mobile_app.enabled IS '是否启用';

--
-- Name: COLUMN pay_platform_mobile_app.remark; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_platform_mobile_app.remark IS '备注';

--
-- Name: COLUMN pay_platform_mobile_app.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_platform_mobile_app.creator IS '创建者ID';

--
-- Name: COLUMN pay_platform_mobile_app.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_platform_mobile_app.create_time IS '创建时间';

--
-- Name: COLUMN pay_platform_mobile_app.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_platform_mobile_app.last_modifier IS '最后修改者ID';

--
-- Name: COLUMN pay_platform_mobile_app.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_platform_mobile_app.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN pay_platform_mobile_app.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_platform_mobile_app.version IS '版本号';

--
-- Name: COLUMN pay_platform_mobile_app.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_platform_mobile_app.deleted IS '逻辑删除标记';

--
-- Name: pay_refund_order; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.pay_refund_order (
    id bigint NOT NULL,
    app_id character varying(64) NOT NULL,
    refund_no character varying(100) NOT NULL,
    biz_refund_no character varying(100),
    title character varying(100),
    trade_no character varying(128) NOT NULL,
    biz_order_no character varying(128),
    out_order_no character varying(150),
    out_refund_no character varying(150),
    amount bigint NOT NULL,
    order_amount bigint,
    currency character varying(8) DEFAULT 'CNY'::character varying NOT NULL,
    reason character varying(500),
    status character varying(32) NOT NULL,
    finish_time timestamp(6) with time zone,
    channel character varying(32),
    product character varying(32),
    channel_mch_no character varying(64),
    capability character varying(64),
    channel_app_id character varying(128),
    notify_url character varying(200),
    attach character varying(500),
    client_ip character varying(64),
    store_no character varying(32),
    error_msg character varying(500),
    mch_no character varying(64) NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    trade_type character varying(32),
    relation_order_no character varying(150),
    error_key character varying(128),
    error_args jsonb,
    request_channel_app_id character varying(128),
    sp_app_id character varying(128),
    sub_app_id character varying(128)
);

--
-- Name: TABLE pay_refund_order; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.pay_refund_order IS '退款订单';

--
-- Name: COLUMN pay_refund_order.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_refund_order.id IS '主键';

--
-- Name: COLUMN pay_refund_order.app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_refund_order.app_id IS '应用号';

--
-- Name: COLUMN pay_refund_order.refund_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_refund_order.refund_no IS '退款号';

--
-- Name: COLUMN pay_refund_order.biz_refund_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_refund_order.biz_refund_no IS '商户退款号';

--
-- Name: COLUMN pay_refund_order.title; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_refund_order.title IS '标题';

--
-- Name: COLUMN pay_refund_order.trade_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_refund_order.trade_no IS '原支付资金交易号';

--
-- Name: COLUMN pay_refund_order.biz_order_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_refund_order.biz_order_no IS '商户业务订单号';

--
-- Name: COLUMN pay_refund_order.out_order_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_refund_order.out_order_no IS '通道支付订单号';

--
-- Name: COLUMN pay_refund_order.out_refund_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_refund_order.out_refund_no IS '通道退款流水号';

--
-- Name: COLUMN pay_refund_order.amount; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_refund_order.amount IS '退款金额';

--
-- Name: COLUMN pay_refund_order.order_amount; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_refund_order.order_amount IS '订单总金额';

--
-- Name: COLUMN pay_refund_order.currency; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_refund_order.currency IS '币种';

--
-- Name: COLUMN pay_refund_order.reason; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_refund_order.reason IS '退款原因';

--
-- Name: COLUMN pay_refund_order.status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_refund_order.status IS '退款状态';

--
-- Name: COLUMN pay_refund_order.finish_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_refund_order.finish_time IS '退款完成时间';

--
-- Name: COLUMN pay_refund_order.channel; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_refund_order.channel IS '支付通道';

--
-- Name: COLUMN pay_refund_order.product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_refund_order.product IS '支付产品编码';

--
-- Name: COLUMN pay_refund_order.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_refund_order.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN pay_refund_order.capability; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_refund_order.capability IS '支付能力编码';

--
-- Name: COLUMN pay_refund_order.channel_app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_refund_order.channel_app_id IS '通道应用 AppId 快照';

--
-- Name: COLUMN pay_refund_order.notify_url; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_refund_order.notify_url IS '异步通知地址';

--
-- Name: COLUMN pay_refund_order.attach; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_refund_order.attach IS '商户附加参数';

--
-- Name: COLUMN pay_refund_order.client_ip; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_refund_order.client_ip IS '客户端 IP';

--
-- Name: COLUMN pay_refund_order.store_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_refund_order.store_no IS '门店号';

--
-- Name: COLUMN pay_refund_order.error_msg; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_refund_order.error_msg IS '错误信息';

--
-- Name: COLUMN pay_refund_order.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_refund_order.mch_no IS '商户编号';

--
-- Name: COLUMN pay_refund_order.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_refund_order.creator IS '创建人';

--
-- Name: COLUMN pay_refund_order.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_refund_order.create_time IS '创建时间';

--
-- Name: COLUMN pay_refund_order.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_refund_order.last_modifier IS '最后修改人';

--
-- Name: COLUMN pay_refund_order.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_refund_order.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN pay_refund_order.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_refund_order.version IS '乐观锁版本';

--
-- Name: COLUMN pay_refund_order.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_refund_order.deleted IS '逻辑删除';

--
-- Name: COLUMN pay_refund_order.trade_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_refund_order.trade_type IS '原支付交易形态';

--
-- Name: COLUMN pay_refund_order.relation_order_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_refund_order.relation_order_no IS '实际上送通道的商户退款关联号';

--
-- Name: COLUMN pay_refund_order.error_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_refund_order.error_key IS '错误消息key';

--
-- Name: COLUMN pay_refund_order.error_args; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_refund_order.error_args IS '错误消息参数';

--
-- Name: COLUMN pay_refund_order.request_channel_app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_refund_order.request_channel_app_id IS '原支付请求通道应用标识';

--
-- Name: COLUMN pay_refund_order.sp_app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_refund_order.sp_app_id IS '服务商应用标识快照';

--
-- Name: COLUMN pay_refund_order.sub_app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_refund_order.sub_app_id IS '子商户应用标识快照';

--
-- Name: pay_risk_hit; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.pay_risk_hit (
    id bigint NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    phase character varying(16) NOT NULL,
    hit_type character varying(32) NOT NULL,
    hit_value character varying(128) NOT NULL,
    blacklist_id bigint,
    mch_no character varying(64),
    app_id character varying(64),
    trade_no character varying(128),
    order_no character varying(64),
    biz_order_no character varying(128),
    trade_type character varying(32),
    method character varying(32),
    product character varying(32),
    channel character varying(32),
    client_ip character varying(64),
    openid character varying(128),
    buyer_id character varying(128),
    scene character varying(16) DEFAULT 'unknown'::character varying NOT NULL,
    remark character varying(255),
    client_city character varying(64)
);

--
-- Name: TABLE pay_risk_hit; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.pay_risk_hit IS '支付风险命中记录';

--
-- Name: COLUMN pay_risk_hit.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_risk_hit.id IS '主键';

--
-- Name: COLUMN pay_risk_hit.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_risk_hit.creator IS '创建者ID';

--
-- Name: COLUMN pay_risk_hit.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_risk_hit.create_time IS '创建时间';

--
-- Name: COLUMN pay_risk_hit.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_risk_hit.last_modifier IS '最后修改ID';

--
-- Name: COLUMN pay_risk_hit.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_risk_hit.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN pay_risk_hit.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_risk_hit.version IS '版本号';

--
-- Name: COLUMN pay_risk_hit.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_risk_hit.deleted IS '删除标志';

--
-- Name: COLUMN pay_risk_hit.phase; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_risk_hit.phase IS '命中阶段';

--
-- Name: COLUMN pay_risk_hit.hit_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_risk_hit.hit_type IS '命中类型';

--
-- Name: COLUMN pay_risk_hit.hit_value; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_risk_hit.hit_value IS '命中值快照';

--
-- Name: COLUMN pay_risk_hit.blacklist_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_risk_hit.blacklist_id IS '关联名单 ID';

--
-- Name: COLUMN pay_risk_hit.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_risk_hit.mch_no IS '商户编号';

--
-- Name: COLUMN pay_risk_hit.app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_risk_hit.app_id IS '应用号';

--
-- Name: COLUMN pay_risk_hit.trade_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_risk_hit.trade_no IS '平台交易号';

--
-- Name: COLUMN pay_risk_hit.order_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_risk_hit.order_no IS '容器单号';

--
-- Name: COLUMN pay_risk_hit.biz_order_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_risk_hit.biz_order_no IS '商户业务单号';

--
-- Name: COLUMN pay_risk_hit.trade_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_risk_hit.trade_type IS '交易类型';

--
-- Name: COLUMN pay_risk_hit.method; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_risk_hit.method IS '支付方式';

--
-- Name: COLUMN pay_risk_hit.product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_risk_hit.product IS '支付产品';

--
-- Name: COLUMN pay_risk_hit.channel; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_risk_hit.channel IS '支付通道';

--
-- Name: COLUMN pay_risk_hit.client_ip; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_risk_hit.client_ip IS '客户端 IP 快照';

--
-- Name: COLUMN pay_risk_hit.openid; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_risk_hit.openid IS '下单 openId 快照';

--
-- Name: COLUMN pay_risk_hit.buyer_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_risk_hit.buyer_id IS '通道回写付款人标识';

--
-- Name: COLUMN pay_risk_hit.scene; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_risk_hit.scene IS '来源场景';

--
-- Name: COLUMN pay_risk_hit.remark; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_risk_hit.remark IS '备注';

--
-- Name: COLUMN pay_risk_hit.client_city; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_risk_hit.client_city IS '客户端IP归属城市';

--
-- Name: pay_route_basic_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.pay_route_basic_config (
    id bigint NOT NULL,
    strategy_id bigint NOT NULL,
    provider character varying(32) NOT NULL,
    channel_mch_no character varying(64) NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE pay_route_basic_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.pay_route_basic_config IS '支付通道路由基础模式配置';

--
-- Name: COLUMN pay_route_basic_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_route_basic_config.id IS '主键';

--
-- Name: COLUMN pay_route_basic_config.strategy_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_route_basic_config.strategy_id IS '路由策略ID';

--
-- Name: COLUMN pay_route_basic_config.provider; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_route_basic_config.provider IS '支付渠道';

--
-- Name: COLUMN pay_route_basic_config.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_route_basic_config.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN pay_route_basic_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_route_basic_config.creator IS '创建人ID';

--
-- Name: COLUMN pay_route_basic_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_route_basic_config.create_time IS '创建时间';

--
-- Name: COLUMN pay_route_basic_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_route_basic_config.last_modifier IS '最后修改人ID';

--
-- Name: COLUMN pay_route_basic_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_route_basic_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN pay_route_basic_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_route_basic_config.version IS '版本号';

--
-- Name: COLUMN pay_route_basic_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_route_basic_config.deleted IS '逻辑删除';

--
-- Name: pay_route_scene_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.pay_route_scene_config (
    id bigint NOT NULL,
    strategy_id bigint NOT NULL,
    method character varying(32) NOT NULL,
    channel_mch_no character varying(64) NOT NULL,
    capability character varying(32) NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE pay_route_scene_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.pay_route_scene_config IS '支付通道路由场景模式配置';

--
-- Name: COLUMN pay_route_scene_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_route_scene_config.id IS '主键';

--
-- Name: COLUMN pay_route_scene_config.strategy_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_route_scene_config.strategy_id IS '路由策略ID';

--
-- Name: COLUMN pay_route_scene_config.method; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_route_scene_config.method IS '支付方式编码';

--
-- Name: COLUMN pay_route_scene_config.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_route_scene_config.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN pay_route_scene_config.capability; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_route_scene_config.capability IS '支付能力编码';

--
-- Name: COLUMN pay_route_scene_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_route_scene_config.creator IS '创建人ID';

--
-- Name: COLUMN pay_route_scene_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_route_scene_config.create_time IS '创建时间';

--
-- Name: COLUMN pay_route_scene_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_route_scene_config.last_modifier IS '最后修改人ID';

--
-- Name: COLUMN pay_route_scene_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_route_scene_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN pay_route_scene_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_route_scene_config.version IS '版本号';

--
-- Name: COLUMN pay_route_scene_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_route_scene_config.deleted IS '逻辑删除';

--
-- Name: pay_route_strategy; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.pay_route_strategy (
    id bigint NOT NULL,
    app_id character varying(64) NOT NULL,
    mch_no character varying(64) NOT NULL,
    mode character varying(32),
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE pay_route_strategy; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.pay_route_strategy IS '支付通道路由策略';

--
-- Name: COLUMN pay_route_strategy.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_route_strategy.id IS '主键';

--
-- Name: COLUMN pay_route_strategy.app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_route_strategy.app_id IS '应用号';

--
-- Name: COLUMN pay_route_strategy.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_route_strategy.mch_no IS '商户编号';

--
-- Name: COLUMN pay_route_strategy.mode; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_route_strategy.mode IS '路由模式';

--
-- Name: COLUMN pay_route_strategy.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_route_strategy.creator IS '创建者ID';

--
-- Name: COLUMN pay_route_strategy.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_route_strategy.create_time IS '创建时间';

--
-- Name: COLUMN pay_route_strategy.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_route_strategy.last_modifier IS '最后修改ID';

--
-- Name: COLUMN pay_route_strategy.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_route_strategy.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN pay_route_strategy.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_route_strategy.version IS '版本号';

--
-- Name: COLUMN pay_route_strategy.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_route_strategy.deleted IS '删除标志';

--
-- Name: pay_sync_record; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.pay_sync_record (
    id bigint NOT NULL,
    mch_no character varying(64) NOT NULL,
    app_id character varying(64),
    trade_no character varying(128) NOT NULL,
    biz_trade_no character varying(64),
    out_trade_no character varying(64),
    out_trade_status character varying(32),
    trade_type character varying(32),
    product character varying(32),
    channel character varying(32),
    sync_info text,
    adjust boolean DEFAULT false NOT NULL,
    error_code character varying(128),
    error_msg character varying(300),
    client_ip character varying(64),
    creator bigint,
    create_time timestamp(6) with time zone DEFAULT now(),
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE pay_sync_record; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.pay_sync_record IS '支付同步记录';

--
-- Name: COLUMN pay_sync_record.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_sync_record.id IS '主键';

--
-- Name: COLUMN pay_sync_record.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_sync_record.mch_no IS '商户编号';

--
-- Name: COLUMN pay_sync_record.app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_sync_record.app_id IS '应用号';

--
-- Name: COLUMN pay_sync_record.trade_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_sync_record.trade_no IS '平台交易号';

--
-- Name: COLUMN pay_sync_record.biz_trade_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_sync_record.biz_trade_no IS '商户业务单号';

--
-- Name: COLUMN pay_sync_record.out_trade_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_sync_record.out_trade_no IS '通道交易号';

--
-- Name: COLUMN pay_sync_record.out_trade_status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_sync_record.out_trade_status IS '通道返回的资金状态';

--
-- Name: COLUMN pay_sync_record.trade_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_sync_record.trade_type IS '交易类型';

--
-- Name: COLUMN pay_sync_record.product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_sync_record.product IS '支付产品编码';

--
-- Name: COLUMN pay_sync_record.channel; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_sync_record.channel IS '支付通道';

--
-- Name: COLUMN pay_sync_record.sync_info; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_sync_record.sync_info IS '网关返回的同步原始报文';

--
-- Name: COLUMN pay_sync_record.adjust; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_sync_record.adjust IS '本地与通道状态不一致时是否进行了调整';

--
-- Name: COLUMN pay_sync_record.error_code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_sync_record.error_code IS '错误码';

--
-- Name: COLUMN pay_sync_record.error_msg; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_sync_record.error_msg IS '错误信息';

--
-- Name: COLUMN pay_sync_record.client_ip; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_sync_record.client_ip IS '客户端 IP';

--
-- Name: COLUMN pay_sync_record.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_sync_record.creator IS '创建人';

--
-- Name: COLUMN pay_sync_record.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_sync_record.create_time IS '创建时间';

--
-- Name: COLUMN pay_sync_record.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_sync_record.last_modifier IS '最后修改人';

--
-- Name: COLUMN pay_sync_record.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_sync_record.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN pay_sync_record.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_sync_record.version IS '乐观锁版本号';

--
-- Name: COLUMN pay_sync_record.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_sync_record.deleted IS '逻辑删除标志';

--
-- Name: pay_trade; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.pay_trade (
    id bigint NOT NULL,
    trade_no character varying(128) NOT NULL,
    trade_type character varying(32) NOT NULL,
    container_id bigint NOT NULL,
    amount bigint NOT NULL,
    currency character varying(8) DEFAULT 'CNY'::character varying NOT NULL,
    posted_amount bigint DEFAULT 0 NOT NULL,
    refundable_balance bigint DEFAULT 0 NOT NULL,
    status character varying(32) NOT NULL,
    pay_time timestamp(6) with time zone,
    close_time timestamp(6) with time zone,
    source character varying(32),
    channel_mch_no character varying(64),
    store_no character varying(32),
    out_order_no character varying(150),
    relation_order_no character varying(150),
    app_id character varying(64) NOT NULL,
    mch_no character varying(64) NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    provider character varying(32),
    title character varying(255),
    channel character varying(32),
    alloc_status character varying(32),
    allocated_amount bigint
);

--
-- Name: TABLE pay_trade; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.pay_trade IS '资金交易凭证';

--
-- Name: COLUMN pay_trade.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_trade.id IS '主键';

--
-- Name: COLUMN pay_trade.trade_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_trade.trade_no IS '资金交易号';

--
-- Name: COLUMN pay_trade.trade_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_trade.trade_type IS '交易形态';

--
-- Name: COLUMN pay_trade.container_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_trade.container_id IS '关联业务容器ID';

--
-- Name: COLUMN pay_trade.amount; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_trade.amount IS '本次交易金额';

--
-- Name: COLUMN pay_trade.currency; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_trade.currency IS '币种';

--
-- Name: COLUMN pay_trade.posted_amount; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_trade.posted_amount IS '入账金额';

--
-- Name: COLUMN pay_trade.refundable_balance; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_trade.refundable_balance IS '可退金额';

--
-- Name: COLUMN pay_trade.status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_trade.status IS '资金状态';

--
-- Name: COLUMN pay_trade.pay_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_trade.pay_time IS '支付成功时间';

--
-- Name: COLUMN pay_trade.close_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_trade.close_time IS '关闭时间';

--
-- Name: COLUMN pay_trade.source; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_trade.source IS '订单来源';

--
-- Name: COLUMN pay_trade.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_trade.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN pay_trade.store_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_trade.store_no IS '门店号';

--
-- Name: COLUMN pay_trade.out_order_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_trade.out_order_no IS '通道订单号';

--
-- Name: COLUMN pay_trade.relation_order_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_trade.relation_order_no IS '实际上送通道的商户订单号';

--
-- Name: COLUMN pay_trade.app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_trade.app_id IS '应用号';

--
-- Name: COLUMN pay_trade.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_trade.mch_no IS '商户编号';

--
-- Name: COLUMN pay_trade.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_trade.creator IS '创建人';

--
-- Name: COLUMN pay_trade.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_trade.create_time IS '创建时间';

--
-- Name: COLUMN pay_trade.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_trade.last_modifier IS '最后修改人';

--
-- Name: COLUMN pay_trade.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_trade.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN pay_trade.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_trade.version IS '乐观锁版本';

--
-- Name: COLUMN pay_trade.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_trade.deleted IS '逻辑删除';

--
-- Name: COLUMN pay_trade.provider; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_trade.provider IS '支付渠道';

--
-- Name: COLUMN pay_trade.title; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_trade.title IS '订单标题';

--
-- Name: COLUMN pay_trade.channel; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_trade.channel IS '支付通道';

--
-- Name: COLUMN pay_trade.alloc_status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_trade.alloc_status IS '分账状态';

--
-- Name: COLUMN pay_trade.allocated_amount; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_trade.allocated_amount IS '已分账累计金额';

--
-- Name: pay_transfer_order_alipay; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.pay_transfer_order_alipay (
    id bigint NOT NULL,
    transfer_no character varying(32) NOT NULL,
    biz_transfer_no character varying(100) NOT NULL,
    channel_mch_no character varying(64),
    out_transfer_no character varying(150),
    mch_no character varying(64) NOT NULL,
    amount bigint NOT NULL,
    currency character varying(8) DEFAULT 'CNY'::character varying NOT NULL,
    title character varying(100),
    reason character varying(200),
    status character varying(32) NOT NULL,
    finish_time timestamp(6) with time zone,
    notify_url character varying(200),
    attach character varying(500),
    req_time timestamp(6) with time zone,
    error_msg character varying(2048),
    payee_type character varying(32) NOT NULL,
    payee_account character varying(100) NOT NULL,
    payee_name character varying(100),
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    pay_fund_order_id character varying(64),
    report_infos text,
    transfer_scene character varying(50),
    app_id character varying(64),
    error_key character varying(128),
    error_args jsonb
);

--
-- Name: TABLE pay_transfer_order_alipay; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.pay_transfer_order_alipay IS '支付宝转账单';

--
-- Name: COLUMN pay_transfer_order_alipay.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_alipay.id IS '主键';

--
-- Name: COLUMN pay_transfer_order_alipay.transfer_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_alipay.transfer_no IS '平台转账单号';

--
-- Name: COLUMN pay_transfer_order_alipay.biz_transfer_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_alipay.biz_transfer_no IS '商户转账号';

--
-- Name: COLUMN pay_transfer_order_alipay.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_alipay.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN pay_transfer_order_alipay.out_transfer_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_alipay.out_transfer_no IS '通道转账单号';

--
-- Name: COLUMN pay_transfer_order_alipay.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_alipay.mch_no IS '商户编号';

--
-- Name: COLUMN pay_transfer_order_alipay.amount; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_alipay.amount IS '转账金额';

--
-- Name: COLUMN pay_transfer_order_alipay.currency; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_alipay.currency IS '币种';

--
-- Name: COLUMN pay_transfer_order_alipay.title; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_alipay.title IS '转账标题';

--
-- Name: COLUMN pay_transfer_order_alipay.reason; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_alipay.reason IS '转账原因/备注';

--
-- Name: COLUMN pay_transfer_order_alipay.status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_alipay.status IS '转账状态';

--
-- Name: COLUMN pay_transfer_order_alipay.finish_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_alipay.finish_time IS '转账完成时间';

--
-- Name: COLUMN pay_transfer_order_alipay.notify_url; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_alipay.notify_url IS '商户异步通知地址';

--
-- Name: COLUMN pay_transfer_order_alipay.attach; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_alipay.attach IS '商户扩展参数';

--
-- Name: COLUMN pay_transfer_order_alipay.req_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_alipay.req_time IS '请求时间';

--
-- Name: COLUMN pay_transfer_order_alipay.error_msg; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_alipay.error_msg IS '错误信息';

--
-- Name: COLUMN pay_transfer_order_alipay.payee_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_alipay.payee_type IS '收款人账号类型';

--
-- Name: COLUMN pay_transfer_order_alipay.payee_account; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_alipay.payee_account IS '收款人账号';

--
-- Name: COLUMN pay_transfer_order_alipay.payee_name; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_alipay.payee_name IS '收款人姓名';

--
-- Name: COLUMN pay_transfer_order_alipay.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_alipay.creator IS '创建人';

--
-- Name: COLUMN pay_transfer_order_alipay.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_alipay.create_time IS '创建时间';

--
-- Name: COLUMN pay_transfer_order_alipay.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_alipay.last_modifier IS '最后修改人';

--
-- Name: COLUMN pay_transfer_order_alipay.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_alipay.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN pay_transfer_order_alipay.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_alipay.version IS '乐观锁版本';

--
-- Name: COLUMN pay_transfer_order_alipay.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_alipay.deleted IS '逻辑删除';

--
-- Name: COLUMN pay_transfer_order_alipay.pay_fund_order_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_alipay.pay_fund_order_id IS '支付宝资金流水号';

--
-- Name: COLUMN pay_transfer_order_alipay.report_infos; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_alipay.report_infos IS '转账场景报备信息';

--
-- Name: COLUMN pay_transfer_order_alipay.transfer_scene; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_alipay.transfer_scene IS '转账场景标识';

--
-- Name: COLUMN pay_transfer_order_alipay.app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_alipay.app_id IS '应用ID';

--
-- Name: COLUMN pay_transfer_order_alipay.error_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_alipay.error_key IS '错误消息key';

--
-- Name: COLUMN pay_transfer_order_alipay.error_args; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_alipay.error_args IS '错误消息参数';

--
-- Name: pay_transfer_order_douyin; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.pay_transfer_order_douyin (
    id bigint NOT NULL,
    transfer_no character varying(32) NOT NULL,
    biz_transfer_no character varying(100) NOT NULL,
    channel_mch_no character varying(64),
    out_transfer_no character varying(150),
    mch_no character varying(64) NOT NULL,
    amount bigint NOT NULL,
    currency character varying(8) DEFAULT 'CNY'::character varying NOT NULL,
    title character varying(100),
    reason character varying(200),
    status character varying(32) NOT NULL,
    finish_time timestamp(6) with time zone,
    notify_url character varying(200),
    attach character varying(500),
    req_time timestamp(6) with time zone,
    error_msg character varying(2048),
    payee_type character varying(32) NOT NULL,
    payee_account character varying(100) NOT NULL,
    payee_name character varying(100),
    transfer_scene character varying(50),
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    report_infos text,
    app_id character varying(64),
    error_key character varying(128),
    error_args jsonb
);

--
-- Name: TABLE pay_transfer_order_douyin; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.pay_transfer_order_douyin IS '抖音转账单';

--
-- Name: COLUMN pay_transfer_order_douyin.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_douyin.id IS '主键';

--
-- Name: COLUMN pay_transfer_order_douyin.transfer_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_douyin.transfer_no IS '平台转账单号';

--
-- Name: COLUMN pay_transfer_order_douyin.biz_transfer_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_douyin.biz_transfer_no IS '商户转账号';

--
-- Name: COLUMN pay_transfer_order_douyin.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_douyin.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN pay_transfer_order_douyin.out_transfer_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_douyin.out_transfer_no IS '通道转账单号';

--
-- Name: COLUMN pay_transfer_order_douyin.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_douyin.mch_no IS '商户编号';

--
-- Name: COLUMN pay_transfer_order_douyin.amount; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_douyin.amount IS '转账金额';

--
-- Name: COLUMN pay_transfer_order_douyin.currency; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_douyin.currency IS '币种';

--
-- Name: COLUMN pay_transfer_order_douyin.title; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_douyin.title IS '转账标题';

--
-- Name: COLUMN pay_transfer_order_douyin.reason; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_douyin.reason IS '转账原因/备注';

--
-- Name: COLUMN pay_transfer_order_douyin.status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_douyin.status IS '转账状态';

--
-- Name: COLUMN pay_transfer_order_douyin.finish_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_douyin.finish_time IS '转账完成时间';

--
-- Name: COLUMN pay_transfer_order_douyin.notify_url; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_douyin.notify_url IS '商户异步通知地址';

--
-- Name: COLUMN pay_transfer_order_douyin.attach; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_douyin.attach IS '商户扩展参数';

--
-- Name: COLUMN pay_transfer_order_douyin.req_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_douyin.req_time IS '请求时间';

--
-- Name: COLUMN pay_transfer_order_douyin.error_msg; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_douyin.error_msg IS '错误信息';

--
-- Name: COLUMN pay_transfer_order_douyin.payee_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_douyin.payee_type IS '收款人账号类型';

--
-- Name: COLUMN pay_transfer_order_douyin.payee_account; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_douyin.payee_account IS '收款人账号';

--
-- Name: COLUMN pay_transfer_order_douyin.payee_name; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_douyin.payee_name IS '收款人姓名';

--
-- Name: COLUMN pay_transfer_order_douyin.transfer_scene; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_douyin.transfer_scene IS '转账场景标识';

--
-- Name: COLUMN pay_transfer_order_douyin.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_douyin.creator IS '创建人';

--
-- Name: COLUMN pay_transfer_order_douyin.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_douyin.create_time IS '创建时间';

--
-- Name: COLUMN pay_transfer_order_douyin.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_douyin.last_modifier IS '最后修改人';

--
-- Name: COLUMN pay_transfer_order_douyin.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_douyin.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN pay_transfer_order_douyin.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_douyin.version IS '乐观锁版本';

--
-- Name: COLUMN pay_transfer_order_douyin.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_douyin.deleted IS '逻辑删除';

--
-- Name: COLUMN pay_transfer_order_douyin.report_infos; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_douyin.report_infos IS '转账场景报备信息';

--
-- Name: COLUMN pay_transfer_order_douyin.app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_douyin.app_id IS '应用ID';

--
-- Name: COLUMN pay_transfer_order_douyin.error_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_douyin.error_key IS '错误消息key';

--
-- Name: COLUMN pay_transfer_order_douyin.error_args; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_douyin.error_args IS '错误消息参数';

--
-- Name: pay_transfer_order_wechat; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.pay_transfer_order_wechat (
    id bigint NOT NULL,
    transfer_no character varying(32) NOT NULL,
    biz_transfer_no character varying(100) NOT NULL,
    channel_mch_no character varying(64),
    out_transfer_no character varying(150),
    mch_no character varying(64) NOT NULL,
    amount bigint NOT NULL,
    currency character varying(8) DEFAULT 'CNY'::character varying NOT NULL,
    title character varying(100),
    reason character varying(200),
    status character varying(32) NOT NULL,
    finish_time timestamp(6) with time zone,
    notify_url character varying(200),
    attach character varying(500),
    req_time timestamp(6) with time zone,
    error_msg character varying(2048),
    payee_openid character varying(100) NOT NULL,
    transfer_scene character varying(50),
    transfer_body character varying(2000),
    user_name character varying(100),
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    wx_app_id character varying(64),
    app_id character varying(64),
    report_infos text,
    error_key character varying(128),
    error_args jsonb
);

--
-- Name: TABLE pay_transfer_order_wechat; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.pay_transfer_order_wechat IS '微信转账单';

--
-- Name: COLUMN pay_transfer_order_wechat.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_wechat.id IS '主键';

--
-- Name: COLUMN pay_transfer_order_wechat.transfer_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_wechat.transfer_no IS '平台转账单号';

--
-- Name: COLUMN pay_transfer_order_wechat.biz_transfer_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_wechat.biz_transfer_no IS '商户转账号';

--
-- Name: COLUMN pay_transfer_order_wechat.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_wechat.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN pay_transfer_order_wechat.out_transfer_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_wechat.out_transfer_no IS '通道转账单号';

--
-- Name: COLUMN pay_transfer_order_wechat.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_wechat.mch_no IS '商户编号';

--
-- Name: COLUMN pay_transfer_order_wechat.amount; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_wechat.amount IS '转账金额';

--
-- Name: COLUMN pay_transfer_order_wechat.currency; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_wechat.currency IS '币种';

--
-- Name: COLUMN pay_transfer_order_wechat.title; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_wechat.title IS '转账标题';

--
-- Name: COLUMN pay_transfer_order_wechat.reason; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_wechat.reason IS '转账原因/备注';

--
-- Name: COLUMN pay_transfer_order_wechat.status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_wechat.status IS '转账状态';

--
-- Name: COLUMN pay_transfer_order_wechat.finish_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_wechat.finish_time IS '转账完成时间';

--
-- Name: COLUMN pay_transfer_order_wechat.notify_url; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_wechat.notify_url IS '商户异步通知地址';

--
-- Name: COLUMN pay_transfer_order_wechat.attach; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_wechat.attach IS '商户扩展参数';

--
-- Name: COLUMN pay_transfer_order_wechat.req_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_wechat.req_time IS '请求时间';

--
-- Name: COLUMN pay_transfer_order_wechat.error_msg; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_wechat.error_msg IS '错误信息';

--
-- Name: COLUMN pay_transfer_order_wechat.payee_openid; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_wechat.payee_openid IS '收款人微信 openid';

--
-- Name: COLUMN pay_transfer_order_wechat.transfer_scene; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_wechat.transfer_scene IS '转账场景';

--
-- Name: COLUMN pay_transfer_order_wechat.transfer_body; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_wechat.transfer_body IS '拉起转账确认参数';

--
-- Name: COLUMN pay_transfer_order_wechat.user_name; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_wechat.user_name IS '收款人姓名';

--
-- Name: COLUMN pay_transfer_order_wechat.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_wechat.creator IS '创建人';

--
-- Name: COLUMN pay_transfer_order_wechat.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_wechat.create_time IS '创建时间';

--
-- Name: COLUMN pay_transfer_order_wechat.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_wechat.last_modifier IS '最后修改人';

--
-- Name: COLUMN pay_transfer_order_wechat.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_wechat.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN pay_transfer_order_wechat.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_wechat.version IS '乐观锁版本';

--
-- Name: COLUMN pay_transfer_order_wechat.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_wechat.deleted IS '逻辑删除';

--
-- Name: COLUMN pay_transfer_order_wechat.wx_app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_wechat.wx_app_id IS '转账发起应用AppId';

--
-- Name: COLUMN pay_transfer_order_wechat.app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_wechat.app_id IS '应用ID';

--
-- Name: COLUMN pay_transfer_order_wechat.report_infos; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_wechat.report_infos IS '转账场景报备信息';

--
-- Name: COLUMN pay_transfer_order_wechat.error_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_wechat.error_key IS '错误消息key';

--
-- Name: COLUMN pay_transfer_order_wechat.error_args; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_order_wechat.error_args IS '错误消息参数';

--
-- Name: pay_transfer_trade; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.pay_transfer_trade (
    id bigint NOT NULL,
    trade_no character varying(128) NOT NULL,
    biz_transfer_no character varying(100),
    container_id bigint NOT NULL,
    container_channel character varying(32) NOT NULL,
    channel character varying(32),
    provider character varying(32),
    amount bigint NOT NULL,
    currency character varying(8) DEFAULT 'CNY'::character varying NOT NULL,
    status character varying(32) NOT NULL,
    out_transfer_no character varying(150),
    relation_no character varying(150),
    finish_time timestamp(6) with time zone,
    title character varying(100),
    mch_no character varying(64) NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    app_id character varying(64)
);

--
-- Name: TABLE pay_transfer_trade; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.pay_transfer_trade IS '转账资金凭证';

--
-- Name: COLUMN pay_transfer_trade.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_trade.id IS '主键';

--
-- Name: COLUMN pay_transfer_trade.trade_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_trade.trade_no IS '平台转账交易号';

--
-- Name: COLUMN pay_transfer_trade.biz_transfer_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_trade.biz_transfer_no IS '商户转账号';

--
-- Name: COLUMN pay_transfer_trade.container_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_trade.container_id IS '关联通道转账单ID';

--
-- Name: COLUMN pay_transfer_trade.container_channel; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_trade.container_channel IS '所属通道';

--
-- Name: COLUMN pay_transfer_trade.channel; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_trade.channel IS '通道编码';

--
-- Name: COLUMN pay_transfer_trade.provider; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_trade.provider IS '钱包渠道';

--
-- Name: COLUMN pay_transfer_trade.amount; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_trade.amount IS '转账金额';

--
-- Name: COLUMN pay_transfer_trade.currency; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_trade.currency IS '币种';

--
-- Name: COLUMN pay_transfer_trade.status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_trade.status IS '转账状态';

--
-- Name: COLUMN pay_transfer_trade.out_transfer_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_trade.out_transfer_no IS '通道转账单号';

--
-- Name: COLUMN pay_transfer_trade.relation_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_trade.relation_no IS '实际上送通道的商户转账号';

--
-- Name: COLUMN pay_transfer_trade.finish_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_trade.finish_time IS '转账完成时间';

--
-- Name: COLUMN pay_transfer_trade.title; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_trade.title IS '转账标题';

--
-- Name: COLUMN pay_transfer_trade.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_trade.mch_no IS '商户编号';

--
-- Name: COLUMN pay_transfer_trade.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_trade.creator IS '创建人';

--
-- Name: COLUMN pay_transfer_trade.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_trade.create_time IS '创建时间';

--
-- Name: COLUMN pay_transfer_trade.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_trade.last_modifier IS '最后修改人';

--
-- Name: COLUMN pay_transfer_trade.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_trade.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN pay_transfer_trade.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_trade.version IS '乐观锁版本';

--
-- Name: COLUMN pay_transfer_trade.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_trade.deleted IS '逻辑删除';

--
-- Name: COLUMN pay_transfer_trade.app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.pay_transfer_trade.app_id IS '应用ID';

--
-- Name: sand_direct_key_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.sand_direct_key_config (
    id bigint NOT NULL,
    mch_no character varying(64),
    channel_mch_no character varying(64),
    mid character varying(64),
    merchant_cert_pfx text,
    merchant_cert_password text,
    sand_cert text,
    market_product character varying(16),
    sandbox boolean DEFAULT false,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE sand_direct_key_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.sand_direct_key_config IS '杉德直连配置';

--
-- Name: COLUMN sand_direct_key_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sand_direct_key_config.id IS '主键';

--
-- Name: COLUMN sand_direct_key_config.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sand_direct_key_config.mch_no IS '商户编号';

--
-- Name: COLUMN sand_direct_key_config.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sand_direct_key_config.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN sand_direct_key_config.mid; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sand_direct_key_config.mid IS '杉德商户编号';

--
-- Name: COLUMN sand_direct_key_config.merchant_cert_pfx; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sand_direct_key_config.merchant_cert_pfx IS '商户证书 pfx';

--
-- Name: COLUMN sand_direct_key_config.merchant_cert_password; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sand_direct_key_config.merchant_cert_password IS '商户私钥证书密码';

--
-- Name: COLUMN sand_direct_key_config.sand_cert; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sand_direct_key_config.sand_cert IS '杉德平台公钥证书';

--
-- Name: COLUMN sand_direct_key_config.market_product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sand_direct_key_config.market_product IS '市场产品编码';

--
-- Name: COLUMN sand_direct_key_config.sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sand_direct_key_config.sandbox IS '是否沙箱环境';

--
-- Name: COLUMN sand_direct_key_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sand_direct_key_config.creator IS '创建者ID';

--
-- Name: COLUMN sand_direct_key_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sand_direct_key_config.create_time IS '创建时间';

--
-- Name: COLUMN sand_direct_key_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sand_direct_key_config.last_modifier IS '最后修改者ID';

--
-- Name: COLUMN sand_direct_key_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sand_direct_key_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN sand_direct_key_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sand_direct_key_config.version IS '版本号';

--
-- Name: COLUMN sand_direct_key_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sand_direct_key_config.deleted IS '删除标志';

--
-- Name: sheng_isv_channel_merchant; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.sheng_isv_channel_merchant (
    id bigint NOT NULL,
    mch_no character varying(64) NOT NULL,
    channel_mch_no character varying(64) NOT NULL,
    product character varying(32),
    sub_mch_id character varying(16) NOT NULL,
    sdp_app_id character varying(32),
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE sheng_isv_channel_merchant; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.sheng_isv_channel_merchant IS '盛付通服务商子商户绑定';

--
-- Name: COLUMN sheng_isv_channel_merchant.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sheng_isv_channel_merchant.id IS '主键';

--
-- Name: COLUMN sheng_isv_channel_merchant.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sheng_isv_channel_merchant.mch_no IS '商户编号';

--
-- Name: COLUMN sheng_isv_channel_merchant.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sheng_isv_channel_merchant.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN sheng_isv_channel_merchant.product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sheng_isv_channel_merchant.product IS '产品编码';

--
-- Name: COLUMN sheng_isv_channel_merchant.sub_mch_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sheng_isv_channel_merchant.sub_mch_id IS '子商户号';

--
-- Name: COLUMN sheng_isv_channel_merchant.sdp_app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sheng_isv_channel_merchant.sdp_app_id IS '盛付通AppId';

--
-- Name: COLUMN sheng_isv_channel_merchant.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sheng_isv_channel_merchant.creator IS '创建人ID';

--
-- Name: COLUMN sheng_isv_channel_merchant.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sheng_isv_channel_merchant.create_time IS '创建时间';

--
-- Name: COLUMN sheng_isv_channel_merchant.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sheng_isv_channel_merchant.last_modifier IS '最后修改人ID';

--
-- Name: COLUMN sheng_isv_channel_merchant.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sheng_isv_channel_merchant.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN sheng_isv_channel_merchant.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sheng_isv_channel_merchant.version IS '乐观锁版本号';

--
-- Name: COLUMN sheng_isv_channel_merchant.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sheng_isv_channel_merchant.deleted IS '逻辑删除标志';

--
-- Name: sheng_isv_key_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.sheng_isv_key_config (
    id bigint NOT NULL,
    product character varying(32) NOT NULL,
    sheng_mch_id character varying(16),
    merchant_private_key text,
    shengpay_public_key text,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE sheng_isv_key_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.sheng_isv_key_config IS '盛付通服务商密钥配置';

--
-- Name: COLUMN sheng_isv_key_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sheng_isv_key_config.id IS '主键';

--
-- Name: COLUMN sheng_isv_key_config.product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sheng_isv_key_config.product IS '产品编码';

--
-- Name: COLUMN sheng_isv_key_config.sheng_mch_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sheng_isv_key_config.sheng_mch_id IS '服务商商户号';

--
-- Name: COLUMN sheng_isv_key_config.merchant_private_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sheng_isv_key_config.merchant_private_key IS '服务商私钥';

--
-- Name: COLUMN sheng_isv_key_config.shengpay_public_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sheng_isv_key_config.shengpay_public_key IS '盛付通验签公钥';

--
-- Name: COLUMN sheng_isv_key_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sheng_isv_key_config.creator IS '创建人ID';

--
-- Name: COLUMN sheng_isv_key_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sheng_isv_key_config.create_time IS '创建时间';

--
-- Name: COLUMN sheng_isv_key_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sheng_isv_key_config.last_modifier IS '最后修改人ID';

--
-- Name: COLUMN sheng_isv_key_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sheng_isv_key_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN sheng_isv_key_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sheng_isv_key_config.version IS '乐观锁版本号';

--
-- Name: COLUMN sheng_isv_key_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sheng_isv_key_config.deleted IS '逻辑删除标志';

--
-- Name: sheng_key_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.sheng_key_config (
    id bigint NOT NULL,
    mch_no character varying(64) NOT NULL,
    channel_mch_no character varying(64) NOT NULL,
    sheng_mch_id character varying(16),
    sdp_app_id character varying(32),
    merchant_private_key text,
    shengpay_public_key text,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE sheng_key_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.sheng_key_config IS '盛付通通道密钥配置';

--
-- Name: COLUMN sheng_key_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sheng_key_config.id IS '主键';

--
-- Name: COLUMN sheng_key_config.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sheng_key_config.mch_no IS '商户编号';

--
-- Name: COLUMN sheng_key_config.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sheng_key_config.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN sheng_key_config.sheng_mch_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sheng_key_config.sheng_mch_id IS '盛付通商户号';

--
-- Name: COLUMN sheng_key_config.sdp_app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sheng_key_config.sdp_app_id IS '盛付通AppId';

--
-- Name: COLUMN sheng_key_config.merchant_private_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sheng_key_config.merchant_private_key IS '商户私钥';

--
-- Name: COLUMN sheng_key_config.shengpay_public_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sheng_key_config.shengpay_public_key IS '盛付通验签公钥';

--
-- Name: COLUMN sheng_key_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sheng_key_config.creator IS '创建人ID';

--
-- Name: COLUMN sheng_key_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sheng_key_config.create_time IS '创建时间';

--
-- Name: COLUMN sheng_key_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sheng_key_config.last_modifier IS '最后修改人ID';

--
-- Name: COLUMN sheng_key_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sheng_key_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN sheng_key_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sheng_key_config.version IS '乐观锁版本号';

--
-- Name: COLUMN sheng_key_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.sheng_key_config.deleted IS '逻辑删除标志';

--
-- Name: shouqianba_direct_key_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.shouqianba_direct_key_config (
    id bigint NOT NULL,
    mch_no character varying(64),
    channel_mch_no character varying(64),
    terminal_sn character varying(64),
    terminal_key text,
    operator character varying(32),
    sandbox boolean DEFAULT false,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE shouqianba_direct_key_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.shouqianba_direct_key_config IS '收钱吧直连配置';

--
-- Name: COLUMN shouqianba_direct_key_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.shouqianba_direct_key_config.id IS '主键';

--
-- Name: COLUMN shouqianba_direct_key_config.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.shouqianba_direct_key_config.mch_no IS '商户编号';

--
-- Name: COLUMN shouqianba_direct_key_config.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.shouqianba_direct_key_config.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN shouqianba_direct_key_config.terminal_sn; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.shouqianba_direct_key_config.terminal_sn IS '收钱吧终端号';

--
-- Name: COLUMN shouqianba_direct_key_config.terminal_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.shouqianba_direct_key_config.terminal_key IS '收钱吧终端密钥';

--
-- Name: COLUMN shouqianba_direct_key_config.operator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.shouqianba_direct_key_config.operator IS '操作员';

--
-- Name: COLUMN shouqianba_direct_key_config.sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.shouqianba_direct_key_config.sandbox IS '是否沙箱环境';

--
-- Name: COLUMN shouqianba_direct_key_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.shouqianba_direct_key_config.creator IS '创建者ID';

--
-- Name: COLUMN shouqianba_direct_key_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.shouqianba_direct_key_config.create_time IS '创建时间';

--
-- Name: COLUMN shouqianba_direct_key_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.shouqianba_direct_key_config.last_modifier IS '最后修改者ID';

--
-- Name: COLUMN shouqianba_direct_key_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.shouqianba_direct_key_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN shouqianba_direct_key_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.shouqianba_direct_key_config.version IS '版本号';

--
-- Name: COLUMN shouqianba_direct_key_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.shouqianba_direct_key_config.deleted IS '删除标志';

--
-- Name: starter_audit_login_log; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.starter_audit_login_log (
    id bigint NOT NULL,
    user_id bigint,
    account character varying(200),
    login boolean DEFAULT false,
    client character varying(100),
    login_type character varying(100),
    ip character varying(100),
    login_location character varying(200),
    browser character varying(200),
    os character varying(200),
    msg character varying(500),
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0,
    deleted boolean DEFAULT false NOT NULL,
    login_time timestamp with time zone,
    terminal character varying(16)
);

--
-- Name: TABLE starter_audit_login_log; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.starter_audit_login_log IS '登录日志';

--
-- Name: COLUMN starter_audit_login_log.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_login_log.id IS '主键';

--
-- Name: COLUMN starter_audit_login_log.user_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_login_log.user_id IS '用户ID';

--
-- Name: COLUMN starter_audit_login_log.account; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_login_log.account IS '用户账号';

--
-- Name: COLUMN starter_audit_login_log.login; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_login_log.login IS '登录成功状态';

--
-- Name: COLUMN starter_audit_login_log.client; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_login_log.client IS '登录终端';

--
-- Name: COLUMN starter_audit_login_log.login_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_login_log.login_type IS '登录方式';

--
-- Name: COLUMN starter_audit_login_log.ip; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_login_log.ip IS '登录IP地址';

--
-- Name: COLUMN starter_audit_login_log.login_location; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_login_log.login_location IS '登录地点';

--
-- Name: COLUMN starter_audit_login_log.browser; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_login_log.browser IS '浏览器类型';

--
-- Name: COLUMN starter_audit_login_log.os; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_login_log.os IS '操作系统';

--
-- Name: COLUMN starter_audit_login_log.msg; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_login_log.msg IS '提示消息';

--
-- Name: COLUMN starter_audit_login_log.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_login_log.creator IS '创建者ID';

--
-- Name: COLUMN starter_audit_login_log.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_login_log.create_time IS '创建时间';

--
-- Name: COLUMN starter_audit_login_log.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_login_log.last_modifier IS '最后修改ID';

--
-- Name: COLUMN starter_audit_login_log.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_login_log.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN starter_audit_login_log.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_login_log.version IS '版本号';

--
-- Name: COLUMN starter_audit_login_log.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_login_log.deleted IS '删除标志';

--
-- Name: COLUMN starter_audit_login_log.login_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_login_log.login_time IS '访问时间';

--
-- Name: COLUMN starter_audit_login_log.terminal; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_login_log.terminal IS '登录终端类型';

--
-- Name: starter_audit_operate_log; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.starter_audit_operate_log (
    id bigint NOT NULL,
    title character varying(200),
    operate_id bigint,
    account character varying(200),
    client character varying(100),
    browser character varying(200),
    os character varying(200),
    business_type character varying(100),
    method character varying(200),
    request_method character varying(20),
    operate_url character varying(500),
    operate_ip character varying(100),
    operate_location character varying(200),
    operate_param jsonb,
    operate_return jsonb,
    success boolean DEFAULT false,
    error_msg character varying(1000),
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0,
    deleted boolean DEFAULT false NOT NULL,
    operate_time timestamp with time zone
);

--
-- Name: TABLE starter_audit_operate_log; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.starter_audit_operate_log IS '操作日志';

--
-- Name: COLUMN starter_audit_operate_log.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_operate_log.id IS '主键';

--
-- Name: COLUMN starter_audit_operate_log.title; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_operate_log.title IS '操作模块';

--
-- Name: COLUMN starter_audit_operate_log.operate_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_operate_log.operate_id IS '操作人员ID';

--
-- Name: COLUMN starter_audit_operate_log.account; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_operate_log.account IS '操作人员账号';

--
-- Name: COLUMN starter_audit_operate_log.client; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_operate_log.client IS '终端编码';

--
-- Name: COLUMN starter_audit_operate_log.browser; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_operate_log.browser IS '浏览器类型';

--
-- Name: COLUMN starter_audit_operate_log.os; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_operate_log.os IS '操作系统';

--
-- Name: COLUMN starter_audit_operate_log.business_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_operate_log.business_type IS '业务类型';

--
-- Name: COLUMN starter_audit_operate_log.method; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_operate_log.method IS '请求方法';

--
-- Name: COLUMN starter_audit_operate_log.request_method; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_operate_log.request_method IS '请求方式';

--
-- Name: COLUMN starter_audit_operate_log.operate_url; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_operate_log.operate_url IS '请求URL';

--
-- Name: COLUMN starter_audit_operate_log.operate_ip; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_operate_log.operate_ip IS '操作IP';

--
-- Name: COLUMN starter_audit_operate_log.operate_location; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_operate_log.operate_location IS '操作地点';

--
-- Name: COLUMN starter_audit_operate_log.operate_param; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_operate_log.operate_param IS '请求参数';

--
-- Name: COLUMN starter_audit_operate_log.operate_return; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_operate_log.operate_return IS '返回参数';

--
-- Name: COLUMN starter_audit_operate_log.success; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_operate_log.success IS '操作状态';

--
-- Name: COLUMN starter_audit_operate_log.error_msg; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_operate_log.error_msg IS '错误消息';

--
-- Name: COLUMN starter_audit_operate_log.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_operate_log.creator IS '创建者ID';

--
-- Name: COLUMN starter_audit_operate_log.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_operate_log.create_time IS '创建时间';

--
-- Name: COLUMN starter_audit_operate_log.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_operate_log.last_modifier IS '最后修改ID';

--
-- Name: COLUMN starter_audit_operate_log.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_operate_log.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN starter_audit_operate_log.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_operate_log.version IS '版本号';

--
-- Name: COLUMN starter_audit_operate_log.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_operate_log.deleted IS '删除标志';

--
-- Name: COLUMN starter_audit_operate_log.operate_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_operate_log.operate_time IS '操作时间';

--
-- Name: starter_audit_unipay_log; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.starter_audit_unipay_log (
    id bigint NOT NULL,
    mch_no character varying(64),
    api_path character varying(256),
    api_title character varying(64),
    request_method character varying(16),
    client_ip character varying(64),
    request_ip character varying(64),
    request_location character varying(128),
    success boolean,
    error_code integer,
    error_msg character varying(512),
    duration_ms bigint,
    trace_id character varying(64),
    req_param jsonb,
    res_body jsonb,
    operate_time timestamp(6) with time zone,
    req_id character varying(64)
);

--
-- Name: TABLE starter_audit_unipay_log; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.starter_audit_unipay_log IS '统一支付接口审计日志';

--
-- Name: COLUMN starter_audit_unipay_log.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_unipay_log.id IS '主键';

--
-- Name: COLUMN starter_audit_unipay_log.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_unipay_log.mch_no IS '商户编号';

--
-- Name: COLUMN starter_audit_unipay_log.api_path; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_unipay_log.api_path IS '接口路径';

--
-- Name: COLUMN starter_audit_unipay_log.api_title; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_unipay_log.api_title IS '接口标题';

--
-- Name: COLUMN starter_audit_unipay_log.request_method; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_unipay_log.request_method IS 'HTTP方法';

--
-- Name: COLUMN starter_audit_unipay_log.client_ip; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_unipay_log.client_ip IS '商户入参声明的客户端IP';

--
-- Name: COLUMN starter_audit_unipay_log.request_ip; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_unipay_log.request_ip IS '真实接入IP';

--
-- Name: COLUMN starter_audit_unipay_log.request_location; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_unipay_log.request_location IS '接入IP归属地';

--
-- Name: COLUMN starter_audit_unipay_log.success; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_unipay_log.success IS '是否成功';

--
-- Name: COLUMN starter_audit_unipay_log.error_code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_unipay_log.error_code IS '业务错误码';

--
-- Name: COLUMN starter_audit_unipay_log.error_msg; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_unipay_log.error_msg IS '错误信息';

--
-- Name: COLUMN starter_audit_unipay_log.duration_ms; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_unipay_log.duration_ms IS '耗时毫秒';

--
-- Name: COLUMN starter_audit_unipay_log.trace_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_unipay_log.trace_id IS '链路追踪ID';

--
-- Name: COLUMN starter_audit_unipay_log.req_param; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_unipay_log.req_param IS '请求参数';

--
-- Name: COLUMN starter_audit_unipay_log.res_body; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_unipay_log.res_body IS '响应体';

--
-- Name: COLUMN starter_audit_unipay_log.operate_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_unipay_log.operate_time IS '操作时间UTC';

--
-- Name: COLUMN starter_audit_unipay_log.req_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_audit_unipay_log.req_id IS '请求ID';

--
-- Name: starter_platform_file_record; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.starter_platform_file_record (
    id bigint NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0,
    deleted boolean DEFAULT false NOT NULL,
    size bigint,
    filename character varying(128),
    original_filename character varying(255),
    path character varying(255),
    ext character varying(16),
    content_type character varying(255),
    access_type character varying(16),
    biz_type character varying(32),
    status character varying(32),
    remark character varying(255)
);

--
-- Name: TABLE starter_platform_file_record; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.starter_platform_file_record IS '平台文件记录表';

--
-- Name: COLUMN starter_platform_file_record.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_platform_file_record.id IS '主键';

--
-- Name: COLUMN starter_platform_file_record.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_platform_file_record.creator IS '创建人';

--
-- Name: COLUMN starter_platform_file_record.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_platform_file_record.create_time IS '创建时间';

--
-- Name: COLUMN starter_platform_file_record.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_platform_file_record.last_modifier IS '最后修改人';

--
-- Name: COLUMN starter_platform_file_record.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_platform_file_record.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN starter_platform_file_record.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_platform_file_record.version IS '乐观锁';

--
-- Name: COLUMN starter_platform_file_record.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_platform_file_record.deleted IS '逻辑删除';

--
-- Name: COLUMN starter_platform_file_record.size; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_platform_file_record.size IS '文件大小';

--
-- Name: COLUMN starter_platform_file_record.filename; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_platform_file_record.filename IS '文件名称';

--
-- Name: COLUMN starter_platform_file_record.original_filename; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_platform_file_record.original_filename IS '原始文件名';

--
-- Name: COLUMN starter_platform_file_record.path; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_platform_file_record.path IS '存储路径';

--
-- Name: COLUMN starter_platform_file_record.ext; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_platform_file_record.ext IS '文件扩展名';

--
-- Name: COLUMN starter_platform_file_record.content_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_platform_file_record.content_type IS 'MIME类型';

--
-- Name: COLUMN starter_platform_file_record.access_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_platform_file_record.access_type IS '访问类型';

--
-- Name: COLUMN starter_platform_file_record.biz_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_platform_file_record.biz_type IS '业务分类';

--
-- Name: COLUMN starter_platform_file_record.status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_platform_file_record.status IS '上传状态';

--
-- Name: COLUMN starter_platform_file_record.remark; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.starter_platform_file_record.remark IS '备注';

--
-- Name: stripe_channel_merchant; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.stripe_channel_merchant (
    id bigint NOT NULL,
    mch_no character varying(64) NOT NULL,
    channel_mch_no character varying(64) NOT NULL,
    product character varying(32),
    account_id character varying(64),
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE stripe_channel_merchant; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.stripe_channel_merchant IS 'Stripe 直连通道商户绑定';

--
-- Name: COLUMN stripe_channel_merchant.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.stripe_channel_merchant.id IS '主键';

--
-- Name: COLUMN stripe_channel_merchant.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.stripe_channel_merchant.mch_no IS '商户编号';

--
-- Name: COLUMN stripe_channel_merchant.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.stripe_channel_merchant.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN stripe_channel_merchant.product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.stripe_channel_merchant.product IS '所属支付产品';

--
-- Name: COLUMN stripe_channel_merchant.account_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.stripe_channel_merchant.account_id IS 'Stripe 账户 ID';

--
-- Name: COLUMN stripe_channel_merchant.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.stripe_channel_merchant.creator IS '创建人';

--
-- Name: COLUMN stripe_channel_merchant.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.stripe_channel_merchant.create_time IS '创建时间';

--
-- Name: COLUMN stripe_channel_merchant.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.stripe_channel_merchant.last_modifier IS '最后修改人';

--
-- Name: COLUMN stripe_channel_merchant.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.stripe_channel_merchant.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN stripe_channel_merchant.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.stripe_channel_merchant.version IS '乐观锁版本号';

--
-- Name: COLUMN stripe_channel_merchant.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.stripe_channel_merchant.deleted IS '逻辑删除标志';

--
-- Name: stripe_key_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.stripe_key_config (
    id bigint NOT NULL,
    mch_no character varying(64) NOT NULL,
    channel_mch_no character varying(64) NOT NULL,
    secret_key text,
    publishable_key text,
    webhook_secret text,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE stripe_key_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.stripe_key_config IS 'Stripe 直连密钥配置';

--
-- Name: COLUMN stripe_key_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.stripe_key_config.id IS '主键';

--
-- Name: COLUMN stripe_key_config.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.stripe_key_config.mch_no IS '商户编号';

--
-- Name: COLUMN stripe_key_config.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.stripe_key_config.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN stripe_key_config.secret_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.stripe_key_config.secret_key IS '私密密钥';

--
-- Name: COLUMN stripe_key_config.publishable_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.stripe_key_config.publishable_key IS '可发布密钥';

--
-- Name: COLUMN stripe_key_config.webhook_secret; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.stripe_key_config.webhook_secret IS 'Webhook 签名密钥';

--
-- Name: COLUMN stripe_key_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.stripe_key_config.creator IS '创建人';

--
-- Name: COLUMN stripe_key_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.stripe_key_config.create_time IS '创建时间';

--
-- Name: COLUMN stripe_key_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.stripe_key_config.last_modifier IS '最后修改人';

--
-- Name: COLUMN stripe_key_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.stripe_key_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN stripe_key_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.stripe_key_config.version IS '乐观锁版本号';

--
-- Name: COLUMN stripe_key_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.stripe_key_config.deleted IS '逻辑删除标志';

--
-- Name: system_dict; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.system_dict (
    id bigint NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0,
    deleted boolean DEFAULT false NOT NULL,
    name character varying(255),
    dict_type character varying(255),
    code character varying(255),
    remark character varying(500),
    enable boolean,
    internal boolean,
    i18n_key character varying(200)
);

--
-- Name: TABLE system_dict; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.system_dict IS '字典表';

--
-- Name: COLUMN system_dict.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_dict.id IS '主键';

--
-- Name: COLUMN system_dict.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_dict.creator IS '创建者ID';

--
-- Name: COLUMN system_dict.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_dict.create_time IS '创建时间';

--
-- Name: COLUMN system_dict.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_dict.last_modifier IS '最后修改者ID';

--
-- Name: COLUMN system_dict.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_dict.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN system_dict.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_dict.version IS '版本号';

--
-- Name: COLUMN system_dict.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_dict.deleted IS '删除标志';

--
-- Name: COLUMN system_dict.name; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_dict.name IS '名称';

--
-- Name: COLUMN system_dict.dict_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_dict.dict_type IS '字典类型';

--
-- Name: COLUMN system_dict.code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_dict.code IS '编码';

--
-- Name: COLUMN system_dict.remark; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_dict.remark IS '备注';

--
-- Name: COLUMN system_dict.enable; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_dict.enable IS '是否启用';

--
-- Name: COLUMN system_dict.internal; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_dict.internal IS '是否内置';

--
-- Name: COLUMN system_dict.i18n_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_dict.i18n_key IS '国际化key';

--
-- Name: system_dict_item; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.system_dict_item (
    id bigint NOT NULL,
    dict_id bigint NOT NULL,
    dict_code character varying(100) NOT NULL,
    code character varying(100) NOT NULL,
    sort_no integer,
    enable boolean DEFAULT true,
    remark character varying(500),
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0,
    deleted boolean DEFAULT false NOT NULL,
    i18n_key character varying(200)
);

--
-- Name: TABLE system_dict_item; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.system_dict_item IS '字典项';

--
-- Name: COLUMN system_dict_item.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_dict_item.id IS '主键';

--
-- Name: COLUMN system_dict_item.dict_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_dict_item.dict_id IS '字典ID';

--
-- Name: COLUMN system_dict_item.dict_code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_dict_item.dict_code IS '字典编码';

--
-- Name: COLUMN system_dict_item.code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_dict_item.code IS '字典项编码';

--
-- Name: COLUMN system_dict_item.sort_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_dict_item.sort_no IS '字典项排序';

--
-- Name: COLUMN system_dict_item.enable; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_dict_item.enable IS '是否启用';

--
-- Name: COLUMN system_dict_item.remark; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_dict_item.remark IS '备注';

--
-- Name: COLUMN system_dict_item.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_dict_item.creator IS '创建者ID';

--
-- Name: COLUMN system_dict_item.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_dict_item.create_time IS '创建时间';

--
-- Name: COLUMN system_dict_item.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_dict_item.last_modifier IS '最后修改ID';

--
-- Name: COLUMN system_dict_item.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_dict_item.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN system_dict_item.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_dict_item.version IS '版本号';

--
-- Name: COLUMN system_dict_item.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_dict_item.deleted IS '删除标志';

--
-- Name: COLUMN system_dict_item.i18n_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_dict_item.i18n_key IS '国际化key';

--
-- Name: system_job_run; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.system_job_run (
    id bigint NOT NULL,
    job_code character varying(128) NOT NULL,
    node character varying(128) NOT NULL,
    status character varying(32) NOT NULL,
    start_time timestamp(6) with time zone NOT NULL,
    end_time timestamp(6) with time zone,
    duration_ms bigint,
    error_msg character varying(256)
);

--
-- Name: TABLE system_job_run; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.system_job_run IS '定时任务运行台账';

--
-- Name: COLUMN system_job_run.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_job_run.id IS '运行记录主键';

--
-- Name: COLUMN system_job_run.job_code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_job_run.job_code IS '任务编码';

--
-- Name: COLUMN system_job_run.node; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_job_run.node IS '执行节点';

--
-- Name: COLUMN system_job_run.status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_job_run.status IS '运行状态';

--
-- Name: COLUMN system_job_run.start_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_job_run.start_time IS '开始时间';

--
-- Name: COLUMN system_job_run.end_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_job_run.end_time IS '结束时间';

--
-- Name: COLUMN system_job_run.duration_ms; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_job_run.duration_ms IS '耗时毫秒';

--
-- Name: COLUMN system_job_run.error_msg; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_job_run.error_msg IS '脱敏失败原因';

--
-- Name: system_platform_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.system_platform_config (
    id bigint NOT NULL,
    config_type character varying(50) NOT NULL,
    config_name character varying(100),
    config_data jsonb,
    description character varying(500),
    enabled boolean DEFAULT true,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE system_platform_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.system_platform_config IS '系统平台统一配置';

--
-- Name: COLUMN system_platform_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_platform_config.id IS '主键';

--
-- Name: COLUMN system_platform_config.config_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_platform_config.config_type IS '配置类型';

--
-- Name: COLUMN system_platform_config.config_name; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_platform_config.config_name IS '配置名称';

--
-- Name: COLUMN system_platform_config.config_data; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_platform_config.config_data IS '配置数据JSON格式';

--
-- Name: COLUMN system_platform_config.description; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_platform_config.description IS '配置描述';

--
-- Name: COLUMN system_platform_config.enabled; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_platform_config.enabled IS '是否启用';

--
-- Name: COLUMN system_platform_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_platform_config.creator IS '创建者ID';

--
-- Name: COLUMN system_platform_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_platform_config.create_time IS '创建时间';

--
-- Name: COLUMN system_platform_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_platform_config.last_modifier IS '最后修改ID';

--
-- Name: COLUMN system_platform_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_platform_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN system_platform_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_platform_config.version IS '版本号';

--
-- Name: COLUMN system_platform_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_platform_config.deleted IS '删除标志';

--
-- Name: system_platform_encrypt_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.system_platform_encrypt_config (
    id bigint NOT NULL,
    config_type character varying(50) NOT NULL,
    config_name character varying(100),
    config_data text,
    description character varying(500),
    enabled boolean DEFAULT true,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE system_platform_encrypt_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.system_platform_encrypt_config IS '系统平台加密配置表';

--
-- Name: COLUMN system_platform_encrypt_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_platform_encrypt_config.id IS '主键';

--
-- Name: COLUMN system_platform_encrypt_config.config_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_platform_encrypt_config.config_type IS '配置类型';

--
-- Name: COLUMN system_platform_encrypt_config.config_name; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_platform_encrypt_config.config_name IS '配置名称';

--
-- Name: COLUMN system_platform_encrypt_config.config_data; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_platform_encrypt_config.config_data IS '配置数据';

--
-- Name: COLUMN system_platform_encrypt_config.description; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_platform_encrypt_config.description IS '配置描述';

--
-- Name: COLUMN system_platform_encrypt_config.enabled; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_platform_encrypt_config.enabled IS '是否启用';

--
-- Name: COLUMN system_platform_encrypt_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_platform_encrypt_config.creator IS '创建者';

--
-- Name: COLUMN system_platform_encrypt_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_platform_encrypt_config.create_time IS '创建时间';

--
-- Name: COLUMN system_platform_encrypt_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_platform_encrypt_config.last_modifier IS '最后修改者';

--
-- Name: COLUMN system_platform_encrypt_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_platform_encrypt_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN system_platform_encrypt_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_platform_encrypt_config.version IS '版本号';

--
-- Name: COLUMN system_platform_encrypt_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_platform_encrypt_config.deleted IS '是否删除';

--
-- Name: system_sensitive_word; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.system_sensitive_word (
    id bigint NOT NULL,
    word character varying(64) NOT NULL,
    category character varying(32),
    match_mode character varying(16) DEFAULT 'contains'::character varying NOT NULL,
    level character varying(16) DEFAULT 'reject'::character varying,
    status character varying(32) NOT NULL,
    remark character varying(255),
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE system_sensitive_word; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.system_sensitive_word IS '敏感词词库';

--
-- Name: COLUMN system_sensitive_word.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_sensitive_word.id IS '主键';

--
-- Name: COLUMN system_sensitive_word.word; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_sensitive_word.word IS '敏感词原文';

--
-- Name: COLUMN system_sensitive_word.category; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_sensitive_word.category IS '分类';

--
-- Name: COLUMN system_sensitive_word.match_mode; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_sensitive_word.match_mode IS '匹配模式';

--
-- Name: COLUMN system_sensitive_word.level; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_sensitive_word.level IS '处理级别';

--
-- Name: COLUMN system_sensitive_word.status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_sensitive_word.status IS '状态';

--
-- Name: COLUMN system_sensitive_word.remark; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_sensitive_word.remark IS '备注';

--
-- Name: COLUMN system_sensitive_word.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_sensitive_word.creator IS '创建者ID';

--
-- Name: COLUMN system_sensitive_word.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_sensitive_word.create_time IS '创建时间';

--
-- Name: COLUMN system_sensitive_word.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_sensitive_word.last_modifier IS '最后修改者ID';

--
-- Name: COLUMN system_sensitive_word.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_sensitive_word.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN system_sensitive_word.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_sensitive_word.version IS '版本号';

--
-- Name: COLUMN system_sensitive_word.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_sensitive_word.deleted IS '删除标志';

--
-- Name: system_sensitive_word_hit; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.system_sensitive_word_hit (
    id bigint NOT NULL,
    word_id bigint,
    hit_word character varying(64) NOT NULL,
    content_preview character varying(200),
    scene character varying(32) NOT NULL,
    source character varying(32),
    mch_no character varying(64),
    app_id character varying(64),
    operator_id bigint,
    client_ip character varying(64),
    request_path character varying(255),
    remark character varying(255),
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE system_sensitive_word_hit; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.system_sensitive_word_hit IS '敏感词命中记录';

--
-- Name: COLUMN system_sensitive_word_hit.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_sensitive_word_hit.id IS '主键';

--
-- Name: COLUMN system_sensitive_word_hit.word_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_sensitive_word_hit.word_id IS '关联词库ID';

--
-- Name: COLUMN system_sensitive_word_hit.hit_word; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_sensitive_word_hit.hit_word IS '命中词快照';

--
-- Name: COLUMN system_sensitive_word_hit.content_preview; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_sensitive_word_hit.content_preview IS '原文摘要';

--
-- Name: COLUMN system_sensitive_word_hit.scene; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_sensitive_word_hit.scene IS '场景';

--
-- Name: COLUMN system_sensitive_word_hit.source; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_sensitive_word_hit.source IS '来源';

--
-- Name: COLUMN system_sensitive_word_hit.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_sensitive_word_hit.mch_no IS '商户编号';

--
-- Name: COLUMN system_sensitive_word_hit.app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_sensitive_word_hit.app_id IS '应用号';

--
-- Name: COLUMN system_sensitive_word_hit.operator_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_sensitive_word_hit.operator_id IS '操作人用户ID';

--
-- Name: COLUMN system_sensitive_word_hit.client_ip; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_sensitive_word_hit.client_ip IS '客户端IP';

--
-- Name: COLUMN system_sensitive_word_hit.request_path; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_sensitive_word_hit.request_path IS '请求路径';

--
-- Name: COLUMN system_sensitive_word_hit.remark; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_sensitive_word_hit.remark IS '备注';

--
-- Name: COLUMN system_sensitive_word_hit.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_sensitive_word_hit.creator IS '创建者ID';

--
-- Name: COLUMN system_sensitive_word_hit.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_sensitive_word_hit.create_time IS '创建时间';

--
-- Name: COLUMN system_sensitive_word_hit.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_sensitive_word_hit.last_modifier IS '最后修改者ID';

--
-- Name: COLUMN system_sensitive_word_hit.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_sensitive_word_hit.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN system_sensitive_word_hit.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_sensitive_word_hit.version IS '版本号';

--
-- Name: COLUMN system_sensitive_word_hit.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.system_sensitive_word_hit.deleted IS '删除标志';

--
-- Name: umfpay_direct_key_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.umfpay_direct_key_config (
    id bigint NOT NULL,
    mch_no character varying(64),
    channel_mch_no character varying(64),
    mer_id character varying(64),
    merchant_private_key text,
    platform_public_key text,
    sandbox boolean DEFAULT false,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE umfpay_direct_key_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.umfpay_direct_key_config IS '联动优势直连配置';

--
-- Name: COLUMN umfpay_direct_key_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.umfpay_direct_key_config.id IS '主键';

--
-- Name: COLUMN umfpay_direct_key_config.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.umfpay_direct_key_config.mch_no IS '商户编号';

--
-- Name: COLUMN umfpay_direct_key_config.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.umfpay_direct_key_config.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN umfpay_direct_key_config.mer_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.umfpay_direct_key_config.mer_id IS '联动优势商户号';

--
-- Name: COLUMN umfpay_direct_key_config.merchant_private_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.umfpay_direct_key_config.merchant_private_key IS '商户私钥';

--
-- Name: COLUMN umfpay_direct_key_config.platform_public_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.umfpay_direct_key_config.platform_public_key IS '联动优势平台公钥';

--
-- Name: COLUMN umfpay_direct_key_config.sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.umfpay_direct_key_config.sandbox IS '是否沙箱环境';

--
-- Name: COLUMN umfpay_direct_key_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.umfpay_direct_key_config.creator IS '创建者ID';

--
-- Name: COLUMN umfpay_direct_key_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.umfpay_direct_key_config.create_time IS '创建时间';

--
-- Name: COLUMN umfpay_direct_key_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.umfpay_direct_key_config.last_modifier IS '最后修改者ID';

--
-- Name: COLUMN umfpay_direct_key_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.umfpay_direct_key_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN umfpay_direct_key_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.umfpay_direct_key_config.version IS '版本号';

--
-- Name: COLUMN umfpay_direct_key_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.umfpay_direct_key_config.deleted IS '删除标志';

--
-- Name: ums_direct_key_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ums_direct_key_config (
    id bigint NOT NULL,
    mch_no character varying(64) NOT NULL,
    channel_mch_no character varying(64) NOT NULL,
    ums_app_id character varying(128),
    app_key text,
    secret_key text,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    merchant_no character varying(64),
    terminal_no character varying(64),
    sandbox boolean DEFAULT false
);

--
-- Name: TABLE ums_direct_key_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.ums_direct_key_config IS '银联商务直连密钥配置';

--
-- Name: COLUMN ums_direct_key_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ums_direct_key_config.id IS '主键';

--
-- Name: COLUMN ums_direct_key_config.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ums_direct_key_config.mch_no IS '商户编号';

--
-- Name: COLUMN ums_direct_key_config.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ums_direct_key_config.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN ums_direct_key_config.ums_app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ums_direct_key_config.ums_app_id IS '银联商务应用 AppId';

--
-- Name: COLUMN ums_direct_key_config.app_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ums_direct_key_config.app_key IS '应用密钥';

--
-- Name: COLUMN ums_direct_key_config.secret_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ums_direct_key_config.secret_key IS '通讯密钥';

--
-- Name: COLUMN ums_direct_key_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ums_direct_key_config.creator IS '创建人ID';

--
-- Name: COLUMN ums_direct_key_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ums_direct_key_config.create_time IS '创建时间';

--
-- Name: COLUMN ums_direct_key_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ums_direct_key_config.last_modifier IS '最后修改人ID';

--
-- Name: COLUMN ums_direct_key_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ums_direct_key_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN ums_direct_key_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ums_direct_key_config.version IS '乐观锁版本号';

--
-- Name: COLUMN ums_direct_key_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ums_direct_key_config.deleted IS '逻辑删除标志';

--
-- Name: COLUMN ums_direct_key_config.merchant_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ums_direct_key_config.merchant_no IS '银联商务商户号';

--
-- Name: COLUMN ums_direct_key_config.terminal_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ums_direct_key_config.terminal_no IS '终端号';

--
-- Name: COLUMN ums_direct_key_config.sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ums_direct_key_config.sandbox IS '是否沙箱环境';

--
-- Name: union_key_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.union_key_config (
    id bigint NOT NULL,
    mch_no character varying(64) NOT NULL,
    channel_mch_no character varying(64) NOT NULL,
    mer_id character varying(64),
    sign_type character varying(32),
    cert_sign boolean DEFAULT true,
    key_private_cert text,
    key_private_cert_pwd character varying(256),
    acp_middle_cert text,
    acp_root_cert text,
    sandbox boolean DEFAULT false,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE union_key_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.union_key_config IS '云闪付密钥配置';

--
-- Name: COLUMN union_key_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.union_key_config.id IS '主键';

--
-- Name: COLUMN union_key_config.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.union_key_config.mch_no IS '商户编号';

--
-- Name: COLUMN union_key_config.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.union_key_config.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN union_key_config.mer_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.union_key_config.mer_id IS '银联商户号';

--
-- Name: COLUMN union_key_config.sign_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.union_key_config.sign_type IS '签名类型';

--
-- Name: COLUMN union_key_config.cert_sign; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.union_key_config.cert_sign IS '是否证书签名';

--
-- Name: COLUMN union_key_config.key_private_cert; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.union_key_config.key_private_cert IS '应用私钥证书';

--
-- Name: COLUMN union_key_config.key_private_cert_pwd; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.union_key_config.key_private_cert_pwd IS '私钥证书密码';

--
-- Name: COLUMN union_key_config.acp_middle_cert; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.union_key_config.acp_middle_cert IS '中级证书';

--
-- Name: COLUMN union_key_config.acp_root_cert; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.union_key_config.acp_root_cert IS '根证书';

--
-- Name: COLUMN union_key_config.sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.union_key_config.sandbox IS '是否沙箱环境';

--
-- Name: COLUMN union_key_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.union_key_config.creator IS '创建人ID';

--
-- Name: COLUMN union_key_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.union_key_config.create_time IS '创建时间';

--
-- Name: COLUMN union_key_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.union_key_config.last_modifier IS '最后修改人ID';

--
-- Name: COLUMN union_key_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.union_key_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN union_key_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.union_key_config.version IS '乐观锁版本号';

--
-- Name: COLUMN union_key_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.union_key_config.deleted IS '逻辑删除标志';

--
-- Name: vbill_isv_channel_merchant; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.vbill_isv_channel_merchant (
    id bigint NOT NULL,
    mch_no character varying(64) NOT NULL,
    channel_mch_no character varying(64) NOT NULL,
    product character varying(32) NOT NULL,
    vbill_mch_no character varying(64) NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0,
    deleted boolean DEFAULT false NOT NULL,
    sandbox boolean DEFAULT false
);

--
-- Name: TABLE vbill_isv_channel_merchant; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.vbill_isv_channel_merchant IS '随行付通道商户绑定';

--
-- Name: COLUMN vbill_isv_channel_merchant.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.vbill_isv_channel_merchant.id IS '主键';

--
-- Name: COLUMN vbill_isv_channel_merchant.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.vbill_isv_channel_merchant.mch_no IS '平台商户编号';

--
-- Name: COLUMN vbill_isv_channel_merchant.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.vbill_isv_channel_merchant.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN vbill_isv_channel_merchant.product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.vbill_isv_channel_merchant.product IS '所属支付产品';

--
-- Name: COLUMN vbill_isv_channel_merchant.vbill_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.vbill_isv_channel_merchant.vbill_mch_no IS '天阙商户号';

--
-- Name: COLUMN vbill_isv_channel_merchant.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.vbill_isv_channel_merchant.creator IS '创建者ID';

--
-- Name: COLUMN vbill_isv_channel_merchant.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.vbill_isv_channel_merchant.create_time IS '创建时间';

--
-- Name: COLUMN vbill_isv_channel_merchant.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.vbill_isv_channel_merchant.last_modifier IS '最后修改者ID';

--
-- Name: COLUMN vbill_isv_channel_merchant.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.vbill_isv_channel_merchant.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN vbill_isv_channel_merchant.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.vbill_isv_channel_merchant.version IS '版本号';

--
-- Name: COLUMN vbill_isv_channel_merchant.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.vbill_isv_channel_merchant.deleted IS '删除标志';

--
-- Name: COLUMN vbill_isv_channel_merchant.sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.vbill_isv_channel_merchant.sandbox IS '是否沙箱环境商户';

--
-- Name: vbill_isv_key_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.vbill_isv_key_config (
    id bigint NOT NULL,
    product character varying(32) NOT NULL,
    org_id character varying(64),
    public_key text,
    private_key text,
    sandbox boolean DEFAULT false,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE vbill_isv_key_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.vbill_isv_key_config IS '随行付服务商密钥配置';

--
-- Name: COLUMN vbill_isv_key_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.vbill_isv_key_config.id IS '主键';

--
-- Name: COLUMN vbill_isv_key_config.product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.vbill_isv_key_config.product IS '支付产品编码';

--
-- Name: COLUMN vbill_isv_key_config.org_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.vbill_isv_key_config.org_id IS '天阙合作机构ID';

--
-- Name: COLUMN vbill_isv_key_config.public_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.vbill_isv_key_config.public_key IS '天阙RSA公钥';

--
-- Name: COLUMN vbill_isv_key_config.private_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.vbill_isv_key_config.private_key IS '商户RSA私钥';

--
-- Name: COLUMN vbill_isv_key_config.sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.vbill_isv_key_config.sandbox IS '是否沙箱环境';

--
-- Name: COLUMN vbill_isv_key_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.vbill_isv_key_config.creator IS '创建者ID';

--
-- Name: COLUMN vbill_isv_key_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.vbill_isv_key_config.create_time IS '创建时间';

--
-- Name: COLUMN vbill_isv_key_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.vbill_isv_key_config.last_modifier IS '最后修改者ID';

--
-- Name: COLUMN vbill_isv_key_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.vbill_isv_key_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN vbill_isv_key_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.vbill_isv_key_config.version IS '版本号';

--
-- Name: COLUMN vbill_isv_key_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.vbill_isv_key_config.deleted IS '删除标志';

--
-- Name: wechat_direct_alloc_receiver; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.wechat_direct_alloc_receiver (
    id bigint NOT NULL,
    mch_no character varying(64) NOT NULL,
    channel_mch_no character varying(64) NOT NULL,
    receiver_type character varying(32) NOT NULL,
    receiver_account character varying(256) NOT NULL,
    account_hash character varying(64) NOT NULL,
    receiver_name character varying(256),
    relation_type character varying(32) NOT NULL,
    custom_relation character varying(64),
    channel_app_id character varying(64) NOT NULL,
    status character varying(32) NOT NULL,
    error_msg text,
    bind_time timestamp(6) with time zone,
    unbind_time timestamp(6) with time zone,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    alias character varying(50)
);

--
-- Name: TABLE wechat_direct_alloc_receiver; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.wechat_direct_alloc_receiver IS '微信直连分账接收方';

--
-- Name: COLUMN wechat_direct_alloc_receiver.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_direct_alloc_receiver.id IS '主键';

--
-- Name: COLUMN wechat_direct_alloc_receiver.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_direct_alloc_receiver.mch_no IS '商户编号';

--
-- Name: COLUMN wechat_direct_alloc_receiver.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_direct_alloc_receiver.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN wechat_direct_alloc_receiver.receiver_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_direct_alloc_receiver.receiver_type IS '接收方类型';

--
-- Name: COLUMN wechat_direct_alloc_receiver.receiver_account; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_direct_alloc_receiver.receiver_account IS '接收方账号';

--
-- Name: COLUMN wechat_direct_alloc_receiver.account_hash; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_direct_alloc_receiver.account_hash IS '接收方账号SHA-256哈希';

--
-- Name: COLUMN wechat_direct_alloc_receiver.receiver_name; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_direct_alloc_receiver.receiver_name IS '接收方名称';

--
-- Name: COLUMN wechat_direct_alloc_receiver.relation_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_direct_alloc_receiver.relation_type IS '分账关系类型';

--
-- Name: COLUMN wechat_direct_alloc_receiver.custom_relation; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_direct_alloc_receiver.custom_relation IS '自定义分账关系名';

--
-- Name: COLUMN wechat_direct_alloc_receiver.channel_app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_direct_alloc_receiver.channel_app_id IS '绑定时所用商户微信应用appid';

--
-- Name: COLUMN wechat_direct_alloc_receiver.status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_direct_alloc_receiver.status IS '绑定状态';

--
-- Name: COLUMN wechat_direct_alloc_receiver.error_msg; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_direct_alloc_receiver.error_msg IS '最近一次绑定/解绑失败原因';

--
-- Name: COLUMN wechat_direct_alloc_receiver.bind_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_direct_alloc_receiver.bind_time IS '绑定成功时间';

--
-- Name: COLUMN wechat_direct_alloc_receiver.unbind_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_direct_alloc_receiver.unbind_time IS '解绑成功时间';

--
-- Name: COLUMN wechat_direct_alloc_receiver.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_direct_alloc_receiver.creator IS '创建人';

--
-- Name: COLUMN wechat_direct_alloc_receiver.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_direct_alloc_receiver.create_time IS '创建时间';

--
-- Name: COLUMN wechat_direct_alloc_receiver.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_direct_alloc_receiver.last_modifier IS '最后修改人';

--
-- Name: COLUMN wechat_direct_alloc_receiver.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_direct_alloc_receiver.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN wechat_direct_alloc_receiver.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_direct_alloc_receiver.version IS '乐观锁版本号';

--
-- Name: COLUMN wechat_direct_alloc_receiver.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_direct_alloc_receiver.deleted IS '逻辑删除标志';

--
-- Name: COLUMN wechat_direct_alloc_receiver.alias; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_direct_alloc_receiver.alias IS '接收方别名';

--
-- Name: wechat_direct_channel_merchant; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.wechat_direct_channel_merchant (
    id bigint NOT NULL,
    mch_no character varying(64) NOT NULL,
    channel_mch_no character varying(64) NOT NULL,
    product character varying(32) NOT NULL,
    wx_mch_id character varying(32),
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    transfer_scene character varying(50)
);

--
-- Name: TABLE wechat_direct_channel_merchant; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.wechat_direct_channel_merchant IS '微信直连通道商户绑定';

--
-- Name: COLUMN wechat_direct_channel_merchant.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_direct_channel_merchant.id IS '主键';

--
-- Name: COLUMN wechat_direct_channel_merchant.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_direct_channel_merchant.mch_no IS '商户编号';

--
-- Name: COLUMN wechat_direct_channel_merchant.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_direct_channel_merchant.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN wechat_direct_channel_merchant.product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_direct_channel_merchant.product IS '所属支付产品';

--
-- Name: COLUMN wechat_direct_channel_merchant.wx_mch_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_direct_channel_merchant.wx_mch_id IS '微信直连商户号';

--
-- Name: COLUMN wechat_direct_channel_merchant.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_direct_channel_merchant.creator IS '创建人';

--
-- Name: COLUMN wechat_direct_channel_merchant.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_direct_channel_merchant.create_time IS '创建时间';

--
-- Name: COLUMN wechat_direct_channel_merchant.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_direct_channel_merchant.last_modifier IS '最后修改人';

--
-- Name: COLUMN wechat_direct_channel_merchant.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_direct_channel_merchant.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN wechat_direct_channel_merchant.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_direct_channel_merchant.version IS '乐观锁版本号';

--
-- Name: COLUMN wechat_direct_channel_merchant.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_direct_channel_merchant.deleted IS '逻辑删除标志';

--
-- Name: COLUMN wechat_direct_channel_merchant.transfer_scene; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_direct_channel_merchant.transfer_scene IS '转账场景ID';

--
-- Name: wechat_direct_key_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.wechat_direct_key_config (
    id bigint NOT NULL,
    mch_no character varying(64) NOT NULL,
    channel_mch_no character varying(64) NOT NULL,
    api_key_v3 text,
    public_key text,
    public_key_id character varying(128),
    private_key text,
    private_cert text,
    cert_serial_no character varying(128),
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    api_host_url character varying(512)
);

--
-- Name: TABLE wechat_direct_key_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.wechat_direct_key_config IS '微信直连密钥配置';

--
-- Name: COLUMN wechat_direct_key_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_direct_key_config.id IS '主键';

--
-- Name: COLUMN wechat_direct_key_config.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_direct_key_config.mch_no IS '商户编号';

--
-- Name: COLUMN wechat_direct_key_config.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_direct_key_config.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN wechat_direct_key_config.api_key_v3; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_direct_key_config.api_key_v3 IS 'APIv3密钥';

--
-- Name: COLUMN wechat_direct_key_config.public_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_direct_key_config.public_key IS '支付公钥';

--
-- Name: COLUMN wechat_direct_key_config.public_key_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_direct_key_config.public_key_id IS '支付公钥ID';

--
-- Name: COLUMN wechat_direct_key_config.private_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_direct_key_config.private_key IS '商户私钥';

--
-- Name: COLUMN wechat_direct_key_config.private_cert; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_direct_key_config.private_cert IS '商户证书';

--
-- Name: COLUMN wechat_direct_key_config.cert_serial_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_direct_key_config.cert_serial_no IS '证书序列号';

--
-- Name: COLUMN wechat_direct_key_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_direct_key_config.creator IS '创建人';

--
-- Name: COLUMN wechat_direct_key_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_direct_key_config.create_time IS '创建时间';

--
-- Name: COLUMN wechat_direct_key_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_direct_key_config.last_modifier IS '最后修改人';

--
-- Name: COLUMN wechat_direct_key_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_direct_key_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN wechat_direct_key_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_direct_key_config.version IS '乐观锁版本号';

--
-- Name: COLUMN wechat_direct_key_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_direct_key_config.deleted IS '逻辑删除标志';

--
-- Name: COLUMN wechat_direct_key_config.api_host_url; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_direct_key_config.api_host_url IS 'API域名';

--
-- Name: wechat_isv_alloc_receiver; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.wechat_isv_alloc_receiver (
    id bigint NOT NULL,
    mch_no character varying(64) NOT NULL,
    channel_mch_no character varying(64) NOT NULL,
    receiver_type character varying(32) NOT NULL,
    receiver_account character varying(256) NOT NULL,
    account_hash character varying(64) NOT NULL,
    receiver_name character varying(256),
    relation_type character varying(32) NOT NULL,
    custom_relation character varying(64),
    sp_app_id character varying(64) NOT NULL,
    sub_app_id character varying(64),
    status character varying(32) NOT NULL,
    error_msg text,
    bind_time timestamp(6) with time zone,
    unbind_time timestamp(6) with time zone,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    alias character varying(50)
);

--
-- Name: TABLE wechat_isv_alloc_receiver; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.wechat_isv_alloc_receiver IS '微信服务商分账接收方';

--
-- Name: COLUMN wechat_isv_alloc_receiver.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_isv_alloc_receiver.id IS '主键';

--
-- Name: COLUMN wechat_isv_alloc_receiver.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_isv_alloc_receiver.mch_no IS '商户编号';

--
-- Name: COLUMN wechat_isv_alloc_receiver.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_isv_alloc_receiver.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN wechat_isv_alloc_receiver.receiver_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_isv_alloc_receiver.receiver_type IS '接收方类型';

--
-- Name: COLUMN wechat_isv_alloc_receiver.receiver_account; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_isv_alloc_receiver.receiver_account IS '接收方账号';

--
-- Name: COLUMN wechat_isv_alloc_receiver.account_hash; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_isv_alloc_receiver.account_hash IS '接收方账号SHA-256哈希';

--
-- Name: COLUMN wechat_isv_alloc_receiver.receiver_name; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_isv_alloc_receiver.receiver_name IS '接收方名称';

--
-- Name: COLUMN wechat_isv_alloc_receiver.relation_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_isv_alloc_receiver.relation_type IS '分账关系类型';

--
-- Name: COLUMN wechat_isv_alloc_receiver.custom_relation; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_isv_alloc_receiver.custom_relation IS '自定义分账关系名';

--
-- Name: COLUMN wechat_isv_alloc_receiver.sp_app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_isv_alloc_receiver.sp_app_id IS '绑定时所用服务商应用appid';

--
-- Name: COLUMN wechat_isv_alloc_receiver.sub_app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_isv_alloc_receiver.sub_app_id IS '子商户appid';

--
-- Name: COLUMN wechat_isv_alloc_receiver.status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_isv_alloc_receiver.status IS '绑定状态';

--
-- Name: COLUMN wechat_isv_alloc_receiver.error_msg; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_isv_alloc_receiver.error_msg IS '最近一次绑定/解绑失败原因';

--
-- Name: COLUMN wechat_isv_alloc_receiver.bind_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_isv_alloc_receiver.bind_time IS '绑定成功时间';

--
-- Name: COLUMN wechat_isv_alloc_receiver.unbind_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_isv_alloc_receiver.unbind_time IS '解绑成功时间';

--
-- Name: COLUMN wechat_isv_alloc_receiver.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_isv_alloc_receiver.creator IS '创建人';

--
-- Name: COLUMN wechat_isv_alloc_receiver.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_isv_alloc_receiver.create_time IS '创建时间';

--
-- Name: COLUMN wechat_isv_alloc_receiver.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_isv_alloc_receiver.last_modifier IS '最后修改人';

--
-- Name: COLUMN wechat_isv_alloc_receiver.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_isv_alloc_receiver.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN wechat_isv_alloc_receiver.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_isv_alloc_receiver.version IS '乐观锁版本号';

--
-- Name: COLUMN wechat_isv_alloc_receiver.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_isv_alloc_receiver.deleted IS '逻辑删除标志';

--
-- Name: COLUMN wechat_isv_alloc_receiver.alias; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_isv_alloc_receiver.alias IS '接收方别名';

--
-- Name: wechat_isv_channel_merchant; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.wechat_isv_channel_merchant (
    id bigint NOT NULL,
    mch_no character varying(64) NOT NULL,
    channel_mch_no character varying(64) NOT NULL,
    product character varying(32) NOT NULL,
    sub_mch_id character varying(32),
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE wechat_isv_channel_merchant; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.wechat_isv_channel_merchant IS '微信服务商通道商户绑定';

--
-- Name: COLUMN wechat_isv_channel_merchant.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_isv_channel_merchant.id IS '主键';

--
-- Name: COLUMN wechat_isv_channel_merchant.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_isv_channel_merchant.mch_no IS '商户编号';

--
-- Name: COLUMN wechat_isv_channel_merchant.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_isv_channel_merchant.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN wechat_isv_channel_merchant.product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_isv_channel_merchant.product IS '所属支付产品';

--
-- Name: COLUMN wechat_isv_channel_merchant.sub_mch_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_isv_channel_merchant.sub_mch_id IS '微信特约商户号';

--
-- Name: COLUMN wechat_isv_channel_merchant.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_isv_channel_merchant.creator IS '创建人';

--
-- Name: COLUMN wechat_isv_channel_merchant.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_isv_channel_merchant.create_time IS '创建时间';

--
-- Name: COLUMN wechat_isv_channel_merchant.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_isv_channel_merchant.last_modifier IS '最后修改人';

--
-- Name: COLUMN wechat_isv_channel_merchant.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_isv_channel_merchant.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN wechat_isv_channel_merchant.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_isv_channel_merchant.version IS '乐观锁版本号';

--
-- Name: COLUMN wechat_isv_channel_merchant.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_isv_channel_merchant.deleted IS '逻辑删除标志';

--
-- Name: wechat_isv_key_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.wechat_isv_key_config (
    id bigint NOT NULL,
    product character varying(32),
    wx_mch_id character varying(32),
    api_key_v3 text,
    public_key text,
    public_key_id character varying(128),
    private_key text,
    private_cert text,
    cert_serial_no character varying(128),
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    api_host_url character varying(512)
);

--
-- Name: TABLE wechat_isv_key_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.wechat_isv_key_config IS '微信服务商密钥配置';

--
-- Name: COLUMN wechat_isv_key_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_isv_key_config.id IS '主键';

--
-- Name: COLUMN wechat_isv_key_config.product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_isv_key_config.product IS '产品编码';

--
-- Name: COLUMN wechat_isv_key_config.wx_mch_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_isv_key_config.wx_mch_id IS '微信服务商商户号';

--
-- Name: COLUMN wechat_isv_key_config.api_key_v3; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_isv_key_config.api_key_v3 IS 'APIv3密钥';

--
-- Name: COLUMN wechat_isv_key_config.public_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_isv_key_config.public_key IS '支付公钥';

--
-- Name: COLUMN wechat_isv_key_config.public_key_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_isv_key_config.public_key_id IS '支付公钥ID';

--
-- Name: COLUMN wechat_isv_key_config.private_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_isv_key_config.private_key IS '商户私钥';

--
-- Name: COLUMN wechat_isv_key_config.private_cert; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_isv_key_config.private_cert IS '商户证书';

--
-- Name: COLUMN wechat_isv_key_config.cert_serial_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_isv_key_config.cert_serial_no IS '证书序列号';

--
-- Name: COLUMN wechat_isv_key_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_isv_key_config.creator IS '创建人';

--
-- Name: COLUMN wechat_isv_key_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_isv_key_config.create_time IS '创建时间';

--
-- Name: COLUMN wechat_isv_key_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_isv_key_config.last_modifier IS '最后修改人';

--
-- Name: COLUMN wechat_isv_key_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_isv_key_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN wechat_isv_key_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_isv_key_config.version IS '乐观锁版本号';

--
-- Name: COLUMN wechat_isv_key_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_isv_key_config.deleted IS '逻辑删除标志';

--
-- Name: COLUMN wechat_isv_key_config.api_host_url; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_isv_key_config.api_host_url IS 'API域名';

--
-- Name: wechat_transfer_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.wechat_transfer_config (
    id bigint NOT NULL,
    mch_no character varying(64) NOT NULL,
    channel_mch_no character varying(64) NOT NULL,
    transfer_scene character varying(64),
    transfer_app_ref_id bigint,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE wechat_transfer_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.wechat_transfer_config IS '微信转账配置';

--
-- Name: COLUMN wechat_transfer_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_transfer_config.id IS '主键';

--
-- Name: COLUMN wechat_transfer_config.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_transfer_config.mch_no IS '商户编号';

--
-- Name: COLUMN wechat_transfer_config.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_transfer_config.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN wechat_transfer_config.transfer_scene; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_transfer_config.transfer_scene IS '转账场景ID';

--
-- Name: COLUMN wechat_transfer_config.transfer_app_ref_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_transfer_config.transfer_app_ref_id IS '转账发起应用';

--
-- Name: COLUMN wechat_transfer_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_transfer_config.creator IS '创建者ID';

--
-- Name: COLUMN wechat_transfer_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_transfer_config.create_time IS '创建时间';

--
-- Name: COLUMN wechat_transfer_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_transfer_config.last_modifier IS '最后修改者ID';

--
-- Name: COLUMN wechat_transfer_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_transfer_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN wechat_transfer_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_transfer_config.version IS '乐观锁版本号';

--
-- Name: COLUMN wechat_transfer_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wechat_transfer_config.deleted IS '逻辑删除标志';

--
-- Name: wx_channel_app_capability; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.wx_channel_app_capability (
    id bigint NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    mch_no character varying(64) NOT NULL,
    channel_mch_no character varying(64) NOT NULL,
    capability character varying(64) NOT NULL,
    app_scope character varying(16) NOT NULL,
    wx_app_ref_id bigint NOT NULL
);

--
-- Name: TABLE wx_channel_app_capability; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.wx_channel_app_capability IS '通道商户微信应用能力绑定';

--
-- Name: COLUMN wx_channel_app_capability.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wx_channel_app_capability.id IS '主键';

--
-- Name: COLUMN wx_channel_app_capability.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wx_channel_app_capability.creator IS '创建者ID';

--
-- Name: COLUMN wx_channel_app_capability.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wx_channel_app_capability.create_time IS '创建时间';

--
-- Name: COLUMN wx_channel_app_capability.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wx_channel_app_capability.last_modifier IS '最后修改ID';

--
-- Name: COLUMN wx_channel_app_capability.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wx_channel_app_capability.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN wx_channel_app_capability.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wx_channel_app_capability.version IS '版本号';

--
-- Name: COLUMN wx_channel_app_capability.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wx_channel_app_capability.deleted IS '删除标志';

--
-- Name: COLUMN wx_channel_app_capability.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wx_channel_app_capability.mch_no IS '商户编号';

--
-- Name: COLUMN wx_channel_app_capability.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wx_channel_app_capability.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN wx_channel_app_capability.capability; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wx_channel_app_capability.capability IS '支付能力编码';

--
-- Name: COLUMN wx_channel_app_capability.app_scope; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wx_channel_app_capability.app_scope IS '应用档位';

--
-- Name: COLUMN wx_channel_app_capability.wx_app_ref_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wx_channel_app_capability.wx_app_ref_id IS '微信应用主数据主键';

--
-- Name: wx_mch_app; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.wx_mch_app (
    id bigint NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    mch_no character varying(64) NOT NULL,
    app_name character varying(64) NOT NULL,
    app_type character varying(32) NOT NULL,
    wx_app_id character varying(64) NOT NULL,
    app_secret character varying(512)
);

--
-- Name: TABLE wx_mch_app; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.wx_mch_app IS '商户微信应用';

--
-- Name: COLUMN wx_mch_app.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wx_mch_app.id IS '主键';

--
-- Name: COLUMN wx_mch_app.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wx_mch_app.creator IS '创建者ID';

--
-- Name: COLUMN wx_mch_app.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wx_mch_app.create_time IS '创建时间';

--
-- Name: COLUMN wx_mch_app.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wx_mch_app.last_modifier IS '最后修改ID';

--
-- Name: COLUMN wx_mch_app.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wx_mch_app.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN wx_mch_app.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wx_mch_app.version IS '版本号';

--
-- Name: COLUMN wx_mch_app.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wx_mch_app.deleted IS '删除标志';

--
-- Name: COLUMN wx_mch_app.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wx_mch_app.mch_no IS '商户编号';

--
-- Name: COLUMN wx_mch_app.app_name; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wx_mch_app.app_name IS '应用名称';

--
-- Name: COLUMN wx_mch_app.app_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wx_mch_app.app_type IS '应用类型';

--
-- Name: COLUMN wx_mch_app.wx_app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wx_mch_app.wx_app_id IS '微信应用AppId';

--
-- Name: COLUMN wx_mch_app.app_secret; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wx_mch_app.app_secret IS '应用密钥';

--
-- Name: wx_platform_app; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.wx_platform_app (
    id bigint NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    app_name character varying(64) NOT NULL,
    app_type character varying(32) NOT NULL,
    wx_app_id character varying(64) NOT NULL,
    app_secret character varying(512)
);

--
-- Name: TABLE wx_platform_app; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.wx_platform_app IS '平台微信应用';

--
-- Name: COLUMN wx_platform_app.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wx_platform_app.id IS '主键';

--
-- Name: COLUMN wx_platform_app.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wx_platform_app.creator IS '创建者ID';

--
-- Name: COLUMN wx_platform_app.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wx_platform_app.create_time IS '创建时间';

--
-- Name: COLUMN wx_platform_app.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wx_platform_app.last_modifier IS '最后修改ID';

--
-- Name: COLUMN wx_platform_app.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wx_platform_app.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN wx_platform_app.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wx_platform_app.version IS '版本号';

--
-- Name: COLUMN wx_platform_app.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wx_platform_app.deleted IS '删除标志';

--
-- Name: COLUMN wx_platform_app.app_name; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wx_platform_app.app_name IS '应用名称';

--
-- Name: COLUMN wx_platform_app.app_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wx_platform_app.app_type IS '应用类型';

--
-- Name: COLUMN wx_platform_app.wx_app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wx_platform_app.wx_app_id IS '微信应用AppId';

--
-- Name: COLUMN wx_platform_app.app_secret; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wx_platform_app.app_secret IS '应用密钥';

--
-- Name: wx_platform_app_capability; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.wx_platform_app_capability (
    id bigint NOT NULL,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL,
    capability character varying(64) NOT NULL,
    wx_platform_app_id bigint NOT NULL,
    product character varying(64) NOT NULL
);

--
-- Name: TABLE wx_platform_app_capability; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.wx_platform_app_capability IS '平台微信应用默认能力绑定';

--
-- Name: COLUMN wx_platform_app_capability.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wx_platform_app_capability.id IS '主键';

--
-- Name: COLUMN wx_platform_app_capability.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wx_platform_app_capability.creator IS '创建者ID';

--
-- Name: COLUMN wx_platform_app_capability.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wx_platform_app_capability.create_time IS '创建时间';

--
-- Name: COLUMN wx_platform_app_capability.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wx_platform_app_capability.last_modifier IS '最后修改ID';

--
-- Name: COLUMN wx_platform_app_capability.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wx_platform_app_capability.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN wx_platform_app_capability.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wx_platform_app_capability.version IS '版本号';

--
-- Name: COLUMN wx_platform_app_capability.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wx_platform_app_capability.deleted IS '删除标志';

--
-- Name: COLUMN wx_platform_app_capability.capability; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wx_platform_app_capability.capability IS '支付能力编码';

--
-- Name: COLUMN wx_platform_app_capability.wx_platform_app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wx_platform_app_capability.wx_platform_app_id IS '平台微信应用ID';

--
-- Name: COLUMN wx_platform_app_capability.product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.wx_platform_app_capability.product IS '支付产品编码';

--
-- Name: xingyi_direct_key_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.xingyi_direct_key_config (
    id bigint NOT NULL,
    mch_no character varying(64),
    channel_mch_no character varying(64),
    aget_id character varying(64),
    cust_id character varying(64),
    merchant_public_key text,
    sandbox boolean DEFAULT false,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE xingyi_direct_key_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.xingyi_direct_key_config IS '星驿付直连配置';

--
-- Name: COLUMN xingyi_direct_key_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.xingyi_direct_key_config.id IS '主键';

--
-- Name: COLUMN xingyi_direct_key_config.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.xingyi_direct_key_config.mch_no IS '商户编号';

--
-- Name: COLUMN xingyi_direct_key_config.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.xingyi_direct_key_config.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN xingyi_direct_key_config.aget_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.xingyi_direct_key_config.aget_id IS '星驿付机构号';

--
-- Name: COLUMN xingyi_direct_key_config.cust_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.xingyi_direct_key_config.cust_id IS '星驿付商户号';

--
-- Name: COLUMN xingyi_direct_key_config.merchant_public_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.xingyi_direct_key_config.merchant_public_key IS '商户RSA公钥';

--
-- Name: COLUMN xingyi_direct_key_config.sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.xingyi_direct_key_config.sandbox IS '是否沙箱环境';

--
-- Name: COLUMN xingyi_direct_key_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.xingyi_direct_key_config.creator IS '创建者ID';

--
-- Name: COLUMN xingyi_direct_key_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.xingyi_direct_key_config.create_time IS '创建时间';

--
-- Name: COLUMN xingyi_direct_key_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.xingyi_direct_key_config.last_modifier IS '最后修改者ID';

--
-- Name: COLUMN xingyi_direct_key_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.xingyi_direct_key_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN xingyi_direct_key_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.xingyi_direct_key_config.version IS '版本号';

--
-- Name: COLUMN xingyi_direct_key_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.xingyi_direct_key_config.deleted IS '删除标志';

--
-- Name: yeepay_direct_key_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.yeepay_direct_key_config (
    id bigint NOT NULL,
    mch_no character varying(64),
    channel_mch_no character varying(64),
    merchant_no character varying(64),
    yop_isv_no character varying(64),
    app_key text,
    private_key text,
    yop_public_key text,
    wx_app_id character varying(64),
    wx_app_secret text,
    sandbox boolean DEFAULT false,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE yeepay_direct_key_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.yeepay_direct_key_config IS '易宝直连配置';

--
-- Name: COLUMN yeepay_direct_key_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.yeepay_direct_key_config.id IS '主键';

--
-- Name: COLUMN yeepay_direct_key_config.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.yeepay_direct_key_config.mch_no IS '商户编号';

--
-- Name: COLUMN yeepay_direct_key_config.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.yeepay_direct_key_config.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN yeepay_direct_key_config.merchant_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.yeepay_direct_key_config.merchant_no IS '易宝商户号';

--
-- Name: COLUMN yeepay_direct_key_config.yop_isv_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.yeepay_direct_key_config.yop_isv_no IS '易宝服务商商编';

--
-- Name: COLUMN yeepay_direct_key_config.app_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.yeepay_direct_key_config.app_key IS '通道应用 AppKey';

--
-- Name: COLUMN yeepay_direct_key_config.private_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.yeepay_direct_key_config.private_key IS '商户 RSA 私钥';

--
-- Name: COLUMN yeepay_direct_key_config.yop_public_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.yeepay_direct_key_config.yop_public_key IS '易宝平台 RSA 公钥';

--
-- Name: COLUMN yeepay_direct_key_config.wx_app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.yeepay_direct_key_config.wx_app_id IS '微信 AppId';

--
-- Name: COLUMN yeepay_direct_key_config.wx_app_secret; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.yeepay_direct_key_config.wx_app_secret IS '微信 AppSecret';

--
-- Name: COLUMN yeepay_direct_key_config.sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.yeepay_direct_key_config.sandbox IS '是否沙箱环境';

--
-- Name: COLUMN yeepay_direct_key_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.yeepay_direct_key_config.creator IS '创建人ID';

--
-- Name: COLUMN yeepay_direct_key_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.yeepay_direct_key_config.create_time IS '创建时间';

--
-- Name: COLUMN yeepay_direct_key_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.yeepay_direct_key_config.last_modifier IS '最后修改人ID';

--
-- Name: COLUMN yeepay_direct_key_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.yeepay_direct_key_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN yeepay_direct_key_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.yeepay_direct_key_config.version IS '乐观锁版本号';

--
-- Name: COLUMN yeepay_direct_key_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.yeepay_direct_key_config.deleted IS '逻辑删除标志';

--
-- Name: yisheng_direct_key_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.yisheng_direct_key_config (
    id bigint NOT NULL,
    mch_no character varying(64),
    channel_mch_no character varying(64),
    partner character varying(64),
    merchant_id character varying(64),
    merchant_private_key text,
    platform_public_key text,
    sandbox boolean DEFAULT false,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE yisheng_direct_key_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.yisheng_direct_key_config IS '易生直连配置';

--
-- Name: COLUMN yisheng_direct_key_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.yisheng_direct_key_config.id IS '主键';

--
-- Name: COLUMN yisheng_direct_key_config.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.yisheng_direct_key_config.mch_no IS '商户编号';

--
-- Name: COLUMN yisheng_direct_key_config.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.yisheng_direct_key_config.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN yisheng_direct_key_config.partner; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.yisheng_direct_key_config.partner IS '合作伙伴ID';

--
-- Name: COLUMN yisheng_direct_key_config.merchant_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.yisheng_direct_key_config.merchant_id IS '易生商户编号';

--
-- Name: COLUMN yisheng_direct_key_config.merchant_private_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.yisheng_direct_key_config.merchant_private_key IS '商户RSA私钥';

--
-- Name: COLUMN yisheng_direct_key_config.platform_public_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.yisheng_direct_key_config.platform_public_key IS '易生平台RSA公钥';

--
-- Name: COLUMN yisheng_direct_key_config.sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.yisheng_direct_key_config.sandbox IS '是否沙箱环境';

--
-- Name: COLUMN yisheng_direct_key_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.yisheng_direct_key_config.creator IS '创建者ID';

--
-- Name: COLUMN yisheng_direct_key_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.yisheng_direct_key_config.create_time IS '创建时间';

--
-- Name: COLUMN yisheng_direct_key_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.yisheng_direct_key_config.last_modifier IS '最后修改者ID';

--
-- Name: COLUMN yisheng_direct_key_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.yisheng_direct_key_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN yisheng_direct_key_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.yisheng_direct_key_config.version IS '版本号';

--
-- Name: COLUMN yisheng_direct_key_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.yisheng_direct_key_config.deleted IS '删除标志';

--
-- Name: yizhifubj_direct_key_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.yizhifubj_direct_key_config (
    id bigint NOT NULL,
    mch_no character varying(64),
    channel_mch_no character varying(64),
    merchant_id character varying(64),
    partner_id character varying(64),
    report_serial_no character varying(128),
    cert_pfx text,
    cert_password text,
    platform_cert text,
    sandbox boolean DEFAULT false,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE yizhifubj_direct_key_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.yizhifubj_direct_key_config IS '一直付北京直连配置';

--
-- Name: COLUMN yizhifubj_direct_key_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.yizhifubj_direct_key_config.id IS '主键';

--
-- Name: COLUMN yizhifubj_direct_key_config.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.yizhifubj_direct_key_config.mch_no IS '商户编号';

--
-- Name: COLUMN yizhifubj_direct_key_config.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.yizhifubj_direct_key_config.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN yizhifubj_direct_key_config.merchant_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.yizhifubj_direct_key_config.merchant_id IS '一直付商户编号';

--
-- Name: COLUMN yizhifubj_direct_key_config.partner_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.yizhifubj_direct_key_config.partner_id IS '服务端ID';

--
-- Name: COLUMN yizhifubj_direct_key_config.report_serial_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.yizhifubj_direct_key_config.report_serial_no IS '报备序列号';

--
-- Name: COLUMN yizhifubj_direct_key_config.cert_pfx; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.yizhifubj_direct_key_config.cert_pfx IS '商户证书 pfx';

--
-- Name: COLUMN yizhifubj_direct_key_config.cert_password; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.yizhifubj_direct_key_config.cert_password IS '商户证书密码';

--
-- Name: COLUMN yizhifubj_direct_key_config.platform_cert; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.yizhifubj_direct_key_config.platform_cert IS '5upay 平台证书';

--
-- Name: COLUMN yizhifubj_direct_key_config.sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.yizhifubj_direct_key_config.sandbox IS '是否沙箱环境';

--
-- Name: COLUMN yizhifubj_direct_key_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.yizhifubj_direct_key_config.creator IS '创建者ID';

--
-- Name: COLUMN yizhifubj_direct_key_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.yizhifubj_direct_key_config.create_time IS '创建时间';

--
-- Name: COLUMN yizhifubj_direct_key_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.yizhifubj_direct_key_config.last_modifier IS '最后修改者ID';

--
-- Name: COLUMN yizhifubj_direct_key_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.yizhifubj_direct_key_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN yizhifubj_direct_key_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.yizhifubj_direct_key_config.version IS '版本号';

--
-- Name: COLUMN yizhifubj_direct_key_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.yizhifubj_direct_key_config.deleted IS '删除标志';

--
-- Name: youzan_direct_key_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.youzan_direct_key_config (
    id bigint NOT NULL,
    mch_no character varying(64),
    channel_mch_no character varying(64),
    merchant_id character varying(64),
    merchant_private_key text,
    platform_public_key text,
    public_key_id character varying(128),
    sandbox boolean DEFAULT false,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE youzan_direct_key_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.youzan_direct_key_config IS '有赞直连配置';

--
-- Name: COLUMN youzan_direct_key_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.youzan_direct_key_config.id IS '主键';

--
-- Name: COLUMN youzan_direct_key_config.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.youzan_direct_key_config.mch_no IS '商户编号';

--
-- Name: COLUMN youzan_direct_key_config.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.youzan_direct_key_config.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN youzan_direct_key_config.merchant_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.youzan_direct_key_config.merchant_id IS '高汇通商户号';

--
-- Name: COLUMN youzan_direct_key_config.merchant_private_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.youzan_direct_key_config.merchant_private_key IS '商户RSA私钥';

--
-- Name: COLUMN youzan_direct_key_config.platform_public_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.youzan_direct_key_config.platform_public_key IS '有赞支付平台RSA公钥';

--
-- Name: COLUMN youzan_direct_key_config.public_key_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.youzan_direct_key_config.public_key_id IS '公钥唯一标识';

--
-- Name: COLUMN youzan_direct_key_config.sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.youzan_direct_key_config.sandbox IS '是否沙箱环境';

--
-- Name: COLUMN youzan_direct_key_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.youzan_direct_key_config.creator IS '创建者ID';

--
-- Name: COLUMN youzan_direct_key_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.youzan_direct_key_config.create_time IS '创建时间';

--
-- Name: COLUMN youzan_direct_key_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.youzan_direct_key_config.last_modifier IS '最后修改者ID';

--
-- Name: COLUMN youzan_direct_key_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.youzan_direct_key_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN youzan_direct_key_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.youzan_direct_key_config.version IS '版本号';

--
-- Name: COLUMN youzan_direct_key_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.youzan_direct_key_config.deleted IS '删除标志';

--
-- Name: ysep_key_config; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ysep_key_config (
    id bigint NOT NULL,
    mch_no character varying(64),
    channel_mch_no character varying(64),
    product character varying(32),
    sponsor_mch_no character varying(64),
    payee_mch_no character varying(64),
    business_code character varying(64),
    merchant_cert_pfx text,
    merchant_cert_password text,
    ysepay_public_cert text,
    creator bigint,
    create_time timestamp(6) with time zone,
    last_modifier bigint,
    last_modified_time timestamp(6) with time zone,
    version integer DEFAULT 0 NOT NULL,
    deleted boolean DEFAULT false NOT NULL
);

--
-- Name: TABLE ysep_key_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON TABLE public.ysep_key_config IS '银盛直连密钥配置';

--
-- Name: COLUMN ysep_key_config.id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ysep_key_config.id IS '主键';

--
-- Name: COLUMN ysep_key_config.mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ysep_key_config.mch_no IS '商户编号';

--
-- Name: COLUMN ysep_key_config.channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ysep_key_config.channel_mch_no IS '通道商户号';

--
-- Name: COLUMN ysep_key_config.product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ysep_key_config.product IS '所属支付产品';

--
-- Name: COLUMN ysep_key_config.sponsor_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ysep_key_config.sponsor_mch_no IS '发起方商户号';

--
-- Name: COLUMN ysep_key_config.payee_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ysep_key_config.payee_mch_no IS '收款商户号';

--
-- Name: COLUMN ysep_key_config.business_code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ysep_key_config.business_code IS '业务代码';

--
-- Name: COLUMN ysep_key_config.merchant_cert_pfx; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ysep_key_config.merchant_cert_pfx IS '商户证书 pfx';

--
-- Name: COLUMN ysep_key_config.merchant_cert_password; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ysep_key_config.merchant_cert_password IS '商户私钥证书密码';

--
-- Name: COLUMN ysep_key_config.ysepay_public_cert; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ysep_key_config.ysepay_public_cert IS '银盛平台公钥证书';

--
-- Name: COLUMN ysep_key_config.creator; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ysep_key_config.creator IS '创建者ID';

--
-- Name: COLUMN ysep_key_config.create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ysep_key_config.create_time IS '创建时间';

--
-- Name: COLUMN ysep_key_config.last_modifier; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ysep_key_config.last_modifier IS '最后修改者ID';

--
-- Name: COLUMN ysep_key_config.last_modified_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ysep_key_config.last_modified_time IS '最后修改时间';

--
-- Name: COLUMN ysep_key_config.version; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ysep_key_config.version IS '版本号';

--
-- Name: COLUMN ysep_key_config.deleted; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON COLUMN public.ysep_key_config.deleted IS '删除标志';

--
-- Name: adapay_direct_key_config adapay_direct_key_config_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.adapay_direct_key_config
    ADD CONSTRAINT adapay_direct_key_config_pkey PRIMARY KEY (id);

--
-- Name: ai_chat_message ai_chat_message_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ai_chat_message
    ADD CONSTRAINT ai_chat_message_pkey PRIMARY KEY (id);

--
-- Name: ai_chat_session ai_chat_session_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ai_chat_session
    ADD CONSTRAINT ai_chat_session_pkey PRIMARY KEY (id);

--
-- Name: alipay_direct_app_capability alipay_direct_app_capability_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.alipay_direct_app_capability
    ADD CONSTRAINT alipay_direct_app_capability_pkey PRIMARY KEY (id);

--
-- Name: base_area base_area_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.base_area
    ADD CONSTRAINT base_area_pkey PRIMARY KEY (code);

--
-- Name: base_city base_city_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.base_city
    ADD CONSTRAINT base_city_pkey PRIMARY KEY (code);

--
-- Name: base_province base_province_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.base_province
    ADD CONSTRAINT base_province_pkey PRIMARY KEY (code);

--
-- Name: base_street base_street_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.base_street
    ADD CONSTRAINT base_street_pkey PRIMARY KEY (code);

--
-- Name: base_user_protocol_item base_user_protocol_item_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.base_user_protocol_item
    ADD CONSTRAINT base_user_protocol_item_pkey PRIMARY KEY (id);

--
-- Name: base_user_protocol base_user_protocol_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.base_user_protocol
    ADD CONSTRAINT base_user_protocol_pkey PRIMARY KEY (id);

--
-- Name: base_user_protocol_version base_user_protocol_version_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.base_user_protocol_version
    ADD CONSTRAINT base_user_protocol_version_pkey PRIMARY KEY (id);

--
-- Name: device_qr_code device_qr_code_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.device_qr_code
    ADD CONSTRAINT device_qr_code_pkey PRIMARY KEY (id);

--
-- Name: dougong_isv_channel_merchant dougong_isv_channel_merchant_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.dougong_isv_channel_merchant
    ADD CONSTRAINT dougong_isv_channel_merchant_pkey PRIMARY KEY (id);

--
-- Name: dougong_isv_key_config dougong_isv_key_config_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.dougong_isv_key_config
    ADD CONSTRAINT dougong_isv_key_config_pkey PRIMARY KEY (id);

--
-- Name: dy_channel_app_capability dy_channel_app_capability_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.dy_channel_app_capability
    ADD CONSTRAINT dy_channel_app_capability_pkey PRIMARY KEY (id);

--
-- Name: dy_mch_app dy_mch_app_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.dy_mch_app
    ADD CONSTRAINT dy_mch_app_pkey PRIMARY KEY (id);

--
-- Name: dy_platform_app_capability dy_platform_app_capability_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.dy_platform_app_capability
    ADD CONSTRAINT dy_platform_app_capability_pkey PRIMARY KEY (id);

--
-- Name: dy_platform_app dy_platform_app_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.dy_platform_app
    ADD CONSTRAINT dy_platform_app_pkey PRIMARY KEY (id);

--
-- Name: easy_pay_key_config easy_pay_key_config_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.easy_pay_key_config
    ADD CONSTRAINT easy_pay_key_config_pkey PRIMARY KEY (id);

--
-- Name: hmpay_isv_channel_merchant hmpay_isv_channel_merchant_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.hmpay_isv_channel_merchant
    ADD CONSTRAINT hmpay_isv_channel_merchant_pkey PRIMARY KEY (id);

--
-- Name: hmpay_isv_key_config hmpay_isv_key_config_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.hmpay_isv_key_config
    ADD CONSTRAINT hmpay_isv_key_config_pkey PRIMARY KEY (id);

--
-- Name: iam_mail_template iam_mail_template_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.iam_mail_template
    ADD CONSTRAINT iam_mail_template_pkey PRIMARY KEY (id);

--
-- Name: iam_perm_code iam_perm_code_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.iam_perm_code
    ADD CONSTRAINT iam_perm_code_pkey PRIMARY KEY (id);

--
-- Name: iam_perm_menu iam_perm_menu_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.iam_perm_menu
    ADD CONSTRAINT iam_perm_menu_pkey PRIMARY KEY (id);

--
-- Name: iam_role_code iam_role_code_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.iam_role_code
    ADD CONSTRAINT iam_role_code_pkey PRIMARY KEY (id);

--
-- Name: iam_role_menu iam_role_menu_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.iam_role_menu
    ADD CONSTRAINT iam_role_menu_pkey PRIMARY KEY (id);

--
-- Name: iam_role iam_role_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.iam_role
    ADD CONSTRAINT iam_role_pkey PRIMARY KEY (id);

--
-- Name: iam_social_login_config iam_social_config_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.iam_social_login_config
    ADD CONSTRAINT iam_social_config_pkey PRIMARY KEY (id);

--
-- Name: iam_user_dashboard_preference iam_user_dashboard_preference_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.iam_user_dashboard_preference
    ADD CONSTRAINT iam_user_dashboard_preference_pkey PRIMARY KEY (id);

--
-- Name: iam_user_expand_info iam_user_expand_info_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.iam_user_expand_info
    ADD CONSTRAINT iam_user_expand_info_pkey PRIMARY KEY (id);

--
-- Name: iam_user_info iam_user_info_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.iam_user_info
    ADD CONSTRAINT iam_user_info_pkey PRIMARY KEY (id);

--
-- Name: iam_user_passkey iam_user_passkey_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.iam_user_passkey
    ADD CONSTRAINT iam_user_passkey_pkey PRIMARY KEY (id);

--
-- Name: iam_user_password_history iam_user_password_history_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.iam_user_password_history
    ADD CONSTRAINT iam_user_password_history_pkey PRIMARY KEY (id);

--
-- Name: iam_user_password_security iam_user_password_security_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.iam_user_password_security
    ADD CONSTRAINT iam_user_password_security_pkey PRIMARY KEY (id);

--
-- Name: iam_user_role iam_user_role_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.iam_user_role
    ADD CONSTRAINT iam_user_role_pkey PRIMARY KEY (id);

--
-- Name: iam_user_two_factor iam_user_two_factor_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.iam_user_two_factor
    ADD CONSTRAINT iam_user_two_factor_pkey PRIMARY KEY (id);

--
-- Name: lakala_isv_channel_merchant lakala_isv_channel_merchant_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.lakala_isv_channel_merchant
    ADD CONSTRAINT lakala_isv_channel_merchant_pkey PRIMARY KEY (id);

--
-- Name: lakala_isv_key_config lakala_isv_key_config_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.lakala_isv_key_config
    ADD CONSTRAINT lakala_isv_key_config_pkey PRIMARY KEY (id);

--
-- Name: mch_app_info mch_app_info_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.mch_app_info
    ADD CONSTRAINT mch_app_info_pkey PRIMARY KEY (id);

--
-- Name: mch_credential mch_credential_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.mch_credential
    ADD CONSTRAINT mch_credential_pkey PRIMARY KEY (id);

--
-- Name: mch_info mch_info_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.mch_info
    ADD CONSTRAINT mch_info_pkey PRIMARY KEY (id);

--
-- Name: mch_notice_record mch_notice_record_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.mch_notice_record
    ADD CONSTRAINT mch_notice_record_pkey PRIMARY KEY (id);

--
-- Name: mch_notice_task mch_notice_task_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.mch_notice_task
    ADD CONSTRAINT mch_notice_task_pkey PRIMARY KEY (id);

--
-- Name: mch_store_info mch_store_info_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.mch_store_info
    ADD CONSTRAINT mch_store_info_pkey PRIMARY KEY (id);

--
-- Name: mch_user mch_user_mch_no_user_id_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.mch_user
    ADD CONSTRAINT mch_user_mch_no_user_id_key UNIQUE (mch_no, user_id);

--
-- Name: mch_user mch_user_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.mch_user
    ADD CONSTRAINT mch_user_pkey PRIMARY KEY (id);

--
-- Name: notify_message notify_message_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.notify_message
    ADD CONSTRAINT notify_message_pkey PRIMARY KEY (id);

--
-- Name: notify_notice notify_notice_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.notify_notice
    ADD CONSTRAINT notify_notice_pkey PRIMARY KEY (id);

--
-- Name: notify_notice_read notify_notice_read_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.notify_notice_read
    ADD CONSTRAINT notify_notice_read_pkey PRIMARY KEY (id);

--
-- Name: pay_blacklist pay_blacklist_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pay_blacklist
    ADD CONSTRAINT pay_blacklist_pkey PRIMARY KEY (id);

--
-- Name: pay_callback_record pay_callback_record_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pay_callback_record
    ADD CONSTRAINT pay_callback_record_pkey PRIMARY KEY (id);

--
-- Name: device_channel_terminal pay_channel_terminal_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.device_channel_terminal
    ADD CONSTRAINT pay_channel_terminal_pkey PRIMARY KEY (id);

--
-- Name: pay_close_record pay_close_record_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pay_close_record
    ADD CONSTRAINT pay_close_record_pkey PRIMARY KEY (id);

--
-- Name: pay_close_retry pay_close_retry_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pay_close_retry
    ADD CONSTRAINT pay_close_retry_pkey PRIMARY KEY (id);

--
-- Name: easy_pay_refund_order pay_easy_pay_refund_order_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.easy_pay_refund_order
    ADD CONSTRAINT pay_easy_pay_refund_order_pkey PRIMARY KEY (id);

--
-- Name: pay_gateway_pay_client_env pay_gateway_pay_client_env_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pay_gateway_pay_client_env
    ADD CONSTRAINT pay_gateway_pay_client_env_pkey PRIMARY KEY (id);

--
-- Name: pay_gateway_pay_config pay_gateway_pay_config_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pay_gateway_pay_config
    ADD CONSTRAINT pay_gateway_pay_config_pkey PRIMARY KEY (id);

--
-- Name: pay_md_capability pay_md_capability_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pay_md_capability
    ADD CONSTRAINT pay_md_capability_pkey PRIMARY KEY (id);

--
-- Name: pay_md_channel pay_md_channel_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pay_md_channel
    ADD CONSTRAINT pay_md_channel_pkey PRIMARY KEY (id);

--
-- Name: pay_md_method pay_md_method_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pay_md_method
    ADD CONSTRAINT pay_md_method_pkey PRIMARY KEY (id);

--
-- Name: pay_md_product_capability pay_md_product_capability_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pay_md_product_capability
    ADD CONSTRAINT pay_md_product_capability_pkey PRIMARY KEY (id);

--
-- Name: pay_md_product pay_md_product_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pay_md_product
    ADD CONSTRAINT pay_md_product_pkey PRIMARY KEY (id);

--
-- Name: pay_md_provider_method pay_md_provider_method_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pay_md_provider_method
    ADD CONSTRAINT pay_md_provider_method_pkey PRIMARY KEY (id);

--
-- Name: pay_md_provider pay_md_provider_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pay_md_provider
    ADD CONSTRAINT pay_md_provider_pkey PRIMARY KEY (id);

--
-- Name: pay_platform_mobile_app pay_platform_mobile_app_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pay_platform_mobile_app
    ADD CONSTRAINT pay_platform_mobile_app_pkey PRIMARY KEY (id);

--
-- Name: pay_risk_hit pay_risk_hit_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pay_risk_hit
    ADD CONSTRAINT pay_risk_hit_pkey PRIMARY KEY (id);

--
-- Name: pay_route_basic_config pay_route_basic_config_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pay_route_basic_config
    ADD CONSTRAINT pay_route_basic_config_pkey PRIMARY KEY (id);

--
-- Name: pay_route_scene_config pay_route_scene_config_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pay_route_scene_config
    ADD CONSTRAINT pay_route_scene_config_pkey PRIMARY KEY (id);

--
-- Name: pay_sync_record pay_sync_record_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pay_sync_record
    ADD CONSTRAINT pay_sync_record_pkey PRIMARY KEY (id);

--
-- Name: device_terminal_channel_bind pay_terminal_channel_bind_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.device_terminal_channel_bind
    ADD CONSTRAINT pay_terminal_channel_bind_pkey PRIMARY KEY (id);

--
-- Name: device_terminal pay_terminal_device_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.device_terminal
    ADD CONSTRAINT pay_terminal_device_pkey PRIMARY KEY (id);

--
-- Name: alipay_direct_alloc_receiver pk_alipay_direct_alloc_receiver; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.alipay_direct_alloc_receiver
    ADD CONSTRAINT pk_alipay_direct_alloc_receiver PRIMARY KEY (id);

--
-- Name: alipay_direct_app pk_alipay_direct_app; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.alipay_direct_app
    ADD CONSTRAINT pk_alipay_direct_app PRIMARY KEY (id);

--
-- Name: alipay_direct_app_key_config pk_alipay_direct_app_key_config; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.alipay_direct_app_key_config
    ADD CONSTRAINT pk_alipay_direct_app_key_config PRIMARY KEY (id);

--
-- Name: alipay_direct_channel_merchant pk_alipay_direct_channel_merchant; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.alipay_direct_channel_merchant
    ADD CONSTRAINT pk_alipay_direct_channel_merchant PRIMARY KEY (id);

--
-- Name: alipay_isv_alloc_receiver pk_alipay_isv_alloc_receiver; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.alipay_isv_alloc_receiver
    ADD CONSTRAINT pk_alipay_isv_alloc_receiver PRIMARY KEY (id);

--
-- Name: alipay_isv_app pk_alipay_isv_app; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.alipay_isv_app
    ADD CONSTRAINT pk_alipay_isv_app PRIMARY KEY (id);

--
-- Name: alipay_isv_app_key_config pk_alipay_isv_app_key_config; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.alipay_isv_app_key_config
    ADD CONSTRAINT pk_alipay_isv_app_key_config PRIMARY KEY (id);

--
-- Name: alipay_isv_channel_merchant pk_alipay_isv_channel_merchant; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.alipay_isv_channel_merchant
    ADD CONSTRAINT pk_alipay_isv_channel_merchant PRIMARY KEY (id);

--
-- Name: alipay_transfer_config pk_alipay_transfer_config; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.alipay_transfer_config
    ADD CONSTRAINT pk_alipay_transfer_config PRIMARY KEY (id);

--
-- Name: alipay_transfer_scene_config pk_alipay_transfer_scene_config; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.alipay_transfer_scene_config
    ADD CONSTRAINT pk_alipay_transfer_scene_config PRIMARY KEY (id);

--
-- Name: baofu_direct_key_config pk_baofu_direct_key_config; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.baofu_direct_key_config
    ADD CONSTRAINT pk_baofu_direct_key_config PRIMARY KEY (id);

--
-- Name: cpcn_direct_key_config pk_cpcn_direct_key_config; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.cpcn_direct_key_config
    ADD CONSTRAINT pk_cpcn_direct_key_config PRIMARY KEY (id);

--
-- Name: douyin_direct_alloc_receiver pk_douyin_direct_alloc_receiver; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.douyin_direct_alloc_receiver
    ADD CONSTRAINT pk_douyin_direct_alloc_receiver PRIMARY KEY (id);

--
-- Name: douyin_direct_channel_merchant pk_douyin_direct_channel_merchant; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.douyin_direct_channel_merchant
    ADD CONSTRAINT pk_douyin_direct_channel_merchant PRIMARY KEY (id);

--
-- Name: douyin_direct_key_config pk_douyin_direct_key_config; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.douyin_direct_key_config
    ADD CONSTRAINT pk_douyin_direct_key_config PRIMARY KEY (id);

--
-- Name: douyin_transfer_config pk_douyin_transfer_config; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.douyin_transfer_config
    ADD CONSTRAINT pk_douyin_transfer_config PRIMARY KEY (id);

--
-- Name: duolabao_direct_key_config pk_duolabao_direct_key_config; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.duolabao_direct_key_config
    ADD CONSTRAINT pk_duolabao_direct_key_config PRIMARY KEY (id);

--
-- Name: epaylinks_direct_key_config pk_epaylinks_direct_key_config; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.epaylinks_direct_key_config
    ADD CONSTRAINT pk_epaylinks_direct_key_config PRIMARY KEY (id);

--
-- Name: fubei_direct_key_config pk_fubei_direct_key_config; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.fubei_direct_key_config
    ADD CONSTRAINT pk_fubei_direct_key_config PRIMARY KEY (id);

--
-- Name: fuyou_direct_key_config pk_fuyou_direct_key_config; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.fuyou_direct_key_config
    ADD CONSTRAINT pk_fuyou_direct_key_config PRIMARY KEY (id);

--
-- Name: fuyou_isv_channel_merchant pk_fuyou_isv_channel_merchant; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.fuyou_isv_channel_merchant
    ADD CONSTRAINT pk_fuyou_isv_channel_merchant PRIMARY KEY (id);

--
-- Name: fuyou_isv_key_config pk_fuyou_isv_key_config; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.fuyou_isv_key_config
    ADD CONSTRAINT pk_fuyou_isv_key_config PRIMARY KEY (id);

--
-- Name: fuyou_rsa_key_config pk_fuyou_rsa_key_config; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.fuyou_rsa_key_config
    ADD CONSTRAINT pk_fuyou_rsa_key_config PRIMARY KEY (id);

--
-- Name: helipay_key_config pk_helipay_key_config; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.helipay_key_config
    ADD CONSTRAINT pk_helipay_key_config PRIMARY KEY (id);

--
-- Name: hkrt_isv_channel_merchant pk_hkrt_isv_channel_merchant; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.hkrt_isv_channel_merchant
    ADD CONSTRAINT pk_hkrt_isv_channel_merchant PRIMARY KEY (id);

--
-- Name: hkrt_isv_key_config pk_hkrt_isv_key_config; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.hkrt_isv_key_config
    ADD CONSTRAINT pk_hkrt_isv_key_config PRIMARY KEY (id);

--
-- Name: iam_user_social pk_iam_user_social; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.iam_user_social
    ADD CONSTRAINT pk_iam_user_social PRIMARY KEY (id);

--
-- Name: jee_pay_key_config pk_jee_pay_key_config; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.jee_pay_key_config
    ADD CONSTRAINT pk_jee_pay_key_config PRIMARY KEY (id);

--
-- Name: jlpay_direct_key_config pk_jlpay_direct_key_config; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.jlpay_direct_key_config
    ADD CONSTRAINT pk_jlpay_direct_key_config PRIMARY KEY (id);

--
-- Name: kuaiqian_direct_key_config pk_kuaiqian_direct_key_config; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.kuaiqian_direct_key_config
    ADD CONSTRAINT pk_kuaiqian_direct_key_config PRIMARY KEY (id);

--
-- Name: leshua_isv_channel_merchant pk_leshua_isv_channel_merchant; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.leshua_isv_channel_merchant
    ADD CONSTRAINT pk_leshua_isv_channel_merchant PRIMARY KEY (id);

--
-- Name: leshua_isv_key_config pk_leshua_isv_key_config; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.leshua_isv_key_config
    ADD CONSTRAINT pk_leshua_isv_key_config PRIMARY KEY (id);

--
-- Name: llianpay_direct_key_config pk_llianpay_direct_key_config; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.llianpay_direct_key_config
    ADD CONSTRAINT pk_llianpay_direct_key_config PRIMARY KEY (id);

--
-- Name: long_pay_direct_key_config pk_long_pay_direct_key_config; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.long_pay_direct_key_config
    ADD CONSTRAINT pk_long_pay_direct_key_config PRIMARY KEY (id);

--
-- Name: mch_channel_merchant pk_mch_channel_merchant; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.mch_channel_merchant
    ADD CONSTRAINT pk_mch_channel_merchant PRIMARY KEY (id);

--
-- Name: wechat_direct_channel_merchant pk_mch_wechat_direct_channel_merchant; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.wechat_direct_channel_merchant
    ADD CONSTRAINT pk_mch_wechat_direct_channel_merchant PRIMARY KEY (id);

--
-- Name: wechat_isv_channel_merchant pk_mch_wechat_isv_channel_merchant; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.wechat_isv_channel_merchant
    ADD CONSTRAINT pk_mch_wechat_isv_channel_merchant PRIMARY KEY (id);

--
-- Name: mch_wx_domain_verify pk_mch_wx_domain_verify; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.mch_wx_domain_verify
    ADD CONSTRAINT pk_mch_wx_domain_verify PRIMARY KEY (id);

--
-- Name: mock_alloc_receiver pk_mock_alloc_receiver; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.mock_alloc_receiver
    ADD CONSTRAINT pk_mock_alloc_receiver PRIMARY KEY (id);

--
-- Name: mock_gateway_credential pk_mock_channel_credential; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.mock_gateway_credential
    ADD CONSTRAINT pk_mock_channel_credential PRIMARY KEY (id);

--
-- Name: mock_pay_credential pk_mock_direct_credential; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.mock_pay_credential
    ADD CONSTRAINT pk_mock_direct_credential PRIMARY KEY (id);

--
-- Name: mock_isv_channel_merchant pk_mock_isv_channel_merchant; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.mock_isv_channel_merchant
    ADD CONSTRAINT pk_mock_isv_channel_merchant PRIMARY KEY (id);

--
-- Name: mock_isv_info pk_mock_isv_info; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.mock_isv_info
    ADD CONSTRAINT pk_mock_isv_info PRIMARY KEY (id);

--
-- Name: notify_mail_record pk_notify_mail_record; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.notify_mail_record
    ADD CONSTRAINT pk_notify_mail_record PRIMARY KEY (id);

--
-- Name: pay_abnormal_order pk_pay_abnormal_order; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pay_abnormal_order
    ADD CONSTRAINT pk_pay_abnormal_order PRIMARY KEY (id);

--
-- Name: pay_alloc_auto_rule pk_pay_alloc_auto_rule; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pay_alloc_auto_rule
    ADD CONSTRAINT pk_pay_alloc_auto_rule PRIMARY KEY (id);

--
-- Name: pay_alloc_auto_task pk_pay_alloc_auto_task; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pay_alloc_auto_task
    ADD CONSTRAINT pk_pay_alloc_auto_task PRIMARY KEY (id);

--
-- Name: pay_alloc_detail pk_pay_alloc_detail; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pay_alloc_detail
    ADD CONSTRAINT pk_pay_alloc_detail PRIMARY KEY (id);

--
-- Name: pay_alloc_group pk_pay_alloc_group; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pay_alloc_group
    ADD CONSTRAINT pk_pay_alloc_group PRIMARY KEY (id);

--
-- Name: pay_alloc_group_member pk_pay_alloc_group_member; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pay_alloc_group_member
    ADD CONSTRAINT pk_pay_alloc_group_member PRIMARY KEY (id);

--
-- Name: pay_alloc_order pk_pay_alloc_order; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pay_alloc_order
    ADD CONSTRAINT pk_pay_alloc_order PRIMARY KEY (id);

--
-- Name: pay_complaint pk_pay_complaint; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pay_complaint
    ADD CONSTRAINT pk_pay_complaint PRIMARY KEY (id);

--
-- Name: pay_complaint_nego pk_pay_complaint_nego; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pay_complaint_nego
    ADD CONSTRAINT pk_pay_complaint_nego PRIMARY KEY (id);

--
-- Name: pay_complaint_notify_config pk_pay_complaint_notify_config; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pay_complaint_notify_config
    ADD CONSTRAINT pk_pay_complaint_notify_config PRIMARY KEY (id);

--
-- Name: pay_complaint_notify_record pk_pay_complaint_notify_record; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pay_complaint_notify_record
    ADD CONSTRAINT pk_pay_complaint_notify_record PRIMARY KEY (id);

--
-- Name: pay_complaint_sync_record pk_pay_complaint_sync_record; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pay_complaint_sync_record
    ADD CONSTRAINT pk_pay_complaint_sync_record PRIMARY KEY (id);

--
-- Name: pay_complaint_sync_task pk_pay_complaint_sync_task; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pay_complaint_sync_task
    ADD CONSTRAINT pk_pay_complaint_sync_task PRIMARY KEY (id);

--
-- Name: easy_pay_config pk_pay_easy_pay_config; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.easy_pay_config
    ADD CONSTRAINT pk_pay_easy_pay_config PRIMARY KEY (id);

--
-- Name: easy_pay_credential pk_pay_easy_pay_credential; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.easy_pay_credential
    ADD CONSTRAINT pk_pay_easy_pay_credential PRIMARY KEY (id);

--
-- Name: easy_pay_order pk_pay_easy_pay_order; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.easy_pay_order
    ADD CONSTRAINT pk_pay_easy_pay_order PRIMARY KEY (id);

--
-- Name: pay_fund_flow pk_pay_fund_flow; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pay_fund_flow
    ADD CONSTRAINT pk_pay_fund_flow PRIMARY KEY (id);

--
-- Name: pay_gateway_cashier_item pk_pay_gateway_cashier_item; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pay_gateway_cashier_item
    ADD CONSTRAINT pk_pay_gateway_cashier_item PRIMARY KEY (id);

--
-- Name: pay_gateway_order pk_pay_gateway_order; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pay_gateway_order
    ADD CONSTRAINT pk_pay_gateway_order PRIMARY KEY (id);

--
-- Name: device_mch_app_config pk_pay_mch_app_device_config; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.device_mch_app_config
    ADD CONSTRAINT pk_pay_mch_app_device_config PRIMARY KEY (id);

--
-- Name: pay_md_product_config pk_pay_md_product_config; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pay_md_product_config
    ADD CONSTRAINT pk_pay_md_product_config PRIMARY KEY (id);

--
-- Name: pay_normal_order pk_pay_normal_order; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pay_normal_order
    ADD CONSTRAINT pk_pay_normal_order PRIMARY KEY (id);

--
-- Name: pay_refund_order pk_pay_refund_order; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pay_refund_order
    ADD CONSTRAINT pk_pay_refund_order PRIMARY KEY (id);

--
-- Name: pay_route_strategy pk_pay_route_strategy; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pay_route_strategy
    ADD CONSTRAINT pk_pay_route_strategy PRIMARY KEY (id);

--
-- Name: pay_trade pk_pay_trade; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pay_trade
    ADD CONSTRAINT pk_pay_trade PRIMARY KEY (id);

--
-- Name: pay_transfer_order_alipay pk_pay_transfer_order_alipay; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pay_transfer_order_alipay
    ADD CONSTRAINT pk_pay_transfer_order_alipay PRIMARY KEY (id);

--
-- Name: pay_transfer_order_douyin pk_pay_transfer_order_douyin; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pay_transfer_order_douyin
    ADD CONSTRAINT pk_pay_transfer_order_douyin PRIMARY KEY (id);

--
-- Name: pay_transfer_order_wechat pk_pay_transfer_order_wechat; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pay_transfer_order_wechat
    ADD CONSTRAINT pk_pay_transfer_order_wechat PRIMARY KEY (id);

--
-- Name: pay_transfer_trade pk_pay_transfer_trade; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pay_transfer_trade
    ADD CONSTRAINT pk_pay_transfer_trade PRIMARY KEY (id);

--
-- Name: device_virtual pk_pay_virtual_device; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.device_virtual
    ADD CONSTRAINT pk_pay_virtual_device PRIMARY KEY (id);

--
-- Name: sand_direct_key_config pk_sand_direct_key_config; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.sand_direct_key_config
    ADD CONSTRAINT pk_sand_direct_key_config PRIMARY KEY (id);

--
-- Name: shouqianba_direct_key_config pk_shouqianba_direct_key_config; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.shouqianba_direct_key_config
    ADD CONSTRAINT pk_shouqianba_direct_key_config PRIMARY KEY (id);

--
-- Name: starter_audit_login_log pk_starter_audit_login_log; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.starter_audit_login_log
    ADD CONSTRAINT pk_starter_audit_login_log PRIMARY KEY (id);

--
-- Name: starter_audit_operate_log pk_starter_audit_operate_log; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.starter_audit_operate_log
    ADD CONSTRAINT pk_starter_audit_operate_log PRIMARY KEY (id);

--
-- Name: stripe_channel_merchant pk_stripe_direct_channel_merchant; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.stripe_channel_merchant
    ADD CONSTRAINT pk_stripe_direct_channel_merchant PRIMARY KEY (id);

--
-- Name: stripe_key_config pk_stripe_direct_key_config; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.stripe_key_config
    ADD CONSTRAINT pk_stripe_direct_key_config PRIMARY KEY (id);

--
-- Name: system_dict pk_system_dict; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.system_dict
    ADD CONSTRAINT pk_system_dict PRIMARY KEY (id);

--
-- Name: system_dict_item pk_system_dict_item; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.system_dict_item
    ADD CONSTRAINT pk_system_dict_item PRIMARY KEY (id);

--
-- Name: system_platform_config pk_system_platform_config; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.system_platform_config
    ADD CONSTRAINT pk_system_platform_config PRIMARY KEY (id);

--
-- Name: system_platform_encrypt_config pk_system_platform_encrypt_config; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.system_platform_encrypt_config
    ADD CONSTRAINT pk_system_platform_encrypt_config PRIMARY KEY (id);

--
-- Name: umfpay_direct_key_config pk_umfpay_direct_key_config; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.umfpay_direct_key_config
    ADD CONSTRAINT pk_umfpay_direct_key_config PRIMARY KEY (id);

--
-- Name: wechat_direct_alloc_receiver pk_wechat_direct_alloc_receiver; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.wechat_direct_alloc_receiver
    ADD CONSTRAINT pk_wechat_direct_alloc_receiver PRIMARY KEY (id);

--
-- Name: wechat_direct_key_config pk_wechat_direct_key_config; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.wechat_direct_key_config
    ADD CONSTRAINT pk_wechat_direct_key_config PRIMARY KEY (id);

--
-- Name: wechat_isv_alloc_receiver pk_wechat_isv_alloc_receiver; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.wechat_isv_alloc_receiver
    ADD CONSTRAINT pk_wechat_isv_alloc_receiver PRIMARY KEY (id);

--
-- Name: wechat_isv_key_config pk_wechat_isv_key_config; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.wechat_isv_key_config
    ADD CONSTRAINT pk_wechat_isv_key_config PRIMARY KEY (id);

--
-- Name: wechat_transfer_config pk_wechat_transfer_config; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.wechat_transfer_config
    ADD CONSTRAINT pk_wechat_transfer_config PRIMARY KEY (id);

--
-- Name: xingyi_direct_key_config pk_xingyi_direct_key_config; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.xingyi_direct_key_config
    ADD CONSTRAINT pk_xingyi_direct_key_config PRIMARY KEY (id);

--
-- Name: yeepay_direct_key_config pk_yeepay_direct_key_config; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.yeepay_direct_key_config
    ADD CONSTRAINT pk_yeepay_direct_key_config PRIMARY KEY (id);

--
-- Name: yisheng_direct_key_config pk_yisheng_direct_key_config; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.yisheng_direct_key_config
    ADD CONSTRAINT pk_yisheng_direct_key_config PRIMARY KEY (id);

--
-- Name: yizhifubj_direct_key_config pk_yizhifubj_direct_key_config; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.yizhifubj_direct_key_config
    ADD CONSTRAINT pk_yizhifubj_direct_key_config PRIMARY KEY (id);

--
-- Name: youzan_direct_key_config pk_youzan_direct_key_config; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.youzan_direct_key_config
    ADD CONSTRAINT pk_youzan_direct_key_config PRIMARY KEY (id);

--
-- Name: ysep_key_config pk_ysep_key_config; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ysep_key_config
    ADD CONSTRAINT pk_ysep_key_config PRIMARY KEY (id);

--
-- Name: sheng_isv_channel_merchant sheng_isv_channel_merchant_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.sheng_isv_channel_merchant
    ADD CONSTRAINT sheng_isv_channel_merchant_pkey PRIMARY KEY (id);

--
-- Name: sheng_isv_key_config sheng_isv_key_config_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.sheng_isv_key_config
    ADD CONSTRAINT sheng_isv_key_config_pkey PRIMARY KEY (id);

--
-- Name: sheng_key_config sheng_key_config_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.sheng_key_config
    ADD CONSTRAINT sheng_key_config_pkey PRIMARY KEY (id);

--
-- Name: starter_audit_unipay_log starter_audit_unipay_log_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.starter_audit_unipay_log
    ADD CONSTRAINT starter_audit_unipay_log_pkey PRIMARY KEY (id);

--
-- Name: starter_platform_file_record starter_platform_file_record_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.starter_platform_file_record
    ADD CONSTRAINT starter_platform_file_record_pkey PRIMARY KEY (id);

--
-- Name: system_job_run system_job_run_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.system_job_run
    ADD CONSTRAINT system_job_run_pkey PRIMARY KEY (id);

--
-- Name: system_sensitive_word_hit system_sensitive_word_hit_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.system_sensitive_word_hit
    ADD CONSTRAINT system_sensitive_word_hit_pkey PRIMARY KEY (id);

--
-- Name: system_sensitive_word system_sensitive_word_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.system_sensitive_word
    ADD CONSTRAINT system_sensitive_word_pkey PRIMARY KEY (id);

--
-- Name: notify_notice_read uk_notify_notice_read; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.notify_notice_read
    ADD CONSTRAINT uk_notify_notice_read UNIQUE (user_id, notice_id);

--
-- Name: ums_direct_key_config ums_direct_key_config_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ums_direct_key_config
    ADD CONSTRAINT ums_direct_key_config_pkey PRIMARY KEY (id);

--
-- Name: union_key_config union_key_config_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.union_key_config
    ADD CONSTRAINT union_key_config_pkey PRIMARY KEY (id);

--
-- Name: vbill_isv_channel_merchant vbill_isv_channel_merchant_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.vbill_isv_channel_merchant
    ADD CONSTRAINT vbill_isv_channel_merchant_pkey PRIMARY KEY (id);

--
-- Name: vbill_isv_key_config vbill_isv_key_config_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.vbill_isv_key_config
    ADD CONSTRAINT vbill_isv_key_config_pkey PRIMARY KEY (id);

--
-- Name: wx_channel_app_capability wx_channel_app_capability_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.wx_channel_app_capability
    ADD CONSTRAINT wx_channel_app_capability_pkey PRIMARY KEY (id);

--
-- Name: wx_mch_app wx_mch_app_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.wx_mch_app
    ADD CONSTRAINT wx_mch_app_pkey PRIMARY KEY (id);

--
-- Name: wx_platform_app_capability wx_platform_app_capability_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.wx_platform_app_capability
    ADD CONSTRAINT wx_platform_app_capability_pkey PRIMARY KEY (id);

--
-- Name: wx_platform_app wx_platform_app_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.wx_platform_app
    ADD CONSTRAINT wx_platform_app_pkey PRIMARY KEY (id);

--
-- Name: idx_ai_chat_message_session; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_ai_chat_message_session ON public.ai_chat_message USING btree (session_id, id) WHERE (deleted = false);

--
-- Name: INDEX idx_ai_chat_message_session; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_ai_chat_message_session IS '会话消息时序';

--
-- Name: idx_ai_chat_session_user; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_ai_chat_session_user ON public.ai_chat_session USING btree (user_id, last_message_time DESC) WHERE (deleted = false);

--
-- Name: INDEX idx_ai_chat_session_user; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_ai_chat_session_user IS '用户会话列表排序';

--
-- Name: idx_alipay_transfer_config_channel; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_alipay_transfer_config_channel ON public.alipay_transfer_config USING btree (channel_mch_no, deleted);

--
-- Name: INDEX idx_alipay_transfer_config_channel; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_alipay_transfer_config_channel IS '按通道商户号查询转账配置';

--
-- Name: idx_alipay_transfer_scene_config_mch; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_alipay_transfer_scene_config_mch ON public.alipay_transfer_scene_config USING btree (channel_mch_no, deleted);

--
-- Name: INDEX idx_alipay_transfer_scene_config_mch; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_alipay_transfer_scene_config_mch IS '按通道商户号查询转账场景列表';

--
-- Name: idx_audit_login_log_user_time; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_audit_login_log_user_time ON public.starter_audit_login_log USING btree (user_id, login_time);

--
-- Name: INDEX idx_audit_login_log_user_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_audit_login_log_user_time IS '登录日志按用户+登录时间检索';

--
-- Name: idx_audit_operate_log_operate_time; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_audit_operate_log_operate_time ON public.starter_audit_operate_log USING btree (operate_id, operate_time);

--
-- Name: INDEX idx_audit_operate_log_operate_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_audit_operate_log_operate_time IS '操作日志按操作人+操作时间检索';

--
-- Name: idx_base_street_area_code; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_base_street_area_code ON public.base_street USING btree (area_code);

--
-- Name: INDEX idx_base_street_area_code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_base_street_area_code IS '按区县编码查询街道';

--
-- Name: idx_base_user_protocol_type_client; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_base_user_protocol_type_client ON public.base_user_protocol USING btree (type, client_type);

--
-- Name: INDEX idx_base_user_protocol_type_client; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_base_user_protocol_type_client IS '按协议类型与终端类型查询';

--
-- Name: idx_device_channel_terminal_channel_mch_no; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_device_channel_terminal_channel_mch_no ON public.device_channel_terminal USING btree (channel_mch_no);

--
-- Name: INDEX idx_device_channel_terminal_channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_device_channel_terminal_channel_mch_no IS '按通道商户号查询终端';

--
-- Name: idx_device_channel_terminal_mch_no; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_device_channel_terminal_mch_no ON public.device_channel_terminal USING btree (mch_no);

--
-- Name: INDEX idx_device_channel_terminal_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_device_channel_terminal_mch_no IS '商户编号关联查询';

--
-- Name: idx_device_channel_terminal_status; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_device_channel_terminal_status ON public.device_channel_terminal USING btree (status);

--
-- Name: INDEX idx_device_channel_terminal_status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_device_channel_terminal_status IS '状态筛选';

--
-- Name: idx_device_qr_code_mch_no; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_device_qr_code_mch_no ON public.device_qr_code USING btree (mch_no);

--
-- Name: INDEX idx_device_qr_code_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_device_qr_code_mch_no IS '商户码牌列表查询';

--
-- Name: idx_device_qr_code_store_no; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_device_qr_code_store_no ON public.device_qr_code USING btree (store_no);

--
-- Name: INDEX idx_device_qr_code_store_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_device_qr_code_store_no IS '按门店号查询二维码设备';

--
-- Name: idx_device_terminal_channel_bind_mch; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_device_terminal_channel_bind_mch ON public.device_terminal_channel_bind USING btree (mch_no);

--
-- Name: INDEX idx_device_terminal_channel_bind_mch; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_device_terminal_channel_bind_mch IS '商户编号关联查询';

--
-- Name: idx_device_terminal_channel_bind_system; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_device_terminal_channel_bind_system ON public.device_terminal_channel_bind USING btree (system_terminal_no);

--
-- Name: INDEX idx_device_terminal_channel_bind_system; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_device_terminal_channel_bind_system IS '按商户终端号查询绑定';

--
-- Name: idx_device_terminal_mch_no; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_device_terminal_mch_no ON public.device_terminal USING btree (mch_no);

--
-- Name: INDEX idx_device_terminal_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_device_terminal_mch_no IS '商户编号关联查询';

--
-- Name: idx_device_terminal_store_no; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_device_terminal_store_no ON public.device_terminal USING btree (store_no);

--
-- Name: INDEX idx_device_terminal_store_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_device_terminal_store_no IS '按门店号查询设备';

--
-- Name: idx_device_virtual_batch_no; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_device_virtual_batch_no ON public.device_virtual USING btree (batch_no);

--
-- Name: INDEX idx_device_virtual_batch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_device_virtual_batch_no IS '批次号索引';

--
-- Name: idx_device_virtual_mch_app; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_device_virtual_mch_app ON public.device_virtual USING btree (mch_no, app_id);

--
-- Name: INDEX idx_device_virtual_mch_app; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_device_virtual_mch_app IS '按商户+应用查询播报打印设备';

--
-- Name: idx_device_virtual_mch_store; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_device_virtual_mch_store ON public.device_virtual USING btree (mch_no, store_no);

--
-- Name: INDEX idx_device_virtual_mch_store; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_device_virtual_mch_store IS '按商户+门店查询设备';

--
-- Name: idx_douyin_transfer_config_mch; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_douyin_transfer_config_mch ON public.douyin_transfer_config USING btree (channel_mch_no, deleted);

--
-- Name: INDEX idx_douyin_transfer_config_mch; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_douyin_transfer_config_mch IS '按通道商户号查询转账配置';

--
-- Name: idx_dy_channel_app_cap_mch; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_dy_channel_app_cap_mch ON public.dy_channel_app_capability USING btree (mch_no);

--
-- Name: INDEX idx_dy_channel_app_cap_mch; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_dy_channel_app_cap_mch IS '商户编号关联查询';

--
-- Name: idx_dy_channel_app_cap_ref; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_dy_channel_app_cap_ref ON public.dy_channel_app_capability USING btree (app_scope, dy_app_ref_id);

--
-- Name: INDEX idx_dy_channel_app_cap_ref; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_dy_channel_app_cap_ref IS '按应用范围+应用引用查询能力';

--
-- Name: idx_dy_mch_app_app_type; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_dy_mch_app_app_type ON public.dy_mch_app USING btree (mch_no, app_type);

--
-- Name: INDEX idx_dy_mch_app_app_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_dy_mch_app_app_type IS '按商户编号+应用类型查询';

--
-- Name: idx_dy_platform_app_app_type; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_dy_platform_app_app_type ON public.dy_platform_app USING btree (app_type);

--
-- Name: INDEX idx_dy_platform_app_app_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_dy_platform_app_app_type IS '按应用类型筛选';

--
-- Name: idx_easy_pay_order_order_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_easy_pay_order_order_id ON public.easy_pay_order USING btree (order_id);

--
-- Name: INDEX idx_easy_pay_order_order_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_easy_pay_order_order_id IS '按支付订单 ID 查询';

--
-- Name: idx_easy_pay_order_out_trade_no; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_easy_pay_order_out_trade_no ON public.easy_pay_order USING btree (out_trade_no);

--
-- Name: INDEX idx_easy_pay_order_out_trade_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_easy_pay_order_out_trade_no IS '外部单号查询';

--
-- Name: idx_easy_pay_order_pid_out; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_easy_pay_order_pid_out ON public.easy_pay_order USING btree (pid, out_trade_no);

--
-- Name: INDEX idx_easy_pay_order_pid_out; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_easy_pay_order_pid_out IS '按易支付商户号+商户订单号查询';

--
-- Name: idx_easy_pay_order_trade_no; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_easy_pay_order_trade_no ON public.easy_pay_order USING btree (trade_no);

--
-- Name: INDEX idx_easy_pay_order_trade_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_easy_pay_order_trade_no IS '按平台交易号查询';

--
-- Name: idx_gateway_cashier_item_bucket; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_gateway_cashier_item_bucket ON public.pay_gateway_cashier_item USING btree (app_id, cashier_type, client_env);

--
-- Name: INDEX idx_gateway_cashier_item_bucket; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_gateway_cashier_item_bucket IS '按应用+收银类型+客户端环境查询收银台项';

--
-- Name: idx_gateway_cashier_item_mch; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_gateway_cashier_item_mch ON public.pay_gateway_cashier_item USING btree (mch_no);

--
-- Name: INDEX idx_gateway_cashier_item_mch; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_gateway_cashier_item_mch IS '商户编号关联查询';

--
-- Name: idx_gateway_order_app_biz; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_gateway_order_app_biz ON public.pay_gateway_order USING btree (app_id, biz_order_no);

--
-- Name: INDEX idx_gateway_order_app_biz; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_gateway_order_app_biz IS '按应用+业务订单号查询';

--
-- Name: idx_gateway_order_mch_create_time; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_gateway_order_mch_create_time ON public.pay_gateway_order USING btree (mch_no, create_time);

--
-- Name: INDEX idx_gateway_order_mch_create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_gateway_order_mch_create_time IS '商户维度按创建时间检索';

--
-- Name: idx_gateway_order_mch_store; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_gateway_order_mch_store ON public.pay_gateway_order USING btree (mch_no, store_no);

--
-- Name: INDEX idx_gateway_order_mch_store; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_gateway_order_mch_store IS '按商户+门店维度查询';

--
-- Name: idx_iam_role_code_role_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_iam_role_code_role_id ON public.iam_role_code USING btree (role_id);

--
-- Name: INDEX idx_iam_role_code_role_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_iam_role_code_role_id IS '角色权限码关联表角色ID索引';

--
-- Name: idx_iam_user_info_client_email; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_iam_user_info_client_email ON public.iam_user_info USING btree (client_code, email) WHERE ((deleted = false) AND (email IS NOT NULL) AND ((email)::text <> ''::text));

--
-- Name: INDEX idx_iam_user_info_client_email; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_iam_user_info_client_email IS '用户信息表终端邮箱索引';

--
-- Name: idx_iam_user_info_client_phone; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_iam_user_info_client_phone ON public.iam_user_info USING btree (client_code, phone) WHERE ((deleted = false) AND (phone IS NOT NULL) AND ((phone)::text <> ''::text));

--
-- Name: INDEX idx_iam_user_info_client_phone; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_iam_user_info_client_phone IS '用户信息表终端手机号索引';

--
-- Name: idx_iam_user_passkey_user_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_iam_user_passkey_user_id ON public.iam_user_passkey USING btree (user_id);

--
-- Name: INDEX idx_iam_user_passkey_user_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_iam_user_passkey_user_id IS '按用户 ID 查询已绑定通行密钥';

--
-- Name: idx_iam_user_social_user_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_iam_user_social_user_id ON public.iam_user_social USING btree (user_id);

--
-- Name: INDEX idx_iam_user_social_user_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_iam_user_social_user_id IS '按用户 ID 查询第三方账号绑定';

--
-- Name: idx_mch_app_info_mch_no; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_mch_app_info_mch_no ON public.mch_app_info USING btree (mch_no);

--
-- Name: INDEX idx_mch_app_info_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_mch_app_info_mch_no IS '商户编号索引';

--
-- Name: idx_mch_credential_mch_no; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_mch_credential_mch_no ON public.mch_credential USING btree (mch_no);

--
-- Name: INDEX idx_mch_credential_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_mch_credential_mch_no IS '商户编号索引';

--
-- Name: idx_mch_info_status; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_mch_info_status ON public.mch_info USING btree (status);

--
-- Name: INDEX idx_mch_info_status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_mch_info_status IS '状态筛选';

--
-- Name: idx_mch_notice_record_create_time; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_mch_notice_record_create_time ON public.mch_notice_record USING btree (create_time DESC);

--
-- Name: INDEX idx_mch_notice_record_create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_mch_notice_record_create_time IS '通知投递记录按创建时间分页';

--
-- Name: idx_mch_notice_record_task_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_mch_notice_record_task_id ON public.mch_notice_record USING btree (task_id);

--
-- Name: INDEX idx_mch_notice_record_task_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_mch_notice_record_task_id IS '按通知任务 ID 查询投递记录';

--
-- Name: idx_mch_notice_task_biz_no; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_mch_notice_task_biz_no ON public.mch_notice_task USING btree (biz_no);

--
-- Name: INDEX idx_mch_notice_task_biz_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_mch_notice_task_biz_no IS '按业务单号查询通知任务';

--
-- Name: idx_mch_notice_task_create_time; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_mch_notice_task_create_time ON public.mch_notice_task USING btree (create_time DESC);

--
-- Name: INDEX idx_mch_notice_task_create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_mch_notice_task_create_time IS '通知任务按创建时间分页';

--
-- Name: idx_mch_notice_task_next_time; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_mch_notice_task_next_time ON public.mch_notice_task USING btree (next_time) WHERE ((deleted = false) AND (success = false));

--
-- Name: INDEX idx_mch_notice_task_next_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_mch_notice_task_next_time IS '未成功任务按下次执行时间扫描';

--
-- Name: idx_mch_notice_task_success; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_mch_notice_task_success ON public.mch_notice_task USING btree (success);

--
-- Name: INDEX idx_mch_notice_task_success; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_mch_notice_task_success IS '按投递结果筛选';

--
-- Name: idx_mch_store_info_mch_default; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_mch_store_info_mch_default ON public.mch_store_info USING btree (mch_no, default_store);

--
-- Name: INDEX idx_mch_store_info_mch_default; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_mch_store_info_mch_default IS '按商户编号查默认门店';

--
-- Name: idx_mch_store_info_mch_no; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_mch_store_info_mch_no ON public.mch_store_info USING btree (mch_no, deleted);

--
-- Name: INDEX idx_mch_store_info_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_mch_store_info_mch_no IS '按商户编号查询门店列表';

--
-- Name: idx_mch_wx_domain_verify_mch_no; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_mch_wx_domain_verify_mch_no ON public.mch_wx_domain_verify USING btree (mch_no);

--
-- Name: INDEX idx_mch_wx_domain_verify_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_mch_wx_domain_verify_mch_no IS '商户编号关联查询';

--
-- Name: idx_mch_wx_domain_verify_platform; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_mch_wx_domain_verify_platform ON public.mch_wx_domain_verify USING btree (platform);

--
-- Name: INDEX idx_mch_wx_domain_verify_platform; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_mch_wx_domain_verify_platform IS '按平台筛选';

--
-- Name: idx_normal_order_app_biz; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_normal_order_app_biz ON public.pay_normal_order USING btree (app_id, biz_order_no);

--
-- Name: INDEX idx_normal_order_app_biz; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_normal_order_app_biz IS '按应用+业务订单号查询';

--
-- Name: idx_normal_order_consumer; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_normal_order_consumer ON public.pay_normal_order USING btree (channel, openid, pay_time DESC) WHERE ((deleted = false) AND ((status)::text = 'paid'::text));

--
-- Name: INDEX idx_normal_order_consumer; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_normal_order_consumer IS '消费端订单查询';

--
-- Name: idx_normal_order_mch_create_time; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_normal_order_mch_create_time ON public.pay_normal_order USING btree (mch_no, create_time);

--
-- Name: INDEX idx_normal_order_mch_create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_normal_order_mch_create_time IS '商户维度按创建时间检索';

--
-- Name: idx_normal_order_mch_store; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_normal_order_mch_store ON public.pay_normal_order USING btree (mch_no, store_no);

--
-- Name: INDEX idx_normal_order_mch_store; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_normal_order_mch_store IS '按商户+门店维度查询';

--
-- Name: idx_notify_mail_record_create_time; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_notify_mail_record_create_time ON public.notify_mail_record USING btree (create_time);

--
-- Name: INDEX idx_notify_mail_record_create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_notify_mail_record_create_time IS '发送记录创建时间索引';

--
-- Name: idx_notify_mail_record_receiver_email; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_notify_mail_record_receiver_email ON public.notify_mail_record USING btree (receiver_email);

--
-- Name: INDEX idx_notify_mail_record_receiver_email; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_notify_mail_record_receiver_email IS '收件邮箱索引';

--
-- Name: idx_notify_mail_record_status; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_notify_mail_record_status ON public.notify_mail_record USING btree (status);

--
-- Name: INDEX idx_notify_mail_record_status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_notify_mail_record_status IS '发送状态索引';

--
-- Name: idx_notify_message_biz; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_notify_message_biz ON public.notify_message USING btree (biz_type, biz_no);

--
-- Name: INDEX idx_notify_message_biz; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_notify_message_biz IS '按业务单反查消息';

--
-- Name: idx_notify_message_sender; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_notify_message_sender ON public.notify_message USING btree (sender_id, create_time) WHERE ((deleted = false) AND (sender_id IS NOT NULL));

--
-- Name: INDEX idx_notify_message_sender; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_notify_message_sender IS '按发送人追溯已发消息';

--
-- Name: idx_notify_message_user; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_notify_message_user ON public.notify_message USING btree (user_id, deleted, is_read);

--
-- Name: INDEX idx_notify_message_user; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_notify_message_user IS '按用户查询站内信';

--
-- Name: idx_notify_notice_audience_status; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_notify_notice_audience_status ON public.notify_notice USING btree (audience, status, effective_time) WHERE (deleted = false);

--
-- Name: INDEX idx_notify_notice_audience_status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_notify_notice_audience_status IS '按受众与状态筛选公告';

--
-- Name: idx_notify_notice_read_notice; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_notify_notice_read_notice ON public.notify_notice_read USING btree (notice_id);

--
-- Name: INDEX idx_notify_notice_read_notice; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_notify_notice_read_notice IS '按公告统计已读明细';

--
-- Name: idx_notify_notice_read_user; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_notify_notice_read_user ON public.notify_notice_read USING btree (user_id);

--
-- Name: INDEX idx_notify_notice_read_user; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_notify_notice_read_user IS '按用户查询公告阅读记录';

--
-- Name: idx_notify_notice_status; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_notify_notice_status ON public.notify_notice USING btree (status, deleted, effective_time, expire_time);

--
-- Name: INDEX idx_notify_notice_status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_notify_notice_status IS '按状态+生效/失效时间筛选有效公告';

--
-- Name: idx_password_history_user_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_password_history_user_id ON public.iam_user_password_history USING btree (user_id);

--
-- Name: INDEX idx_password_history_user_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_password_history_user_id IS '用户ID索引';

--
-- Name: idx_pay_abnormal_order_create_time; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_abnormal_order_create_time ON public.pay_abnormal_order USING btree (create_time);

--
-- Name: INDEX idx_pay_abnormal_order_create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_abnormal_order_create_time IS '按发现时间查询';

--
-- Name: idx_pay_alloc_auto_task_plan; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_alloc_auto_task_plan ON public.pay_alloc_auto_task USING btree (status, plan_time) WHERE (deleted = false);

--
-- Name: INDEX idx_pay_alloc_auto_task_plan; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_alloc_auto_task_plan IS '待执行任务按计划时间检索';

--
-- Name: idx_pay_alloc_detail_alloc_no; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_alloc_detail_alloc_no ON public.pay_alloc_detail USING btree (alloc_no);

--
-- Name: INDEX idx_pay_alloc_detail_alloc_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_alloc_detail_alloc_no IS '分账单号反查明细';

--
-- Name: idx_pay_alloc_group_mch; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_alloc_group_mch ON public.pay_alloc_group USING btree (mch_no);

--
-- Name: INDEX idx_pay_alloc_group_mch; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_alloc_group_mch IS '商户维度检索';

--
-- Name: idx_pay_alloc_group_member_group; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_alloc_group_member_group ON public.pay_alloc_group_member USING btree (group_id);

--
-- Name: INDEX idx_pay_alloc_group_member_group; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_alloc_group_member_group IS '按组查成员';

--
-- Name: idx_pay_alloc_order_mch_create_time; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_alloc_order_mch_create_time ON public.pay_alloc_order USING btree (mch_no, create_time);

--
-- Name: INDEX idx_pay_alloc_order_mch_create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_alloc_order_mch_create_time IS '商户维度按创建时间检索';

--
-- Name: idx_pay_alloc_order_out_alloc; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_alloc_order_out_alloc ON public.pay_alloc_order USING btree (out_alloc_no);

--
-- Name: INDEX idx_pay_alloc_order_out_alloc; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_alloc_order_out_alloc IS '外部分账单号反查';

--
-- Name: idx_pay_alloc_order_status_time; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_alloc_order_status_time ON public.pay_alloc_order USING btree (status, create_time);

--
-- Name: INDEX idx_pay_alloc_order_status_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_alloc_order_status_time IS '定时同步扫描';

--
-- Name: idx_pay_alloc_order_trade_no; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_alloc_order_trade_no ON public.pay_alloc_order USING btree (trade_no);

--
-- Name: INDEX idx_pay_alloc_order_trade_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_alloc_order_trade_no IS '原支付交易号反查分账单';

--
-- Name: idx_pay_blacklist_status; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_blacklist_status ON public.pay_blacklist USING btree (status);

--
-- Name: INDEX idx_pay_blacklist_status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_blacklist_status IS '状态筛选';

--
-- Name: idx_pay_blacklist_type_value; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_blacklist_type_value ON public.pay_blacklist USING btree (type, value);

--
-- Name: INDEX idx_pay_blacklist_type_value; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_blacklist_type_value IS '按类型+值查询黑名单';

--
-- Name: idx_pay_callback_record_channel_mch_no; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_callback_record_channel_mch_no ON public.pay_callback_record USING btree (channel_mch_no);

--
-- Name: INDEX idx_pay_callback_record_channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_callback_record_channel_mch_no IS '按通道商户号查询回调';

--
-- Name: idx_pay_callback_record_create_time; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_callback_record_create_time ON public.pay_callback_record USING btree (create_time DESC);

--
-- Name: INDEX idx_pay_callback_record_create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_callback_record_create_time IS '回调流水按创建时间分页';

--
-- Name: idx_pay_callback_record_mch_no; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_callback_record_mch_no ON public.pay_callback_record USING btree (mch_no);

--
-- Name: INDEX idx_pay_callback_record_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_callback_record_mch_no IS '商户编号关联查询';

--
-- Name: idx_pay_callback_record_product; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_callback_record_product ON public.pay_callback_record USING btree (product);

--
-- Name: INDEX idx_pay_callback_record_product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_callback_record_product IS '按支付产品筛选';

--
-- Name: idx_pay_close_record_timeout_failure; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_close_record_timeout_failure ON public.pay_close_record USING btree (trade_no, create_time) WHERE ((deleted = false) AND (closed = false) AND ((close_type)::text = 'timeout'::text));

--
-- Name: INDEX idx_pay_close_record_timeout_failure; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_close_record_timeout_failure IS '历史超时关单失败';

--
-- Name: idx_pay_close_retry_due; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_close_retry_due ON public.pay_close_retry USING btree (trade_type, next_retry_time) WHERE ((deleted = false) AND ((status)::text = 'waiting'::text));

--
-- Name: INDEX idx_pay_close_retry_due; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_close_retry_due IS '到期关单重试';

--
-- Name: idx_pay_complaint_mch_no; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_complaint_mch_no ON public.pay_complaint USING btree (mch_no);

--
-- Name: INDEX idx_pay_complaint_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_complaint_mch_no IS '商户编号查询';

--
-- Name: idx_pay_complaint_nego_complaint; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_complaint_nego_complaint ON public.pay_complaint_nego USING btree (complaint_id);

--
-- Name: INDEX idx_pay_complaint_nego_complaint; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_complaint_nego_complaint IS '投诉单时间线查询';

--
-- Name: idx_pay_complaint_notify_config_mch_no; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_complaint_notify_config_mch_no ON public.pay_complaint_notify_config USING btree (mch_no);

--
-- Name: INDEX idx_pay_complaint_notify_config_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_complaint_notify_config_mch_no IS '商户编号查询';

--
-- Name: idx_pay_complaint_notify_record_complaint; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_complaint_notify_record_complaint ON public.pay_complaint_notify_record USING btree (channel, platform, channel_complaint_id);

--
-- Name: INDEX idx_pay_complaint_notify_record_complaint; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_complaint_notify_record_complaint IS '投诉单查询';

--
-- Name: idx_pay_complaint_notify_record_notify; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_complaint_notify_record_notify ON public.pay_complaint_notify_record USING btree (channel, notify_id);

--
-- Name: INDEX idx_pay_complaint_notify_record_notify; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_complaint_notify_record_notify IS '通知号查询';

--
-- Name: idx_pay_complaint_platform_status; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_complaint_platform_status ON public.pay_complaint USING btree (platform, status);

--
-- Name: INDEX idx_pay_complaint_platform_status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_complaint_platform_status IS '平台状态查询';

--
-- Name: idx_pay_complaint_status_overdue; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_complaint_status_overdue ON public.pay_complaint USING btree (status, overdue);

--
-- Name: INDEX idx_pay_complaint_status_overdue; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_complaint_status_overdue IS '状态超时查询';

--
-- Name: idx_pay_complaint_sync_record_task_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_complaint_sync_record_task_id ON public.pay_complaint_sync_record USING btree (task_id);

--
-- Name: INDEX idx_pay_complaint_sync_record_task_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_complaint_sync_record_task_id IS '任务明细查询';

--
-- Name: idx_pay_complaint_trade_no; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_complaint_trade_no ON public.pay_complaint USING btree (trade_no);

--
-- Name: INDEX idx_pay_complaint_trade_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_complaint_trade_no IS '平台交易号查询';

--
-- Name: idx_pay_easy_pay_refund_order_out_trade_no; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_easy_pay_refund_order_out_trade_no ON public.easy_pay_refund_order USING btree (out_trade_no);

--
-- Name: INDEX idx_pay_easy_pay_refund_order_out_trade_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_easy_pay_refund_order_out_trade_no IS '按商户订单号查询退款';

--
-- Name: idx_pay_easy_pay_refund_order_refund_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_easy_pay_refund_order_refund_id ON public.easy_pay_refund_order USING btree (refund_id);

--
-- Name: INDEX idx_pay_easy_pay_refund_order_refund_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_easy_pay_refund_order_refund_id IS '按平台退款单 ID 查询';

--
-- Name: idx_pay_easy_pay_refund_order_refund_no; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_easy_pay_refund_order_refund_no ON public.easy_pay_refund_order USING btree (refund_no);

--
-- Name: INDEX idx_pay_easy_pay_refund_order_refund_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_easy_pay_refund_order_refund_no IS '按商户退款号查询';

--
-- Name: idx_pay_fund_flow_create_time; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_fund_flow_create_time ON public.pay_fund_flow USING btree (create_time);

--
-- Name: INDEX idx_pay_fund_flow_create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_fund_flow_create_time IS '按流水时间范围查询';

--
-- Name: idx_pay_fund_flow_mch_time; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_fund_flow_mch_time ON public.pay_fund_flow USING btree (mch_no, create_time);

--
-- Name: INDEX idx_pay_fund_flow_mch_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_fund_flow_mch_time IS '商户维度时间段流水查询';

--
-- Name: idx_pay_gateway_order_status_expired; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_gateway_order_status_expired ON public.pay_gateway_order USING btree (status, expired_time) WHERE (deleted = false);

--
-- Name: INDEX idx_pay_gateway_order_status_expired; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_gateway_order_status_expired IS '超时关单扫描';

--
-- Name: idx_pay_gateway_pay_env_config_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_gateway_pay_env_config_id ON public.pay_gateway_pay_client_env USING btree (config_id);

--
-- Name: INDEX idx_pay_gateway_pay_env_config_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_gateway_pay_env_config_id IS '网关支付配置环境外键查询';

--
-- Name: idx_pay_md_product_code; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX idx_pay_md_product_code ON public.pay_md_product USING btree (code) WHERE (deleted = false);

--
-- Name: INDEX idx_pay_md_product_code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_md_product_code IS '产品编码唯一索引';

--
-- Name: idx_pay_refund_order_mch_finish; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_refund_order_mch_finish ON public.pay_refund_order USING btree (mch_no, finish_time);

--
-- Name: INDEX idx_pay_refund_order_mch_finish; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_refund_order_mch_finish IS '商户退款完成时间统计';

--
-- Name: idx_pay_refund_order_out_refund_no; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_refund_order_out_refund_no ON public.pay_refund_order USING btree (out_refund_no);

--
-- Name: INDEX idx_pay_refund_order_out_refund_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_refund_order_out_refund_no IS '外部退款单号反查';

--
-- Name: idx_pay_refund_order_relation_no; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_refund_order_relation_no ON public.pay_refund_order USING btree (relation_order_no);

--
-- Name: INDEX idx_pay_refund_order_relation_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_refund_order_relation_no IS '回调关联单号反查';

--
-- Name: idx_pay_refund_order_success_time; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_refund_order_success_time ON public.pay_refund_order USING btree (finish_time) WHERE ((deleted = false) AND ((status)::text = 'success'::text));

--
-- Name: INDEX idx_pay_refund_order_success_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_refund_order_success_time IS '成功退款完成时间统计';

--
-- Name: idx_pay_refund_order_trade_status; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_refund_order_trade_status ON public.pay_refund_order USING btree (trade_no, status) WHERE (deleted = false);

--
-- Name: INDEX idx_pay_refund_order_trade_status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_refund_order_trade_status IS '原交易退款状态查询';

--
-- Name: idx_pay_risk_hit_create_time; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_risk_hit_create_time ON public.pay_risk_hit USING btree (create_time DESC);

--
-- Name: INDEX idx_pay_risk_hit_create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_risk_hit_create_time IS '风控命中记录按创建时间分页';

--
-- Name: idx_pay_risk_hit_hit_type_value; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_risk_hit_hit_type_value ON public.pay_risk_hit USING btree (hit_type, hit_value);

--
-- Name: INDEX idx_pay_risk_hit_hit_type_value; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_risk_hit_hit_type_value IS '按命中类型+值查询';

--
-- Name: idx_pay_risk_hit_phase; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_risk_hit_phase ON public.pay_risk_hit USING btree (phase);

--
-- Name: INDEX idx_pay_risk_hit_phase; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_risk_hit_phase IS '按风控阶段筛选';

--
-- Name: idx_pay_risk_hit_trade_no; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_risk_hit_trade_no ON public.pay_risk_hit USING btree (trade_no);

--
-- Name: INDEX idx_pay_risk_hit_trade_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_risk_hit_trade_no IS '按交易号查询风控命中';

--
-- Name: idx_pay_trade_alloc_pending_time; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_trade_alloc_pending_time ON public.pay_trade USING btree (pay_time) WHERE ((deleted = false) AND ((alloc_status)::text = 'none'::text));

--
-- Name: INDEX idx_pay_trade_alloc_pending_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_trade_alloc_pending_time IS '待分账支付时间扫描';

--
-- Name: idx_pay_trade_container; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_trade_container ON public.pay_trade USING btree (container_id, trade_type);

--
-- Name: INDEX idx_pay_trade_container; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_trade_container IS '按业务容器+交易类型查询';

--
-- Name: idx_pay_trade_mch_channel; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_trade_mch_channel ON public.pay_trade USING btree (mch_no, channel_mch_no);

--
-- Name: INDEX idx_pay_trade_mch_channel; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_trade_mch_channel IS '按商户+通道商户维度查询';

--
-- Name: idx_pay_trade_mch_create_time; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_trade_mch_create_time ON public.pay_trade USING btree (mch_no, create_time);

--
-- Name: INDEX idx_pay_trade_mch_create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_trade_mch_create_time IS '商户维度按创建时间检索';

--
-- Name: idx_pay_trade_mch_pay_time; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_trade_mch_pay_time ON public.pay_trade USING btree (mch_no, pay_time);

--
-- Name: INDEX idx_pay_trade_mch_pay_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_trade_mch_pay_time IS '商户支付时间统计';

--
-- Name: idx_pay_trade_mch_store; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_trade_mch_store ON public.pay_trade USING btree (mch_no, store_no);

--
-- Name: INDEX idx_pay_trade_mch_store; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_trade_mch_store IS '按商户+门店维度查询';

--
-- Name: idx_pay_trade_out_order_no; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_trade_out_order_no ON public.pay_trade USING btree (out_order_no);

--
-- Name: INDEX idx_pay_trade_out_order_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_trade_out_order_no IS '按商户订单号查询交易';

--
-- Name: idx_pay_trade_relation_order_no; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_trade_relation_order_no ON public.pay_trade USING btree (relation_order_no);

--
-- Name: INDEX idx_pay_trade_relation_order_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_trade_relation_order_no IS '按关联订单号查询交易';

--
-- Name: idx_pay_trade_status_close; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_trade_status_close ON public.pay_trade USING btree (status, close_time) WHERE (deleted = false);

--
-- Name: INDEX idx_pay_trade_status_close; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_trade_status_close IS '关单纠正扫描';

--
-- Name: idx_pay_trade_status_create_time; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_trade_status_create_time ON public.pay_trade USING btree (status, create_time) WHERE (deleted = false);

--
-- Name: INDEX idx_pay_trade_status_create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_trade_status_create_time IS '按资金状态+创建时间扫描';

--
-- Name: idx_pay_trade_success_time; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_trade_success_time ON public.pay_trade USING btree (pay_time) WHERE ((deleted = false) AND ((status)::text = 'success'::text));

--
-- Name: INDEX idx_pay_trade_success_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_trade_success_time IS '成功支付时间统计';

--
-- Name: idx_pay_transfer_order_alipay_mch; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_transfer_order_alipay_mch ON public.pay_transfer_order_alipay USING btree (mch_no, create_time) WHERE (deleted = false);

--
-- Name: INDEX idx_pay_transfer_order_alipay_mch; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_transfer_order_alipay_mch IS '按商户编号+创建时间查询';

--
-- Name: idx_pay_transfer_order_alipay_status_time; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_transfer_order_alipay_status_time ON public.pay_transfer_order_alipay USING btree (status, create_time) WHERE (deleted = false);

--
-- Name: INDEX idx_pay_transfer_order_alipay_status_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_transfer_order_alipay_status_time IS '按状态+创建时间窗口扫描';

--
-- Name: idx_pay_transfer_order_douyin_mch; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_transfer_order_douyin_mch ON public.pay_transfer_order_douyin USING btree (mch_no, create_time) WHERE (deleted = false);

--
-- Name: INDEX idx_pay_transfer_order_douyin_mch; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_transfer_order_douyin_mch IS '按商户编号+创建时间查询';

--
-- Name: idx_pay_transfer_order_douyin_status_time; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_transfer_order_douyin_status_time ON public.pay_transfer_order_douyin USING btree (status, create_time) WHERE (deleted = false);

--
-- Name: INDEX idx_pay_transfer_order_douyin_status_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_transfer_order_douyin_status_time IS '按状态+创建时间窗口扫描';

--
-- Name: idx_pay_transfer_order_wechat_mch; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_transfer_order_wechat_mch ON public.pay_transfer_order_wechat USING btree (mch_no, create_time) WHERE (deleted = false);

--
-- Name: INDEX idx_pay_transfer_order_wechat_mch; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_transfer_order_wechat_mch IS '按商户编号+创建时间查询';

--
-- Name: idx_pay_transfer_order_wechat_status_time; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_transfer_order_wechat_status_time ON public.pay_transfer_order_wechat USING btree (status, create_time) WHERE (deleted = false);

--
-- Name: INDEX idx_pay_transfer_order_wechat_status_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_transfer_order_wechat_status_time IS '按状态+创建时间窗口扫描';

--
-- Name: idx_pay_transfer_trade_container; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_transfer_trade_container ON public.pay_transfer_trade USING btree (container_id, container_channel);

--
-- Name: INDEX idx_pay_transfer_trade_container; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_transfer_trade_container IS '按所属转账单+通道查询';

--
-- Name: idx_pay_transfer_trade_mch; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_transfer_trade_mch ON public.pay_transfer_trade USING btree (mch_no, create_time) WHERE (deleted = false);

--
-- Name: INDEX idx_pay_transfer_trade_mch; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_transfer_trade_mch IS '按商户编号+创建时间查询';

--
-- Name: idx_pay_transfer_trade_out_transfer; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_transfer_trade_out_transfer ON public.pay_transfer_trade USING btree (out_transfer_no);

--
-- Name: INDEX idx_pay_transfer_trade_out_transfer; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_transfer_trade_out_transfer IS '外部转账单号反查';

--
-- Name: idx_pay_transfer_trade_relation; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_transfer_trade_relation ON public.pay_transfer_trade USING btree (relation_no);

--
-- Name: INDEX idx_pay_transfer_trade_relation; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_transfer_trade_relation IS '回调关联单号反查';

--
-- Name: idx_pay_transfer_trade_status_time; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_pay_transfer_trade_status_time ON public.pay_transfer_trade USING btree (status, create_time) WHERE (deleted = false);

--
-- Name: INDEX idx_pay_transfer_trade_status_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_pay_transfer_trade_status_time IS '按状态+创建时间窗口扫描';

--
-- Name: idx_refund_order_app_biz; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_refund_order_app_biz ON public.pay_refund_order USING btree (app_id, biz_refund_no);

--
-- Name: INDEX idx_refund_order_app_biz; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_refund_order_app_biz IS '按应用+业务退款号查询';

--
-- Name: idx_refund_order_mch_create_time; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_refund_order_mch_create_time ON public.pay_refund_order USING btree (mch_no, create_time);

--
-- Name: INDEX idx_refund_order_mch_create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_refund_order_mch_create_time IS '商户维度按创建时间检索';

--
-- Name: idx_refund_order_mch_store; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_refund_order_mch_store ON public.pay_refund_order USING btree (mch_no, store_no);

--
-- Name: INDEX idx_refund_order_mch_store; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_refund_order_mch_store IS '按商户+门店维度查询';

--
-- Name: idx_refund_order_status_create_time; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_refund_order_status_create_time ON public.pay_refund_order USING btree (status, create_time) WHERE (deleted = false);

--
-- Name: INDEX idx_refund_order_status_create_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_refund_order_status_create_time IS '按退款状态+创建时间扫描';

--
-- Name: idx_starter_audit_unipay_log_mch_time; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_starter_audit_unipay_log_mch_time ON public.starter_audit_unipay_log USING btree (mch_no, operate_time DESC);

--
-- Name: INDEX idx_starter_audit_unipay_log_mch_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_starter_audit_unipay_log_mch_time IS '按商户编号+时间倒序查询审计日志';

--
-- Name: idx_starter_audit_unipay_log_req_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_starter_audit_unipay_log_req_id ON public.starter_audit_unipay_log USING btree (req_id);

--
-- Name: INDEX idx_starter_audit_unipay_log_req_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_starter_audit_unipay_log_req_id IS '请求号精确查询';

--
-- Name: idx_starter_audit_unipay_log_success_time; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_starter_audit_unipay_log_success_time ON public.starter_audit_unipay_log USING btree (success, operate_time DESC);

--
-- Name: INDEX idx_starter_audit_unipay_log_success_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_starter_audit_unipay_log_success_time IS '按成功标志+时间筛选审计日志';

--
-- Name: idx_starter_audit_unipay_log_time; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_starter_audit_unipay_log_time ON public.starter_audit_unipay_log USING btree (operate_time DESC);

--
-- Name: INDEX idx_starter_audit_unipay_log_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_starter_audit_unipay_log_time IS '审计日志按时间倒序分页';

--
-- Name: idx_starter_audit_unipay_log_trace; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_starter_audit_unipay_log_trace ON public.starter_audit_unipay_log USING btree (trace_id);

--
-- Name: INDEX idx_starter_audit_unipay_log_trace; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_starter_audit_unipay_log_trace IS '按链路追踪 ID 查询';

--
-- Name: idx_system_dict_item_dict_id; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_system_dict_item_dict_id ON public.system_dict_item USING btree (dict_id);

--
-- Name: INDEX idx_system_dict_item_dict_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_system_dict_item_dict_id IS '字典项按字典ID检索';

--
-- Name: idx_system_job_run_code_start; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_system_job_run_code_start ON public.system_job_run USING btree (job_code, start_time DESC, id DESC);

--
-- Name: INDEX idx_system_job_run_code_start; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_system_job_run_code_start IS '任务最近执行记录';

--
-- Name: idx_system_job_run_running; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_system_job_run_running ON public.system_job_run USING btree (start_time) WHERE ((status)::text = 'running'::text);

--
-- Name: INDEX idx_system_job_run_running; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_system_job_run_running IS '执行中任务巡检';

--
-- Name: idx_system_job_run_start; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_system_job_run_start ON public.system_job_run USING btree (start_time DESC, id DESC);

--
-- Name: INDEX idx_system_job_run_start; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_system_job_run_start IS '任务运行时间倒序';

--
-- Name: idx_system_job_run_success; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_system_job_run_success ON public.system_job_run USING btree (job_code, end_time DESC) WHERE ((status)::text = 'success'::text);

--
-- Name: INDEX idx_system_job_run_success; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_system_job_run_success IS '任务最近成功时间';

--
-- Name: idx_system_sensitive_word_hit_mch; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_system_sensitive_word_hit_mch ON public.system_sensitive_word_hit USING btree (mch_no, create_time);

--
-- Name: INDEX idx_system_sensitive_word_hit_mch; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_system_sensitive_word_hit_mch IS '按商户编号+时间查询命中记录';

--
-- Name: idx_system_sensitive_word_hit_scene; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_system_sensitive_word_hit_scene ON public.system_sensitive_word_hit USING btree (scene);

--
-- Name: INDEX idx_system_sensitive_word_hit_scene; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_system_sensitive_word_hit_scene IS '按场景筛选命中';

--
-- Name: idx_system_sensitive_word_hit_time; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_system_sensitive_word_hit_time ON public.system_sensitive_word_hit USING btree (create_time);

--
-- Name: INDEX idx_system_sensitive_word_hit_time; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_system_sensitive_word_hit_time IS '按时间分页/范围扫描';

--
-- Name: idx_system_sensitive_word_hit_word; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_system_sensitive_word_hit_word ON public.system_sensitive_word_hit USING btree (hit_word);

--
-- Name: INDEX idx_system_sensitive_word_hit_word; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_system_sensitive_word_hit_word IS '按命中词查询';

--
-- Name: idx_system_sensitive_word_status; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_system_sensitive_word_status ON public.system_sensitive_word USING btree (status);

--
-- Name: INDEX idx_system_sensitive_word_status; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_system_sensitive_word_status IS '状态筛选';

--
-- Name: idx_user_protocol_item_protocol; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_user_protocol_item_protocol ON public.base_user_protocol_item USING btree (protocol_id);

--
-- Name: INDEX idx_user_protocol_item_protocol; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_user_protocol_item_protocol IS '按协议 ID 查询条款项列表';

--
-- Name: idx_user_protocol_version_protocol; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_user_protocol_version_protocol ON public.base_user_protocol_version USING btree (protocol_id);

--
-- Name: INDEX idx_user_protocol_version_protocol; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_user_protocol_version_protocol IS '按协议 ID 查询版本列表';

--
-- Name: idx_wechat_transfer_config_app; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_wechat_transfer_config_app ON public.wechat_transfer_config USING btree (transfer_app_ref_id, deleted);

--
-- Name: INDEX idx_wechat_transfer_config_app; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_wechat_transfer_config_app IS '按发起应用引用查询';

--
-- Name: idx_wx_channel_app_cap_mch; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_wx_channel_app_cap_mch ON public.wx_channel_app_capability USING btree (mch_no);

--
-- Name: INDEX idx_wx_channel_app_cap_mch; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_wx_channel_app_cap_mch IS '商户编号关联查询';

--
-- Name: idx_wx_channel_app_cap_ref; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_wx_channel_app_cap_ref ON public.wx_channel_app_capability USING btree (app_scope, wx_app_ref_id);

--
-- Name: INDEX idx_wx_channel_app_cap_ref; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_wx_channel_app_cap_ref IS '按应用范围+应用引用查询能力';

--
-- Name: idx_wx_mch_app_app_type; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_wx_mch_app_app_type ON public.wx_mch_app USING btree (mch_no, app_type);

--
-- Name: INDEX idx_wx_mch_app_app_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_wx_mch_app_app_type IS '按商户编号+应用类型查询';

--
-- Name: idx_wx_platform_app_app_type; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_wx_platform_app_app_type ON public.wx_platform_app USING btree (app_type);

--
-- Name: INDEX idx_wx_platform_app_app_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.idx_wx_platform_app_app_type IS '按应用类型筛选';

--
-- Name: INDEX mch_user_mch_no_user_id_key; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.mch_user_mch_no_user_id_key IS '同一商户同一用户唯一';

--
-- Name: uk_adapay_direct_key_config_mch; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_adapay_direct_key_config_mch ON public.adapay_direct_key_config USING btree (channel_mch_no) WHERE (deleted = false);

--
-- Name: INDEX uk_adapay_direct_key_config_mch; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_adapay_direct_key_config_mch IS '同一通道商户密钥唯一';

--
-- Name: uk_alipay_direct_alloc_receiver; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_alipay_direct_alloc_receiver ON public.alipay_direct_alloc_receiver USING btree (channel_mch_no, receiver_type, account_hash) WHERE (deleted = false);

--
-- Name: INDEX uk_alipay_direct_alloc_receiver; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_alipay_direct_alloc_receiver IS '同一通道商户下同类型同账号接收方唯一';

--
-- Name: uk_alipay_direct_app_cap; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_alipay_direct_app_cap ON public.alipay_direct_app_capability USING btree (channel_mch_no, capability) WHERE (deleted = false);

--
-- Name: INDEX uk_alipay_direct_app_cap; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_alipay_direct_app_cap IS '同一通道商户下支付能力唯一';

--
-- Name: uk_alipay_direct_app_key_sandbox; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_alipay_direct_app_key_sandbox ON public.alipay_direct_app_key_config USING btree (alipay_direct_app_id, sandbox) WHERE (deleted = false);

--
-- Name: INDEX uk_alipay_direct_app_key_sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_alipay_direct_app_key_sandbox IS '同一应用同一环境密钥唯一';

--
-- Name: uk_alipay_direct_app_mch_channel_appid; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_alipay_direct_app_mch_channel_appid ON public.alipay_direct_app USING btree (mch_no, channel_mch_no, ali_app_id) WHERE (deleted = false);

--
-- Name: INDEX uk_alipay_direct_app_mch_channel_appid; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_alipay_direct_app_mch_channel_appid IS '同一通道商户下支付宝应用ID唯一';

--
-- Name: uk_alipay_direct_mch_uid; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_alipay_direct_mch_uid ON public.alipay_direct_channel_merchant USING btree (mch_no, alipay_user_id) WHERE (deleted = false);

--
-- Name: INDEX uk_alipay_direct_mch_uid; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_alipay_direct_mch_uid IS '同商户同支付宝账号唯一';

--
-- Name: uk_alipay_isv_alloc_receiver; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_alipay_isv_alloc_receiver ON public.alipay_isv_alloc_receiver USING btree (channel_mch_no, receiver_type, account_hash) WHERE (deleted = false);

--
-- Name: INDEX uk_alipay_isv_alloc_receiver; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_alipay_isv_alloc_receiver IS '同一通道商户下同类型同账号接收方唯一';

--
-- Name: uk_alipay_isv_app_appid; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_alipay_isv_app_appid ON public.alipay_isv_app USING btree (ali_app_id) WHERE (deleted = false);

--
-- Name: INDEX uk_alipay_isv_app_appid; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_alipay_isv_app_appid IS '支付宝服务商应用ID全局唯一';

--
-- Name: uk_alipay_isv_mch_uid; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_alipay_isv_mch_uid ON public.alipay_isv_channel_merchant USING btree (mch_no, alipay_user_id) WHERE (deleted = false);

--
-- Name: INDEX uk_alipay_isv_mch_uid; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_alipay_isv_mch_uid IS '同商户同支付宝账号唯一';

--
-- Name: uk_alipay_transfer_config_mch; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_alipay_transfer_config_mch ON public.alipay_transfer_config USING btree (channel_mch_no) WHERE (deleted = false);

--
-- Name: INDEX uk_alipay_transfer_config_mch; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_alipay_transfer_config_mch IS '同一通道商户仅一条转账配置';

--
-- Name: uk_alipay_transfer_scene_config_default; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_alipay_transfer_scene_config_default ON public.alipay_transfer_scene_config USING btree (channel_mch_no) WHERE ((is_default = true) AND (enabled = true) AND (deleted = false));

--
-- Name: INDEX uk_alipay_transfer_scene_config_default; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_alipay_transfer_scene_config_default IS '同一通道商户仅一个默认场景';

--
-- Name: uk_alipay_transfer_scene_config_scene; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_alipay_transfer_scene_config_scene ON public.alipay_transfer_scene_config USING btree (channel_mch_no, scene_name) WHERE (deleted = false);

--
-- Name: INDEX uk_alipay_transfer_scene_config_scene; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_alipay_transfer_scene_config_scene IS '同一通道商户转账场景不可重复';

--
-- Name: uk_baofu_direct_key_cmchno_sandbox; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_baofu_direct_key_cmchno_sandbox ON public.baofu_direct_key_config USING btree (channel_mch_no, sandbox) WHERE (deleted = false);

--
-- Name: INDEX uk_baofu_direct_key_cmchno_sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_baofu_direct_key_cmchno_sandbox IS '同一通道商户同一环境密钥唯一';

--
-- Name: uk_base_user_protocol_default; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_base_user_protocol_default ON public.base_user_protocol USING btree (type, client_type) WHERE ((deleted = false) AND (default_protocol = true));

--
-- Name: INDEX uk_base_user_protocol_default; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_base_user_protocol_default IS '同类型同客户端默认协议唯一';

--
-- Name: uk_cpcn_direct_key_cmchno_sandbox; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_cpcn_direct_key_cmchno_sandbox ON public.cpcn_direct_key_config USING btree (channel_mch_no, sandbox) WHERE (deleted = false);

--
-- Name: INDEX uk_cpcn_direct_key_cmchno_sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_cpcn_direct_key_cmchno_sandbox IS '同一通道商户同一环境密钥唯一';

--
-- Name: uk_device_mch_app_config_app; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_device_mch_app_config_app ON public.device_mch_app_config USING btree (app_id) WHERE (deleted = false);

--
-- Name: INDEX uk_device_mch_app_config_app; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_device_mch_app_config_app IS '一应用一行设备联动配置';

--
-- Name: uk_device_qr_code_code; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_device_qr_code_code ON public.device_qr_code USING btree (code) WHERE (deleted = false);

--
-- Name: INDEX uk_device_qr_code_code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_device_qr_code_code IS '二维码设备编码唯一';

--
-- Name: uk_device_terminal_channel_bind; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_device_terminal_channel_bind ON public.device_terminal_channel_bind USING btree (system_terminal_no, channel_terminal_id) WHERE (deleted = false);

--
-- Name: INDEX uk_device_terminal_channel_bind; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_device_terminal_channel_bind IS '商户终端+通道终端绑定唯一';

--
-- Name: uk_device_terminal_store_default; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_device_terminal_store_default ON public.device_terminal USING btree (store_no) WHERE ((default_terminal = true) AND (deleted = false));

--
-- Name: INDEX uk_device_terminal_store_default; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_device_terminal_store_default IS '同一门店至多一个默认终端';

--
-- Name: uk_device_terminal_terminal_no; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_device_terminal_terminal_no ON public.device_terminal USING btree (terminal_no) WHERE (deleted = false);

--
-- Name: INDEX uk_device_terminal_terminal_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_device_terminal_terminal_no IS '终端号唯一';

--
-- Name: uk_device_virtual_device_no; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_device_virtual_device_no ON public.device_virtual USING btree (device_no) WHERE ((deleted = false) AND (device_no IS NOT NULL));

--
-- Name: INDEX uk_device_virtual_device_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_device_virtual_device_no IS '设备号唯一';

--
-- Name: uk_dougong_isv_cmchno; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_dougong_isv_cmchno ON public.dougong_isv_channel_merchant USING btree (channel_mch_no) WHERE (deleted = false);

--
-- Name: INDEX uk_dougong_isv_cmchno; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_dougong_isv_cmchno IS '通道商户号唯一';

--
-- Name: uk_dougong_isv_key_product; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_dougong_isv_key_product ON public.dougong_isv_key_config USING btree (product) WHERE (deleted = false);

--
-- Name: INDEX uk_dougong_isv_key_product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_dougong_isv_key_product IS '服务商密钥按产品全局唯一';

--
-- Name: uk_dougong_isv_mch_mer; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_dougong_isv_mch_mer ON public.dougong_isv_channel_merchant USING btree (mch_no, merchant_no) WHERE (deleted = false);

--
-- Name: INDEX uk_dougong_isv_mch_mer; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_dougong_isv_mch_mer IS '同一商户下汇付商户号不重复';

--
-- Name: uk_douyin_direct_alloc_receiver; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_douyin_direct_alloc_receiver ON public.douyin_direct_alloc_receiver USING btree (channel_mch_no, receiver_type, account_hash) WHERE (deleted = false);

--
-- Name: INDEX uk_douyin_direct_alloc_receiver; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_douyin_direct_alloc_receiver IS '同一通道商户下同类型同账号接收方唯一';

--
-- Name: uk_douyin_direct_key_cmchno; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_douyin_direct_key_cmchno ON public.douyin_direct_key_config USING btree (channel_mch_no) WHERE (deleted = false);

--
-- Name: INDEX uk_douyin_direct_key_cmchno; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_douyin_direct_key_cmchno IS '同一通道商户密钥配置唯一';

--
-- Name: uk_douyin_direct_mch_dyid; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_douyin_direct_mch_dyid ON public.douyin_direct_channel_merchant USING btree (mch_no, dy_mch_id) WHERE (deleted = false);

--
-- Name: INDEX uk_douyin_direct_mch_dyid; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_douyin_direct_mch_dyid IS '同一商户下抖音商户号唯一';

--
-- Name: uk_douyin_transfer_config_mch; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_douyin_transfer_config_mch ON public.douyin_transfer_config USING btree (channel_mch_no) WHERE (deleted = false);

--
-- Name: INDEX uk_douyin_transfer_config_mch; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_douyin_transfer_config_mch IS '同一通道商户仅一条转账配置';

--
-- Name: uk_duolabao_direct_key_cmchno_sandbox; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_duolabao_direct_key_cmchno_sandbox ON public.duolabao_direct_key_config USING btree (channel_mch_no, sandbox) WHERE (deleted = false);

--
-- Name: INDEX uk_duolabao_direct_key_cmchno_sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_duolabao_direct_key_cmchno_sandbox IS '同一通道商户同一环境密钥唯一';

--
-- Name: uk_dy_channel_app_cap; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_dy_channel_app_cap ON public.dy_channel_app_capability USING btree (channel_mch_no, capability, app_scope) WHERE (deleted = false);

--
-- Name: INDEX uk_dy_channel_app_cap; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_dy_channel_app_cap IS '通道商户+能力+应用范围唯一';

--
-- Name: uk_dy_mch_app_mch_douyin; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_dy_mch_app_mch_douyin ON public.dy_mch_app USING btree (mch_no, douyin_app_id) WHERE (deleted = false);

--
-- Name: INDEX uk_dy_mch_app_mch_douyin; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_dy_mch_app_mch_douyin IS '同一商户下抖音 AppID 唯一';

--
-- Name: uk_dy_platform_app_cap_product; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_dy_platform_app_cap_product ON public.dy_platform_app_capability USING btree (product, capability) WHERE (deleted = false);

--
-- Name: INDEX uk_dy_platform_app_cap_product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_dy_platform_app_cap_product IS '产品+能力唯一';

--
-- Name: uk_dy_platform_app_dy_app_id; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_dy_platform_app_dy_app_id ON public.dy_platform_app USING btree (douyin_app_id) WHERE (deleted = false);

--
-- Name: INDEX uk_dy_platform_app_dy_app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_dy_platform_app_dy_app_id IS '抖音平台 AppID 唯一';

--
-- Name: uk_easy_pay_config_app_id; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_easy_pay_config_app_id ON public.easy_pay_config USING btree (app_id) WHERE (deleted = false);

--
-- Name: INDEX uk_easy_pay_config_app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_easy_pay_config_app_id IS '同一应用配置唯一';

--
-- Name: uk_easy_pay_config_pid; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_easy_pay_config_pid ON public.easy_pay_config USING btree (pid) WHERE (deleted = false);

--
-- Name: INDEX uk_easy_pay_config_pid; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_easy_pay_config_pid IS '同一易支付商户号配置唯一';

--
-- Name: uk_easy_pay_credential_app_id; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_easy_pay_credential_app_id ON public.easy_pay_credential USING btree (app_id) WHERE (deleted = false);

--
-- Name: INDEX uk_easy_pay_credential_app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_easy_pay_credential_app_id IS '同一应用凭证唯一';

--
-- Name: uk_easy_pay_credential_pid; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_easy_pay_credential_pid ON public.easy_pay_credential USING btree (pid) WHERE (deleted = false);

--
-- Name: INDEX uk_easy_pay_credential_pid; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_easy_pay_credential_pid IS '同一易支付商户号凭证唯一';

--
-- Name: uk_easy_pay_key_cmchno; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_easy_pay_key_cmchno ON public.easy_pay_key_config USING btree (channel_mch_no) WHERE (deleted = false);

--
-- Name: INDEX uk_easy_pay_key_cmchno; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_easy_pay_key_cmchno IS '同一通道商户易支付密钥唯一';

--
-- Name: uk_easy_pay_key_mch_pid; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_easy_pay_key_mch_pid ON public.easy_pay_key_config USING btree (mch_no, partner_id) WHERE (deleted = false);

--
-- Name: INDEX uk_easy_pay_key_mch_pid; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_easy_pay_key_mch_pid IS '同一商户下易支付商户ID不重复';

--
-- Name: uk_easy_pay_order_app_out; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_easy_pay_order_app_out ON public.easy_pay_order USING btree (app_id, out_trade_no) WHERE (deleted = false);

--
-- Name: INDEX uk_easy_pay_order_app_out; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_easy_pay_order_app_out IS '同一应用下商户订单号唯一';

--
-- Name: uk_epaylinks_direct_key_cmchno_sandbox; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_epaylinks_direct_key_cmchno_sandbox ON public.epaylinks_direct_key_config USING btree (channel_mch_no, sandbox) WHERE (deleted = false);

--
-- Name: INDEX uk_epaylinks_direct_key_cmchno_sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_epaylinks_direct_key_cmchno_sandbox IS '同一通道商户同一环境密钥唯一';

--
-- Name: uk_fubei_direct_key_cmchno_sandbox; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_fubei_direct_key_cmchno_sandbox ON public.fubei_direct_key_config USING btree (channel_mch_no, sandbox) WHERE (deleted = false);

--
-- Name: INDEX uk_fubei_direct_key_cmchno_sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_fubei_direct_key_cmchno_sandbox IS '同一通道商户同一环境密钥唯一';

--
-- Name: uk_fuyou_direct_key_channel_mch; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_fuyou_direct_key_channel_mch ON public.fuyou_direct_key_config USING btree (channel_mch_no) WHERE (deleted = false);

--
-- Name: INDEX uk_fuyou_direct_key_channel_mch; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_fuyou_direct_key_channel_mch IS '通道商户号唯一';

--
-- Name: uk_fuyou_direct_mch_mchnt_cd; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_fuyou_direct_mch_mchnt_cd ON public.fuyou_direct_key_config USING btree (mch_no, mchnt_cd) WHERE (deleted = false);

--
-- Name: INDEX uk_fuyou_direct_mch_mchnt_cd; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_fuyou_direct_mch_mchnt_cd IS '同一商户下富友商户号唯一';

--
-- Name: uk_fuyou_isv_channel_mch_no; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_fuyou_isv_channel_mch_no ON public.fuyou_isv_channel_merchant USING btree (channel_mch_no) WHERE (deleted = false);

--
-- Name: INDEX uk_fuyou_isv_channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_fuyou_isv_channel_mch_no IS '通道商户号唯一';

--
-- Name: uk_fuyou_isv_key_prod_sandbox; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_fuyou_isv_key_prod_sandbox ON public.fuyou_isv_key_config USING btree (product, sandbox) WHERE (deleted = false);

--
-- Name: INDEX uk_fuyou_isv_key_prod_sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_fuyou_isv_key_prod_sandbox IS '同一产品同一环境密钥唯一';

--
-- Name: uk_fuyou_isv_mch_fuyou_no; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_fuyou_isv_mch_fuyou_no ON public.fuyou_isv_channel_merchant USING btree (mch_no, fuyou_mch_no) WHERE (deleted = false);

--
-- Name: INDEX uk_fuyou_isv_mch_fuyou_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_fuyou_isv_mch_fuyou_no IS '同一商户下富友商户号唯一';

--
-- Name: uk_fuyou_rsa_key_channel_mch; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_fuyou_rsa_key_channel_mch ON public.fuyou_rsa_key_config USING btree (channel_mch_no) WHERE (deleted = false);

--
-- Name: INDEX uk_fuyou_rsa_key_channel_mch; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_fuyou_rsa_key_channel_mch IS '通道商户号唯一';

--
-- Name: uk_fuyou_rsa_mch_product_mchnt; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_fuyou_rsa_mch_product_mchnt ON public.fuyou_rsa_key_config USING btree (mch_no, product, mchnt_cd) WHERE (deleted = false);

--
-- Name: INDEX uk_fuyou_rsa_mch_product_mchnt; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_fuyou_rsa_mch_product_mchnt IS '同一商户同一产品下富友商户号唯一';

--
-- Name: uk_gateway_order_mch_biz; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_gateway_order_mch_biz ON public.pay_gateway_order USING btree (mch_no, biz_order_no) WHERE (deleted = false);

--
-- Name: INDEX uk_gateway_order_mch_biz; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_gateway_order_mch_biz IS '同商户业务单号唯一';

--
-- Name: uk_gateway_order_order_no; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_gateway_order_order_no ON public.pay_gateway_order USING btree (order_no) WHERE (deleted = false);

--
-- Name: INDEX uk_gateway_order_order_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_gateway_order_order_no IS '网关订单号唯一';

--
-- Name: uk_helipay_key_channel_mch; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_helipay_key_channel_mch ON public.helipay_key_config USING btree (channel_mch_no) WHERE (deleted = false);

--
-- Name: INDEX uk_helipay_key_channel_mch; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_helipay_key_channel_mch IS '通道商户号唯一';

--
-- Name: uk_hkrt_isv_channel_merchant_channel_product_sandbox; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_hkrt_isv_channel_merchant_channel_product_sandbox ON public.hkrt_isv_channel_merchant USING btree (channel_mch_no, product, sandbox) WHERE (deleted = false);

--
-- Name: INDEX uk_hkrt_isv_channel_merchant_channel_product_sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_hkrt_isv_channel_merchant_channel_product_sandbox IS '通道商户+产品+环境唯一';

--
-- Name: uk_hkrt_isv_key_prod_sandbox; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_hkrt_isv_key_prod_sandbox ON public.hkrt_isv_key_config USING btree (product, sandbox) WHERE (deleted = false);

--
-- Name: INDEX uk_hkrt_isv_key_prod_sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_hkrt_isv_key_prod_sandbox IS '同一产品同一环境密钥唯一';

--
-- Name: uk_hmpay_isv_key_prod_sandbox; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_hmpay_isv_key_prod_sandbox ON public.hmpay_isv_key_config USING btree (product, sandbox) WHERE (deleted = false);

--
-- Name: INDEX uk_hmpay_isv_key_prod_sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_hmpay_isv_key_prod_sandbox IS '同一产品同一环境密钥唯一';

--
-- Name: uk_iam_mail_template_code_lang; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_iam_mail_template_code_lang ON public.iam_mail_template USING btree (template_code, language) WHERE (deleted = false);

--
-- Name: INDEX uk_iam_mail_template_code_lang; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_iam_mail_template_code_lang IS '同一场景同一语言仅一份覆盖';

--
-- Name: uk_iam_perm_code_code; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_iam_perm_code_code ON public.iam_perm_code USING btree (code) WHERE (deleted = false);

--
-- Name: INDEX uk_iam_perm_code_code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_iam_perm_code_code IS '权限码表编码唯一索引';

--
-- Name: uk_iam_role_code; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_iam_role_code ON public.iam_role USING btree (code) WHERE (deleted = false);

--
-- Name: INDEX uk_iam_role_code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_iam_role_code IS '角色编码全局唯一';

--
-- Name: uk_iam_role_code_role_code; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_iam_role_code_role_code ON public.iam_role_code USING btree (role_id, code_id);

--
-- Name: INDEX uk_iam_role_code_role_code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_iam_role_code_role_code IS '角色权限码绑定唯一';

--
-- Name: uk_iam_role_menu_role_menu; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_iam_role_menu_role_menu ON public.iam_role_menu USING btree (role_id, menu_id);

--
-- Name: INDEX uk_iam_role_menu_role_menu; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_iam_role_menu_role_menu IS '角色菜单绑定唯一';

--
-- Name: uk_iam_social_config_source; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_iam_social_config_source ON public.iam_social_login_config USING btree (source) WHERE (deleted = false);

--
-- Name: INDEX uk_iam_social_config_source; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_iam_social_config_source IS '同一社交登录来源唯一';

--
-- Name: uk_iam_user_info_client_account; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_iam_user_info_client_account ON public.iam_user_info USING btree (client_code, account) WHERE (deleted = false);

--
-- Name: INDEX uk_iam_user_info_client_account; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_iam_user_info_client_account IS '同一身份域下账号全局唯一';

--
-- Name: uk_iam_user_passkey_credential_id; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_iam_user_passkey_credential_id ON public.iam_user_passkey USING btree (credential_id) WHERE (deleted = false);

--
-- Name: INDEX uk_iam_user_passkey_credential_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_iam_user_passkey_credential_id IS 'WebAuthn 凭据全局唯一';

--
-- Name: uk_iam_user_role_user; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_iam_user_role_user ON public.iam_user_role USING btree (user_id);

--
-- Name: INDEX uk_iam_user_role_user; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_iam_user_role_user IS '用户单角色唯一';

--
-- Name: uk_iam_user_social_source_open_id; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_iam_user_social_source_open_id ON public.iam_user_social USING btree (source, open_id) WHERE (deleted = false);

--
-- Name: INDEX uk_iam_user_social_source_open_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_iam_user_social_source_open_id IS '同一第三方来源的 OpenID 唯一绑定';

--
-- Name: uk_iam_user_two_factor_user_id; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_iam_user_two_factor_user_id ON public.iam_user_two_factor USING btree (user_id) WHERE (deleted = false);

--
-- Name: INDEX uk_iam_user_two_factor_user_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_iam_user_two_factor_user_id IS '同一用户两步验证配置唯一';

--
-- Name: uk_jee_pay_key_channel_mch; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_jee_pay_key_channel_mch ON public.jee_pay_key_config USING btree (channel_mch_no) WHERE (deleted = false);

--
-- Name: INDEX uk_jee_pay_key_channel_mch; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_jee_pay_key_channel_mch IS '通道商户号唯一';

--
-- Name: uk_jlpay_direct_key_cmchno_sandbox; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_jlpay_direct_key_cmchno_sandbox ON public.jlpay_direct_key_config USING btree (channel_mch_no, sandbox) WHERE (deleted = false);

--
-- Name: INDEX uk_jlpay_direct_key_cmchno_sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_jlpay_direct_key_cmchno_sandbox IS '同一通道商户同一环境密钥唯一';

--
-- Name: uk_kuaiqian_direct_key_cmchno_sandbox; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_kuaiqian_direct_key_cmchno_sandbox ON public.kuaiqian_direct_key_config USING btree (channel_mch_no, sandbox) WHERE (deleted = false);

--
-- Name: INDEX uk_kuaiqian_direct_key_cmchno_sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_kuaiqian_direct_key_cmchno_sandbox IS '同一通道商户同一环境密钥唯一';

--
-- Name: uk_lakala_isv_channel_mch_no; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_lakala_isv_channel_mch_no ON public.lakala_isv_channel_merchant USING btree (channel_mch_no) WHERE (deleted = false);

--
-- Name: INDEX uk_lakala_isv_channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_lakala_isv_channel_mch_no IS '通道商户号唯一';

--
-- Name: uk_lakala_isv_key_prod_sandbox; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_lakala_isv_key_prod_sandbox ON public.lakala_isv_key_config USING btree (product, sandbox) WHERE (deleted = false);

--
-- Name: INDEX uk_lakala_isv_key_prod_sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_lakala_isv_key_prod_sandbox IS '同一产品同一环境密钥唯一';

--
-- Name: uk_lakala_isv_mch_lakala_no; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_lakala_isv_mch_lakala_no ON public.lakala_isv_channel_merchant USING btree (mch_no, lakala_mch_no) WHERE (deleted = false);

--
-- Name: INDEX uk_lakala_isv_mch_lakala_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_lakala_isv_mch_lakala_no IS '同一商户下拉卡拉商户号唯一';

--
-- Name: uk_leshua_isv_channel_mch_no; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_leshua_isv_channel_mch_no ON public.leshua_isv_channel_merchant USING btree (channel_mch_no) WHERE (deleted = false);

--
-- Name: INDEX uk_leshua_isv_channel_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_leshua_isv_channel_mch_no IS '通道商户号唯一';

--
-- Name: uk_leshua_isv_key_prod_sandbox; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_leshua_isv_key_prod_sandbox ON public.leshua_isv_key_config USING btree (product, sandbox) WHERE (deleted = false);

--
-- Name: INDEX uk_leshua_isv_key_prod_sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_leshua_isv_key_prod_sandbox IS '同一产品同一环境密钥唯一';

--
-- Name: uk_leshua_isv_mch_ls_no; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_leshua_isv_mch_ls_no ON public.leshua_isv_channel_merchant USING btree (mch_no, ls_mch_no) WHERE (deleted = false);

--
-- Name: INDEX uk_leshua_isv_mch_ls_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_leshua_isv_mch_ls_no IS '同一商户下乐刷商户号唯一';

--
-- Name: uk_llianpay_direct_key_cmchno_sandbox; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_llianpay_direct_key_cmchno_sandbox ON public.llianpay_direct_key_config USING btree (channel_mch_no, sandbox) WHERE (deleted = false);

--
-- Name: INDEX uk_llianpay_direct_key_cmchno_sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_llianpay_direct_key_cmchno_sandbox IS '同一通道商户同一环境密钥唯一';

--
-- Name: uk_long_pay_key_cmchno_sandbox; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_long_pay_key_cmchno_sandbox ON public.long_pay_direct_key_config USING btree (channel_mch_no, sandbox) WHERE (deleted = false);

--
-- Name: INDEX uk_long_pay_key_cmchno_sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_long_pay_key_cmchno_sandbox IS '同一通道商户同一环境密钥唯一';

--
-- Name: uk_mch_app_info_app_id; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_mch_app_info_app_id ON public.mch_app_info USING btree (app_id) WHERE (deleted = false);

--
-- Name: INDEX uk_mch_app_info_app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_mch_app_info_app_id IS '应用号唯一';

--
-- Name: uk_mch_app_info_default; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_mch_app_info_default ON public.mch_app_info USING btree (mch_no) WHERE ((default_app = true) AND (deleted = false));

--
-- Name: INDEX uk_mch_app_info_default; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_mch_app_info_default IS '每商户仅一个默认应用';

--
-- Name: uk_mch_channel_merchant_active_no; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_mch_channel_merchant_active_no ON public.mch_channel_merchant USING btree (channel_mch_no) WHERE (deleted = false);

--
-- Name: INDEX uk_mch_channel_merchant_active_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_mch_channel_merchant_active_no IS '有效通道商户号唯一';

--
-- Name: uk_mch_channel_merchant_mch_channel; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_mch_channel_merchant_mch_channel ON public.mch_channel_merchant USING btree (mch_no, channel_mch_no) WHERE (deleted = false);

--
-- Name: INDEX uk_mch_channel_merchant_mch_channel; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_mch_channel_merchant_mch_channel IS '商户下通道商户号唯一';

--
-- Name: uk_mch_info_mch_no; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_mch_info_mch_no ON public.mch_info USING btree (mch_no) WHERE (deleted = false);

--
-- Name: INDEX uk_mch_info_mch_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_mch_info_mch_no IS '商户号全局唯一';

--
-- Name: uk_mch_notice_task_biz; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_mch_notice_task_biz ON public.mch_notice_task USING btree (mch_no, app_id, event, biz_no, transport, format, source) WHERE (deleted = false);

--
-- Name: INDEX uk_mch_notice_task_biz; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_mch_notice_task_biz IS '通知任务幂等唯一';

--
-- Name: uk_mch_store_info_default; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_mch_store_info_default ON public.mch_store_info USING btree (mch_no) WHERE ((default_store = true) AND (deleted = false));

--
-- Name: INDEX uk_mch_store_info_default; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_mch_store_info_default IS '每商户仅一个默认门店';

--
-- Name: uk_mch_store_info_store_no; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_mch_store_info_store_no ON public.mch_store_info USING btree (store_no) WHERE (deleted = false);

--
-- Name: INDEX uk_mch_store_info_store_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_mch_store_info_store_no IS '门店号唯一';

--
-- Name: uk_mch_user_user_id; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_mch_user_user_id ON public.mch_user USING btree (user_id);

--
-- Name: INDEX uk_mch_user_user_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_mch_user_user_id IS '同一用户仅归属一个商户';

--
-- Name: uk_mch_wx_domain_verify_code; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_mch_wx_domain_verify_code ON public.mch_wx_domain_verify USING btree (verify_code) WHERE (deleted = false);

--
-- Name: INDEX uk_mch_wx_domain_verify_code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_mch_wx_domain_verify_code IS '域名校验码唯一';

--
-- Name: uk_mock_alloc_receiver; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_mock_alloc_receiver ON public.mock_alloc_receiver USING btree (channel_mch_no, receiver_type, account_hash) WHERE (deleted = false);

--
-- Name: INDEX uk_mock_alloc_receiver; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_mock_alloc_receiver IS '同一通道商户下同类型同账号接收方唯一';

--
-- Name: uk_mock_isv_channel_merchant_channel_mch; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_mock_isv_channel_merchant_channel_mch ON public.mock_isv_channel_merchant USING btree (channel_mch_no) WHERE (deleted = false);

--
-- Name: INDEX uk_mock_isv_channel_merchant_channel_mch; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_mock_isv_channel_merchant_channel_mch IS '通道商户号唯一';

--
-- Name: uk_mock_isv_info_isvno; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_mock_isv_info_isvno ON public.mock_isv_info USING btree (isv_no) WHERE (deleted = false);

--
-- Name: INDEX uk_mock_isv_info_isvno; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_mock_isv_info_isvno IS '服务商编号唯一';

--
-- Name: uk_mock_pay_credential_cmchno; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_mock_pay_credential_cmchno ON public.mock_pay_credential USING btree (channel_mch_no) WHERE (deleted = false);

--
-- Name: INDEX uk_mock_pay_credential_cmchno; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_mock_pay_credential_cmchno IS '通道商户号唯一';

--
-- Name: uk_normal_order_mch_biz; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_normal_order_mch_biz ON public.pay_normal_order USING btree (mch_no, biz_order_no) WHERE (deleted = false);

--
-- Name: INDEX uk_normal_order_mch_biz; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_normal_order_mch_biz IS '同商户业务单号唯一';

--
-- Name: uk_normal_order_order_no; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_normal_order_order_no ON public.pay_normal_order USING btree (order_no) WHERE (deleted = false);

--
-- Name: INDEX uk_normal_order_order_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_normal_order_order_no IS '普通订单号唯一';

--
-- Name: uk_notify_message_dedup; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_notify_message_dedup ON public.notify_message USING btree (dedup_key) WHERE ((deleted = false) AND (dedup_key IS NOT NULL));

--
-- Name: INDEX uk_notify_message_dedup; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_notify_message_dedup IS '同一事件同一收件人唯一';

--
-- Name: INDEX uk_notify_notice_read; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_notify_notice_read IS '同一用户同一通知已读记录唯一';

--
-- Name: uk_pay_abnormal_order_trade_pending; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_pay_abnormal_order_trade_pending ON public.pay_abnormal_order USING btree (trade_no) WHERE ((deleted = false) AND ((handle_status)::text = 'pending'::text));

--
-- Name: INDEX uk_pay_abnormal_order_trade_pending; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_pay_abnormal_order_trade_pending IS '同一交易仅一条待处理异常单';

--
-- Name: uk_pay_alloc_auto_rule_app; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_pay_alloc_auto_rule_app ON public.pay_alloc_auto_rule USING btree (app_id, channel_mch_no) WHERE (deleted = false);

--
-- Name: INDEX uk_pay_alloc_auto_rule_app; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_pay_alloc_auto_rule_app IS '应用与通道商户组合唯一';

--
-- Name: uk_pay_alloc_auto_task_trade; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_pay_alloc_auto_task_trade ON public.pay_alloc_auto_task USING btree (trade_no) WHERE (deleted = false);

--
-- Name: INDEX uk_pay_alloc_auto_task_trade; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_pay_alloc_auto_task_trade IS '交易号唯一';

--
-- Name: uk_pay_alloc_group_member; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_pay_alloc_group_member ON public.pay_alloc_group_member USING btree (group_id, receiver_ref_id) WHERE (deleted = false);

--
-- Name: INDEX uk_pay_alloc_group_member; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_pay_alloc_group_member IS '同组成员不重复';

--
-- Name: uk_pay_alloc_group_name; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_pay_alloc_group_name ON public.pay_alloc_group USING btree (channel_mch_no, name) WHERE (deleted = false);

--
-- Name: INDEX uk_pay_alloc_group_name; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_pay_alloc_group_name IS '通道商户下组名唯一';

--
-- Name: uk_pay_alloc_group_no; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_pay_alloc_group_no ON public.pay_alloc_group USING btree (group_no) WHERE (deleted = false);

--
-- Name: INDEX uk_pay_alloc_group_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_pay_alloc_group_no IS '分账组编号唯一';

--
-- Name: uk_pay_alloc_order_alloc_no; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_pay_alloc_order_alloc_no ON public.pay_alloc_order USING btree (alloc_no) WHERE (deleted = false);

--
-- Name: INDEX uk_pay_alloc_order_alloc_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_pay_alloc_order_alloc_no IS '平台分账单号唯一约束';

--
-- Name: uk_pay_alloc_order_mch_biz; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_pay_alloc_order_mch_biz ON public.pay_alloc_order USING btree (mch_no, biz_alloc_no) WHERE (deleted = false);

--
-- Name: INDEX uk_pay_alloc_order_mch_biz; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_pay_alloc_order_mch_biz IS '同商户分账单号唯一';

--
-- Name: uk_pay_blacklist_type_value_app; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_pay_blacklist_type_value_app ON public.pay_blacklist USING btree (type, value, COALESCE(wx_app_id, ''::character varying)) WHERE (deleted = false);

--
-- Name: INDEX uk_pay_blacklist_type_value_app; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_pay_blacklist_type_value_app IS '类型+值+微信应用唯一';

--
-- Name: uk_pay_close_retry_trade_no; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_pay_close_retry_trade_no ON public.pay_close_retry USING btree (trade_no) WHERE (deleted = false);

--
-- Name: INDEX uk_pay_close_retry_trade_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_pay_close_retry_trade_no IS '交易重试唯一';

--
-- Name: uk_pay_complaint_channel_platform_complaint_id; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_pay_complaint_channel_platform_complaint_id ON public.pay_complaint USING btree (channel, platform, channel_complaint_id) WHERE (deleted = false);

--
-- Name: INDEX uk_pay_complaint_channel_platform_complaint_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_pay_complaint_channel_platform_complaint_id IS '通道平台投诉单号唯一';

--
-- Name: uk_pay_complaint_nego_channel; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_pay_complaint_nego_channel ON public.pay_complaint_nego USING btree (complaint_id, channel_nego_id) WHERE (deleted = false);

--
-- Name: INDEX uk_pay_complaint_nego_channel; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_pay_complaint_nego_channel IS '投诉单协商记录唯一';

--
-- Name: uk_pay_complaint_notify_config_direct; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_pay_complaint_notify_config_direct ON public.pay_complaint_notify_config USING btree (mch_no, channel, platform, channel_mch_no) WHERE ((deleted = false) AND (channel_mch_no IS NOT NULL));

--
-- Name: INDEX uk_pay_complaint_notify_config_direct; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_pay_complaint_notify_config_direct IS '直连商户回调配置唯一';

--
-- Name: uk_pay_complaint_notify_config_isv; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_pay_complaint_notify_config_isv ON public.pay_complaint_notify_config USING btree (mch_no, channel, platform, product) WHERE ((deleted = false) AND (channel_mch_no IS NULL));

--
-- Name: INDEX uk_pay_complaint_notify_config_isv; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_pay_complaint_notify_config_isv IS '服务商回调配置唯一';

--
-- Name: uk_pay_fund_flow_pay_trade; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_pay_fund_flow_pay_trade ON public.pay_fund_flow USING btree (trade_no) WHERE ((deleted = false) AND ((flow_type)::text = 'pay'::text));

--
-- Name: INDEX uk_pay_fund_flow_pay_trade; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_pay_fund_flow_pay_trade IS '一笔支付交易仅一条收款流水';

--
-- Name: uk_pay_fund_flow_refund; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_pay_fund_flow_refund ON public.pay_fund_flow USING btree (refund_no) WHERE ((deleted = false) AND ((flow_type)::text = 'refund'::text));

--
-- Name: INDEX uk_pay_fund_flow_refund; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_pay_fund_flow_refund IS '一张退款单仅一条退款流水';

--
-- Name: uk_pay_gateway_pay_config_app; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_pay_gateway_pay_config_app ON public.pay_gateway_pay_config USING btree (app_id) WHERE (deleted = false);

--
-- Name: INDEX uk_pay_gateway_pay_config_app; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_pay_gateway_pay_config_app IS '同一支付网关应用唯一';

--
-- Name: uk_pay_gateway_pay_env; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_pay_gateway_pay_env ON public.pay_gateway_pay_client_env USING btree (config_id, client_env, pay_form) WHERE (deleted = false);

--
-- Name: INDEX uk_pay_gateway_pay_env; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_pay_gateway_pay_env IS '同一配置+客户端环境+支付形态唯一';

--
-- Name: uk_pay_md_capability_code; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_pay_md_capability_code ON public.pay_md_capability USING btree (code) WHERE (deleted = false);

--
-- Name: INDEX uk_pay_md_capability_code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_pay_md_capability_code IS '支付能力编码唯一';

--
-- Name: uk_pay_md_method_code; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_pay_md_method_code ON public.pay_md_method USING btree (code) WHERE (deleted = false);

--
-- Name: INDEX uk_pay_md_method_code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_pay_md_method_code IS '支付方式编码唯一';

--
-- Name: uk_pay_md_product_capability_pair; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_pay_md_product_capability_pair ON public.pay_md_product_capability USING btree (product_code, capability_code) WHERE (deleted = false);

--
-- Name: INDEX uk_pay_md_product_capability_pair; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_pay_md_product_capability_pair IS '产品+能力唯一';

--
-- Name: uk_pay_md_product_config_product; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_pay_md_product_config_product ON public.pay_md_product_config USING btree (product) WHERE (deleted = false);

--
-- Name: INDEX uk_pay_md_product_config_product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_pay_md_product_config_product IS '同一产品配置唯一';

--
-- Name: uk_pay_md_provider_code; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_pay_md_provider_code ON public.pay_md_provider USING btree (code) WHERE (deleted = false);

--
-- Name: INDEX uk_pay_md_provider_code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_pay_md_provider_code IS '支付渠道编码唯一';

--
-- Name: uk_pay_md_provider_method_pair; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_pay_md_provider_method_pair ON public.pay_md_provider_method USING btree (provider, method) WHERE (deleted = false);

--
-- Name: INDEX uk_pay_md_provider_method_pair; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_pay_md_provider_method_pair IS '支付渠道+支付方式唯一';

--
-- Name: uk_pay_platform_mobile_app_type_platform; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_pay_platform_mobile_app_type_platform ON public.pay_platform_mobile_app USING btree (app_type, platform) WHERE (deleted = false);

--
-- Name: INDEX uk_pay_platform_mobile_app_type_platform; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_pay_platform_mobile_app_type_platform IS '同一应用类型+平台唯一';

--
-- Name: uk_pay_route_basic_config_provider; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_pay_route_basic_config_provider ON public.pay_route_basic_config USING btree (strategy_id, provider) WHERE (deleted = false);

--
-- Name: INDEX uk_pay_route_basic_config_provider; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_pay_route_basic_config_provider IS '同一策略下渠道唯一';

--
-- Name: uk_pay_route_scene_config_method; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_pay_route_scene_config_method ON public.pay_route_scene_config USING btree (strategy_id, method) WHERE (deleted = false);

--
-- Name: INDEX uk_pay_route_scene_config_method; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_pay_route_scene_config_method IS '同一策略下支付方式唯一';

--
-- Name: uk_pay_route_strategy_app; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_pay_route_strategy_app ON public.pay_route_strategy USING btree (app_id) WHERE (deleted = false);

--
-- Name: INDEX uk_pay_route_strategy_app; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_pay_route_strategy_app IS '同一应用仅一条路由策略';

--
-- Name: uk_pay_trade_active_container; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_pay_trade_active_container ON public.pay_trade USING btree (container_id, trade_type) WHERE ((deleted = false) AND ((trade_type)::text = ANY ((ARRAY['normal'::character varying, 'gateway'::character varying])::text[])));

--
-- Name: INDEX uk_pay_trade_active_container; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_pay_trade_active_container IS '普通及网关订单各一份有效凭证';

--
-- Name: uk_pay_trade_trade_no; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_pay_trade_trade_no ON public.pay_trade USING btree (trade_no) WHERE (deleted = false);

--
-- Name: INDEX uk_pay_trade_trade_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_pay_trade_trade_no IS '平台交易号唯一';

--
-- Name: uk_pay_transfer_order_alipay_mch_biz; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_pay_transfer_order_alipay_mch_biz ON public.pay_transfer_order_alipay USING btree (mch_no, biz_transfer_no) WHERE (deleted = false);

--
-- Name: INDEX uk_pay_transfer_order_alipay_mch_biz; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_pay_transfer_order_alipay_mch_biz IS '同一商户转账单号唯一';

--
-- Name: uk_pay_transfer_order_alipay_no; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_pay_transfer_order_alipay_no ON public.pay_transfer_order_alipay USING btree (transfer_no) WHERE (deleted = false);

--
-- Name: INDEX uk_pay_transfer_order_alipay_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_pay_transfer_order_alipay_no IS '平台转账单号唯一';

--
-- Name: uk_pay_transfer_order_douyin_mch_biz; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_pay_transfer_order_douyin_mch_biz ON public.pay_transfer_order_douyin USING btree (mch_no, biz_transfer_no) WHERE (deleted = false);

--
-- Name: INDEX uk_pay_transfer_order_douyin_mch_biz; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_pay_transfer_order_douyin_mch_biz IS '同一商户转账单号唯一';

--
-- Name: uk_pay_transfer_order_douyin_no; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_pay_transfer_order_douyin_no ON public.pay_transfer_order_douyin USING btree (transfer_no) WHERE (deleted = false);

--
-- Name: INDEX uk_pay_transfer_order_douyin_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_pay_transfer_order_douyin_no IS '平台转账单号唯一';

--
-- Name: uk_pay_transfer_order_wechat_mch_biz; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_pay_transfer_order_wechat_mch_biz ON public.pay_transfer_order_wechat USING btree (mch_no, biz_transfer_no) WHERE (deleted = false);

--
-- Name: INDEX uk_pay_transfer_order_wechat_mch_biz; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_pay_transfer_order_wechat_mch_biz IS '同一商户转账单号唯一';

--
-- Name: uk_pay_transfer_order_wechat_no; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_pay_transfer_order_wechat_no ON public.pay_transfer_order_wechat USING btree (transfer_no) WHERE (deleted = false);

--
-- Name: INDEX uk_pay_transfer_order_wechat_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_pay_transfer_order_wechat_no IS '平台转账单号唯一';

--
-- Name: uk_pay_transfer_trade_active_container; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_pay_transfer_trade_active_container ON public.pay_transfer_trade USING btree (container_id, container_channel) WHERE (deleted = false);

--
-- Name: INDEX uk_pay_transfer_trade_active_container; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_pay_transfer_trade_active_container IS '各通道转账订单有效凭证唯一';

--
-- Name: uk_pay_transfer_trade_no; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_pay_transfer_trade_no ON public.pay_transfer_trade USING btree (trade_no) WHERE (deleted = false);

--
-- Name: INDEX uk_pay_transfer_trade_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_pay_transfer_trade_no IS '平台转账交易号唯一';

--
-- Name: uk_refund_order_mch_biz; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_refund_order_mch_biz ON public.pay_refund_order USING btree (mch_no, biz_refund_no) WHERE ((biz_refund_no IS NOT NULL) AND (deleted = false));

--
-- Name: INDEX uk_refund_order_mch_biz; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_refund_order_mch_biz IS '同商户退款业务单号唯一';

--
-- Name: uk_refund_order_refund_no; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_refund_order_refund_no ON public.pay_refund_order USING btree (refund_no) WHERE (deleted = false);

--
-- Name: INDEX uk_refund_order_refund_no; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_refund_order_refund_no IS '退款号唯一';

--
-- Name: uk_sand_direct_key_cmchno_sandbox; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_sand_direct_key_cmchno_sandbox ON public.sand_direct_key_config USING btree (channel_mch_no, sandbox) WHERE (deleted = false);

--
-- Name: INDEX uk_sand_direct_key_cmchno_sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_sand_direct_key_cmchno_sandbox IS '同一通道商户同一环境密钥唯一';

--
-- Name: uk_sheng_isv_cmchno; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_sheng_isv_cmchno ON public.sheng_isv_channel_merchant USING btree (channel_mch_no) WHERE (deleted = false);

--
-- Name: INDEX uk_sheng_isv_cmchno; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_sheng_isv_cmchno IS '同一通道商户服务商绑定唯一';

--
-- Name: uk_sheng_isv_key_product; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_sheng_isv_key_product ON public.sheng_isv_key_config USING btree (product) WHERE (deleted = false);

--
-- Name: INDEX uk_sheng_isv_key_product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_sheng_isv_key_product IS '服务商密钥按产品全局唯一';

--
-- Name: uk_sheng_isv_mch_sub; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_sheng_isv_mch_sub ON public.sheng_isv_channel_merchant USING btree (mch_no, sub_mch_id) WHERE (deleted = false);

--
-- Name: INDEX uk_sheng_isv_mch_sub; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_sheng_isv_mch_sub IS '同一商户同子商户号唯一';

--
-- Name: uk_sheng_key_cmchno; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_sheng_key_cmchno ON public.sheng_key_config USING btree (channel_mch_no) WHERE (deleted = false);

--
-- Name: INDEX uk_sheng_key_cmchno; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_sheng_key_cmchno IS '同一通道商户盛付通密钥唯一';

--
-- Name: uk_sheng_key_mch_shengmch; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_sheng_key_mch_shengmch ON public.sheng_key_config USING btree (mch_no, sheng_mch_id) WHERE (deleted = false);

--
-- Name: INDEX uk_sheng_key_mch_shengmch; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_sheng_key_mch_shengmch IS '同一商户盛付通商户号唯一';

--
-- Name: uk_shouqianba_direct_key_cmchno_sandbox; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_shouqianba_direct_key_cmchno_sandbox ON public.shouqianba_direct_key_config USING btree (channel_mch_no, sandbox) WHERE (deleted = false);

--
-- Name: INDEX uk_shouqianba_direct_key_cmchno_sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_shouqianba_direct_key_cmchno_sandbox IS '同一通道商户同一环境密钥唯一';

--
-- Name: uk_system_dict_item_dict_code; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_system_dict_item_dict_code ON public.system_dict_item USING btree (dict_id, code) WHERE (deleted = false);

--
-- Name: INDEX uk_system_dict_item_dict_code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_system_dict_item_dict_code IS '同字典下编码唯一';

--
-- Name: uk_system_dict_type_code; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_system_dict_type_code ON public.system_dict USING btree (dict_type, code) WHERE (deleted = false);

--
-- Name: INDEX uk_system_dict_type_code; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_system_dict_type_code IS '字典类型+编码唯一';

--
-- Name: uk_system_platform_config_type; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_system_platform_config_type ON public.system_platform_config USING btree (config_type) WHERE (deleted = false);

--
-- Name: INDEX uk_system_platform_config_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_system_platform_config_type IS '配置类型唯一';

--
-- Name: uk_system_platform_encrypt_config_type; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_system_platform_encrypt_config_type ON public.system_platform_encrypt_config USING btree (config_type) WHERE (deleted = false);

--
-- Name: INDEX uk_system_platform_encrypt_config_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_system_platform_encrypt_config_type IS '加密配置类型唯一';

--
-- Name: uk_system_sensitive_word_word; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_system_sensitive_word_word ON public.system_sensitive_word USING btree (word) WHERE (deleted = false);

--
-- Name: INDEX uk_system_sensitive_word_word; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_system_sensitive_word_word IS '敏感词唯一';

--
-- Name: uk_term_bind_channel_terminal; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_term_bind_channel_terminal ON public.device_terminal_channel_bind USING btree (channel_terminal_id) WHERE (deleted = false);

--
-- Name: INDEX uk_term_bind_channel_terminal; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_term_bind_channel_terminal IS '一条通道终端只归属一个商户终端';

--
-- Name: uk_term_bind_sys_chmch_type; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_term_bind_sys_chmch_type ON public.device_terminal_channel_bind USING btree (system_terminal_no, channel_mch_no, type) WHERE (deleted = false);

--
-- Name: INDEX uk_term_bind_sys_chmch_type; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_term_bind_sys_chmch_type IS '同一终端+通道商户+报送类型唯一';

--
-- Name: uk_umfpay_direct_key_cmchno_sandbox; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_umfpay_direct_key_cmchno_sandbox ON public.umfpay_direct_key_config USING btree (channel_mch_no, sandbox) WHERE (deleted = false);

--
-- Name: INDEX uk_umfpay_direct_key_cmchno_sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_umfpay_direct_key_cmchno_sandbox IS '同一通道商户同一环境密钥唯一';

--
-- Name: uk_ums_direct_key_mch_sandbox; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_ums_direct_key_mch_sandbox ON public.ums_direct_key_config USING btree (channel_mch_no, sandbox) WHERE (deleted = false);

--
-- Name: INDEX uk_ums_direct_key_mch_sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_ums_direct_key_mch_sandbox IS '同一通道商户同一环境密钥唯一';

--
-- Name: uk_union_key_mch_sandbox; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_union_key_mch_sandbox ON public.union_key_config USING btree (channel_mch_no, sandbox) WHERE (deleted = false);

--
-- Name: INDEX uk_union_key_mch_sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_union_key_mch_sandbox IS '同一通道商户同一环境密钥唯一';

--
-- Name: uk_user_das_pref_user_client; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_user_das_pref_user_client ON public.iam_user_dashboard_preference USING btree (user_id, client_code, terminal) WHERE (deleted = false);

--
-- Name: INDEX uk_user_das_pref_user_client; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_user_das_pref_user_client IS '同一用户+身份域+终端仪表盘偏好唯一';

--
-- Name: uk_user_protocol_version_published; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_user_protocol_version_published ON public.base_user_protocol_version USING btree (protocol_id, language) WHERE (((status)::text = 'PUBLISHED'::text) AND (deleted = false));

--
-- Name: INDEX uk_user_protocol_version_published; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_user_protocol_version_published IS '同一协议同一语言仅一个已发布版本';

--
-- Name: uk_vbill_isv_key_prod_sandbox; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_vbill_isv_key_prod_sandbox ON public.vbill_isv_key_config USING btree (product, sandbox) WHERE (deleted = false);

--
-- Name: INDEX uk_vbill_isv_key_prod_sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_vbill_isv_key_prod_sandbox IS '同一产品同一环境密钥唯一';

--
-- Name: uk_wechat_direct_alloc_receiver; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_wechat_direct_alloc_receiver ON public.wechat_direct_alloc_receiver USING btree (channel_mch_no, receiver_type, account_hash) WHERE (deleted = false);

--
-- Name: INDEX uk_wechat_direct_alloc_receiver; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_wechat_direct_alloc_receiver IS '同一通道商户下同类型同账号接收方唯一';

--
-- Name: uk_wechat_direct_mch_wxid; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_wechat_direct_mch_wxid ON public.wechat_direct_channel_merchant USING btree (mch_no, wx_mch_id) WHERE (deleted = false);

--
-- Name: INDEX uk_wechat_direct_mch_wxid; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_wechat_direct_mch_wxid IS '同商户同微信商户号唯一';

--
-- Name: uk_wechat_isv_alloc_receiver; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_wechat_isv_alloc_receiver ON public.wechat_isv_alloc_receiver USING btree (channel_mch_no, receiver_type, account_hash) WHERE (deleted = false);

--
-- Name: INDEX uk_wechat_isv_alloc_receiver; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_wechat_isv_alloc_receiver IS '同一通道商户下同类型同账号接收方唯一';

--
-- Name: uk_wechat_isv_mch_subid; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_wechat_isv_mch_subid ON public.wechat_isv_channel_merchant USING btree (mch_no, sub_mch_id) WHERE (deleted = false);

--
-- Name: INDEX uk_wechat_isv_mch_subid; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_wechat_isv_mch_subid IS '同商户同子商户号唯一';

--
-- Name: uk_wechat_transfer_config; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_wechat_transfer_config ON public.wechat_transfer_config USING btree (channel_mch_no) WHERE (deleted = false);

--
-- Name: INDEX uk_wechat_transfer_config; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_wechat_transfer_config IS '一个通道商户仅一条转账配置';

--
-- Name: uk_wx_channel_app_cap; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_wx_channel_app_cap ON public.wx_channel_app_capability USING btree (channel_mch_no, capability, app_scope) WHERE (deleted = false);

--
-- Name: INDEX uk_wx_channel_app_cap; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_wx_channel_app_cap IS '通道商户+能力+应用范围唯一';

--
-- Name: uk_wx_mch_app_mch_wx; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_wx_mch_app_mch_wx ON public.wx_mch_app USING btree (mch_no, wx_app_id) WHERE (deleted = false);

--
-- Name: INDEX uk_wx_mch_app_mch_wx; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_wx_mch_app_mch_wx IS '同一商户下微信 AppID 唯一';

--
-- Name: uk_wx_platform_app_cap_product; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_wx_platform_app_cap_product ON public.wx_platform_app_capability USING btree (product, capability) WHERE (deleted = false);

--
-- Name: INDEX uk_wx_platform_app_cap_product; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_wx_platform_app_cap_product IS '产品+能力唯一';

--
-- Name: uk_wx_platform_app_wx_app_id; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_wx_platform_app_wx_app_id ON public.wx_platform_app USING btree (wx_app_id) WHERE (deleted = false);

--
-- Name: INDEX uk_wx_platform_app_wx_app_id; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_wx_platform_app_wx_app_id IS '微信平台 AppID 唯一';

--
-- Name: uk_xingyi_direct_key_cmchno_sandbox; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_xingyi_direct_key_cmchno_sandbox ON public.xingyi_direct_key_config USING btree (channel_mch_no, sandbox) WHERE (deleted = false);

--
-- Name: INDEX uk_xingyi_direct_key_cmchno_sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_xingyi_direct_key_cmchno_sandbox IS '同一通道商户同一环境密钥唯一';

--
-- Name: uk_yeepay_direct_key_cmchno_sandbox; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_yeepay_direct_key_cmchno_sandbox ON public.yeepay_direct_key_config USING btree (channel_mch_no, sandbox) WHERE (deleted = false);

--
-- Name: INDEX uk_yeepay_direct_key_cmchno_sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_yeepay_direct_key_cmchno_sandbox IS '同一通道商户同一环境密钥唯一';

--
-- Name: uk_yisheng_direct_key_cmchno_sandbox; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_yisheng_direct_key_cmchno_sandbox ON public.yisheng_direct_key_config USING btree (channel_mch_no, sandbox) WHERE (deleted = false);

--
-- Name: INDEX uk_yisheng_direct_key_cmchno_sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_yisheng_direct_key_cmchno_sandbox IS '同一通道商户同一环境密钥唯一';

--
-- Name: uk_yizhifubj_direct_key_cmchno_sandbox; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_yizhifubj_direct_key_cmchno_sandbox ON public.yizhifubj_direct_key_config USING btree (channel_mch_no, sandbox) WHERE (deleted = false);

--
-- Name: INDEX uk_yizhifubj_direct_key_cmchno_sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_yizhifubj_direct_key_cmchno_sandbox IS '同一通道商户同一环境密钥唯一';

--
-- Name: uk_youzan_direct_key_cmchno_sandbox; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_youzan_direct_key_cmchno_sandbox ON public.youzan_direct_key_config USING btree (channel_mch_no, sandbox) WHERE (deleted = false);

--
-- Name: INDEX uk_youzan_direct_key_cmchno_sandbox; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_youzan_direct_key_cmchno_sandbox IS '同一通道商户同一环境密钥唯一';

--
-- Name: uk_ysep_key_channel_mch; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uk_ysep_key_channel_mch ON public.ysep_key_config USING btree (channel_mch_no) WHERE (deleted = false);

--
-- Name: INDEX uk_ysep_key_channel_mch; Type: COMMENT; Schema: public; Owner: -
--

COMMENT ON INDEX public.uk_ysep_key_channel_mch IS '通道商户号唯一';

--
-- PostgreSQL database dump complete
--

