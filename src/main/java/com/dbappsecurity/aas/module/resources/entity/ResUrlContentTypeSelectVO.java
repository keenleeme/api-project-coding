package com.dbappsecurity.aas.module.resources.entity;

import lombok.Data;

/**
 * URL部署域选择器视图类
 *
 * @author zhen.li
 * @ClassName ResUrlContentTypeSelectVO.java
 * @createTime 2024/01/19 11:32:00
 */
@Data
public class ResUrlContentTypeSelectVO {

  /**
   * URL返回类型
   */
  private String urlContentType;

  /**
   * URL返回类型名称
   */
  private String urlContentTypeName;

}
