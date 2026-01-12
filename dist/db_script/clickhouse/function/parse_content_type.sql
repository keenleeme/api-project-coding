-- 创建解析content-type函数
CREATE FUNCTION IF NOT EXISTS parseContentType AS (contentTypeValue) ->
CASE
    -- 1. 检查输入是否为空或不包含分隔符
    WHEN empty(contentTypeValue) OR contentTypeValue IS NULL THEN ''
    ELSE
        arrayStringConcat(arrayDistinct(
            arrayFilter(x -> x != '',
                arrayMap(x ->
                    CASE
                        WHEN position(x, '/') = 0 THEN ''
                        ELSE
                            splitByChar(';',
                                splitByChar(' ',
                                    trim(replaceRegexpAll(x, '[A-Z]', ' '))
                                )[1]
                            )[1]
                    END,
                    arrayMap(x -> trim(x), splitByChar(',', contentTypeValue))
                )
            )
        ), ',')
END;