package com.dbappsecurity.aas.module.policy.ipNat.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 *
 * ip nat 策略配置表 返回给前端的视图对象
 *
 * @author stream.shen

 * @createTime 2023/03/29 17:33:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class PolicyIpNatVO extends PolicyIpNat {

}
