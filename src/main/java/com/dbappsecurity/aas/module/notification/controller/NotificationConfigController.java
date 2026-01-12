package com.dbappsecurity.aas.module.notification.controller;


import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.module.notification.entity.config.DingtalkConfig;
import com.dbappsecurity.aas.module.notification.entity.config.MailConfig;
import com.dbappsecurity.aas.module.notification.entity.RealtimeAlarmParamDto;
import com.dbappsecurity.aas.module.notification.entity.config.SmsConfig;
import com.dbappsecurity.aas.module.notification.service.NotificationConfigService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 告警通知-参数配置-管理
 *
 * @author ning.liu
 * @createTime 2022/07/12 16:00:00
 */
@RestController
@RequestMapping("/api/notification")
public class NotificationConfigController {


  private final NotificationConfigService notificationConfigService;

  public NotificationConfigController(NotificationConfigService notificationConfigService) {
    this.notificationConfigService = notificationConfigService;
  }

  /**
   * 获取钉钉配置
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.notification.entity.DingtalkConfig>
   *
   * @author ning.liu
   * @date 2022/7/13 12:19
   */
  @GetMapping("/dingtalkConfig")
  public ApiResponse<DingtalkConfig> getDingtalkConfig() {
    return ApiResponse.success(this.notificationConfigService.getDingtalkConfig());
  }

  /**
   * 获取邮件配置
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.notification.entity.MailConfig>
   *
   * @author ning.liu
   * @date 2022/7/13 12:19
   */
  @GetMapping("/mailConfig")
  public ApiResponse<MailConfig> getMailConfig() {
    return ApiResponse.success(this.notificationConfigService.getMailConfig());
  }

  /**
   * 获取短信配置
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.notification.entity.SmsConfig>
   *
   * @author ning.liu
   * @date 2022/7/13 12:20
   */
  @GetMapping("/smsConfig")
  public ApiResponse<SmsConfig> getSmsConfig() {
    return ApiResponse.success(this.notificationConfigService.getSmsConfig());
  }

  /**
   * 修改钉钉配置
   *
   * @param dingtalkConfig 钉钉配置bean
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.notification.entity.DingtalkConfig>
   *
   * @author ning.liu
   * @date 2022/7/13 12:20
   */
  @PutMapping("/dingtalkConfig")
  public ApiResponse<DingtalkConfig> modifyDingtalkConfig(@RequestBody DingtalkConfig dingtalkConfig) {
    return ApiResponse.success(this.notificationConfigService.updateDingtalkConfig(dingtalkConfig));
  }

  /**
   * 修改邮件配置
   *
   * @param mailConfig 邮件bean
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.notification.entity.MailConfig>
   *
   * @author ning.liu
   * @date 2022/7/13 12:20
   */
  @PutMapping("/mailConfig")
  public ApiResponse<MailConfig> modifyMailConfig(@RequestBody MailConfig mailConfig) {
    return ApiResponse.success(this.notificationConfigService.updateMailConfig(mailConfig));
  }

  /**
   * 修改短信配置
   *
   * @param smsConfig 短信配置bean
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.notification.entity.smsConfig>
   *
   * @author ning.liu
   * @date 2022/7/13 12:21
   */
  @PutMapping("/smsConfig")
  public ApiResponse<SmsConfig> modifySmsConfig(@RequestBody SmsConfig smsConfig) {
    return ApiResponse.success(this.notificationConfigService.updateSmsConfig(smsConfig));
  }

  /**
   * 清空钉钉配置
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.notification.entity.DingtalkConfig>
   *
   * @author ning.liu
   * @date 2022/7/13 12:22
   */
  @DeleteMapping("/dingtalkConfig")
  public ApiResponse<DingtalkConfig> deleteDingtalkConfig() {
    return ApiResponse.success(this.notificationConfigService.resetDingtalkConfig());
  }

  /**
   * 清空邮件配置
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.notification.entity.MailConfig>
   *
   * @author ning.liu
   * @date 2022/7/13 12:22
   */
  @DeleteMapping("/mailConfig")
  public ApiResponse<MailConfig> deleteMailConfig() {
    return ApiResponse.success(this.notificationConfigService.resetMailConfig());
  }

  /***
   * 清空短信配置
   *
   * @param
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.notification.entity.SmsConfig>
   * @throws
   * @author ning.liu
   * @date 2022/7/13 12:26
   */
  @DeleteMapping("/smsConfig")
  public ApiResponse<SmsConfig> deleteSmsConfig() {
    return ApiResponse.success(this.notificationConfigService.resetSmsConfig());
  }

  /**
   * 获取告警通知模板可用的参数
   *
   * @param
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.notification.entity.RealtimeAlarmParamDto>
   * @throws
   * @author ning.liu
   * @date 2022/7/18 14:14
   */
  @GetMapping("/alarmTemplateParam")
  public ApiResponse<RealtimeAlarmParamDto> getAlarmTemplateParam() {
    RealtimeAlarmParamDto dto = RealtimeAlarmParamDto.build();
    return ApiResponse.success(dto);
  }

}

