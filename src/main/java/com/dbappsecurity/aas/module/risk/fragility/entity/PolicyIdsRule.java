package com.dbappsecurity.aas.module.risk.fragility.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import java.io.Serializable;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * ids规则
 * 
 * @author lion.li
 * @ClassName PolicyIdsRule.java
 * @createTime 2023/07/03 14:07:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("t_policy_ids_rule")
public class PolicyIdsRule extends Model<PolicyIdsRule> {

  private static final long serialVersionUID = 1L;

  /**
   * 规则id
   */
  @TableId(value = "ids_rule_id", type = IdType.ASSIGN_ID)
  private String idsRuleId;

  /**
   * ids规则名称
   */
  @TableField("ids_rule_name")
  private String idsRuleName;

  /**
   * ids规则状态 disable 禁用，enable 启用
   */
  @TableField("ids_rule_status")
  private String idsRuleStatus;

  /**
   * ids规则标签ID
   */
  @TableField("ids_tag_id")
  private Integer idsTagId;

  /**
   * 创建时间
   */
  @JsonIgnore
  @TableField(value = "create_time", fill = FieldFill.INSERT)
  private LocalDateTime createTime;

  /**
   * 修改时间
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


  public static final String IDS_RULE_ID = "ids_rule_id";

  public static final String IDS_RULE_NAME = "ids_rule_name";

  public static final String IDS_RULE_STATUS = "ids_rule_status";

  public static final String IDS_TAG_ID = "ids_tag_id";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
      return this.idsRuleId;
  }

}
