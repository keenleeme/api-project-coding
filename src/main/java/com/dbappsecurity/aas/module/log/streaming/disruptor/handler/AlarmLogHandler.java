package com.dbappsecurity.aas.module.log.streaming.disruptor.handler;

import cn.hutool.core.collection.CollectionUtil;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.module.log.streaming.annotation.LogTopicType;
import com.dbappsecurity.aas.module.log.streaming.consumer.IAlarmLogConsumer;
import com.dbappsecurity.aas.module.log.streaming.event.AlarmLogEvent;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.stereotype.Component;

/**
 * 告警日志事件处理器
 *
 * @author spike.wang
 * @ClassName AlarmLogHandler.java
 * @createTime 2022/5/19 20:34:00
 */
@Slf4j
@Component
public class AlarmLogHandler extends AbstractLogHandler<AlarmLogEvent, IAlarmLogConsumer> {


  public AlarmLogHandler(
      @Autowired(required = false) List<IAlarmLogConsumer> alarmLogConsumerList, AppConfig appConfig) {
    super(CollectionUtil.isEmpty(alarmLogConsumerList) ? CollectionUtil.newArrayList()
        : alarmLogConsumerList.stream()
            .filter(consumer -> {
              LogTopicType ann = AnnotationUtils.findAnnotation(consumer.getClass(), LogTopicType.class);
              return Arrays.asList(ann.value()).contains("log.alarm.raw");
            })
            .collect(Collectors.toList()), appConfig.getStreaming().getExecutionWarnTime());
  }


  @Override
  protected void acceptLog(IAlarmLogConsumer consumer, AlarmLogEvent logEvent) {
    consumer.acceptAlarmLog(logEvent);
  }
}
