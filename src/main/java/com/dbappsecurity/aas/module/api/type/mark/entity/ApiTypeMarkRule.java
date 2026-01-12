package com.dbappsecurity.aas.module.api.type.mark.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.dbappsecurity.aas.common.enums.SourceEnum;
import com.dbappsecurity.aas.common.json.CommaList;
import com.dbappsecurity.aas.common.order.OrderByField;
import com.dbappsecurity.aas.common.valid.BatchEditGroup;
import com.dbappsecurity.aas.common.valid.CreateGroup;
import com.dbappsecurity.aas.common.valid.UpdateGroup;
import com.dbappsecurity.aas.module.resources.entity.enums.EnableStatusEnum;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 *
 * API类型打标规则
 *
 * @author stream.shen
 * @createTime 2024/01/11 10:47:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@TableName("t_api_type_mark_rule")
public class ApiTypeMarkRule extends Model<ApiTypeMarkRule> {

  private static final long serialVersionUID = 1L;

  /**
   * API类型打标规则ID
   */
  @CommaList
  @NotEmpty(message = "API类型打标规则主键ID不能为空", groups = {UpdateGroup.class,BatchEditGroup.class})
  @TableId(value = "api_type_mark_rule_id", type = IdType.ASSIGN_ID)
  private String apiTypeMarkRuleId;

  /**
   * API类型打标规则名称
   */
  @NotEmpty(message = "API类型打标规则名称不能为空",groups = CreateGroup.class)
  @TableField(value = "api_type_mark_rule_name",updateStrategy = FieldStrategy.NEVER)
  private String apiTypeMarkRuleName;

  /**
   * API类型打标规则状态：1启用，0禁用
   */
  @OrderByField
  @NotNull(message = "API类型打标规则状态不能为空", groups = {CreateGroup.class,BatchEditGroup.class})
  @TableField("api_type_mark_rule_status")
  private EnableStatusEnum apiTypeMarkRuleStatus;

  /**
   * API类型打标规则配置信息
   */
  @TableField("api_type_mark_rule_config")
  private String apiTypeMarkRuleConfig;

  /**
   * API类型打标规则备注说明
   */
  @TableField("api_type_mark_rule_comment")
  private String apiTypeMarkRuleComment;

  /**
   * API类型打标规则来源：system系统内置，user用户添加
   */
  @TableField(value = "api_type_mark_rule_source" ,updateStrategy = FieldStrategy.NEVER)
  private SourceEnum apiTypeMarkRuleSource;

  /**
   * 创建时间
   */
  @JsonIgnore
  @OrderByField
  @TableField(value = "create_time", fill = FieldFill.INSERT)
  private LocalDateTime createTime;

  /**
   * 修改时间
   */
  @JsonIgnore
  @OrderByField
  @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
  private LocalDateTime updateTime;

  /**
   * 是否被删除，0未被删除，1已被删除
   */
  @JsonIgnore
  @TableField("deleted")
  private Integer deleted;


  public static final String API_TYPE_MARK_RULE_ID = "api_type_mark_rule_id";

  public static final String API_TYPE_MARK_RULE_NAME = "api_type_mark_rule_name";

  public static final String API_TYPE_MARK_RULE_STATUS = "api_type_mark_rule_status";

  public static final String API_TYPE_MARK_RULE_CONFIG = "api_type_mark_rule_config";

  public static final String API_TYPE_MARK_RULE_COMMENT = "api_type_mark_rule_comment";

  public static final String API_TYPE_MARK_RULE_SOURCE = "api_type_mark_rule_source";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
      return this.apiTypeMarkRuleName;
  }

}
