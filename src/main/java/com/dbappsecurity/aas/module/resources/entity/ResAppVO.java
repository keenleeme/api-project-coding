package com.dbappsecurity.aas.module.resources.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 应用资源 返回给前端的视图对象
 *
 * @author stream.shen
 * @createTime 2022/06/21 15:22:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class ResAppVO extends ResApp {

  /**
   * 文件资源数量
   */
  private Long resFileCount;

  /**
   * API资源数量
   */
  private Long resApiCount;

  /**
   * 账号资源数量
   */
  private Long resAccountCount;

  /**
   * 应用部署域名称
   */
  @JsonProperty("appDestDomainName")
  private String appDestDomain;

  /**
   * 应用部署域主键ID
   */
  private String appDestDomainId;

  /**
   * 应用访问域名称
   */
  @JsonProperty("appSrcDomainName")
  private String appSrcDomain;

  /**
   * 应用访问域主键ID
   */
  private String appSrcDomainId;

}
