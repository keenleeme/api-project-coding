package com.dbappsecurity.aas.module.report.query.entity;

import java.math.BigDecimal;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 通用分布图视图类
 * @author stream.shen
 * @ClassName DistribtionVO.java
 * @createTime 2023/3/15 15:13:00
 */
@Data
@Accessors(chain = true)
public class CommandDistributionVO {

  /**
   * 主键ID
   */
  private String id;

  /**
   * 名称
   */
  private String name;

  /**
   * 数值
   */
  private Long value;

  /**
   * 百分比
   */
  private BigDecimal rate;

}
