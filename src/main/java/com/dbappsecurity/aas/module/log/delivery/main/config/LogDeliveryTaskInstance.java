package com.dbappsecurity.aas.module.log.delivery.main.config;

import cn.hutool.core.io.IoUtil;
import cn.hutool.core.lang.loader.LazyFunLoader;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.net.SSLContextBuilder;
import cn.hutool.core.text.CharSequenceUtil;
import com.cloudbees.syslog.Facility;
import com.cloudbees.syslog.MessageFormat;
import com.cloudbees.syslog.Severity;
import com.cloudbees.syslog.sender.AbstractSyslogMessageSender;
import com.cloudbees.syslog.sender.UdpSyslogMessageSender;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.config.LogDeliveryConfig;
import com.dbappsecurity.aas.module.log.delivery.info.entity.LogDeliveryInf;
import com.dbappsecurity.aas.module.log.delivery.info.entity.LogDeliveryInf.LogDeliveryInfTypeEnum;
import com.dbappsecurity.aas.module.log.delivery.main.client.PooledTcpSyslogSender;
import com.dbappsecurity.aas.module.log.delivery.main.client.PooledUdpSyslogSender;
import com.dbappsecurity.aas.module.log.delivery.task.entity.LogDeliveryTask;
import com.dbappsecurity.aas.utils.JacksonUtil;
import java.io.Closeable;
import java.io.IOException;
import java.util.Properties;
import javax.net.ssl.SSLContext;
import lombok.Getter;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;

/**
 * 日志外送任务实例
 *
 * @author spike.wang
 * @ClassName LogDeliveryTaskInstance.java
 * @createTime 2022/5/27 15:29:00
 */
@Slf4j
@Accessors(chain = true)
public class LogDeliveryTaskInstance implements Closeable {

  @Getter
  private final LogDeliveryTask task;

  @Getter
  private final LogDeliveryInf interfaceConfig;

  @Getter
  private final LogDeliveryInfTypeEnum logDeliveryInfType;


  private final LogDeliveryConfig logDeliveryConfig;

  private final LazyFunLoader<SyslogConfigDetail> syslogConfigDetailLoader;

  private final LazyFunLoader<KafkaConfigDetail> kafkaConfigDetailLoader;

  private final LazyFunLoader<KafkaProducer<String, String>> kafkaProducerLoader;

  private final LazyFunLoader<AbstractSyslogMessageSender> syslogMessageSenderLoader;

  @Getter
  private final LogDeliveryFilterDetail logDeliveryFilterDetail;

  @Getter
  private boolean isUdp;


  public LogDeliveryTaskInstance(LogDeliveryTask task,
      LogDeliveryInf interfaceConfig) {
    this.task = task;
    this.interfaceConfig = interfaceConfig;
    this.logDeliveryInfType = interfaceConfig.getLogDeliveryInfType();
    this.logDeliveryConfig = AppConfig.getInstance().getLogDelivery();
    this.logDeliveryFilterDetail = JacksonUtil
        .readJsonString(task.getLogDeliveryMatchConfig(), LogDeliveryFilterDetail.class);
    this.syslogConfigDetailLoader = LazyFunLoader.on(this::buildSyslogConfigDetail);
    this.kafkaConfigDetailLoader = LazyFunLoader.on(this::buildKafkaConfigDetail);
    this.kafkaProducerLoader = LazyFunLoader.on(this::buildKafkaProducer);
    this.syslogMessageSenderLoader = LazyFunLoader.on(this::buildSyslogSender);
    this.isUdp = CharSequenceUtil.contains(interfaceConfig.getLogDeliveryInfConfig(), SyslogConfigDetail.PROTOCOL_UDP);
  }


  public SyslogConfigDetail getSyslogConfigDetail() {
    return this.syslogConfigDetailLoader.get();
  }


  public KafkaConfigDetail getKafkaConfigDetail() {
    return this.kafkaConfigDetailLoader.get();
  }


  public KafkaProducer<String, String> getKafkaProducer() {
    return this.kafkaProducerLoader.get();
  }


  public AbstractSyslogMessageSender getSyslogSender() {
    return this.syslogMessageSenderLoader.get();
  }


  private KafkaConfigDetail buildKafkaConfigDetail() {
    String configJson = this.interfaceConfig.getLogDeliveryInfConfig();

    return JacksonUtil.readJsonString(configJson, KafkaConfigDetail.class);
  }


  private SyslogConfigDetail buildSyslogConfigDetail() {
    String configJson = this.interfaceConfig.getLogDeliveryInfConfig();

    return JacksonUtil.readJsonString(configJson, SyslogConfigDetail.class);
  }


  private KafkaProducer<String, String> buildKafkaProducer() {
    Properties p = new Properties();
    //kafka地址，多个地址用逗号分割
    p.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, this.getKafkaConfigDetail().getKafkaServers());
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
    p.put(ProducerConfig.CLIENT_ID_CONFIG, "AAS-LogDelivery-" + this.interfaceConfig.getLogDeliveryInfId());

    if (MapUtil.isNotEmpty(this.logDeliveryConfig.getKafka())) {
      p.putAll(this.logDeliveryConfig.getKafka());
    }

    log.info("构建日志外送kafka客户端，属性：{}", p);

    //其他配置保持默认就够了
    return new KafkaProducer<>(p);
  }


  private AbstractSyslogMessageSender buildSyslogSender() {
    SyslogConfigDetail configDetail = this.getSyslogConfigDetail();

    String syslogServerHost = configDetail.getSyslogServerHost();
    Integer syslogServerPort = configDetail.getSyslogServerPort();
    String syslogProtocol = configDetail.getSyslogProtocol();
    log.info("开始创建messageSender对象，服务端IP【{}】，服务端端口【{}】，底层协议【{}】", syslogServerHost, syslogServerPort,
        syslogProtocol);

    AbstractSyslogMessageSender sender;

    String protocolUpperCase = syslogProtocol.toUpperCase();
    Integer tcpPoolSize = this.logDeliveryConfig.getSyslog().getTcpPoolSize();
    switch (protocolUpperCase) {
      case SyslogConfigDetail.PROTOCOL_TCP:
        SSLContext sslContext = this.buildSSLContextIfNeed(configDetail);
        log.info("syslog的TCP连接池数量配置为{}", tcpPoolSize);
        sender = new PooledTcpSyslogSender(tcpPoolSize,sslContext);
        break;

      case SyslogConfigDetail.PROTOCOL_UDP:
        log.info("syslog的UDP连接池数量配置为{}", tcpPoolSize);
        sender = new PooledUdpSyslogSender(tcpPoolSize);
        break;
      default:
        throw new IllegalArgumentException("syslog协议类型【" + syslogProtocol + "】无法识别，应该为TCP或UDP");
    }

    //syslog服务端IP
    sender.setSyslogServerHostname(syslogServerHost);

    //syslog服务端端口
    sender.setSyslogServerPort(syslogServerPort);

    //默认的应用名
    sender.setDefaultAppName(ObjectUtils.defaultIfNull(configDetail.getSyslogAppName(), ""));

    //默认程序模块，枚举值含义可参考 https://en.wikipedia.org/wiki/Syslog#Facility
    sender.setDefaultFacility(ObjectUtils.defaultIfNull(configDetail.getFacilityCode(), Facility.LOCAL0));

    //默认严重等级，枚举值可参考 https://en.wikipedia.org/wiki/Syslog#Severity_level
    sender.setDefaultSeverity(ObjectUtils.defaultIfNull(configDetail.getSeverityCode(),
        Severity.INFORMATIONAL));

    //默认的消息主机名
    sender.setDefaultMessageHostname(ObjectUtils.defaultIfNull(configDetail.getSyslogHostname(), ""));

    //默认的消息格式
    sender.setMessageFormat(
        ObjectUtils.defaultIfNull(configDetail.getSyslogMessageFormat(), MessageFormat.RFC_3164));

    log.info("messageSender对象构建成功");

    return sender;
  }

  private SSLContext buildSSLContextIfNeed(SyslogConfigDetail configDetail) {
    if (configDetail.isTLSEnable()) {
      SSLContextBuilder sslContextBuilder = SSLContextBuilder.create();
      return sslContextBuilder.build();
    } else {
      return null;
    }
  }

  @Override
  public void close() throws IOException {
    try {
      this.kafkaProducerLoader.ifInitialized(IoUtil::close);
    } catch (Exception e) {
      log.warn("日志外送任务【{}】kafka客户端关闭时出现异常", this.task.getLogDeliveryTaskName(), e);
    }


    try {
      this.syslogMessageSenderLoader.ifInitialized(IoUtil::close);
    } catch (Exception e) {
      log.warn("日志外送【{}】syslog客户端关闭时出现异常", this.task.getLogDeliveryTaskName(), e);
    }
  }
}
