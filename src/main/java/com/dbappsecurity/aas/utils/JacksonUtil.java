package com.dbappsecurity.aas.utils;

import cn.hutool.extra.spring.SpringUtil;
import com.dbappsecurity.aas.exception.ParsingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import lombok.extern.slf4j.Slf4j;

/**
 * Jackson相关工具类
 *
 * @author spike.wang
 * @ClassName JacksonUtil.java
 * @createTime 2020/12/30 21:56:00
 */
@Slf4j
public class JacksonUtil {

  private JacksonUtil() {
  }


  private static ObjectMapper mapper;


  public static ObjectMapper getMapper() {
    if (mapper == null) {
      try {
        mapper = SpringUtil.getBean(ObjectMapper.class);
      } catch (Exception e) {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.disable(DeserializationFeature.FAIL_ON_IGNORED_PROPERTIES)
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
        mapper = objectMapper;
      }
    }

    return mapper;
  }


  public static <T> T readJsonString(String data, Class<T> typeClass) {
    try {
      return getMapper().readValue(data, typeClass);
    } catch (IOException e) {
      log.warn("解析JSON失败", e);
      throw new ParsingException("解析JSON为对象失败", e);
    }
  }


  public static <T> T readJsonBytes(byte[] data, Class<T> typeClass) {
    try {
      return getMapper().readValue(data, typeClass);
    } catch (IOException e) {
      log.warn("解析JSON失败", e);
      throw new ParsingException("解析JSON为对象失败", e);
    }
  }


  public static JsonNode readJsonNode(String data) {
    try {
      return getMapper().readTree(data);
    } catch (IOException e) {
      log.warn("解析JSON为JsonNode失败", e);
      throw new ParsingException("解析JSON为JsonNode失败", e);
    }
  }

  /**
   * 把JSON字符串解析到已存在的对象中
   *
   * @param jsonData       JSON字符串
   * @param existingObject 已存在的对象
   *
   * @return T 更新后的对象自身
   *
   * @author spike.wang
   * @date 2022/9/20 15:51
   */
  public static <T> T readJsonToObject(String jsonData, T existingObject) {
    try {
      return getMapper().readerForUpdating(existingObject).readValue(jsonData);
    } catch (IOException e) {
      log.warn("解析JSON到已存在的对象失败", e);
      throw new ParsingException("解析JSON到已存在的对象失败", e);
    }
  }


  public static String writeJson(Object data) {
    try {
      return getMapper().writeValueAsString(data);
    } catch (IOException e) {
      log.warn("把对象序列化成JSON字符串失败", e);
      throw new ParsingException("把对象序列化成JSON字符串失败", e);
    }
  }


}
