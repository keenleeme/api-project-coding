package com.dbappsecurity.aas.module.resources.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.NumberUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.dbappsecurity.aas.module.kafka.KafkaSender;
import com.dbappsecurity.aas.module.policy.behavior.service.PolicyConfHandler;
import com.dbappsecurity.aas.module.res.api.entity.ResApiParamTask;
import com.dbappsecurity.aas.module.res.api.mapper.ResApiParamTaskMapper;
import com.dbappsecurity.aas.module.resources.entity.ApiParamConfig;
import com.dbappsecurity.aas.module.resources.entity.ResApi;
import com.dbappsecurity.aas.module.resources.entity.enums.TaskStatusEnum;
import com.dbappsecurity.aas.module.resources.handler.AccountPickHandler;
import com.dbappsecurity.aas.module.resources.merge.ResAppMergeExecutionStatusLocker;
import com.dbappsecurity.aas.module.resources.merge.ResAppMergeExecutionStatusLocker.ExecutionStatusEnum;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.ThreadPoolExecutor.CallerRunsPolicy;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * API资源异步参数化执行管理类
 *
 * @author stream.shen
 * @ClassName ResApiParamAsyncKeeper.java
 * @createTime 2025/9/18 13:49:00
 */
@Slf4j
@Component
public class ResApiParamAsyncKeeper implements Runnable {

  private final ThreadPoolExecutor resApiParamAsyncExecutor;

  private final AtomicBoolean resApiParamAsyncRunning;

  private final ResApiParamTaskMapper resApiParamTaskMapper;

  private final ResAppMergeRecordKeeper resAppMergeRecordKeeper;

  private final ResApiService resApiService;

  private final ResAppMergeExecutionStatusLocker statusLocker;

  private final KafkaSender kafkaSender;

  private final ResApiMergeLogService resApiMergeLogService;

  public ResApiParamAsyncKeeper(ResApiParamTaskMapper resApiParamTaskMapper,
      ResAppMergeRecordKeeper resAppMergeRecordKeeper, ResApiService resApiService,
      ResAppMergeExecutionStatusLocker statusLocker, KafkaSender kafkaSender,
      ResApiMergeLogService resApiMergeLogService) {
    this.resApiParamTaskMapper = resApiParamTaskMapper;
    this.resAppMergeRecordKeeper = resAppMergeRecordKeeper;
    this.resApiService = resApiService;
    this.statusLocker = statusLocker;
    this.kafkaSender = kafkaSender;
    this.resApiMergeLogService = resApiMergeLogService;
    this.resApiParamAsyncExecutor = this.buildResApiParamAsyncExecutor();
    this.resApiParamAsyncRunning = new AtomicBoolean(false);
  }

  private ThreadPoolExecutor buildResApiParamAsyncExecutor() {
    return new ThreadPoolExecutor(1,
        1,
        60,
        TimeUnit.SECONDS,
        new SynchronousQueue<>(),
        new ThreadFactoryBuilder().setNameFormat("res-api-param-async-").build(),
        new CallerRunsPolicy());
  }

  /**
   * 启动API参数化异步任务，采用定时和主动两种触发机制
   *
   * @return void
   *
   * @author stream.shen
   * @date 2025/9/19 13:34
   */
  @EventListener(ResApiParamTask.class)
  @Scheduled(fixedDelay = 30L, initialDelay = 10L, timeUnit = TimeUnit.SECONDS)
  public void ensureResApiParamAsync() {
    if (this.resApiParamAsyncRunning.get()) {
      log.trace("API资源异步参数化-参数化任务已经在执行中");
      return;
    }

    if (!this.resApiParamAsyncRunning.compareAndSet(false, true)) {
      log.trace("API资源异步参数化-参数化任务已被其他线程开启");
      return;
    }

    log.trace("API资源异步参数化-参数化任务准备开启");
    this.resApiParamAsyncExecutor.submit(this);
    log.trace("API资源异步参数化-参数化任务开启成功");
  }

  @Override
  public void run() {
    while (this.resApiParamAsyncRunning.get()) {
      boolean isLocked;
      int recordNum = 0;
      try {
        try {
          isLocked = statusLocker.setLockUtilTimeout(ExecutionStatusEnum.API_MERGE, Duration.ofMinutes(10));
        } catch (Exception e) {
          throw new RuntimeException(e);
        }
        if (!isLocked) {
          continue;
        }
        List<ResApiParamTask> resApiParamTasks;
        while (CollectionUtil.isNotEmpty(resApiParamTasks = this.getQueuingResApiParamTasks())) {
          for (ResApiParamTask paramTask : resApiParamTasks) {
            if (!this.lockResApiParam(paramTask)) {
              continue;
            }
            this.execResApiParamAsync(paramTask);
            ++recordNum;
          }
          resApiParamTasks.clear();
        }
        if(recordNum > 0){
          kafkaSender.sendMessage(PolicyConfHandler.POLICY_CONF_TOPIC,JSONObject.toJSONString(resApiParamTasks));
          kafkaSender.sendMessage(AccountPickHandler.ACCOUNT_PICK_TOPIC,JSONObject.toJSONString(resApiParamTasks));
        }
      } finally {
        this.resApiParamAsyncRunning.set(false);
        statusLocker.releaseLock(ExecutionStatusEnum.API_MERGE);
      }
    }
  }

  private void execResApiParamAsync(ResApiParamTask resApiParamTask) {
    try {
      long starTime = System.currentTimeMillis();

      // 查询当前最终的应用主键ID
      Long appId = resApiParamTask.getAppId();
      Long finalAppId = this.resAppMergeRecordKeeper.getResAppId(resApiParamTask.getAppId());

      String apiParamResultDesc = "";
      boolean mergeApiFlag = true;
      ResApi oldResApi = null;
      //查询API参数化任务来源实体类(如果查询不到说明应用合并将该数据删除新增到合并后的应用下 或者 其他API参数化操作将该数据合并到新的API下)
      if (NumberUtil.equals(appId, finalAppId)) {
        // 应用未发生合并
        log.info("API资源异步参数化-应用{}未发生合并", appId);
        //根据主键查询原始参数化任务
        oldResApi = new LambdaQueryChainWrapper<>(this.resApiService.getBaseMapper())
            .eq(ResApi::getAppId, finalAppId)
            .eq(ResApi::getApiId, resApiParamTask.getApiId())
            .one();
        if (oldResApi == null) {
          log.info("API资源异步参数化-参数化任务设置的原始API已经不存在，或被合并到其他API中，或被清理");
          apiParamResultDesc = "参数化任务设置的原始API已经不存在，或被合并到其他API中，或被清理";
        } else {
          mergeApiFlag = false;
          log.info("API资源异步参数化-成功查询到参数化任务设置的原始API");
        }
      } else {
        // 应用发生合并 查询当前应用下是否存在符合参数化的api
        log.info("API资源异步参数化-应用{}合并到{}", appId, finalAppId);
      }

      if (mergeApiFlag) {
        //判断参数化是否需合并api
        List<ApiParamConfig> oldApiParamConfig = resApiParamTask.getOldApiParamConfig();
        List<ApiParamConfig> newApiParamConfig = resApiParamTask.getNewApiParamConfig();
        if (CollectionUtil.isNotEmpty(oldApiParamConfig)) {
          // 抹除原有参数化api的参数化信息 根据老的参数化配置查询出合并后的api 并更新其参数化配置
          ResApi resApiParam = new ResApi();
          resApiParam.setApiPathSegments(resApiParamTask.getApiPathSegments())
              .setApiId(null)
              .setAppId(finalAppId.toString())
              .setApiMethod(resApiParamTask.getApiMethod())
              .setApiParamConfig(newApiParamConfig);
          //根据新的参数化配置查询出所有可被合并的API信息
          List<ResApi> resApis = this.resApiService.getTargetResApiByApiParamConfig(resApiParam)
              .stream().map(el -> el.setApiParamConfig(new ArrayList<>())).toList();
          log.info("API资源异步参数化-合并后的应用{}下共查询到{}条api根据新配置参数化设置{}可合并参数化为一条api"
              , finalAppId, CollectionUtil.size(resApis), JSONObject.toJSONString(newApiParamConfig));
          if (CollectionUtil.size(resApis) > 0) {
            ResApi resApi = resApis.getFirst();
            resApi.setApiParamConfig(newApiParamConfig);
            this.resApiService.updateById(resApi);
            List<ResApi> targetReApiList = CollectionUtil.sub(resApis, 1, resApis.size());
            Integer mergeApiCount = this.resApiService.mergeApiResFromDataBase(resApi, targetReApiList);
            if (mergeApiCount > 0) {
              // 保存API合并日志
              this.resApiMergeLogService.saveResApiMergeLog(resApi, targetReApiList);
            }
            log.info("API资源异步参数化-成功合并API{}个", mergeApiCount);
            apiParamResultDesc = "成功合并API{}个" + mergeApiCount;
          }
        }
      } else {
        oldResApi.setApiParamConfig(resApiParamTask.getNewApiParamConfig());
        this.resApiService.updateById(oldResApi);
        if(CollectionUtil.isNotEmpty(resApiParamTask.getNewApiParamConfig())){
          // 可以查询到API参数化操作的原始参数化任务，对于同一条api的多次参数化操作不做判断，
          // 每次处理只关心当时提交的参数化配置，多个参数化配置都将按照时序依次执行
          ResApi resApiParam = new ResApi();
          resApiParam.setApiPathSegments(resApiParamTask.getApiPathSegments())
              .setApiId(oldResApi.getApiId())
              .setAppId(finalAppId.toString())
              .setApiMethod(resApiParamTask.getApiMethod())
              .setApiParamConfig(resApiParamTask.getNewApiParamConfig());
          List<ResApi> targetReApiList = this.resApiService.getTargetResApiByApiParamConfig(resApiParam);
          Integer mergeApiCount = this.resApiService.mergeApiResFromDataBase(oldResApi, targetReApiList);
          if (mergeApiCount > 0) {
            // 保存API合并日志
            this.resApiMergeLogService.saveResApiMergeLog(oldResApi, targetReApiList);
          }
          log.info("API资源异步参数化-成功合并API{}个", mergeApiCount);
          apiParamResultDesc = "成功合并API"+mergeApiCount+"个";
        }
      }
      long durationTimes = System.currentTimeMillis() - starTime;
      this.markResApiParamSuccess(resApiParamTask,
          "参数化任务执行完毕，耗时" + durationTimes + "ms，" + apiParamResultDesc + "。");
    } catch (Exception e) {
      log.error("API资源异步参数化-执行API参数化任务({})异常", JSONObject.toJSONString(resApiParamTask), e);
      this.markResApiParamFailed(resApiParamTask, e.getMessage());
    }
  }

  private void markResApiParamSuccess(ResApiParamTask resApiParamTask, String execDetail) {
    resApiParamTask
        .setApiParamRunEndTime(LocalDateTime.now())
        .setApiParamRunDuration(LocalDateTimeUtil.between(resApiParamTask.getApiParamRunStartTime(),resApiParamTask.getApiParamRunEndTime()).toMillis())
        .setApiParamResultDetail(execDetail)
        .setApiParamStatus(TaskStatusEnum.EXECUTION_COMPLETED);
    try {
      this.resApiParamTaskMapper.updateById(resApiParamTask);
    } catch (Exception e) {
      log.error("API资源异步参数化-无法将API参数化任务({})状态标记为成功，忽略该任务",
          resApiParamTask.getApiParamTaskId(), e);
    }
  }

  private void markResApiParamFailed(ResApiParamTask resApiParamTask, String reason) {
    resApiParamTask
        .setApiParamRunEndTime(LocalDateTime.now())
        .setApiParamRunDuration(LocalDateTimeUtil.between(resApiParamTask.getApiParamRunStartTime(),resApiParamTask.getApiParamRunEndTime()).toMillis())
        .setApiParamResultDetail(reason)
        .setApiParamStatus(TaskStatusEnum.EXECUTION_FAILED);
    try {
      this.resApiParamTaskMapper.updateById(resApiParamTask);
    } catch (Exception e) {
      log.error("API资源异步参数化-无法将API参数化任务({})状态标记为失败，忽略该任务",
          resApiParamTask.getApiParamTaskId(), e);
    }
  }

  private boolean lockResApiParam(ResApiParamTask resApiParamTask) {
    boolean lockSuccess;
    LocalDateTime startTime = LocalDateTime.now();
    try {
      lockSuccess = new LambdaUpdateChainWrapper<>(this.resApiParamTaskMapper)
          .set(ResApiParamTask::getApiParamStatus, TaskStatusEnum.EXECUTING)
          .set(ResApiParamTask::getApiParamRunStartTime, startTime)
          .eq(ResApiParamTask::getApiParamTaskId, resApiParamTask.getApiParamTaskId())
          .eq(ResApiParamTask::getApiParamStatus, TaskStatusEnum.TO_BE_EXECUTED)
          .update();
    } catch (Exception e) {
      log.error("API资源异步参数化-锁定API参数化任务({})状态为执行中中异常", JSONObject.toJSONString(resApiParamTask),
          e);
      lockSuccess = false;
    }
    log.debug("API资源异步参数化-已完成API参数化任务任务{}的锁定，结果{}", resApiParamTask.getApiParamTaskId(),
        lockSuccess);

    if (lockSuccess) {
      resApiParamTask.setApiParamRunStartTime(startTime);
      resApiParamTask.setApiParamStatus(TaskStatusEnum.EXECUTING);
    }
    return lockSuccess;
  }

  private List<ResApiParamTask> getQueuingResApiParamTasks() {
    List<ResApiParamTask> resApiParamTasks;
    try {
      resApiParamTasks = new LambdaQueryChainWrapper<>(this.resApiParamTaskMapper)
          .eq(ResApiParamTask::getApiParamStatus, TaskStatusEnum.TO_BE_EXECUTED)
          .orderBy(true, true, ResApiParamTask::getApiParamSubmitTime)
          .last(" LIMIT 3")
          .list();
    } catch (Exception e) {
      log.error("API资源异步参数化-获取任务异常", e);
      resApiParamTasks = CollectionUtil.newArrayList();
    }
    return resApiParamTasks;
  }

}
