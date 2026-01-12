package com.dbappsecurity.aas.module.resources.entity;

import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.SubstepQuery;
import com.dbappsecurity.aas.common.json.CommaList;
import com.dbappsecurity.aas.common.json.LikeEscape;
import com.dbappsecurity.aas.module.resources.entity.json.AccountDepartmentIdHandler;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import jakarta.validation.Valid;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 账号资源信息分页查询条件bean对象
 *
 * @author zhen.li
 * @ClassName ResAccountQuery.java
 * @createTime 2022/8/29 10:23:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class ResAccountQuery extends SubstepQuery implements Serializable {

  private static final long serialVersionUID = 1999516047176213194L;

  /**
   * 发现时间开始时间戳（毫秒）
   */
  private LocalDateTime discoverStartTime;

  /**
   * 发现时间结束时间戳（毫秒）
   */
  private LocalDateTime discoverEndTime;

  /**
   * 最后活跃时间开始时间戳
   */
  private LocalDateTime lastActiveStartTime;

  /**
   * 最后活跃时间结束时间戳
   */
  private LocalDateTime lastActiveEndTime;

  /**
   * 组织架构ID(英文逗号隔开)
   */
  @CommaList
  @JsonDeserialize(converter = AccountDepartmentIdHandler.class)
  private String departmentId;

  /**
   * 账号生命周期
   */
  @CommaList
  private String accountLifeCycle;

  /**
   * 账号资源主键ID
   */
  @CommaList
  private String accountId;

  /**
   * 应用资源ID
   */
  @CommaList
  private String appId;

  /**
   * 账号内容(前后模糊查询，英文逗号隔开)
   */
  @LikeEscape
  private String accountValue;

  /**
   * 账号备注说明
   */
  private String accountComment;

  /**
   * 请求数据标签，多个以逗号分隔
   */
  @CommaList
  private String reqDataTagName;

  /**
   * 请求数据标签，多个以逗号分隔
   */
  @CommaList
  private String reqDataTagNameAnd;
  /**
   * 返回数据标签，多个以逗号分隔
   */
  @CommaList
  private String rspDataTagName;
  /**
   * 返回数据标签，多个以逗号分隔
   */
  @CommaList
  private String rspDataTagNameAnd;

  /**
   * 是否有效账号(0-否 1-是)
   */
  private Integer isValidLoginUser;

  @Valid
  @JsonUnwrapped
  private Pages<ResAccountVO> pages;

}
