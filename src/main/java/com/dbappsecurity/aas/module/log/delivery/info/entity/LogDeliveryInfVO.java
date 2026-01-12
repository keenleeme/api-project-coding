package com.dbappsecurity.aas.module.log.delivery.info.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 日志外送接口 返回给前端的视图对象
 *
 * @author stream.shen
 * @createTime 2022/05/26 20:13:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class LogDeliveryInfVO extends LogDeliveryInf {

}
