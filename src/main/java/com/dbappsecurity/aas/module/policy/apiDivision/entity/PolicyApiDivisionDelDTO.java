package com.dbappsecurity.aas.module.policy.apiDivision.entity;

import com.dbappsecurity.aas.common.json.CommaStr2List;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * API划分策略删除传输类
 *
 * @author zhen.li
 * @ClassName PolicyApiDivisionDelDTO.java
 * @createTime 2025/2/18 10:52:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class PolicyApiDivisionDelDTO implements Serializable {

  @Serial
  private static final long serialVersionUID = -654682560406736174L;

  /**
   * API划分策略表ID
   */
  @CommaStr2List
  private List<Long> policyApiDivisionId;

}
