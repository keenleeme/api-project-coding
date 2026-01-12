package com.dbappsecurity.aas.common.json;

import cn.hutool.core.date.LocalDateTimeUtil;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * LocalDate反序列化
 *
 * @author spike.wang
 * @ClassName LocalDateDeserializer.java
 * @createTime 2022-7-21 23:00:29
 */
public class LocalDateDeserializer extends JsonDeserializer<LocalDate> {


  @Override
  public LocalDate deserialize(JsonParser parser, DeserializationContext context) throws IOException {
    LocalDateTime localDateTime = JsonDateParseUtil.parseLocalDateTime(parser);

    return LocalDateTimeUtil.ofDate(localDateTime);
  }

}
