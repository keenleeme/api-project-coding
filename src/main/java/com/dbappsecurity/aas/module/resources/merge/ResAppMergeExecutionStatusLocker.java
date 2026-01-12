package com.dbappsecurity.aas.module.resources.merge;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.thread.ThreadUtil;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;

import java.time.Duration;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 应用合并单例执行操作锁
 *
 * @author stream.shen
 * @ClassName ResAppMergeSingleLocker.java
 * @createTime 2023/8/31 20:17:00
 */
@Slf4j
@Component
public class ResAppMergeExecutionStatusLocker {

  @Getter
  private final AtomicReference<Set<ExecutionStatusEnum>> currExecutionStatusLock = new AtomicReference<>(
      new HashSet<>());

  public void setLock(ExecutionStatusEnum statusEnum) {
    AtomicBoolean isSuccessSetStatus = new AtomicBoolean(false);
    this.currExecutionStatusLock.getAndAccumulate(CollectionUtil.newHashSet(statusEnum), (l, r) -> {
      if (CollectionUtil.isEmpty(l)) {
        isSuccessSetStatus.set(true);
        return r;
      }
      return l;
    });
    if (isSuccessSetStatus.get()) {
      log.debug("应用合并-执行状态锁-开始执行{}", statusEnum.getValue());
    } else {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.APP_MERGE, "1",
          this.currExecutionStatusLock.get().stream().map(ExecutionStatusEnum::getValue)
              .collect(Collectors.joining("、")));
    }
  }

  public boolean setLockUtilTimeout(ExecutionStatusEnum statusEnum, Duration waitTime){
    long startTime = System.currentTimeMillis();
    long endTime = startTime + waitTime.toMillis();
    boolean isLocked = false;

    while (System.currentTimeMillis() < endTime && !isLocked) {
      AtomicBoolean isSuccessSetStatus = new AtomicBoolean(false);
      this.currExecutionStatusLock.getAndAccumulate(CollectionUtil.newHashSet(statusEnum), (l, r) -> {
        if (CollectionUtil.isEmpty(l)) {
          isSuccessSetStatus.set(true);
          return r;
        }
        return l;
      });

      if (isSuccessSetStatus.get()) {
        log.debug("应用合并-执行状态锁-开始执行{}", statusEnum.getValue());
        isLocked = true;
      } else {
        ThreadUtil.sleep(100);
      }
    }

    return isLocked;
  }

  public void releaseLock(ExecutionStatusEnum statusEnum) {
    this.currExecutionStatusLock.accumulateAndGet(CollectionUtil.newHashSet(statusEnum), (l, r) -> {
      l.removeAll(r);
      return l;
    });
    log.debug("应用合并-执行状态锁-结束执行{}", statusEnum.getValue());
  }

  /**
   * 程序执行状态枚举
   */
  @AllArgsConstructor
  public enum ExecutionStatusEnum {
    API_MERGE("API合并"),
    APP_MERGE("APP合并"),
    RESOURCE_FILTER("资产过滤"),
    ALL_RESOURCE_LIFE_CYCLE("全部资产生命周期"),
    APP_LIFE_CYCLE("应用生命周期"),
    API_LIFE_CYCLE("API生命周期"),
    ACCOUNT_LIFE_CYCLE("账号生命周期"),
    FILE_LIFE_CYCLE("文件生命周期"),
    RISK_BEHAVIOR_BATCH_HANDLE("行为风险");
    @Getter
    private final String value;
  }

}
