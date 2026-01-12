package com.dbappsecurity.aas.module.aidsc;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONObject;
import com.dbappsecurity.aas.common.enums.EventListenerOrders;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.aidsc.delivery.AidscDbConfig;
import com.dbappsecurity.aas.module.aidsc.sync.AidscResApiSyncJob;
import com.dbappsecurity.aas.module.aidsc.sync.AidscResApiSyncV3;
import com.dbappsecurity.aas.module.aidsc.sync.AidscResAppSyncJob;
import com.dbappsecurity.aas.module.resources.entity.ResAppIpPortRelation;
import com.dbappsecurity.aas.module.resources.mapper.ResAppIpPortRelationMapper;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.RejectedExecutionException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;

/**
 * @author stream.shen
 * @ClassName AidscService.java
 * @createTime 2023/4/23 19:55:00
 */
@Slf4j
@Service
public class AidscService {

  private final AidscResApiSyncJob aidscResApiSyncJob;

  private final AidscResAppSyncJob aidscResAppSyncJob;

  private final ResAppIpPortRelationMapper resAppIpPortRelationMapper;

  private final AidscResApiSyncV3 aidscResApiSyncV3;

  public AidscService(AidscResApiSyncJob aidscResApiSyncJob, AidscResAppSyncJob aidscResAppSyncJob,
      ResAppIpPortRelationMapper resAppIpPortRelationMapper, AidscResApiSyncV3 aidscResApiSyncV3) {
    this.aidscResApiSyncJob = aidscResApiSyncJob;
    this.aidscResAppSyncJob = aidscResAppSyncJob;
    this.resAppIpPortRelationMapper = resAppIpPortRelationMapper;
    this.aidscResApiSyncV3 = aidscResApiSyncV3;
  }

  /**
   * 立即向Aidsc平台同步全量API资源
   *
   * @return java.lang.String
   *
   * @author stream.shen
   * @date 2023/4/23 18:37
   */
  public String syncResApiImmediately(AidscDbConfig aidscDbConfig) {
    new Thread(()->aidscResApiSyncJob.execAll(5, Duration.ofMinutes(5),
        aidscDbConfig.getAidscKafkaTopic(),aidscDbConfig.getAidscKafkaAddress())).start();
    return "开始执行资产同步";
  }

  /**
   * 立即向Aidsc平台同步全量APP资源
   *
   * @return java.lang.String
   *
   * @author stream.shen
   * @date 2023/4/23 18:37
   */
  public String syncResAppImmediately(AidscDbConfig aidscDbConfig) {
    new Thread(()->aidscResAppSyncJob.execAll(5, Duration.ofMinutes(5),
        aidscDbConfig.getAidscKafkaTopic(),aidscDbConfig.getAidscKafkaAddress())).start();
    return "开始执行资产同步";
  }

  /**
   * 立即向Aidsc平台同步资源
   *
   * @return java.lang.String
   *
   * @author stream.shen
   * @date 2023/6/13 19:37
   */
  public String syncResAllImmediately(AidscDbConfig aidscDbConfig) {

    new Thread(()->aidscResApiSyncJob.execImmediately(5, Duration.ofSeconds(5),null,null,aidscDbConfig.getAidscKafkaAddress())).start();

    new Thread(()->aidscResAppSyncJob.execImmediately(5, Duration.ofSeconds(5),null,null,aidscDbConfig.getAidscKafkaAddress())).start();

    return "开始执行资产同步";
  }

  /**
   * 根据查询条件获取应用IP端口同应用主键之间的映射关系
   *
   * @return com.dbappsecurity.aas.module.aidsc.AidscResAppIdByConditionVO
   * @throws
   * @author stream.shen
   * @date 2025/8/18 15:10
   */
  public AidscResAppIdByConditionVO getResAppIdByCondition(AidscResAppIdByConditionQuery query){
    Set<String> ipPorts = CollectionUtil.newHashSet(query.getIpPorts());
    Map<String, Set<Long>> appIpPortMappings = new HashMap<>();
    this.resAppIpPortRelationMapper.listResAppIpPortRelationStreaming(ipPorts,resultContext -> {
      ResAppIpPortRelation resAppIpPortRelation = resultContext.getResultObject();
      appIpPortMappings.compute(resAppIpPortRelation.getAppIp()+"_"+resAppIpPortRelation.getAppPort(),(string, longs) -> {
        if(longs == null){
          return CollectionUtil.newHashSet(Long.valueOf(resAppIpPortRelation.getAppId()));
        }else {
          longs.add(Long.valueOf(resAppIpPortRelation.getAppId()));
          return longs;
        }
      });
    });
    return new AidscResAppIdByConditionVO().setAppIpPortMappings(JSONObject.toJSONString(appIpPortMappings));
  }

  /**
   * 立即向Aidsc平台同步全量API资源V2
   *
   * @param query	Aidsc资源外送查询条件实体类
   * @return com.dbappsecurity.aas.module.aidsc.AidscResDeliveryResult
   * @throws
   * @author stream.shen
   * @date 2025/8/18 15:24
   */
  public AidscResDeliveryResult syncResApiImmediatelyV2(AidscResDeliveryConditionQuery query){
    try {
      this.aidscResApiSyncV3.submit(query);
    }catch (RejectedExecutionException e){
      log.error("aidsc上报API资产-任务队列满，拒绝提交",e);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.AIDSC_ERROR,"3");
    } catch (Exception e){
      log.error("aidsc上报API资产-未知异常",e);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.AIDSC_ERROR,"2",e.getMessage());
    }
    return new AidscResDeliveryResult("成功添加到上报任务队列");
  }

}
