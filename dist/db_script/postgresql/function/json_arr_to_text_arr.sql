-- ----------------------------
-- json/jsonb类型数组换换未Array[TEXT]开始
-- ----------------------------
CREATE OR REPLACE FUNCTION json_arr_to_text_arr(_js jsonb)
    RETURNS text[] AS
$func$
SELECT ARRAY(SELECT jsonb_array_elements_text(_js))
           $func$
    LANGUAGE sql IMMUTABLE;

CREATE OR REPLACE FUNCTION json_arr_to_text_arr(_js json)
    RETURNS text[] AS
$func$
SELECT ARRAY(SELECT json_array_elements_text(_js))
           $func$
    LANGUAGE sql IMMUTABLE;
-- ----------------------------
-- json/jsonb类型数组换换未Array[TEXT]结束
-- ----------------------------