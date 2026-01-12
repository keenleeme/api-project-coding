package com.dbappsecurity.aas.module.aidsc.datastatistics.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 数据出域协议
 *
 * @author zhen.li
 * @ClassName DataOutProtocolBean.java
 * @createTime 2023/6/14 10:55:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class DataOutProtocolBean {
  /**
   * protocolType : API
   * num : 100
   */

  /**
   * 协议类型
   */
  private String protocolType;
  /**
   * 数量
   */
  private String num;
}
