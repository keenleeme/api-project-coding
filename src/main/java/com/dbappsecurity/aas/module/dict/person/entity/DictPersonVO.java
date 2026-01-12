package com.dbappsecurity.aas.module.dict.person.entity;

import com.dbappsecurity.aas.module.dict.department.entity.DepartmentPathConverter;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;


/**
 *
 * 人员信息字典 返回给前端的视图对象
 *
 * @author stream.shen

 * @createTime 2022/05/12 09:40:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
public class DictPersonVO extends DictPerson {

  /**
   * 部门组织ID，多个组织ID用逗号隔开
   */
  private String departmentId;

  /**
   * 部门组织名称，多个组织ID用逗号隔开
   */
  private String departmentName;

  /**
   * 部门组织路径，如果一个部门组织有上级部门，则格式为：一级部门/二级部门/三级部门，如果此条人员信息隶属于多个部门组织，则多个部门组织之间用逗号隔开。此字段供展示用
   */
  @JsonSerialize(converter = DepartmentPathConverter.class)
  private String departmentPath;

}
