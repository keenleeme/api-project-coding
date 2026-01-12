package com.dbappsecurity.aas.module.dict.ip.entity;

import com.dbappsecurity.aas.common.json.CommaList;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.Accessors;


/**
 *
 * IP字典 业务bean对象
 *
 * @author stream.shen

 * @createTime 2022/05/10 14:46:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class DictIpBO extends DictIp {

  /**
   * IP字典组ID，多个ID用逗号隔开
   */
  @CommaList
  private String policyGroupId;

}
