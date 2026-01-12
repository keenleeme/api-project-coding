package com.dbappsecurity.aas.module.policy.ipNat.entity;

import lombok.Data;
import lombok.ToString;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;


/**
 *
 * ip nat 策略配置表 业务bean对象
 *
 * @author stream.shen

 * @createTime 2023/03/29 17:33:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class PolicyIpNatBO extends PolicyIpNat {

}
