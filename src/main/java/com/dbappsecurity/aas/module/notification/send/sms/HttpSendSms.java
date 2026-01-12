package com.dbappsecurity.aas.module.notification.send.sms;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.net.NetUtil;
import cn.hutool.core.net.URLEncodeUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.dbappsecurity.aas.module.notification.entity.HttpSmsHeader;
import com.dbappsecurity.aas.module.notification.entity.NotificationLog;
import com.dbappsecurity.aas.module.notification.entity.config.SmsConfig;
import com.dbappsecurity.aas.module.notification.send.sms.SmsChannel.SmsNotificationContent;
import java.net.InetAddress;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.UnknownHostException;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * HTTP发送短信
 *
 * @author stream.shen
 * @ClassName HttpSendSms.java
 * @createTime 2022/7/14 19:33:00
 */
@Slf4j
@Data
@Component
public class HttpSendSms {

  public static HttpSendResult send(NotificationLog notificationLog, SmsConfig smsConfig) {
    return sendUseHutool(notificationLog, smsConfig);
  }

  private static void checkHostSendToLocal(String url) {
    try {
      InetAddress domain = InetAddress.getByName(new URI(url).toURL().getHost());
      if (domain == null) {
        return;
      }
      // 判断是否为本地地址、多播地址
      if (domain.isSiteLocalAddress() || domain.isLinkLocalAddress() || domain.isMulticastAddress()) {
        throw new IllegalArgumentException("http请求发送目标连接地址不能为本地地址" );
      }

      // 获得本地IP地址对象集合
      LinkedHashSet<InetAddress> inetAddressList = NetUtil.localAddressList(null);
      if (inetAddressList.contains(domain)) {
        throw new IllegalArgumentException("http请求发送目标连接地址不能为本地地址");
      }
    } catch (URISyntaxException | MalformedURLException | UnknownHostException e) {
      log.error("将目标连接地址转成IP地址对象异常", e);
      throw new IllegalArgumentException("http请求发送目标连接地址无法访问");
    }
  }

  private static HttpSendResult sendUseHutool(NotificationLog notificationLog, SmsConfig smsConfig) {
    HttpRequest httpRequest;
    HttpResponse httpResponse;
    HttpSendResult sendResult = new HttpSendResult();
    String method = smsConfig.getHttpSmsMethod();
    String url = smsConfig.getHttpSmsURL();
    String headers = smsConfig.getHttpSmsHeaders();
    String body = smsConfig.getHttpSmsBody();
    List<HttpSmsHeader> headerList = getHeaders(headers);
    String receivers = notificationLog.getMessageReceiver();
    SmsNotificationContent smsNotificationContent = SmsNotificationContent.getThis(
        notificationLog.getNotificationContent());
    // 校验http请求url，禁止向本地发起http请求
    checkHostSendToLocal(url);
    if (!CharSequenceUtil.containsAnyIgnoreCase(method, "GET", "POST", "PUT", "PATCH", "DELETE", "HEAD", "OPTIONS",
        "TRACE", "CONNECT")) {
      throw new IllegalArgumentException("不支持请求方式" + method);
    }

    String urlParam = "";
    switch (method) {
      case "GET":
        if (CharSequenceUtil.contains(url, StringPool.QUESTION_MARK)) {
          urlParam = CharSequenceUtil.subAfter(url, StringPool.QUESTION_MARK, false);
          url = CharSequenceUtil.subBefore(url, StringPool.QUESTION_MARK, false);
        }
        httpRequest = HttpUtil.createGet(url);
        break;
      case "POST":
        httpRequest = HttpRequest.post(url);
        break;
      case "PUT":
        httpRequest = HttpRequest.put(url);
        break;
      case "PATCH":
        httpRequest = HttpRequest.patch(url);
        break;
      case "DELETE":
        httpRequest = HttpRequest.delete(url);
        break;
      case "HEAD":
        httpRequest = HttpRequest.head(url);
        break;
      case "OPTIONS":
        httpRequest = HttpRequest.options(url);
        break;
      case "TRACE":
        httpRequest = HttpRequest.trace(url);
        break;
      default:
        throw new IllegalArgumentException("不支持的请求类型:" + method);
    }
    for (HttpSmsHeader header : headerList) {
      httpRequest.header(header.getHttpSmsHeaderName(), header.getHttpSmsHeaderValue());
    }

    Map<String, Object> requestParamMap = new HashMap<>();
    for (String receiver : CharSequenceUtil.split(receivers, StringPool.COMMA, -1, true, true)) {
      //短信内容构造
      //可以使用 ${phone} 和 ${content} 两个参数，分别表示手机号码和短信内容。 例：Uid=username&key=password&Mobil=${phone}&Text=${content}
      String bodyReplaced = "";
      if (CharSequenceUtil.isNotBlank(body)) {
        bodyReplaced = CharSequenceUtil.replace(body, "${phone}", receiver);
        bodyReplaced = CharSequenceUtil.replace(bodyReplaced, "${content}", smsNotificationContent.getSmsContent());
      }
      switch (method) {
        case "GET":
          String urlParamReplaced = "";
          if (CharSequenceUtil.isNotBlank(urlParam)) {
            urlParamReplaced = CharSequenceUtil.replace(urlParam, "${phone}", receiver);
            urlParamReplaced = CharSequenceUtil.replace(urlParamReplaced, "${content}",
                smsNotificationContent.getSmsContent());
          }
          String completeRequestParam = CharSequenceUtil.join(StringPool.AMPERSAND, urlParamReplaced,
              CharSequenceUtil.removePrefix(bodyReplaced, StringPool.QUESTION_MARK));
          for (String from : CharSequenceUtil.split(completeRequestParam, StringPool.AMPERSAND)) {
            List<String> pramSplit = CharSequenceUtil.split(from, StringPool.EQUALS, 2, false, true);
            if (!CollectionUtil.isEmpty(pramSplit)) {
              pramSplit.add("");
              requestParamMap.put(pramSplit.get(0), pramSplit.get(1));
            }
          }
          for (Map.Entry<String, Object> entry : requestParamMap.entrySet()) {
            httpRequest.form(entry.getKey(), URLEncodeUtil.encode((String) entry.getValue()));
          }
          break;
        default:
          httpRequest.body(bodyReplaced);
          break;
      }

      httpResponse = httpRequest.execute();
      sendResult.setReq(sendResult.getReq() + "\n" + httpRequest);
      sendResult.setRes(sendResult.getRes() + "\n" + httpResponse);
      if (!httpResponse.isOk()) {
        sendResult.setSuccess(false);
      }
    }

    return sendResult;
  }

  /**
   * 将json格式请求头数据转换为集合
   *
   * @param headers 请求头数据
   *
   * @return java.util.List<com.dbappsecurity.aas.module.notification.entity.HttpSmsHeader>
   *
   * @author stream.shen
   * @date 2022/7/17 10:32
   */
  private static List<HttpSmsHeader> getHeaders(String headers) {
    try {
      return JSONUtil.toList(headers, HttpSmsHeader.class);
    } catch (Exception e) {
      log.warn("解析http请求头异常，返回空集合，解析数据为：{}", headers, e);
      return CollectionUtil.empty(List.class);
    }
  }

  /**
   * Http请求结果
   */
  @Data
  public static class HttpSendResult {

    /**
     * 请求
     */
    private String req = "";

    /**
     * 响应
     */
    private String res = "";

    /**
     * 请求结果
     */
    private boolean success = true;

  }

}
