package com.dbappsecurity.aas.module.ailpha.delivery;

import com.dbappsecurity.aas.module.ailpha.config.AilphaDbConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @Classname :  AilphaAuditLogSender
 * @Description : 发生审计日志消息
 * @Date :2023/7/13 10:07
 * @Created by   : lion.li
 */
@Slf4j
@Component
public class AilphaAuditLogSender extends AilphaBaseSender{

  @Override
  public void init(AilphaDbConfig ailphaDbConfig) {
    log.info("Ailpha Audit kafka 初始化，地址：{}",ailphaDbConfig.getAilphaAuditKafkaAddress());
    super.topic = ailphaDbConfig.getAilphaAuditKafkaTopic();
    super.server = ailphaDbConfig.getAilphaAuditKafkaAddress();
    super.compressionType = ailphaDbConfig.getAilphaAuditKafkaCompressionType();
    super.connected = false;
  }
}
