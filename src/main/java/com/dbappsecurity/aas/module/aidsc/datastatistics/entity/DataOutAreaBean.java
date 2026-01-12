package com.dbappsecurity.aas.module.aidsc.datastatistics.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 数据跨域传输
 *
 * @author zhen.li
 * @ClassName DataOutAreaBean.java
 * @createTime 2023/6/14 10:56:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class DataOutAreaBean {
  /**
   * country : 美国
   * province :
   * city :
   * dataOutTotal : 100
   * dataOutFlow : 1024
   */

  /**
   * 国家
   */
  private String country;
  /**
   * 省
   */
  private String province;
  /**
   * 市
   */
  private String city;
  /**
   * 数量
   */
  private String dataOutTotal;
  /**
   * 大小
   */
  private String dataOutFlow;
}
