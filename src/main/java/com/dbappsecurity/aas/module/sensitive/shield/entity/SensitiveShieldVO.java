package com.dbappsecurity.aas.module.sensitive.shield.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 *
 * 敏感数据掩码表 返回给前端的视图对象
 *
 * @author stream.shen

 * @createTime 2024/10/10 15:54:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class SensitiveShieldVO extends SensitiveShield {

}
