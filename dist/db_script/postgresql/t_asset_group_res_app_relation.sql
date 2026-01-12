
-- ----------------------------
-- 资产组和应用的关联关系表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_asset_group_res_app_relation" (
                                                                         "asset_group_res_app_relation_id" int8 NOT NULL,
                                                                         "asset_group_id" int8 NOT NULL,
                                                                         "app_id" int8 NOT NULL,
                                                                         "create_time" timestamp(6) NOT NULL DEFAULT now(),
    "update_time" timestamp(6),
    "deleted" int2 NOT NULL DEFAULT 0,
    CONSTRAINT "t_asset_group_res_app_relation_pkey" PRIMARY KEY ("asset_group_res_app_relation_id")
    )
;

ALTER TABLE "public"."t_asset_group_res_app_relation"
    OWNER TO "postgres";

COMMENT ON COLUMN "public"."t_asset_group_res_app_relation"."asset_group_res_app_relation_id" IS '资产组和应用的关联关系表主键ID';

COMMENT ON COLUMN "public"."t_asset_group_res_app_relation"."asset_group_id" IS '资产组ID';

COMMENT ON COLUMN "public"."t_asset_group_res_app_relation"."app_id" IS '应用ID';

COMMENT ON COLUMN "public"."t_asset_group_res_app_relation"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_asset_group_res_app_relation"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_asset_group_res_app_relation"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON TABLE "public"."t_asset_group_res_app_relation" IS '资产组和应用的关联关系表';
-- ----------------------------
-- 资产组和应用的关联关系表结束
-- ----------------------------
