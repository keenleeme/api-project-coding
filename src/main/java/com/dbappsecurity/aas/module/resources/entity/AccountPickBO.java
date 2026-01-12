package com.dbappsecurity.aas.module.resources.entity;

import com.dbappsecurity.aas.common.IUserAuthAssetQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 账号提取配置 新增业务Bean对象
 *
 * @author zhen.li
 * @ClassName AccountPickBO.java
 * @createTime 2022/8/26 15:37:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class AccountPickBO extends AccountPick implements IUserAuthAssetQuery {
}
