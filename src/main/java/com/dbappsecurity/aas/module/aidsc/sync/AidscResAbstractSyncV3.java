package com.dbappsecurity.aas.module.aidsc.sync;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.loader.LazyFunLoader;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.thread.ThreadFactoryBuilder;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.dbappsecurity.aas.common.enums.EventListenerOrders;
import com.dbappsecurity.aas.module.aidsc.delivery.AidscDbConfig;
import com.dbappsecurity.aas.module.aidsc.delivery.AidscYmlDeliveryConfig;
import com.dbappsecurity.aas.module.aidsc.delivery.CountingMaskTimer;
import com.dbappsecurity.aas.module.system.config.service.SystemConfigService;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.ThreadPoolExecutor.AbortPolicy;
import java.util.concurrent.TimeUnit;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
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
 * 向Aidsc同步资源公共父类V3
 *
 * @author stream.shen
 * @ClassName AidscResAbstractSyncV3.java
 * @createTime 2025/8/18 16:50:00
 */
@Slf4j
public abstract class AidscResAbstractSyncV3<T> {

  private final SystemConfigService systemConfigService;

  private final AidscYmlDeliveryConfig aidscYmlDeliveryConfig;

  private final JdbcTemplate postgresJdbcTemplate;

  private final LazyFunLoader<CountingMaskTimer> kafkaCountingMaskTimerLoader;

  private final ExecutorService taskExecutorService;

  private final String resCode;

  public AidscResAbstractSyncV3(SystemConfigService systemConfigService, String resCode,
      JdbcTemplate postgresJdbcTemplate,
      AidscYmlDeliveryConfig aidscYmlDeliveryConfig) {
    this.systemConfigService = systemConfigService;
    this.resCode = resCode;
    this.aidscYmlDeliveryConfig = aidscYmlDeliveryConfig;
    this.postgresJdbcTemplate = postgresJdbcTemplate;
    this.taskExecutorService = this.initTaskExecutorService();
    this.kafkaCountingMaskTimerLoader = this.loadKafkaCountingMaskTimerLoader();
  }

  private String loadSqlTemplate() {
    try {
      return FileUtil.readUtf8String(this.aidscYmlDeliveryConfig.getSqlTemplatePath());
    } catch (Exception e) {
      log.error("Aidsc资产上报-{}-解析{}文件提取SQL查询模板异常", this.resCode,
          this.aidscYmlDeliveryConfig.getSqlTemplatePath(), e);
      throw new RuntimeException(
          "Aidsc资产上报-" + this.resCode + "-解析" + this.aidscYmlDeliveryConfig.getSqlTemplatePath()
              + "文件提取SQL查询模板异常");
    }
  }

  private String loadDataTemplate() {
    try {
      return FileUtil.readUtf8String(this.aidscYmlDeliveryConfig.getDataTemplatePath());
    } catch (Exception e) {
      log.error("Aidsc资产上报-{}-解析{}文件提取发送数据模板异常", this.resCode,
          this.aidscYmlDeliveryConfig.getDataTemplatePath(), e);
      throw new RuntimeException(
          "Aidsc资产上报-" + this.resCode + "-解析" + this.aidscYmlDeliveryConfig.getDataTemplatePath()
              + "文件提取发送数据模板异常");
    }
  }

  private LazyFunLoader<CountingMaskTimer> loadKafkaCountingMaskTimerLoader(){
    return LazyFunLoader.on(() ->
        new CountingMaskTimer("Aidsc资产上报-" + this.resCode + "kafka上报数据",
            this.aidscYmlDeliveryConfig));
  }

  private KafkaProducer<String, String> loadKafkaProducer(String kafkaBrokerList,
      Map<String, String> producerProperties) {
    if (CharSequenceUtil.isBlank(kafkaBrokerList)) {
      throw new RuntimeException("Aidsc资产上报-" + this.resCode + "-t_system_config表aidscKafkaAddress为空。");
    }
    Properties p = new Properties();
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
    String clientId = CharSequenceUtil.format("AAS_AiDSC-{}-delivery-{}", this.resCode
        , System.currentTimeMillis() + RandomUtil.randomString(6));
    p.put(ProducerConfig.CLIENT_ID_CONFIG, clientId);
    if (MapUtil.isNotEmpty(producerProperties)) {
      p.putAll(producerProperties);
    }
    log.info("Aidsc资产上报-{}-构建Aidsc数据预统计发送kafka客户端成功，属性：{}", this.resCode, p);
    return new KafkaProducer<>(p);
  }

  private ExecutorService initTaskExecutorService() {
    ThreadFactory threadFactory = ThreadFactoryBuilder.create()
        .setNamePrefix("res-" + this.resCode + "-delivery-v3-")
        .build();
    return new ThreadPoolExecutor(
        0
        , this.aidscYmlDeliveryConfig.getTaskThreadNum()
        , 0L, TimeUnit.MILLISECONDS
        , new LinkedBlockingQueue<>(this.aidscYmlDeliveryConfig.getTaskQueueCapacity())
        , threadFactory
        , new AbortPolicy());
  }

  private String getKafkaBroker() {
    return this.systemConfigService.getConfigBean(AidscDbConfig.class).getAidscKafkaAddress();
  }

  /**
   * 获取kafka主题
   *
   * @param t	查询SQL构造条件
   * @return java.lang.String
   * @throws
   * @author stream.shen
   * @date 2025/8/19 11:29
  */
  public abstract String getKafkaTopic(T t);

  /**
   * 处理查询后数据
   *
   * @param data	查询得到的数据
   * @param t	查询SQL构造条件
   * @return void
   * @throws
   * @author stream.shen
   * @date 2025/8/19 11:23
   */
  public abstract void dataDeal(Map<String, Object> data, T t);

  /**
   * 生成最终执行的查询SQL
   *
   * @param t           查询SQL构造条件
   * @param sqlTemplate 查询SQL模板
   *
   * @return java.util.List<com.dbappsecurity.aas.module.aidsc.sync.AidscResAbstractSyncV3.SqlWithParams>
   * @author stream.shen
   * @date 2025/8/19 9:53
   */
  public abstract List<SqlWithParams> generateFinalSql(T t, String sqlTemplate);

  /**
   * 提交外送任务，任务队列满时会抛出异常
   *
   * @param t	任务信息实体类
   * @return void
   * @throws
   * @author stream.shen
   * @date 2025/8/19 14:20
  */
  public void submit(T t) throws RejectedExecutionException {
    this.taskExecutorService.submit(() -> {
      try (KafkaProducer<String, String> localKafkaProducer =
          this.loadKafkaProducer(this.getKafkaBroker(), this.aidscYmlDeliveryConfig.getKafka())) {
        String localDataTemplate = this.loadDataTemplate();
        String localSqlTemplate = this.loadSqlTemplate();
        for (SqlWithParams finalSql : this.generateFinalSql(t, localSqlTemplate)) {
          this.postgresJdbcTemplate.setFetchSize(1000);
          this.postgresJdbcTemplate.query(finalSql.getSql(),finalSql.getParams(), rs -> {
            if (this.kafkaCountingMaskTimerLoader.get().isBlocked()) {
              throw new RuntimeException("连续参数发送kafka数据异常，立即结束当前任务");
            }
            Map<String, Object> result = null;
            try {
              result = this.dataExtract(rs);
              this.dataDeal(result,t);
              String finalSendMessage = new StringSubstitutor(result).replace(localDataTemplate);
              ProducerRecord<String, String> producerRecord = new ProducerRecord<>(
                  this.getKafkaTopic(t), null, null, finalSendMessage);
              localKafkaProducer.send(producerRecord, this::onCompletion);
            } catch (Exception e) {
              log.error("Aidsc资产上报-{}-流式查询数据处理上报异常，跳过当前数据：{}", this.resCode, result, e);
            }
          });
        }
      } catch (Exception e) {
        log.error("Aidsc资产上报-{}-执行异常，退出当前执行任务，当前任务参数为：{}", this.resCode,
            JSONObject.toJSONString(t), e);
      }
    });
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
      log.error("Aidsc资产上报-{}发送kafka数据异常", this.resCode, exception);
      this.kafkaCountingMaskTimerLoader.get().increaseExceptionTimes();
    } else {
      //无异常，发送成功
      this.kafkaCountingMaskTimerLoader.get().clearExceptionTimes();
    }
  }

  public String quote(String str) {
    if (CharSequenceUtil.isNotBlank(str)) {
      return JSONUtil.quote(str, false);
    } else {
      return "";
    }
  }

  @Order(EventListenerOrders.CLOSE_AIDSC_RES_DELIVERY)
  @EventListener(ContextClosedEvent.class)
  public void onShutdown() {
    this.taskExecutorService.shutdown();
  }

  @Data
  @AllArgsConstructor
  public static class  SqlWithParams {
    private final String sql;
    private final Object[] params;
  }

}
