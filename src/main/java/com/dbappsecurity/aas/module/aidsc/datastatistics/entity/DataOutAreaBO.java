package com.dbappsecurity.aas.module.aidsc.datastatistics.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 数据跨域传输业务类
 *
 * @author zhen.li
 * @ClassName DataOutAreaBO.java
 * @createTime 2023/6/14 10:56:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class DataOutAreaBO {
  /**
   * 目的地址是否出境
   */
  private Integer isDipAbroad;
  /**
   * 目的地址
   */
  private String dipRegionName;
  /**
   * 数量
   */
  private Long dataOutTotal;
  /**
   * 大小
   */
  private Long dataOutFlow;
}
