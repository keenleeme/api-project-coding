package com.dbappsecurity.aas.module.log.delivery.main.send;

import com.cloudbees.syslog.SyslogMessage;
import com.cloudbees.syslog.sender.AbstractSyslogMessageSender;
import com.dbappsecurity.aas.module.log.delivery.main.config.LogDeliveryTaskInstance;
import java.io.CharArrayWriter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Syslog 外送服务
 *
 * @author spike.wang
 * @ClassName SyslogDeliveryService.java
 * @createTime 2022/5/30 15:07:00
 */
@Slf4j
@Service
public class SyslogDeliveryService {


  public void send(String message, LogDeliveryTaskInstance taskInstance) {
    AbstractSyslogMessageSender syslogSender = taskInstance.getSyslogSender();

    try {
      SyslogMessage syslogMessage = this.buildSyslogMessage(message, syslogSender);
      syslogSender.sendMessage(syslogMessage);
    } catch (Exception e) {
      log.warn("syslog 发送失败", e);
    }
  }


  /**
   * 构建syslog消息对象
   *
   * @param message 待发送的日志字符串
   *
   * @return com.cloudbees.syslog.SyslogMessage 构建出来的syslog消息对象
   *
   * @author spike.wang
   * @date 2020/4/22 14:10
   */
  private SyslogMessage buildSyslogMessage(String message, AbstractSyslogMessageSender sender) {
    //构建syslog消息对象
    SyslogMessage syslogMessage = new SyslogMessage();

    //消息体的writer
    CharArrayWriter charArrayWriter = new CharArrayWriter();
    charArrayWriter.append(message);
    syslogMessage.setMsg(charArrayWriter);

    //syslog的其他配置项

    //应用名称
    syslogMessage.setAppName(sender.getDefaultAppName());
    //程序模块
    syslogMessage.setFacility(sender.getDefaultFacility());
    //主机名
    syslogMessage.setHostname(sender.getDefaultMessageHostname());
    //严重等级
    syslogMessage.setSeverity(sender.getDefaultSeverity());

    return syslogMessage;
  }


}
