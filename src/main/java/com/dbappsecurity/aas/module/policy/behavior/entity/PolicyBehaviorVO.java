package com.dbappsecurity.aas.module.policy.behavior.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 *
 * 行为风险策略表 返回给前端的视图对象
 *
 * @author stream.shen

 * @createTime 2022/12/21 17:11:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class PolicyBehaviorVO extends PolicyBehavior {

}
