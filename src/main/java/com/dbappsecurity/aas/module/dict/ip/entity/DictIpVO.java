package com.dbappsecurity.aas.module.dict.ip.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 *
 * IP字典 返回给前端的视图对象
 *
 * @author stream.shen

 * @createTime 2022/05/10 14:46:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ToString(callSuper = true)
public class DictIpVO extends DictIp {

  /**
   * IP字典组ID，多个ID用逗号隔开
   */
  private String ipGroupId;

  /**
   * IP字典组名称，多个名称用逗号隔开（展示用）
   */
  private String ipGroupName;

}
