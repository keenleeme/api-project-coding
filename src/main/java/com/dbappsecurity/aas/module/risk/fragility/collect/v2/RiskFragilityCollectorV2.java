package com.dbappsecurity.aas.module.risk.fragility.collect.v2;

import cn.hutool.core.text.CharSequenceUtil;
import com.dbappsecurity.aas.module.log.streaming.event.AlarmLogEvent;
import com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragility;
import com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityRecord;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.PolicyClassEnum;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.RiskFragilityHandleStatusEnum;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.RiskPolicyLevelEnum;
import com.dbappsecurity.aas.module.risk.fragility.service.RiskFragilityHandleLogService;
import com.dbappsecurity.aas.module.risk.fragility.service.RiskFragilityService;
import java.time.LocalDateTime;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 脆弱性风险收集器
 *
 * @author zhen.li
 * @ClassName RiskFragilityCollector.java
 * @createTime 2022/12/19 11:32:00
 */
@Slf4j
@Component
public class RiskFragilityCollectorV2 {


  private final RiskFragilityService riskFragilityService;

  private final RiskFragilityHandleLogService riskFragilityHandleLogService;

  private final RiskFragilityHolder riskFragilityHolder;

  public RiskFragilityCollectorV2(RiskFragilityService riskFragilityService, RiskFragilityHandleLogService riskFragilityHandleLogService,
      RiskFragilityHolder riskFragilityHolder) {
    this.riskFragilityService = riskFragilityService;
    this.riskFragilityHandleLogService = riskFragilityHandleLogService;
    this.riskFragilityHolder = riskFragilityHolder;
  }

  public void collectRiskFragilityLog(AlarmLogEvent alarmLogEvent) {
    // 脆弱性风险数据入库要依赖于应用资源和API资源，所以要先获取应用资源ID和API资源ID信息
    if (CharSequenceUtil.equalsIgnoreCase("http", alarmLogEvent.getProtoApp()) ||
        CharSequenceUtil.equalsIgnoreCase("websocket", alarmLogEvent.getProtoApp()) ||
        CharSequenceUtil.equalsIgnoreCase("http2/grpc", alarmLogEvent.getProtoApp())||
        CharSequenceUtil.equalsIgnoreCase("http2", alarmLogEvent.getProtoApp())) {
      this.collectRiskFragility(alarmLogEvent);
    }
  }

  public void collectRiskFragility(AlarmLogEvent alarmLogEvent) {

    if(alarmLogEvent.getAppId() ==null){
      log.warn("appId 为空，忽略当前审计事件提取脆弱性风险");
      return;
    }

    if (CharSequenceUtil.isEmpty(alarmLogEvent.getApiId())) {
      log.warn("apiId 为空，忽略当前审计事件提取脆弱性风险");
      return;
    }

    // 应用资源和API资源都不能为空
    // 判断必要值是否全部存在
    if (CharSequenceUtil.isEmpty(alarmLogEvent.getPolicyId())) {
      log.warn("policyId 为空，忽略当前审计事件提取脆弱性风险");
      return;
    }
    // 风险策略类型：脆弱性风险策略fragility 行为风险策略behavior
    PolicyClassEnum policyClass = alarmLogEvent.getPolicyClass();
    // 判断是否是脆弱性风险策略类型
    if (!PolicyClassEnum.FRAGILITY.equals(policyClass)) {
      log.debug("当前告警触发策略类型-{} 不是脆弱性风险策略，不会执行脆弱性风险告警数据入库", policyClass);
      return;
    }

    Long riskFragilityId;
    try {
      riskFragilityId = this.getOrBuildRiskFragilityCache(alarmLogEvent);
      alarmLogEvent.setRiskId(riskFragilityId);
    } catch (Exception e) {
      log.warn("脆弱性风险入库异常：", e);
    }
  }

  private Long getOrBuildRiskFragilityCache(AlarmLogEvent alarmLogEvent) {
    Long riskFragilityId;

    this.riskFragilityHolder.acquireReadLock();
    RiskFragilityRecord riskFragilityRecord = new RiskFragilityRecord(alarmLogEvent.getApiId(), alarmLogEvent.getPolicyId());
    try {
      riskFragilityId = riskFragilityHolder.get(riskFragilityRecord);
    } finally {
      this.riskFragilityHolder.releaseReadLock();
    }

    if (riskFragilityId == null) {
      this.riskFragilityHolder.acquireWriteLock();
      try {
        riskFragilityId = riskFragilityHolder.get(riskFragilityRecord);
        if (riskFragilityId == null) {
          this.buildRiskFragilityByLog(alarmLogEvent);
          riskFragilityId = riskFragilityHolder.get(riskFragilityRecord);
        }
      } finally {
        this.riskFragilityHolder.releaseWriteLock();
      }
    }

    return riskFragilityId;
  }

  private RiskFragilityCache buildRiskFragilityByLog(AlarmLogEvent alarmLogEvent) {
    RiskFragility riskFragility = new RiskFragility();
    // 第一次入库时，脆弱性风险处理信息 默认为 unhandled 未处理 首次发现该资产脆弱性 admin now()
    // 增加冗余字段：把告警日志中的告警名称和告警等级存入脆弱性风险
    riskFragility.setAppId(alarmLogEvent.getAppId().toString())
        .setApiId(alarmLogEvent.getApiId())
        .setAlarmId(alarmLogEvent.getAlarmId().toString())
        .setPolicyFragilityId(alarmLogEvent.getPolicyId())
        .setPolicyFragilityName(alarmLogEvent.getAlarmName())
        .setPolicyFragilityLevel(RiskPolicyLevelEnum.valueOf(alarmLogEvent.getAlarmLevel()))
        .setDiscoverTime(alarmLogEvent.getLogLocalTime())
        .setLastActiveTime(alarmLogEvent.getLogLocalTime())
        .setRiskFragilityCurrHandleStatus(RiskFragilityHandleStatusEnum.UNHANDLED)
        .setRiskFragilityCurrHandleComment("首次发现该资产脆弱性")
        .setRiskFragilityCurrHandleUserId("admin")
        .setRiskFragilityCurrHandleTime(LocalDateTime.now())
        .setRiskFragilityRspSuccess(alarmLogEvent.getRspSuccess());
    this.riskFragilityService.save(riskFragility);
    // 脆弱性风险首次入库，记录一条处理记录
    this.riskFragilityHandleLogService.saveRiskFragilityHandleLog(riskFragility);

    return new RiskFragilityCache(riskFragility);
  }

}
