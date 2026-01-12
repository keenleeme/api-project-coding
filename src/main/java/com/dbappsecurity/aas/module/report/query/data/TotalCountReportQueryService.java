package com.dbappsecurity.aas.module.report.query.data;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.dbappsecurity.aas.module.audit.log.entity.AlarmLog;
import com.dbappsecurity.aas.module.audit.log.entity.AuditLog;
import com.dbappsecurity.aas.module.audit.log.entity.FileLog;
import com.dbappsecurity.aas.module.audit.log.mapper.LogAlarmMapper;
import com.dbappsecurity.aas.module.audit.log.mapper.LogAuditMapper;
import com.dbappsecurity.aas.module.audit.log.mapper.LogFileMapper;
import com.dbappsecurity.aas.module.report.query.annotation.ReportData;
import com.dbappsecurity.aas.module.report.query.entity.ApiBaseInfoVO;
import com.dbappsecurity.aas.module.report.query.entity.AppBaseInfoVO;
import com.dbappsecurity.aas.module.report.query.entity.FileBaseInfoVO;
import com.dbappsecurity.aas.module.report.query.entity.ReportQueryDTO;
import com.dbappsecurity.aas.module.report.query.mapper.TotalCountReportQueryMapper;
import com.dbappsecurity.aas.module.resources.entity.ResApi;
import com.dbappsecurity.aas.module.resources.entity.ResApp;
import com.dbappsecurity.aas.module.resources.entity.ResFile;
import com.dbappsecurity.aas.module.resources.mapper.ResApiMapper;
import com.dbappsecurity.aas.module.resources.mapper.ResAppMapper;
import com.dbappsecurity.aas.module.resources.mapper.ResFileMapper;
import com.dbappsecurity.aas.module.risk.behavior.mapper.RiskBehaviorMapper;
import com.dbappsecurity.aas.module.risk.fragility.mapper.RiskFragilityMapper;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 总数相关的报表查询
 *
 * @author spike.wang
 * @ClassName TotalCountReportQueryService.java
 * @createTime 2022/6/21 11:18:00
 */
@Slf4j
@Service
public class TotalCountReportQueryService {

  private final LogAuditMapper auditLogMapper;
  private final LogAlarmMapper alarmMapper;
  private final LogFileMapper fileMapper;
  private final ResFileMapper resFileMapper;
  private final ResAppMapper resAppMapper;
  private final ResApiMapper resApiMapper;
  private final TotalCountReportQueryMapper totalCountReportQueryMapper;
  private final RiskBehaviorMapper riskBehaviorMapper;
  private final RiskFragilityMapper riskFragilityMapper;

  public TotalCountReportQueryService(LogAuditMapper auditLogMapper, LogAlarmMapper alarmMapper,
      LogFileMapper fileMapper, ResFileMapper resFileMapper, ResAppMapper resAppMapper, ResApiMapper resApiMapper,
      TotalCountReportQueryMapper totalCountReportQueryMapper, RiskBehaviorMapper riskBehaviorMapper,
      RiskFragilityMapper riskFragilityMapper) {
    this.auditLogMapper = auditLogMapper;
    this.alarmMapper = alarmMapper;
    this.fileMapper = fileMapper;
    this.resFileMapper = resFileMapper;
    this.resAppMapper = resAppMapper;
    this.resApiMapper = resApiMapper;
    this.totalCountReportQueryMapper = totalCountReportQueryMapper;
    this.riskBehaviorMapper = riskBehaviorMapper;
    this.riskFragilityMapper = riskFragilityMapper;
  }

  /**
   * 应用基础信息
   *
   * @param reportQueryDTO 报表统一查询条件
   *
   * @return com.dbappsecurity.aas.module.report.query.entity.AppBaseInfoVO 应用基础信息
   *
   * @author stream.shen
   * @date 2022/7/4 21:02
   */
  @ReportData("appBaseInfo")
  public AppBaseInfoVO appBaseInfo(ReportQueryDTO reportQueryDTO) {
    ResApp resApp = new LambdaQueryChainWrapper<>(this.resAppMapper)
            .in(ResApp::getAppId,CharSequenceUtil.split(reportQueryDTO.getAppId(),StringPool.COMMA,0,true,true))
            .orderByDesc(ResApp::getDiscoverTime)
            .last(" LIMIT 1")
            .one();
    if (ObjectUtil.isNull(resApp)) {
      log.info("查询的应用信息不存在");
      return new AppBaseInfoVO();
    }
    List<String> dipPorts = CharSequenceUtil.split(resApp.getAppIpPortCommandStr(), StringPool.COMMA);
    Long startTime = reportQueryDTO.getStartTimeMicros();
    Long endTime = reportQueryDTO.getEndTimeMicros();
    Long normalCount = new LambdaQueryChainWrapper<>(auditLogMapper).ge(ObjectUtil.isNotNull(startTime),
            AuditLog::getEventTime, startTime).le(AuditLog::getEventTime, endTime)
        .eq(AuditLog::getIsApiAudit, 1)
        .in(AuditLog::getDipPort,dipPorts)
        .count();
    Long alarmCount = new LambdaQueryChainWrapper<>(alarmMapper).ge(ObjectUtil.isNotNull(startTime),
            AlarmLog::getEventTime, startTime).le(AlarmLog::getEventTime, endTime)
        .eq(AlarmLog::getIsApiAudit, 1)
        .in(AlarmLog::getDipPort,dipPorts)
        .count();
    Long appVisitorCount = auditLogMapper.selectCount(
        new QueryWrapper<AuditLog>().select("DISTINCT " + AuditLog.SIP).lambda()
            .ge(ObjectUtil.isNotNull(startTime), AuditLog::getEventTime, startTime).le(AuditLog::getEventTime, endTime)
            .eq(AuditLog::getIsApiAudit, 1)
            .in(AuditLog::getDipPort,dipPorts));
    Long appRelateFileCount = fileMapper.selectCount(
        new QueryWrapper<FileLog>().select("DISTINCT " + FileLog.FILE_MD5 + ", " + FileLog.FILE_NAME).lambda()
            .ge(ObjectUtil.isNotNull(startTime), FileLog::getEventTime, startTime).le(FileLog::getEventTime, endTime)
            .in(FileLog::getDipPort,dipPorts));

    return new AppBaseInfoVO(reportQueryDTO)
        .setResAppInfo(resApp)
        .setAppAccessTotalCount(normalCount + alarmCount)
        .setAppAccessAlarmCount(alarmCount)
        .setAppVisitorCount(appVisitorCount)
        .setAppRelateFileCount(appRelateFileCount);
  }

  /**
   * 文件基础信息
   *
   * TODO: 文件曾用名 分级 分类 概念不清
   *
   * @param reportQueryDTO 报表统一查询条件
   *
   * @return com.dbappsecurity.aas.module.report.query.entity.FileBaseInfoVO 文件基础信息
   *
   * @author stream.shen
   * @date 2022/7/4 21:05
   */
  @ReportData("fileBaseInfo")
  public FileBaseInfoVO fileBaseInfo(ReportQueryDTO reportQueryDTO) {
    ResFile resFile = resFileMapper.selectById(reportQueryDTO.getFileResId());
    if (ObjectUtil.isNull(resFile)) {
      log.info("查询的文件信息不存在");
      return new FileBaseInfoVO();
    }
    Long startTime = reportQueryDTO.getStartTimeMicros();
    Long endTime = reportQueryDTO.getEndTimeMicros();
    Long fileRelateIpCount = fileMapper.selectCount(
        new QueryWrapper<FileLog>().select("DISTINCT " + FileLog.SIP).lambda()
            .ge(ObjectUtil.isNotNull(startTime), FileLog::getEventTime, startTime).le(FileLog::getEventTime, endTime)
            .eq(FileLog::getFileMd5, resFile.getFileChecksum()));
    Long fileTransferNormalCount = new LambdaQueryChainWrapper<>(fileMapper).ge(ObjectUtil.isNotNull(startTime),
            FileLog::getEventTime, startTime).le(FileLog::getEventTime, endTime).eq(FileLog::getIsAlarm, 0)
        .eq(FileLog::getFileMd5, resFile.getFileChecksum()).count();
    Long fileTransferAlarmCount = new LambdaQueryChainWrapper<>(fileMapper).ge(ObjectUtil.isNotNull(startTime),
            FileLog::getEventTime, startTime).le(FileLog::getEventTime, endTime).eq(FileLog::getIsAlarm, 1)
        .eq(FileLog::getFileMd5, resFile.getFileChecksum()).count();

    return new FileBaseInfoVO(reportQueryDTO).setResFileInfo(resFile).setFileFormerName("").setFileLevel("")
        .setFileClass("").setFileRelateIpCount(fileRelateIpCount)
        .setFileTransferTotalCount(fileTransferNormalCount + fileTransferAlarmCount)
        .setFileAlarmCount(fileTransferAlarmCount);
  }

  /**
   * API基础信息
   *
   * @return com.dbappsecurity.aas.module.report.query.entity.ApiBaseInfoVO
   *
   * @author stream.shen
   * @date 2022/7/4 21:12
   */
  @ReportData("apiBaseInfo")
  public ApiBaseInfoVO apiBaseInfo(ReportQueryDTO reportQueryDTO) {
    ResApi resApi = new LambdaQueryChainWrapper<>(this.resApiMapper)
        .in(ResApi::getApiId,CharSequenceUtil.split(reportQueryDTO.getApiId(),StringPool.COMMA,0,true,true))
        .orderByDesc(ResApi::getDiscoverTime)
        .last(" LIMIT 1")
        .one();
    if (ObjectUtil.isNull(resApi)) {
      log.info("查询的API信息不存在");
      return new ApiBaseInfoVO();
    }
    //TODO:不如审计日志不适用update更新apiId的话 需要查询当前API历史上被合并的所有API主键ID集合 先不考虑上千条api主键id的情况
    Long apiAccessIpCount = totalCountReportQueryMapper.apiAccessIpCount(reportQueryDTO.getStartTimeMicros(),
        reportQueryDTO.getEndTimeMicros(), CharSequenceUtil.split(resApi.getApiId(),StringPool.COMMA,0,true,true));
    Long apiAlarmCount = totalCountReportQueryMapper.apiAlarmCount(reportQueryDTO.getStartTimeMicros(),
        reportQueryDTO.getEndTimeMicros(), CharSequenceUtil.split(resApi.getApiId(),StringPool.COMMA,0,true,true));
    return new ApiBaseInfoVO(reportQueryDTO)
        .setResApiInfo(resApi)
        .setApiAccessIpCount(apiAccessIpCount)
        .setApiAlarmCount(apiAlarmCount);
  }

  @ReportData("fragilityRiskNum")
  public Long fragilityRiskNum(){
    return new LambdaQueryChainWrapper<>(riskFragilityMapper).count();
  }

  @ReportData("behaviorRiskNum")
  public Long behaviorRiskNum(){
    return new LambdaQueryChainWrapper<>(riskBehaviorMapper).count();
  }

  @ReportData("auditLogNum")
  public Long auditLogNum(){
    return new LambdaQueryChainWrapper<>(auditLogMapper)
        .count();
  }

}
