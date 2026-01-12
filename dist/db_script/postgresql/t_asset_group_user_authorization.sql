
-- ----------------------------
-- 用户授权资产表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_asset_group_user_authorization" (
                                                                           "id" text COLLATE "pg_catalog"."default" NOT NULL,
                                                                           "user_id" varchar(36) COLLATE "pg_catalog"."default" NOT NULL,
    "asset_group_id" int8 NOT NULL,
    "create_time" timestamp(6) NOT NULL DEFAULT now(),
    "update_time" timestamp(6),
    "deleted" int2 NOT NULL DEFAULT 0,
    CONSTRAINT "t_asset_group_user_authorization_pkey" PRIMARY KEY ("id")
    )
;

ALTER TABLE "public"."t_asset_group_user_authorization"
    OWNER TO "postgres";

COMMENT ON COLUMN "public"."t_asset_group_user_authorization"."id" IS '用户授权资产表主键ID';

COMMENT ON COLUMN "public"."t_asset_group_user_authorization"."user_id" IS '用户ID';

COMMENT ON COLUMN "public"."t_asset_group_user_authorization"."asset_group_id" IS '资产组ID';

COMMENT ON COLUMN "public"."t_asset_group_user_authorization"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_asset_group_user_authorization"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_asset_group_user_authorization"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON TABLE "public"."t_asset_group_user_authorization" IS '用户授权资产表';
-- ----------------------------
-- 用户授权资产表结束
-- ----------------------------
