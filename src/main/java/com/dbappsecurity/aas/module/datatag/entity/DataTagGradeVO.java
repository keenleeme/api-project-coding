package com.dbappsecurity.aas.module.datatag.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 数据标签分级展示类
 *
 * @author zhen.li
 * @ClassName DataTagGradeVO.java
 * @createTime 2022/12/26 15:44:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class DataTagGradeVO extends DataTagGrade {

  private static final long serialVersionUID = 5233794116324557637L;

}
