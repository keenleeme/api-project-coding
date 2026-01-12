package com.dbappsecurity.aas.module.log.delivery.main.filter;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ArrayUtil;
import com.dbappsecurity.aas.module.log.delivery.main.config.LogDeliveryFilterDetail;
import com.dbappsecurity.aas.module.log.streaming.event.AbstractLogEvent;
import com.dbappsecurity.aas.module.log.streaming.event.AlarmLogEvent;
import com.dbappsecurity.aas.module.log.streaming.event.AuditLogEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 日志外送数据过滤因子-应用层协议
 *
 * @author stream.shen
 * @ClassName LogDeliveryProtoAppFactor.java
 * @createTime 2025/8/20 16:22:00
 */
@Slf4j
@Component
public class LogDeliveryProtoAppFilterFactor implements ILogDeliveryFilterFactor {

  @Override
  public Boolean match(AbstractLogEvent abstractLogEvent, LogDeliveryFilterDetail logDeliveryFilterDetail) {
    String protoApp = logDeliveryFilterDetail.getProtoApp();
    if (CharSequenceUtil.isNotEmpty(protoApp) && !"all".equals(protoApp)) {
      String[] protocols = protoApp.split(",");
      return matchProtoApp(protocols, abstractLogEvent);
    }

    return true;
  }

  private boolean matchProtoApp(String[] protocols, AbstractLogEvent logEvent) {
    String logProtoApp;
    if (logEvent instanceof AuditLogEvent) {
      logProtoApp = ((AuditLogEvent) logEvent).getProtoApp();
    } else if (logEvent instanceof AlarmLogEvent) {
      logProtoApp = ((AlarmLogEvent) logEvent).getProtoApp();
    } else {
      logProtoApp = null;
    }

    boolean protocolMatches = ArrayUtil.contains(protocols, logProtoApp);
    if (protocolMatches && "http".equals(logProtoApp)) {
      // 设置了按http过滤，则判断是否为websocket的握手包，如果是握手包，即使这条日志协议是http也认为不是http
      protocolMatches = !isWebsocketHandshake(logEvent);
    }

    return protocolMatches;
  }

  /**
   * 判断是否为websocket的握手包。和后台一致的判断标准：响应码101，请求头和响应头的Connection为Upgrade，Upgrade为websocket
   *
   * @param logEvent 待外送的日志
   *
   * @return boolean true - 此日志为websocket的握手包，false - 此包不是websocket的握手包
   *
   * @author spike.wang
   * @date 2024/3/7 11:04
   */
  private boolean isWebsocketHandshake(AbstractLogEvent logEvent) {
    String rspCode = logEvent.getRspCode();
    if (!"101".equals(rspCode)) {
      // websocket握手包成功的响应码101
      return false;
    }

    // 判断标准：
    // 请求头
    //   Connection: Upgrade
    //   Upgrade: websocket
    // 响应头
    //   Upgrade: websocket
    //   Connection: upgrade
    return "upgrade".equalsIgnoreCase(logEvent.getReqHeaderValue("Connection"))
        && "websocket".equalsIgnoreCase(logEvent.getReqHeaderValue("Upgrade"))
        && "websocket".equalsIgnoreCase(logEvent.getRspHeaderValue("Upgrade"))
        && "upgrade".equalsIgnoreCase(logEvent.getRspHeaderValue("Connection"));

  }
}
