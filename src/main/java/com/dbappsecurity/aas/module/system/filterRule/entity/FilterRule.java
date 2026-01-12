package com.dbappsecurity.aas.module.system.filterRule.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;

import com.dbappsecurity.aas.module.policy.behavior.entity.config.DataEyeRuleTypeEnum;
import java.io.Serializable;
import java.time.LocalDateTime;

import com.dbappsecurity.aas.common.valid.CreateGroup;
import com.dbappsecurity.aas.common.valid.UpdateGroup;
import com.dbappsecurity.aas.common.enums.SourceEnum;
import com.dbappsecurity.aas.module.system.filterRule.entity.enums.FilterRuleClassEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

/**
 * 过滤规则表结构对象
 *
 * @author zhen.li
 * @createTime 2022/09/02 09:37:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("t_filter_rule")
public class FilterRule extends Model<FilterRule> {

  private static final long serialVersionUID = 1L;

  /**
   * 过滤规则ID
   */
  @NotEmpty(message = "过滤规则主键ID必填", groups = UpdateGroup.class)
  @TableId(value = "filter_rule_id", type = IdType.ASSIGN_ID)
  private String filterRuleId;

  /**
   * 过滤规则名称
   */
  @NotEmpty(message = "过滤规则名称必填", groups = {CreateGroup.class, UpdateGroup.class})
  @TableField("filter_rule_name")
  private String filterRuleName;

  /**
   * 过滤规则备注说明
   */
  @TableField("filter_rule_comment")
  private String filterRuleComment;

  /**
   * 过滤规则状态：1启用，0禁用
   */
  @NotNull(message = "过滤规则状态必填", groups = {CreateGroup.class, UpdateGroup.class})
  @TableField("filter_rule_status")
  private Integer filterRuleStatus;

  /**
   * 过滤规则生效的应用层协议
   */
  @TableField("proto_app")
  private String protoApp;

  /**
   * 过滤规则分类：black黑名单，white白名单
   */
  @NotNull(message = "过滤规则分类必填", groups = {CreateGroup.class, UpdateGroup.class})
  @TableField("filter_rule_class")
  private FilterRuleClassEnum filterRuleClass;

  /**
   * 过滤规则配置信息，JSON数组，数组中每个对象根据过滤方式不同而有不同的结构
   */
  @TableField("filter_rule_config")
  private String filterRuleConfig;

  /**
   * 过滤规则配置信息的条件关系表达式
   */
  @TableField("filter_rule_config_expression")
  private String filterRuleConfigExpression;

  /**
   * 过滤规则来源：system系统内置，user用户添加
   */
  @TableField("filter_rule_source")
  private SourceEnum filterRuleSource;

  /**
   * 过滤规则类型：aas，dataEye
   */
  @TableField("filter_rule_type")
  private DataEyeRuleTypeEnum filterRuleType;

  /**
   * 创建时间
   */
  @JsonIgnore
  @TableField(value = "create_time", fill = FieldFill.INSERT)
  private LocalDateTime createTime;

  /**
   * 更新时间
   */
  @JsonIgnore
  @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
  private LocalDateTime updateTime;

  /**
   * 是否被删除，0未被删除，1已被删除
   */
  @JsonIgnore
  @TableField("deleted")
  private Integer deleted;


  public static final String FILTER_RULE_ID = "filter_rule_id";

  public static final String FILTER_RULE_NAME = "filter_rule_name";

  public static final String FILTER_RULE_COMMENT = "filter_rule_comment";

  public static final String FILTER_RULE_STATUS = "filter_rule_status";

  public static final String PROTO_APP = "proto_app";

  public static final String FILTER_RULE_CLASS = "filter_rule_class";

  public static final String FILTER_RULE_CONFIG = "filter_rule_config";

  public static final String FILTER_RULE_CONFIG_EXPRESSION = "filter_rule_config_expression";

  public static final String FILTER_RULE_SOURCE = "filter_rule_source";

  public static final String FILTER_RULE_TYPE = "filter_rule_type";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
    return this.filterRuleId;
  }

}
