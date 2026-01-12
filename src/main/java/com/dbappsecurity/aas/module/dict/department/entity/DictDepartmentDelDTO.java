package com.dbappsecurity.aas.module.dict.department.entity;

import com.dbappsecurity.aas.common.json.CommaStr2List;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 部门组织架构删除传输类
 *
 * @author zhen.li
 * @ClassName DictDepartmentDelDTO.java
 * @createTime 2025/2/17 16:35:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class DictDepartmentDelDTO implements Serializable {

  @Serial
  private static final long serialVersionUID = -2441394492954187309L;

  /**
   * 部门组织架构ID
   */
  @CommaStr2List
  private List<String> departmentId;

}
