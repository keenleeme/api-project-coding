package com.dbappsecurity.aas.module.data.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.utils.TransactionCallbackUtil;
import com.dbappsecurity.aas.common.query.QueryWrapperBuilder;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.event.EventPublisher;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.data.entity.DataPartition;
import com.dbappsecurity.aas.module.data.entity.DataRemoteBackupConfig;
import com.dbappsecurity.aas.module.data.entity.DataTask;
import com.dbappsecurity.aas.module.data.entity.DataTaskBatchCreateResultVO;
import com.dbappsecurity.aas.module.data.entity.DataTaskQueryDTO;
import com.dbappsecurity.aas.module.data.entity.DataTaskStatusEnum;
import com.dbappsecurity.aas.module.data.entity.DataTaskTypeEnum;
import com.dbappsecurity.aas.module.data.mapper.DataPartitionMapper;
import com.dbappsecurity.aas.module.data.mapper.DataTaskMapper;
import com.dbappsecurity.aas.module.data.task.DataTaskExecutorRegistry;
import com.dbappsecurity.aas.module.data.task.IDataTaskExecuteService;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 数据维护任务 服务类
 *
 * @author spike.wang
 * @createTime 2022/07/21 22:04:00
 */
@Slf4j
@Service
public class DataTaskService extends ServiceImpl<DataTaskMapper, DataTask> {


  private final DataTaskExecutorRegistry dataTaskExecutorRegistry;

  private final DataPartitionMapper dataPartitionMapper;

  private final DataConfigService dataConfigService;

  /**
   * 数据维护任务最大保留历史任务数量
   */
  private final long dataTaskMaxCount;

  public DataTaskService(DataTaskExecutorRegistry dataTaskExecutorRegistry, DataPartitionMapper dataPartitionMapper,
      DataConfigService dataConfigService, AppConfig appConfig) {
    this.dataTaskExecutorRegistry = dataTaskExecutorRegistry;
    this.dataPartitionMapper = dataPartitionMapper;
    this.dataConfigService = dataConfigService;
    this.dataTaskMaxCount = appConfig.getDataManage().getTaskMaxCount();
  }


  @EventListener(ApplicationStartedEvent.class)
  public void resetProcessingTask() {
    UpdateWrapper<DataTask> updateWrapper = new UpdateWrapper<>();
    updateWrapper.set(DataTask.DATA_TASK_STATUS, DataTaskStatusEnum.UNPROCESSED)
        .eq(DataTask.DATA_TASK_STATUS, DataTaskStatusEnum.PROCESSING);

    int updateRows = this.baseMapper.update(null, updateWrapper);
    if (updateRows > 0) {
      log.info("已把{}条数据维护任务的状态由执行中重置为未执行", updateRows);
    }
  }


  /**
   * 根据数据分区ID获取此分区的最新20条任务
   *
   * @param dataPartitionId 数据分区ID
   *
   * @return java.util.List<com.dbappsecurity.aas.module.data.entity.DataTask> 此数据分区的最新100条任务
   *
   * @author spike.wang
   * @date 2022/7/26 9:42
   */
  public List<DataTask> getPartitionLastTaskList(String dataPartitionId) {
    QueryWrapper<DataTask> queryWrapper = new QueryWrapper<>();
    queryWrapper.eq(DataTask.DATA_PARTITION_ID, dataPartitionId)
        .orderByDesc(DataTask.CREATE_TIME)
        .last(" limit 20 ");

    return this.list(queryWrapper);
  }

  /**
   * 查询数据维护任务分页
   *
   * @param dataTaskQueryDTO 数据维护任务查询条件
   *
   * @return com.dbappsecurity.aas.common.Pages<com.dbappsecurity.aas.module.data.entity.DataTask>
   * 数据维护任务查询结果分页
   *
   * @author spike.wang
   * @date 2022/7/26 17:11
   */
  public Pages<DataTask> queryPage(DataTaskQueryDTO dataTaskQueryDTO) {
    QueryWrapper<DataTask> queryWrapper = QueryWrapperBuilder.buildQueryWrapper(dataTaskQueryDTO);

    Pages<DataTask> pages = dataTaskQueryDTO.getPages();
    Page<DataTask> mpPage = pages.toMpPage(DataTask.class);
    Page<DataTask> resultPage = this.page(mpPage, queryWrapper);

    return Pages.fromMpPage(resultPage);
  }

  /**
   * 检查相同分区ID和任务类型是否存在尚未执行完的任务
   *
   * @param partitionId 数据分区ID
   * @param taskType    任务类型
   *
   * @return boolean true - 当前有尚未执行完成的任务，false - 当前没有尚未执行完成的任务
   *
   * @author spike.wang
   * @date 2022/8/2 13:54
   */
  public boolean checkHasTaskUnFinish(String partitionId, DataTaskTypeEnum taskType) {
    QueryWrapper<DataTask> queryWrapper = new QueryWrapper<>();
    queryWrapper.eq(DataTask.DATA_PARTITION_ID, partitionId)
        .eq(DataTask.DATA_TASK_TYPE, taskType)
        .in(DataTask.DATA_TASK_STATUS, DataTaskStatusEnum.UNPROCESSED, DataTaskStatusEnum.PROCESSING);

    return this.count(queryWrapper) > 0;
  }

  /**
   * 根据条件筛选获取未处理的一条任务，如果符合条件的有多条任务，则取最早创建的那条
   *
   * @param excludePartitionIdList 排除的分区ID列表，目前安全起见，一个数据分区同时只做一条任务
   * @param excludeTaskTypeList    排除的任务类型列表，目前安全起见，一个任务类型同时只做一条任务
   *
   * @return com.dbappsecurity.aas.module.data.entity.DataTask 获取到的未处理的一条任务
   *
   * @author spike.wang
   * @date 2022/8/8 20:08
   */
  public DataTask fetchOneUnProcessedTask(Collection<String> excludePartitionIdList,
      Collection<DataTaskTypeEnum> excludeTaskTypeList) {
    QueryWrapper<DataTask> queryWrapper = new QueryWrapper<DataTask>()
        .eq(DataTask.DATA_TASK_STATUS, DataTaskStatusEnum.UNPROCESSED)
        .notIn(CollUtil.isNotEmpty(excludePartitionIdList), DataTask.DATA_PARTITION_ID, excludePartitionIdList)
        .notIn(CollUtil.isNotEmpty(excludeTaskTypeList), DataTask.DATA_TASK_TYPE, excludeTaskTypeList)
        //仅做为日志记录的任务无需处理
        .ne(DataTask.DATA_TASK_TYPE, DataTaskTypeEnum.LOG)
        .orderByDesc(DataTask.DATA_TASK_PRIORITY)
        .orderByAsc(DataTask.CREATE_TIME, DataTask.DATA_TASK_ID)
        .last(" limit 1 ");

    return this.getOne(queryWrapper, false);
  }

  /**
   * 借助乐观锁更新数据维护任务的状态
   *
   * @param dataTask      包含了新状态的数据维护任务
   * @param taskOldStatus 此条任务的旧状态
   *
   * @return boolean true - 任务更新成功，false - 任务更新失败
   *
   * @author spike.wang
   * @date 2022/8/8 20:10
   */
  public boolean updateTaskStatus(DataTask dataTask, DataTaskStatusEnum taskOldStatus) {
    UpdateWrapper<DataTask> updateWrapper = new UpdateWrapper<>();
    updateWrapper.set(DataTask.DATA_TASK_STATUS, dataTask.getDataTaskStatus())
        .eq(DataTask.DATA_TASK_ID, dataTask.getDataTaskId())
        .eq(DataTask.DATA_TASK_STATUS, taskOldStatus);

    return this.update(updateWrapper);
  }


  /**
   * 获取某条任务的子任务列表
   *
   * @param parentTaskId 父任务ID
   *
   * @return java.util.List<com.dbappsecurity.aas.module.data.entity.DataTask> 任务对应的子任务列表
   *
   * @author spike.wang
   * @date 2022/8/8 20:12
   */
  public List<DataTask> getSubTask(String parentTaskId) {
    QueryWrapper<DataTask> queryWrapper = new QueryWrapper<>();
    queryWrapper.eq(DataTask.DATA_TASK_PARENT_ID, parentTaskId)
        .eq(DataTask.DATA_TASK_STATUS, DataTaskStatusEnum.UNPROCESSED);

    return this.list(queryWrapper);
  }

  /**
   * 删除旧的数据维护任务数据
   *
   * @param dataTaskMaxCount 数据维护任务最大保留的条数
   *
   * @return long 删除的条数
   *
   * @author spike.wang
   * @date 2022/8/8 20:12
   */
  public long deleteOldTask(long dataTaskMaxCount) {
    return this.baseMapper.deleteOldTask(dataTaskMaxCount);
  }

  /**
   * 创建自动生成的任务
   *
   * @param dataPartition 此任务对应的数据分区对象
   * @param taskType      任务类型
   * @param reason        任务创建原因（人工可读）
   *
   * @author spike.wang
   * @date 2022/8/8 20:13
   */
  public void createAutoTask(DataPartition dataPartition, DataTaskTypeEnum taskType, String reason) {
    //这里创建时，可能已有相同的任务未执行，这里判断一下，如果发现已有相同的任务，则不再创建。这里不考虑极限情况下的并发修改问题，概率太小且短时间内重复执行多次无副作用
    boolean hasTaskUnFinish = this.checkHasTaskUnFinish(dataPartition.getDataPartitionId(), taskType);
    if (hasTaskUnFinish) {
      log.info("数据分区{}的任务类型{}已有任务未完成，忽略本次自动任务的添加", dataPartition.getDataPartitionDate(), taskType);
      return;
    }

    DataTask dataTask = new DataTask()
        .setDataPartitionId(dataPartition.getDataPartitionId())
        .setDataPartitionDate(dataPartition.getDataPartitionDate())
        .setDataTaskPriority(0)
        .setDataTaskSource("auto")
        .setDataTaskRetryTimes(0)
        .setDataTaskParentId("0")
        .setDataTaskStatus(DataTaskStatusEnum.UNPROCESSED)
        .setDataTaskType(taskType);
    dataTask.log(reason);
    dataTask.flushLog();
    this.save(dataTask);
    log.info("数据自动维护任务已创建，数据分区日期{}，任务说明：{}，任务类型：{}，任务ID：{}", dataPartition.getDataPartitionDate(), reason, taskType,
        dataTask.getDataTaskId());

    EventPublisher.publishEvent(dataTask);
    this.createUploadTaskIfNeed(dataTask);
  }

  /**
   * 记录日志类型的任务，此任务没有任何动作，仅记录日志
   *
   * @param dataPartition 数据分区
   * @param logContent    日志内容
   *
   * @author spike.wang
   * @date 2024/11/1 15:54
   */
  public void createLog(DataPartition dataPartition, String logContent) {
    LocalDateTime now = LocalDateTime.now();
    DataTask dataTask = new DataTask()
        .setDataPartitionId(dataPartition.getDataPartitionId())
        .setDataPartitionDate(dataPartition.getDataPartitionDate())
        .setDataTaskPriority(0)
        .setDataTaskSource("auto")
        .setDataTaskRetryTimes(0)
        .setDataTaskParentId("0")
        .setDataTaskStatus(DataTaskStatusEnum.SUCCESS)
        .setDataTaskStatusDesc("成功")
        .setDataTaskStartTime(now)
        .setDataTaskEndTime(now)
        .setDataTaskType(DataTaskTypeEnum.LOG);
    dataTask.log(logContent);
    dataTask.flushLog();
    this.save(dataTask);
    log.info("数据分区维护日志已记录，数据分区日期{}，日志内容：{}，任务ID：{}", dataPartition.getDataPartitionDate(),
        logContent,
        dataTask.getDataTaskId());
  }


  /**
   * 根据父任务创建子任务
   *
   * @param parentTask 父任务
   * @param taskType   子任务的任务类型
   * @param reason     子任务创建原因
   *
   * @author spike.wang
   * @date 2022/8/8 20:15
   */
  public void createSubTask(DataTask parentTask, DataTaskTypeEnum taskType, String reason) {
    DataTask dataTask = new DataTask()
        .setDataPartitionId(parentTask.getDataPartitionId())
        .setDataPartitionDate(parentTask.getDataPartitionDate())
        .setDataTaskPriority(parentTask.getDataTaskPriority())
        .setDataTaskSource(parentTask.getDataTaskSource())
        .setDataTaskRetryTimes(0)
        .setDataTaskParentId(parentTask.getDataTaskId())
        .setDataTaskStatus(DataTaskStatusEnum.UNPROCESSED)
        .setDataTaskType(taskType);
    dataTask.log(reason);
    dataTask.flushLog();

    this.save(dataTask);
    log.info("数据维护任务子任务已创建，数据分区日期{}，任务说明：{}，任务类型：{}，任务ID：{}，父级任务ID：{}", dataTask.getDataPartitionDate(), reason,
        taskType,
        dataTask.getDataTaskId(), dataTask.getDataTaskParentId());

    EventPublisher.publishEvent(dataTask);
  }

  /**
   * 批量创建任务
   *
   * @param taskParam 任务创建参数（目前只有分区ID和任务类型可用）
   *
   * @return com.dbappsecurity.aas.module.data.entity.DataTaskBatchCreateResultVO 创建出的任务列表包装
   *
   * @author spike.wang
   * @date 2022/8/8 20:16
   */
  @Transactional(rollbackFor = Exception.class)
  public DataTaskBatchCreateResultVO batchCreateTask(DataTask taskParam) {
    DataTaskTypeEnum dataTaskType = taskParam.getDataTaskType();
    //多个分区ID用逗号隔开
    List<String> dataPartitionIds = CharSequenceUtil.split(taskParam.getDataPartitionId(), ',', true, true);
    //多个分区ID逐个创建任务
    List<DataTask> newTaskList = dataPartitionIds.stream()
        .map(partitionId -> this.createManualTask(partitionId, dataTaskType))
        .collect(Collectors.toList());

    if (CollUtil.isNotEmpty(newTaskList)) {
      //任务创建完毕，注册回调，事务提交之后发布通知
      TransactionCallbackUtil.registerCommitCallback(() -> EventPublisher.publishEvent(newTaskList.get(0)));
    }

    return new DataTaskBatchCreateResultVO(newTaskList);
  }


  /**
   * 创建手动触发的任务
   *
   * @param dataPartitionId 数据分区ID
   * @param dataTaskType    数据维护任务类型
   *
   * @return com.dbappsecurity.aas.module.data.entity.DataTask 创建出的数据维护任务
   *
   * @author spike.wang
   * @date 2022/8/8 20:20
   */
  private DataTask createManualTask(String dataPartitionId, DataTaskTypeEnum dataTaskType) {
    DataPartition dataPartition = this.dataPartitionMapper.selectById(dataPartitionId);
    if (dataPartition == null) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_MANAGE_TASK_EXECUTE_FAILED, "数据分区不存在，请刷新页面后重新操作");
    }

    //不同的数据维护任务类型所需要的前提条件不同，此时调用真正负责执行的执行器，判断此任务能否创建，如果不能创建则直接抛异常
    IDataTaskExecuteService executeService = this.dataTaskExecutorRegistry.getByTaskType(dataTaskType);
    executeService.checkDataPartitionCanExecute(dataPartition);

    //判断此分区是否已经有了相同类型且未完成的任务，如果有则直接拒绝创建，防止重复执行
    boolean hasTask = this.checkHasTaskUnFinish(dataPartitionId, dataTaskType);
    if (hasTask) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_MANAGE_TASK_EXECUTE_FAILED, "已存在未完成的任务，无需重复添加");
    }

    DataTask dataTask = new DataTask()
        .setDataTaskType(dataTaskType)
        .setDataTaskParentId("0")
        .setDataPartitionId(dataPartitionId)
        .setDataPartitionDate(dataPartition.getDataPartitionDate())
        .setDataTaskPriority(10)
        .setDataTaskSource("manual")
        .setDataTaskRetryTimes(0)
        .setDataTaskStatus(DataTaskStatusEnum.UNPROCESSED);
    dataTask.log("任务被手动创建");
    dataTask.flushLog();
    this.save(dataTask);
    log.info("数据维护任务已被用户手动创建，数据分区日期{}，任务类型：{}，任务ID：{}", dataPartition.getDataPartitionDate(), dataTaskType,
        dataTask.getDataTaskId());

    //数据备份的任务会自动创建一条数据上传的任务，此时做一下检查看是否需要创建
    this.createUploadTaskIfNeed(dataTask);

    return dataTask;
  }

  /**
   * 如果需要，则自动创建一条数据上传的任务
   *
   * @param parentTask 父级任务
   *
   * @author spike.wang
   * @date 2022/8/8 20:23
   */
  private void createUploadTaskIfNeed(DataTask parentTask) {
    if (parentTask.getDataTaskType() != DataTaskTypeEnum.BACKUP) {
      //只有数据备份的任务才需要处理，其他任务不会生成子任务
      return;
    }
    DataRemoteBackupConfig dataRemoteBackupConfig = this.dataConfigService.getDataRemoteBackupConfig();
    if (dataRemoteBackupConfig.getDataRemoteBackupEnable() == 1) {
      //数据自动上传已启用，创建一条子任务，类型为自动上传
      this.createSubTask(parentTask, DataTaskTypeEnum.UPLOAD, "备份数据自动上传");
    }
  }

  /**
   * 根据最大保留任务条数配置，清理旧的任务
   *
   * @author spike.wang
   * @date 2022/8/8 20:24
   */
  public void deleteOldTask() {
    long deleteRows = this.deleteOldTask(this.dataTaskMaxCount);
    if (deleteRows > 0) {
      log.info("已清理{}条数据维护任务", deleteRows);
    }
  }
}
