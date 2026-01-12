package com.dbappsecurity.aas.module.resources.handler;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.thread.ThreadUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.aop.ApiResponseHandler;
import com.dbappsecurity.aas.module.kafka.KafkaSender;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;

import java.util.Collection;
import java.util.concurrent.ExecutorService;

/**
 * 过滤规则更新发送Kafka通知处理器
 *
 * @author zhen.li
 * @ClassName FilterRuleHandler.java
 * @createTime 2022/9/3 16:26:00
 */
@Slf4j
public class AccountPickHandler extends ApiResponseHandler {

  public static final String ACCOUNT_PICK_TOPIC = "conf.accountPick";
  private final KafkaSender kafkaSender = SpringUtil.getBean("kafkaSender", KafkaSender.class);

  @Override
  public String topic() {
    return ACCOUNT_PICK_TOPIC;
  }

  @Override
  public void exec(KafkaSender sender, ApiResponse<?> response, ProceedingJoinPoint point) {
    ExecutorService executor = null;
    try {
      executor = ThreadUtil.newFixedExecutor(1, "accountPick-update", false);
      executor.submit(() -> {
        if (super.filter(response, point)) {
          Object data = response.getData();
          Object message = data;
          // 判断返回data是否是数组
          if (data instanceof Collection) {
            if (CollUtil.isNotEmpty((Collection<?>) data)) {
              message = ((Collection<?>) data).toArray()[0];
            }
          }
          log.debug("账号提取配置变更发送消息到Kafka");
          kafkaSender.sendMessage(ACCOUNT_PICK_TOPIC, message);
        }
      });
    } catch (Exception e) {
      log.warn("账号提取配置发生变更后发送kafka异常：{}", e);
    } finally {
      if (executor != null) {
        executor.shutdown();
      }
    }
  }
}
