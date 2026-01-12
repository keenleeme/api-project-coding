package com.dbappsecurity.aas.common.aop;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.dbappsecurity.aas.module.kafka.KafkaSender;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.ThreadPoolExecutor.CallerRunsPolicy;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * @author stream.shen
 * @ClassName Handler.java
 * @createTime 2023/2/13 15:56:00
 */
@Slf4j
@Component
public class Handler<T> {

  private static ThreadPoolExecutor THREAD_POOL_EXECUTOR = new ThreadPoolExecutor(1, 3, 60, TimeUnit.SECONDS,
      new ArrayBlockingQueue<>(1000), new ThreadFactoryBuilder().setNameFormat("send-info-kafka-").build(),
      new CallerRunsPolicy());

  private static final Map<Long, Map<String, List<Object>>> FIXED_RATE_SEND_DATA_CACHE_MAP = new HashMap<>();

  private static final ReentrantLock FIXED_RATE_CACHE_LOCK = new ReentrantLock();

  private static long timeMillisPoint = System.currentTimeMillis();

  private final KafkaSender kafkaSender = SpringUtil.getBean("kafkaSender", KafkaSender.class);

  /**
   * 获取主题
   *
   * @return java.lang.String
   *
   * @author stream.shen
   * @date 2022/6/10 12:10
   */
  public String topic() {
    throw new RuntimeException("");
  }

  /**
   * 过滤函数，用于确定是否可以发送到kafka
   *
   * @return boolean
   *
   * @author stream.shen
   * @date 2022/6/10 12:49
   */
  public boolean filter(T data, ProceedingJoinPoint point) {
    return true;
  }

  /**
   * 数据处理
   * TODO: 这里最好时打印出发数据处理的切点信息 目前发送到kafka的数据没有实际作用 暂时不加入切点信息
   *
   * @param t     返回数据
   * @param point 切点
   *
   * @return Object
   *
   * @author stream.shen
   * @date 2022/6/10 12:49
   */
  public Object deal(T t, ProceedingJoinPoint point) {
    return t;
  }

  /**
   * 消息发送执行方法
   *
   * @param sender kafka消息发送者
   * @param data   kafka消息实体对象
   * @param point  切点
   *
   * @return void
   *
   * @author stream.shen
   * @date 2023/2/13 15:13
   */
  public void exec(KafkaSender sender, T data, ProceedingJoinPoint point) {
    try {
      boolean isSendImmediately = this.isSendImmediately();
      CompletableFuture.runAsync(() -> {
        if (filter(data, point)) {
          if (isSendImmediately) {
            //立即发送
            sender.sendMessage(topic(), deal(data, point));
          } else {
            //加入缓存 合并发送
            FIXED_RATE_CACHE_LOCK.lock();
            try {
              Long key = this.fixedIntervalTime().toMillis();
              if (FIXED_RATE_SEND_DATA_CACHE_MAP.containsKey(key)) {
                Map<String, List<Object>> map = FIXED_RATE_SEND_DATA_CACHE_MAP.get(key);
                if (map.containsKey(this.topic())) {
                  List<Object> objList = map.get(this.topic());
                  if (CollectionUtil.isNotEmpty(objList)) {
                    objList.add(data);
                  } else {
                    map.put(this.topic(), CollectionUtil.newArrayList(data));
                  }
                } else {
                  map.put(this.topic(), CollectionUtil.newArrayList(data));
                }
              } else {
                Map<String, List<Object>> map = new HashMap<>();
                map.put(this.topic(),CollectionUtil.newArrayList(data));
                FIXED_RATE_SEND_DATA_CACHE_MAP.put(key,map);
              }
            } finally {
              FIXED_RATE_CACHE_LOCK.unlock();
            }
          }
        }
      }, THREAD_POOL_EXECUTOR).get(10, TimeUnit.SECONDS);
    } catch (InterruptedException e) {
      log.warn("异步发送kafka通知异常，线程中断！！！", e);
      Thread.currentThread().interrupt();
    } catch (Exception e) {
      log.warn("异步发送kafka通知异常，目标主题为-{}", topic(), e);
    }
  }

  /**
   * 是否立即发送kafka消息
   *
   * @return boolean
   *
   * @author stream.shen
   * @date 2023/2/13 15:13
   */
  public boolean isSendImmediately() {
    return false;
  }

  /**
   * 间隔发送固定时间
   */
  public Duration fixedIntervalTime() {
    return Duration.ofSeconds(10);
  }

  @Scheduled(fixedRate = 2L,timeUnit = TimeUnit.SECONDS)
  public void fixedRateSend() {
    long currentTimeMills = System.currentTimeMillis();
    long intervalTimeMills = currentTimeMills - timeMillisPoint;
    timeMillisPoint = currentTimeMills;
    FIXED_RATE_CACHE_LOCK.lock();
    try {
      for (Entry<Long, Map<String, List<Object>>> entry : FIXED_RATE_SEND_DATA_CACHE_MAP.entrySet()) {
        if (entry.getKey() >= intervalTimeMills) {
          for (Entry<String, List<Object>> listEntry : entry.getValue().entrySet()) {
            if (CollectionUtil.isNotEmpty(listEntry.getValue())) {
              kafkaSender.sendMessage(listEntry.getKey(), listEntry.getValue());
              listEntry.setValue(new ArrayList<>(0));
            }
          }
        }
      }
    } finally {
      FIXED_RATE_CACHE_LOCK.unlock();
    }
  }

}
