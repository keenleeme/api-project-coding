-- 把数组转成用{}包裹的字符串
CREATE FUNCTION IF NOT EXISTS arrayToBraceString AS (arr) ->
    concat('{', arrayStringConcat(arr, ','), '}');