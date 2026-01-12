package com.dbappsecurity.aas.module.risk.fragility.task;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.baomidou.mybatisplus.extension.conditions.query.QueryChainWrapper;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.dbappsecurity.aas.event.ResAppMergeEvent;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorConfirmedNumRecord;
import com.dbappsecurity.aas.module.risk.behavior.mapper.RiskBehaviorConfirmedNumRecordMapper;
import com.dbappsecurity.aas.module.risk.behavior.mapper.RiskBehaviorMapper;
import com.dbappsecurity.aas.module.risk.behavior.service.RiskBehaviorConfirmedNumRecordService;
import com.dbappsecurity.aas.module.risk.behavior.service.RiskFragilityRepairedNumRecordService;
import com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragility;
import com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityRepairedNumRecord;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.RiskFragilityHandleStatusEnum;
import com.dbappsecurity.aas.module.risk.fragility.mapper.RiskFragilityMapper;
import com.dbappsecurity.aas.module.risk.fragility.mapper.RiskFragilityRepairedNumRecordMapper;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.session.ResultHandler;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * 安全风险处理记录定时任务
 *
 * @author zhen.li
 * @ClassName SecurityFragilityHandleRecordTask.java
 * @createTime 2023/3/29 16:40:00
 */
@Slf4j
@Component
public class SecurityFragilityHandleRecordTask {

  private final RiskFragilityMapper riskFragilityMapper;
  private final RiskBehaviorMapper riskBehaviorMapper;
  private final RiskFragilityRepairedNumRecordMapper riskFragilityRepairedNumRecordMapper;
  private final RiskFragilityRepairedNumRecordService riskFragilityRepairedNumRecordService;
  private final RiskBehaviorConfirmedNumRecordMapper riskBehaviorConfirmedNumRecordMapper;
  private final RiskBehaviorConfirmedNumRecordService riskBehaviorConfirmedNumRecordService;

  public SecurityFragilityHandleRecordTask(RiskFragilityMapper riskFragilityMapper,
      RiskBehaviorMapper riskBehaviorMapper,
      RiskFragilityRepairedNumRecordMapper riskFragilityRepairedNumRecordMapper,
      RiskFragilityRepairedNumRecordService riskFragilityRepairedNumRecordService,
      RiskBehaviorConfirmedNumRecordMapper riskBehaviorConfirmedNumRecordMapper,
      RiskBehaviorConfirmedNumRecordService riskBehaviorConfirmedNumRecordService) {
    this.riskFragilityMapper = riskFragilityMapper;
    this.riskBehaviorMapper = riskBehaviorMapper;
    this.riskFragilityRepairedNumRecordMapper = riskFragilityRepairedNumRecordMapper;
    this.riskFragilityRepairedNumRecordService = riskFragilityRepairedNumRecordService;
    this.riskBehaviorConfirmedNumRecordMapper = riskBehaviorConfirmedNumRecordMapper;
    this.riskBehaviorConfirmedNumRecordService = riskBehaviorConfirmedNumRecordService;
  }

  /**
   * 每天零点执行一次
   * 记录昨天的脆弱性风险已修复数量，并保存到昨天的数量，并计算昨天新增的已修复数量（新增=昨天-前天）
   * 记录昨天的行为风险已确认数量，并保存到昨天的数量，并计算昨天新增的已确认数量（新增=昨天-前天）
   * @param
   * @return void
   * @throws
   * @author stream.shen
   * @date 2024/8/26 14:26
  */
  @Scheduled(cron = "0 0 0 * * ?")
  public void executeV2(){
    // 获取当前时间
    LocalDateTime currentTime = LocalDateTime.now();
    LocalDateTime yesterdayDateTime = currentTime.plusDays(-1L);
    // 前天日期
    LocalDateTime beforeYesterdayTime = currentTime.plusDays(-2L);

    // 昨天脆弱性风险已修复数量
    List<RiskFragility> repairedNumGroupByAppIdList =
        new QueryChainWrapper<>(riskFragilityMapper)
            .select(RiskFragility.APP_ID,"COUNT(*) AS "+ RiskFragility.DELETED)
        .eq(RiskFragility.RISK_FRAGILITY_CURR_HANDLE_STATUS, RiskFragilityHandleStatusEnum.REPAIRED)
        .groupBy(RiskFragility.APP_ID)
        .list();
    Map<String,Integer> repairedNumGroupByAppIdMap = repairedNumGroupByAppIdList.stream()
        .collect(Collectors.toMap(RiskFragility::getAppId, RiskFragility::getDeleted));
    // 查询前天脆弱性风险已修复数量
    List<RiskFragilityRepairedNumRecord> repairedNumRecordList = this.riskFragilityRepairedNumRecordMapper
        .findRepairedRecordByStatisticsDate(beforeYesterdayTime);
    Map<String, RiskFragilityRepairedNumRecord> repairedNumRecordMap = repairedNumRecordList.stream()
        .collect(Collectors.toMap(RiskFragilityRepairedNumRecord::getAppId, o -> o));

    // 新增昨天脆弱性风险已修复数量记录
    List<RiskFragilityRepairedNumRecord> newRiskFragilityRepairedNumRecordList = new ArrayList<>();
    for (RiskFragility fragility : repairedNumGroupByAppIdList) {
      RiskFragilityRepairedNumRecord repairedNumRecord = repairedNumRecordMap.get(fragility.getAppId());
      //昨天脆弱性风险已修复数量
      Integer repairedNum = Optional.ofNullable(repairedNumGroupByAppIdMap.get(fragility.getAppId())).orElse(0);
      Long increasingRepairedNum =
          repairedNumRecord == null ? repairedNum : repairedNum - repairedNumRecord.getRepairedNum();
      RiskFragilityRepairedNumRecord rnRecord = new RiskFragilityRepairedNumRecord().setStatisticsDate(
          yesterdayDateTime).setRepairedNum(repairedNum.longValue()).setIncreasingNum(increasingRepairedNum)
          .setAppId(fragility.getAppId());
      newRiskFragilityRepairedNumRecordList.add(rnRecord);
    }
    if(CollectionUtil.isNotEmpty(newRiskFragilityRepairedNumRecordList)){
      riskFragilityRepairedNumRecordService.saveBatch(newRiskFragilityRepairedNumRecordList,1000);
    }

    // 昨天行为风险已修复数量
    List<RiskBehaviorConfirmedNumRecord> confirmedNumGroupByAppIdList = this.riskBehaviorMapper.findConfirmedNumGroupByAppIdList();
    Map<String,Integer> confirmedNumGroupByAppIdMap = confirmedNumGroupByAppIdList.stream()
        .collect(Collectors.toMap(RiskBehaviorConfirmedNumRecord::getAppId, RiskBehaviorConfirmedNumRecord::getDeleted));
    // 查询前天行为风险已修复数量
    List<RiskBehaviorConfirmedNumRecord> confirmedNumNumRecordList = this.riskBehaviorConfirmedNumRecordMapper
        .findConfirmedRecordByStatisticsDate(beforeYesterdayTime);
    Map<String, RiskBehaviorConfirmedNumRecord> confirmedNumRecordMap = confirmedNumNumRecordList.stream()
        .collect(Collectors.toMap(RiskBehaviorConfirmedNumRecord::getAppId, o -> o));

    // 新增昨天脆弱性风险已修复数量记录
    List<RiskBehaviorConfirmedNumRecord> riskBehaviorConfirmedNumRecordList = new ArrayList<>();
    for (RiskBehaviorConfirmedNumRecord record : confirmedNumGroupByAppIdList) {
      RiskBehaviorConfirmedNumRecord confirmedNumRecord = confirmedNumRecordMap.get(record.getAppId());
      //昨天脆弱性风险已修复数量
      Integer confirmedNum = Optional.ofNullable(confirmedNumGroupByAppIdMap.get(record.getAppId())).orElse(0);
      Long increasingConfirmedNum =
          confirmedNumRecord == null ? confirmedNum : confirmedNum - confirmedNumRecord.getConfirmedNum();
      RiskBehaviorConfirmedNumRecord rnRecord = new RiskBehaviorConfirmedNumRecord().setStatisticsDate(
          yesterdayDateTime).setConfirmedNum(confirmedNum.longValue()).setIncreasingNum(increasingConfirmedNum)
          .setAppId(record.getAppId());
      riskBehaviorConfirmedNumRecordList.add(rnRecord);
    }
    if(CollectionUtil.isNotEmpty(riskBehaviorConfirmedNumRecordList)){
      riskBehaviorConfirmedNumRecordService.saveBatch(riskBehaviorConfirmedNumRecordList,1000);
    }
  }

  /**
   * repaired_num和increasing_num在应用合并时取最大值，
   * 删除未合并前数据，新增合并后数据
   *
   * @param resAppMergeEvent
   * @return void
   * @throws
   * @author stream.shen
   * @date 2024/8/26 17:24
  */
  @Transactional
  @EventListener(ResAppMergeEvent.class)
  public void mergedApp(ResAppMergeEvent resAppMergeEvent){
    log.info("风险已修复数量趋势数据合并-开始");
    long startTime = System.currentTimeMillis();
    Collection<String> fromAppIds = resAppMergeEvent.getFromAppIds();
    String toAppId = resAppMergeEvent.getToAppId();
    if(CollectionUtil.isEmpty(fromAppIds) || CharSequenceUtil.isBlank(toAppId)){
      return;
    }
    List<List<String>> splitFromAppIds = CollectionUtil.split(fromAppIds, 1000);
    Map<LocalDateTime,RiskFragilityRepairedNumRecord> toRiskFragilityRepairedNumRecordMap = new HashMap<>();
    ResultHandler<RiskFragilityRepairedNumRecord> riskFragilityResultHandler = resultContext -> {
      RiskFragilityRepairedNumRecord record = resultContext.getResultObject();
      toRiskFragilityRepairedNumRecordMap.compute(record.getStatisticsDate(),(string, riskFragilityRepairedNumRecord) -> {
        if(riskFragilityRepairedNumRecord == null){
          return record;
        }else {
          Long maxIncreasingNum = Math.max(riskFragilityRepairedNumRecord.getIncreasingNum(),record.getIncreasingNum());
          Long maxRepairedNum = Math.max(riskFragilityRepairedNumRecord.getRepairedNum(),record.getRepairedNum());
          riskFragilityRepairedNumRecord.setIncreasingNum(maxIncreasingNum);
          riskFragilityRepairedNumRecord.setRepairedNum(maxRepairedNum);
          return riskFragilityRepairedNumRecord;
        }
      });};

    for (List<String> strings : splitFromAppIds) {
      this.riskFragilityRepairedNumRecordMapper.listRiskFragilityRepairedNumRecordStreamingByAppIds(strings,riskFragilityResultHandler);
    }

    //删除老数据
    for (List<String> strings : splitFromAppIds) {
      new LambdaUpdateChainWrapper<>(this.riskFragilityRepairedNumRecordMapper)
          .in(RiskFragilityRepairedNumRecord::getAppId,strings)
          .remove();
    }

    //新增数据
    this.riskFragilityRepairedNumRecordService.saveBatch(CollectionUtil.newArrayList(toRiskFragilityRepairedNumRecordMap.values()),1000);

    Map<LocalDateTime,RiskBehaviorConfirmedNumRecord> toRiskBehaviorConfirmedNumRecordMap = new HashMap<>();
    ResultHandler<RiskBehaviorConfirmedNumRecord> riskBehaviorResultHandler = resultContext -> {
      RiskBehaviorConfirmedNumRecord record = resultContext.getResultObject();
      toRiskBehaviorConfirmedNumRecordMap.compute(record.getStatisticsDate(),(string, riskBehaviorConfirmedNumRecord) -> {
        if(riskBehaviorConfirmedNumRecord == null){
          return record;
        }else {
          Long maxIncreasingNum = Math.max(riskBehaviorConfirmedNumRecord.getIncreasingNum(),record.getIncreasingNum());
          Long maxRepairedNum = Math.max(riskBehaviorConfirmedNumRecord.getConfirmedNum(),record.getConfirmedNum());
          riskBehaviorConfirmedNumRecord.setIncreasingNum(maxIncreasingNum);
          riskBehaviorConfirmedNumRecord.setConfirmedNum(maxRepairedNum);
          return riskBehaviorConfirmedNumRecord;
        }
      });};

    for (List<String> strings : splitFromAppIds) {
      this.riskBehaviorConfirmedNumRecordMapper.listRiskBehaviorConfirmedNumRecordStreamingByAppIds(strings,riskBehaviorResultHandler);
    }

    //删除老数据
    for (List<String> strings : splitFromAppIds) {
      new LambdaUpdateChainWrapper<>(this.riskBehaviorConfirmedNumRecordMapper)
          .in(RiskBehaviorConfirmedNumRecord::getAppId,strings)
          .remove();
    }

    //新增数据
    this.riskBehaviorConfirmedNumRecordService.saveBatch(CollectionUtil.newArrayList(toRiskBehaviorConfirmedNumRecordMap.values()),1000);

    long intervalTime = System.currentTimeMillis() - startTime;

    log.info("风险已修复数量趋势数据合并-结束耗时{}ms",intervalTime);
  }

}
