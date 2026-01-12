package com.dbappsecurity.aas.module.policy.apiDivision.entity;

import com.dbappsecurity.aas.module.resources.entity.enums.ApiClassEnum;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 人工划分策略类型聚合展示VO
 *
 * @author zhen.li
 * @ClassName PolicyArtificialDivisionTypeAggVO.java
 * @createTime 2024/1/22 10:06:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class PolicyArtificialDivisionTypeAggVO implements Serializable {

  /**
   * 策略类型
   */
  private ApiClassEnum resourceType;

  /**
   * 策略类型数量
   */
  private Long resourceTypeNum;

}
