package com.dbappsecurity.aas.module.risk.fragility.service;

import cn.hutool.core.collection.CollectionUtil;
import com.dbappsecurity.aas.module.resources.mapper.ResApiMergeSyncMapper;
import com.dbappsecurity.aas.module.resources.mapper.ResAppMergeSyncMapper;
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
public class RiskFragilityUpdateSyncKeeper {

  private final ResApiMergeSyncMapper resApiMergeSyncMapper;

  private final ResAppMergeSyncMapper resAppMergeSyncMapper;

  public RiskFragilityUpdateSyncKeeper(ResApiMergeSyncMapper resApiMergeSyncMapper, ResAppMergeSyncMapper resAppMergeSyncMapper) {
    this.resApiMergeSyncMapper = resApiMergeSyncMapper;
    this.resAppMergeSyncMapper = resAppMergeSyncMapper;
  }

  /**
   * 同步PG中脆弱性风险数据变更到CK中
   *
   * @param riskFragilityUpdateEvent	脆弱性风险更新事件
   * @return void
   * @throws
   * @author stream.shen
   * @date 2025/12/12 14:11
  */
  @EventListener(RiskFragilityUpdateEvent.class)
  public void sync(RiskFragilityUpdateEvent riskFragilityUpdateEvent) {
    List<String> riskFragilityIds = riskFragilityUpdateEvent.getRiskFragilityIds();
    if(CollectionUtil.isEmpty(riskFragilityIds)){
      return;
    }

    this.resApiMergeSyncMapper.deleteRiskFragility(CollectionUtil.empty(List.class),riskFragilityIds);
    this.resApiMergeSyncMapper.insertRiskFragility(CollectionUtil.empty(List.class),riskFragilityIds);
    this.resAppMergeSyncMapper.deleteReportRiskFragilityDistribution(CollectionUtil.empty(List.class),CollectionUtil.empty(List.class),riskFragilityIds);
    this.resAppMergeSyncMapper.insertReportRiskFragilityDistribution(CollectionUtil.empty(List.class),CollectionUtil.empty(List.class),riskFragilityIds);
  }


}
