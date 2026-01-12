package com.dbappsecurity.aas.module.datatag.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 数据标签分级业务类
 *
 * @author zhen.li
 * @ClassName DataTagGradeBO.java
 * @createTime 2022/12/26 20:25:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class DataTagGradeBO extends DataTagGrade {

  private static final long serialVersionUID = 7400223855990299849L;

}
