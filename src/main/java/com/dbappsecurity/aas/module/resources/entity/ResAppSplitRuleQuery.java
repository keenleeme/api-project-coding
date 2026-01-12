package com.dbappsecurity.aas.module.resources.entity;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 应用拆分规则查询实体类
 *
 * @author stream.shen
 * @ClassName ResAppSplitRuleQuery.java
 * @createTime 2025/7/7 10:45:00
 */
@Data
public class ResAppSplitRuleQuery {
  /**
   * 应用ID
   */
  @NotBlank(message = "应用ID不能为空")
  private String appId;
}
