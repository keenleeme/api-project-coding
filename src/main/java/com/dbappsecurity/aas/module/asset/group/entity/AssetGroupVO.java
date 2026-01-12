package com.dbappsecurity.aas.module.asset.group.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 资产分组展示类
 *
 * @author zhen.li
 * @ClassName AssetGroupVO.java
 * @createTime 2024/7/11 17:01:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class AssetGroupVO extends AssetGroup {

  private static final long serialVersionUID = -2393440001910110680L;
  /**
   * 应用域名，多个用','隔开
   */
  private String appDomainScope;

  /**
   * 应用ID，多个用','隔开
   */
  private String appId;

  /**
   * 用户名称，多个用','隔开
   */
  private String username;

}
