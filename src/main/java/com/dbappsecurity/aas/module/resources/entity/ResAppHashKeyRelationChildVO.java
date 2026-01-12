package com.dbappsecurity.aas.module.resources.entity;

import java.io.Serial;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 应用哈希值与应用ID的展示类
 *
 * @author zhen.li
 * @createTime 2025/07/04 14:54:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class ResAppHashKeyRelationChildVO implements Serializable {

  @Serial
  private static final long serialVersionUID = -4991813699863857552L;

  /**
   * 应用的URL前缀
   */
  private String urlPrefix;

  /**
   * 应用ID
   */
  private Long appId;

}