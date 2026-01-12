package com.dbappsecurity.aas.module.system.alarm.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateTime;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.dbappsecurity.aas.module.system.alarm.entity.SystemAlarm;
import com.dbappsecurity.aas.module.system.alarm.entity.SystemAlarmConfig;
import com.dbappsecurity.aas.module.system.alarm.entity.SystemAlarmDto;
import com.dbappsecurity.aas.module.system.config.service.SystemConfigService;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.math.NumberUtils;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/**
 * 系统告警接收入库服务
 *
 * @author spike.wang
 * @ClassName SystemAlarmCollectorService.java
 * @createTime 2022/6/1 17:05:00
 */
@Slf4j
@Service
public class SystemAlarmCollectorService {

  public static final String SYSTEM_ALARM_TOPIC = "log.system.alarm";

  private final SystemAlarmService systemAlarmService;

  private final SystemConfigService systemConfigService;

  public SystemAlarmCollectorService(
      SystemAlarmService systemAlarmService,
      SystemConfigService systemConfigService) {
    this.systemAlarmService = systemAlarmService;
    this.systemConfigService = systemConfigService;
  }

  /**
   * 系统告警日志入库
   *
   * @param recordList     监听到的系统告警列表
   * @param acknowledgment kafka消费者Ack，用于提交消费偏移
   */
  @KafkaListener(topics = SYSTEM_ALARM_TOPIC, properties = {
      ConsumerConfig.GROUP_INSTANCE_ID_CONFIG + "=" + SYSTEM_ALARM_TOPIC})
  public void listenSystemAlarms(List<ConsumerRecord<byte[], String>> recordList, Acknowledgment acknowledgment) {
    if (CollUtil.isEmpty(recordList)) {
      return;
    }
    acknowledgment.acknowledge();

    for (ConsumerRecord<byte[], String> record : recordList) {
      saveSystemAlarm(record.value());
    }

  }

  /**
   * 保存系统告警到数据库
   *
   * @param alarmJson 系统告警Json格式数据
   *
   * @return void
   *
   * @author stream.shen
   * @date 2022/6/2 11:19
   */
  private void saveSystemAlarm(String alarmJson) {
    SystemAlarm systemAlarm;
    try {
      SystemAlarmDto systemAlarmDto = JSON.parseObject(alarmJson, SystemAlarmDto.class);
      systemAlarm = systemAlarmDto.toSystemAlarm();
    } catch (Exception e) {
      //这里打info级别的日志，以免产生新的告警
      log.info("系统告警收到不合法的告警消息，无法入库，已忽略此消息。原始消息为：" + alarmJson, e);
      return;
    }

    try {
      //系统告警入库
      systemAlarmService.save(systemAlarm);
    } catch (Exception e) {
      //这里打info级别的日志，以免产生新的告警
      log.info("系统告警入库失败，已丢失消息。原始信息：" + alarmJson + "。异常为：", e);
    }
  }

  /**
   * 系统告警日志定时清理
   *
   * @return void
   *
   * @author stream.shen
   * @date 2022/6/8 16:17
   */
  @Scheduled(cron = "0 0 0 * * ?")
  public void cleanOldData() {
    SystemAlarmConfig config = systemConfigService.getConfigBean(SystemAlarmConfig.class);
    String saveDays = config.getSystemAlarmSaveDays();
    int saveDaysInt = NumberUtils.toInt(saveDays, 180);
    QueryWrapper<SystemAlarm> queryWrapper = new QueryWrapper<>();
    DateTime beforeTime = DateTime.now().offset(DateField.DAY_OF_MONTH, -saveDaysInt);
    log.info("beforeTime:{}",beforeTime);
    queryWrapper.lt(SystemAlarm.SYSTEM_ALARM_TIME, beforeTime);
    try {
      int rows = systemAlarmService.getBaseMapper().delete(queryWrapper);
      if (rows > 0) {
        log.info("系统告警已清理{}条", rows);
      }
    } catch (Exception e) {
      log.warn("系统告警清理失败，已自动忽略", e);
    }
  }

}
