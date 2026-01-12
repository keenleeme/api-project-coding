package com.dbappsecurity.aas.module.resources.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 账号提取配置 更新业务Bean对象
 *
 * @author zhen.li
 * @createTime 2022/08/25 15:45:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class AccountPickUpdateVO extends AccountPickUpdateBO {

}
