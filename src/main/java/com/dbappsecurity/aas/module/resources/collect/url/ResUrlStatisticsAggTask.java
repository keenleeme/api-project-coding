package com.dbappsecurity.aas.module.resources.collect.url;

import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSONObject;
import com.dbappsecurity.aas.event.EventPublisher;
import com.dbappsecurity.aas.module.resources.collect.ApiPathSegmentUtils;
import com.dbappsecurity.aas.module.resources.collect.api.ResApiStatisticsHandler;
import com.dbappsecurity.aas.module.resources.entity.ResAggUrlToApiEvent;
import com.dbappsecurity.aas.module.resources.entity.ResStatisticsAggDesc;
import com.dbappsecurity.aas.module.resources.entity.ResUrlStatisticsAggBO;
import com.google.common.collect.Queues;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;

/**
 * URL资源统计CK数据二次聚合任务类
 *
 * @author stream.shen
 * @ClassName ResUrlStatisticsAggTask.java
 * @createTime 2024/11/12 16:01:00
 */
@Slf4j
public class ResUrlStatisticsAggTask implements Callable<ResStatisticsAggDesc> {

  /**
   * 用于多线程下数据共享
   */
  private final ResUrlStatisticsHandler context;

  public ResUrlStatisticsAggTask(ResUrlStatisticsHandler context) {
    this.context = context;
  }

  @Override
  public ResStatisticsAggDesc call() {
    long startTime = System.currentTimeMillis();
    int aggSuccessCount = 0;
    int aggErrorCount = 0;
    List<ResUrlStatisticsAggBO> toBeAggList = new ArrayList<>();
    while (this.isContinueLoop()){
      try {
        Queues.drain(this.context.getResStatisticsAggBOLinkedBlockingQueue()
            , toBeAggList
            , this.context.getStatisticsAggTaskPullMaximumSize()
            ,this.context.getStatisticsAggTaskPullTimeout());
        for (ResUrlStatisticsAggBO aggBO : toBeAggList) {
          ResUrlIncrement resUrlIncrement = null;
          try {
            //获取应用主键ID，这里先不考虑appId获取不到问题
            Long appId = aggBO.getAppId();
            if(appId == null || appId == 0){
              log.info("URL资源统计入库二次入库appId为空，丢弃该数据{}"
                  ,JSONObject.toJSONString(aggBO));
              continue;
            }
            //获取API缓存 如果最终依旧获取不到api会报错
            resUrlIncrement = this.getResUrlIncrement(aggBO,appId.toString());
            if(resUrlIncrement == null){
              Long apiId = this.context.getApiMatchService()
                  .getApiId(appId.toString(),aggBO.getHttpMethod(),
                      aggBO.getUrlPathSegments()
                      ,aggBO.getUrlPath());
              if(apiId != null){
                //推送聚合数据到API
                EventPublisher.publishEvent(new ResAggUrlToApiEvent(apiId,aggBO));
              }else {
                log.info("URL资源统计入库二次入库根据{}-{}未查询到URL也未查询到API，丢弃该数据",JSONObject.toJSONString(aggBO),appId);
                continue;
              }
            }else {
              //更新聚合数据到增量缓存中
              this.updateResUrlByAggBO(resUrlIncrement,aggBO);
              ++aggSuccessCount;
            }
          }catch (Exception e){
            log.warn("URL资源统计入库二次聚合数据处理异常",e);
            ++aggErrorCount;
          }finally {
            if(resUrlIncrement != null){
              resUrlIncrement.release();
            }
          }
          if("batch".equals(this.context.getStatisticsPersistenceModel())){
            //多线程分批持久化模式开启
            if(aggSuccessCount%this.context.getStatisticsPersistenceTriggerShieldCheckFrequency()==0){
              //阈值校验频率控制
              this.context.getResUrlStatisticsIncrementCache()
                  .persist(this.context.getStatisticsPersistenceTriggerShieldNum());
            }
          }
        }
      }catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        log.warn("URL资源统计入库二次聚合发生中断异常",e);
      }catch (Exception e){
        log.warn("URL资源统计入库二次聚合数据未知异常",e);
      }finally {
        toBeAggList.clear();
      }
    }
    return new ResStatisticsAggDesc(aggSuccessCount,aggErrorCount,System.currentTimeMillis() - startTime);

  }

  /**
   * 线程池任务执行循环标识
   * <br>
   * 待二次聚合缓存队列{@link ResApiStatisticsHandler#getResStatisticsAggBOLinkedBlockingQueue()}不为空
   * 或者 ck数据库流式查询未推送完所有数据 则继续执行循环
   *
   * @return boolean
   * @throws
   * @author stream.shen
   * @date 2024/11/7 21:02
   */
  private boolean isContinueLoop(){
    return !this.context.getResStatisticsAggBOLinkedBlockingQueue().isEmpty()
        ||this.context.getStreamingQueryExecFlag().get();
  }

  private ResUrlIncrement getResUrlIncrement(ResUrlStatisticsAggBO aggBO, String appId){
    //reqPath基于API段信息重建URL，用于规范化URL路径。req_url字段带有查询参数，不能直接拿来做匹配。不能直接拿问号去参数，因为后台去参数有了其他逻辑了
    String reqPathWithoutQueryString = ApiPathSegmentUtils.rebuildPathFromSegments(aggBO.getUrlPathSegments());
    String httpMethod = aggBO.getHttpMethod();

    //线程安全操作：根据reqPath、HTTP方法、应用ID匹配URL，如果内存和库中都找不到，则立即入库URL。如果有异常则直接抛到上层
    Long urlId;
    try {
      // urlId = this.context.getUrlMatchService().matchOrAddUrl(reqPathWithoutQueryString, httpMethod, appId, () -> {
      //   ResUrl resUrl = this.buildResUrlByAggBO(aggBO, appId, reqPathWithoutQueryString);
      //   return Long.parseLong(resUrl.getUrlId());
      // });
      urlId = this.context.getUrlMatchService().matchUrl(reqPathWithoutQueryString, httpMethod, appId);
    } catch (DuplicateKeyException e) {
      //可能出现在应用合并的场景下，正在合并的过程中，新合并出来的应用的URL一边入库，URL资源收集一边在发现新URL
      log.info("URL收集逻辑入库新数据出现重复，可能正在并发修改，主动重新加载URL缓存尝试自愈。异常描述：{}",
          e.getCause().getMessage());
      //此条应用的此条URL从匹配缓存中删除，重新从数据库拉取匹配
      this.context.getUrlMatchService().invalidateCache(reqPathWithoutQueryString, httpMethod, appId);
      urlId = this.context.getUrlMatchService().matchUrl(reqPathWithoutQueryString, httpMethod, appId);
      if (urlId == null) {
        //再次匹配结果依然为空，可能应用在此期间又被合并走了，这种情况需要重新走应用匹配，几率很小，问题多了再处理
        throw e;
      }
    }

    return this.context.getResUrlStatisticsIncrementCache().get(urlId);
  }

  private void updateResUrlByAggBO(ResUrlIncrement resUrlIncrement,ResUrlStatisticsAggBO aggBO){

    resUrlIncrement.addReqDataTagNames(aggBO.getReqDataTagName());

    resUrlIncrement.addRspDataTagNames(aggBO.getRspDataTagName());

    resUrlIncrement.refreshActiveTime(aggBO.getLastActiveTime());

    resUrlIncrement.increaseUrlVisitNum(aggBO.getUrlVisitNum());

    Set<String> contentTypes = aggBO.getUrlContentType().stream()
        .flatMap(el->this.context.getUrlCollectorV3()
            .parseContentType(el).stream())
        .filter(CharSequenceUtil::isNotBlank).collect(Collectors.toSet());

    resUrlIncrement.addContentTypes(contentTypes);

    resUrlIncrement.addUrlTypes(aggBO.getUrlType());

    List<String> destDomainList = aggBO.getDip().stream()
        .flatMap(el->this.context.getDictIpService().getDomainListByDictIp(el).stream())
        .filter(CharSequenceUtil::isNotBlank)
        .collect(Collectors.toList());
    resUrlIncrement.addDestDomain(destDomainList);

    List<String> srcDomainList = aggBO.getSip().stream()
        .flatMap(el->this.context.getDictIpService().getDomainListByDictIp(el).stream())
        .filter(CharSequenceUtil::isNotBlank)
        .collect(Collectors.toList());
    resUrlIncrement.addSrcDomain(srcDomainList);

    resUrlIncrement.addSip(aggBO.getSip());

    resUrlIncrement.addRspCodes(aggBO.getRspCode());
  }


}
