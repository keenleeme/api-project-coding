package com.dbappsecurity.aas.module.aidsc.datastatistics.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 个人信息统计
 *
 * @author zhen.li
 * @ClassName PersonSensitiveBean.java
 * @createTime 2023/6/14 10:50:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class OutDataSensitiveBean {
  /**
   * labelName : 姓名
   * num : 100
   */

  /**
   * 标签名
   */
  private String labelName;
  /**
   * 数量
   */
  private String num;
}
