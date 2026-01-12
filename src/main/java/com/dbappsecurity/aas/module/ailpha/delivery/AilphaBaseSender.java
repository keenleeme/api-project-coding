package com.dbappsecurity.aas.module.ailpha.delivery;

import com.dbappsecurity.aas.module.ailpha.config.AilphaDbConfig;
import com.dbappsecurity.aas.utils.LogSpeedUtil;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.ListTopicsOptions;
import org.apache.kafka.clients.producer.*;
import org.apache.kafka.common.serialization.StringSerializer;

import java.time.Duration;
import java.util.Properties;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;


/**
 * @Classname :  AilphaBaseSender
 * @Description : Ailpha kafka发送基类
 * @Date :2023/7/13 10:20
 * @Created by   : lion.li
 */
@Slf4j
public abstract class AilphaBaseSender {
  /**
   * 异步开启线程池(1个线程)
   */
  private final ExecutorService thisPool = new ThreadPoolExecutor(1, 1, 0, TimeUnit.SECONDS,
      new SynchronousQueue<>(), new ThreadFactoryBuilder().setNameFormat("ailpha-pool-%d").build(),new ThreadPoolExecutor.DiscardPolicy());
  /**
   * 是否kafka连接成功
   */
  public boolean connected = false;
  /**
   * 是否可以发送消息
   */
  public boolean isRunning = true;
  /**
   * 连续失败次数
   */
  protected int consecutiveFailures = 0;
  /**
   * kafka发送数量计数器
   */
  private final AtomicLong logSpeedCounter = new AtomicLong(0L);;
  /**
   * 上一次计数时间
   */
  private final AtomicLong lastSpeedPrintTime  = new AtomicLong(System.currentTimeMillis());;
  /**
   * kafka topic
   */
  protected String topic;
  /**
   * kafka server
   */
  protected String server;
  /**
   * 压缩类型
   */
  protected String compressionType;
  /**
   * 连续连接失败后，睡眠时间
   */
  protected long sleepTime = 30000;
  /**
   * 避免多线程连接kafka服务
   */
  private final Lock lock = new ReentrantLock();
  protected Producer<String, String> producer;
  /**
   * 初始化相关数据  topic、连接信息等
   * @param ailphaDbConfig ailphaDbConfig
   */
  public abstract void init(AilphaDbConfig ailphaDbConfig);
  /**
   * 发送kafka消息，不做重发机制
   * @param message record
   */
  public void send(String message) {
    if (this.isRunning) {
      //收到消息后，检查kafka服务状态
      if (!this.connected) {
        if (!tryClient(this.server)){
          return;
        }
      }
      try {
        ProducerRecord<String, String> record = new ProducerRecord<>(
            this.topic,  message);
        producer.send(record, (metadata, exception) -> {
          if (exception != null) {
            this.fail();
            log.info("Failed to send message: {}",exception.getMessage());
          } else {
            logSpeedCounter.incrementAndGet();
            // 发送成功，重置连续失败计数
            this.consecutiveFailures = 0;
          }
        });
        this.producer.flush();
      } catch (Exception e) {
        this.fail();
        log.info("Failed to send message: {}",e.getMessage());
      }
    }
  }

  /**
   * 检查是否需要暂停
   */
  public synchronized void fail(){
    this.consecutiveFailures++;
    if (this.consecutiveFailures >= 3) {
      // 暂停发送
      this.isRunning = false;
      // 重置连续失败计数
      this.consecutiveFailures = 0;
      // 需要重新初始化一下
      this.connected = false;
      //异步暂停10秒,后启用，不占用主线程
      intermitAsync(this.sleepTime);
      log.info("This operation has failed for three consecutive times. try again {} ms later",this.sleepTime);
    }
  }
  public boolean isRunning(){
    return this.isRunning;
  }

  /**
   * 尝试连接kafka服务
   * 这里不用synchronized是因为，只需要连接一次即可。
   * @param kafkaServer kafkaServer
   * @return boolean 连接是否成功
   */
  public boolean tryClient(String kafkaServer){
    // 尝试获取锁
    boolean acquiredLock = lock.tryLock();
    if (acquiredLock) {
      log.info("try client kafka server :{}",this.server);
      AdminClient adminClient = null;
      try {
        Properties properties = new Properties();
        properties.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, kafkaServer);
        adminClient = AdminClient.create(properties);
        adminClient.listTopics(new ListTopicsOptions().timeoutMs(3000)).listings().get();
        closeKafkaProducer();
        this.producer = buildKafkaProducer();
        this.connected = true;
        return true;
      } catch (Exception e) {
        this.connected = false;
        this.fail();
        return false;
      } finally {
        if (adminClient != null) {
          adminClient.close(Duration.ofMillis(100));
        }
        // 释放锁
        lock.unlock();
      }
    }
    return false;
  }

  /**
   *  暂停时间
   * @param time time
   */
  protected void intermitAsync(long time) {
    thisPool.submit(()->{
      try {
        // 休眠{time}秒
        Thread.sleep(time);
        // 重新尝试发送数据
        this.isRunning = true;
      } catch (InterruptedException e) {
        e.printStackTrace();
      }
    });
  }
  public String logSpeed() {
    long now = System.currentTimeMillis();
    long lastTime = this.lastSpeedPrintTime.getAndSet(now);
    long count = this.logSpeedCounter.getAndSet(0);
    long durationMs = now - lastTime;
    Duration countDuration = Duration.ofMillis(durationMs);
    return LogSpeedUtil.calculateSpeed(count, countDuration);
  }

  public Producer<String, String> buildKafkaProducer(){
    Properties properties = new Properties();
    //最大等待时间
    properties.put(ProducerConfig.MAX_BLOCK_MS_CONFIG, "1000");
    //超时时间限制
    properties.put(ProducerConfig.REQUEST_TIMEOUT_MS_CONFIG, "2000");
    //批量发送时最大批量数据量，bytes，设置为与消费者拉取日志的最大数据量相同
    properties.put(ProducerConfig.BATCH_SIZE_CONFIG, "10485760");
    //批量发送时最大等待时间（毫秒）
    properties.put(ProducerConfig.LINGER_MS_CONFIG, "1000");
    //消息压缩
    properties.put(ProducerConfig.COMPRESSION_TYPE_CONFIG, compressionType);
    //kafka地址，多个地址用逗号分割
    properties.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, server);
    //禁止重连
    properties.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
    properties.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
    properties.put(ProducerConfig.ACKS_CONFIG, "1");
    properties.put(ProducerConfig.RETRIES_CONFIG, "0");
    //生产者标识，用来区分整个服务中所有的生产者
    properties.put(ProducerConfig.CLIENT_ID_CONFIG, "AAS-AiLPHA-" + System.currentTimeMillis());

    return new KafkaProducer<>(properties);
  }

  /**
   *关闭 KafkaProducer
   */
  public void closeKafkaProducer() {
    if (this.producer != null) {
      this.producer.close();
    }
  }
}
