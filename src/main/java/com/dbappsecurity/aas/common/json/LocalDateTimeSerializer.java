package com.dbappsecurity.aas.common.json;

import cn.hutool.core.date.TemporalAccessorUtil;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import java.io.IOException;
import java.time.LocalDateTime;

/**
 * LocalDateTime序列化成时间戳数字
 *
 * @author spike.wang
 * @ClassName LocalDateTimeSerializer.java
 * @createTime 2022/6/28 19:32:00
 */
public class LocalDateTimeSerializer extends JsonSerializer<LocalDateTime> {

  @Override
  public void serialize(LocalDateTime localDateTime, JsonGenerator gen, SerializerProvider serializers)
      throws IOException {
    long epochMilli = TemporalAccessorUtil.toEpochMilli(localDateTime);

    gen.writeNumber(epochMilli);
  }
}
