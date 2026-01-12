package com.dbappsecurity.aas.module.system.alarm.service;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.conditions.query.QueryChainWrapper;
import com.dbappsecurity.aas.module.kafka.KafkaSender;
import com.dbappsecurity.aas.module.system.alarm.entity.SystemAlarmConfig;
import com.dbappsecurity.aas.module.system.alarm.entity.SystemAlarmConfig.AlarmConfig;
import com.dbappsecurity.aas.module.system.alarm.entity.SystemAlarmConfig.SystemAlarmConfigJson;
import com.dbappsecurity.aas.module.system.config.service.SystemConfigService;
import com.dbappsecurity.aas.module.system.monitor.entity.SystemResource;
import com.dbappsecurity.aas.module.system.monitor.mapper.SystemResourceMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/**
 * 系统告警统计服务
 *
 * @author stream.shen
 * @ClassName SystemAlarmStatisticsService.java
 * @createTime 2025/3/17 15:26:00
 */
@Slf4j
@Service
public class SystemAlarmStatisticsService {

  private final KafkaSender kafkaSender;

  private final SystemConfigService systemConfigService;

  private final SystemResourceMapper systemResourceMapper;

  public SystemAlarmStatisticsService(KafkaSender kafkaSender, SystemConfigService systemConfigService,
                                      SystemResourceMapper systemResourceMapper) {
    this.kafkaSender = kafkaSender;
    this.systemConfigService = systemConfigService;
    this.systemResourceMapper = systemResourceMapper;
  }

  @Scheduled(cron = "${app.system-alarm-statistics-cron:0/30 * * * * ?}")
  public void execute() {
    SystemAlarmConfig systemAlarmDBConfig = systemConfigService.getConfigBean(SystemAlarmConfig.class);
    String systemAlarmConfigStr = systemAlarmDBConfig.getSystemAlarmConfig();
    SystemAlarmConfigJson systemAlarmConfigJson = JSONObject.parseObject(systemAlarmConfigStr, SystemAlarmConfigJson.class);
    AlarmConfig cpuAlarmConfig = systemAlarmConfigJson.getCpu();
    AlarmConfig memoryAlarmConfig = systemAlarmConfigJson.getMemory();
    AlarmConfig diskAlarmConfig = systemAlarmConfigJson.getDisk();
    boolean cpuSystemAlarmEnable = cpuAlarmConfig.getEnable();
    Integer cpuUsageThreshold = cpuAlarmConfig.getThreshold();
    Integer cpuSystemAlarmLevel = cpuAlarmConfig.getAlarmLevel().getValue();
    boolean memorySystemAlarmEnable = memoryAlarmConfig.getEnable();
    Integer memoryUsageThreshold = memoryAlarmConfig.getThreshold();
    Integer memorySystemAlarmLevel = memoryAlarmConfig.getAlarmLevel().getValue();
    boolean diskSystemAlarmEnable = diskAlarmConfig.getEnable();
    Integer diskUsageThreshold = diskAlarmConfig.getThreshold();
    Integer diskSystemAlarmLevel = diskAlarmConfig.getAlarmLevel().getValue();
    Integer intervalPeriod = systemAlarmConfigJson.getNotifyPeriodValue()==0?1:systemAlarmConfigJson.getNotifyPeriodValue();
    Integer startTime = systemAlarmDBConfig.getSystemAlarmCursor();

    //从数据库中查询当前最大时间戳
    SystemResource systemResource = new QueryChainWrapper<>(this.systemResourceMapper)
            .select("max(" + SystemResource.EVENT_TIME + ") AS " + SystemResource.CPU_USAGE_RATE)
            .gt(ObjectUtil.isNotNull(startTime), SystemResource.EVENT_TIME, startTime)
            .one();
    Integer endTime = Integer.parseInt(systemResource.getCpuUsageRate());
    //判断是否是第一次执行统计任务
    boolean firstExec = startTime == null;
    if (firstExec) {
      startTime = endTime;
      //更新游标
      this.systemConfigService.updateByConfigBean(new SystemAlarmConfig().setSystemAlarmCursor(endTime));
    }
    //计算当前数据库中数据最新时间到距离上次统计数据结束时间是否满足统计周期
    int periodNum = (endTime - startTime)/intervalPeriod;
    if(periodNum >= 1){
      //满足一个或多个统计周期，修改endTime为满足统计周期的时间
      endTime = startTime + periodNum * intervalPeriod;
    }else {
      //不满足一个统计周期，立即退出当前执行
      log.debug("系统告警定时统计-统计周期不满足一个以上统计周期，退出程序");
      return;
    }

    try {
      //cpu、内存、磁盘任意系统告警统计开启
      if(cpuSystemAlarmEnable || memorySystemAlarmEnable || diskSystemAlarmEnable){
        log.info("系统告警定时统计-开始统计系统告警");
        //查询数据库生成系统告警日志发送到kafka
        this.systemResourceMapper.generateSystemAlarm(
                cpuSystemAlarmEnable,
                cpuUsageThreshold,
                cpuSystemAlarmLevel,
                memorySystemAlarmEnable,
                memoryUsageThreshold,
                memorySystemAlarmLevel,
                diskSystemAlarmEnable,
                diskUsageThreshold,
                diskSystemAlarmLevel,
                intervalPeriod,
                startTime,
                endTime,
                resultContext -> kafkaSender.sendMessage(SystemAlarmCollectorService.SYSTEM_ALARM_TOPIC, resultContext.getResultObject())
        );
        log.info("系统告警定时统计-统计系统告警结束");
      }else {
        log.debug("系统告警定时统计-cpu、内存、磁盘统计系统告警开关全都关闭，退出程序");
      }
    }catch (Exception e){
      log.warn("生成系统告警日志未知异常",e);
    }finally {
      //更新游标
      this.systemConfigService.updateByConfigBean(new SystemAlarmConfig().setSystemAlarmCursor(endTime));
    }
  }
}
