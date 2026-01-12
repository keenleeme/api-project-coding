package com.dbappsecurity.aas.module.resources.entity;

import com.dbappsecurity.aas.common.UserAuthAssetQuery;
import com.dbappsecurity.aas.common.json.CommaList;
import com.dbappsecurity.aas.module.resources.entity.enums.AccountPickStatusEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 账号提取配置 业务Bean对象
 *
 * @author zhen.li
 * @createTime 2022/08/25 15:45:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class AccountPickUpdateBO extends UserAuthAssetQuery implements Serializable {

  private static final long serialVersionUID = -8312874023076439415L;

  /**
   * 修改后的账号提取配置状态
   */
  @NotNull(message = "修改后的账号提取配置状态(newAccountPickStatus)必填")
  private AccountPickStatusEnum newAccountPickStatus;

  /**
   * 应用资源ID(英文逗号隔开)
   */
  @CommaList
  private String appId;

  /**
   * API资源ID (英文逗号隔开)
   */
  @CommaList
  private String apiId;

  /**
   * 账号提取配置状态
   */
  private String accountPickStatus;

  /**
   * 账号提取配置注释说明
   */
  private String accountPickComment;

  /**
   * 账号提取配置ID (英文逗号隔开)
   */
  @CommaList
  private String accountPickId;

  /**
   * 账号提取位置配置
   */
  private String accountPickLocation;

  /**
   * 账号登录凭证位置配置
   */
  private String accountTokenLocation;

}
