package com.dbappsecurity.aas.module.datatag.entity;

import java.io.Serial;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 业务数据标签展示类
 *
 * @author zhen.li
 * @ClassName DataTagBusinessVO.java
 * @createTime 2024/7/19 9:31:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
public class DataTagBusinessVO extends DataTagBusiness {

  @Serial
  private static final long serialVersionUID = 2081338076551169413L;

  /**
   * 业务数据标签状态 启用 禁用
   */
  private String dataTagBusinessStatusName;

  /**
   * 业务数据标签来源 系统内置 用户添加
   */
  private String dataTagBusinessSourceName;

}
