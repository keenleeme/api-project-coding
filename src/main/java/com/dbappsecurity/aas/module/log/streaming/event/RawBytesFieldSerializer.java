package com.dbappsecurity.aas.module.log.streaming.event;


import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import java.io.IOException;

/**
 * RawBytesField 序列化
 *
 * @author spike.wang
 * @ClassName RawBytesFieldSerializer.java
 * @createTime 2025/12/2 20:22:00
 * @see RawBytesFieldDeserializer
 */

public class RawBytesFieldSerializer extends JsonSerializer<RawBytesField> {

  @Override
  public void serialize(RawBytesField value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
    gen.writeRawUTF8String(value.getBytes(), value.getStart(), value.getEnd() - value.getStart());
  }
}
