package com.dbappsecurity.aas.module.res.app.definition;

import cn.hutool.core.thread.ThreadUtil;
import com.dbappsecurity.aas.event.EventPublisher;
import com.dbappsecurity.aas.event.LogKafkaConsumerStartCommand;
import com.dbappsecurity.aas.event.LogKafkaConsumerStopCommand;
import com.dbappsecurity.aas.event.ResAppDefinitionChangeEvent;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceException;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.kafka.KafkaSender;
import com.dbappsecurity.aas.module.resources.service.ResAppHashKeyRelationService;
import com.dbappsecurity.aas.module.system.config.entity.SystemConfig;
import com.dbappsecurity.aas.module.system.config.service.SystemConfigService;
import java.util.concurrent.atomic.AtomicBoolean;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.EventListener;
import java.util.List;
import java.util.concurrent.BlockingDeque;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * 应用定义配置业务逻辑层
 *
 * @author dylan.zhang1
 * @ClassName ResAppDefinitionService.java
 * @createTime 2025/7/4 15:36:00
 */
@Slf4j
@Service
public class ResAppDefinitionService {


  private final SystemConfigService systemConfigService;

  private final ResAppHashKeyRelationService resAppHashKeyRelationService;

  private final KafkaSender kafkaSender;

  //用于保存修改应用定义的配置值
  private final LinkedBlockingQueue<String> queue = new LinkedBlockingQueue<>();

  public static final String RES_APP_DEFINITION_CONFIG_TOPIC = "conf.appDefinition";

  private static final long DELAY_MILLIS = TimeUnit.SECONDS.toMillis(5L);

  public ResAppDefinitionService(SystemConfigService systemConfigService, KafkaSender kafkaSender,ResAppHashKeyRelationService resAppHashKeyRelationService) {
    this.systemConfigService = systemConfigService;
    this.kafkaSender = kafkaSender;
    this.resAppHashKeyRelationService = resAppHashKeyRelationService;
  }

  /**
   * 获取应用定义配置
   *
   * @return com.dbappsecurity.aas.module.res.app.definition.ResAppDefinitionConfig
   * @throws
   * @author dylan.zhang1
   * @date 2025/7/4 15:42
   */
  @Cacheable(cacheNames = SystemConfigService.CACHE_NAME_SYSTEM_CONFIG_BEAN, key = "#root.method.returnType")
  public ResAppDefinitionConfig getResAppDefinitionConfig() {
    return systemConfigService.getConfigBean(ResAppDefinitionConfig.class);
  }

  private final AtomicBoolean delayedSendingOfKafkaFlag =new AtomicBoolean(false);

  /**
   * 更新应用定义配置 每5秒之间，发送最后一次的操作配置值给kafka
   *
   * @param resAppDefinitionConfig 应用定义配置对象
   * @return com.dbappsecurity.aas.module.res.app.definition.ResAppDefinitionConfig
   * @throws
   * @author dylan.zhang1
   * @date 2025/7/4 15:42
   */
  @CacheEvict(cacheNames = SystemConfigService.CACHE_NAME_SYSTEM_CONFIG_BEAN, key = "#root.method.returnType")
  public synchronized ResAppDefinitionConfig updateResAppDefinitionConfig(ResAppDefinitionConfig resAppDefinitionConfig) {

    // 获取数据库中原本的数据
    ResAppDefinitionConfig dbConfig = systemConfigService.getConfigBean(ResAppDefinitionConfig.class);

    String newAppDefinitionMode = resAppDefinitionConfig.getAppDefinitionMode();
    String oldAppDefinitionMode = dbConfig.getAppDefinitionMode();
    int newAppDefinitionSteps = Integer.parseInt(dbConfig.getAppDefinitionSteps()) + 1;

    // 如果修改值没有改变，则直接返回
    if (StringUtils.equals(newAppDefinitionMode, oldAppDefinitionMode)) {
      return resAppDefinitionConfig;
    }

    this.systemConfigService.updateByConfigBean(resAppDefinitionConfig.setAppDefinitionSteps(String.valueOf(newAppDefinitionSteps)));

    try {
      queue.put(newAppDefinitionMode + "_" + newAppDefinitionSteps);
    } catch (InterruptedException e) {
      //发生中断异常，给当前线程打上 中断标记 ，让线程自己决定如何处理这个中断
      Thread.currentThread().interrupt();
      throw ServiceExceptionUtil.buildException(ExceptionEnum.THREAD_INTERRUPT_EXCEPTION);
    }

    ThreadUtil.execAsync(() -> {
      if(!this.delayedSendingOfKafkaFlag.compareAndSet(false,true)){
        return;
      }

      try {
        // 每5秒内只提交最后一次提交到kafka
        ThreadUtil.sleep(DELAY_MILLIS);

        List<String> resAppDefinitionConfigValList = new ArrayList<>();

        // 每次取值，会清空queue内容
        this.queue.drainTo(resAppDefinitionConfigValList);

        if (!resAppDefinitionConfigValList.isEmpty()) {
          String lastConfigVal = resAppDefinitionConfigValList.getLast();
          if (StringUtils.isNotBlank(lastConfigVal)) {
            kafkaSender.sendMessage(RES_APP_DEFINITION_CONFIG_TOPIC, lastConfigVal);
            log.info("发送应用定义变更通知到kafka，主题-{}，数据-{}",RES_APP_DEFINITION_CONFIG_TOPIC,lastConfigVal);
            //应用定义修改成功发送到kafka后，清空t_res_app_hash_key_relation表
            //这里仅清空t_res_app_hash_key_relation表是不彻底的，内存中已经存在的关联关系以及后端在收到通知前上报的数据都还是老应用定义生成的hsahKey，
            //这部分数据将会残留在表中，在项目再次启动后将会一同下发下去，索性前后同一份数据生成的hashKey都不同不会扰乱后端应用识别逻辑，
            //如果想要剔除该场景下残留的老数据，需要在kafka数据中添加appDefinitionSteps字段进行标识
            resAppHashKeyRelationService.truncateResAppHashKeyRelation();
            //清空缓存在内存中的 应用和hashKey关联关系
            EventPublisher.publishEvent(new ResAppDefinitionChangeEvent());
          }
        } else {
          log.debug("队列中无待发送的应用定义配置");
        }
      } catch (Exception ex) {
        log.error("异步提交应用定义配置到Kafka时发生异常", ex);
      }finally {
        this.delayedSendingOfKafkaFlag.set(false);
      }
    });

    return resAppDefinitionConfig;
  }

  /**
   * 后端查询应用定义接口,返回格式样例：ipPost_1,ipPostHost_1,host_1
   *
   * @return java.lang.String
   * @throws
   * @author dylan.zhang1
   * @date 2025/7/11 15:14
  */
  public String getResAppDefinitionDispatchConfig() {
    ResAppDefinitionConfig configBean = systemConfigService.getConfigBean(ResAppDefinitionConfig.class);
    return configBean.getAppDefinitionMode() + "_" + configBean.getAppDefinitionSteps();
  }

}
