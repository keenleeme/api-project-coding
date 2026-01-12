package com.dbappsecurity.aas.module.notification.controller;


import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RestController;
import com.dbappsecurity.aas.module.notification.service.NotificationLogService;

/**
 *
 * 通知发送日志 前端控制器
 *
 *
 * @author spike.wang
 * @createTime 2022/07/11 20:22:00
 */
@RestController
@RequestMapping("/api/notificationLog")
public class NotificationLogController {

  /**
   * 通知发送日志 服务
   */
  private final NotificationLogService notificationLogService;

  public NotificationLogController(NotificationLogService notificationLogService) {
    this.notificationLogService = notificationLogService;
  }





}

