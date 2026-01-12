package com.dbappsecurity.aas.module.sensitive.shield.entity;

import lombok.Data;
import lombok.ToString;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;


/**
 *
 * 敏感数据掩码表 业务bean对象
 *
 * @author stream.shen

 * @createTime 2024/10/10 15:54:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class SensitiveShieldBO extends SensitiveShield {

}
