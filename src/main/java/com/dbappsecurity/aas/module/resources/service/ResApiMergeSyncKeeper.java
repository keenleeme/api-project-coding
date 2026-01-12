package com.dbappsecurity.aas.module.resources.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.dbappsecurity.aas.event.ResApiMergeCkSyncEvent;
import com.dbappsecurity.aas.module.resources.mapper.ResApiMergeSyncMapper;
import com.dbappsecurity.aas.module.resources.mapper.ResAppMergeSyncMapper;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

/**
 * API合并操作同步数据管理类
 * <br>
 * 将PG数据库中的API合并操作同步到CK中使用到API主键ID的各个表
 *
 * @author stream.shen
 * @ClassName ResApiMergeSyncKeeper.java
 * @createTime 2025/11/27 13:41:00
 */
@Slf4j
@Service
public class ResApiMergeSyncKeeper {

  private final ResApiMergeSyncMapper resApiMergeSyncMapper;

  private final ResAppMergeSyncMapper resAppMergeSyncMapper;

  public ResApiMergeSyncKeeper(ResApiMergeSyncMapper resApiMergeSyncMapper, ResAppMergeSyncMapper resAppMergeSyncMapper) {
    this.resApiMergeSyncMapper = resApiMergeSyncMapper;
    this.resAppMergeSyncMapper = resAppMergeSyncMapper;
  }

  /**
   * 同步函数，将应用合并变动同步到CK数据库
   *
   * @param resApiMergeCkSyncEvent	API合并事件
   * @return void
   * @throws
   * @author stream.shen
   * @date 2025/11/27 13:43
  */
  @EventListener( value = ResApiMergeCkSyncEvent.class)
  public void sync(ResApiMergeCkSyncEvent resApiMergeCkSyncEvent){
    List<String> fromApiIds = CollectionUtil.newArrayList(resApiMergeCkSyncEvent.getMergedApiIdList());
    String toApiId = resApiMergeCkSyncEvent.getMergeToApiId();

    if(CharSequenceUtil.isBlank(toApiId)){
      return;
    }

    if(CollectionUtil.isEmpty(fromApiIds)){
      return;
    }

    List<String> toApiIds  = CollectionUtil.newArrayList(toApiId);

    //CK数据库中同步表数据处理

    //t_res_api表清除数据
    this.resApiMergeSyncMapper.deleteResApi(fromApiIds);

    //从PG中单独同步数据到CK中的t_res_api表
    this.resApiMergeSyncMapper.insertResApiFromPg(toApiIds);

    //t_risk_fragility表清除数据
    this.resApiMergeSyncMapper.deleteRiskFragility(fromApiIds,CollectionUtil.empty(List.class));

    //从PG中单独同步数据到CK中的t_risk_fragility表
    this.resApiMergeSyncMapper.insertRiskFragility(toApiIds,CollectionUtil.empty(List.class));

    //t_risk_behavior表清除数据
    this.resApiMergeSyncMapper.deleteRiskBehavior(fromApiIds,CollectionUtil.empty(List.class));

    //从PG中单独同步数据到CK中的t_risk_behavior
    this.resApiMergeSyncMapper.insertRiskBehavior(toApiIds,CollectionUtil.empty(List.class));

    //t_risk_behavior_res_api_relation清除数据
    this.resApiMergeSyncMapper.deleteRiskBehaviorResApiRelation(fromApiIds);

    //从PG中单独同步数到CK中的t_risk_behavior_res_api_relation表
    this.resApiMergeSyncMapper.insertRiskBehaviorResApiRelation(toApiIds);

    //report_risk_fragility_distribution表清除数据
    this.resAppMergeSyncMapper.deleteReportRiskFragilityDistribution(CollectionUtil.empty(List.class),fromApiIds,CollectionUtil.empty(List.class));

    //report_risk_fragility_distribution重新插入数据
    this.resAppMergeSyncMapper.insertReportRiskFragilityDistribution(CollectionUtil.empty(List.class),toApiIds,CollectionUtil.empty(List.class));

    //report_risk_behavior_distribution表清除数据
    this.resAppMergeSyncMapper.deleteReportRiskBehaviorDistribution(CollectionUtil.empty(List.class),fromApiIds,CollectionUtil.empty(List.class));

    //report_risk_behavior_distribution重新插入数据
    this.resAppMergeSyncMapper.insertReportRiskBehaviorDistribution(CollectionUtil.empty(List.class),toApiIds,CollectionUtil.empty(List.class));

    //report_risk_fragility表清除数据
    this.resAppMergeSyncMapper.deleteReportRiskFragility(CollectionUtil.empty(List.class),fromApiIds);

    //report_risk_fragility重新插入数据
    this.resAppMergeSyncMapper.insertReportRiskFragility(CollectionUtil.empty(List.class),toApiIds);


  }

}
