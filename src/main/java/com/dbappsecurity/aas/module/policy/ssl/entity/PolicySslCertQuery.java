package com.dbappsecurity.aas.module.policy.ssl.entity;

import com.dbappsecurity.aas.common.json.CommaList;
import com.dbappsecurity.aas.common.json.LikeEscape;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import com.dbappsecurity.aas.common.Pages;
import jakarta.validation.Valid;
import com.fasterxml.jackson.annotation.JsonUnwrapped;

/**
 *
 * ssl证书策略配置表分页查询条件bean对象
 *
 * @author stream.shen

 * @createTime 2023/03/30 17:38:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class PolicySslCertQuery {

  /**
   * ssl证书策略私钥名称(左右模糊查询)
   */
  @LikeEscape
  private String policySslCertKey;

  /**
   * ssl证书策略状态(英文逗号隔开)
   */
  @CommaList
  private String policySslCertStatus;

  /**
   * ssl证书策略主键ID(英文逗号隔开)
   */
  @CommaList
  private String policySslCertId;

  /**
   * ssl证书私钥文件名称(左右模糊查询)
   */
  @LikeEscape
  private String policySslCertFileName;

  @Valid
  @JsonUnwrapped
  private Pages pages;

}
