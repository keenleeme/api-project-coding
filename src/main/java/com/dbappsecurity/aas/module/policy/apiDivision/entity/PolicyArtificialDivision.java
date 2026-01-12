package com.dbappsecurity.aas.module.policy.apiDivision.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.dbappsecurity.aas.common.valid.UpdateGroup;
import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 人工划分策略表
 *
 * @author zhen.li
 * @createTime 2024/01/11 10:34:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@TableName("t_policy_artificial_division")
public class PolicyArtificialDivision extends Model<PolicyArtificialDivision> {

  private static final long serialVersionUID = 1L;

  /**
   * 人工划分策略ID
   */
  @NotBlank(message = "人工划分策略主键ID(policyArtificialDivisionId)必填", groups = {UpdateGroup.class})
  @TableId(value = "policy_artificial_division_id", type = IdType.ASSIGN_ID)
  private String policyArtificialDivisionId;

  /**
   * 资源ID（API或URL资源ID）
   */
  @TableField(value = "resource_id")
  private String resourceId;

  /**
   * 资源类型 （api或url）
   */
  @TableField("resource_type")
  private String resourceType;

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
   * 是否被删除：0未被删除，1已被删除
   */
  @JsonIgnore
  @TableField("deleted")
  private Integer deleted;

  public static final String POLICY_ARTIFICIAL_DIVISION_ID = "policy_artificial_division_id";

  public static final String RESOURCE_ID = "resource_id";

  public static final String RESOURCE_TYPE = "resource_type";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
    return this.resourceId;
  }

}
