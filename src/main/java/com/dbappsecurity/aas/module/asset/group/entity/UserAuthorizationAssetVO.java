package com.dbappsecurity.aas.module.asset.group.entity;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 用户授权资产展示类
 *
 * @author zhen.li
 * @ClassName UserAuthorizationAsset.java
 * @createTime 2024/7/15 20:06:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class UserAuthorizationAssetVO implements Serializable {

  @Serial
  private static final long serialVersionUID = 6839115929449508857L;

  /**
   * 用户ID
   */
  private String userId;

  /**
   * 用户名
   */
  private String username;

  /**
   * 资产授权类型
   */
  private String assetAuthorityType;

  /**
   * 是否拥有资产授权
   */
  private Boolean hasUserAuthorizationAsset;

  /**
   * 资产列表信息
   */
  private List<AssetInfo> assetList;

  /**
   * 资产列表信息
   */
  @Data
  @Accessors(chain = true)
  public static class AssetInfo implements Serializable {

    @Serial
    private static final long serialVersionUID = 5621632096325886963L;

    /**
     * 应用ID
     */
    private String appId;

    /**
     * 应用名称
     */
    private String appName;

  }

}
