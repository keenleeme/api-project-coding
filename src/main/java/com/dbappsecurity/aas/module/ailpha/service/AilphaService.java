package com.dbappsecurity.aas.module.ailpha.service;

import cn.hutool.core.bean.BeanUtil;
import com.dbappsecurity.aas.module.ailpha.config.AilphaDbConfig;
import com.dbappsecurity.aas.module.ailpha.config.AliphaBaseCache;
import com.dbappsecurity.aas.module.ailpha.entity.AliphaDbConfigVO;
import com.dbappsecurity.aas.module.system.config.service.SystemConfigService;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.admin.ListTopicsOptions;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Properties;

/**
 * @Classname :  AilphaService
 * @Description : 对接AILPHA
 * @Date :2023/7/11 19:12
 * @Created by   : lion.li
 */
@Slf4j
@Service
public class AilphaService {
  final SystemConfigService systemConfigService;
  final AliphaBaseCache aliphaBaseCache;
  public AilphaService(SystemConfigService systemConfigService, AliphaBaseCache aliphaBaseCache) {
    this.systemConfigService = systemConfigService;
    this.aliphaBaseCache = aliphaBaseCache;
  }

  /**
   * 获取操作系统uuid
   * @return String
   */
  public String getSystemUUID() {
      return aliphaBaseCache.getSystemUUID();
  }

  /**
   * 获取对接AILPHA配置信息
   * @return AilphaDbConfig
   */
  @CacheEvict(cacheNames = SystemConfigService.CACHE_NAME_SYSTEM_CONFIG_BEAN, key = "#root.method.returnType")
  public AliphaDbConfigVO getAilphaDbConfig() {
    AliphaDbConfigVO vo = new AliphaDbConfigVO();
    AilphaDbConfig ailphaDbConfig = systemConfigService.getConfigBean(AilphaDbConfig.class);
    BeanUtil.copyProperties(ailphaDbConfig, vo);
    vo.setSystemUUID(aliphaBaseCache.getSystemUUID());
    return vo;
  }

  /**
   * 获取对接AILPHA配置信息
   * @return AilphaDbConfig
   */
  @CacheEvict(cacheNames = SystemConfigService.CACHE_NAME_SYSTEM_CONFIG_BEAN, key = "#root.method.returnType")
  public AilphaDbConfig updateAilphaDbConfig(AilphaDbConfig configBean) {
    //修改数据库
    AilphaDbConfig ailphaDbConfig = systemConfigService.updateByConfigBean(configBean);
    //刷新缓存
    aliphaBaseCache.updateDbConfig(ailphaDbConfig);
    return ailphaDbConfig;
  }
  @CacheEvict(cacheNames = SystemConfigService.CACHE_NAME_SYSTEM_CONFIG_BEAN, key = "#root.method.returnType")
  public AilphaDbConfig deleteAilphaDbConfig() {
    systemConfigService.restoreConfig(AilphaDbConfig.CONFIG_GROUP);
    return systemConfigService.getConfigBean(AilphaDbConfig.class);
  }
  /**
   * 测试kafka链接
   * @return AliphaDbConfigVO
   */
  public AliphaDbConfigVO testClient(AilphaDbConfig ailphaDbConfig) {
    AliphaDbConfigVO vo = new AliphaDbConfigVO();
    BeanUtil.copyProperties(ailphaDbConfig, vo);
    vo.setAilphaAuditKafkaAddressStatus(tryClient(ailphaDbConfig.getAilphaAuditKafkaAddress()));
    vo.setAilphaAlarmKafkaAddressStatus(tryClient(ailphaDbConfig.getAilphaAlarmKafkaAddress()));
    return vo;
  }
  public static boolean tryClient(String kafkaServer) {
    Properties properties = new Properties();
    properties.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, kafkaServer);
    properties.put(ProducerConfig.REQUEST_TIMEOUT_MS_CONFIG, "1000");
    AdminClient adminClient = null;
    try {
      adminClient = AdminClient.create(properties);
      adminClient.listTopics(new ListTopicsOptions().timeoutMs(5000)).listings().get();
      return true;
    } catch (Exception e) {
      log.info("Failed to connect to Kafka cluster {}: {}",kafkaServer,e.getMessage());
      return false;
    }finally {
      if (adminClient != null) {
        adminClient.close(Duration.ofMillis(100L));
      }
    }
  }
}
