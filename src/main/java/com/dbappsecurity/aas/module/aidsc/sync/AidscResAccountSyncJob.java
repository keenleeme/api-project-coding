package com.dbappsecurity.aas.module.aidsc.sync;

import cn.hutool.core.text.CharSequenceUtil;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.dbappsecurity.aas.module.aidsc.AidscConfigService;
import com.dbappsecurity.aas.module.resources.entity.ResAccount;
import com.dbappsecurity.aas.module.resources.mapper.ResAccountMapper;
import com.dbappsecurity.aas.module.schedule.entity.ScheduleJob;
import com.dbappsecurity.aas.module.schedule.mapper.ScheduleJobMapper;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * 定时向Aidsc同步Account资源
 *
 * @author stream.shen
 * @ClassName AidscResAccountSyncJob.java
 * @createTime 2023/6/12 9:45:00
 */
@Component
@Slf4j
public class AidscResAccountSyncJob extends AidscResAbstractSyncJob {

  private static final AtomicBoolean AIDSC_RES_ACCOUNT_SYNC_JOB_SINGLETON_EXECUTION_LOCK = new AtomicBoolean(true);

  private final ResAccountMapper resAccountMapper;

  private final ScheduleJobMapper scheduleJobMapper;

  protected AidscResAccountSyncJob(AidscConfigService aidscConfigService, JdbcTemplate postgresJdbcTemplate,
      ResAccountMapper resAccountMapper, ScheduleJobMapper scheduleJobMapper) {
    super(aidscConfigService, postgresJdbcTemplate);
    this.resAccountMapper = resAccountMapper;
    this.scheduleJobMapper = scheduleJobMapper;
  }

  @Override
  Long getLogCount(ScheduleJob scheduleJob) {
    return new LambdaQueryChainWrapper<>(resAccountMapper)
        .gt(CharSequenceUtil.isNotBlank(scheduleJob.getScheduleJobExeCursor()), ResAccount::getDiscoverTime,
            scheduleJob.getScheduleJobExeCursor())
        .count();
  }

  @Override
  List<String> getResIdList(ScheduleJob scheduleJob) {
    return new LambdaQueryChainWrapper<>(resAccountMapper)
        .select(ResAccount::getAccountId)
        .gt(CharSequenceUtil.isNotBlank(scheduleJob.getScheduleJobExeCursor()), ResAccount::getDiscoverTime,
            scheduleJob.getScheduleJobExeCursor())
        .orderBy(true, true, ResAccount::getDiscoverTime)
        .last("LIMIT 100000").list().stream()
        .map(ResAccount::getAccountId).collect(Collectors.toList());
  }

  @Override
  void updateScheduleJobExeCursor(ScheduleJob scheduleJob, String resId) {
    ResAccount resAccount = new LambdaQueryChainWrapper<>(resAccountMapper).eq(ResAccount::getAccountId, resId).one();
    scheduleJob.setScheduleJobExeCursor(resAccount.getDiscoverTime().toString());
    scheduleJobMapper.updateById(scheduleJob);
  }

  @Override
  public AtomicBoolean getSingletonExecutionLock() {
    return AIDSC_RES_ACCOUNT_SYNC_JOB_SINGLETON_EXECUTION_LOCK;
  }

  @Override
  public void run() {
    super.run();
  }

  @Override
  public void dataDeal(Map<String, Object> data) {
    super.dataDeal(data);
    data.put("account_name",this.quote((String) data.get("account_name")));
  }
}
