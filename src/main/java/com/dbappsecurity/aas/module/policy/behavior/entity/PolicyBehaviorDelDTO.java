package com.dbappsecurity.aas.module.policy.behavior.entity;

import com.dbappsecurity.aas.common.json.CommaStr2List;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 行为风险策略删除传输类
 *
 * @author zhen.li
 * @ClassName PolicyBehaviorDelDTO.java
 * @createTime 2025/2/17 16:10:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class PolicyBehaviorDelDTO implements Serializable {

  @Serial
  private static final long serialVersionUID = -7530003871732545211L;

  /**
   * 行为风险策略ID
   */
  @CommaStr2List
  private List<Long> policyBehaviorId;

}
