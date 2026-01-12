package com.dbappsecurity.aas.module.resources.entity;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 应用资源下拉视图类
 *
 * @author stream.shen
 * @ClassName ResAppSelectVO.java
 * @createTime 2022/11/24 12:35:00
 */
@Data
@Accessors(chain = true)
public class ResAppSelectVO {

  /**
   * 应用部署域主键ID
   */
  private String appDestDomainId;

  /**
   * 应用部署域名称
   */
  private String appDestDomainName;

  /**
   * 应用访问域主键ID
   */
  private String appSrcDomainId;

  /**
   * 应用访问域名称
   */
  private String appSrcDomainName;

}
