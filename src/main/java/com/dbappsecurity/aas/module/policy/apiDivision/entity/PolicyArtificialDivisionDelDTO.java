package com.dbappsecurity.aas.module.policy.apiDivision.entity;

import com.dbappsecurity.aas.common.json.CommaList;
import jakarta.validation.constraints.NotBlank;
import java.io.Serial;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 人工划分策略删除传输类
 *
 * @author zhen.li
 * @ClassName PolicyArtificialDivisionDelDTO.java
 * @createTime 2025/2/18 10:49:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class PolicyArtificialDivisionDelDTO implements Serializable {

  @Serial
  private static final long serialVersionUID = -4145683296136311708L;

  /**
   * 策略人工划分ID
   */
  @CommaList
  @NotBlank(message = "策略人工划分ID不能为空")
  private String policyArtificialDivisionId;

}
