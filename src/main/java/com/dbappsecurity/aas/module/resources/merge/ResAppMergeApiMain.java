package com.dbappsecurity.aas.module.resources.merge;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.thread.ThreadFactoryBuilder;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.dbappsecurity.aas.event.EventPublisher;
import com.dbappsecurity.aas.event.ResAppMergeApiEndEvent;
import com.dbappsecurity.aas.event.ResAppMergeApiStartEvent;
import com.dbappsecurity.aas.module.resources.entity.ResApi;
import com.dbappsecurity.aas.module.resources.service.ResApiService;
import com.lmax.disruptor.EventHandler;
import com.lmax.disruptor.LiteTimeoutBlockingWaitStrategy;
import com.lmax.disruptor.RingBuffer;
import com.lmax.disruptor.dsl.Disruptor;
import com.lmax.disruptor.dsl.ProducerType;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * 应用合并-API合并主逻辑
 *
 * @author stream.shen
 * @ClassName ResAppMergeApiMain.java
 * @createTime 2023/8/22 17:40:00
 */
@Slf4j
@Component
@Accessors(chain = true)
public class ResAppMergeApiMain {

  /**
   * 正在从数据库中读取数据标识
   */
  private final AtomicBoolean dataProducingFlag;

  /**
   * 正在执行API合并标识
   */
  private final AtomicBoolean executingFlag;

  /**
   * 需要被合并的应用主键ID集合
   */
  private final Set<String> toBeMergedAppIdSet;

  /**
   * 合并后的应用主键ID
   */
  private String mergedAppId;

  private final ResApiService resApiService;

  private RingBuffer<ResApi> resApiRingBuffer;

  private Disruptor<ResApi> resAppMergeApiTaskDisruptor;

  private ResAppMergeApiCacheHolder resAppMergeApiCacheHolder;

  public ResAppMergeApiMain(ResApiService resApiService) {
    this.dataProducingFlag = new AtomicBoolean(false);
    this.executingFlag = new AtomicBoolean(false);
    this.toBeMergedAppIdSet = new HashSet<>();
    this.resApiService = resApiService;
  }

  public void merge(String mergedAppId, Set<String> mergedAppIpPortSet, Set<String> toBeMergedAppIdSet) {
    //发布应用合并期间的API合并开始事件，API匹配逻辑此时会锁定这些应用，不会走新增API的逻辑。外层的锁保证了这里不会多线程同时调用
    EventPublisher.publishEvent(new ResAppMergeApiStartEvent(toBeMergedAppIdSet, mergedAppId));
    try {
      if (this.executingFlag.compareAndSet(false, true)) {
        log.info("应用合并-API合并-开始");
        this.setParameters(mergedAppId, mergedAppIpPortSet, toBeMergedAppIdSet);
        this.buildResAppMergeApiTaskDisruptor();
        this.resAppMergeApiTaskDisruptor.start();
        this.dataProducer();
        this.resAppMergeApiTaskDisruptor.shutdown(1, TimeUnit.DAYS);
        log.info("应用合并-API合并-结束");
      } else {
        log.info("应用合并-API合并-已有执行任务正在执行，忽略本次合并请求");
      }
    }catch (Exception e){
      log.warn("应用合并-API合并-异常",e);
    }finally {
      if(ObjectUtil.isNotNull(this.resAppMergeApiCacheHolder)){
        //TODO 从开始合并到现在，如果这些API有入库，则更新的这部分将会丢失，待未来考虑锁定
        this.resAppMergeApiCacheHolder.sinkAllResAppMergeApiCache();
      }
      this.clearParameters();
      this.executingFlag.set(false);
      //发布应用合并期间的API合并结束事件，API匹配逻辑此时会解锁这些应用。外层的锁保证了这里不会多线程同时调用
      EventPublisher.publishEvent(new ResAppMergeApiEndEvent(toBeMergedAppIdSet, mergedAppId));
    }

  }

  private void clearParameters() {
    log.info("应用合并-API合并-清空合并相关参数 开始");
    this.toBeMergedAppIdSet.clear();
    this.resAppMergeApiCacheHolder = null;
    this.mergedAppId = StringPool.EMPTY;
    this.resAppMergeApiTaskDisruptor = null;
    this.resApiRingBuffer = null;
    log.info("应用合并-API合并-清空合并相关参数 结束");
  }

  private void setParameters(String mergedAppId, Set<String> mergedAppIpPortSet, Set<String> toBeMergedAppIdSet) {

    if(CharSequenceUtil.isBlank(mergedAppId)){
      throw new RuntimeException("合并后的应用主键ID不能为空，忽略执行");
    }

    if(CollectionUtil.size(mergedAppIpPortSet) <= 1){
      throw new RuntimeException("待合并应用IP端口集合不能小于等于1，忽略执行");
    }

    if(CollectionUtil.size(toBeMergedAppIdSet) <= 1){
      throw new RuntimeException("待合并应用主键数量去重后不能小于等于1，忽略执行");
    }

    this.mergedAppId = mergedAppId;
    this.toBeMergedAppIdSet.addAll(toBeMergedAppIdSet);
    this.resAppMergeApiCacheHolder = new ResAppMergeApiCacheHolder(this.mergedAppId, mergedAppIpPortSet);
  }

  private void buildResAppMergeApiTaskDisruptor() {
    log.info("应用合并-API合并-构建合并API消费队列 开始");
    ResAppMergeApiExceptionHandler exceptionHandler = new ResAppMergeApiExceptionHandler();
    ThreadFactory threadFactory = new ThreadFactoryBuilder()
        .setNamePrefix("res-app-merge-api-task-disruptor-thread-pool-")
        .setUncaughtExceptionHandler(exceptionHandler)
        .setDaemon(false)
        .build();

    this.resAppMergeApiTaskDisruptor = new Disruptor<>(ResApi::new, 2048, threadFactory,
        ProducerType.SINGLE, new LiteTimeoutBlockingWaitStrategy(1,
        TimeUnit.MINUTES));
    this.resApiRingBuffer = this.resAppMergeApiTaskDisruptor.getRingBuffer();
    this.resAppMergeApiTaskDisruptor.setDefaultExceptionHandler(exceptionHandler);

    EventHandler<ResApi>[] apiTaskHandlers = new EventHandler[2];
    Arrays.fill(apiTaskHandlers, new ResAppMergeApiHandler(mergedAppId, resAppMergeApiCacheHolder));
    this.resAppMergeApiTaskDisruptor.handleEventsWith(apiTaskHandlers);
    log.info("应用合并-API合并-构建合并API消费队列 结束");
  }

  /**
   * 根据appIds从数据库中加载所有配置过合并参数的api TODO：这里是否可以保存先消费化简的数据
   *
   * @return java.lang.Long
   *
   * @author stream.shen
   * @date 2023/8/22 17:55
   */
  private Long dataProducer() {
    log.info("应用合并-API合并-从数据库中加载待合并的API 开始");
    this.dataProducingFlag.set(true);
    long apiTotalCount = 0L;
    long pageSize = 1000;
    List<ResApi> apiList;
    try {
      //查询所有已经存在配置信息的api
      for (String appId : this.toBeMergedAppIdSet) {
        long maxId = Long.MIN_VALUE;
        while (!(apiList = this.fastListResApiPage(pageSize, maxId, appId,true)).isEmpty()) {
          for (ResApi resApi : apiList) {
            String apiId = resApi.getApiId();
            long apiIdLong = Long.parseLong(apiId);
            maxId = Math.max(maxId, apiIdLong);
            this.pushData(resApi);
            ++apiTotalCount;
          }
        }
      }

      log.info("应用合并-API合并-从数据库中共计查询到{}条参数API",apiTotalCount);

      //查询所有不存在配置信息的api
      for (String appId : this.toBeMergedAppIdSet) {
        long maxId = Long.MIN_VALUE;
        while (!(apiList = this.fastListResApiPage(pageSize, maxId, appId,false)).isEmpty()) {
          for (ResApi resApi : apiList) {
            String apiId = resApi.getApiId();
            long apiIdLong = Long.parseLong(apiId);
            maxId = Math.max(maxId, apiIdLong);
            this.pushData(resApi);
            ++apiTotalCount;
          }
        }
      }
    }catch (Exception e){
      log.warn("应用合并-API合并-从数据读取数据异常",e);
    }finally {
      this.dataProducingFlag.set(false);
    }

    log.info("应用合并-API合并-从数据库中加载待合并的API 结束，共计查询到{}条API", apiTotalCount);
    return apiTotalCount;
  }

  /**
   * 推送API资产到消费队列
   *
   * @param resApi API资产实例
   *
   * @return void
   *
   * @author stream.shen
   * @date 2023/8/22 18:24
   */
  private void pushData(ResApi resApi) {
    long sequence = this.resApiRingBuffer.next();
    try {
      ResApi event = this.resApiRingBuffer.get(sequence);
      event.clear();
      BeanUtil.copyProperties(resApi, event);
      event.resetProcessState();
    } finally {
      this.resApiRingBuffer.publish(sequence);
    }
  }

  /**
   * 快速拉取API资源分页
   *
   * @param pageSize             每页大小
   * @param fromId               筛选条件：大于此ID
   * @param appId                筛选条件：应用主键ID
   * @param isWithApiParamConfig 筛选条件：是否查询有合并配置的API true-带有合并配置 false-不带有合并配置
   *
   * @return java.util.List<com.dbappsecurity.aas.module.resources.entity.ResApi>
   *
   * @author stream.shen
   * @date 2023/8/22 19:38
   */
  private List<ResApi> fastListResApiPage(long pageSize, long fromId, String appId, boolean isWithApiParamConfig) {
    QueryWrapper<ResApi> queryWrapper = new QueryWrapper<ResApi>()
        .gt(ResApi.API_ID, fromId)
        // .in(ResApi.API_ID,CharSequenceUtil.split("1692392550524608513,1695845383928512512",","))
        .eq(ResApi.APP_ID, appId);

    if(isWithApiParamConfig){
      queryWrapper.and(el->el.ne(ResApi.API_PARAM_CONFIG,"[]")).and(el->el.isNotNull(ResApi.API_PARAM_CONFIG));
    }else {
      queryWrapper.and(el->el.eq(ResApi.API_PARAM_CONFIG,"[]").or().isNull(ResApi.API_PARAM_CONFIG));
    }

    queryWrapper.orderByAsc(ResApi.API_ID).last(" LIMIT " + pageSize);
    return this.resApiService.list(queryWrapper);
  }

  // @Order(EventListenerOrders.CLOSE_SINK_ALL_RES)
  @EventListener(ContextClosedEvent.class)
  public void onShutdown() {
    //等待所有的消费数据从数据库读取完毕
    while (this.dataProducingFlag.get());
    if(this.resAppMergeApiTaskDisruptor != null){
      //等到所有的数据从队列中消费完毕
      this.resAppMergeApiTaskDisruptor.shutdown();
    }
    if(this.resAppMergeApiCacheHolder != null){
      //所有API合并缓存入库
      this.resAppMergeApiCacheHolder.sinkAllResAppMergeApiCache();
    }
  }

}
