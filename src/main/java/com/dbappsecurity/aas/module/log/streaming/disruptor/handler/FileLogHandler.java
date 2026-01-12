package com.dbappsecurity.aas.module.log.streaming.disruptor.handler;

import cn.hutool.core.collection.CollectionUtil;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.module.log.streaming.annotation.LogTopicType;
import com.dbappsecurity.aas.module.log.streaming.consumer.IFileLogConsumer;
import com.dbappsecurity.aas.module.log.streaming.event.FileLogEvent;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.stereotype.Component;

/**
 * 文件日志事件处理器
 *
 * @author spike.wang
 * @ClassName FileLogHandler.java
 * @createTime 2022/5/19 20:34:00
 */
@Slf4j
@Component
public class FileLogHandler extends AbstractLogHandler<FileLogEvent, IFileLogConsumer> {


  public FileLogHandler(
      @Autowired(required = false) List<IFileLogConsumer> fileLogConsumerList, AppConfig appConfig) {
    super(CollectionUtil.isEmpty(fileLogConsumerList) ? CollectionUtil.newArrayList()
        : fileLogConsumerList.stream()
            .filter(consumer -> {
              LogTopicType ann = AnnotationUtils.findAnnotation(consumer.getClass(), LogTopicType.class);
              return Arrays.asList(ann.value()).contains("log.file.raw");
            })
            .collect(Collectors.toList()), appConfig.getStreaming().getExecutionWarnTime());
  }


  @Override
  protected void acceptLog(IFileLogConsumer consumer, FileLogEvent logEvent) {
    consumer.acceptFileLog(logEvent);
  }
}
