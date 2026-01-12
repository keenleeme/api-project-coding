package com.dbappsecurity.aas.module.dict.department.entity;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 部门组织字典 返回给前端的视图对象
 *
 *
 * @author stream.shen
 * @createTime 2022/05/12 09:43:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ToString(callSuper = true)
public class DictDepartmentVO extends DictDepartment {

  /**
   * 部门组织路径，如果一个部门组织有上级部门，则格式为：一级部门/二级部门/三级部门。此字段供展示用
   */
  @JsonSerialize(converter = DepartmentPathConverter.class)
  private String departmentPath;

}
