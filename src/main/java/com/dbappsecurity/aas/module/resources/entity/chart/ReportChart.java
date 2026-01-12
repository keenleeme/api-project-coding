package com.dbappsecurity.aas.module.resources.entity.chart;

import java.math.BigDecimal;
import lombok.Data;

/**
 * 统计饼图公共实例
 *
 * @author zhen.li
 * @ClassName ReportChart.java
 * @createTime 2022/11/21 16:22:00
 */
@Data
public class ReportChart {

  /**
   * 业务数据ID
   */
  private String businessId;

  /**
   * 名称
   */
  private String name;

  /**
   * 数量
   */
  private Long value;

  /**
   * 占比
   */
  private BigDecimal rate;

}
