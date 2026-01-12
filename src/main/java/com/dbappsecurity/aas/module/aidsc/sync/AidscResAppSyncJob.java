package com.dbappsecurity.aas.module.aidsc.sync;

import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.module.aidsc.AidscConfigService;
import com.dbappsecurity.aas.module.schedule.mapper.ScheduleJobMapper;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * AidscApp资源同步定时任务V2
 *
 * @author stream.shen
 * @ClassName AidscResApiSyncJobV2.java
 * @createTime 2024/7/11 14:47:00
 */
@Slf4j
@Component
public class AidscResAppSyncJob extends AidscResAbstractSyncJobV2 {

  private static final AtomicBoolean AIDSC_RES_APP_SYNC_JOB_V2_SINGLETON_EXECUTION_LOCK = new AtomicBoolean(true);

  public AidscResAppSyncJob(ScheduleJobMapper scheduleJobMapper,
      AppConfig appConfig,
      AidscConfigService aidscConfigService,
      JdbcTemplate postgresJdbcTemplate) {
    super(scheduleJobMapper, appConfig.getAidsc().getResAppDelivery(),
        aidscConfigService, postgresJdbcTemplate);
  }

  @Override
  public AtomicBoolean getSingletonExecutionLock() {
    return AIDSC_RES_APP_SYNC_JOB_V2_SINGLETON_EXECUTION_LOCK;
  }

  @Override
  public void run() {
    super.run();
  }

  @Override
  String generateFinalSqlTemplate(List<String> resIdList, String sqlTemplate) {
    //应用不需要指定主键ID立即查询，该方法直接抛出异常
    throw new RuntimeException("Aidsc资产上报不需要指定应用主键ID进行上报");
  }
}
