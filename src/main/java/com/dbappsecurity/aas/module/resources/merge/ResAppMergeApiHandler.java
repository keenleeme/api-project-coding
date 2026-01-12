package com.dbappsecurity.aas.module.resources.merge;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.extra.spring.SpringUtil;

import com.dbappsecurity.aas.module.resources.collect.ApiPathSegmentUtils;
import com.dbappsecurity.aas.module.resources.collect.api.ApiMatchService;
import com.dbappsecurity.aas.module.resources.entity.ResApi;
import com.dbappsecurity.aas.module.resources.entity.ResApiDataTagHitLog;
import com.dbappsecurity.aas.module.resources.service.ResApiDataTagHitLogService;
import com.dbappsecurity.aas.module.resources.service.ResApiService;
import com.lmax.disruptor.EventHandler;
import lombok.extern.slf4j.Slf4j;

/**
 * @author stream.shen
 * @ClassName ResAppMergeApiRunnable.java
 * @createTime 2023/8/22 17:15:00
 */
@Slf4j
public class ResAppMergeApiHandler implements EventHandler<ResApi> {

  private final String mergedAppId;

  /**
   * 应用合并-API合并缓存持有器
   */
  private final ResAppMergeApiCacheHolder resAppMergeApiCacheHolder;

  private final ResApiDataTagHitLogService resApiDataTagHitLogService;

  private final ResApiService resApiService;

  private final ApiMatchService apiMatchService;

  private final Snowflake snowflake;

  public ResAppMergeApiHandler(String mergedAppId, ResAppMergeApiCacheHolder resAppMergeApiCacheHolder) {
    this.mergedAppId = mergedAppId;
    this.resAppMergeApiCacheHolder = resAppMergeApiCacheHolder;
    this.resApiDataTagHitLogService = SpringUtil.getBean("resApiDataTagHitLogService",ResApiDataTagHitLogService.class);
    this.resApiService = SpringUtil.getBean("resApiService",ResApiService.class);
    this.apiMatchService = SpringUtil.getBean("apiMatchService",ApiMatchService.class);
    this.snowflake = SpringUtil.getBean("snowflake",Snowflake.class);
  }


  @Override
  public void onEvent(ResApi event, long sequence, boolean endOfBatch) {
    boolean markSuccess = event.markProcessed();
    if (!markSuccess) {
      log.trace("应用合并-API合并-API:{}-{}已被其他线程执行，当前线程跳过此API", event.getApiId(),event.getApiPath());
      return;
    }

    this.acceptResApi(event);

    //消费完成，清理API实例对象中的数据，释放内存
    event.clear();
  }

  private void acceptResApi(ResApi resApi){
    ResAppMergeApiCache apiCache;
    try {
      apiCache = this.getOrBuildResAppMergeApiCache(resApi);
    }catch (Exception e){
      log.error("应用合并-API合并-异常",e);
      return;
    }

    try {
      this.combineResAppMergeApiByResApi(apiCache,resApi);
    }catch (Exception e){
      log.error("应用合并-API合并-合并ResApi到缓存异常",e);
    }finally {
      apiCache.releaseLock();
    }
  }

  /**
   * API合并
   *
   * @param resAppMergeApiCache API合并缓存
   * @param resApi	API实例
   * @return void
   * @throws
   * @author stream.shen
   * @date 2023/8/22 21:48
  */
  private void combineResAppMergeApiByResApi(ResAppMergeApiCache resAppMergeApiCache, ResApi resApi){
    ResApiDataTagHitLog dataTagHitLog = resApiDataTagHitLogService.getOrBuildByResApiId(resApi.getApiId());
    resAppMergeApiCache.combineResApi(resApi,dataTagHitLog);
  }

  /**
   * 获取应用合并-API合并缓存对象
   * <br>
   *
   *
   * @param resApi 待消费合并的API实例
   * @return com.dbappsecurity.aas.module.resources.merge.ResAppMergeApiCache
   * @throws
   * @author stream.shen
   * @date 2023/8/22 22:58
  */
  private ResAppMergeApiCache getOrBuildResAppMergeApiCache(ResApi resApi){
    ResAppMergeApiCache resAppMergeApiCache;
    this.resAppMergeApiCacheHolder.acquireReadLock();
    try {
      resAppMergeApiCache = this.resAppMergeApiCacheHolder.get(resApi);
    }finally {
      this.resAppMergeApiCacheHolder.releaseReadLock();
    }

    if(resAppMergeApiCache == null){
      this.resAppMergeApiCacheHolder.acquireWriteLock();
      try {
        resAppMergeApiCache = this.resAppMergeApiCacheHolder.get(resApi);
        if(resAppMergeApiCache == null){
          Long apiId = this.buildRiskApiByResApi(resApi);
          //既然上一步是新增API 则说明该API本身一定不包含统计信息
          //因此直接构造生成resAppMergeApiCache
          resAppMergeApiCache = this.resAppMergeApiCacheHolder.put(resApi,null);
          resAppMergeApiCache.setApiId(apiId.toString());
          resAppMergeApiCache.setAppId(this.mergedAppId);
        }
      }finally {
        this.resAppMergeApiCacheHolder.releaseWriteLock();
      }
    }
    return resAppMergeApiCache;
  }

  private Long buildRiskApiByResApi(ResApi resApi){
    //执行到当前函数说明当前处于如下场景
    //1.当前api没有持久化到数据库中
    //2.当前api可能已经被实时流消费提取但是还在缓存队列中等待下一次批量入库
    //3.当前api可能没有被实时流消费提取

    //判断当前api是否已经被实时流消费
    String reqUrlNoQueryString = ApiPathSegmentUtils.rebuildPathFromSegments(resApi.getApiPathSegments());
    Long apiId = this.apiMatchService.getApiId(this.mergedAppId,resApi.getApiMethod(),resApi.getApiPathSegments(),reqUrlNoQueryString);
    if(apiId != null){
      //实时流中已经新增入库合并后的api 并且新增API还在缓存队列中未持久化到数据库
      log.info("应用合并-API合并-实时流中已经新增入库合并后的api({}) 并且新增API还在缓存队列中未持久化到数据库",apiId);
      return apiId;
    }

    //当前api没有被实时流消费 立即新增并更新对应匹配缓存
    ResApi newResApi = this.buildNewResApi(resApi,this.mergedAppId);
    boolean isCurrentApi = this.apiMatchService.addResApi(newResApi);
    if(isCurrentApi){
      //当前线程成功将API信息放入匹配缓存，立即新增入库
      resApiService.save(newResApi);
      // this.resApiDataTagHitLogService.save(this.buildNewResApiDataTagHitLog(newResApi.getApiId()));
      log.info("应用合并-API合并-当前线程成功将API信息放入匹配缓存，立即新增入库成功，api_id-{},add_api_id-{}",newResApi.getApiId(),resApi.getApiId());
      return Long.parseLong(newResApi.getApiId());
    }else {
      //当前线程未将API信息放入匹配缓存，说明实时流刚好提取到了相同的API，API信息将会被缓存到新增入库队列
      //再次匹配获取对应api主键
      apiId = this.apiMatchService.getApiId(this.mergedAppId,resApi.getApiMethod(),resApi.getApiPathSegments(),reqUrlNoQueryString);
      log.info("应用合并-API合并-当前线程未将API信息放入匹配缓存，说明实时流刚好提取到了相同的API，API信息将会被缓存到新增入库队列，再次匹配到api_id为{}",apiId);
      return apiId;
    }
  }

  private ResApi buildNewResApi(ResApi resApi,String mergedAppId){
    ResApi newResApi =  new ResApi();
    newResApi
        .setApiId(this.snowflake.nextIdStr())
        .setApiClass(resApi.getApiClass())
        .setApiPathSegments(resApi.getApiPathSegments())
        .setApiParamConfig(resApi.getApiParamConfig())
        .setApiPath(resApi.getApiPath())
        .setApiVisitNum(0L)
        .setRspDataTagName("")
        .setReqDataTagName("")
        .setApiType("")
        .setApiName(resApi.getApiName())
        .setApiMethod(resApi.getApiMethod())
        .setDiscoverTime(resApi.getDiscoverTime())
        .setLastActiveTime(resApi.getLastActiveTime())
        .setAppId(mergedAppId)
        .setApiSrcDomain("")
        .setApiDestDomain("")
        .setApiLifeCycle(resApi.getApiLifeCycle())
        .setApiNoRepeatDataVolume(0L)
        .updateApiMaskAndHash();
    return newResApi;
  }

}
