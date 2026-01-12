package com.dbappsecurity.aas.module.resources.task;

import com.dbappsecurity.aas.module.resources.merge.ResAppMergeExecutionStatusLocker;
import com.dbappsecurity.aas.module.resources.merge.ResAppMergeExecutionStatusLocker.ExecutionStatusEnum;
import com.dbappsecurity.aas.module.schedule.core.IScheduledJob;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 应用自动合并定时任务
 *
 * @author stream.shen
 * @ClassName AppAutoMergeJob.java
 * @createTime 2023/8/29 13:49:00
 */
@Slf4j
@Component
public class AppAutoMergeJob implements IScheduledJob {

  private static final AtomicBoolean APP_AUTO_MERGE_JOB_SINGLETON_EXECUTION_LOCK = new AtomicBoolean(true);

  private final List<IAppAutoMergePolicy> appAutoMergePolicies;

  private final ResAppMergeExecutionStatusLocker statusLocker;


  public AppAutoMergeJob(
      List<IAppAutoMergePolicy> appAutoMergePolicies,
      ResAppMergeExecutionStatusLocker statusLocker) {
    this.appAutoMergePolicies = appAutoMergePolicies;
    this.statusLocker = statusLocker;
  }

  @Override
  public void exec() throws InterruptedException {
    log.info("应用自动合并定时任务 开始");
    statusLocker.setLock(ExecutionStatusEnum.APP_MERGE);
    try{
      for (IAppAutoMergePolicy policy : appAutoMergePolicies) {
        policy.exec();
      }
    }finally {
      statusLocker.releaseLock(ExecutionStatusEnum.APP_MERGE);
    }
    log.info("应用自动合并定时任务 结束");
  }

  @Override
  public AtomicBoolean getSingletonExecutionLock() {
    return APP_AUTO_MERGE_JOB_SINGLETON_EXECUTION_LOCK;
  }

  @Override
  public void dataDeal(Map<String, Object> data) {
  }

}
