package com.dbappsecurity.aas.module.policy.ipNat.entity;

import com.dbappsecurity.aas.common.json.CommaStr2List;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * ip nat策略配置表删除传输类
 *
 * @author zhen.li
 * @ClassName PolicyIpNatDelDTO.java
 * @createTime 2025/2/18 11:11:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class PolicyIpNatDelDTO implements Serializable {

  @Serial
  private static final long serialVersionUID = 5542914835759158895L;

  /**
   * ip nat 策略配置表ID
   */
  @CommaStr2List
  private List<Long> policyIpNatId;

}
