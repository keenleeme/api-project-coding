package com.dbappsecurity.aas.module.hengnao.entity;

import java.io.Serial;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 恒脑配置展示类
 *
 * @author zhen.li
 * @ClassName HengnaoDbConfigVO.java
 * @createTime 2025/8/18 16:14:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
public class HengnaoDbConfigVO extends HengnaoDbConfig {

  @Serial
  private static final long serialVersionUID = 3837103892353829111L;

  /**
   * 是否可以开启恒脑对接状态 true 可以 false 不可以
   */
  private Boolean hengnaoCanEnableStatus;

  /**
   * 恒脑对接不能开启的原因
   */
  private String hengnaoCannotEnableReason;

}
