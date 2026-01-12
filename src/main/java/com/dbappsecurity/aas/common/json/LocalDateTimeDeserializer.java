package com.dbappsecurity.aas.common.json;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import java.io.IOException;
import java.time.LocalDateTime;

/**
 * LocalDateTime反序列化
 *
 * @author spike.wang
 * @ClassName LocalDateTimeDeserializer.java
 * @createTime 2022/6/28 19:33:00
 */
public class LocalDateTimeDeserializer extends JsonDeserializer<LocalDateTime> {

  @Override
  public LocalDateTime deserialize(JsonParser parser, DeserializationContext context) throws IOException {
    return JsonDateParseUtil.parseLocalDateTime(parser);
  }

}
