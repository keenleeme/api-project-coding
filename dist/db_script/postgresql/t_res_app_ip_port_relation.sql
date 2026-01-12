
-- ----------------------------
-- 应用映射ip和port关联关系表开始
-- ----------------------------
CREATE TABLE IF NOT EXISTS "public"."t_res_app_ip_port_relation" (
                                                                     "app_ip_port_relation_id" int8 NOT NULL,
                                                                     "app_id" int8 NOT NULL,
                                                                     "app_ip" text COLLATE "pg_catalog"."default" NOT NULL,
                                                                     "app_port" int4 NOT NULL,
                                                                     "create_time" timestamp(6) NOT NULL DEFAULT now(),
    "update_time" timestamp(6),
    "deleted" int2 NOT NULL DEFAULT 0,
    CONSTRAINT "t_app_ip_port_relation_pk" PRIMARY KEY ("app_ip_port_relation_id"),
    CONSTRAINT "uk_app_id_app_ip_port_relation" UNIQUE ("app_id","app_port", "app_ip")
    )
;

ALTER TABLE "public"."t_res_app_ip_port_relation"
    OWNER TO "postgres";

COMMENT ON COLUMN "public"."t_res_app_ip_port_relation"."app_ip_port_relation_id" IS '应用映射ip和port关联关系主键ID';

COMMENT ON COLUMN "public"."t_res_app_ip_port_relation"."app_id" IS '应用主键ID';

COMMENT ON COLUMN "public"."t_res_app_ip_port_relation"."app_ip" IS '应用IP';

COMMENT ON COLUMN "public"."t_res_app_ip_port_relation"."app_port" IS '应用端口';

COMMENT ON COLUMN "public"."t_res_app_ip_port_relation"."create_time" IS '创建时间';

COMMENT ON COLUMN "public"."t_res_app_ip_port_relation"."update_time" IS '修改时间';

COMMENT ON COLUMN "public"."t_res_app_ip_port_relation"."deleted" IS '是否被删除：0未被删除，1已被删除';

COMMENT ON CONSTRAINT "uk_app_id_app_ip_port_relation" ON "public"."t_res_app_ip_port_relation" IS '应用ID、IP和端口的唯一键';

COMMENT ON TABLE "public"."t_res_app_ip_port_relation" IS '应用映射ip和port关联关系表';
-- ----------------------------
-- 应用映射ip和port关联关系表结束
-- ----------------------------
