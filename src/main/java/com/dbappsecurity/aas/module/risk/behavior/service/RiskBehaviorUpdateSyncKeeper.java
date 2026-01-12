package com.dbappsecurity.aas.module.risk.behavior.service;

import cn.hutool.core.collection.CollectionUtil;
import com.dbappsecurity.aas.module.resources.mapper.ResApiMergeSyncMapper;
import com.dbappsecurity.aas.module.resources.mapper.ResAppMergeSyncMapper;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorUpdateEvent;
import com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityUpdateEvent;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

/**
 * 脆弱性风险更新同步数据管理类
 *
 * @author stream.shen
 * @ClassName RiskFragilityUpdateSyncKepper.java
 * @createTime 2025/12/12 14:06:00
 */
@Slf4j
@Service
public class RiskBehaviorUpdateSyncKeeper {

  private final ResApiMergeSyncMapper resApiMergeSyncMapper;

  private final ResAppMergeSyncMapper resAppMergeSyncMapper;

  public RiskBehaviorUpdateSyncKeeper(ResApiMergeSyncMapper resApiMergeSyncMapper, ResAppMergeSyncMapper resAppMergeSyncMapper) {
    this.resApiMergeSyncMapper = resApiMergeSyncMapper;
    this.resAppMergeSyncMapper = resAppMergeSyncMapper;
  }

  /**
   * 同步PG中行为风险数据变更到CK中
   *
   * @param riskBehaviorUpdateEvent	行为风险更新事件
   * @return void
   * @throws
   * @author stream.shen
   * @date 2025/12/12 14:11
  */
  @EventListener(RiskBehaviorUpdateEvent.class)
  public void sync(RiskBehaviorUpdateEvent riskBehaviorUpdateEvent) {
    List<String> riskBehaviorIds = riskBehaviorUpdateEvent.getRiskBehaviorIds();
    if(CollectionUtil.isEmpty(riskBehaviorIds)){
      return;
    }

    this.resApiMergeSyncMapper.deleteRiskBehavior(CollectionUtil.empty(List.class),riskBehaviorIds);
    this.resApiMergeSyncMapper.insertRiskBehavior(CollectionUtil.empty(List.class),riskBehaviorIds);
    this.resAppMergeSyncMapper.deleteReportRiskBehaviorDistribution(CollectionUtil.empty(List.class),CollectionUtil.empty(List.class),riskBehaviorIds);
    this.resAppMergeSyncMapper.insertReportRiskBehaviorDistribution(CollectionUtil.empty(List.class),CollectionUtil.empty(List.class),riskBehaviorIds);
  }


}
