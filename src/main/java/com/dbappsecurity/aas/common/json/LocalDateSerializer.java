package com.dbappsecurity.aas.common.json;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.LocalDateTimeUtil;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import java.io.IOException;
import java.time.LocalDate;

/**
 * LocalDate序列化成yyyy-MM-dd字符串
 *
 * @author spike.wang
 * @ClassName LocalDateSerializer.java
 * @createTime 2022-7-21 23:00:23
 */
public class LocalDateSerializer extends JsonSerializer<LocalDate> {

  @Override
  public void serialize(LocalDate localDate, JsonGenerator gen, SerializerProvider serializers) throws IOException {
    String dateString = LocalDateTimeUtil.format(localDate, DatePattern.NORM_DATE_FORMATTER);

    gen.writeString(dateString);
  }
}
