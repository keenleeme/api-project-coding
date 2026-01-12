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
public class ResApiDestDomainSelectVO {

  /**
   * API部署域ID
   */
  private String apiDestDomainId;

  /**
   * API部署域名称
   */
  private String apiDestDomainName;

  /**
   * API部署域数量
   */
  private Long apiDestDomainNum;

}
