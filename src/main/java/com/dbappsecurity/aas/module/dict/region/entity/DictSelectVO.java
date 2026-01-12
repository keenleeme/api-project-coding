package com.dbappsecurity.aas.module.dict.region.entity;

import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 字典下拉选择器
 *
 * @author zhen.li
 * @ClassName DictRegionSelectVO.java
 * @createTime 2023/5/25 19:18:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class DictSelectVO implements Serializable {

  private static final long serialVersionUID = -6664520081655033737L;

  /**
   * 键
   */
  private String dictSelectKey;

  /**
   * 值
   */
  private String dictSelectValue;

}
