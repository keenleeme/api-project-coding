
-- ----------------------------
-- 资产分组表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_asset_group" (
                                                        "asset_group_id" int8 NOT NULL,
                                                        "asset_group_name" text COLLATE "pg_catalog"."default" NOT NULL,
                                                        "authorization_deadline_type" int2 NOT NULL DEFAULT 1,
                                                        "authorization_deadline" timestamp(6),
    "asset_group_status" text COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'enable'::text,
    "asset_group_desc" text COLLATE "pg_catalog"."default",
    "create_time" timestamp(6) NOT NULL DEFAULT now(),
    "update_time" timestamp(6),
    "deleted" int2 NOT NULL DEFAULT 0,
    CONSTRAINT "t_asset_group_pkey" PRIMARY KEY ("asset_group_id")
    )
;

ALTER TABLE "public"."t_asset_group"
    OWNER TO "postgres";

CREATE UNIQUE INDEX "t_asset_group_name" ON "public"."t_asset_group" USING btree (
    "asset_group_name" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
    );

COMMENT ON COLUMN "public"."t_asset_group"."asset_group_id" IS '资产组主键ID';

COMMENT ON COLUMN "public"."t_asset_group"."asset_group_name" IS '资产组名称';

COMMENT ON COLUMN "public"."t_asset_group"."authorization_deadline_type" IS '授权截止时间类型 1：无限制 2：自定义截止';

COMMENT ON COLUMN "public"."t_asset_group"."authorization_deadline" IS '授权截止时间';

COMMENT ON COLUMN "public"."t_asset_group"."asset_group_status" IS '资产组状态 enable：启用 disable：禁用';

COMMENT ON COLUMN "public"."t_asset_group"."asset_group_desc" IS '资产组说明';

COMMENT ON COLUMN "public"."t_asset_group"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_asset_group"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_asset_group"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON TABLE "public"."t_asset_group" IS '资产分组表';

COMMENT ON INDEX "public"."t_asset_group_name" IS '资产组名称索引';
-- ----------------------------
-- 资产分组表结束
-- ----------------------------
