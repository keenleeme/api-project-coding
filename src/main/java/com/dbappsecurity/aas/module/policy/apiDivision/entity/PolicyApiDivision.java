package com.dbappsecurity.aas.module.policy.apiDivision.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.dbappsecurity.aas.common.json.CommaList;
import com.dbappsecurity.aas.common.order.OrderByField;
import com.dbappsecurity.aas.common.valid.BatchEditGroup;
import com.dbappsecurity.aas.common.valid.CreateGroup;
import com.dbappsecurity.aas.common.valid.UpdateGroup;
import com.dbappsecurity.aas.common.enums.StatusEnum;
import com.dbappsecurity.aas.common.enums.SourceEnum;
import com.dbappsecurity.aas.module.resources.entity.enums.ApiClassEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.io.Serializable;
import java.time.LocalDateTime;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * API划分策略表
 *
 * @author stream.shen
 * @createTime 2022/12/20 14:18:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("t_policy_api_division")
public class PolicyApiDivision extends Model<PolicyApiDivision> {

  private static final long serialVersionUID = 1L;

  /**
   * API划分策略主键ID
   */
  @CommaList
  @NotBlank(message = "api划分策略主键ID(policyApiDivisionId)必填", groups = {UpdateGroup.class, BatchEditGroup.class})
  @TableId(value = "policy_api_division_id", type = IdType.ASSIGN_ID)
  private String policyApiDivisionId;

  /**
   * API划分策略名称
   */
  @NotBlank(message = "api划分策略名称不能为空或null", groups = {CreateGroup.class, UpdateGroup.class})
  @TableField(value = "policy_api_division_name", insertStrategy = FieldStrategy.NOT_EMPTY, updateStrategy = FieldStrategy.NOT_EMPTY)
  private String policyApiDivisionName;

  /**
   * API划分策略规则组配置详情
   */
  @TableField("policy_api_division_rule_config")
  private String policyApiDivisionRuleConfig;

  /**
   * API划分策略说明
   */
  @TableField("policy_api_division_comment")
  private String policyApiDivisionComment;

  /**
   * API划分策略状态：enable启用 disable禁用
   */
  @OrderByField
  @NotNull(message = "API划分策略状态必填", groups = {BatchEditGroup.class})
  @TableField("policy_api_division_status")
  private StatusEnum policyApiDivisionStatus;

  /**
   * API划分策略来源：system系统内置，user用户创建
   */
  @OrderByField
  @Null(message = "API划分来源不可指定", groups = {CreateGroup.class, UpdateGroup.class})
  @TableField(value = "policy_api_division_source", insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
  private SourceEnum policyApiDivisionSource;

  /**
   * API划分策略类型：api API划分 url URL划分
   */
  @TableField(value = "policy_api_division_type")
  private ApiClassEnum policyApiDivisionType;

  /**
   * 创建时间
   */
  @OrderByField
  @JsonIgnore
  @TableField(value = "create_time", fill = FieldFill.INSERT)
  private LocalDateTime createTime;

  /**
   * 修改时间
   */
  @OrderByField
  @JsonIgnore
  @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
  private LocalDateTime updateTime;

  /**
   * 是否被删除：0未被删除，1已被删除
   */
  @JsonIgnore
  @TableField("deleted")
  private Integer deleted;


  public static final String POLICY_API_DIVISION_ID = "policy_api_division_id";

  public static final String POLICY_API_DIVISION_NAME = "policy_api_division_name";

  public static final String POLICY_API_DIVISION_RULE_CONFIG = "policy_api_division_rule_config";

  public static final String POLICY_API_DIVISION_COMMENT = "policy_api_division_comment";

  public static final String POLICY_API_DIVISION_STATUS = "policy_api_division_status";

  public static final String POLICY_API_DIVISION_SOURCE = "policy_api_division_source";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
    return this.policyApiDivisionId;
  }

}
