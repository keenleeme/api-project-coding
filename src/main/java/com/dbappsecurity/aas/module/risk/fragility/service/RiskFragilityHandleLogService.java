package com.dbappsecurity.aas.module.risk.fragility.service;

import com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragility;
import com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityHandleLog;
import com.dbappsecurity.aas.module.risk.fragility.mapper.RiskFragilityHandleLogMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * 脆弱性风险处理记录表 服务类
 *
 * @author zhen.li
 * @createTime 2022/12/08 14:07:00
 */
@Service
public class RiskFragilityHandleLogService extends ServiceImpl<RiskFragilityHandleLogMapper, RiskFragilityHandleLog> {

  /**
   * 保存脆弱性风险处理记录
   *
   * @param riskFragility 脆弱性风险信息
   * @author zhen.li
   * @date 2022/12/20 14:05
  */
  public void saveRiskFragilityHandleLog(RiskFragility riskFragility) {
    RiskFragilityHandleLog riskFragilityHandleLog = new RiskFragilityHandleLog();
    riskFragilityHandleLog.setRiskFragilityHandleStatus(riskFragility.getRiskFragilityCurrHandleStatus().getValue())
        .setRiskFragilityHandleComment(riskFragility.getRiskFragilityCurrHandleComment())
        .setHandleUserId(riskFragility.getRiskFragilityCurrHandleUserId())
        .setRiskFragilityHandleTime(riskFragility.getRiskFragilityCurrHandleTime())
        .setRiskFragilityId(Long.valueOf(riskFragility.getRiskFragilityId()));
    this.save(riskFragilityHandleLog);
  }

}
