package com.dbappsecurity.aas.module.ailpha.entity;

import com.dbappsecurity.aas.module.log.streaming.event.AuditLogEvent;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;


/**
 * @Classname :  AlarmLogMessage
 * @Description : 对接ailpha告警日志消息
 * @Date :2023/7/11 9:10
 * @Created by   : lion.li
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class AilphaAuditLogMessage extends AilphaBaseMessage{

  /**
   * 将 auditLogEvent对象里的字段赋值给 AlarmLogMessage
   * @param event auditLogEvent
   * @return AlarmLogMessage
   */
  public static AilphaAuditLogMessage build(AuditLogEvent event){
    //赋值通过注解能直接赋值的字段
    AilphaAuditLogMessage msg = new AilphaAuditLogMessage();
    msg.buildCommon(event,msg);
    //事件id
    msg.setEventId(String.valueOf(event.getAuditId()));
    msg.setName("HTTP请求访问");
    //事件消息
    String msgStr = "HTTP请求访问。来源:" + event.getSip() + "/" + event.getSport() + ",目的：" + event.getDip() + "/" + event.getDport();
    msg.setMessage(msgStr);
    //事件数量eventCount
    msg.setEventCount(1);
    //原始数据类型
    msg.setLogType("traffic");
    //数据类型
    msg.setDataType("traffic");
    //数据子类
    msg.setDataSubType("httpTraffic");
    //事件级别
    msg.setSeverity(0);
    return msg;
  }

}
