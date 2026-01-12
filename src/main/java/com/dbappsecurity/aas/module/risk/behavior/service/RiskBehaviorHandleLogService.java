package com.dbappsecurity.aas.module.risk.behavior.service;


import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehavior;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorHandleLog;
import com.dbappsecurity.aas.module.risk.behavior.mapper.RiskBehaviorHandleLogMapper;
import org.springframework.stereotype.Service;


/**
 *
 * 行为风险处置记录表 服务类
 *
 *
 * @author stream.shen

 * @createTime 2022/12/22 13:11:00
 */
@Service
public class RiskBehaviorHandleLogService extends ServiceImpl<RiskBehaviorHandleLogMapper, RiskBehaviorHandleLog> {

    /**
     * 保存行为风险处理记录
     *
     * @param riskBehavior 行为风险信息
     * @return void
     * @throws
     * @author stream.shen
     * @date 2022/12/26 19:43
    */
    public void saveRiskBehaviorHandleLog(RiskBehavior riskBehavior){
      RiskBehaviorHandleLog riskBehaviorHandleLog = new RiskBehaviorHandleLog();
      riskBehaviorHandleLog
          .setRiskBehaviorId(riskBehavior.getRiskBehaviorId())
          .setRiskBehaviorHandleStatus(riskBehavior.getRiskBehaviorCurrHandleStatus())
          .setRiskBehaviorHandleComment(riskBehavior.getRiskBehaviorCurrHandleComment())
          .setRiskBehaviorHandleUserId(riskBehavior.getRiskBehaviorCurrHandleUserId())
          .setRiskBehaviorHandleTime(riskBehavior.getRiskBehaviorCurrHandleTime());
      this.save(riskBehaviorHandleLog);
    }

}
