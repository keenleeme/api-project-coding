package com.dbappsecurity.aas.module.policy.apiDivision.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 *
 * API划分策略表 返回给前端的视图对象
 *
 * @author stream.shen

 * @createTime 2022/12/20 14:18:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class PolicyApiDivisionVO extends PolicyApiDivision {

}
