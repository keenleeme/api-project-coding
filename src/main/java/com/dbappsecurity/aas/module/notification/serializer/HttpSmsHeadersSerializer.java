package com.dbappsecurity.aas.module.notification.serializer;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.dbappsecurity.aas.module.notification.entity.HttpSmsHeader;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.List;

/**
 * 短信HTTP请求头序列化器
 *
 * @author ning.liu
 * @ClassName HttpSmsHeadersSerializer.java
 * @createTime 2022/7/14 11:09:00
 */
@Slf4j
public class HttpSmsHeadersSerializer extends JsonSerializer<String> {

  @Override
  public void serialize(String value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
    if (StrUtil.isBlank(value) || "[]".equals(value)){
      gen.writeObject(List.of());
    }else {
      try {
        final List<HttpSmsHeader> httpSmsHeaders = JSON.parseArray(value, HttpSmsHeader.class);
        gen.writeObject(httpSmsHeaders);
      }catch (Exception e){
        log.error("序列化失败。",e);
        gen.writeObject(List.of());
      }
    }
  }
}
