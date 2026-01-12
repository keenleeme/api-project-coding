package com.dbappsecurity.aas.module.resources.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.dbappsecurity.aas.event.EventPublisher;
import com.dbappsecurity.aas.event.ResAppMergeAccountEndEvent;
import com.dbappsecurity.aas.event.ResAppMergeAccountStartEvent;
import com.dbappsecurity.aas.event.ResAppMergeCkSyncEvent;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.kafka.KafkaSender;
import com.dbappsecurity.aas.module.policy.behavior.service.PolicyConfHandler;
import com.dbappsecurity.aas.module.res.app.entity.AppMergeTaskConfig;
import com.dbappsecurity.aas.module.res.app.entity.ResAppMergeTask;
import com.dbappsecurity.aas.module.res.app.mapper.ResAppMergeTaskMapper;
import com.dbappsecurity.aas.module.resources.entity.ResApp;
import com.dbappsecurity.aas.module.resources.entity.ResAppMergeBO;
import com.dbappsecurity.aas.module.resources.entity.enums.TaskStatusEnum;
import com.dbappsecurity.aas.module.resources.handler.AccountPickHandler;
import com.dbappsecurity.aas.module.resources.mapper.ResAppMergeRecordLogMapper;
import com.dbappsecurity.aas.module.resources.merge.ResAppMergeExecutionStatusLocker;
import com.dbappsecurity.aas.module.resources.merge.ResAppMergeExecutionStatusLocker.ExecutionStatusEnum;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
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
 * @ClassName ResAppMergeAsyncKeeper.java
 * @createTime 2025/9/18 13:49:00
 */
@Slf4j
@Component
public class ResAppMergeAsyncKeeper implements Runnable {

  private final ResAppService resAppService;

  private final ResAppMergeRecordLogMapper resAppMergeRecordLogMapper;

  private final ThreadPoolExecutor resAppMergeAsyncExecutor;

  private final AtomicBoolean resAppMergeAsyncRunning;

  private final ResAppMergeTaskMapper resAppMergeTaskMapper;

  private final ResAppMergeExecutionStatusLocker statusLocker;

  private final KafkaSender kafkaSender;

  public ResAppMergeAsyncKeeper(ResAppService resAppService,
      ResAppMergeRecordLogMapper resAppMergeRecordLogMapper, ResAppMergeTaskMapper resAppMergeTaskMapper,
      ResAppMergeExecutionStatusLocker statusLocker,
      KafkaSender kafkaSender) {
    this.resAppService = resAppService;
    this.resAppMergeRecordLogMapper = resAppMergeRecordLogMapper;
    this.resAppMergeTaskMapper = resAppMergeTaskMapper;
    this.statusLocker = statusLocker;
    this.kafkaSender = kafkaSender;
    this.resAppMergeAsyncExecutor = this.buildResAppMergeAsyncExecutor();
    this.resAppMergeAsyncRunning = new AtomicBoolean(false);
  }

  private ThreadPoolExecutor buildResAppMergeAsyncExecutor() {
    return new ThreadPoolExecutor(1,
        1,
        60,
        TimeUnit.SECONDS,
        new SynchronousQueue<>(),
        new ThreadFactoryBuilder().setNameFormat("res-app-merge-async-").build(),
        new CallerRunsPolicy());
  }

  /**
   * 启动APP合并异步任务，采用定时和主动两种触发机制
   *
   * @return void
   *
   * @author stream.shen
   * @date 2025/9/19 13:34
   */
  @EventListener(ResAppMergeTask.class)
  @Scheduled(fixedDelay = 30L, initialDelay = 10L, timeUnit = TimeUnit.SECONDS)
  public void ensureResAppMergeAsync() {
    if (this.resAppMergeAsyncRunning.get()) {
      log.trace("APP资源异步合并-合并任务已经在执行中");
      return;
    }

    if (!this.resAppMergeAsyncRunning.compareAndSet(false, true)) {
      log.trace("APP资源异步合并-合并任务已被其他线程开启");
      return;
    }

    log.trace("APP资源异步合并-合并任务准备开启");
    this.resAppMergeAsyncExecutor.submit(this);
    log.trace("APP资源异步合并-合并任务开启成功");
  }

  @Override
  public void run() {
    while (this.resAppMergeAsyncRunning.get()) {
      boolean isLocked;
      int recordNum = 0;
      try {
        try {
          isLocked = statusLocker.setLockUtilTimeout(ExecutionStatusEnum.APP_MERGE, Duration.ofMinutes(10));
        } catch (Exception e) {
          throw new RuntimeException(e);
        }
        if (!isLocked) {
          continue;
        }
        List<ResAppMergeTask> resAppMergeTasks;
        while (CollectionUtil.isNotEmpty(resAppMergeTasks = this.getQueuingResAppMergeTasks())) {
          for (ResAppMergeTask paramTask : resAppMergeTasks) {
            if (!this.lockResAppMerge(paramTask)) {
              continue;
            }
            this.execResAppMergeAsync(paramTask);
            ++recordNum;
          }
          resAppMergeTasks.clear();
        }
        if (recordNum > 0) {
          kafkaSender.sendMessage(PolicyConfHandler.POLICY_CONF_TOPIC, JSONObject.toJSONString(resAppMergeTasks));
          kafkaSender.sendMessage(AccountPickHandler.ACCOUNT_PICK_TOPIC, JSONObject.toJSONString(resAppMergeTasks));
          kafkaSender.sendMessage(LlmAuditConfHandler.LLM_AUDIT_CONF_TOPIC, JSONObject.toJSONString(resAppMergeTasks));
        }
      } finally {
        this.resAppMergeAsyncRunning.set(false);
        statusLocker.releaseLock(ExecutionStatusEnum.APP_MERGE);
      }
    }
  }

  private void execResAppMergeAsync(ResAppMergeTask resAppMergeTask) {
    ResAppMergeBO resAppMergeBO;
    try {
      long starTime = System.currentTimeMillis();
      boolean mergeAppFlag = true;
      String appMergeResultDesc = "";
      AppMergeTaskConfig appMergeTaskConfig = resAppMergeTask.getAppMergeTaskConfig();
      String appDomain = appMergeTaskConfig.getAppDomain();
      String appName = appMergeTaskConfig.getAppName();
      List<String> toBeMergedAppIds = appMergeTaskConfig.getToBeMergedAppIds();

      //查询出所有被合并后的应用主键ID，获取当前数据下的需要被合并的所有的应用主键ID
      List<String> finalToBeMergedAppIds = this.resAppMergeRecordLogMapper.findFinalMergeAppIds(toBeMergedAppIds);

      if (CollectionUtil.isEmpty(finalToBeMergedAppIds)) {
        //为空说明应用不存在已经被合并的情况
        finalToBeMergedAppIds.addAll(toBeMergedAppIds);
        appMergeResultDesc +=
            "原始配置应用合并主键ID-" + JSONObject.toJSONString(finalToBeMergedAppIds) + "未产生应用合并。";
      } else {
        //非空说明应用存在已经被合并的情况
        //需要找出已经被合并的应用主键ID并剔除
        List<String> currentExistsAppIds = new LambdaQueryChainWrapper<>(this.resAppService.getBaseMapper())
            .select(ResApp::getAppId)
            .in(ResApp::getAppId, toBeMergedAppIds)
            .list().stream().map(ResApp::getAppId).toList();
        List<String> mergedAppIds = CollectionUtil.subtractToList(toBeMergedAppIds, currentExistsAppIds);
        log.info("APP资源异步合并-原始配置合并应用主键ID-{}中{}已经被合并为新应用-{}",
            JSONObject.toJSONString(toBeMergedAppIds), JSONObject.toJSONString(mergedAppIds),
            JSONObject.toJSONString(finalToBeMergedAppIds));
        appMergeResultDesc +=
            "原始配置合并应用主键ID-" + JSONObject.toJSONString(toBeMergedAppIds) + "中" + JSONObject.toJSONString(
                mergedAppIds) + "已经被合并为新应用-" + JSONObject.toJSONString(finalToBeMergedAppIds) + "。";
        finalToBeMergedAppIds.addAll(toBeMergedAppIds);
        finalToBeMergedAppIds = CollectionUtil.subtractToList(finalToBeMergedAppIds, mergedAppIds);
      }

      if (CollectionUtil.size(finalToBeMergedAppIds) <= 1) {
        log.info("APP资源异步合并-最终需要合并应用数量小于等于1，无法再次执行合并，退出程序");
        appMergeResultDesc += "最终需要合并应用数量小于等于1，无法再次执行合并，退出程序。";
        mergeAppFlag = false;
      }

      Long count = new LambdaQueryChainWrapper<>(this.resAppService.getBaseMapper())
          .eq(ResApp::getAppDomain, appDomain)
          .notIn(ResApp::getAppId, finalToBeMergedAppIds)
          .count();

      if (count > 0) {
        log.info("APP资源异步合并-数据库中存在应用域名为-{}的相同应用，无法执行，退出程序", appDomain);
        appMergeResultDesc += "数据库中存在应用域名为-" + appDomain + "的相同应用，无法执行，退出程序。";
        mergeAppFlag = false;
      }

      if (mergeAppFlag) {
        Set<String> appIdSet = CollectionUtil.newHashSet(finalToBeMergedAppIds);
        ResApp resApp = new LambdaQueryChainWrapper<>(this.resAppService.getBaseMapper())
            .select(ResApp::getAppName)
            .in(ResApp::getAppId, appIdSet)
            .orderByDesc(ResApp::getAppVisitNum)
            .list().getFirst();
        //1.应用合并
        resAppMergeBO = this.resAppService.mergeResApp(resApp.getAppName(), appName, appDomain,
            appIdSet);
        if (resAppMergeBO == null) {
          //应用手动合并的场景下，如果是界面操作，则肯定至少2个应用，且域名不为空。如果出现应用合并校验不通过，则一定不是界面操作
          throw ServiceExceptionUtil.buildException(ExceptionEnum.APP_MERGE, "3");
        }
        //2.API合并
        this.resAppService.mergeResApi(resAppMergeBO, appIdSet);
        //URL合并
        this.resAppService.mergeResUrl(resAppMergeBO.getAppId(), appIdSet);
        //3.账号合并
        try {
          //让这些应用的账号暂时不要新增
          EventPublisher.publishEvent(new ResAppMergeAccountStartEvent(appIdSet, resAppMergeBO.getAppId()));
          this.resAppService.mergeResAccount(resAppMergeBO.getAppId(), appIdSet);
        } finally {
          //让这些应用的账号可以继续新增
          EventPublisher.publishEvent(new ResAppMergeAccountEndEvent(appIdSet, resAppMergeBO.getAppId()));
        }
        //4.文件合并
        this.resAppService.mergeResFile(resAppMergeBO.getAppId(), appIdSet);

        //推送用于CK数据同步的应用合并触发事件
        EventPublisher.publishEvent(new ResAppMergeCkSyncEvent(CollectionUtil.newArrayList(resAppMergeBO.getAppIdSet()),
            resAppMergeBO.getAppId()));

      }
      long durationTimes = System.currentTimeMillis() - starTime;
      this.markResAppMergeSuccess(resAppMergeTask,
          "合并任务执行完毕，耗时" + durationTimes + "ms，" + appMergeResultDesc);
    } catch (Exception e) {
      log.error("APP资源异步合并-执行APP合并任务({})异常", JSONObject.toJSONString(resAppMergeTask), e);
      this.markResAppMergeFailed(resAppMergeTask, e.getMessage());
    }
  }

  private void markResAppMergeSuccess(ResAppMergeTask resAppMergeTask, String execDetail) {
    resAppMergeTask
        .setAppMergeRunEndTime(LocalDateTime.now())
        .setAppMergeRunDuration(LocalDateTimeUtil.between(resAppMergeTask.getAppMergeRunStartTime(),
            resAppMergeTask.getAppMergeRunEndTime()).toMillis())
        .setAppMergeResultDetail(execDetail)
        .setAppMergeStatus(TaskStatusEnum.EXECUTION_COMPLETED);
    try {
      this.resAppMergeTaskMapper.updateById(resAppMergeTask);
    } catch (Exception e) {
      log.error("API资源异步参数化-无法将API参数化任务({})状态标记为成功，忽略该任务",
          resAppMergeTask.getAppMergeTaskId(), e);
    }
  }

  private void markResAppMergeFailed(ResAppMergeTask resAppMergeTask, String reason) {
    resAppMergeTask
        .setAppMergeRunEndTime(LocalDateTime.now())
        .setAppMergeRunDuration(LocalDateTimeUtil.between(resAppMergeTask.getAppMergeRunStartTime(),
            resAppMergeTask.getAppMergeRunEndTime()).toMillis())
        .setAppMergeResultDetail(reason)
        .setAppMergeStatus(TaskStatusEnum.EXECUTION_FAILED);
    try {
      this.resAppMergeTaskMapper.updateById(resAppMergeTask);
    } catch (Exception e) {
      log.error("API资源异步参数化-无法将API参数化任务({})状态标记为失败，忽略该任务",
          resAppMergeTask.getAppMergeTaskId(), e);
    }
  }

  private boolean lockResAppMerge(ResAppMergeTask resAppMergeTask) {
    boolean lockSuccess;
    LocalDateTime startTime = LocalDateTime.now();
    try {
      lockSuccess = new LambdaUpdateChainWrapper<>(this.resAppMergeTaskMapper)
          .set(ResAppMergeTask::getAppMergeStatus, TaskStatusEnum.EXECUTING)
          .set(ResAppMergeTask::getAppMergeRunStartTime, startTime)
          .eq(ResAppMergeTask::getAppMergeTaskId, resAppMergeTask.getAppMergeTaskId())
          .eq(ResAppMergeTask::getAppMergeStatus, TaskStatusEnum.TO_BE_EXECUTED)
          .update();
    } catch (Exception e) {
      log.error("APP资源异步合并-锁定APP合并任务({})状态为执行中异常", JSONObject.toJSONString(resAppMergeTask),
          e);
      lockSuccess = false;
    }
    log.debug("APP资源异步合并-已完成APP合并任务{}的锁定，结果{}", resAppMergeTask.getAppMergeTaskId(),
        lockSuccess);

    if (lockSuccess) {
      resAppMergeTask.setAppMergeRunStartTime(startTime);
      resAppMergeTask.setAppMergeStatus(TaskStatusEnum.EXECUTING);
    }
    return lockSuccess;
  }

  private List<ResAppMergeTask> getQueuingResAppMergeTasks() {
    List<ResAppMergeTask> resAppMergeTasks;
    try {
      resAppMergeTasks = new LambdaQueryChainWrapper<>(this.resAppMergeTaskMapper)
          .eq(ResAppMergeTask::getAppMergeStatus, TaskStatusEnum.TO_BE_EXECUTED)
          .orderBy(true, true, ResAppMergeTask::getAppMergeSubmitTime)
          .last(" LIMIT 3")
          .list();
    } catch (Exception e) {
      log.error("APP资源异步合并-获取任务异常", e);
      resAppMergeTasks = CollectionUtil.newArrayList();
    }
    return resAppMergeTasks;
  }

}
