package com.dbappsecurity.aas.module.aidsc.datastatistics.entity;

import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 敏感信息出域情况
 *
 *
 * @author zhen.li
 * @ClassName PersonDataOutBean.java
 * @createTime 2023/6/14 10:50:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class PersonDataOutBean {
  /**
   * dataOutPersonTotal : 100
   * personTotal : 100
   * personSensitive : [{"labelName":"姓名","num":"100"}]
   */

  /**
   * 个人数据出域量
   */
  private String dataOutPersonTotal;
  /**
   * 涉及人数
   */
  private String personTotal;
  /**
   * 个人信息统计
   */
  private List<OutDataSensitiveBean> personSensitive;

}
