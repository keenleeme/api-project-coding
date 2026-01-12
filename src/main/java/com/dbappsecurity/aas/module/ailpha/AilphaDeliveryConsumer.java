package com.dbappsecurity.aas.module.ailpha;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.dbappsecurity.aas.module.ailpha.config.AilphaDbConfig;
import com.dbappsecurity.aas.module.ailpha.config.AliphaBaseCache;
import com.dbappsecurity.aas.module.ailpha.delivery.AilphaAlarmLogSender;
import com.dbappsecurity.aas.module.ailpha.delivery.AilphaAuditLogSender;
import com.dbappsecurity.aas.module.ailpha.entity.AilphaAlarmLogMessage;
import com.dbappsecurity.aas.module.ailpha.entity.AilphaAuditLogMessage;
import com.dbappsecurity.aas.module.ailpha.entity.AilphaBaseMessage;
import com.dbappsecurity.aas.module.log.streaming.LogConsumerOrderTag;
import com.dbappsecurity.aas.module.log.streaming.annotation.LogTopicType;
import com.dbappsecurity.aas.module.log.streaming.consumer.IAlarmLogConsumer;
import com.dbappsecurity.aas.module.log.streaming.consumer.IAuditLogConsumer;
import com.dbappsecurity.aas.module.log.streaming.event.AlarmLogEvent;
import com.dbappsecurity.aas.module.log.streaming.event.AuditLogEvent;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * 日志外送主入口
 *
 * @author lixiaoqiang
 * @ClassName DataDeliveryConsumer.java
 * @createTime 2023/7/10 15:16:00
 */
@Slf4j
@Component
@LogTopicType({"log.audit.enriched", "log.alarm.enriched"})
@Order(LogConsumerOrderTag.AILPHA_LOG_DELIVERY)
public class AilphaDeliveryConsumer implements IAuditLogConsumer, IAlarmLogConsumer {

  final AliphaBaseCache aliphaBaseCache;
  final AilphaAlarmLogSender ailphaAlarmLogSender;
  final AilphaAuditLogSender ailphaAuditLogSender;
  public AilphaDeliveryConsumer(AliphaBaseCache aliphaBaseCache, AilphaAlarmLogSender ailphaAlarmLogSender, AilphaAuditLogSender ailphaAuditLogSender) {
    this.aliphaBaseCache = aliphaBaseCache;
    this.ailphaAlarmLogSender = ailphaAlarmLogSender;
    this.ailphaAuditLogSender = ailphaAuditLogSender;
  }
  @Override
  public void acceptAlarmLog(AlarmLogEvent alarmLogEvent) {
    try {
      AilphaDbConfig dbConfig = aliphaBaseCache.getDbConfig();
      //启用推送 并且连接正常
      if (dbConfig != null && dbConfig.getAilphaEnable() == 1 && (ailphaAlarmLogSender.isRunning() || ailphaAuditLogSender.isRunning())) {
        //赋值 alarmLogEvent中能获取的字段
        AilphaAlarmLogMessage logMessage = AilphaAlarmLogMessage.build(alarmLogEvent);
        //赋值其他公共字段（拿缓存）
        this.buildByCache(logMessage);

        //判断是否需要重新加载kafka配置
        if (aliphaBaseCache.isNeedRefreshDbConfig()) {
          //重新初始化kafka信息
          ailphaAlarmLogSender.init(aliphaBaseCache.getDbConfig());
          ailphaAuditLogSender.init(aliphaBaseCache.getDbConfig());
          //修改配置刷新状态
          aliphaBaseCache.setNeedRefreshDbConfig(false);
        }
        //去除消息中的null字段，并转换为jsonString
        String json = convertObjectToJson(logMessage);
        if (StringUtils.isNotBlank(json)) {
          //发送告警消息
          ailphaAlarmLogSender.send(json);
          //发送审计消息
          ailphaAuditLogSender.send(json);
        }
      }
    }catch (Exception e) {
      log.warn("acceptAlarmLog-发送数据到ailpha失败。{}.msg:{}",e, JSONObject.toJSONString(alarmLogEvent));
    }
  }


  @Override
  public void acceptAuditLog(AuditLogEvent auditLogEvent) {
    try {
      AilphaDbConfig dbConfig = aliphaBaseCache.getDbConfig();
      //启用推送 并且连接正常
      if (dbConfig != null && dbConfig.getAilphaEnable() == 1 && ailphaAuditLogSender.isRunning()) {
        //赋值 alarmLogEvent中能获取的字段
        AilphaAuditLogMessage logMessage = AilphaAuditLogMessage.build(auditLogEvent);
        //赋值其他公共字段（拿缓存）
        this.buildByCache(logMessage);
        //判断是否需要重新加载kafka配置
        if (aliphaBaseCache.isNeedRefreshDbConfig()) {
          //重新初始化kafka信息
          ailphaAlarmLogSender.init(aliphaBaseCache.getDbConfig());
          ailphaAuditLogSender.init(aliphaBaseCache.getDbConfig());
          //修改配置刷新状态
          aliphaBaseCache.setNeedRefreshDbConfig(false);
        }
        //去除消息中的null字段，并转换为jsonString
        String json = convertObjectToJson(logMessage);
        if (StringUtils.isNotBlank(json)) {
          //发送审计消息
          ailphaAuditLogSender.send(json);
        }
      }
    }catch (Exception e) {
      log.warn("acceptAuditLog-发送数据到ailpha失败。{}.msg:{}",e, JSONObject.toJSONString(auditLogEvent));
    }
  }

  /**
   * 查询缓存，赋值
   * @param  logMessage logMessage
   */
  public void buildByCache(AilphaBaseMessage logMessage){
    logMessage.setMachineCode(aliphaBaseCache.getSystemUUID())
      .setSendHostAddress(aliphaBaseCache.getSystemIp())
      .setDeviceAddress(aliphaBaseCache.getSystemIp());
  }

  /**
   * 去除object中的null字段，并转换为jsonString 返回
   * @param object 需要转换的对象
   * @return String
   */
  public String convertObjectToJson(AilphaBaseMessage object){
    ObjectMapper objectMapper = new ObjectMapper();
    objectMapper.setSerializationInclusion(JsonInclude.Include.NON_EMPTY);
    try {
      return objectMapper.writeValueAsString(object);
    } catch (JsonProcessingException ignored) {
      return null;
    }
  }
  @Scheduled(fixedDelay = 60, initialDelay = 60, timeUnit = TimeUnit.SECONDS)
  public void logSpeed() {
    AilphaDbConfig dbConfig = aliphaBaseCache.getDbConfig();
    if (dbConfig.getAilphaEnable() == 1) {
      String alarmLogSpeed = ailphaAlarmLogSender.logSpeed();
      String auditLogSpeed = ailphaAuditLogSender.logSpeed();
      log.info("上个60秒内平均推送AILPHA态势平台速度[审计日志:{}/s,告警日志:{}/s]",auditLogSpeed,alarmLogSpeed);
    }
  }

  public static void main(String[] args) {
    String s = "{\"accountPickLocation\":\"\",\"accountTokenLocation\":\"\",\"api_path_segments\":{\"0\":\"httpbin.org:443\"},\"app_main_class\":\"应用类\",\"app_sub_class\":\"WEB服务器\",\"audit_id\":2854872820950302913,\"content_type\":\"\",\"data_level\":0,\"dip\":\"10.20.152.200\",\"dip_region_name\":\"\",\"dmac\":\"FF-FF-FF-FF-FF-FF\",\"dport\":47808,\"ethx\":\"eth4\",\"event_time\":1690286267290105,\"ext1\":\"\",\"ext2\":\"\",\"ext3\":\"\",\"ext4\":\"\",\"ext5\":\"\",\"ext6\":\"\",\"http_method\":\"CONNECT\",\"id\":2854872820950302913,\"is_alarm\":0,\"is_api_audit\":0,\"is_depart_frontier\":0,\"is_depart_security_domain\":0,\"is_dip_abroad\":0,\"is_sip_abroad\":0,\"logLocalTime\":1690286267290,\"logType\":\"audit\",\"login_user\":\"\",\"proto_app\":\"http\",\"proto_trans\":\"TCP\",\"req_body\":\"\",\"req_domain\":\"10.20.152.200:47808\",\"req_len\":0,\"req_line\":\"CONNECT httpbin.org:443 HTTP/1.0\",\"req_url\":\"httpbin.org:443\",\"rsp_body\":\"\",\"rsp_code\":\"200\",\"rsp_len\":0,\"rsp_line\":\"HTTP/1.1 200 Connection established\",\"rsp_success\":1,\"rsp_time\":0,\"session_id\":\"1857606519457804\",\"sip\":\"39.104.57.170\",\"sip_region_name\":\"\",\"smac\":\"FF-FF-FF-FF-FF-FF\",\"sport\":10001,\"src_trans_ip\":\"\",\"tenant_id\":\"\",\"user_agent\":\"\",\"vlan_id\":\"352\",\"xff\":\"\"}";
    AuditLogEvent log = JSON.parseObject(s,AuditLogEvent.class);
    //赋值 alarmLogEvent中能获取的字段
    AilphaAuditLogMessage logMessage = AilphaAuditLogMessage.build(log);
    System.out.println(logMessage);
  }
}
