package com.dbappsecurity.aas.module.aidsc.sync;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.dbappsecurity.aas.module.aidsc.AidscConfigService;
import com.dbappsecurity.aas.module.resources.entity.ResFile;
import com.dbappsecurity.aas.module.resources.mapper.ResFileMapper;
import com.dbappsecurity.aas.module.schedule.entity.ScheduleJob;
import com.dbappsecurity.aas.module.schedule.mapper.ScheduleJobMapper;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * 定时向Aidsc同步File资源
 *
 * @author stream.shen
 * @ClassName AidscResFileSyncJob.java
 * @createTime 2023/6/12 9:27:00
 */
@Component
@Slf4j
public class AidscResFileSyncJob extends AidscResAbstractSyncJob {

  private static final AtomicBoolean AIDSC_RES_FILE_SYNC_JOB_SINGLETON_EXECUTION_LOCK = new AtomicBoolean(true);

  private final ResFileMapper resFileMapper;

  private final ScheduleJobMapper scheduleJobMapper;

  protected AidscResFileSyncJob(AidscConfigService aidscConfigService,
      JdbcTemplate postgresJdbcTemplate, ResFileMapper resFileMapper, ScheduleJobMapper scheduleJobMapper) {
    super(aidscConfigService, postgresJdbcTemplate);
    this.resFileMapper = resFileMapper;
    this.scheduleJobMapper = scheduleJobMapper;
  }

  @Override
  Long getLogCount(ScheduleJob scheduleJob) {
    return new LambdaQueryChainWrapper<>(resFileMapper)
        .gt(CharSequenceUtil.isNotBlank(scheduleJob.getScheduleJobExeCursor()), ResFile::getDiscoverTime,
            scheduleJob.getScheduleJobExeCursor())
        .count();
  }

  @Override
  List<String> getResIdList(ScheduleJob scheduleJob) {
    return new LambdaQueryChainWrapper<>(resFileMapper)
        .select(ResFile::getFileResId)
        .gt(CharSequenceUtil.isNotBlank(scheduleJob.getScheduleJobExeCursor()), ResFile::getDiscoverTime,
            scheduleJob.getScheduleJobExeCursor())
        .orderBy(true, true, ResFile::getDiscoverTime)
        .last("LIMIT 100000").list().stream()
        .map(ResFile::getFileResId).collect(Collectors.toList());
  }

  @Override
  void updateScheduleJobExeCursor(ScheduleJob scheduleJob, String resId) {
    ResFile resFile = new LambdaQueryChainWrapper<>(resFileMapper).eq(ResFile::getFileResId, resId).one();
    scheduleJob.setScheduleJobExeCursor(resFile.getDiscoverTime().toString());
    scheduleJobMapper.updateById(scheduleJob);
  }

  @Override
  public void dataDeal(Map<String, Object> data) {
    super.dataDeal(data);

    String allAppIpPortsStr = (String) data.get("app_ip_ports");
    List<List<JSONObject>> allAppPortsList = new ArrayList<>();
    List<String> appIpPorts = CharSequenceUtil.split(allAppIpPortsStr, StringPool.SLASH, 0, true, true);
    for (String ipPorts : appIpPorts) {
      List<JSONObject> ipPortsJSONs = new ArrayList<>();
      List<String> ipPortList = CharSequenceUtil.split(ipPorts, StringPool.COMMA, 0, true, true);
      for (String s : ipPortList) {
        List<String> stringList = CharSequenceUtil.split(s, StringPool.UNDERSCORE);
        JSONObject ipPortsJsonObject = new JSONObject();
        ipPortsJsonObject.put("ip", stringList.get(0));
        ipPortsJsonObject.put("port", stringList.get(1));
        ipPortsJSONs.add(ipPortsJsonObject);
      }
      allAppPortsList.add(ipPortsJSONs);
    }
    data.put("app_ip_ports", allAppPortsList);

    Long fileSize = (Long) data.get("file_size");
    if (ObjectUtil.isNotNull(fileSize)) {
      BigDecimal fileSizeBigDecimal = new BigDecimal(fileSize);
      BigDecimal result = fileSizeBigDecimal.divide(new BigDecimal(1024), 2, RoundingMode.HALF_UP);
      data.put("file_size", result.doubleValue());
    }
    data.put("file_size_unit", "KB");
    data.put("file_name", this.quote((String) data.get("file_name")));
  }

  @Override
  public AtomicBoolean getSingletonExecutionLock() {
    return AIDSC_RES_FILE_SYNC_JOB_SINGLETON_EXECUTION_LOCK;
  }

  @Override
  public void run() {
    super.run();
  }
}
