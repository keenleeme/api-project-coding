package com.dbappsecurity.aas.module.data.task.impl;

import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.data.entity.DataPartition;
import com.dbappsecurity.aas.module.data.entity.DataPartitionLockBO;
import com.dbappsecurity.aas.module.data.entity.DataTask;
import com.dbappsecurity.aas.module.data.entity.DataTaskTypeEnum;
import com.dbappsecurity.aas.module.data.entity.OnlineDataStatusEnum;
import com.dbappsecurity.aas.module.data.mapper.DataManageMapper;
import com.dbappsecurity.aas.module.data.task.DataLockService;
import com.dbappsecurity.aas.module.data.task.IDataTaskExecuteService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 在线数据清理服务
 *
 * @author spike.wang
 * @ClassName OnlineDataCleanupService.java
 * @createTime 2022/7/29 9:58:00
 */
@Slf4j
@Service
public class OnlineDataCleanupService implements IDataTaskExecuteService {


  private final DataLockService dataLockService;


  private final DataManageMapper dataManageMapper;


  public OnlineDataCleanupService(DataLockService dataLockService, DataManageMapper dataManageMapper) {
    this.dataLockService = dataLockService;
    this.dataManageMapper = dataManageMapper;
  }


  @Override
  public DataTaskTypeEnum getSupportTaskType() {
    return DataTaskTypeEnum.ONLINE_CLEANUP;
  }

  @Override
  public void checkDataPartitionCanExecute(DataPartition dataPartition) {
    //任务类型为在线数据清理，要求在线数据存在
    OnlineDataStatusEnum onlineDataStatus = dataPartition.getOnlineDataStatus();
    if (onlineDataStatus != OnlineDataStatusEnum.ONLINE && onlineDataStatus != OnlineDataStatusEnum.RESTORED) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_MANAGE_TASK_EXECUTE_FAILED,
          (Object) "当前数据未在线，无法清理在线数据");
    }
  }

  @Override
  public boolean lockData(DataTask dataTask) {
    //在线数据不加清理中的状态，因为清理的过程通常比较快

    DataPartitionLockBO lock = this.dataLockService.getLock(dataTask.getDataPartitionDate());

    return lock.lockOnlineWrite();
  }

  @Override
  public void execute(DataTask dataTask) {
    DataPartition dataPartition = dataTask.getDataPartition();

    String partitionName = dataPartition.getLogPartitionName();
    log.info("删除审计日志分区{}", partitionName);
    this.dataManageMapper.dropAuditPartition(partitionName);
    dataTask.log("审计日志分区已删除");

    log.info("删除告警日志分区{}", partitionName);
    this.dataManageMapper.dropAlarmPartition(partitionName);
    dataTask.log("告警日志分区已删除");

    log.info("删除文件日志分区{}", partitionName);
    this.dataManageMapper.dropFilePartition(partitionName);
    dataTask.log("文件日志分区已删除");

    log.info("删除报表report_active_asset日志分区{}", partitionName);
    this.dataManageMapper.dropReportActiveAssetPartition(partitionName);
    dataTask.log("报表report_active_asset日志分区已删除");

    log.info("删除报表report_active_risk日志分区{}", partitionName);
    this.dataManageMapper.dropReportActiveRiskPartition(partitionName);
    dataTask.log("报表report_active_risk日志分区已删除");

    log.info("删除报表report_data_tag_values日志分区{}", partitionName);
    this.dataManageMapper.dropReportDataTagValuesPartition(partitionName);
    dataTask.log("报表report_data_tag_values日志分区已删除");

    log.info("删除报表report_front_page_access_flow_direction日志分区{}", partitionName);
    this.dataManageMapper.dropReportFrontPageAccessFlowPartition(partitionName);
    dataTask.log("报表report_front_page_access_flow_direction日志分区已删除");

    log.info("删除报表report_front_page_alarm_num_sip日志分区{}", partitionName);
    this.dataManageMapper.dropReportFrontPageAlarmNumSipPartition(partitionName);
    dataTask.log("报表report_front_page_alarm_num_sip日志分区已删除");

    log.info("删除报表report_risk_behavior_analyze日志分区{}", partitionName);
    this.dataManageMapper.dropReportRiskBehaviorAnalyzePartition(partitionName);
    dataTask.log("报表report_risk_behavior_analyze日志分区已删除");

    log.info("删除报表report_risk_behavior_analyze_api_distribution日志分区{}", partitionName);
    this.dataManageMapper.dropReportRiskBehaviorAnalyzeApiDistributionPartition(partitionName);
    dataTask.log("报表report_risk_behavior_analyze_api_distribution日志分区已删除");

    log.info("删除报表report_visit_num_trend日志分区{}", partitionName);
    this.dataManageMapper.dropReportVisitNumTrendPartition(partitionName);
    dataTask.log("报表report_visit_num_trend日志分区已删除");
  }

  @Override
  public void unlockData(DataTask dataTask) {
    DataPartitionLockBO lock = this.dataLockService.getLock(dataTask.getDataPartitionDate());
    lock.unlockOnlineWrite();
  }

  @Override
  public void onSuccess(DataTask dataTask) {
    dataTask.getDataPartition().setOnlineDataStatus(OnlineDataStatusEnum.CLEARED);
  }

  @Override
  public void onFailed(DataTask dataTask) {
    //在线数据清理失败，不应该修改任何已有的操作
  }


}
