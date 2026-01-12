package com.dbappsecurity.aas.module.log.delivery.main.filter;

import com.dbappsecurity.aas.module.log.delivery.main.config.LogDeliveryFilterDetail;
import com.dbappsecurity.aas.module.log.streaming.event.AbstractLogEvent;

/**
 * 日志外送过滤因子接口
 *
 * @author stream.shen
 * @ClassName ILogDeliveryFilterFactor.java
 * @createTime 2025/8/20 16:19:00
 */
public interface ILogDeliveryFilterFactor {

  Boolean match(AbstractLogEvent abstractLogEvent, LogDeliveryFilterDetail logDeliveryFilterDetail);

}
