package com.dbappsecurity.aas.module.data.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.dbappsecurity.aas.module.data.entity.ClickHousePart;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 数据管理操作Mapper
 *
 * @author spike.wang
 * @ClassName DataManageMapper.java
 * @createTime 2022/7/26 17:41:00
 */
@Mapper
@DS("clickhouse")
public interface DataManageMapper {

  /**
   * 获取数据分区名称列表，包含了审计日志、告警日志、文件日志的数据分区列表
   *
   * @return java.util.List<java.lang.String> 数据分区名称列表
   *
   * @author spike.wang
   * @date 2022/8/8 15:05
   */
  List<String> getDataPartitions();

  /**
   * 获取三大日志数据分区的数据存储总大小
   *
   * @param partition 数据分区名称
   *
   * @return java.lang.Long 三大日志数据分区总大小
   *
   * @author spike.wang
   * @date 2022/8/8 15:06
   */
  Long getPartitionSize(@Param("partition") String partition);

  /**
   * 删除审计日志分区
   *
   * @param partition 审计日志分区名称，注意，此处参数必须为内部的分区名称，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   *
   * @author spike.wang
   * @date 2022/8/8 15:06
   */
  void dropAuditPartition(@Param("partition") String partition);

  /**
   * 删除告警日志分区
   *
   * @param partition 告警日志分区名称，注意，此处参数必须为内部的分区名称，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   *
   * @author spike.wang
   * @date 2022/11/21 14:07
   */
  void dropAlarmPartition(@Param("partition") String partition);

  /**
   * 删除文件日志分区
   *
   * @param partition 文件日志分区名称，注意，此处参数必须为内部的分区名称，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   *
   * @author spike.wang
   * @date 2022/11/21 14:08
   */
  void dropFilePartition(@Param("partition") String partition);

  /**
   * 删除报表report_active_asset日志分区
   *
   * @param partition	报表report_active_asset日志分区，注意，此处参数必须为内部的分区名称，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   * @return void
   * @throws
   * @author stream.shen
   * @date 2025/11/10 14:17
  */
  void dropReportActiveAssetPartition(@Param("partition") String partition);

  /**
   * 删除报表report_active_risk日志分区
   *
   * @param partition	报表report_active_risk日志分区，注意，此处参数必须为内部的分区名称，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   * @return void
   * @throws
   * @author stream.shen
   * @date 2025/11/10 14:17
   */
  void dropReportActiveRiskPartition(@Param("partition") String partition);

  /**
   * 删除报表report_data_tag_values日志分区
   *
   * @param partition	报表日志report_data_tag_values分区，注意，此处参数必须为内部的分区名称，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   * @return void
   * @throws
   * @author stream.shen
   * @date 2025/11/10 14:17
   */
  void dropReportDataTagValuesPartition(@Param("partition") String partition);

  /**
   * 删除报表report_front_page_access_flow_direction日志分区
   *
   * @param partition	报表report_front_page_access_flow_direction日志分区，注意，此处参数必须为内部的分区名称，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   * @return void
   * @throws
   * @author stream.shen
   * @date 2025/11/10 14:17
   */
  void dropReportFrontPageAccessFlowPartition(@Param("partition") String partition);

  /**
   * 删除报表report_front_page_alarm_num_sip日志分区
   *
   * @param partition	报表report_front_page_alarm_num_sip日志分区，注意，此处参数必须为内部的分区名称，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   * @return void
   * @throws
   * @author stream.shen
   * @date 2025/11/10 14:17
   */
  void dropReportFrontPageAlarmNumSipPartition(@Param("partition") String partition);

  /**
   * 删除报表report_risk_behavior_analyze日志分区
   *
   * @param partition	报表report_risk_behavior_analyze日志分区，注意，此处参数必须为内部的分区名称，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   * @return void
   * @throws
   * @author stream.shen
   * @date 2025/11/10 14:17
   */
  void dropReportRiskBehaviorAnalyzePartition(@Param("partition") String partition);

  /**
   * 删除报表report_risk_behavior_analyze_api_distribution日志分区
   *
   * @param partition	报表report_risk_behavior_analyze_api_distribution日志分区，注意，此处参数必须为内部的分区名称，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   * @return void
   * @throws
   * @author stream.shen
   * @date 2025/11/10 14:17
   */
  void dropReportRiskBehaviorAnalyzeApiDistributionPartition(@Param("partition") String partition);

  /**
   * 删除报表report_visit_num_trend日志分区
   *
   * @param partition	报表report_visit_num_trend日志分区，注意，此处参数必须为内部的分区名称，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   * @return void
   * @throws
   * @author stream.shen
   * @date 2025/11/10 14:17
   */
  void dropReportVisitNumTrendPartition(@Param("partition") String partition);

  /**
   * 生成审计日志分区备份
   *
   * @param partition  审计日志分区名称，注意，此处参数必须为内部的分区名称，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   * @param backupName 备份目录名称，注意，此处参数必须为生成，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   *
   * @author spike.wang
   * @date 2022/11/21 15:25
   */
  void freezeAuditPartition(@Param("partition") String partition, @Param("backupName") String backupName);

  /**
   * 生成告警日志分区备份
   *
   * @param partition  告警日志分区名称，注意，此处参数必须为内部的分区名称，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   * @param backupName 备份目录名称，注意，此处参数必须为生成，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   *
   * @author spike.wang
   * @date 2022/11/21 15:25
   */
  void freezeAlarmPartition(@Param("partition") String partition, @Param("backupName") String backupName);

  /**
   * 生成文件日志分区备份
   *
   * @param partition  文件日志分区名称，注意，此处参数必须为内部的分区名称，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   * @param backupName 备份目录名称，注意，此处参数必须为生成，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   *
   * @author spike.wang
   * @date 2022/11/21 15:26
   */
  void freezeFilePartition(@Param("partition") String partition, @Param("backupName") String backupName);


  /**
   * 生成report_active_asset日志分区备份
   *
   * @param partition  report_active_asset日志分区名称，注意，此处参数必须为内部的分区名称，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   * @param backupName 备份目录名称，注意，此处参数必须为生成，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   *
   * @author spike.wang
   * @date 2022/11/21 15:26
   */
  void freezeReportActiveAssetPartition(@Param("partition") String partition, @Param("backupName") String backupName);

  /**
   * 生成report_active_risk日志分区备份
   *
   * @param partition  report_active_risk日志分区名称，注意，此处参数必须为内部的分区名称，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   * @param backupName 备份目录名称，注意，此处参数必须为生成，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   *
   * @author spike.wang
   * @date 2022/11/21 15:26
   */
  void freezeReportActiveRiskPartition(@Param("partition") String partition, @Param("backupName") String backupName);

  /**
   * 生成report_data_tag_values日志分区备份
   *
   * @param partition  report_data_tag_values日志分区名称，注意，此处参数必须为内部的分区名称，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   * @param backupName 备份目录名称，注意，此处参数必须为生成，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   *
   * @author spike.wang
   * @date 2022/11/21 15:26
   */
  void freezeReportDataTagValuesPartition(@Param("partition") String partition, @Param("backupName") String backupName);

  /**
   * 生成report_front_page_access_flow_direction日志分区备份
   *
   * @param partition  report_front_page_access_flow_direction日志分区名称，注意，此处参数必须为内部的分区名称，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   * @param backupName 备份目录名称，注意，此处参数必须为生成，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   *
   * @author spike.wang
   * @date 2022/11/21 15:26
   */
  void freezeReportFrontPageAccessFlowPartition(@Param("partition") String partition, @Param("backupName") String backupName);

  /**
   * 生成report_front_page_alarm_num_sip日志分区备份
   *
   * @param partition  report_front_page_alarm_num_sip日志分区名称，注意，此处参数必须为内部的分区名称，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   * @param backupName 备份目录名称，注意，此处参数必须为生成，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   *
   * @author spike.wang
   * @date 2022/11/21 15:26
   */
  void freezeReportFrontPageAlarmNumSipPartition(@Param("partition") String partition, @Param("backupName") String backupName);


  /**
   * 生成report_risk_behavior_analyze日志分区备份
   *
   * @param partition  report_risk_behavior_analyze日志分区名称，注意，此处参数必须为内部的分区名称，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   * @param backupName 备份目录名称，注意，此处参数必须为生成，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   *
   * @author spike.wang
   * @date 2022/11/21 15:26
   */
  void freezeReportRiskBehaviorAnalyzePartition(@Param("partition") String partition, @Param("backupName") String backupName);

  /**
   * 生成report_risk_behavior_analyze_api_distribution日志分区备份
   *
   * @param partition  report_risk_behavior_analyze_api_distribution日志分区名称，注意，此处参数必须为内部的分区名称，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   * @param backupName 备份目录名称，注意，此处参数必须为生成，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   *
   * @author spike.wang
   * @date 2022/11/21 15:26
   */
  void freezeReportRiskBehaviorAnalyzeApiDistributionPartition(@Param("partition") String partition, @Param("backupName") String backupName);

  /**
   * 生成report_visit_num_trend日志分区备份
   *
   * @param partition  report_visit_num_trend日志分区名称，注意，此处参数必须为内部的分区名称，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   * @param backupName 备份目录名称，注意，此处参数必须为生成，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   *
   * @author spike.wang
   * @date 2022/11/21 15:26
   */
  void freezeReportVisitNumTrendPartition(@Param("partition") String partition, @Param("backupName") String backupName);

  /**
   * 删除审计日志分区备份
   *
   * @param partition  审计日志分区名称，注意，此处参数必须为内部的分区名称，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   * @param backupName 备份目录名称，注意，此处参数必须为生成，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   *
   * @author spike.wang
   * @date 2022/11/21 15:34
   */
  void unfreezeAuditPartition(@Param("partition") String partition, @Param("backupName") String backupName);

  /**
   * 删除告警日志分区备份
   *
   * @param partition  告警日志分区名称，注意，此处参数必须为内部的分区名称，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   * @param backupName 备份目录名称，注意，此处参数必须为生成，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   *
   * @author spike.wang
   * @date 2022/11/21 15:34
   */
  void unfreezeAlarmPartition(@Param("partition") String partition, @Param("backupName") String backupName);

  /**
   * 删除文件日志分区备份
   *
   * @param partition  文件日志分区名称，注意，此处参数必须为内部的分区名称，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   * @param backupName 备份目录名称，注意，此处参数必须为生成，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   *
   * @author spike.wang
   * @date 2022/11/21 15:34
   */
  void unfreezeFilePartition(@Param("partition") String partition, @Param("backupName") String backupName);


  /**
   * 删除report_active_asset日志分区备份
   *
   * @param partition  report_active_asset日志分区名称，注意，此处参数必须为内部的分区名称，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   * @param backupName 备份目录名称，注意，此处参数必须为生成，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   *
   * @author spike.wang
   * @date 2022/11/21 15:34
   */
  void unfreezeReportActiveAssetPartition(@Param("partition") String partition, @Param("backupName") String backupName);

  /**
   * 删除report_active_risk日志分区备份
   *
   * @param partition  report_active_risk日志分区名称，注意，此处参数必须为内部的分区名称，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   * @param backupName 备份目录名称，注意，此处参数必须为生成，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   *
   * @author spike.wang
   * @date 2022/11/21 15:34
   */
  void unfreezeReportActiveRiskPartition(@Param("partition") String partition, @Param("backupName") String backupName);

  /**
   * 删除report_data_tag_values日志分区备份
   *
   * @param partition  report_data_tag_values日志分区名称，注意，此处参数必须为内部的分区名称，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   * @param backupName 备份目录名称，注意，此处参数必须为生成，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   *
   * @author spike.wang
   * @date 2022/11/21 15:34
   */
  void unfreezeReportDataTagValuesPartition(@Param("partition") String partition, @Param("backupName") String backupName);

  /**
   * 删除report_front_page_access_flow_direction日志分区备份
   *
   * @param partition  report_front_page_access_flow_direction日志分区名称，注意，此处参数必须为内部的分区名称，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   * @param backupName 备份目录名称，注意，此处参数必须为生成，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   *
   * @author spike.wang
   * @date 2022/11/21 15:34
   */
  void unfreezeReportFrontPageAccessFlowPartition(@Param("partition") String partition, @Param("backupName") String backupName);

  /**
   * 删除report_front_page_alarm_num_sip日志分区备份
   *
   * @param partition  report_front_page_alarm_num_sip日志分区名称，注意，此处参数必须为内部的分区名称，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   * @param backupName 备份目录名称，注意，此处参数必须为生成，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   *
   * @author spike.wang
   * @date 2022/11/21 15:34
   */
  void unfreezeReportFrontPageAlarmNumSipPartition(@Param("partition") String partition, @Param("backupName") String backupName);

  /**
   * 删除report_risk_behavior_analyze日志分区备份
   *
   * @param partition  report_risk_behavior_analyze日志分区名称，注意，此处参数必须为内部的分区名称，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   * @param backupName 备份目录名称，注意，此处参数必须为生成，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   *
   * @author spike.wang
   * @date 2022/11/21 15:34
   */
  void unfreezeReportRiskBehaviorAnalyzePartition(@Param("partition") String partition, @Param("backupName") String backupName);

  /**
   * 删除report_risk_behavior_analyze_api_distribution日志分区备份
   *
   * @param partition  report_risk_behavior_analyze_api_distribution日志分区名称，注意，此处参数必须为内部的分区名称，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   * @param backupName 备份目录名称，注意，此处参数必须为生成，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   *
   * @author spike.wang
   * @date 2022/11/21 15:34
   */
  void unfreezeReportRiskBehaviorAnalyzeApiDistributionPartition(@Param("partition") String partition, @Param("backupName") String backupName);

  /**
   * 删除report_visit_num_trend日志分区备份
   *
   * @param partition  report_visit_num_trend日志分区名称，注意，此处参数必须为内部的分区名称，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   * @param backupName 备份目录名称，注意，此处参数必须为生成，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   *
   * @author spike.wang
   * @date 2022/11/21 15:34
   */
  void unfreezeReportVisitNumTrendPartition(@Param("partition") String partition, @Param("backupName") String backupName);

  /**
   * 判断数据分区是否存在
   *
   * @param partition 数据分区名称
   *
   * @return java.lang.Boolean 此数据分区是否存在
   *
   * @author spike.wang
   * @date 2022/8/8 15:07
   */
  Boolean checkPartitionExists(@Param("partition") String partition);

  /**
   * 重新attach审计日志分区以恢复数据
   *
   * @param partition 审计日志分区名称，注意，此处参数必须为内部的分区名称，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   *
   * @author spike.wang
   * @date 2022/11/22 16:06
   */
  void attachAuditLogPartition(@Param("partition") String partition);

  /**
   * 重新attach告警日志分区以恢复数据
   *
   * @param partition 告警日志分区名称，注意，此处参数必须为内部的分区名称，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   *
   * @author spike.wang
   * @date 2022/11/22 16:06
   */
  void attachAlarmLogPartition(@Param("partition") String partition);

  /**
   * 重新attach文件日志分区以恢复数据
   *
   * @param partition 文件日志分区名称，注意，此处参数必须为内部的分区名称，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   *
   * @author spike.wang
   * @date 2022/11/22 16:06
   */
  void attachFileLogPartition(@Param("partition") String partition);

  /**
   * 重新attach report_active_asset日志分区以恢复数据
   *
   * @param partition report_active_asset日志分区名称，注意，此处参数必须为内部的分区名称，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   *
   * @author spike.wang
   * @date 2022/11/22 16:06
   */
  void attachReportActiveAssetPartition(@Param("partition") String partition);

  /**
   * 重新attach report_active_risk日志分区以恢复数据
   *
   * @param partition report_active_risk日志分区名称，注意，此处参数必须为内部的分区名称，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   *
   * @author spike.wang
   * @date 2022/11/22 16:06
   */
  void attachReportActiveRiskPartition(@Param("partition") String partition);

  /**
   * 重新attach report_data_tag_values日志分区以恢复数据
   *
   * @param partition report_data_tag_values日志分区名称，注意，此处参数必须为内部的分区名称，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   *
   * @author spike.wang
   * @date 2022/11/22 16:06
   */
  void attachReportDataTagValuesPartition(@Param("partition") String partition);

  /**
   * 重新attach report_front_page_access_flow_direction日志分区以恢复数据
   *
   * @param partition report_front_page_access_flow_direction日志分区名称，注意，此处参数必须为内部的分区名称，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   *
   * @author spike.wang
   * @date 2022/11/22 16:06
   */
  void attachReportFrontPageAccessFlowPartition(@Param("partition") String partition);

  /**
   * 重新attach report_front_page_alarm_num_sip日志分区以恢复数据
   *
   * @param partition report_front_page_alarm_num_sip日志分区名称，注意，此处参数必须为内部的分区名称，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   *
   * @author spike.wang
   * @date 2022/11/22 16:06
   */
  void attachReportFrontPageAlarmNumSipPartition(@Param("partition") String partition);

  /**
   * 重新attach report_risk_behavior_analyze日志分区以恢复数据
   *
   * @param partition report_risk_behavior_analyze日志分区名称，注意，此处参数必须为内部的分区名称，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   *
   * @author spike.wang
   * @date 2022/11/22 16:06
   */
  void attachReportRiskBehaviorAnalyzePartition(@Param("partition") String partition);

  /**
   * 重新attach report_risk_behavior_analyze_api_distribution日志分区以恢复数据
   *
   * @param partition report_risk_behavior_analyze_api_distribution日志分区名称，注意，此处参数必须为内部的分区名称，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   *
   * @author spike.wang
   * @date 2022/11/22 16:06
   */
  void attachReportRiskBehaviorAnalyzeApiDistributionPartition(@Param("partition") String partition);

  /**
   * 重新attach report_visit_num_trend日志分区以恢复数据
   *
   * @param partition report_visit_num_trend日志分区名称，注意，此处参数必须为内部的分区名称，参数来源于内部，决不能把用户输入直接传入进来拼接，避免SQL注入
   *
   * @author spike.wang
   * @date 2022/11/22 16:06
   */
  void attachReportVisitNumTrendPartition(@Param("partition") String partition);

  /**
   * 获取审计日志表存储路径
   *
   * @return java.lang.String 审计日志表存储路径
   *
   * @author spike.wang
   * @date 2022/12/1 21:08
   */
  String getAuditStorePath();

  /**
   * 获取告警日志表存储路径
   *
   * @return java.lang.String 告警日志表存储路径
   *
   * @author spike.wang
   * @date 2022/12/1 21:09
   */
  String getAlarmStorePath();

  /**
   * 获取文件日志表存储路径
   *
   * @return java.lang.String 文件日志表存储路径
   *
   * @author spike.wang
   * @date 2022/12/1 21:09
   */
  String getFileStorePath();

  /**
   * 获取report_active_asset日志表存储路径
   *
   * @return java.lang.String report_active_asset日志表存储路径
   *
   * @author spike.wang
   * @date 2022/12/1 21:09
   */
  String getReportActiveAssetStorePath();

  /**
   * 获取report_active_risk日志表存储路径
   *
   * @return java.lang.String report_active_risk日志表存储路径
   *
   * @author spike.wang
   * @date 2022/12/1 21:09
   */
  String getReportActiveRiskStorePath();

  /**
   * 获取report_data_tag_values日志表存储路径
   *
   * @return java.lang.String report_data_tag_values日志表存储路径
   *
   * @author spike.wang
   * @date 2022/12/1 21:09
   */
  String getReportDataTagValuesStorePathStorePath();

  /**
   * 获取report_front_page_access_flow_direction日志表存储路径
   *
   * @return java.lang.String report_front_page_access_flow_direction日志表存储路径
   *
   * @author spike.wang
   * @date 2022/12/1 21:09
   */
  String getReportReportFrontPageAccessFlowDirectionStorePath();

  /**
   * 获取report_front_page_alarm_num_sip日志表存储路径
   *
   * @return java.lang.String report_front_page_alarm_num_sip日志表存储路径
   *
   * @author spike.wang
   * @date 2022/12/1 21:09
   */
  String getReportFrontPageAlarmNumSipStorePath();

  /**
   * 获取report_risk_behavior_analyze日志表存储路径
   *
   * @return java.lang.String report_risk_behavior_analyze日志表存储路径
   *
   * @author spike.wang
   * @date 2022/12/1 21:09
   */
  String getReportRiskBehaviorAnalyzeStorePath();

  /**
   * 获取'report_risk_behavior_analyze_api_distribution'日志表存储路径
   *
   * @return java.lang.String 'report_risk_behavior_analyze_api_distribution'日志表存储路径
   *
   * @author spike.wang
   * @date 2022/12/1 21:09
   */
  String getReportRiskBehaviorAnalyzeApiDistributionStorePath();

  /**
   * 获取report_visit_num_trend日志表存储路径
   *
   * @return java.lang.String report_visit_num_trend日志表存储路径
   *
   * @author spike.wang
   * @date 2022/12/1 21:09
   */
  String getReportVisitNumTrendStorePath();

  /**
   * 获取某张表固态磁盘上的在线数据总大小
   *
   * @param ssdDiskName 固态磁盘在ClickHouse中的磁盘名
   *
   * @return long 固态中此表的在线数据总大小
   *
   * @author spike.wang
   * @date 2025/9/12 17:03
   */
  long getSSDOnlineSize(@Param("ssdDiskName") String ssdDiskName);

  /**
   * 获取某个表的某个分区的全部数据part的shadow路径
   *
   * @param tableName     表名
   * @param partition     分区名
   * @param backupDirName 备份目录名称
   *
   * @return java.util.List<java.lang.String> shadow路径列表
   *
   * @author spike.wang
   * @date 2025-10-23 16:42
   */
  List<String> getPartitionShadowPaths(@Param("tableName") String tableName, @Param("partition") String partition,
      @Param("backupDirName") String backupDirName);

  /**
   * 获取某个分区的所有磁盘路径列表
   *
   * @param partition 分区名
   *
   * @return java.util.List<java.lang.String> 磁盘路径列表
   *
   * @author spike.wang
   * @date 2025-10-23 17:39
   */
  List<String> getPartitionDiskPaths(@Param("partition") String partition);

  /**
   * 获取总大小满足指定大小的固态磁盘上的part列表
   *
   * @param minSize     最小需要满足的总大小
   * @param ssdDiskName 固态磁盘在ClickHouse中的磁盘名
   *
   * @return java.util.List<com.dbappsecurity.aas.module.data.entity.ClickHousePart> 满足指定大小的part列表，仅统计固态磁盘上的part
   *
   * @author spike.wang
   * @date 2025-10-31 17:24
   */
  List<ClickHousePart> getPartsWithSumSize(@Param("minSize") long minSize, @Param("ssdDiskName") String ssdDiskName);

  /**
   * 把某个part移动到机械硬盘中
   *
   * @param tableName 表名
   * @param partName  part名称
   *
   * @author spike.wang
   * @date 2025-10-31 17:24
   */
  void movePartToDefault(@Param("tableName") String tableName, @Param("partName") String partName);

  /**
   * 附加API资源主键ID到日志字段api_id
   *
   * @param tableName	表名
   * @param partName	part名称
   * @return int
   * @throws
   * @author stream.shen
   * @date 2025/11/11 14:14
  */
  int attachApiId(@Param("tableName") String tableName, @Param("partName") String partName);

  /**
   * 附加脆弱性风险策略ID到日志字段risk_id
   *
   * @param partName	part名称
   * @return int
   * @throws
   * @author stream.shen
   * @date 2025/11/11 14:59
  */
  int attachFragilityRiskId(@Param("partName") String partName);

  /**
   * 附加行为风险策略ID到日志字段risk_id
   *
   * @param partName	part名称
   * @return int
   * @throws
   * @author stream.shen
   * @date 2025/11/11 14:59
  */
  int attachBehaviorRiskId(@Param("partName") String partName);

}
