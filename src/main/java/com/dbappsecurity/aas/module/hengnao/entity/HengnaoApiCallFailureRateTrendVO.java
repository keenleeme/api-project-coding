package com.dbappsecurity.aas.module.hengnao.entity;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 恒脑API调用失败率趋势展示类
 *
 * @author zhen.li
 * @ClassName HengnaoApiCallFailureRateTrendVO.java
 * @createTime 2024/8/9 15:17:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class HengnaoApiCallFailureRateTrendVO implements Serializable {

  @Serial
  private static final long serialVersionUID = 5234051951548882702L;

  /**
   * 统计日期
   */
  private String statisticDate;

  /**
   * 失败占比
   */
  private BigDecimal failureRate;

}
