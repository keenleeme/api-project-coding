package com.dbappsecurity.aas.module.dict.person.entity;

import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.json.CommaList;
import com.dbappsecurity.aas.common.json.LikeEscape;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import java.util.List;
import jakarta.validation.Valid;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 *
 * 人员信息字典分页查询条件bean对象
 *
 * @author stream.shen

 * @createTime 2022/05/12 09:40:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ToString(callSuper = true)
public class DictPersonQuery {

  /**
   * 人员ID：精确查询，多个ID用逗号隔开
   */
  @CommaList
  private String personId;

  /**
   *人员姓名：前后模糊查询
   */
  @LikeEscape
  private String personName;

  /**
   * 人员业务系统账号：前后模糊查询
   */
  @LikeEscape
  private String personAccount;

  /**
   * 人员常用IP：前后模糊查询
   */
  @LikeEscape
  private String personIp;

  /**
   * 人员注释说明：前后模糊查询
   */
  @LikeEscape
  private String personComment;

  /**
   * 部门组织ID：精确查询，多个ID用逗号隔开
   */
  private String departmentId;

  @Valid
  @JsonUnwrapped
  private Pages pages;

  /**
   * 人员ID，用于持久层业务查询
   */
  @JsonIgnore
  private List<String> personIdList;

}
