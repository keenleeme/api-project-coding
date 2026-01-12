CREATE SEQUENCE IF NOT EXISTS "user_distributed_node_node_id_seq"
    START WITH 1
    INCREMENT BY 1
    MINVALUE 1
    NO MAXVALUE
    CACHE 1;

-- 分布式节点表
CREATE TABLE IF NOT EXISTS "user_distributed_node"
(
    "node_id"     bigint   NOT NULL DEFAULT nextval('user_distributed_node_node_id_seq'::regclass),
    "node_name"   text     NOT NULL,
    "node_ip"     text     NOT NULL,
    "node_type"   integer  NOT NULL,
    "node_config" jsonb    NOT NULL,
    "node_aksk"   jsonb    NOT NULL,
    "created_at"  bigint   NOT NULL,
    CONSTRAINT "user_distributed_node_pkey" PRIMARY KEY ("node_id")
);

-- 将序列所有权绑定到列，便于表删除时自动清理
ALTER SEQUENCE "user_distributed_node_node_id_seq" OWNED BY "user_distributed_node"."node_id";

COMMENT ON TABLE "user_distributed_node" IS '分布式节点';
COMMENT ON COLUMN "user_distributed_node"."node_id" IS '节点ID';
COMMENT ON COLUMN "user_distributed_node"."node_name" IS '节点名称';
COMMENT ON COLUMN "user_distributed_node"."node_ip" IS '节点IP';
COMMENT ON COLUMN "user_distributed_node"."node_type" IS '节点类型，1：管理节点；2：探测器节点；3、备用管理节点';
COMMENT ON COLUMN "user_distributed_node"."node_config" IS '节点配置';
COMMENT ON COLUMN "user_distributed_node"."node_aksk" IS '节点通讯密钥配置';
COMMENT ON COLUMN "user_distributed_node"."created_at" IS '创建时间';
