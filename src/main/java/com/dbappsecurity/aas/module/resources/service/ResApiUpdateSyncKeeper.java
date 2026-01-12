package com.dbappsecurity.aas.module.resources.service;

import cn.hutool.core.collection.CollectionUtil;
import com.dbappsecurity.aas.event.ResApiToUrlEvent;
import com.dbappsecurity.aas.event.ResApiUpdateEvent;
import com.dbappsecurity.aas.event.ResUrlToApiEvent;
import com.dbappsecurity.aas.module.resources.mapper.ResApiMergeSyncMapper;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

/**
 * API更新操作同步数据管理类
 * <br>
 * 将PG数据库中API更新操作同步到CK中使用到应用信息的各个表
 *
 * @author stream.shen
 * @ClassName ResApiUpdateSyncKeeper.java
 * @createTime 2025/11/27 13:41:00
 */
@Slf4j
@Service
public class ResApiUpdateSyncKeeper {

  private final ResApiMergeSyncMapper resApiMergeSyncMapper;

  public ResApiUpdateSyncKeeper(ResApiMergeSyncMapper resApiMergeSyncMapper) {
    this.resApiMergeSyncMapper = resApiMergeSyncMapper;
  }

  /**
   * 同步函数，将API更新变动同步到CK数据库
   *
   * @param resApiUpdateEvent API更新事件
   *
   * @return void
   *
   * @author stream.shen
   * @date 2025/11/27 13:43
   */
  @EventListener(value = ResApiUpdateEvent.class)
  public void sync(ResApiUpdateEvent resApiUpdateEvent) {
    List<String> apiIds = resApiUpdateEvent.getApiIds().stream().map(String::valueOf).toList();

    if (CollectionUtil.isEmpty(apiIds)) {
      return;
    }

    //CK数据库中同步表数据处理

    //t_res_api表清除数据
    this.resApiMergeSyncMapper.deleteResApi(apiIds);

    //从PG中单独同步数据到CK中的t_res_api表
    this.resApiMergeSyncMapper.insertResApiFromPg(apiIds);
  }

  @EventListener(value = ResApiToUrlEvent.class)
  public void api2Url(ResApiToUrlEvent resApiToUrlEvent){
    List<String> apiIds = CollectionUtil.newArrayList(resApiToUrlEvent.getApiUrlIdMapping().keySet());
    if (CollectionUtil.isEmpty(apiIds)) {
      return;
    }

    //t_res_api表清除数据
    this.resApiMergeSyncMapper.deleteResApi(apiIds);

    //t_risk_fragility表清除数据
    this.resApiMergeSyncMapper.deleteRiskFragility(apiIds,CollectionUtil.empty(List.class));
  }

  @EventListener(ResUrlToApiEvent.class)
  public void url2Api(ResUrlToApiEvent resUrlToApiEvent){
    List<String> apiIds = CollectionUtil.newArrayList(resUrlToApiEvent.getUrlApiIdMapping().values());
    if (CollectionUtil.isEmpty(apiIds)) {
      return;
    }
    this.resApiMergeSyncMapper.insertResApiFromPg(apiIds);
  }

}
