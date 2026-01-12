package com.dbappsecurity.aas.module.risk.behavior;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.dbappsecurity.aas.module.audit.log.entity.AuditLogRiskBehaviorApiInfo;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditQuery;
import com.dbappsecurity.aas.module.audit.log.mapper.LogAuditMapper;
import com.dbappsecurity.aas.module.resources.collect.api.ApiMatchService;
import com.dbappsecurity.aas.module.risk.behavior.service.RiskBehaviorResApiRelationService;
import com.lmax.disruptor.EventHandler;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;

/**
 * 维护行为风险与API资源的关联关系处理类
 *
 * @author zhen.li
 * @ClassName RiskBehaviorRelateResApiHandler.java
 * @createTime 2024/10/24 11:15:00
 */
@Slf4j
public class RiskBehaviorRelateResApiHandler implements EventHandler<RiskBehaviorRelateResApiEvent> {

  private final LogAuditMapper logAuditMapper;
  private final ApiMatchService apiMatchService;
  private final RiskBehaviorResApiRelationService riskBehaviorResApiRelationService;

  public RiskBehaviorRelateResApiHandler() {
    this.logAuditMapper = SpringUtil.getBean(LogAuditMapper.class);
    this.apiMatchService = SpringUtil.getBean(ApiMatchService.class);
    this.riskBehaviorResApiRelationService = SpringUtil.getBean(RiskBehaviorResApiRelationService.class);
  }

  /**
   * 处理事件
   *
   * @author zhen.li
   * @date 2024/10/24 15:55
  */
  @Override
  public void onEvent(RiskBehaviorRelateResApiEvent event, long sequence, boolean endOfBatch) {
    // 获得需要处理的审计日志ID
    Set<Long> auditIdAll = event.getAuditIdAll();
    // 行为风险ID
    String riskBehaviorId = event.getRiskBehaviorId();
    log.debug("开始处理行为风险ID: {} 对应的行为风险与API资源的关联关系", riskBehaviorId);
    // 对审计日志ID进行分批次处理
    List<List<Long>> splitIdList = CollUtil.split(auditIdAll, 1000);
    for (List<Long> auditIdSet : splitIdList) {
      LogAuditQuery query = new LogAuditQuery();
      query.setAuditLogId(StrUtil.join(",", auditIdSet));
      query.setIgnoreAuth(true);
      // 根据审计日志ID查询对应的行为风险日志信息
      List<AuditLogRiskBehaviorApiInfo> apiInfoList = this.logAuditMapper.findRiskBehaviorApiList(query);
      // API资源ID集合
      Set<String> apiIdSet = new HashSet<>();
      for (AuditLogRiskBehaviorApiInfo apiInfo : apiInfoList) {
        Map<String, String> apiPathSegments = JSONUtil.toBean(apiInfo.getApiPathSegments(), Map.class);
        Long apiId = apiMatchService.getApiId(apiInfo.getAppId(), apiInfo.getApiMethod(),
            apiPathSegments, apiInfo.getApiPath());
        if (apiId != null) {
          apiIdSet.add(String.valueOf(apiId));
        }
      }
      log.debug("行为风险ID: {} 对应的行为风险与API资源的关联关系处理完成，共关联{}个API资源, API集合为：{}", riskBehaviorId, apiIdSet.size(),
          JSON.toJSONString(apiIdSet));
      // 保存行为风险关联API资源关联关系
      for (String apiId : apiIdSet) {
        this.riskBehaviorResApiRelationService.saveRiskBehaviorResApiRelation(riskBehaviorId, apiId);
      }
    }
  }
}
