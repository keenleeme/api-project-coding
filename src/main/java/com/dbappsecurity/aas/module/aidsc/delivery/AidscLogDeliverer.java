package com.dbappsecurity.aas.module.aidsc.delivery;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.loader.LazyFunLoader;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import com.dbappsecurity.aas.event.ConfigImportEvent;
import com.dbappsecurity.aas.module.log.streaming.event.AbstractLogEvent;
import com.dbappsecurity.aas.module.system.config.service.SystemConfigService;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.text.StringSubstitutor;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.context.event.EventListener;

/**
 *  Aidsc日志外送公共执行器
 *
 * @author stream.shen
 * @ClassName AidscLogDeliverer.java
 * @createTime 2024/7/4 14:21:00
 */
@Slf4j
public abstract class AidscLogDeliverer<T extends AbstractLogEvent> {

  private String kafkaAddress;

  private int aisdcEnableFromSystemConfig;

  private final AidscYmlDeliveryConfig aidscYmlDeliveryConfig;

  private LazyFunLoader<KafkaProducer<String, String>> kafkaProducerLoader;

  private final LazyFunLoader<String> kafkaDataTemplateLoader;

  private final LazyFunLoader<CountingMaskTimer> countingMaskTimerLoader;

  private final SystemConfigService systemConfigService;

  protected AidscLogDeliverer(SystemConfigService systemConfigService, AidscYmlDeliveryConfig aidscYmlDeliveryConfig) {
    this.systemConfigService = systemConfigService;
    AidscDbConfig config = systemConfigService.getConfigBean(AidscDbConfig.class);
    this.kafkaAddress = config.getAidscKafkaAddress();
    this.aisdcEnableFromSystemConfig = Optional.ofNullable(config.getAidscEnable()).orElse(0);
    this.aidscYmlDeliveryConfig = aidscYmlDeliveryConfig;
    this.kafkaProducerLoader =  this.initKafkaProducerLoader();
    this.kafkaDataTemplateLoader = LazyFunLoader.on(this::buildKafkaDataTemplate);
    this.countingMaskTimerLoader = LazyFunLoader.on(() -> new CountingMaskTimer(this.getLogName(),aidscYmlDeliveryConfig));
  }

  private LazyFunLoader<KafkaProducer<String, String>> initKafkaProducerLoader(){
    return LazyFunLoader.on(this::buildKafkaProducer);
  }

  private KafkaProducer<String, String> buildKafkaProducer() {
    Properties p = new Properties();
    //kafka地址，多个地址用逗号分割
    p.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, this.kafkaAddress);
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
    // p.put(ProducerConfig.CLIENT_ID_CONFIG, "AAS-LogDelivery-" + this.interfaceConfig.getLogDeliveryInfId());
    if (MapUtil.isNotEmpty(this.getKafkaParams())) {
      p.putAll(this.getKafkaParams());
    }
    log.info("构建aidsc日志外送kafka客户端，属性：{}", p);
    //其他配置保持默认就够了
    return new KafkaProducer<>(p);
  }

  private KafkaProducer<String, String> getKafkaProducer() {
    return this.kafkaProducerLoader.get();
  }

  private String buildKafkaDataTemplate(){
    return FileUtil.readString(this.aidscYmlDeliveryConfig.getKafkaDataTemplateFilePath(), StandardCharsets.UTF_8);
  }

  private String getKafkaDataTemplate(){
    return this.kafkaDataTemplateLoader.get();
  }

  private String getKafkaTopic(){
    return this.aidscYmlDeliveryConfig.getKafkaTopic();
  }

  private Map<String,String> getKafkaParams(){
    return this.aidscYmlDeliveryConfig.getKafka();
  }

  protected boolean isEnableDelivery(T logEvent){
    //Aidsc外送总开关 + 审计/告警日志外送独立开关
    return this.aisdcEnableFromSystemConfig == 1
        && this.aidscYmlDeliveryConfig.isEnable();
  }

  public abstract LogEvent4Aidsc<T> buildAbstractLogEvent4Aidsc(T logEvent);

  public abstract String getLogName();

  /**
   * 更新配置数据
   * <br>
   * 在更新参数时并未加入锁机制，综合考虑更新数据不是一个频繁的操作，
   * 为了该操作加入锁机制，对于正常发送数据时获取锁额外增加的开销不划算。
   *
   * @return void
   * @throws
   * @author stream.shen
   * @date 2024/8/26 13:06
  */
  @EventListener({AidscDbConfig.class, ConfigImportEvent.class})
  public synchronized void refreshParams(){
    AidscDbConfig aidscDbConfig = this.systemConfigService.getConfigBean(AidscDbConfig.class);
    this.aisdcEnableFromSystemConfig = Optional.ofNullable(aidscDbConfig.getAidscEnable()).orElse(0);
    String localKafkaAddress = aidscDbConfig.getAidscKafkaAddress();
    if(CharSequenceUtil.isBlank(localKafkaAddress)){
      return;
    }
    if(!CharSequenceUtil.equals(localKafkaAddress,this.kafkaAddress)) {
      this.kafkaAddress = localKafkaAddress;
      try {
        this.kafkaProducerLoader.get().flush();
        this.kafkaProducerLoader.get().close();
      }finally {
        this.kafkaProducerLoader = this.initKafkaProducerLoader();
      }
    }
  }

  public void delivery(T logEvent){
    if(!this.isEnableDelivery(logEvent)){
      //Aidsc日志外送不需要发送
      return;
    }

    if(this.countingMaskTimerLoader.get().isBlocked()){
      //此接收端已处于屏蔽状态，做日志记录，跳过发送
      this.countingMaskTimerLoader.get().increaseBlockLogs();
      return;
    }

    if(CharSequenceUtil.hasBlank(logEvent.getApiId())){
      //apiId或appId任意为空忽略当前数据
      return;
    }

    if(ObjectUtil.isNull(logEvent.getAppId())){
      return;
    }

    try {
      StringSubstitutor stringSubstitutor = new StringSubstitutor(this.buildAbstractLogEvent4Aidsc(logEvent)::lookupTemplateKey);
      String kafkaData = stringSubstitutor.replace(this.getKafkaDataTemplate());

      ProducerRecord<String, String> producerRecord = new ProducerRecord<>(this.getKafkaTopic(), null, null, kafkaData);
      this.getKafkaProducer().send(producerRecord,this::onCompletion);
    }catch (Exception e){
      this.countingMaskTimerLoader.get().increaseExceptionTimes();
    }
  }

  private void onCompletion(RecordMetadata metadata, Exception exception){
    this.countingMaskTimerLoader.get().increaseExceptionTimes();
    if(exception != null){
      //有异常，发送失败
      log.error("{}发送kafka数据异常",this.getLogName(),exception);
      this.countingMaskTimerLoader.get().increaseExceptionTimes();
    }else {
      //无异常，发送成功
      this.countingMaskTimerLoader.get().clearExceptionTimes();
    }
  }

}
