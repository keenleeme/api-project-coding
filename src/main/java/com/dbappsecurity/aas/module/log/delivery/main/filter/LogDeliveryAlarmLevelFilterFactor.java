package com.dbappsecurity.aas.module.log.delivery.main.filter;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONObject;
import com.dbappsecurity.aas.module.log.delivery.main.config.LogDeliveryFilterDetail;
import com.dbappsecurity.aas.module.log.streaming.event.AbstractLogEvent;
import com.dbappsecurity.aas.module.log.streaming.event.AlarmLogEvent;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 日志外送数据过滤因子-告警等级
 *
 * @author stream.shen
 * @ClassName LogDeliveryProtoAppFactor.java
 * @createTime 2025/8/20 16:22:00
 */
@Slf4j
@Component
public class LogDeliveryAlarmLevelFilterFactor implements ILogDeliveryFilterFactor {

  @Override
  public Boolean match(AbstractLogEvent abstractLogEvent, LogDeliveryFilterDetail logDeliveryFilterDetail) {
    if(!(abstractLogEvent instanceof AlarmLogEvent)){
      log.warn("日志外送数据过滤因子-告警等级-入参类型不是AlarmLogEvent无法进行告警等级过滤，"
          + "可能是代码编写异常，将告警日志过滤因子于过滤审计日志，返回true，使当过滤因子无效");
      return true;
    }
    Integer alarmLevel = ((AlarmLogEvent) abstractLogEvent).getAlarmLevel();
    List<Integer> alarmLevels = logDeliveryFilterDetail.getAlarmLevel();
    if(CollectionUtil.isEmpty(alarmLevels)){
      log.warn("日志外送数据过滤因子-告警等级-告警外送过滤告警等级配置异常，返回true，{}", JSONObject.toJSONString(logDeliveryFilterDetail));
      return true;
    }
    return CollectionUtil.contains(alarmLevels,alarmLevel);
  }
}
