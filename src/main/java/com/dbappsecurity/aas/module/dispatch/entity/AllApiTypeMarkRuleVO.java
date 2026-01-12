package com.dbappsecurity.aas.module.dispatch.entity;

import com.dbappsecurity.aas.common.enums.SourceEnum;
import com.dbappsecurity.aas.module.dispatch.service.PolicyCheckRuleConfigHandler.RuleInfo;
import com.dbappsecurity.aas.module.resources.entity.enums.EnableStatusEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * API类型打标规则视图类
 *
 * @author stream.shen
 * @ClassName AllApiTypeMarkVO.java
 * @createTime 2024/1/11 15:16:00
 */
@Data
@Accessors(chain = true)
public class AllApiTypeMarkRuleVO implements Serializable {

  /**
   * API类型打标规则ID
   */
  private String apiTypeMarkRuleId;

  /**
   * API类型打标规则名称
   */
  private String apiTypeMarkRuleName;

  /**
   * API类型打标规则来源：system系统内置，user用户添加
   */
  private SourceEnum apiTypeMarkRuleSource;

  /**
   * API类型打标规则状态：1启用，0禁用
   */
  private EnableStatusEnum apiTypeMarkRuleStatus;

  /**
   * API类型打标规则配置信息
   */
  @JsonIgnore
  private String apiTypeMarkRuleConfig;

  /**
   * API类型打标规则配置信息集合
   */
  private List<RuleInfo> apiTypeMarkRuleConfigList;

  /**
   * API类型打标规则配置信息表达式
   */
  private String apiTypeMarkRuleConfigExpression;


}
