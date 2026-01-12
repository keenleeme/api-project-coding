package com.dbappsecurity.aas.module.dict.department.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 *
 * 人员与部门组织的关联关系 返回给前端的视图对象
 *
 * @author stream.shen

 * @createTime 2022/05/12 09:43:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ToString(callSuper = true)
public class PersonDepartmentRelationVO extends PersonDepartmentRelation {

}
