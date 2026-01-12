package com.dbappsecurity.aas.common.json;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.LocalDateTimeUtil;
import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import java.io.IOException;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * JSON日期相关解析工具
 *
 * @author spike.wang
 * @ClassName JsonDateParseUtil.java
 * @createTime 2022/9/20 11:06:00
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class JsonDateParseUtil {

  /**
   * Unix时间戳的长度，13位，可用到2286-11-21 01:46:39
   */
  private static final int TIMESTAMP_LENGTH = 13;


  /**
   * 从JSON中解析并反序列化LocalDateTime，支持格式：数字时间戳，字符串时间戳，yyyy-MM-dd HH:mm:ss，yyyy-MM-dd，HH:mm:ss
   *
   * @param parser 当前解析的JsonParser
   *
   * @return java.time.LocalDateTime 解析出的LocalDateTime
   *
   * @throws IOException Json解析失败
   * @author spike.wang
   * @date 2022/9/20 11:55
   */
  static LocalDateTime parseLocalDateTime(JsonParser parser) throws IOException {
    JsonToken currentToken = parser.getCurrentToken();

    LocalDateTime result;
    if (currentToken == JsonToken.VALUE_NUMBER_INT) {
      //Unix时间戳
      long longValue = parser.getLongValue();
      result = LocalDateTimeUtil.of(longValue);
    } else if (currentToken == JsonToken.VALUE_STRING) {
      String stringValue = parser.getValueAsString();
      result = parseStringLocalDateTime(stringValue, parser);
    } else {
      throw new JsonParseException(parser, "日期时间JSON字段无法识别");
    }

    return result;
  }

  /**
   * 解析字符串形式的LocalDateTime
   *
   * @param stringValue 待解析的字符串
   * @param parser      当前解析的Json上下文，用于解析失败时抛出异常
   *
   * @return java.time.LocalDateTime 解析出的LocalDateTime
   *
   * @throws JsonParseException Json解析失败
   * @author spike.wang
   * @date 2022/9/20 11:59
   */
  private static LocalDateTime parseStringLocalDateTime(String stringValue, JsonParser parser)
      throws JsonParseException {
    //读到的json字段字符串长度，用于快速判断字符串格式，期望大部分情况下字符串格式均正确
    int stringLength = stringValue.length();
    if (stringLength == TIMESTAMP_LENGTH) {
      //Unix时间戳
      return LocalDateTimeUtil.of(Long.parseLong(stringValue));
    } else if (stringLength == DatePattern.NORM_DATETIME_FORMAT.getMaxLengthEstimate()) {
      //yyyy-MM-dd HH:mm:ss
      return LocalDateTimeUtil.parse(stringValue, DatePattern.NORM_DATETIME_FORMATTER);
    } else if (stringLength == DatePattern.NORM_DATE_FORMAT.getMaxLengthEstimate()) {
      //yyyy-MM-dd
      return LocalDateTimeUtil.parse(stringValue, DatePattern.NORM_DATE_FORMATTER);
    } else if (stringLength == DatePattern.NORM_TIME_FORMAT.getMaxLengthEstimate()) {
      //HH:mm:ss  注意这种格式虽然能解析，但没法再按LocalDateTime序列化回去，因为没有设置日期字段，转为时间戳时会异常
      return LocalDateTimeUtil.parse(stringValue, DatePattern.NORM_TIME_FORMATTER);
    } else {
      throw new JsonParseException(parser, "字符串" + stringValue + "无法解析为日期时间");
    }
  }

}
