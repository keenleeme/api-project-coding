package com.dbappsecurity.aas.module.resources.entity;

import lombok.Data;

/**
 * URL部署域选择器视图类
 *
 * @author zhen.li
 * @ClassName ResUrlDestDomainSelectVO.java
 * @createTime 2024/01/19 14:11:00
 */
@Data
public class ResUrlDestDomainSelectVO {

  /**
   * URL部署域ID
   */
  private String urlDestDomainId;

  /**
   * URL部署域名称
   */
  private String urlDestDomainName;

  /**
   * URL部署域数量
   */
  private Long urlDestDomainNum;

}
