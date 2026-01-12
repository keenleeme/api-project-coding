package com.dbappsecurity.aas.module.data.task;

import cn.hutool.core.collection.ConcurrentHashSet;
import cn.hutool.core.thread.ThreadFactoryBuilder;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.config.DataManageConfig;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceException;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.data.entity.DataPartition;
import com.dbappsecurity.aas.module.data.entity.DataTask;
import com.dbappsecurity.aas.module.data.entity.DataTaskStatusEnum;
import com.dbappsecurity.aas.module.data.entity.DataTaskTypeEnum;
import com.dbappsecurity.aas.module.data.service.DataPartitionService;
import com.dbappsecurity.aas.module.data.service.DataTaskService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.ThreadPoolExecutor.AbortPolicy;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 数据维护任务调度服务
 *
 * @author spike.wang
 * @ClassName DataTaskDispatchService.java
 * @createTime 2022/7/29 9:44:00
 */
@Slf4j
@Component
public class DataTaskDispatchService {


  private final DataTaskService dataTaskService;

  private final DataPartitionService dataPartitionService;

  private final DataTaskExecutorRegistry dataTaskExecutorRegistry;

  /**
   * 当前正在执行中的分区ID集合，用于拉取任务时进行过滤
   */
  private final Set<String> runningPartitionIdSet;

  /**
   * 当前正在执行汇总的任务类型集合，用于拉取任务时进行过滤
   */
  private final Set<DataTaskTypeEnum> runningTaskTypeSet;

  /**
   * 数据维护任务执行的线程池
   */
  private final ThreadPoolExecutor taskThreadPool;

  /**
   * 数据任务运行中的状态集合的锁，因为有两个集合都在读写，避免不同步的问题
   */
  private final ReentrantLock runningTaskTypeLock;


  public DataTaskDispatchService(DataTaskService dataTaskService, DataPartitionService dataPartitionService,
      AppConfig appConfig, DataTaskExecutorRegistry dataTaskExecutorRegistry) {
    this.dataTaskService = dataTaskService;
    this.dataPartitionService = dataPartitionService;
    this.dataTaskExecutorRegistry = dataTaskExecutorRegistry;

    DataManageConfig dataManageConfig = appConfig.getDataManage();

    //通知执行的线程数量
    Integer taskThreadCount = dataManageConfig.getTaskThreadCount();

    this.runningPartitionIdSet = new ConcurrentHashSet<>(taskThreadCount);
    this.runningTaskTypeSet = new ConcurrentHashSet<>(taskThreadCount);

    ThreadFactory threadFactory = ThreadFactoryBuilder.create()
        .setNamePrefix("data-manage-task-")
        .build();
    //构建任务执行线程池，核心线程数为0，一般情况下绝大部分时间都不会有任务在执行，所以不需要有个线程常驻
    this.taskThreadPool = new ThreadPoolExecutor(0, taskThreadCount, 60, TimeUnit.SECONDS,
        new SynchronousQueue<>(), threadFactory,
        //线程池的拒绝策略为直接抛异常拒绝，这样可以在下面开启线程时直接拒绝掉多余的线程
        new AbortPolicy());
    this.runningTaskTypeLock = new ReentrantLock();
  }


  /**
   * 开启执行线程，如果线程池已满则直接忽略。
   *
   * 每次当有数据任务创建时都会执行一次，且每分钟也都会执行一次，1分钟一次是补偿机制，解决人工改表问题和线程并发执行导致任务未扫到的问题
   *
   * @author spike.wang
   * @date 2022/8/8 21:30
   */
  @EventListener(DataTask.class)
  @Scheduled(fixedDelay = 1L, timeUnit = TimeUnit.MINUTES, initialDelay = 1L)
  public void startIfNeed() {
    log.debug("正在开启数据维护线程");
    try {
      this.taskThreadPool.execute(this::scanLoop);
      log.debug("数据维护线程已开启");
    } catch (RejectedExecutionException e) {
      log.debug("数据维护线程已在运行中，无需重复开启");
    } catch (Exception e) {
      log.warn("数据维护线程开启失败", e);
    }
  }

  /**
   * 任务扫描执行主循环，持续扫描任务，扫到任务则开始执行，然后进入下一个循环
   *
   * @author spike.wang
   * @date 2022/8/8 21:32
   */
  public void scanLoop() {
    DataTask dataTask;
    while ((dataTask = this.fetchUnProcessedTask()) != null) {
      try {
        //锁定并派发任务
        boolean lockSuccess = this.lockTask(dataTask);
        if (lockSuccess) {
          //执行任务
          this.runTask(dataTask);
          log.info("数据维护任务处理结束，任务ID：{}", dataTask.getDataTaskId());
        }
      } finally {
        this.runningTaskTypeLock.lock();
        try {
          //查询时就已经加了限制条件，一个分区ID只会存在一条运行中的任务，一个任务类型只会存在一条运行中的任务，所以这里remove只会对应当前运行中的任务进行remove
          this.runningPartitionIdSet.remove(dataTask.getDataPartitionId());
          this.runningTaskTypeSet.remove(dataTask.getDataTaskType());
        } finally {
          this.runningTaskTypeLock.unlock();
        }
      }
    }
  }


  private boolean lockTask(DataTask dataTask) {
    log.info("数据维护任务开始处理，任务ID：{}，数据分区日期：{}，任务类型：{}", dataTask.getDataTaskId(), dataTask.getDataPartitionDate(),
        dataTask.getDataTaskType());
    //把任务当前处理状态作为条件，把任务状态更新为处理中
    DataTaskStatusEnum taskOldStatus = dataTask.getDataTaskStatus();
    dataTask.setDataTaskStatus(DataTaskStatusEnum.PROCESSING);

    //update t_data_task set data_task_status = 'processing' where data_task_status = ?  如果当前线程更新成功则认为当前线程获取到了这条任务的执行权
    return this.dataTaskService.updateTaskStatus(dataTask, taskOldStatus);
  }


  /**
   * 获取一条待处理的任务
   *
   * @return com.dbappsecurity.aas.module.data.entity.DataTask 待处理的任务，如果不存在待处理的任务，则为空
   *
   * @author spike.wang
   * @date 2022/8/9 9:38
   */
  private DataTask fetchUnProcessedTask() {
    this.runningTaskTypeLock.lock();
    DataTask dataTask;
    try {
      dataTask = this.dataTaskService.fetchOneUnProcessedTask(this.runningPartitionIdSet, this.runningTaskTypeSet);
      if (dataTask != null) {
        //记录下当前正在处理中的任务的分区ID、任务类型，
        //目前为了安全起见，相同分区ID同时只有一条任务在执行，避免一份数据同时正在进行多个操作
        //相同任务类型同时只有一条任务在执行，比如数据备份，同一时间只能有一个分区正在备份，比如数据上传，同一时间只能有一个分区正在上传，
        //尽量避免对数据库、磁盘和网络IO产生过大的压力
        String dataPartitionId = dataTask.getDataPartitionId();
        this.runningPartitionIdSet.add(dataPartitionId);

        DataTaskTypeEnum dataTaskType = dataTask.getDataTaskType();
        this.runningTaskTypeSet.add(dataTaskType);
      }
    } finally {
      this.runningTaskTypeLock.unlock();
    }

    return dataTask;
  }

  /**
   * 执行任务。整个过程不加大事务，需要实时查看状态，更新成功多少算多少
   *
   * @param dataTask 待执行的任务
   *
   * @author spike.wang
   * @date 2022/8/9 9:51
   */
  public void runTask(DataTask dataTask) {
    //向任务对象中填充所属的数据分区对象，任务执行过程中主要对数据分区进行操作，如果填充失败则直接放弃
    boolean fillSuccess = this.fillPartitionInfo(dataTask);
    if (!fillSuccess) {
      log.warn("数据维护任务{}的数据分区对象未填充，任务放弃", dataTask.getDataTaskId());
      this.failed(dataTask,
          ServiceExceptionUtil.buildException(ExceptionEnum.DATA_MANAGE_TASK_EXECUTE_FAILED, (Object) "无法读取数据分区记录"));
      this.updateTaskInfo(dataTask);
      return;
    }

    //根据数据维护任务类型，找到对应的执行器
    DataTaskTypeEnum dataTaskType = dataTask.getDataTaskType();
    //暂不考虑executeService为空的情况，代码完整的情况下不可能出现
    IDataTaskExecuteService executeService = this.dataTaskExecutorRegistry.getByTaskType(dataTaskType);

    //执行器自行锁定所需要的数据，根据锁定成功与否来决定要不要执行
    boolean lockSuccess = executeService.lockData(dataTask);
    if (!lockSuccess) {
      dataTask.log("数据锁定失败，此日期的数据可能有其他任务正在执行");
      executeService.unlockData(dataTask);
      dataTask.markStatus(DataTaskStatusEnum.FAILED, "数据锁定失败，此日期的数据可能有其他任务正在执行");
      return;
    }
    //锁定成功，记录下任务执行的开始时间
    dataTask.setDataTaskStartTime(LocalDateTime.now())
        .setDataTaskEndTime(null);
    try {
      //任务状态和时间已修改，把任务状态更新进数据库
      this.updateTaskInfo(dataTask);
      //执行任务
      executeService.execute(dataTask);
      //走到这里无异常，说明任务执行成功，调用成功的回调
      executeService.onSuccess(dataTask);
      //进行任务执行成功之后的处理
      this.success(dataTask);
    } catch (Exception e) {
      //执行出现异常，调用失败的回调
      executeService.onFailed(dataTask);
      //进行任务执行失败之后的处理
      this.failed(dataTask, e);
    } finally {
      //任务处理结束，解锁数据
      executeService.unlockData(dataTask);
      //记录任务执行结束时间
      dataTask.setDataTaskEndTime(LocalDateTime.now());
    }
    //更新任务信息
    this.updateTaskInfo(dataTask);
    //清理旧任务，确保任务表中的数据未超过上限
    this.dataTaskService.deleteOldTask();
  }


  /**
   * 任务执行成功之后的处理
   *
   * @param dataTask 正在执行中的任务
   *
   * @author spike.wang
   * @date 2022/8/9 10:15
   */
  private void success(DataTask dataTask) {
    dataTask.log("任务执行完成");
    dataTask.markStatus(DataTaskStatusEnum.SUCCESS, "成功");
    log.info("数据维护任务执行成功，任务ID：{}", dataTask.getDataTaskId());
  }

  /**
   * 任务执行失败之后的处理
   *
   * @param dataTask 正在执行中的任务
   * @param e        失败时出现的异常
   *
   * @author spike.wang
   * @date 2022/8/9 10:17
   */
  private void failed(DataTask dataTask, Exception e) {
    if (e instanceof ServiceException) {
      //ServiceException是可以对外暴露的，里面的信息都是人工写的暴露给客户的错误
      dataTask.log(e.getLocalizedMessage());
      dataTask.markStatus(DataTaskStatusEnum.FAILED, e.getLocalizedMessage());
    } else {
      //其他异常，为了保护内部信息，不能直接暴露给客户
      log.warn("数据维护任务执行时出现未知异常，任务ID：{}", dataTask.getDataTaskId(), e);
      dataTask.log("数据维护任务执行时出现未知异常");
      dataTask.markStatus(DataTaskStatusEnum.FAILED, "数据维护任务执行时出现未知异常");
    }
    //任务执行失败，把所有的子任务全部跳过
    List<DataTask> subTasks = this.dataTaskService.getSubTask(dataTask.getDataTaskId());
    for (DataTask subTask : subTasks) {
      subTask.log("前置任务" + dataTask.getDataTaskId() + "（" + dataTask.getDataTaskType() + "）未成功，当前任务已跳过");
      subTask.markStatus(DataTaskStatusEnum.SKIP, "前置任务未成功，当前任务已跳过");
      this.updateTaskInfo(subTask);
      log.info("数据维护{}的子任务{}已跳过", dataTask.getDataTaskId(), subTask.getDataTaskId());
    }
  }

  /**
   * 往数据任务对象中填充数据分区对象
   *
   * @param dataTask 正在处理中的数据任务对象
   *
   * @return boolean 是否填充成功
   *
   * @author spike.wang
   * @date 2022/8/9 10:27
   */
  private boolean fillPartitionInfo(DataTask dataTask) {
    String dataPartitionId = dataTask.getDataPartitionId();
    DataPartition dataPartition;
    try {
      dataPartition = this.dataPartitionService.getById(dataPartitionId);
    } catch (Exception e) {
      log.warn("找不到数据维护任务{}对应的数据分区，分区ID：{}，数据日期：{}", dataTask.getDataTaskId(), dataPartitionId,
          dataTask.getDataPartitionDate(), e);
      dataTask.log("查找数据分区失败");
      dataTask.markStatus(DataTaskStatusEnum.FAILED, "查找数据分区失败");
      return false;
    }
    if (dataPartition == null) {
      log.warn("数据维护任务对应的数据分区已不存在，忽略此条任务。任务ID：{}，数据分区ID：{}，数据日期：{}", dataTask.getDataTaskId(), dataPartitionId,
          dataTask.getDataPartitionDate());
      dataTask.log("数据分区已不存在，忽略此条任务");
      dataTask.markStatus(DataTaskStatusEnum.SKIP, "数据分区已不存在，任务跳过");
      return false;
    }

    dataTask.setDataPartition(dataPartition);

    return true;
  }

  /**
   * 把数据维护任务当前的状态更新进数据库
   *
   * @param dataTask 当前正在执行的数据维护任务
   *
   * @author spike.wang
   * @date 2022/8/9 10:29
   */
  private void updateTaskInfo(DataTask dataTask) {
    try {
      dataTask.flushLog();
      this.dataTaskService.updateById(dataTask);
    } catch (Exception e) {
      log.warn("数据维护任务状态更新失败，已忽略", e);
    }
    try {
      this.dataPartitionService.updateById(dataTask.getDataPartition());
    } catch (Exception e) {
      log.warn("数据维护任务更新数据分区{}的状态信息失败，已忽略", dataTask.getDataPartitionDate(), e);
    }
  }

}
