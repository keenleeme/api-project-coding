package com.dbappsecurity.aas.module.aidsc.datastatistics;

import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.module.aidsc.AidscConfigService;
import com.dbappsecurity.aas.module.audit.log.service.LogAuditService;
import com.dbappsecurity.aas.module.schedule.service.ScheduleJobService;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * 策略三：每5分钟，单用户访问单个接口次数统计
 *
 * @author stream.shen
 * @ClassName AidscPolicy3Job.java
 * @createTime 2023/3/4 15:00:00
 */
@Component
public class AidscPolicy3Job  extends AbstractDataStatisticsJob {

  private static final AtomicBoolean AIDSC_POLICY_3_JOB_SINGLETON_EXECUTION_LOCK = new AtomicBoolean(true);

  public AidscPolicy3Job(LogAuditService logAuditService,
      AidscConfigService aidscConfigService, ScheduleJobService scheduleJobService,
      AppConfig appConfig, JdbcTemplate clickhouseJdbcTemplate) {
    super(logAuditService, aidscConfigService, scheduleJobService, appConfig, clickhouseJdbcTemplate);
  }

  @Override
  public void run() {
    super.run();
  }

  @Override
  public AtomicBoolean getSingletonExecutionLock() {
    return AIDSC_POLICY_3_JOB_SINGLETON_EXECUTION_LOCK;
  }

  /**
   * 对替换数据源做预处理
   *
   * @param data 替换数据源
   *
   * @return void
   *
   * @author stream.shen
   * @date 2023/6/15 10:30
   */
  @Override
  public void dataDeal(Map<String, Object> data) {
    // 当数据源内包含请求URL request_url 字段，则对双引号做转义
    if (data.containsKey("request_url") && StrUtil.isNotBlank(MapUtil.getStr(data, "request_url"))) {
      data.put("request_url", JSONUtil.quote(MapUtil.getStr(data, "request_url"), false));
    }
    // 当数据源内包含登录用户 src_user_name 字段，则对双引号做转义
    if (data.containsKey("src_user_name") && StrUtil.isNotBlank(MapUtil.getStr(data, "src_user_name"))) {
      data.put("src_user_name", JSONUtil.quote(MapUtil.getStr(data, "src_user_name"), false));
    }
  }
}
