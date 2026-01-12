
-- ----------------------------
-- API自动合并策略配置表开始
-- ----------------------------
CREATE TABLE "public"."t_res_api_merge_policy" (
                                                   "api_merge_policy_id" int8 NOT NULL,
                                                   "api_merge_policy_name" text COLLATE "pg_catalog"."default" NOT NULL,
                                                   "api_merge_policy_comment" text COLLATE "pg_catalog"."default",
                                                   "api_merge_policy_config" jsonb NOT NULL,
                                                   "api_merge_policy_status" text COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'enable'::text,
                                                   "api_merge_policy_source" text COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'user'::text,
                                                   "create_time" timestamp(6) NOT NULL DEFAULT now(),
                                                   "update_time" timestamp(6),
                                                   "deleted" int2 NOT NULL DEFAULT 0,
                                                   CONSTRAINT "t_res_api_merge_policy_2_pkey" PRIMARY KEY ("api_merge_policy_id"),
                                                   CONSTRAINT "uk_api_merge_policy_name" UNIQUE ("api_merge_policy_name")
)
;

ALTER TABLE "public"."t_res_api_merge_policy"
    OWNER TO "postgres";

COMMENT ON COLUMN "public"."t_res_api_merge_policy"."api_merge_policy_id" IS 'API自动合并策略表主键ID';

COMMENT ON COLUMN "public"."t_res_api_merge_policy"."api_merge_policy_name" IS 'API自动合并策略名称';

COMMENT ON COLUMN "public"."t_res_api_merge_policy"."api_merge_policy_comment" IS 'API自动合并策略备注';

COMMENT ON COLUMN "public"."t_res_api_merge_policy"."api_merge_policy_config" IS 'API自动合并策略详细配置';

COMMENT ON COLUMN "public"."t_res_api_merge_policy"."api_merge_policy_status" IS 'API自动合并策略状态 enable 启用；disable 禁用';

COMMENT ON COLUMN "public"."t_res_api_merge_policy"."api_merge_policy_source" IS 'API自动合并策略来源 system 系统内置；user 用户自定义';

COMMENT ON COLUMN "public"."t_res_api_merge_policy"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_res_api_merge_policy"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_res_api_merge_policy"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON CONSTRAINT "uk_api_merge_policy_name" ON "public"."t_res_api_merge_policy" IS 'API自动合并策略名称唯一键';

COMMENT ON TABLE "public"."t_res_api_merge_policy" IS 'API自动合并策略配置表';
-- ----------------------------
-- API自动合并策略配置表结束
-- ----------------------------
