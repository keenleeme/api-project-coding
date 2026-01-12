package com.dbappsecurity.aas.module.report.query.entity;

import com.dbappsecurity.aas.module.report.query.utils.TrendUtil;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.util.StdConverter;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 趋势图视图对象
 *
 * @author stream.shen
 * @ClassName TrendDto.java
 * @createTime 2022/6/22 18:04:00
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
public class TrendVO implements Serializable {

  /**
   * 时间(Unix毫秒)
   */
  @JsonSerialize(converter = ToMillsTimeStrConverter.class)
  private Long trendTime;

  /**
   * 数值
   */
  private Long trendValue;

  /**
   * 将微妙级别时间戳转换为秒级别时间戳
   *
   * @return java.lang.Long
   *
   * @author stream.shen
   * @date 2022/6/30 14:02
   */
  public Long micros2Second() {
    if (trendTime != null) {
      return trendTime / 1000000L;
    } else {
      return 0L;
    }
  }

  /**
   * {@link TrendUtil} 工具转换后的时间戳是基于秒级别的，需要转换为13位毫秒级别的时间戳返回给前端
   */
  public static class ToMillsTimeStrConverter extends StdConverter<Long, Long> {

    @Override
    public Long convert(Long value) {
      if (value != null) {
        return value * 1000L;
      } else {
        return 0L;
      }
    }
  }


}
