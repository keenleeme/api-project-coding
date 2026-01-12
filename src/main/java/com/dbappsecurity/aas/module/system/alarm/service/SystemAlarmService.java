package com.dbappsecurity.aas.module.system.alarm.service;

import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.schedule.entity.ScheduleJob;
import com.dbappsecurity.aas.module.schedule.entity.ScheduleJobLog;
import com.dbappsecurity.aas.module.schedule.mapper.ScheduleJobMapper;
import com.dbappsecurity.aas.module.system.alarm.entity.SystemAlarm;
import com.dbappsecurity.aas.module.system.alarm.entity.SystemAlarmConfig;
import com.dbappsecurity.aas.module.system.alarm.entity.SystemAlarmQuery;
import com.dbappsecurity.aas.module.system.alarm.entity.SystemAlarmVO;
import com.dbappsecurity.aas.module.system.alarm.mapper.SystemAlarmMapper;
import com.dbappsecurity.aas.module.system.config.service.SystemConfigService;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.stereotype.Service;

/**
 * 系统告警 服务类
 *
 * @author spike.wang
 * @createTime 2022/05/30 21:47:00
 */
@Service
public class SystemAlarmService extends ServiceImpl<SystemAlarmMapper, SystemAlarm> {

  private final ScheduleJobMapper scheduleJobMapper;

  private final SystemConfigService systemConfigService;

  public SystemAlarmService(ScheduleJobMapper scheduleJobMapper, SystemConfigService systemConfigService) {
    this.scheduleJobMapper = scheduleJobMapper;
    this.systemConfigService = systemConfigService;
  }

  /**
   * 查询系统告警列表
   *
   * @param systemAlarm 系统告警查询条件对象
   *
   * @return com.dbappsecurity.aas.common.Pages<com.dbappsecurity.aas.module.log.system.alarm.entity.SystemAlarmVO>
   *
   * @author stream.shen
   * @date 2022/06/01 17:26:00
   */
  public Pages<SystemAlarmVO> getSystemAlarmPages(SystemAlarmQuery systemAlarm) {
    Page<SystemAlarmVO> page = this.baseMapper.findSystemAlarmPage(systemAlarm.getPages().toMpPage(), systemAlarm);
    return Pages.fromMpPage(page);
  }


  /**
   * 监听定时任务日志 将异常信息写入系统告警表中
   *
   * @param jobLog 定时任务日志记录表
   *
   * @return void
   *
   * @author stream.shen
   * @date 2023/4/23 20:39
   */
  public void monitorScheduledTaskLogs(ScheduleJobLog jobLog) {
    if (0 == jobLog.getScheduleJobExecResult() && jobLog.isWriteSystemAlarm()) {
      //只记录失败的情况
      ScheduleJob job = scheduleJobMapper.selectById(jobLog.getScheduleJobId());
      SystemAlarm systemAlarm = new SystemAlarm().setSystemAlarmTime(LocalDateTimeUtil.now())
          .setSystemAlarmFromHost("127.0.0.1").setSystemAlarmInstanceId("").setSystemAlarmComponent("Aidsc对接")
          .setSystemAlarmDesc(job.getScheduleJobName() + "任务执行异常：" + CharSequenceUtil.subBefore(CharSequenceUtil.sub(jobLog.getScheduleJobExecDetail(),0,2000),"\nStackTrace:",false))
          .setSystemAlarmLevel(2).setSystemAlarmType(2).setSystemAlarmCheck(0).setSystemAlarmCheckDesc("");
      this.getBaseMapper().insert(systemAlarm);
    }
  }

  /**
   * 监听Aidsc告警外发发送逻辑  将异常信息写入系统告警表中
   *
   * @param e	异常实例对象
   * @return void
   * @throws
   * @author stream.shen
   * @date 2023/4/23 20:44
  */
  public void monitorAidscDeliveryAlarm(Exception e) {
    SystemAlarm systemAlarm = new SystemAlarm().setSystemAlarmTime(LocalDateTimeUtil.now())
        .setSystemAlarmFromHost("127.0.0.1").setSystemAlarmInstanceId("").setSystemAlarmComponent("Aidsc对接")
        .setSystemAlarmDesc("Aidsc告警外送执行异常：" + CharSequenceUtil.sub(e.getMessage(),0,2000)).setSystemAlarmLevel(2).setSystemAlarmType(2)
        .setSystemAlarmCheck(0).setSystemAlarmCheckDesc("");
    this.getBaseMapper().insert(systemAlarm);
  }

  /**
   * 查询系统告警配置信息
   *
   * @return com.dbappsecurity.aidlp.service.module.system.alarm.entity.SystemAlarmConfig
   * @throws
   * @author stream.shen
   * @date 2025/3/18 16:29
   */
  public SystemAlarmConfig getSystemAlarmConfig(){
    return this.systemConfigService.getConfigBean(SystemAlarmConfig.class);
  }

  /**
   * 更新系统告警配置信息
   *
   * @param systemAlarmConfig	系统告警配置信息
   * @return com.dbappsecurity.aidlp.service.module.system.alarm.entity.SystemAlarmConfig
   * @throws
   * @author stream.shen
   * @date 2025/3/18 16:28
   */
  public SystemAlarmConfig updateSystemAlarmConfig(SystemAlarmConfig systemAlarmConfig){
    String systemAlarmConfigStr = systemAlarmConfig.getSystemAlarmConfig();
    SystemAlarmConfig.SystemAlarmConfigJson systemAlarmConfigJson = JSONObject.parseObject(systemAlarmConfigStr, SystemAlarmConfig.SystemAlarmConfigJson.class);
    SystemAlarmConfig.AlarmConfig cpu = systemAlarmConfigJson.getCpu();
    SystemAlarmConfig.AlarmConfig memory = systemAlarmConfigJson.getMemory();
    SystemAlarmConfig.AlarmConfig disk = systemAlarmConfigJson.getDisk();
    if (ObjectUtils.anyNull(cpu, memory, disk)) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.INTERFACE_INPUT_PARAMETER_EXCEPTION, "CPU/内存/磁盘告警配置不能为空");
    }

    if (cpu.getEnable() == null) {
      cpu.setEnable(false);
    }
    if (memory.getEnable() == null) {
      memory.setEnable(false);
    }
    if (disk.getEnable() == null) {
      disk.setEnable(false);
    }

    if (cpu.getEnable() && ObjectUtils.anyNull(cpu.getThreshold(), cpu.getAlarmLevel())) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.INTERFACE_INPUT_PARAMETER_EXCEPTION, "CPU告警开启时告警阈值/告警等级配置不能为空");
    }
    if (memory.getEnable() && ObjectUtils.anyNull(memory.getThreshold(), memory.getAlarmLevel())) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.INTERFACE_INPUT_PARAMETER_EXCEPTION, "内存告警开启时告警阈值/告警等级配置不能为空");
    }
    if (disk.getEnable() && ObjectUtils.anyNull(disk.getThreshold(), disk.getAlarmLevel())) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.INTERFACE_INPUT_PARAMETER_EXCEPTION, "磁盘告警开启时告警阈值/告警等级配置不能为空");
    }

    Integer notifyPeriodValue = systemAlarmConfigJson.getNotifyPeriodValue();
    final int minPeriod = 0;
    final int maxPeriod = 86400;
    if (notifyPeriodValue == null || notifyPeriodValue < minPeriod || notifyPeriodValue > maxPeriod) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.INTERFACE_INPUT_PARAMETER_EXCEPTION, String.format("通知周期值范围%d-%d，当前值：%d", minPeriod, maxPeriod, notifyPeriodValue));
    }
    return this.systemConfigService.updateByConfigBean(systemAlarmConfig);
  }


}
