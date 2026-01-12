package com.dbappsecurity.aas.module.risk.behavior;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.dbappsecurity.aas.module.audit.log.entity.AuditLog;
import com.dbappsecurity.aas.module.audit.log.entity.enums.YesNoEnum;
import com.dbappsecurity.aas.module.audit.log.service.LogAuditService;
import com.dbappsecurity.aas.module.log.streaming.event.AlarmLogEvent;
import com.dbappsecurity.aas.module.log.streaming.event.AuditLogEvent;
import com.dbappsecurity.aas.module.resources.collect.ApiPathSegmentUtils;
import com.dbappsecurity.aas.module.resources.collect.account.AccountCollectorV2;
import com.dbappsecurity.aas.module.resources.entity.ResApi;
import com.dbappsecurity.aas.module.resources.mapper.ResApiMapper;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehavior;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorRecord;
import com.dbappsecurity.aas.module.risk.behavior.entity.enums.RiskBehaviorBodyClassEnum;
import com.dbappsecurity.aas.module.risk.behavior.entity.enums.RiskBehaviorHandleStatusEnum;
import com.dbappsecurity.aas.module.risk.behavior.service.RiskBehaviorHandleLogService;
import com.dbappsecurity.aas.module.risk.behavior.service.RiskBehaviorIpPortRelationService;
import com.dbappsecurity.aas.module.risk.behavior.service.RiskBehaviorResApiRelationService;
import com.dbappsecurity.aas.module.risk.behavior.service.RiskBehaviorService;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.PolicyClassEnum;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.RiskPolicyLevelEnum;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 行为风险收集器
 *
 * @author stream.shen
 * @ClassName RiskBehaviorCollectorV2.java
 * @createTime 2023/7/4 14:54:00
 */
@Slf4j
@Component
public class RiskBehaviorCollectorV2 {

  /**
   * 行为风险最大时间跨度（界面配置最大24小时，这里留2小时余量）
   */
  private static final Duration RISK_BEHAVIOR_MAX_DURATION = Duration.ofHours(26L);

  private final RiskBehaviorService riskBehaviorService;

  private final RiskBehaviorHandleLogService riskBehaviorHandleLogService;

  private final RiskBehaviorHolder riskBehaviorHolder;

  private final AccountCollectorV2 accountCollector;

  private final RiskBehaviorIpPortRelationService riskBehaviorIpPortRelationService;

  private final LogAuditService logAuditService;

  private final RiskBehaviorResApiRelationService riskBehaviorResApiRelationService;

  private final ResApiMapper resApiMapper;

  public RiskBehaviorCollectorV2(RiskBehaviorService riskBehaviorService,
      RiskBehaviorHandleLogService riskBehaviorHandleLogService, RiskBehaviorHolder riskBehaviorHolder,
      AccountCollectorV2 accountCollectorV2, RiskBehaviorIpPortRelationService riskBehaviorIpPortRelationService,
      LogAuditService logAuditService, RiskBehaviorResApiRelationService riskBehaviorResApiRelationService,
      ResApiMapper resApiMapper) {
    this.riskBehaviorService = riskBehaviorService;
    this.riskBehaviorHandleLogService = riskBehaviorHandleLogService;
    this.riskBehaviorHolder = riskBehaviorHolder;
    this.accountCollector = accountCollectorV2;
    this.riskBehaviorIpPortRelationService = riskBehaviorIpPortRelationService;
    this.logAuditService = logAuditService;
    this.riskBehaviorResApiRelationService = riskBehaviorResApiRelationService;
    this.resApiMapper = resApiMapper;
  }

  public void collectRiskBehaviorLog(AlarmLogEvent alarmLogEvent) {

    if (!PolicyClassEnum.BEHAVIOR.equals(alarmLogEvent.getPolicyClass())) {
      log.debug("当前告警触发策略类型-{} 不是行为风险策略，不会执行行为风险告警数据入库", alarmLogEvent.getPolicyClass());
      return;
    }

    if (CharSequenceUtil.isBlank(alarmLogEvent.getPolicyId())) {
      log.error("行为风险入库异常，policyId 为空，忽略当前告警事件提取行为风险数据");
      return;
    }

    if (ObjectUtil.isNull(alarmLogEvent.getRiskBehaviorBodyClass())) {
      log.error("riskBehaviorBodyClass为null，忽略当前告警事件提取行为风险数据");
      return;
    }

    JSONObject bodyInfo = this.generateBodyInfo(alarmLogEvent);
    if (ObjectUtil.isNull(bodyInfo)) {
      log.error("行为风险入库异常，从alarmEventLog中渲染行为风险主体信息异常，忽略当前告警事件提取行为风险数据");
      return;
    } else {
      alarmLogEvent.setRiskBehaviorBodyInfo(bodyInfo);
      alarmLogEvent.setRiskBehaviorBodyInfoStr(bodyInfo.toJSONString());
    }

    //行为风险主体类别为账号的告警日志先执行账号入库
    if(RiskBehaviorBodyClassEnum.ACCOUNT.equals(alarmLogEvent.getRiskBehaviorBodyClass())){
      alarmLogEvent.setRspSuccess(1);
      alarmLogEvent.setIsValidLoginUser(1);
      AuditLogEvent auditLogEvent = new AuditLogEvent();
      BeanUtil.copyProperties(alarmLogEvent,auditLogEvent);
      //当前改造之后暂不需要账号自动提取配置收集，可以先不传入API ID
      accountCollector.collectAccount(auditLogEvent,alarmLogEvent.getAppId().toString());
      alarmLogEvent.setAccountId(auditLogEvent.getAccountId());
    }

    Long riskBehaviorId;
    try {
      riskBehaviorId = this.getOrBuildRiskBehaviorCache(alarmLogEvent);
      alarmLogEvent.setRiskId(riskBehaviorId);
    } catch (Exception e) {
      log.warn("行为风险入库异常", e);
      return;
    }

    this.riskBehaviorIpPortRelationService.saveRiskBehaviorIpPortRelation(riskBehaviorId, String.valueOf(alarmLogEvent.getAppId()),
            alarmLogEvent.getDip(), alarmLogEvent.getDport());
    this.riskBehaviorResApiRelationService.handleRiskBehaviorResApiRelation(String.valueOf(riskBehaviorId), alarmLogEvent.getApiId(),
            alarmLogEvent.getPolicyId(), alarmLogEvent.getAuditIdAll());
  }

  /**
   * 根据告警日志信息，获取对应的行为风险或创建行为风险
   *
   * @param alarmLogEvent 告警日志信息
   *
   * @return com.dbappsecurity.aas.module.risk.behavior.RiskBehaviorCache
   *
   * @author stream.shen
   * @date 2023/7/5 19:25
   */
  private Long getOrBuildRiskBehaviorCache(AlarmLogEvent alarmLogEvent) {
    this.riskBehaviorHolder.acquireReadLock();
    Long riskBehavioId;
    RiskBehaviorRecord riskBehaviorRecord = new RiskBehaviorRecord(alarmLogEvent.getRiskBehaviorBodyInfoStr(),alarmLogEvent.getPolicyId());
    try {
      riskBehavioId = riskBehaviorHolder.get(riskBehaviorRecord);
    } finally {
      this.riskBehaviorHolder.releaseReadLock();
    }

    if (riskBehavioId == null) {
      this.riskBehaviorHolder.acquireWriteLock();
      try {
        riskBehavioId = this.riskBehaviorHolder.get(riskBehaviorRecord);
        if (riskBehavioId == null) {
          this.buildRiskBehaviorByLog(alarmLogEvent);
          riskBehavioId = this.riskBehaviorHolder.get(riskBehaviorRecord);
        }
      } finally {
        this.riskBehaviorHolder.releaseWriteLock();
      }
    }

    return riskBehavioId;
  }

  private Long buildRiskBehaviorByLog(AlarmLogEvent alarmLogEvent) {
    JSONObject jsonObject = alarmLogEvent.getRiskBehaviorBodyInfo();
    if(RiskBehaviorBodyClassEnum.API.equals(alarmLogEvent.getRiskBehaviorBodyClass())){
      jsonObject.put("apiMethod",alarmLogEvent.getHttpMethod());
      ResApi resApi = this.resApiMapper.selectById(alarmLogEvent.getApiId());
      if(resApi != null){
        jsonObject.put("apiPath",resApi.getApiPath());
      }else {
        jsonObject.put("apiPath",ApiPathSegmentUtils.rebuildPathFromSegments(alarmLogEvent.getApiPathSegments()));
      }
    }

    RiskBehavior riskBehavior = new RiskBehavior();
    riskBehavior.setRiskBehaviorBodyInfo(jsonObject.toString())
        .setPolicyBehaviorId(alarmLogEvent.getPolicyId())
        .setAlarmId(String.valueOf(alarmLogEvent.getAlarmId()))
        .setPolicyBehaviorName(alarmLogEvent.getAlarmName())
        .setPolicyBehaviorLevel(RiskPolicyLevelEnum.valueOf(alarmLogEvent.getAlarmLevel()))
        .setRiskBehaviorBodyClass(alarmLogEvent.getRiskBehaviorBodyClass())
        .setRiskBehaviorCurrHandleStatus(RiskBehaviorHandleStatusEnum.UNHANDLED)
        .setRiskBehaviorCurrHandleComment("首次发现该行为风险")
        .setRiskBehaviorCurrHandleUserId("admin")
        .setIsNoMoreAlarm(YesNoEnum.NO)
        .setRiskBehaviorCurrHandleTime(LocalDateTime.now())
        .setDiscoverTime(alarmLogEvent.getLogLocalTime())
        .setLastActiveTime(alarmLogEvent.getLogLocalTime())
        .setRiskBehaviorHitNum(0L)
        .setRiskBehaviorDataTagNum(0L)
        .setRiskBehaviorSipRegionName(alarmLogEvent.getSipRegionName());
    this.riskBehaviorService.save(riskBehavior);
    this.riskBehaviorHandleLogService.saveRiskBehaviorHandleLog(riskBehavior);
    return Long.parseLong(riskBehavior.getRiskBehaviorId());
  }

  /**
   * 根据告警日志生成主体信息
   *
   * @param alarmLogEvent 告警日志事件信息
   *
   * @return com.alibaba.fastjson.JSONObject
   *
   * @author stream.shen
   * @date 2023/7/5 19:24
   */
  public JSONObject generateBodyInfo(AlarmLogEvent alarmLogEvent) {
    JSONObject bodyInfo = new JSONObject();
    if (RiskBehaviorBodyClassEnum.IP.equals(alarmLogEvent.getRiskBehaviorBodyClass())
        || RiskBehaviorBodyClassEnum.IP_API.equals(alarmLogEvent.getRiskBehaviorBodyClass())) {
      if (CharSequenceUtil.isBlank(alarmLogEvent.getSip())) {
        log.error("sip为空,忽略当前告警事件提取行为风险数据");
        return null;
      }
      bodyInfo.put("ip", alarmLogEvent.getSip());
      alarmLogEvent.setRiskBehaviorBodyClass(RiskBehaviorBodyClassEnum.IP);
    } else if (RiskBehaviorBodyClassEnum.ACCOUNT.equals(alarmLogEvent.getRiskBehaviorBodyClass())
        || RiskBehaviorBodyClassEnum.ACCOUNT_API.equals(alarmLogEvent.getRiskBehaviorBodyClass())) {
      if (!CharSequenceUtil.isAllNotBlank(alarmLogEvent.getDip(), String.valueOf(alarmLogEvent.getDport()),
          alarmLogEvent.getLoginUser())) {
        log.error("行为风险入库异常，dip-{}、dPort-{} 或 loginUser-{} 为空，忽略当前告警事件提取行为风险数据", alarmLogEvent.getDip(),
            alarmLogEvent.getDport(), alarmLogEvent.getLoginUser());
        return null;
      }
      bodyInfo.put("dip", alarmLogEvent.getDip());
      bodyInfo.put("dport", alarmLogEvent.getDport());
      bodyInfo.put("accountName", alarmLogEvent.getLoginUser());
      alarmLogEvent.setRiskBehaviorBodyClass(RiskBehaviorBodyClassEnum.ACCOUNT);
    } else if(RiskBehaviorBodyClassEnum.API.equals(alarmLogEvent.getRiskBehaviorBodyClass())){
      bodyInfo.put("apiId",alarmLogEvent.getApiId());
    } else {
      if (MapUtil.isEmpty(alarmLogEvent.getDataTagHitDetailsMd5())) {
        log.error("行为风险入库异常，dataTagHitDetails-{} 为空，忽略当前告警事件提取行为风险数据", alarmLogEvent.getDataTagHitDetailsMd5());
        return null;
      }
      bodyInfo.put("dataTagNameList",
          CollectionUtil.join(alarmLogEvent.getDataTagHitDetailsMd5().keySet(), StringPool.COMMA));
    }
    return bodyInfo;
  }

}
