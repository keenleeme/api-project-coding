package com.dbappsecurity.aas.module.resources.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.dbappsecurity.aas.event.ResAppMergeCkSyncEvent;
import com.dbappsecurity.aas.event.ResAppUpdateEvent;
import com.dbappsecurity.aas.module.resources.mapper.ResAppMergeSyncMapper;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

/**
 * 应用更新操作同步数据管理类
 * <br>
 * 将PG数据库中的应用更新操作同步到CK中使用到应用信息的各个表
 *
 * @author stream.shen
 * @ClassName ResAppUpdateSyncKeeper.java
 * @createTime 2025/11/27 13:41:00
 */
@Slf4j
@Service
public class ResAppUpdateSyncKeeper {

  private final ResAppMergeSyncMapper resAppMergeSyncMapper;

  public ResAppUpdateSyncKeeper(ResAppMergeSyncMapper resAppMergeSyncMapper) {
    this.resAppMergeSyncMapper = resAppMergeSyncMapper;
  }

  /**
   * 同步函数，将应用更新变动同步到CK数据库
   *
   * @param resAppUpdateEvent 应用更新事件
   *
   * @return void
   *
   * @author stream.shen
   * @date 2025/11/27 13:43
   */
  @EventListener(value = ResAppUpdateEvent.class)
  public void sync(ResAppUpdateEvent resAppUpdateEvent) {
    List<String> appIds = resAppUpdateEvent.getAppIds().stream().map(String::valueOf).toList();

    if (CollectionUtil.isEmpty(appIds)) {
      return;
    }

    //CK数据库中同步表数据处理
    //t_res_app表清除数据
    this.resAppMergeSyncMapper.deleteResApp(appIds);

    //从PG中单独同步数据到CK中的t_res_app
    this.resAppMergeSyncMapper.insertResAppFromPg(appIds);

    //report_risk_behavior_distribution表清除数据
    this.resAppMergeSyncMapper.deleteReportRiskBehaviorDistribution(appIds, CollectionUtil.empty(List.class),CollectionUtil.empty(List.class));

    //report_risk_behavior_distribution重新插入数据
    this.resAppMergeSyncMapper.insertReportRiskBehaviorDistribution(appIds, CollectionUtil.empty(List.class),CollectionUtil.empty(List.class));
  }

}
