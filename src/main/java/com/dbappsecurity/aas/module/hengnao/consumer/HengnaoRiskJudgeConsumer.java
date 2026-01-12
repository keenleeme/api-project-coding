package com.dbappsecurity.aas.module.hengnao.consumer;

import cn.hutool.core.util.StrUtil;
import com.dbappsecurity.aas.module.hengnao.task.RiskFragilityCallHengnaoApiService;
import com.dbappsecurity.aas.module.log.streaming.LogConsumerOrderTag;
import com.dbappsecurity.aas.module.log.streaming.annotation.LogTopicType;
import com.dbappsecurity.aas.module.log.streaming.consumer.IAlarmLogConsumer;
import com.dbappsecurity.aas.module.log.streaming.event.AlarmLogEvent;
import com.dbappsecurity.aas.module.resources.entity.enums.EnableStatusEnum;
import com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragility;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.PolicyClassEnum;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.RiskFragilityHandleStatusEnum;
import com.dbappsecurity.aas.module.risk.fragility.mapper.RiskFragilityMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * 恒脑风险研判消费者类
 *
 * @author zhen.li
 * @ClassName HengnaoRiskJudgeConsumer.java
 * @createTime 2025/10/23 15:34:00
 */
@Slf4j
@Component
@LogTopicType({"log.alarm.enriched"})
@Order(LogConsumerOrderTag.HENGNAO_RISK_JUDGE)
public class HengnaoRiskJudgeConsumer implements IAlarmLogConsumer {

  private final RiskFragilityMapper riskFragilityMapper;
  private final RiskFragilityCallHengnaoApiService riskFragilityCallHengnaoApiService;

  public HengnaoRiskJudgeConsumer(RiskFragilityMapper riskFragilityMapper,
      RiskFragilityCallHengnaoApiService riskFragilityCallHengnaoApiService) {
    this.riskFragilityMapper = riskFragilityMapper;
    this.riskFragilityCallHengnaoApiService = riskFragilityCallHengnaoApiService;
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
      // 仅针对脆弱性风险进行解读，否在直接返回
      if (!PolicyClassEnum.FRAGILITY.equals(alarmLogEvent.getPolicyClass())) {
        return;
      }
      // API对接恒脑总开关，只有当开启时，才执行解读脆弱性任务
      String hengnaoEnable = this.riskFragilityCallHengnaoApiService.getHengnaoDbConfig().getHengnaoEnable();
      if (EnableStatusEnum.DISABLE.getValue().equals(hengnaoEnable)) {
        return;
      }
      // 获取API ID
      String apiId = alarmLogEvent.getApiId();
      // 获取脆弱性ID
      Long riskFragilityId = alarmLogEvent.getRiskId();
      // 如果API ID为空或者脆弱性ID为空，则不执行解读脆弱性任务
      if (StrUtil.isBlank(apiId) || riskFragilityId == null) {
        log.warn("API ID为空或者脆弱性ID为空，不执行解读脆弱性任务");
        return;
      }
      // 获取脆弱性风险
      RiskFragility riskFragility = this.riskFragilityMapper.selectById(riskFragilityId);
      if (riskFragility == null) {
        log.debug("脆弱性风险为空，不执行解读脆弱性任务");
        return;
      }
      // 执行解读脆弱性任务,已排除的风险不调用恒脑接口分析
      if (riskFragility.getRiskFragilityCurrHandleStatus().equals(RiskFragilityHandleStatusEnum.EXCLUDED)) {
        log.debug("脆弱性风险已排除，不执行解读脆弱性任务");
        return;
      }
      this.riskFragilityCallHengnaoApiService.executeRiskFragilityCallHengnaoApi(apiId, String.valueOf(riskFragilityId), alarmLogEvent);
    } catch (Exception e) {
      log.warn("脆弱性风险入库执行解读脆弱性任务异常", e);
    }
  }
}
