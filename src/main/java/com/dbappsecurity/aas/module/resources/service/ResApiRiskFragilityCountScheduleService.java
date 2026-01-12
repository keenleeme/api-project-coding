package com.dbappsecurity.aas.module.resources.service;

import cn.hutool.core.util.ObjectUtil;
import com.dbappsecurity.aas.module.resources.ResApiRiskFragilityCountRefreshEvent;
import com.dbappsecurity.aas.module.resources.mapper.ResApiMapper;
import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.event.EventListener;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * API资源关联脆弱性风险数量定时处理类
 *
 * @author stream.shen
 * @ClassName ResApiRiskFragilityCountScheduleService.java
 * @createTime 2024/7/2 15:44:00
 */
@Slf4j
@Service
public class ResApiRiskFragilityCountScheduleService {

  private final AtomicBoolean isRunnable = new AtomicBoolean(true);

  private final ResApiMapper resApiMapper;

  @Value("${app.res-api-risk-fragility-count.limit-count:300}")
  private Long limitCount;

  @Value("${app.res-api-risk-fragility-count.update-retry-times:3}")
  private Long updateRetryTimes;

  public ResApiRiskFragilityCountScheduleService(ResApiMapper resApiMapper) {
    this.resApiMapper = resApiMapper;
  }

  /**
   * 定时刷新任务
   * <br>
   * 根据API主键ID倒序分批查询API主键集合范围(新入库的API在最先读取定时任务上时间未退出)，
   * 使用CTE和UPDATE结合API主键集合范围作为限制条件批量更新API对应的脆弱性风险数量，
   * 同时使用FOR UPDATE锁定查询结果集中的行。
   *
   * @return void
   * @throws
   * @author stream.shen
   * @date 2024/7/2 15:47
  */
  @Transactional
  @EventListener(ResApiRiskFragilityCountRefreshEvent.class)
  public void scheduleRefreshResApiRiskFragilityCount(){
    if(this.isRunnable.getAndSet(false)){
      try {
        log.info("API资产关联脆弱性风险数量更新开始");
        Long startTime = System.currentTimeMillis();
        Long cursorId = Long.MAX_VALUE;
        int retryTimes = 0;
        Pair<Long,Long> apiIdRangePair = this.resApiMapper.fastGetIdRange4BatchProcessing(cursorId,this.limitCount);
        while (ObjectUtil.isNotNull(apiIdRangePair) && ObjectUtil.isNotNull(apiIdRangePair.getFirst())){
          boolean error = false;
          try {
            this.resApiMapper.updateResApiRiskFragilityCount(apiIdRangePair);
          }catch (Exception e){
            error = true;
            ++retryTimes;
            if(retryTimes >= this.updateRetryTimes){
              log.warn("API资产关联脆弱性风险数量更新异常",e);
            }
          }
          if(error && retryTimes >= this.updateRetryTimes){
            retryTimes = 0;
            log.warn("API资产关联脆弱性风险数量更新10次均异常，放弃主键ID{}-{}内的所有API数据更新",apiIdRangePair.getFirst(),apiIdRangePair.getSecond());
            //连续十次更新报错 放弃对本次主键范围内的数据进行更新
            cursorId = apiIdRangePair.getFirst();
            apiIdRangePair = this.resApiMapper.fastGetIdRange4BatchProcessing(cursorId,this.limitCount);
          }else if(!error){
            retryTimes = 0;
            cursorId = apiIdRangePair.getFirst();
            apiIdRangePair = this.resApiMapper.fastGetIdRange4BatchProcessing(cursorId,this.limitCount);
          }
        }
        Long endTime = System.currentTimeMillis();
        Duration duration = Duration.of(endTime-startTime, ChronoUnit.MILLIS);
        log.info("API资产关联脆弱性风险数量更新结束，耗时{}小时-{}分钟-{}秒-{}毫秒",duration.toHoursPart(),duration.toMinutesPart(),duration.toSecondsPart(),duration.toMillisPart());
      }finally {
        this.isRunnable.set(true);
      }
    }else {
      log.info("API资产关联脆弱性风险数量更新正在执行中......");
    }
  }
}
