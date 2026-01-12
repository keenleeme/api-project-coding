package com.dbappsecurity.aas.module.dispatch.entity;

import com.dbappsecurity.aas.module.datatag.entity.DataTag;
import com.dbappsecurity.aas.module.dispatch.service.PolicyCheckRuleConfigHandler.RuleInfo;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 数据标签二次校验规则视图类
 *
 * @author stream.shen
 * @ClassName DataTagSecValueCheckRuleVO.java
 * @createTime 2024/2/23 15:19:00
 */
@Data
@Accessors(chain = true)
public class DataTagSecValueCheckRuleVO implements Serializable {

  /**
   * 数据标签主键ID
   */
  private String dataTagId;

  /**
   * 数据标签二次校验规则配置
   */
  @JsonIgnore
  private String dataTagSecCheckRule;

  /**
   * 数据标签二次校验规则配置详情集合
   */
  @JsonProperty("secCheckRuleList")
  private List<RuleInfo> dataTagSecCheckRuleList;

  /**
   * 数据标签二次校验规则配置详情表达式
   */
  @JsonProperty("secCheckRuleExpression")
  private String dataTagSecCheckRuleExpression;

  public DataTagSecValueCheckRuleVO(DataTag dataTag) {
    this.dataTagId = dataTag.getDataTagId();
    this.dataTagSecCheckRule = dataTag.getDataTagSecValueCheckRule();
  }
}
