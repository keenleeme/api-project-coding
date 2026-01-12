package com.dbappsecurity.aas.module.resources.entity;

import lombok.Data;

/**
 * API访问域选择器视图类
 *
 * @author zhen.li
 * @ClassName ResApiSrcDomainSelectVO.java
 * @createTime 2022/11/24 9:52:00
 */
@Data
public class ResApiSrcDomainSelectVO {

  /**
   * API访问域ID
   */
  private String apiSrcDomainId;

  /**
   * API访问域名称
   */
  private String apiSrcDomainName;

  /**
   * API访问域数量
   */
  private Long apiSrcDomainNum;

}
