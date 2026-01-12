package com.dbappsecurity.aas.module.resources.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.dbappsecurity.aas.event.ResAppMergeCkSyncEvent;
import com.dbappsecurity.aas.module.resources.mapper.ResAppMergeSyncMapper;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

/**
 * 应用合并操作同步数据管理类
 * <br>
 * 将PG数据库中的应用合并操作同步到CK中使用到应用主键ID的各个表
 *
 * @author stream.shen
 * @ClassName ResAppMergeSyncKeeper.java
 * @createTime 2025/11/27 13:41:00
 */
@Slf4j
@Service
public class ResAppMergeSyncKeeper {

  private final ResAppMergeSyncMapper resAppMergeSyncMapper;

  public ResAppMergeSyncKeeper(ResAppMergeSyncMapper resAppMergeSyncMapper) {
    this.resAppMergeSyncMapper = resAppMergeSyncMapper;
  }

  /**
   * 同步函数，将应用合并变动同步到CK数据库
   *
   * @param resAppMergeCkSyncEvent	应用合并事件
   * @return void
   * @throws
   * @author stream.shen
   * @date 2025/11/27 13:43
  */
  @EventListener( value = ResAppMergeCkSyncEvent.class)
  public void sync(ResAppMergeCkSyncEvent resAppMergeCkSyncEvent){
    List<String> fromAppIds = resAppMergeCkSyncEvent.getFromAppIds();
    String toAppId = resAppMergeCkSyncEvent.getToAppId();

    if(CharSequenceUtil.isBlank(toAppId)){
      return;
    }

    if(CollectionUtil.isEmpty(fromAppIds)){
      return;
    }

    List<String> toAppIds  = CollectionUtil.newArrayList(toAppId);

    //CK数据库中同步表数据处理

    //t_risk_behavior_res_api_relation表清除数据
    this.resAppMergeSyncMapper.deleteRiskBehaviorApiRelation(fromAppIds);

    //从PG中单独同步数据到CK中t_risk_behavior_api_relation表
    this.resAppMergeSyncMapper.insertRiskBehaviorApiRelation(toAppIds);

    //t_risk_behavior表清除数据
    this.resAppMergeSyncMapper.deleteRiskBehavior(fromAppIds);

    //从PG中单独同步数据到CK中的t_risk_behavior
    this.resAppMergeSyncMapper.insertRiskBehavior(toAppIds);

    //t_risk_behavior_ip_port_relation表清除数据
    this.resAppMergeSyncMapper.deleteRiskBehaviorIpPortRelation(fromAppIds);

    //从PG中单独同步数据到CK中t_risk_behavior_ip_port_relation
    this.resAppMergeSyncMapper.insertRiskBehaviorIpPortRelation(toAppIds);

    //t_res_app_file_relate表清除数据
    this.resAppMergeSyncMapper.deleteResAppFileRelate(fromAppIds);

    //从PG中单独同步数据到CK中t_res_app_file_relate
    this.resAppMergeSyncMapper.insertResAppFileRelate(toAppIds);

    //t_res_api表清除数据
    this.resAppMergeSyncMapper.deleteResApi(fromAppIds);

    //从PG中单独同步数据到CK中的t_res_api表
    this.resAppMergeSyncMapper.insertResApiFromPg(toAppIds);

    //t_res_app表清除数据
    this.resAppMergeSyncMapper.deleteResApp(fromAppIds);

    //从PG中单独同步数据到CK中的t_res_app
    this.resAppMergeSyncMapper.insertResAppFromPg(toAppIds);

    //t_res_account表清除数据
    this.resAppMergeSyncMapper.deleteResAccount(fromAppIds);

    //从PG中单独同步数据到CK中的t_res_account
    this.resAppMergeSyncMapper.insertResAccount(toAppIds);

    //t_risk_fragility表清除数据
    this.resAppMergeSyncMapper.deleteRiskFragility(fromAppIds);

    //从PG中单独同步数据到CK中的t_risk_fragility
    this.resAppMergeSyncMapper.insertRiskFragility(toAppIds);

    //report_risk_fragility_distribution表清除数据
    this.resAppMergeSyncMapper.deleteReportRiskFragilityDistribution(fromAppIds,CollectionUtil.empty(List.class),CollectionUtil.empty(List.class));

    //report_risk_fragility_distribution重新插入数据
    this.resAppMergeSyncMapper.insertReportRiskFragilityDistribution(toAppIds,CollectionUtil.empty(List.class),CollectionUtil.empty(List.class));

    //report_risk_fragility表清除数据
    this.resAppMergeSyncMapper.deleteReportRiskFragility(fromAppIds,CollectionUtil.empty(List.class));

    //report_risk_fragility重新插入数据
    this.resAppMergeSyncMapper.insertReportRiskFragility(toAppIds,CollectionUtil.empty(List.class));

    //report_risk_api_behavior_risk_increasing_confirmed_trend表数据清除
    this.resAppMergeSyncMapper.deleteRportRiskApiBehaviorRiskIncreasingConfirmedTrend(fromAppIds);

    //report_risk_api_behavior_risk_increasing_confirmed_trend重新插入数据
    this.resAppMergeSyncMapper.insertRportRiskApiBehaviorRiskIncreasingConfirmedTrend(toAppIds);

    //report_risk_api_fragility_risk_increasing_repaired_trend表清除数据
    this.resAppMergeSyncMapper.deleteRiskApiFragilityRiskIncreasingRepairedTrend(fromAppIds);

    //report_risk_api_fragility_risk_increasing_repaired_trend重新插入数据
    this.resAppMergeSyncMapper.insertRiskApiFragilityRiskIncreasingRepairedTrend(toAppIds);

    //report_risk_behavior表清除数据
    this.resAppMergeSyncMapper.deleteReportRiskBehavior(fromAppIds);

    //report_risk_behavior重新插入数据
    this.resAppMergeSyncMapper.insertReportRiskBehavior(toAppIds);

    //report_risk_behavior_distribution表清除数据
    this.resAppMergeSyncMapper.deleteReportRiskBehaviorDistribution(fromAppIds,CollectionUtil.empty(List.class),CollectionUtil.empty(List.class));

    //report_risk_behavior_distribution重新插入数据
    this.resAppMergeSyncMapper.insertReportRiskBehaviorDistribution(toAppIds,CollectionUtil.empty(List.class),CollectionUtil.empty(List.class));
  }

}
