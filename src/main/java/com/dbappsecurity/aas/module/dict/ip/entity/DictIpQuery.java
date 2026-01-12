package com.dbappsecurity.aas.module.dict.ip.entity;

import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.json.CommaStr2List;
import com.dbappsecurity.aas.common.json.LikeEscape;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import java.util.List;
import jakarta.validation.Valid;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 *
 * IP字典分页查询条件bean对象
 *
 * @author stream.shen

 * @createTime 2022/05/10 14:46:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ToString(callSuper = true)
public class DictIpQuery {

  /**
   * ip字典ID：精确查询，多个ID用逗号隔开
   */
  @CommaStr2List
  private List<Long> ipDictId;

  /**
   * ip字典名称：前后模糊查询
   */
  @LikeEscape
  private String ipDictName;

  /**
   * ip字典的注释说明：前后模糊查询
   */
  @LikeEscape
  private String ipDictComment;

  /**
   * ip字典组ID：精确查询，多个ID用逗号隔开
   */
  @CommaStr2List
  private List<Long> ipGroupId;

  /**
   * ip字典来源：精确查询，多个来源用逗号隔开
   */
  @CommaStr2List
  private List<String> ipDictSource;

  /**
   * IP字典状态：精确查询，多个状态用逗号隔开
   */
  @CommaStr2List
  private List<String> ipDictStatus;

  /**
   * IP字典指定地域名称
   */
  private String ipDictRegionName;

  @Valid
  @JsonUnwrapped
  private Pages pages;

}
