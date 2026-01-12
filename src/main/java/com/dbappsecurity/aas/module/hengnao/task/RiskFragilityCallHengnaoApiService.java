package com.dbappsecurity.aas.module.hengnao.task;

import cn.hutool.core.text.CharSequenceUtil;
import com.dbappsecurity.aas.module.hengnao.entity.HengnaoDbConfig;
import com.dbappsecurity.aas.module.hengnao.service.HengnaoService;
import com.dbappsecurity.aas.module.log.streaming.event.AlarmLogEvent;
import com.dbappsecurity.aas.module.resources.entity.enums.EnableStatusEnum;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 脆弱性风险调用恒脑接口服务类
 *
 * @author zhen.li
 * @ClassName RiskFragilityCallHengnaoApiService.java
 * @createTime 2024/6/26 15:37:00
 */
@Slf4j
@Service
public class RiskFragilityCallHengnaoApiService {

  private final HengnaoService hengnaoService;
  private final CheckVulnerabilityHengnaoJob checkVulnerabilityHengnaoJob;
  private final RiskFragilityAiInterpretationHengnaoJob riskFragilityAiInterpretationHengnaoJob;

  public RiskFragilityCallHengnaoApiService(HengnaoService hengnaoService,
      CheckVulnerabilityHengnaoJob checkVulnerabilityHengnaoJob,
      RiskFragilityAiInterpretationHengnaoJob riskFragilityAiInterpretationHengnaoJob) {
    this.hengnaoService = hengnaoService;
    this.checkVulnerabilityHengnaoJob = checkVulnerabilityHengnaoJob;
    this.riskFragilityAiInterpretationHengnaoJob = riskFragilityAiInterpretationHengnaoJob;
  }

  /**
   * 获取恒脑系统配置
   */
  public HengnaoDbConfig getHengnaoDbConfig() {
    return this.hengnaoService.getHengnaoDbConfig();
  }

  /**
   * 执行恒脑系统接口调用
   *
   * @param apiId           API资源ID
   * @param riskFragilityId 脆弱性风险ID
   * @param alarmLogEvent   告警日志数据
   */
  public void executeRiskFragilityCallHengnaoApi(String apiId, String riskFragilityId, AlarmLogEvent alarmLogEvent) {
    // 首先判断脆弱性风险是否已执行过恒脑接口研判，如果已经执行过，则不再重复执行
    boolean judgedFlag = this.hengnaoService.checkRiskFragilityJudged(riskFragilityId);
    if (judgedFlag) {
      log.debug("该脆弱性风险已执行过恒脑接口研判，无需重复执行。riskFragilityId: {}", riskFragilityId);
      return;
    }
    // 获取恒脑系统配置
    HengnaoDbConfig hengnaoDbConfig = getHengnaoDbConfig();
    String intelligenceJudgePolicyName = hengnaoDbConfig.getIntelligenceJudgePolicyName();
    // 当对接恒脑智能体研判的风险策略名称为空或者风险策略集合不包含告警名称，走旧版的解读脆弱性接口，否则走智能体风险研判接口
    // 定义是否执行智能体风险研判接口字段
    boolean execIntelligenceApi = false;
    if (CharSequenceUtil.isNotBlank(intelligenceJudgePolicyName)) {
      List<String> policyNameList = CharSequenceUtil.split(intelligenceJudgePolicyName, ",");
      // 告警名称
      String alarmName = alarmLogEvent.getAlarmName();
      // 风险策略集合是否包含告警名称
      execIntelligenceApi = policyNameList.contains(alarmName);
    }
    // 如果是数据安全策略类型或者自定义策略，则执行智能体风险研判接口
    Integer customPolicy = this.hengnaoService.checkCustomPolicyFragility(alarmLogEvent.getPolicyId());
    // 如果返回为0，表示当前脆弱性风险策略已不存在，则该风险则不需要进行恒脑研判
    if (customPolicy == 0) {
      return;
    }
    if (execIntelligenceApi || customPolicy == 1) {
      this.riskFragilityAiInterpretationHengnaoJob.riskFragilityJudge(apiId, riskFragilityId, alarmLogEvent);
    } else if (EnableStatusEnum.ENABLE.getValue().equals(hengnaoDbConfig.getAttackRiskJudgeEnable())) {
      // 针对一些客户现场，攻击性风险不执行风险研判
      this.checkVulnerabilityHengnaoJob.checkVulnerability(apiId, riskFragilityId, alarmLogEvent);
    }
  }

}
