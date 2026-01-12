package com.dbappsecurity.aas.module.resources.entity;

import lombok.Data;

/**
 * API部署域选择器视图类
 *
 * @author zhen.li
 * @ClassName ResApiDestDomainSelectVO.java
 * @createTime 2022/11/24 9:52:00
 */
@Data
public class ResApiContentTypeSelectVO {

  /**
   * API返回类型
   */
  private String apiContentType;

  /**
   * API返回类型名称
   */
  private String apiContentTypeName;

}
