package com.dbappsecurity.aas.module.notification.controller;

import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.module.notification.entity.DingtalkBO;
import com.dbappsecurity.aas.module.notification.entity.MailBO;
import com.dbappsecurity.aas.module.notification.entity.MailNormalBO;
import com.dbappsecurity.aas.module.notification.entity.NotificationLog;
import com.dbappsecurity.aas.module.notification.entity.SmsBO;
import com.dbappsecurity.aas.module.notification.service.NotificationTestService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 通知测试发送控制器
 *
 * @author spike.wang
 * @ClassName NotificationTestController.java
 * @createTime 2022/7/22 17:48:00
 */
@RestController
@RequestMapping("/api/notification")
public class NotificationTestController {

  private final NotificationTestService notificationTestService;

  public NotificationTestController(NotificationTestService notificationTestService) {
    this.notificationTestService = notificationTestService;
  }

  /**
   * 发送钉钉告警测试消息
   *
   * @param dingtalkBO 钉钉业务对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.notification.entity.NotificationLog>
   *
   * @author stream.shen
   * @date 2022/7/14 22:20
   */
  @ApiLog("发送钉钉告警测试消息")
  @PostMapping("/dingtalkTest")
  public ApiResponse<NotificationLog> createDingtalkTest(@RequestBody @Validated DingtalkBO dingtalkBO) {
    return this.notificationTestService.createDingtalkTest(dingtalkBO);
  }

  /**
   * 发送邮件告警测试消息
   *
   * @param mailBO 邮件业务对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.notification.entity.NotificationLog>
   *
   * @author stream.shen
   * @date 2022/7/14 22:20
   */
  @ApiLog("发送邮件告警测试消息")
  @PostMapping("/mailTest")
  public ApiResponse<NotificationLog> createMailTest(@RequestBody @Validated MailBO mailBO) {
    return this.notificationTestService.createMailTest(mailBO);
  }

  /**
   * 发送邮件普通消息
   *
   * @param mailBO 发送邮件普通消息业务对象
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.notification.entity.NotificationLog>
   * @throws
   * @author stream.shen
   * @date 2022/9/27 15:49
  */
  @ApiLog("发送邮件普通消息")
  @PostMapping("/sendMail")
  public ApiResponse<NotificationLog> createMailMessage(@RequestBody @Validated MailNormalBO mailBO){
    return ApiResponse.success(this.notificationTestService.createMailMessage(mailBO));
  }

  /**
   * 发送短信告警测试消息
   *
   * @param smsBO 短信业务对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.notification.entity.NotificationLog>
   *
   * @author stream.shen
   * @date 2022/7/14 22:20
   */
  @ApiLog("发送短信告警测试消息")
  @PostMapping("/smsTest")
  public ApiResponse<NotificationLog> createSmsTest(@RequestBody @Validated SmsBO smsBO) {
    return ApiResponse.success(this.notificationTestService.createSmsTest(smsBO));
  }


}
