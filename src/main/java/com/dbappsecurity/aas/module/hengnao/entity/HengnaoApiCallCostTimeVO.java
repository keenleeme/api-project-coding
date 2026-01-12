package com.dbappsecurity.aas.module.hengnao.entity;

import com.dbappsecurity.aas.module.hengnao.entity.convert.HengnaoApiDescStrSerializeConverter;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 恒脑API调用耗时统计展示类
 *
 * @author zhen.li
 * @ClassName HengnaoApiCallCostTimeVO.java
 * @createTime 2024/8/8 16:10:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class HengnaoApiCallCostTimeVO implements Serializable {

  @Serial
  private static final long serialVersionUID = -4035790353841779671L;

  /**
   *  恒脑API调用类型描述
   */
  @JsonSerialize(converter = HengnaoApiDescStrSerializeConverter.class)
  private String hengnaoApiDesc;

  /**
   * 统计日期
   */
  private String statisticDate;

  /**
   * 调用平均耗时
   */
  private BigDecimal avgCostTime;

  /**
   * 调用最大耗时
   */
  private BigDecimal maxCostTime;

  /**
   * 调用最小耗时
   */
  private BigDecimal minCostTime;

}
