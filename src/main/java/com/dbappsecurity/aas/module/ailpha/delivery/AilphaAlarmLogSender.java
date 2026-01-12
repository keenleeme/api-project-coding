package com.dbappsecurity.aas.module.ailpha.delivery;

import com.dbappsecurity.aas.module.ailpha.config.AilphaDbConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;


/**
 * @Classname :  AilphaAlarmLogSender
 * @Description : 发生告警日志
 * @Date :2023/7/13 10:07
 * @Created by   : lion.li
 */
@Slf4j
@Component
public class AilphaAlarmLogSender extends AilphaBaseSender{
  @Override
  public void init(AilphaDbConfig ailphaDbConfig) {
    log.info("Ailpha Alarm kafka 初始化，地址：{}",ailphaDbConfig.getAilphaAlarmKafkaAddress());
    super.topic = ailphaDbConfig.getAilphaAlarmKafkaTopic();
    super.server = ailphaDbConfig.getAilphaAlarmKafkaAddress();
    super.compressionType = ailphaDbConfig.getAilphaAlarmKafkaCompressionType();
    super.connected = false;
  }
}
