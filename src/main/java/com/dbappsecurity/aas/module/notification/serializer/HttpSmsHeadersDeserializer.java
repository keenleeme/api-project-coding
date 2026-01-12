package com.dbappsecurity.aas.module.notification.serializer;

import com.dbappsecurity.aas.utils.JacksonUtil;
import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.List;

/**
 * 短信HTTP请求头反序列化器
 *
 * @author ning.liu
 * @ClassName HttpSmsHeadersSerializer.java
 * @createTime 2022/7/14 11:09:00
 */
@Slf4j
public class HttpSmsHeadersDeserializer extends JsonDeserializer<String> {

  @Override
  public String deserialize(JsonParser p, DeserializationContext ctxt) throws IOException, JacksonException {
    String s = "[]";
    try {
      final List httpSmsHeaders = p.readValueAs(List.class);
      s = JacksonUtil.writeJson(httpSmsHeaders);
    }catch (Exception e){
      log.error("请求头解析失败!",e);
    }
    return s;
  }
}
