package com.dbappsecurity.aas.module.datatag.entity;

import java.io.Serial;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 业务数据标签业务类
 *
 * @author zhen.li
 * @ClassName DataTagBusinessBO.java
 * @createTime 2024/7/19 10:12:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
public class DataTagBusinessBO extends DataTagBusiness {

  @Serial
  private static final long serialVersionUID = 1078641093606656113L;

}
