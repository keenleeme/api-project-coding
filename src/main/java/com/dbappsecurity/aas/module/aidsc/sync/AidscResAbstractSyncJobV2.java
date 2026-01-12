package com.dbappsecurity.aas.module.aidsc.sync;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.loader.LazyFunLoader;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.thread.ThreadFactoryBuilder;
import cn.hutool.core.thread.ThreadUtil;
import cn.hutool.core.util.RandomUtil;
import com.alibaba.fastjson.JSONObject;
import com.dbappsecurity.aas.common.enums.EventListenerOrders;
import com.dbappsecurity.aas.event.ResUrlToApiEvent;
import com.dbappsecurity.aas.module.aidsc.AidscConfigService;
import com.dbappsecurity.aas.module.aidsc.delivery.AidscDbConfig;
import com.dbappsecurity.aas.module.aidsc.delivery.AidscYmlDeliveryConfig;
import com.dbappsecurity.aas.module.aidsc.delivery.CountingMaskTimer;
import com.dbappsecurity.aas.module.schedule.core.IScheduledJob;
import com.dbappsecurity.aas.module.schedule.core.ScheduledJobResultException;
import com.dbappsecurity.aas.module.schedule.entity.ScheduleJob;
import com.dbappsecurity.aas.module.schedule.mapper.ScheduleJobMapper;
import com.google.common.collect.Queues;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.text.StringSubstitutor;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * 定时向Aidsc同步资源公共父类V2
 *
 * @author stream.shen
 * @ClassName AidscResAbstractSyncJobV2.java
 * @createTime 2024/7/11 14:48:00
 */
@Slf4j
public abstract class AidscResAbstractSyncJobV2 implements IScheduledJob {

  private final AidscYmlDeliveryConfig aidscYmlDeliveryConfig;

  private AidscDbConfig aidscDbConfig;

  private final JdbcTemplate postgresJdbcTemplate;

  private final ScheduleJobMapper scheduleJobMapper;

  private final AidscConfigService aidscConfigService;

  private StringBuilder paramErrorCollector;

  private ScheduleJob scheduleJob;

  private String kafkaTopic;

  private String sqlTemplate;

  private String dataTemplate;

  private String cursor;

  private KafkaProducer<String, String> kafkaProducer;

  private LazyFunLoader<CountingMaskTimer> kafkaCountingMaskTimerLoader;

  private final LinkedBlockingQueue<String> resIdLinkedBlockingQueue;

  private final ScheduledExecutorService executorService;

  public AidscResAbstractSyncJobV2(ScheduleJobMapper scheduleJobMapper,
      AidscYmlDeliveryConfig aidscYmlDeliveryConfig,
      AidscConfigService aidscConfigService,
      JdbcTemplate postgresJdbcTemplate) {
    this.scheduleJobMapper = scheduleJobMapper;
    this.aidscYmlDeliveryConfig = aidscYmlDeliveryConfig;
    this.postgresJdbcTemplate = postgresJdbcTemplate;
    this.aidscConfigService = aidscConfigService;
    this.resIdLinkedBlockingQueue = new LinkedBlockingQueue<>();
    this.executorService = this.initExecutorService();
    this.executorService.scheduleAtFixedRate(this::send, 5L, 5, TimeUnit.MINUTES);
  }


  @Override
  public void run() {
    boolean isAcquireLock =  this.acquireSingletonLock();
    if(!isAcquireLock){
      return;
    }
    try {
      this.loadParams(false);
      this.exec();
      this.updateCursor();
    } catch (ScheduledJobResultException e) {
      throw e;
    } catch (Exception e) {
      throw new ScheduledJobResultException(0, e.getMessage() + "\n" + Arrays.toString(e.getStackTrace()),
          this.scheduleJob);
    } finally {
      this.clearParams();
      this.releaseSingletonLock();
    }
  }

  private ScheduledExecutorService initExecutorService() {
    ThreadFactory threadFactory = new ThreadFactoryBuilder()
        .setNamePrefix(this.getClass() + "-specify-id-delivery-")
        .setDaemon(true)
        .setUncaughtExceptionHandler(
            (t, e) -> log.warn("Aidsc资产上报-{}-指定资产主键ID上报出现未知异常", this.getClassBeanName(), e))
        .build();
    return Executors.newScheduledThreadPool(1, threadFactory);
  }

  private boolean acquirePollingSingletonLock(int pollingTimes, Duration pollingInterval) {
    boolean flag = false;
    for (int i = 0; i < pollingTimes; ++i) {
      if (this.getSingletonExecutionLock()
          .compareAndSet(true, false)) {
        //获取到锁
        flag = true;
        break;
      } else {
        log.info("Aidsc资产上报-{}-立即向Aidsc平台同步资源第{}次尝试获取锁失败，静默{}s",this.getClassBeanName(),i,pollingInterval.getSeconds());
        //当前已有程序在运行 沉睡固定时间后再次轮询
        ThreadUtil.sleep(pollingInterval.toMillis());
      }
    }
    if (!flag) {
      //多次尝试都获取不到锁
      log.info("Aidsc资产上报-{}-立即向Aidsc平台同步资源多次尝试获取锁失败，退出程序", getClassBeanName());
    }
    return flag;
  }

  private boolean acquireSingletonLock() {
    if (!this.getSingletonExecutionLock().compareAndSet(true, false)) {
      log.warn("Aidsc资产上报-{}-当前定时任务正在运行，不可同时多个运行，退出程序", getClassBeanName());
      return false;
    }else {
      return true;
    }
  }

  private void releaseSingletonLock() {
    this.getSingletonExecutionLock().set(true);
  }

  public void execImmediately(int pollingTimes, Duration pollingInterval, String cursor,
      String kafkaTopic, String kafkaBrokerList) {
    boolean isAcquireLick = this.acquirePollingSingletonLock(pollingTimes, pollingInterval);
    if(!isAcquireLick){
      return;
    }
    try {
      this.loadParams(true);
      if (CharSequenceUtil.isNotBlank(cursor)) {
        this.cursor = cursor;
      }
      if (CharSequenceUtil.isNotBlank(kafkaTopic)) {
        this.kafkaTopic = kafkaTopic;
      }
      if (CharSequenceUtil.isNotBlank(kafkaBrokerList)) {
        this.kafkaProducer.flush();
        this.kafkaProducer.close();
        this.kafkaProducer = this.loadKafkaProducer(kafkaBrokerList,
            this.aidscYmlDeliveryConfig.getKafka(), this.paramErrorCollector);
      }
      this.exec();
      this.updateCursor();
    } catch (Exception e){
      log.error("Aidsci资产上报-{}-立即向平台同步资源异常",this.getClassBeanName(),e);
    }finally {
      this.clearParams();
      this.releaseSingletonLock();
    }
  }

  public void execAll(int pollingTimes, Duration pollingInterval, String kafkaTopic, String kafkaBrokerList) {
    this.execImmediately(pollingTimes, pollingInterval, "1970-01-01 00:00:00.000000", kafkaTopic, kafkaBrokerList);
  }

  @Override
  public void exec() throws InterruptedException {
    this.postgresJdbcTemplate.query(CharSequenceUtil.replace(this.sqlTemplate, "#{p}", this.cursor),
        this::rowCallbackHandler);
  }

  @Override
  public void dataDeal(Map<String, Object> data) {
    Object time = data.get("create_time");
    if (time != null) {
      this.cursor = time.toString();
    }
    Object appName = data.get("app_name");
    if(appName != null){
      data.put("app_name",this.quote((String) appName));
    }
    Object appDomain = data.get("app_domain");
    if(appDomain != null){
      data.put("app_domain",this.quote((String) appDomain));
    }
  }

  public void rowCallbackHandler(ResultSet resultSet) {
    if (this.kafkaCountingMaskTimerLoader.get().isBlocked()) {
      throw new ScheduledJobResultException(0, "连续参数发送kafka数据异常，立即结束当前定时任务", this.scheduleJob);
    }
    Map<String, Object> result = null;
    try {
      result = this.dataExtract(resultSet);
      this.dataDeal(result);
      String finalSendMessage = new StringSubstitutor(result).replace(this.dataTemplate);
      ProducerRecord<String, String> producerRecord = new ProducerRecord<>(
          this.kafkaTopic, null, null, finalSendMessage);
      this.kafkaProducer.send(producerRecord, this::onCompletion);
    } catch (Exception e) {
      log.error("Aidsc资产上报-{}-流式查询数据处理上报异常，跳过当前数据：{}", this.getClassBeanName(), result, e);
    }
  }

  private Map<String, Object> dataExtract(ResultSet resultSet) throws SQLException {
    Map<String, Object> result = new HashMap<>();
    ResultSetMetaData metaData = resultSet.getMetaData();
    for (int i = 1; i <= metaData.getColumnCount(); ++i) {
      result.put(metaData.getColumnName(i), resultSet.getObject(i));
    }
    return result;
  }

  private void onCompletion(RecordMetadata metadata, Exception exception) {
    if (exception != null) {
      //有异常，发送失败
      log.error("{}发送kafka数据异常", this.getClassBeanName(), exception);
      this.kafkaCountingMaskTimerLoader.get().increaseExceptionTimes();
    } else {
      //无异常，发送成功
      this.kafkaCountingMaskTimerLoader.get().clearExceptionTimes();
    }
  }

  private void loadParams(boolean isIgnoreEnable) {
    this.aidscDbConfig = this.aidscConfigService.getAidscConfig();
    if (!isIgnoreEnable && this.aidscDbConfig.getAidscEnable() == 0) {
      throw new ScheduledJobResultException(1, "Aisc资产上报-" + this.getClassBeanName() + "-功能未启用，结束定时任务",
          this.getScheduleJob())
          .setWriteSystemAlarm(false);
    }
    this.paramErrorCollector = new StringBuilder();
    this.scheduleJob = this.loadScheduleJob(this.paramErrorCollector);
    this.cursor = this.loadCursor(this.scheduleJob);
    ResScheduleJobParam resScheduleJobParam = this.loadResScheduleJobParam(this.scheduleJob, this.paramErrorCollector);
    this.kafkaTopic = this.loadKafkaTopic(resScheduleJobParam, this.paramErrorCollector);
    this.sqlTemplate = this.loadSqlTemplate(resScheduleJobParam, this.paramErrorCollector);
    this.dataTemplate = this.loadDataTemplate(resScheduleJobParam, this.paramErrorCollector);
    this.kafkaProducer = this.loadKafkaProducer(this.aidscDbConfig.getAidscKafkaAddress(),
        this.aidscYmlDeliveryConfig.getKafka(), this.paramErrorCollector);
    this.kafkaCountingMaskTimerLoader = LazyFunLoader.on(() ->
        new CountingMaskTimer("Aidsc资产上报-" + this.getClassBeanName() + "kafka上报数据",
            this.aidscYmlDeliveryConfig));
    this.checkParamErrorCollector(this.paramErrorCollector);
  }

  private void checkParamErrorCollector(StringBuilder paramErrorCollector) {
    if (paramErrorCollector.isEmpty()) {
      log.info("Aidsc资产上报-{}-加载参数成功:"
              + "kafkaTopic-{}"
              + "kafkaBrokerList-{}"
              + "sqlTemplate-{}"
              + "dataTemplate-{}",
          this.getClassBeanName(), this.kafkaTopic,
          this.aidscDbConfig.getAidscKafkaAddress(),
          this.sqlTemplate, this.dataTemplate);
    } else {
      String errorStr = paramErrorCollector.toString();
      log.info("Aidsc资产上报-{}-加载参数异常：{}",
          this.getClassBeanName(), errorStr);
      throw new ScheduledJobResultException(0, "Aidsc资产上报-"
          + this.getClassBeanName() + "-加载参数异常："
          + errorStr, scheduleJob);
    }
  }

  private void clearParams() {
    this.aidscDbConfig = null;
    this.kafkaTopic = null;
    this.sqlTemplate = null;
    this.dataTemplate = null;
    this.cursor = null;
    if (this.kafkaProducer != null) {
      this.kafkaProducer.flush();
      this.kafkaProducer.close();
      this.kafkaProducer = null;
    }
    this.paramErrorCollector = null;
    this.kafkaCountingMaskTimerLoader = null;
  }

  private void updateCursor() {
    if (!this.kafkaCountingMaskTimerLoader.get().isBlocked()) {
      //只在kafka能正常发送的情况下完整执行完整个发送后才更新数据库游标，宁可重复发送数据确保Aidsc一定入库。
      ScheduleJob sinkScheduleJob = new ScheduleJob();
      sinkScheduleJob.setScheduleJobId(this.scheduleJob.getScheduleJobId());
      sinkScheduleJob.setScheduleJobExeCursor(StringUtils.rightPad(this.cursor,26,"0"));
      scheduleJobMapper.updateById(sinkScheduleJob);
    }
  }

  private KafkaProducer<String, String> loadKafkaProducer(String kafkaBrokerList,
      Map<String, String> producerProperties,
      StringBuilder paramErrorCollector) {
    Properties p = new Properties();
    if (CharSequenceUtil.isBlank(kafkaBrokerList)) {
      paramErrorCollector
          .append("t_system_config表aidscKafkaAddress为空。\n");
      return null;
    }
    p.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, kafkaBrokerList);
    p.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
    p.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
    p.put(ProducerConfig.ACKS_CONFIG, "1");
    p.put(ProducerConfig.RETRIES_CONFIG, "1");
    p.put(ProducerConfig.REQUEST_TIMEOUT_MS_CONFIG, "2000");
    p.put(ProducerConfig.MAX_BLOCK_MS_CONFIG, "1000");
    p.put(ProducerConfig.BATCH_SIZE_CONFIG, "10485760");
    p.put(ProducerConfig.LINGER_MS_CONFIG, "1000");
    p.put(ProducerConfig.COMPRESSION_TYPE_CONFIG, "lz4");
    String clientId = CharSequenceUtil.format("AAS_AiDSC-{}-{}", this.getClassBeanName()
        , System.currentTimeMillis() + RandomUtil.randomString(6));
    p.put(ProducerConfig.CLIENT_ID_CONFIG, clientId);
    if (MapUtil.isNotEmpty(producerProperties)) {
      p.putAll(producerProperties);
    }
    log.info("Aidsc资产上报-{}-构建Aidsc数据预统计发送kafka客户端成功，属性：{}", this.getClassBeanName(), p);
    return new KafkaProducer<>(p);
  }

  private String loadDataTemplate(ResScheduleJobParam resScheduleJobParam, StringBuilder paramErrorCollector) {
    if (resScheduleJobParam == null) {
      return null;
    }
    String localDataTemplate = null;
    String localDataTemplatePath = resScheduleJobParam.getDataTemplatePath();
    try {
      localDataTemplate = FileUtil.readUtf8String(localDataTemplatePath);
      if (CharSequenceUtil.isBlank(localDataTemplate)) {
        paramErrorCollector
            .append("文件")
            .append(localDataTemplatePath)
            .append("内容为空。\n");
      }
    } catch (Exception e) {
      log.error("Aidsc资产上报-{}-解析{}文件提取发送数据模板异常", this.getClassBeanName(), localDataTemplatePath, e);
      paramErrorCollector
          .append("解析")
          .append(localDataTemplatePath)
          .append("文件提取发送数据模板异常:")
          .append(e.getMessage())
          .append("\n");
    }
    return localDataTemplate;
  }

  private String loadSqlTemplate(ResScheduleJobParam resScheduleJobParam, StringBuilder paramErrorCollector) {
    if (resScheduleJobParam == null) {
      return null;
    }
    String localSqlTemplate = null;
    String localSqlTemplatePath = resScheduleJobParam.getSqlTemplatePath();
    try {
      localSqlTemplate = FileUtil.readUtf8String(localSqlTemplatePath);
      if (CharSequenceUtil.isBlank(localSqlTemplate)) {
        paramErrorCollector
            .append("文件")
            .append(localSqlTemplatePath)
            .append("内容为空。\n");
      }
    } catch (Exception e) {
      log.error("Aidsc资产上报-{}-解析{}文件提取SQL查询模板异常", this.getClassBeanName(), localSqlTemplatePath, e);
      paramErrorCollector
          .append("解析")
          .append(localSqlTemplatePath)
          .append("文件提取SQL查询模板异常:")
          .append(e.getMessage())
          .append("\n");
    }
    return localSqlTemplate;
  }

  private String loadKafkaTopic(ResScheduleJobParam resScheduleJobParam, StringBuilder paramErrorCollector) {
    if (resScheduleJobParam == null) {
      return null;
    }
    String localKafkaTopic = resScheduleJobParam.getKafkaTopic();
    if (CharSequenceUtil.isBlank(localKafkaTopic)) {
      paramErrorCollector
          .append("定时任务配置表schedule_job_parameter字段未配置kafkaTopic。")
          .append("\n");
    }
    return localKafkaTopic;
  }

  private String loadCursor(ScheduleJob scheduleJob) {
    if (scheduleJob == null) {
      return null;
    }
    String localScheduleJobExeCursorStr = StringUtils.rightPad(CharSequenceUtil.blankToDefault(scheduleJob.getScheduleJobExeCursor(),
        "1970-01-01 00:00:00.000000"),26,"0");
    try {
      // 校验游标正确性 将字符串转换为 LocalDateTime 对象
      LocalDateTime.parse(localScheduleJobExeCursorStr, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSSSSS"));
    } catch (Exception e) {
      log.error("Aidsc资产上报-{}-定时任务表配置参数schedule_job_exe_cursor参数异常，值为{}",
          this.getClassBeanName(), localScheduleJobExeCursorStr, e);
      this.paramErrorCollector
          .append("定时任务表配置参数schedule_job_exe_cursor参数异常，值为")
          .append(localScheduleJobExeCursorStr)
          .append(",")
          .append(e.getMessage())
          .append("\n");
      return null;
    }
    return localScheduleJobExeCursorStr;
  }

  private ScheduleJob loadScheduleJob(StringBuilder paramErrorCollector) {
    ScheduleJob localScheduleJob = null;
    try {
      localScheduleJob = this.getScheduleJob();
    } catch (Exception e) {
      log.error("Aidsc资产上报-{}-查询数据库定时任务配置异常", this.getClassBeanName(), e);
      paramErrorCollector
          .append("查询数据库定时任务配置异常：")
          .append(e.getMessage())
          .append("\n");
    }
    return localScheduleJob;
  }

  private ResScheduleJobParam loadResScheduleJobParam(ScheduleJob scheduleJob, StringBuilder paramErrorCollector) {
    if (scheduleJob == null) {
      return null;
    }
    ResScheduleJobParam resScheduleJobParam = null;
    String localScheduleJobParameter = scheduleJob.getScheduleJobParameter();
    try {
      resScheduleJobParam = JSONObject.parseObject(localScheduleJobParameter, ResScheduleJobParam.class);
    } catch (Exception e) {
      log.error("Aidsc资产上报-{}-反序列化定时任务表schedule_job_parameter字段异常，字段值为{}。",
          this.getClassBeanName(), localScheduleJobParameter, e);
      paramErrorCollector
          .append("反序列化定时任务表schedule_job_parameter字段异常:")
          .append(e.getMessage())
          .append("\n");
    }
    return resScheduleJobParam;
  }

  private void send() {
    if (this.resIdLinkedBlockingQueue.isEmpty()) {
      return;
    }

    AidscDbConfig localAidscDbConfig = this.aidscConfigService.getAidscConfig();
    if (localAidscDbConfig.getAidscEnable() == 0) {
      this.resIdLinkedBlockingQueue.clear();
      throw new ScheduledJobResultException(1, "Aisc资产上报-" + this.getClassBeanName() + "-功能未启用，结束定时任务",
          this.getScheduleJob())
          .setWriteSystemAlarm(false);
    }

    KafkaProducer<String, String> localKafkaProducer = null;
    List<String> resIdList = new ArrayList<>();
    try {
      StringBuilder localParamErrorCollector = new StringBuilder();
      String localKafkaAddress = localAidscDbConfig.getAidscKafkaAddress();
      localKafkaProducer = this.loadKafkaProducer(localKafkaAddress,
          this.aidscYmlDeliveryConfig.getKafka(), localParamErrorCollector);
      ScheduleJob localScheduleJob = this.loadScheduleJob(localParamErrorCollector);
      ResScheduleJobParam resScheduleJobParam = loadResScheduleJobParam(localScheduleJob, localParamErrorCollector);
      String localKafkaTopic = this.loadKafkaTopic(resScheduleJobParam, localParamErrorCollector);
      String localDataTemplate = this.loadDataTemplate(resScheduleJobParam, localParamErrorCollector);
      String localSqlTemplate = this.loadSqlTemplate(resScheduleJobParam, localParamErrorCollector);
      if (localParamErrorCollector.isEmpty()) {
        log.info("Aidsc资产上报-{}-加载参数成功:"
                + "kafkaTopic-{}"
                + "kafkaBrokerList-{}"
                + "sqlTemplate-{}"
                + "dataTemplate-{}",
            this.getClassBeanName(), localKafkaTopic,
            localKafkaAddress,
            localSqlTemplate, localDataTemplate);
      } else {
        String errorStr = paramErrorCollector.toString();
        log.info("Aidsc资产上报-{}-加载参数异常：{}",
            this.getClassBeanName(), errorStr);
        throw new ScheduledJobResultException(0, "Aidsc资产上报-"
            + this.getClassBeanName() + "-加载参数异常："
            + errorStr, localScheduleJob);
      }

      while (!this.resIdLinkedBlockingQueue.isEmpty()) {
        Queues.drain(this.resIdLinkedBlockingQueue, resIdList, 1000, Duration.ofSeconds(5));
        if (CollectionUtil.isNotEmpty(resIdList)) {
          //构造最终查询数据的SQL
          String finalSqlTemplate = this.generateFinalSqlTemplate(resIdList, localSqlTemplate);
          //查询得到的数据库数据
          List<Map<String, Object>> results = this.postgresJdbcTemplate.queryForList(finalSqlTemplate);
          for (Map<String, Object> result : results) {
            String finalSendMessage = new StringSubstitutor(result).replace(localDataTemplate);
            ProducerRecord<String, String> producerRecord = new ProducerRecord<>(
                localKafkaTopic, null, null, finalSendMessage);
            localKafkaProducer.send(producerRecord).get();
          }
        }
        resIdList.clear();
      }
    } catch (InterruptedException e) {
      log.error("Aidsc资产上报-{}-API合并上报合并后资产-中断异常", this.getClassBeanName(), e);
    } catch (Exception e) {
      log.error("Aidsc资产上报-{}-API合并上报合并后资产-异常，未发送资产id为{}", this.getClassBeanName(),
          JSONObject.toJSONString(resIdList), e);
    } finally {
      if(localKafkaProducer != null){
        localKafkaProducer.flush();
        localKafkaProducer.close();
      }
    }
  }

  abstract String generateFinalSqlTemplate(List<String> resIdList, String sqlTemplate);

  public void onResMerge(AidscResMergeEvent aidscResMergeEvent) {
    if (aidscResMergeEvent != null && CharSequenceUtil.isNotBlank(aidscResMergeEvent.getId())) {
      this.resIdLinkedBlockingQueue.offer(aidscResMergeEvent.getId());
    }
  }

  public void onResUrlToApi(ResUrlToApiEvent resUrlToApiEvent) {
    Map<String, String> urlApiIdMapping = resUrlToApiEvent.getUrlApiIdMapping();
    for (String value : urlApiIdMapping.values()) {
      this.resIdLinkedBlockingQueue.offer(value);
    }
  }

  @Order(EventListenerOrders.CLOSE_AIDSC_RES_DELIVERY)
  @EventListener(ContextClosedEvent.class)
  public void onShutdown() {
    this.executorService.shutdown();
    this.send();
  }

  @Data
  public static class ResScheduleJobParam {
    private String kafkaTopic;
    private String sqlTemplatePath;
    private String dataTemplatePath;
  }

}
