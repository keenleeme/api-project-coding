package com.dbappsecurity.aas.module.audit.log.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.audit.log.entity.AlarmLog;
import com.dbappsecurity.aas.module.audit.log.entity.AlarmLogProcessBO;
import com.dbappsecurity.aas.module.audit.log.entity.LogAlarmExportVO;
import com.dbappsecurity.aas.module.audit.log.entity.LogAlarmQuery;
import com.dbappsecurity.aas.module.audit.log.entity.LogAlarmVO;
import com.dbappsecurity.aas.module.audit.log.mapper.LogAlarmMapper;
import com.dbappsecurity.aas.module.sensitive.shield.service.SensitiveShieldService;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 服务类
 *
 * @author stream.shen
 * @createTime 2022/04/28 09:39:00
 */
@Slf4j
@Service
public class LogAlarmService extends ServiceImpl<LogAlarmMapper, AlarmLog> {

  private final SensitiveShieldService sensitiveShieldService;

  private final AppConfig appConfig;

  public LogAlarmService(SensitiveShieldService sensitiveShieldService, AppConfig appConfig) {
    this.sensitiveShieldService = sensitiveShieldService;
    this.appConfig = appConfig;
  }

  /**
   * 告警日志查询
   *
   * @return com.dbappsecurity.aas.common.Pages<com.dbappsecurity.aas.module.audit.log.entity.LogAuditVO>
   *
   * @author stream.shen
   * @date 2022/4/28 11:51
   */
  public Pages<LogAlarmVO> getAlarmLogs(LogAlarmQuery query) {
    // 针对分布式查询做特殊处理
    if (query.getAppIdQueryConditionList() != null && query.getAppIdQueryConditionList().size() == 1
        && CollectionUtil.isEmpty(query.getAppIdQueryConditionList().get(0).getAppIds())) {
      return Pages.fromMpPage(new Page<>(query.getPages().getCurrentPage(), query.getPages().getPageSize(), 0));
    }
    if (query.getApiPathQueryConditionList() != null && query.getApiPathQueryConditionList().size() == 1
        && StrUtil.isBlank(query.getApiPathQueryConditionList().get(0).getApiPathSegments())) {
      return Pages.fromMpPage(new Page<>(query.getPages().getCurrentPage(), query.getPages().getPageSize(), 0));
    }
    Page<LogAlarmVO> logAlarmVoPage = this.getBaseMapper()
        .findLogAlarmPage(query.getPages().toMpPage(), query);
    //脱敏处理
    sensitiveShieldService.doMaskAlarmLog(logAlarmVoPage.getRecords());
    return Pages.fromMpPage(logAlarmVoPage);
  }

  /**
   * 导出告警日志
   *
   * @return com.alibaba.fastjson.JSONObject
   * @throws
   * @author stream.shen
   * @date 2024/10/18 14:07
   */
  public JSONObject exportAlarmLogs(LogAlarmQuery logAlarmQuery){
    String exportTemplatePath;
    String exportResultPath = "";
    try {
      exportTemplatePath =
          appConfig.getExcelTemplateFilePath() + StringPool.SLASH + appConfig.getExcelTemplateAlarmLogName();
      exportResultPath =
          appConfig.getExcelExportDir() + "告警日志清单" + DateUtil.format(new Date(), "_yyyyMMdd_HHmm_ss_SSS") + ".xlsx";
      //输入输出文件路径处理
      if (FileUtil.exist(exportResultPath) || FileUtil.isDirectory(exportResultPath)) {
        log.warn("查询不到用于导出告警日志的Excel模板文件：{}", exportTemplatePath);
        throw ServiceExceptionUtil.buildException(ExceptionEnum.EXCEL_EXPORT_ERROR, "0",
            "查询不到用于导出告警日志的Excel模板文件，请联系管理员配置");
      }
      FileUtil.mkParentDirs(exportResultPath);
      //查询数据库数据
      logAlarmQuery.getPages().setCurrentPage(-1L).setPageSize(-1L);
      Page<LogAlarmExportVO> logAlarmVOPages = this.getBaseMapper().exportAlarmLogPages(logAlarmQuery.getPages().toMpPage(), logAlarmQuery);
      EasyExcel.write(exportResultPath).withTemplate(exportTemplatePath).sheet(0, "告警日志清单")
          .doFill(logAlarmVOPages.getRecords());
      JSONObject jsonObject = new JSONObject();
      jsonObject.put("downloadFilePath", exportResultPath);
      return jsonObject;
    } catch (Exception e) {
      log.warn("导出告警日志Excel失败：", e);
      FileUtil.del(exportResultPath);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.EXCEL_EXPORT_ERROR, "0", e.getMessage());
    }
  }

  /**
   * 告警名称选择下拉查询
   *
   * @return java.util.ArrayList<java.lang.String>
   * @throws
   * @author stream.shen
   * @date 2024/10/21 13:15
   */
  public ArrayList<String> alarmNameSelect(LogAlarmQuery logAlarmQuery){
    return this.getBaseMapper().alarmNameSelect(logAlarmQuery);
  }

  /**
   * 告警日志处理
   *
   * @param alarmLogProcessBo 告警日志批量处理bean
   *
   * @return com.dbappsecurity.aas.module.audit.log.entity.AlarmLogProcessBO
   *
   * @author stream.shen
   * @date 2022/5/5 15:50
   */
  @Transactional(rollbackFor = Exception.class)
  public AlarmLogProcessBO alarmLogProcess(@RequestBody AlarmLogProcessBO alarmLogProcessBo) {
    AlarmLog alarmLog = new AlarmLog();

    List<String> alarmLogIds = CharSequenceUtil.split(alarmLogProcessBo.getAlarmLogId(), StringPool.COMMA, 0, true,
        true);

    if (CollectionUtil.isNotEmpty(alarmLogIds)) {
      new LambdaUpdateChainWrapper<>(this.baseMapper).in(AlarmLog::getAlarmId, alarmLogIds).update(alarmLog);
    }

    return alarmLogProcessBo;
  }

}
