package com.dbappsecurity.aas.module.log.streaming.event;

import com.fasterxml.jackson.core.JsonLocation;
import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import java.io.IOException;

/**
 * RawBytesField 反序列化
 *
 * @author spike.wang
 * @ClassName RawBytesFieldDeserializer.java
 * @createTime 2025/12/2 20:22:00
 */
public class RawBytesFieldDeserializer extends JsonDeserializer<RawBytesField> {

  @Override
  public RawBytesField deserialize(JsonParser p, DeserializationContext ctxt)
      throws IOException {
    JsonLocation start = p.currentTokenLocation();
    Object rawContent = start.contentReference().getRawContent();

    if (rawContent instanceof byte[] inputBytes) {
      //上层反序列化时，是拿着byte[]进行反序列化，且开启了INCLUDE_SOURCE_IN_LOCATION
      p.finishToken();
      JsonLocation end = p.currentLocation();
      int startOffset = (int) start.getByteOffset() + 1; // +1 跳过开头的 "
      int endOffset = (int) end.getByteOffset() - 1;     // -1 跳过结尾的 "
      if (startOffset >= endOffset) {
        return RawBytesField.EMPTY;
      }
      return new RawBytesField(inputBytes, startOffset, endOffset);
    } else {
      throw new JsonParseException(p, "RawBytesFieldDeserializer只能解析JSON输入内容为byte[]报文");
    }
  }
}
