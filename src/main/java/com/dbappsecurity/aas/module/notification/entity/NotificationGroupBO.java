package com.dbappsecurity.aas.module.notification.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.Accessors;


/**
 *
 *  通知分组配置 业务bean对象
 *
 * @author stream.shen

 * @createTime 2022/12/19 11:19:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class NotificationGroupBO extends NotificationGroup {

}
