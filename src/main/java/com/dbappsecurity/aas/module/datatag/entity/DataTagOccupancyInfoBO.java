package com.dbappsecurity.aas.module.datatag.entity;

import com.dbappsecurity.aas.module.risk.fragility.entity.enums.PolicyClassEnum;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 数据标签占用情况业务类
 *
 * @author zhen.li
 * @ClassName DataTagOccupancyInfoBO.java
 * @createTime 2023/2/14 11:23:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class DataTagOccupancyInfoBO implements Serializable {

  private static final long serialVersionUID = -5586234648643172513L;

  /**
   * 策略类型
   */
  private PolicyClassEnum policyType;

  /**
   * 策略数量
   */
  private Long policyNum;

}
