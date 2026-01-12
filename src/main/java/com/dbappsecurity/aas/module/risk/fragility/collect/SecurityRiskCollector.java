package com.dbappsecurity.aas.module.risk.fragility.collect;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.dbappsecurity.aas.module.kafka.KafkaForwardService;
import com.dbappsecurity.aas.module.log.streaming.LogConsumerOrderTag;
import com.dbappsecurity.aas.module.log.streaming.annotation.LogTopicType;
import com.dbappsecurity.aas.module.log.streaming.consumer.IAlarmLogConsumer;
import com.dbappsecurity.aas.module.log.streaming.event.AlarmLogEvent;
import com.dbappsecurity.aas.module.log.streaming.event.AuditLogEvent;
import com.dbappsecurity.aas.module.log.streaming.event.LogTypeEnum;
import com.dbappsecurity.aas.module.resources.collect.api.ApiCollector;
import com.dbappsecurity.aas.module.resources.collect.app.AppCollector;
import com.dbappsecurity.aas.module.risk.behavior.RiskBehaviorCollectorV2;
import com.dbappsecurity.aas.module.risk.fragility.collect.v2.RiskFragilityCollectorV2;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.PolicyClassEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * 安全风险收集器
 *
 * @author zhen.li
 * @ClassName SecurityRiskCollector.java
 * @createTime 2022/12/19 11:43:00
 */
@Slf4j
@Component
@LogTopicType({"log.alarm.raw"})
@Order(LogConsumerOrderTag.SECURITY_RISK)
public class SecurityRiskCollector implements IAlarmLogConsumer {

  private final AppCollector appCollector;

  private final ApiCollector apiCollector;

  private final RiskFragilityCollectorV2 riskFragilityCollectorV2;

  private final RiskBehaviorCollectorV2 riskBehaviorCollectorV2;

  private final KafkaForwardService kafkaForwardService;

  public SecurityRiskCollector(AppCollector appCollector, ApiCollector apiCollector, RiskFragilityCollectorV2 riskFragilityCollectorV2,
      RiskBehaviorCollectorV2 riskBehaviorCollectorV2, KafkaForwardService kafkaForwardService) {
    this.appCollector = appCollector;
    this.apiCollector = apiCollector;
    this.riskFragilityCollectorV2 = riskFragilityCollectorV2;
    this.riskBehaviorCollectorV2 = riskBehaviorCollectorV2;
    this.kafkaForwardService = kafkaForwardService;
  }

  /**
   * 处理告警日志
   *
   * @param alarmLogEvent 告警日志
   *
   * @author spike.wang
   * @date 2022/5/26 15:59
   */
  @Override
  public void acceptAlarmLog(AlarmLogEvent alarmLogEvent) {
    try {
      // 获得审计日志实例
      AuditLogEvent auditLogEvent = new AuditLogEvent();
      BeanUtil.copyProperties(alarmLogEvent, auditLogEvent);
      // 初始化默认应用主类别和应用子类别
      auditLogEvent.setAppMainClass("应用类");
      auditLogEvent.setAppSubClass("WEB服务器");
      auditLogEvent.setLogType(LogTypeEnum.ALARM);
      auditLogEvent.setRspSuccess(1);

      String appId = appCollector.collectApp(alarmLogEvent);
      Long apiId = apiCollector.collectApi(auditLogEvent,appId);
      alarmLogEvent.setAppId(CharSequenceUtil.isNotBlank(appId)?Long.valueOf(appId):null);
      alarmLogEvent.setApiId(apiId == null? null: String.valueOf(apiId));

      // 判断告警日志类型是否为脆弱性风险
      if (PolicyClassEnum.FRAGILITY.equals(alarmLogEvent.getPolicyClass())) {
        // 脆弱性风险数据入库
        long startTime = System.currentTimeMillis();
        this.riskFragilityCollectorV2.collectRiskFragilityLog(alarmLogEvent);
        log.debug("本次脆弱性风险入库耗时：{}ms", System.currentTimeMillis() - startTime);
      }

      //行为风险数据入库，行为风险入库需要依赖accountId，因此要在账号提取后面，但是这里因为account提取通过审计日志，行为风险提取通过告警日志，因此保存accountId不可取，采用保存dip、dPort和accountName的方式
      this.riskBehaviorCollectorV2.collectRiskBehaviorLog(alarmLogEvent);
    } finally {
      // 风险入库完成后，转发到其他topic，进行后续的CK入库、外送以及告警通知等业务
      kafkaForwardService.forwardAlarmLogAsync(alarmLogEvent);
    }
  }

}
