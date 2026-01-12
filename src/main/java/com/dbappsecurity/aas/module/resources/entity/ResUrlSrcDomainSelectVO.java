package com.dbappsecurity.aas.module.resources.entity;

import lombok.Data;

/**
 * URL访问域选择器视图类
 *
 * @author zhen.li
 * @ClassName ResUrlSrcDomainSelectVO.java
 * @createTime 2022/11/24 9:52:00
 */
@Data
public class ResUrlSrcDomainSelectVO {

  /**
   * URL访问域ID
   */
  private String urlSrcDomainId;

  /**
   * URL访问域名称
   */
  private String urlSrcDomainName;

  /**
   * URL访问域数量
   */
  private Long urlSrcDomainNum;

}
