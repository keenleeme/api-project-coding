package com.dbappsecurity.aas.module.dict.department.entity;

import com.dbappsecurity.aas.common.Pages;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import jakarta.validation.Valid;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 *
 * 人员与部门组织的关联关系分页查询条件bean对象
 *
 * @author stream.shen

 * @createTime 2022/05/12 09:43:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ToString(callSuper = true)
public class PersonDepartmentRelationQuery {

  @Valid
  @JsonUnwrapped
  private Pages pages;

}
