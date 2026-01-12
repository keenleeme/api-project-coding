package com.dbappsecurity.aas.module.aidsc.datastatistics;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.module.aidsc.AidscConfigService;
import com.dbappsecurity.aas.module.aidsc.datastatistics.entity.DataOutAreaBO;
import com.dbappsecurity.aas.module.aidsc.datastatistics.entity.DataOutAreaBean;
import com.dbappsecurity.aas.module.aidsc.datastatistics.entity.DataOutProtocolBean;
import com.dbappsecurity.aas.module.aidsc.datastatistics.entity.DataOutSecurityMonitor;
import com.dbappsecurity.aas.module.aidsc.datastatistics.entity.OutDataSensitiveBean;
import com.dbappsecurity.aas.module.aidsc.datastatistics.entity.PersonDataOutBean;
import com.dbappsecurity.aas.module.audit.log.service.LogAuditService;
import com.dbappsecurity.aas.module.schedule.service.ScheduleJobService;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * DataEye数据出域安全监测预统计定时任务
 *
 * @author zhen.li
 * @ClassName AidscDataOutSecurityMonitorPreStatisticsJob.java
 * @createTime 2023/6/13 15:55:00
 */
@Slf4j
@Component
public class DataEyeDataOutSecurityMonitorPreStatisticsJob extends AbstractDataStatisticsJob {

  private static final AtomicBoolean AIDSC_DATA_OUT_JOB_SINGLETON_EXECUTION_LOCK = new AtomicBoolean(true);

  public DataEyeDataOutSecurityMonitorPreStatisticsJob(LogAuditService logAuditService,
      AidscConfigService aidscConfigService, ScheduleJobService scheduleJobService, AppConfig appConfig,
      JdbcTemplate clickhouseJdbcTemplate) {
    super(logAuditService, aidscConfigService, scheduleJobService, appConfig, clickhouseJdbcTemplate);
  }

  /**
   * 获取定时任务单例执行锁
   *
   * @return java.util.concurrent.atomic.AtomicBoolean
   *
   * @author stream.shen
   * @date 2023/4/24 10:57
   */
  @Override
  public AtomicBoolean getSingletonExecutionLock() {
    return AIDSC_DATA_OUT_JOB_SINGLETON_EXECUTION_LOCK;
  }

  /**
   * 执行数据查询逻辑并且对结果数据做相应的处理之后推送到Kafka
   *
   * @param sqlTemplate         查询数据SQL模板
   * @param sendTemplate        发送数据模板
   * @param kafkaProducer       Kafka生产者
   * @param kafkaTopic          Kafka topic
   * @param interval            时间段
   *
   * @author zhen.li
   * @date 2023/6/14 9:45
   */
  @Override
  public void doDataQueryAndProcessing(String sqlTemplate, String sendTemplate,
      KafkaProducer<String, String> kafkaProducer, String kafkaTopic, AidscDataStatisticsTimeIntervalRecord interval) {
    Long startTime = interval.getStartTime();
    Long endTime = interval.getEndTime();
    // 数据出域请求次数 dataOutTotal 和出域流量统计 dataOutFlow
    DataOutSecurityMonitor dataOutSecurityMonitor = logAuditService.getBaseMapper()
        .findDataOutTotalAndFlow(startTime, endTime);
    if (Long.parseLong(dataOutSecurityMonitor.getDataOutTotal()) == 0L) {
      log.debug("开始时间：{}， 结束时间：{}, 该时间段内无出域数据", convertScheduledTime(startTime), convertScheduledTime(endTime));
      return;
    }
    try {
      // 聚合时间 scheduledTime
      String scheduledTime = this.convertScheduledTime(endTime);
      dataOutSecurityMonitor.setScheduledTime(scheduledTime);
      // 个人信息出域 personDataOut
      PersonDataOutBean personDataOut = this.getPersonDataOutBean(startTime, endTime);
      dataOutSecurityMonitor.setPersonDataOut(personDataOut);
      // 数据跨地域传输 dataOutArea
      List<DataOutAreaBean> dataOutArea = this.getDataOutAreaBean(startTime, endTime);
      dataOutSecurityMonitor.setDataOutArea(dataOutArea);
      // 敏感信息出域情况 outDataSensitive
      List<OutDataSensitiveBean> outDataSensitive = this.getOutDataSensitive(startTime, endTime);
      dataOutSecurityMonitor.setOutDataSensitive(outDataSensitive);
      // 数据出域协议 dataOutProtocol
      List<DataOutProtocolBean> dataOutProtocol = logAuditService.getBaseMapper().findDataOutProtocol(startTime, endTime);
      dataOutSecurityMonitor.setDataOutProtocol(dataOutProtocol);
      //发送kafka数据
      String message = JSONUtil.toJsonStr(dataOutSecurityMonitor);
      this.send(kafkaProducer, kafkaTopic, message);
      log.debug("发送到kafka指定主题：{} 的数据为：{}", kafkaTopic, message);
    } catch (Exception e) {
      log.error("DataEye数据出域安全监测预统计数据处理异常：{}", e);
    }
  }

  /**
   * 16位时间戳转换成时间给是
   *
   * @param timeLong 时间
   *
   * @return java.lang.String
   *
   * @author zhen.li
   * @date 2023/6/15 15:04
   */
  private String convertScheduledTime(Long timeLong) {
    return LocalDateTimeUtil.of(timeLong / 1000L).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
  }

  /**
   * 统计个人信息出域
   *
   * @param startTime 开始时间
   * @param endTime   结束时间
   *
   * @return com.dbappsecurity.aas.module.aidsc.datastatistics.entity.PersonDataOutBean
   *
   * @author zhen.li
   * @date 2023/6/14 15:52
   */
  private PersonDataOutBean getPersonDataOutBean(Long startTime, Long endTime) {
    // 个人信息出域 personDataOut -- 个人数据出域量 dataOutPersonTotal, 涉及人数 personTotal, 个人信息统计 personSensitive
    // 数据出域个人数据标签
    String personalSensitiveDataTagName = appConfig.getDefaultPersonalSensitiveDataTagName();
    String personalInfoDataTagName = "身份证";
    // 个人数据出域量 不去重总量
    Long dataOutPersonTotal = this.getPersonDataTagTotal(startTime, endTime, personalSensitiveDataTagName, false);
    // 涉及人数 去重数据量
    Long personTotal = this.getPersonDataTagTotal(startTime, endTime, personalInfoDataTagName, true);
    PersonDataOutBean personDataOut = new PersonDataOutBean();
    personDataOut.setDataOutPersonTotal(dataOutPersonTotal.toString());
    personDataOut.setPersonTotal(personTotal.toString());
    // 个人信息统计
    List<OutDataSensitiveBean> personSensitive = this.getPersonSensitiveTagName(startTime, endTime,
        personalSensitiveDataTagName);
    personDataOut.setPersonSensitive(personSensitive);
    return personDataOut;
  }

  /**
   * 统计个人数据标签的数据量
   *
   * @param startTime                    开始时间
   * @param endTime                      结束时间
   * @param personalSensitiveDataTagName 个人数据标签
   * @param distinct                     是否去重 true 去重 false 不去重
   *
   * @return java.lang.Long 数据标签的数据量
   *
   * @author zhen.li
   * @date 2023/6/14 13:51
   */
  private Long getPersonDataTagTotal(Long startTime, Long endTime, String personalSensitiveDataTagName,
      boolean distinct) {
    long personDataTagTotal = 0L;
    // 默认的个人信息数据标签
    Set<String> defaultDataTagNameSet = CollUtil.set(false, personalSensitiveDataTagName.split(StringPool.COMMA));
    List<String> dataTagHitDetailsList = logAuditService.getBaseMapper()
        .findSensitiveTagDataOut(startTime, endTime, personalSensitiveDataTagName);
    for (String dataTagHitDetails : dataTagHitDetailsList) {
      JSONObject dataTagJson = JSONObject.parseObject(dataTagHitDetails);
      // 实际查询出来的数据标签
      Set<String> personalDataTagNameSet = dataTagJson.keySet();
      // 默认数据标签与真实数据标签求交集，得到需要统计到出域量的数据标签
      Set<String> distinctDataTagNameSet = CollUtil.intersectionDistinct(defaultDataTagNameSet, personalDataTagNameSet);
      for (String dataTagName : distinctDataTagNameSet) {
        JSONArray dataTagValueArray = dataTagJson.getJSONArray(dataTagName);
        long size = dataTagValueArray.size();
        if (distinct) {
          size = dataTagValueArray.stream().distinct().count();
        }
        personDataTagTotal += size;
      }
    }
    return personDataTagTotal;
  }

  /**
   * 获取个人消息统计 不去重数量
   *
   * @param startTime                    开始时间
   * @param endTime                      结束时间
   * @param personalSensitiveDataTagName 个人数据标签
   *
   * @return java.util.List<com.dbappsecurity.aas.module.aidsc.datastatistics.entity.OutDataSensitiveBean>
   *
   * @author zhen.li
   * @date 2023/6/14 15:01
   */
  private List<OutDataSensitiveBean> getPersonSensitiveTagName(Long startTime, Long endTime,
      String personalSensitiveDataTagName) {
    // 获取数据标签命中详情集合
    List<String> dataTagHitDetailsList = logAuditService.getBaseMapper()
        .findSensitiveTagDataOut(startTime, endTime, personalSensitiveDataTagName);
    List<String> dataTagNameList = CollUtil.toList(personalSensitiveDataTagName.split(StringPool.COMMA));
    List<OutDataSensitiveBean> personSensitive = this.getOutDataSensitiveBean(dataTagNameList, dataTagHitDetailsList);
    return personSensitive.stream().filter(bean -> Long.parseLong(bean.getNum()) > 0).collect(Collectors.toList());
  }

  /**
   * 统计数据跨地域传输
   *
   * @param startTime 开始时间
   * @param endTime   结束时间
   *
   * @return java.util.List<com.dbappsecurity.aas.module.aidsc.datastatistics.entity.DataOutAreaBean>
   *
   * @author zhen.li
   * @date 2023/6/14 16:13
   */
  private List<DataOutAreaBean> getDataOutAreaBean(Long startTime, Long endTime) {
    List<DataOutAreaBean> dataOutArea = new LinkedList<>();
    List<DataOutAreaBO> dataOutAreaBOList = logAuditService.getBaseMapper().findDataOutAreaBOList(startTime, endTime);
    dataOutAreaBOList.forEach(bo -> {
      // 是否处境 1 是  目的地址格式 国家  0 否 目的地址格式 浙江省/杭州市 | 北京市
      Integer isDipAbroad = bo.getIsDipAbroad();
      String dipRegionName = bo.getDipRegionName();
      DataOutAreaBean bean = new DataOutAreaBean();
      if (isDipAbroad.equals(1)) {
        bean.setCountry(dipRegionName);
      } else {
        bean.setCountry("中国");
        // 包含 '/' 浙江省/杭州市
        if (dipRegionName.contains(StringPool.SLASH)) {
          String[] region = dipRegionName.split(StringPool.SLASH);
          bean.setProvince(region[0]);
          bean.setCity(region[1]);
        } else {
          // 不包含 '/' 北京市
          bean.setProvince(dipRegionName);
          bean.setCity(dipRegionName);
        }
      }
      bean.setDataOutFlow(bo.getDataOutFlow().toString());
      bean.setDataOutTotal(bo.getDataOutTotal().toString());
      dataOutArea.add(bean);
    });
    return dataOutArea;
  }

  /**
   * 获取数据标签信息出域情况
   *
   * @param dataTagNameList       数据标签集合
   * @param dataTagHitDetailsList 数据标签命中详情集合
   *
   * @return java.util.List<com.dbappsecurity.aas.module.aidsc.datastatistics.entity.OutDataSensitiveBean>
   *
   * @author zhen.li
   * @date 2023/6/15 10:21
   */
  private List<OutDataSensitiveBean> getOutDataSensitiveBean(List<String> dataTagNameList,
      List<String> dataTagHitDetailsList) {
    List<OutDataSensitiveBean> outDataSensitive = new LinkedList<>();
    dataTagNameList.forEach(dtName -> {
      OutDataSensitiveBean sensitiveBean = new OutDataSensitiveBean();
      sensitiveBean.setLabelName(dtName);
      AtomicLong dtNum = new AtomicLong(0L);
      dataTagHitDetailsList.forEach(details -> {
        JSONObject dataTagJson = JSONObject.parseObject(details);
        if (dataTagJson.containsKey(dtName)) {
          dtNum.addAndGet(dataTagJson.getJSONArray(dtName).size());
        }
      });
      sensitiveBean.setNum(String.valueOf(dtNum.get()));
      outDataSensitive.add(sensitiveBean);
    });
    return outDataSensitive;
  }

  /**
   * 统计敏感信息出域情况
   *
   * @param startTime 开始时间
   * @param endTime   结束时间
   *
   * @return java.util.List<com.dbappsecurity.aas.module.aidsc.datastatistics.entity.OutDataSensitiveBean>
   *
   * @author zhen.li
   * @date 2023/6/15 10:22
   */
  private List<OutDataSensitiveBean> getOutDataSensitive(Long startTime, Long endTime) {
    List<String> dataTagHitDetailsList = logAuditService.getBaseMapper()
        .findSensitiveTagDataOut(startTime, endTime, null);
    Set<String> dataTagNameSet = new HashSet<>();
    dataTagHitDetailsList.forEach(dataTagHitDetails -> {
      JSONObject dataTagJson = JSONObject.parseObject(dataTagHitDetails);
      dataTagNameSet.addAll(dataTagJson.keySet());
    });
    return this.getOutDataSensitiveBean(CollUtil.newArrayList(dataTagNameSet), dataTagHitDetailsList);
  }

  @Override
  public void run() {
    super.run();
  }
}
