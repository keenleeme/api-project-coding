package com.dbappsecurity.aas.module.aidsc.sync;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.event.ResUrlToApiEvent;
import com.dbappsecurity.aas.module.aidsc.AidscConfigService;
import com.dbappsecurity.aas.module.schedule.mapper.ScheduleJobMapper;

import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * AidscAPI资源同步定时任务V2
 *
 * @author stream.shen
 * @ClassName AidscResApiSyncJobV2.java
 * @createTime 2024/7/11 14:47:00
 */
@Slf4j
@Component
public class AidscResApiSyncJob extends AidscResAbstractSyncJobV2 {

  private static final AtomicBoolean AIDSC_RES_API_SYNC_JOB_V2_SINGLETON_EXECUTION_LOCK = new AtomicBoolean(true);

  public AidscResApiSyncJob(ScheduleJobMapper scheduleJobMapper, AppConfig appConfig,
      AidscConfigService aidscConfigService, JdbcTemplate postgresJdbcTemplate) {
    super(scheduleJobMapper, appConfig.getAidsc().getResApiDelivery(),
        aidscConfigService, postgresJdbcTemplate);
  }

  @EventListener(AidscResMergeEvent.class)
  @Override
  public void onResMerge(AidscResMergeEvent aidscResMergeEvent) {
    super.onResMerge(aidscResMergeEvent);
  }
  @EventListener(ResUrlToApiEvent.class)
  @Override
  public void onResUrlToApi(ResUrlToApiEvent resUrlToApiEvent) {
    super.onResUrlToApi(resUrlToApiEvent);
  }

  @Override
  public AtomicBoolean getSingletonExecutionLock() {
    return AIDSC_RES_API_SYNC_JOB_V2_SINGLETON_EXECUTION_LOCK;
  }

  @Override
  public void run() {
    super.run();
  }

  @Override
  String generateFinalSqlTemplate(List<String> resIdList, String sqlTemplate) {
    return CharSequenceUtil.replace(sqlTemplate,"t1.create_time > '#{p}'",
        " t1.api_id IN ("+ CollectionUtil.join(resIdList,",") +")");
  }

  @Override
  public void dataDeal(Map<String, Object> data) {
    super.dataDeal(data);
    Object apiPath = data.get("api_path");
    if(apiPath != null){
      data.put("api_path",this.quote((String) apiPath));
    }
    Object apiName = data.get("api_name");
    if(apiName != null){
      data.put("api_name",this.quote((String) apiName));
    }
  }
}
