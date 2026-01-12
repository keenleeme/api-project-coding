package com.dbappsecurity.aas.module.notification.service;

import com.dbappsecurity.aas.module.notification.entity.config.DingtalkConfig;
import com.dbappsecurity.aas.module.notification.entity.config.MailConfig;
import com.dbappsecurity.aas.module.notification.entity.config.SmsConfig;
import com.dbappsecurity.aas.module.system.config.service.SystemConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

/**
 * @author stream.shen
 * @ClassName NotificationConfigService.java
 * @createTime 2022/7/14 22:25:00
 */
@Service
@Slf4j
public class NotificationConfigService {


  private final SystemConfigService systemConfigService;

  public NotificationConfigService(SystemConfigService systemConfigService) {
    this.systemConfigService = systemConfigService;
  }

  /**
   * 获取钉钉通知配置
   *
   * @return com.dbappsecurity.aas.module.notification.entity.DingtalkConfig 钉钉通知配置
   *
   * @author spike.wang
   * @date 2022/7/22 17:43
   */
  @Cacheable(cacheNames = SystemConfigService.CACHE_NAME_SYSTEM_CONFIG_BEAN, key = "#root.method.returnType")
  public DingtalkConfig getDingtalkConfig() {
    return this.systemConfigService.getConfigBean(DingtalkConfig.class);
  }

  /**
   * 获取邮件通知配置
   *
   * @return com.dbappsecurity.aas.module.notification.entity.MailConfig 邮件通知配置
   *
   * @author spike.wang
   * @date 2022/7/22 17:02
   */
  @Cacheable(cacheNames = SystemConfigService.CACHE_NAME_SYSTEM_CONFIG_BEAN, key = "#root.method.returnType")
  public MailConfig getMailConfig() {
    return this.systemConfigService.getConfigBean(MailConfig.class);
  }

  /**
   * 获取短信通知配置
   *
   * @return com.dbappsecurity.aas.module.notification.entity.SmsConfig 短信通知配置
   *
   * @author spike.wang
   * @date 2022/7/22 17:03
   */
  @Cacheable(cacheNames = SystemConfigService.CACHE_NAME_SYSTEM_CONFIG_BEAN, key = "#root.method.returnType")
  public SmsConfig getSmsConfig() {
    return this.systemConfigService.getConfigBean(SmsConfig.class);
  }

  /**
   * 更新钉钉通知配置
   *
   * @param dingtalkConfig 待更新的钉钉通知配置
   *
   * @return com.dbappsecurity.aas.module.notification.entity.DingtalkConfig 更新后的钉钉通知配置
   *
   * @author spike.wang
   * @date 2022/7/22 17:04
   */
  @CacheEvict(cacheNames = SystemConfigService.CACHE_NAME_SYSTEM_CONFIG_BEAN, key = "#root.method.returnType")
  public DingtalkConfig updateDingtalkConfig(DingtalkConfig dingtalkConfig) {
    this.systemConfigService.updateByConfigBean(dingtalkConfig);

    //类内部调用，不会走缓存
    return this.getDingtalkConfig();
  }

  /**
   * 更新邮件通知配置
   *
   * @param mailConfig 待更新的邮件通知配置
   *
   * @return com.dbappsecurity.aas.module.notification.entity.MailConfig 更新后的邮件通知配置
   *
   * @author spike.wang
   * @date 2022/7/22 17:05
   */
  @CacheEvict(cacheNames = SystemConfigService.CACHE_NAME_SYSTEM_CONFIG_BEAN, key = "#root.method.returnType")
  public MailConfig updateMailConfig(MailConfig mailConfig) {
    this.systemConfigService.updateByConfigBean(mailConfig);

    //类内部调用，不会走缓存
    return this.getMailConfig();
  }

  /**
   * 更新短信通知配置
   *
   * @param smsConfig 待更新的短信通知配置
   *
   * @return com.dbappsecurity.aas.module.notification.entity.SmsConfig 更新后的短信通知配置
   *
   * @author spike.wang
   * @date 2022/7/22 17:09
   */
  @CacheEvict(cacheNames = SystemConfigService.CACHE_NAME_SYSTEM_CONFIG_BEAN, key = "#root.method.returnType")
  public SmsConfig updateSmsConfig(SmsConfig smsConfig) {
    this.systemConfigService.updateByConfigBean(smsConfig);

    //类内部调用，不会走缓存
    return this.getSmsConfig();
  }

  /**
   * 重置钉钉通知配置
   *
   * @return com.dbappsecurity.aas.module.notification.entity.DingtalkConfig 重置后的钉钉通知配置
   *
   * @author spike.wang
   * @date 2022/7/22 17:31
   */
  @CacheEvict(cacheNames = SystemConfigService.CACHE_NAME_SYSTEM_CONFIG_BEAN, key = "#root.method.returnType")
  public DingtalkConfig resetDingtalkConfig() {
    this.systemConfigService.restoreConfig(DingtalkConfig.CONFIG_GROUP);

    //类内部调用，不会走缓存
    return this.getDingtalkConfig();
  }

  /**
   * 重置邮件通知配置
   *
   * @return com.dbappsecurity.aas.module.notification.entity.MailConfig 重置后的邮件通知配置
   *
   * @author spike.wang
   * @date 2022/7/22 17:42
   */
  @CacheEvict(cacheNames = SystemConfigService.CACHE_NAME_SYSTEM_CONFIG_BEAN, key = "#root.method.returnType")
  public MailConfig resetMailConfig() {
    this.systemConfigService.restoreConfig(MailConfig.CONFIG_GROUP);

    //类内部调用，不会走缓存
    return this.getMailConfig();
  }

  /**
   * 重置短信通知配置
   *
   * @return com.dbappsecurity.aas.module.notification.entity.SmsConfig 重置后的短信通知配置
   *
   * @author spike.wang
   * @date 2022/7/22 17:42
   */
  @CacheEvict(cacheNames = SystemConfigService.CACHE_NAME_SYSTEM_CONFIG_BEAN, key = "#root.method.returnType")
  public SmsConfig resetSmsConfig() {
    this.systemConfigService.restoreConfig(SmsConfig.CONFIG_GROUP);

    //类内部调用，不会走缓存
    return this.getSmsConfig();
  }

}
