package com.dbappsecurity.aas.module.risk.behavior.service;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorIpPortRelation;
import com.dbappsecurity.aas.module.risk.behavior.mapper.RiskBehaviorIpPortRelationMapper;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 行为风险映射ip和port关联关系表 服务类
 *
 * @author zhen.li
 * @createTime 2023/12/26 17:24:00
 */
@Slf4j
@Service
public class RiskBehaviorIpPortRelationService extends ServiceImpl<RiskBehaviorIpPortRelationMapper, RiskBehaviorIpPortRelation> {

  public void saveRiskBehaviorIpPortRelation(Long riskBehaviorId, String appId, String dip, Integer dport) {
    try {
      // 判断行为风险映射ip和port关联关系是否已存在
      List<RiskBehaviorIpPortRelation> list = new LambdaQueryChainWrapper<>(this.baseMapper)
          .eq(RiskBehaviorIpPortRelation::getRiskBehaviorId, riskBehaviorId)
          .eq(RiskBehaviorIpPortRelation::getAppId, appId)
          .list();
      if (CollUtil.isNotEmpty(list) && log.isDebugEnabled()) {
        log.warn("行为风险映射ip和port关联关系已存在，行为风险ID：{}，应用ID：{}", riskBehaviorId, appId);
        return;
      }

      RiskBehaviorIpPortRelation riskBehaviorIpPortRelation = new RiskBehaviorIpPortRelation()
          .setRiskBehaviorId(riskBehaviorId)
          .setAppId(appId)
          .setAppIp(dip)
          .setAppPort(dport);
      this.save(riskBehaviorIpPortRelation);
    } catch (Exception e) {
      if (log.isDebugEnabled()) {
        log.warn("行为风险映射ip和port关联关系已存在，行为风险ID：{}，应用ID：{}", riskBehaviorId, appId);
      }
    }
  }

}
