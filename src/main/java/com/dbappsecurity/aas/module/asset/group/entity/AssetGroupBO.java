package com.dbappsecurity.aas.module.asset.group.entity;

import com.dbappsecurity.aas.common.json.CommaList;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 资产分组业务类
 *
 * @author zhen.li
 * @ClassName AssetGroupBO.java
 * @createTime 2024/7/11 19:38:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class AssetGroupBO extends AssetGroup {

  private static final long serialVersionUID = 7178365631384701076L;

  /**
   * 应用ID,多个应用ID以逗号分隔
   */
  @CommaList
  private String appId;

  /**
   * 是否为分布式调用
   */
  private boolean isDistributedCall;

}
