package com.dbappsecurity.aas.module.resources.entity;

import com.dbappsecurity.aas.common.IUserAuthAssetQuery;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.json.CommaList;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import jakarta.validation.Valid;
import java.io.Serializable;

/**
 * 账号提取配置分页查询条件bean对象
 *
 * @author stream.shen
 * @createTime 2022/06/21 15:22:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class AccountPickQuery implements IUserAuthAssetQuery, Serializable {

  private static final long serialVersionUID = 5542629233450603487L;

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

  @Valid
  @JsonUnwrapped
  private Pages pages;

}
