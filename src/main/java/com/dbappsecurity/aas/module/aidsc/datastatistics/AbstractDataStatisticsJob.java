package com.dbappsecurity.aas.module.aidsc.datastatistics;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.CalendarUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.module.aidsc.AidscConfigService;
import com.dbappsecurity.aas.module.aidsc.delivery.AidscDbConfig;
import com.dbappsecurity.aas.module.audit.log.service.LogAuditService;
import com.dbappsecurity.aas.module.schedule.core.IScheduledJob;
import com.dbappsecurity.aas.module.schedule.core.ScheduledJobResultException;
import com.dbappsecurity.aas.module.schedule.entity.ScheduleJob;
import com.dbappsecurity.aas.module.schedule.service.ScheduleJobService;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * 数据预统计抽象公共父类
 * <br>
 * 代码逻辑：
 * <ul>
 *   <li>1.根据子类bean名称查询t_schedule_job表中数据(子类 bean名称 = schedule_job_bean_name字段值)。</li>
 *   <li>1.1查询到数据</li>
 *   <li>1.1.1校验各项配置参数的正确性，不正确直接抛出异常，结束定时任务</li>
 *   <li>1.1.2执行定时任务</li>
 *   <li>1.2查询不到数据，直接抛出异常，结束定时任务</li>
 * </ul>
 * <br>
 * 注意事项：
 * <ul>
 *   <li>1.统计周期是固定十分钟</li>
 *   <li>2.延时统计，当前统计上一个十分钟周期的数据</li>
 *   <li>3.十分钟周期的范围必须落在[0,10) [10,20) [20,30) [30,40) ... ... [50,60)之间</li>
 *   <li>4.要考虑ck数据入库可能存在延时问题，因此需要查询数据库中最新的一条ck入库时间，然后从这条数据的上一个十分钟周期向前开始统计。</li>
 *   <li>5.每次统计实时保存周期结束时间戳到t_schedule_job的schedule_job_exe_cursor字段(时间游标)，改时间游标必定是周期10的整数倍，即落在0 10 20 30 ... ... 这些分钟上</li>
 * </ul>
 *
 * @author stream.shen
 * @ClassName AbstractDataStatisticsJob.java
 * @createTime 2023/2/28 20:57:00
 */
@Slf4j
public abstract class AbstractDataStatisticsJob implements IScheduledJob {

  /**
   * 统计周期 一次推送10分钟的数据
   */
  private static final Integer PERIOD = 10;

  protected final LogAuditService logAuditService;

  private final AidscConfigService aidscConfigService;

  private final ScheduleJobService scheduleJobService;

  protected final AppConfig appConfig;

  protected final JdbcTemplate clickhouseJdbcTemplate;

  public AbstractDataStatisticsJob(LogAuditService logAuditService,
      AidscConfigService aidscConfigService, ScheduleJobService scheduleJobService, AppConfig appConfig,
      JdbcTemplate clickhouseJdbcTemplate) {
    this.logAuditService = logAuditService;
    this.aidscConfigService = aidscConfigService;
    this.scheduleJobService = scheduleJobService;
    this.appConfig = appConfig;
    this.clickhouseJdbcTemplate = clickhouseJdbcTemplate;
  }

  @Override
  public void exec() {
    String key = this.getClassBeanName();
    log.debug("获取到定时任务bean对象名称：{}", key);
    ScheduleJob scheduleJob = this.getScheduleJob();
    log.debug("获取到定时任务配置信息：{}", scheduleJob);

    AidscDbConfig aidscDbConfig = this.aidscConfigService.getAidscConfig();
    //校验是否启用数据管控平台
    if (aidscDbConfig.getAidscEnable() == 0) {
      log.debug("Aidsc未启用，结束定时任务");
      throw new ScheduledJobResultException(1, "Aidsc未启用，结束定时任务", scheduleJob)
          .setWriteSystemAlarm(false);
    }
    String kafkaAddress = aidscDbConfig.getAidscKafkaAddress();
    if (CharSequenceUtil.isBlank(kafkaAddress)) {
      log.error("Aidsc未配置kafka发送地址(kafkaAddress)，结束定时任务");
      throw new ScheduledJobResultException(0, "Aidsc未配置kafka发送地址(kafkaAddress)，结束定时任务", scheduleJob);
    }
    KafkaProducer<String, String> kafkaProducer = null;
    try {
      kafkaProducer = this.buildKafkaProducer(
          kafkaAddress, this.appConfig.getAidsc().getKafka());
      if (ObjectUtil.isNull(scheduleJob)) {
        log.error("获取定时任务{}配置信息失败，结束定时任务", key);
        throw new ScheduledJobResultException(0, "获取定时任务" + key + "配置信息失败，结束定时任务", scheduleJob);
      }
      String parameter = scheduleJob.getScheduleJobParameter();
      if (CharSequenceUtil.isBlank(parameter)) {
        log.error("定时任务{}配置信息 schedule_job_parameter字段为空，结束定时任务", key);
        throw new ScheduledJobResultException(0, "定时任务" + key + "配置信息 schedule_job_parameter字段为空，结束定时任务", scheduleJob);
      }
      JSONObject jsonObject;
      try {
        jsonObject = JSONObject.parseObject(parameter);
      } catch (Exception e) {
        log.error("定时任务{}配置信息schedule_job_parameter字段反序列化JSONObject异常，解析原始字段为{}", key, parameter, e);
        throw new ScheduledJobResultException(0,
            "定时任务" + key + "配置信息schedule_job_parameter字段反序列化JSONObject异常，解析原始字段为" + parameter, scheduleJob);
      }
      String kafkaTopic = (String) jsonObject.get("kafkaTopic");
      if (CharSequenceUtil.isBlank(kafkaTopic)) {
        log.error(
            "定时任务{}配置信息 schedule_job_parameter字段配置的 kafkaTopic 为空，请配置{\"kafkaTopic\":\"\",\"sqlTemplate\":\"\",\"sendTemplate\":\"\"}格式字符串，结束定时任务",
            key);
        throw new ScheduledJobResultException(0, "定时任务" + key
            + "配置信息 schedule_job_parameter字段配置的 kafkaTopic 为空，请配置{\"kafkaTopic\":\"\",\"sqlTemplate\":\"\",\"sendTemplate\":\"\"}格式字符串，结束定时任务",
            scheduleJob);
      }
      String sqlTemplate = (String) jsonObject.get("sqlTemplate");
      if (CharSequenceUtil.isBlank(sqlTemplate)) {
        log.error(
            "定时任务{}配置信息 schedule_job_parameter字段配置的 sqlTemplate 为空，请配置{\"kafkaTopic\":\"\",\"sqlTemplate\":\"\",\"sendTemplate\":\"\"}格式字符串，结束定时任务",
            key);
        throw new ScheduledJobResultException(0, "定时任务" + key
            + "配置信息 schedule_job_parameter字段配置的 sqlTemplate 为空，请配置{\"kafkaTopic\":\"\",\"sqlTemplate\":\"\",\"sendTemplate\":\"\"}格式字符串，结束定时任务",
            scheduleJob);
      } else {
        log.info("执行sql为：{}", sqlTemplate);
      }
      String sendTemplate = (String) jsonObject.get("sendTemplate");
      if (CharSequenceUtil.isBlank(sqlTemplate)) {
        log.error(
            "定时任务{}配置信息 schedule_job_parameter字段配置的 sendTemplate 为空，请配置{\"kafkaTopic\":\"\",\"sqlTemplate\":\"\",\"sendTemplate\":\"\"}格式字符串，结束定时任务",
            key);
        throw new ScheduledJobResultException(0, "定时任务" + key
            + "配置信息 schedule_job_parameter字段配置的 sendTemplate 为空，请配置{\"kafkaTopic\":\"\",\"sqlTemplate\":\"\",\"sendTemplate\":\"\"}格式字符串，结束定时任务",
            scheduleJob);
      } else {
        log.info("数据模板为：{}", sendTemplate);
      }

      long startCursor, endCursor;
      //获取数据库中保存的时间游标
      String exeCursorStr = scheduleJob.getScheduleJobExeCursor();
      if (CharSequenceUtil.isNotBlank(exeCursorStr)) {
        if (CharSequenceUtil.isNumeric(exeCursorStr) && CharSequenceUtil.length(exeCursorStr) == 16) {
          //校验游标是否是默认周期10分钟的整数倍
          DateUtil.calendar(TimeUnit.MICROSECONDS.toMillis(Long.parseLong(exeCursorStr)));
          DateUtil.minute(DateUtil.date(TimeUnit.MICROSECONDS.toMillis(Long.parseLong(exeCursorStr))));
          boolean isPeriodMinMultiple =
              DateUtil.minute(DateUtil.date(TimeUnit.MICROSECONDS.toMillis(Long.parseLong(exeCursorStr)))) % PERIOD
                  == 0;
          if (!isPeriodMinMultiple) {
            log.error("定时任务{}配置信息 schedule_job_exe_cursor 字段为{} 不是默认统计周期10分钟的整数倍，存在数据重复统计风险，停止定时任务", key, exeCursorStr);
            throw new ScheduledJobResultException(0, "定时任务" + key + "配置信息 schedule_job_exe_cursor 字段为" + exeCursorStr
                + " 不是默认统计周期10分钟的整数倍，存在数据重复统计风险，停止定时任务", scheduleJob);
          }
          //数据库中的游标有效 从游标开始进行统计
          startCursor = Long.parseLong(exeCursorStr);
          //获取数据库中当前审计日志的最新时间(event_time)
          endCursor = logAuditService.getBaseMapper().getLastEventTime();
        } else {
          //数据库中的游标无效，不执行定时任务，抛出异常
          log.error("定时任务{}配置信息 schedule_job_exe_cursor 字段无效，原始数据为：{}，停止定时任务", key, exeCursorStr);
          throw new ScheduledJobResultException(0,
              "定时任务" + key + "配置信息 schedule_job_exe_cursor 字段无效，原始数据为：" + exeCursorStr + "，停止定时任务", scheduleJob);
        }
      } else {
        //数据库中的游标不存在 说明是第一次执行定时任务 从数据库中最早的数据开始进行统计
        startCursor = logAuditService.getBaseMapper().getFirstEventTime();
        endCursor = logAuditService.getBaseMapper().getLastEventTime();
      }
      //构建查询时间区间集合
      List<AidscDataStatisticsTimeIntervalRecord> aidscDataStatisticsTimeIntervalRecords = this.generateTimeIntervals(
          startCursor, endCursor);
      List<AidscDataStatisticsTimeIntervalRecord> successList = new ArrayList<>();
      List<AidscDataStatisticsTimeIntervalRecord> failureList = new ArrayList<>();
      for (AidscDataStatisticsTimeIntervalRecord interval : aidscDataStatisticsTimeIntervalRecords) {
        try {
          this.doDataQueryAndProcessing(sqlTemplate, sendTemplate, kafkaProducer, kafkaTopic,
              interval);
          successList.add(interval);
        } catch (Exception e) {
          //记录发送失败的详细信息
          log.error("数据预统计执行异常：{},{}-{}时间范围内数据未完全发送成功",e.getMessage(),interval.getStartTime(),interval.getEndTime(),e);
          failureList.add(interval.setErrorDesc(e.getMessage()));
        }finally {
          //更新数据库游标
          scheduleJob.setScheduleJobExeCursor(String.valueOf(interval.getEndTime()));
          scheduleJobService.updateById(scheduleJob);
          log.debug("更新{}定时任务对应的数据库游标为：{}", key, interval.getEndTime());
        }
      }
      StringBuilder result = new StringBuilder();
      if(CollectionUtil.isNotEmpty(successList)){
        result.append("成功统计如下时间范围内的数据：");
        result.append(successList.stream()
            .map(t -> t.getStartTime() + "-" + t.getEndTime() + "成功发送" + t.getSuccessSendCount() + "条").collect(
                Collectors.joining(StringPool.COMMA)));
        result.append("\n");
      }
      if(CollectionUtil.isNotEmpty(failureList)){
        result.append("发送失败如下时间范围内的数据：");
        result.append(failureList.stream()
            .map(t->t.getStartTime() + "-" + t.getEndTime()+"：异常原因"+t.getErrorDesc())
            .collect(Collectors.joining("\n")));
      }

      throw new ScheduledJobResultException(1, result.toString(), scheduleJob);
    } finally {
      //kafka生产者用完之后一定要记得关闭
      if (kafkaProducer != null) {
        kafkaProducer.close();
      }
    }
  }

  /**
   * 生成时间范围集合
   *
   * @param startCursor 起始时间游标
   * @param endCursor   结束时间游标
   *
   * @return java.util.List<com.dbappsecurity.aas.module.aidsc.datastatistics.TimeInterval>
   *
   * @author stream.shen
   * @date 2023/3/4 14:13
   */
  private List<AidscDataStatisticsTimeIntervalRecord> generateTimeIntervals(long startCursor, long endCursor) {
    List<AidscDataStatisticsTimeIntervalRecord> aidscDataStatisticsTimeIntervalRecordList = new ArrayList<>();
    //获取开始游标startCursor之前第一次出现的周期边界值。
    long startCursorMills = TimeUnit.MICROSECONDS.toMillis(startCursor);
    int endStart = DateUtil.minute(DateUtil.date(startCursorMills));
    Calendar startCursorCalendar = CalendarUtil.calendar(startCursorMills);
    startCursorCalendar.add(Calendar.MINUTE, -((endStart % PERIOD == 0) ? 0 : endStart % PERIOD));
    startCursorCalendar.set(Calendar.SECOND, 0);
    startCursorCalendar.set(Calendar.MILLISECOND, 0);
    long finalStartCursor = startCursorCalendar.getTimeInMillis() * 1000L;
    //获取结束游标endCursor之前第一次出现的周期边界值。
    long endCursorMills = TimeUnit.MICROSECONDS.toMillis(endCursor);
    int minEnd = DateUtil.minute(DateUtil.date(endCursorMills));
    Calendar endCursorCalendar = CalendarUtil.calendar(endCursorMills);
    endCursorCalendar.add(Calendar.MINUTE, -((minEnd % PERIOD == 0) ? 0 : minEnd % PERIOD));
    endCursorCalendar.set(Calendar.SECOND, 0);
    endCursorCalendar.set(Calendar.MILLISECOND, 0);
    long finalEndCursor = endCursorCalendar.getTimeInMillis() * 1000L;

    log.debug("最终计算得到的时间统计周期范围为{}-{}", finalStartCursor, finalEndCursor);
    if (finalStartCursor >= finalEndCursor) {
      log.error("原始时间统计周期范围为{}-{}.最终计算得到的时间统计周期范围为{}-{}, 起始时间大于等于结束时间，结束定时任务", startCursor, endCursor, finalStartCursor,
          finalEndCursor);
      throw new ScheduledJobResultException(0,
          "最终计算得到的时间统计周期范围为" + finalStartCursor + "-" + finalEndCursor + ", 起始时间大于等于结束时间，结束定时任务", this.getScheduleJob())
          .setWriteSystemAlarm(false);
    }

    while (startCursorCalendar.compareTo(endCursorCalendar) < 0) {
      AidscDataStatisticsTimeIntervalRecord aidscDataStatisticsTimeIntervalRecord = new AidscDataStatisticsTimeIntervalRecord();
      aidscDataStatisticsTimeIntervalRecordList.add(aidscDataStatisticsTimeIntervalRecord);
      aidscDataStatisticsTimeIntervalRecord.setStartTime(startCursorCalendar.getTimeInMillis() * 1000L);
      startCursorCalendar.add(Calendar.MINUTE, PERIOD);
      aidscDataStatisticsTimeIntervalRecord.setEndTime(startCursorCalendar.getTimeInMillis() * 1000L);
    }

    return aidscDataStatisticsTimeIntervalRecordList;
  }

  /**
   * kafka消息生产者构造者
   *
   * @param brokerList         kakfa服务地址
   * @param producerProperties 生产者参数
   *
   * @return org.apache.kafka.clients.producer.KafkaProducer<java.lang.String, java.lang.String>
   *
   * @author stream.shen
   * @date 2023/3/4 15:03
   */
  private KafkaProducer<String, String> buildKafkaProducer(String brokerList, Map<String, String> producerProperties) {
    Properties p = new Properties();
    //kafka地址，多个地址用逗号分割
    p.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, brokerList);
    p.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
    p.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
    p.put(ProducerConfig.ACKS_CONFIG, "1");
    p.put(ProducerConfig.RETRIES_CONFIG, "1");
    //超时时间限制
    p.put(ProducerConfig.REQUEST_TIMEOUT_MS_CONFIG, "2000");
    //最大等待时间
    p.put(ProducerConfig.MAX_BLOCK_MS_CONFIG, "1000");
    //批量发送时最大批量数据量，bytes，设置为与消费者拉取日志的最大数据量相同
    p.put(ProducerConfig.BATCH_SIZE_CONFIG, "10485760");
    //批量发送时最大等待时间（毫秒）
    p.put(ProducerConfig.LINGER_MS_CONFIG, "1000");
    //消息压缩
    p.put(ProducerConfig.COMPRESSION_TYPE_CONFIG, "lz4");
    //生产者标识，用来区分整个服务中所有的生产者
    p.put(ProducerConfig.CLIENT_ID_CONFIG, "AAS-AiDSC-" + System.currentTimeMillis() + RandomUtil.randomString(6));

    if (MapUtil.isNotEmpty(producerProperties)) {
      p.putAll(producerProperties);
    }

    log.info("构建Aidsc数据预统计发送kafka客户端，属性：{}", p);

    //其他配置保持默认就够了
    return new KafkaProducer<>(p);
  }

  /**
   * 发送数据到指定kafka主题
   *
   * @param kafkaProducer kafka消息生产者
   * @param topic         主题
   * @param message       消息数据
   *
   * @return void
   *
   * @author stream.shen
   * @date 2023/3/4 14:42
   */
  protected void send(KafkaProducer<String, String> kafkaProducer, String topic, String message) {
    try {
      ProducerRecord<String, String> producerRecord = new ProducerRecord<>(
          topic, null, null, message);
       kafkaProducer.send(producerRecord);
    } catch (Exception e) {
      log.error("kafka发送数据异常:", e);
    }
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
  protected void doDataQueryAndProcessing(String sqlTemplate, String sendTemplate,
      KafkaProducer<String, String> kafkaProducer,
      String kafkaTopic, AidscDataStatisticsTimeIntervalRecord interval) {
    List<Map<String, Object>> result = clickhouseJdbcTemplate.queryForList(sqlTemplate, interval.getStartTime(),
        interval.getEndTime());
    log.debug("周期{}-{}从数据库查询到的数据为：{}", interval.getStartTime(), interval.getEndTime(), result);
    for (Map<String, Object> map : result) {
      //数据库数据统计，统计时间改成13位时间戳
      map.put("statistic_time", interval.getStartTime() / 1000L);
      JSONObject message = this.dataProcessing(map, sendTemplate);
      //发送kafka数据
      if (ObjectUtil.isNotNull(message)) {
        this.send(kafkaProducer, kafkaTopic, message.toString());
      }
      log.debug("发送到kafka指定主题：{} 的数据为：{}", kafkaTopic, message);
      interval.setSuccessSendCount(interval.getSuccessSendCount() + 1L);
    }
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
  }

}
