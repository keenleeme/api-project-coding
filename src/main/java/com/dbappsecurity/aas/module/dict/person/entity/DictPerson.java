package com.dbappsecurity.aas.module.dict.person.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.dbappsecurity.aas.common.valid.CreateGroup;
import com.dbappsecurity.aas.common.valid.UpdateGroup;
import java.io.Serializable;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 人员信息字典
 *
 * @author stream.shen
 * @createTime 2022/05/12 09:40:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("t_dict_person")
public class DictPerson extends Model<DictPerson> {

  private static final long serialVersionUID = 1L;

  /**
   * 人员信息主键ID
   */
  @NotBlank(message = "人员信息主键ID(personId)必填", groups = {UpdateGroup.class, OperationGroup.class})
  @TableId(value = "person_id", type = IdType.ASSIGN_ID)
  private String personId;

  /**
   * 人员姓名
   */
  @NotBlank(message = "人员姓名(personName)不能为空或null", groups = {CreateGroup.class, UpdateGroup.class})
  @TableField("person_name")
  private String personName;

  /**
   * 人员业务系统账号
   */
  @NotBlank(message = "人员业务系统账号(personAccount)不能为空或null", groups = {CreateGroup.class, UpdateGroup.class})
  @TableField("person_account")
  private String personAccount;

  /**
   * 人员常用IP
   */
  @NotBlank(message = "人员常用IP(personIp)不能为空或null", groups = {CreateGroup.class, UpdateGroup.class})
  @TableField("person_ip")
  private String personIp;

  /**
   * 人员注释说明
   */
  @TableField("person_comment")
  private String personComment;

  /**
   * 人员数据来源：user用户添加
   */
  @JsonIgnore
  @TableField("person_source")
  private String personSource;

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


  public static final String PERSON_ID = "person_id";

  public static final String PERSON_NAME = "person_name";

  public static final String PERSON_ACCOUNT = "person_account";

  public static final String PERSON_IP = "person_ip";

  public static final String PERSON_COMMENT = "person_comment";

  public static final String PERSON_SOURCE = "person_source";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
    return this.personId;
  }

  public interface OperationGroup {

  }

}
