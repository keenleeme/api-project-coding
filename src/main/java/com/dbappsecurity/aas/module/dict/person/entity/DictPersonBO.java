package com.dbappsecurity.aas.module.dict.person.entity;

import com.dbappsecurity.aas.common.json.CommaList;
import com.dbappsecurity.aas.common.valid.CreateGroup;
import com.dbappsecurity.aas.common.valid.UpdateGroup;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.Accessors;


/**
 * 人员信息字典 业务bean对象
 *
 * @author stream.shen
 * @createTime 2022/05/12 09:40:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ToString(callSuper = true)
public class DictPersonBO extends DictPerson {

  /**
   * 部门组织ID，多个组织ID用逗号隔开
   */
  @CommaList
  @NotBlank(message = "部门组织ID(departmentId)不能为空或null", groups = {CreateGroup.class, UpdateGroup.class, OperationGroup.class})
  private String departmentId;

}
