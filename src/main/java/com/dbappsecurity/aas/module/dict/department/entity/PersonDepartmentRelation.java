package com.dbappsecurity.aas.module.dict.department.entity;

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
 *
 * 人员与部门组织的关联关系
 *
 * @author stream.shen

 * @createTime 2022/05/12 09:43:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("t_person_department_relation")
public class PersonDepartmentRelation extends Model<PersonDepartmentRelation> {

  private static final long serialVersionUID = 1L;

  /**
   * 人员与部门组织
   */
  @TableId(value = "id", type = IdType.ASSIGN_ID)
  private String id;

  /**
   * 人员信息主键ID，即t_dict_person表的person_id
   */
  @TableField(value = "person_id")
  private String personId;

  /**
   * 部门组织主键ID，即t_dict_department表的department_id
   */
  @TableField(value = "department_id")
  private String departmentId;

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


  public static final String ID = "id";

  public static final String PERSON_ID = "person_id";

  public static final String DEPARTMENT_ID = "department_id";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
      return this.departmentId;
  }

}
