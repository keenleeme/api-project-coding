package com.dbappsecurity.aas.module.report.query.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 数据标签统计展示类
 *
 * @author zhen.li
 * @ClassName DataTagNameVO.java
 * @createTime 2023/3/15 11:11:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class DataTagNameVO implements Serializable {

  private static final long serialVersionUID = -8374623163331231972L;

  /**
   * 数据标签名称
   */
  private String dataTagName;

  /**
   * 数据标签名称数量
   */
  private Long dataTagNameNum;

  /**
   * 数据标签数量占比
   */
  private BigDecimal dataTagNameRate;

}
