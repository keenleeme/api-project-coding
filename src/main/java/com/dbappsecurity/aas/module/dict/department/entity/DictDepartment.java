package com.dbappsecurity.aas.module.dict.department.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.dbappsecurity.aas.common.valid.CreateGroup;
import com.dbappsecurity.aas.common.valid.UpdateGroup;
import com.dbappsecurity.aas.common.enums.SourceEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.io.Serializable;
import java.time.LocalDateTime;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 部门组织字典
 *
 * @author stream.shen
 * @createTime 2022/05/12 09:43:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("t_dict_department")
public class DictDepartment extends Model<DictDepartment> {

  private static final long serialVersionUID = 1L;

  /**
   * 部门组织主键ID
   */
  @NotBlank(message = "部门组织主键ID(departmentId)必填", groups = {UpdateGroup.class})
  @TableId(value = "department_id", type = IdType.ASSIGN_ID)
  private String departmentId;

  /**
   * 部门组织名称
   */
  @NotBlank(message = "部门组织名称(departmentName)不能为空或null", groups = {CreateGroup.class, UpdateGroup.class})
  @TableField(value = "department_name")
  private String departmentName;

  /**
   * 部门组织父级ID
   */
  @TableField(value = "department_parent_id")
  private String departmentParentId;

  /**
   * 部门组织数据来源：user用户添加
   */
  @JsonIgnore
  @TableField("department_source")
  private SourceEnum departmentSource = SourceEnum.USER;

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

  /**
   * 单位组织深度标识
   */
  @JsonIgnore
  @TableField(exist = false)
  private Integer depth;

  public static final String DEPARTMENT_ID = "department_id";

  public static final String DEPARTMENT_NAME = "department_name";

  public static final String DEPARTMENT_PARENT_ID = "department_parent_id";

  public static final String DEPARTMENT_SOURCE = "department_source";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
    return this.departmentParentId;
  }

}
