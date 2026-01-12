
-- ----------------------------
-- 人工划分策略表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_policy_artificial_division" (
                                                                       "policy_artificial_division_id" int8 NOT NULL,
                                                                       "resource_id" int8 NOT NULL,
                                                                       "resource_type" text COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'api'::text,
                                                                       "create_time" timestamp(6) NOT NULL DEFAULT now(),
    "update_time" timestamp(6),
    "deleted" int2 NOT NULL DEFAULT 0,
    CONSTRAINT "t_policy_artificial_division_pkey" PRIMARY KEY ("policy_artificial_division_id"),
    CONSTRAINT "uk_resource_id" UNIQUE ("resource_id")
    )
;

ALTER TABLE "public"."t_policy_artificial_division"
    OWNER TO "postgres";

COMMENT ON COLUMN "public"."t_policy_artificial_division"."policy_artificial_division_id" IS '人工划分策略ID';

COMMENT ON COLUMN "public"."t_policy_artificial_division"."resource_id" IS '资源ID（API或URL资源ID）';

COMMENT ON COLUMN "public"."t_policy_artificial_division"."resource_type" IS '资源类型 （api或url）';

COMMENT ON COLUMN "public"."t_policy_artificial_division"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_policy_artificial_division"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_policy_artificial_division"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON CONSTRAINT "uk_resource_id" ON "public"."t_policy_artificial_division" IS '资源ID唯一键';

COMMENT ON TABLE "public"."t_policy_artificial_division" IS '人工划分策略表';

-- ----------------------------
-- 人工划分策略表结束
-- ----------------------------
