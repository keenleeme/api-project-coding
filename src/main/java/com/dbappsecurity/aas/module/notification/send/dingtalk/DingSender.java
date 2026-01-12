package com.dbappsecurity.aas.module.notification.send.dingtalk;

import cn.hutool.cache.impl.TimedCache;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.dbappsecurity.aas.module.notification.entity.NotificationLog;
import com.dbappsecurity.aas.module.notification.entity.config.DingtalkConfig;
import com.dbappsecurity.aas.module.notification.send.DisableSendException;
import com.dbappsecurity.aas.module.notification.send.dingtalk.DingChannel.DingChannelContent;
import com.dbappsecurity.aas.module.notification.service.NotificationConfigService;
import com.dbappsecurity.aas.utils.NetIpUtil;
import com.dingtalk.api.DefaultDingTalkClient;
import com.dingtalk.api.DingTalkClient;
import com.dingtalk.api.request.OapiGettokenRequest;
import com.dingtalk.api.request.OapiMessageCorpconversationAsyncsendV2Request;
import com.dingtalk.api.request.OapiRobotSendRequest;
import com.dingtalk.api.request.OapiV2UserGetbymobileRequest;
import com.dingtalk.api.response.OapiGettokenResponse;
import com.dingtalk.api.response.OapiMessageCorpconversationAsyncsendV2Response;
import com.dingtalk.api.response.OapiRobotSendResponse;
import com.dingtalk.api.response.OapiV2UserGetbymobileResponse;
import com.taobao.api.ApiException;
import com.taobao.api.TaobaoResponse;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;
import org.springframework.stereotype.Component;

/**
 * 钉消息发送
 *
 * @author stream.shen
 * @ClassName DingSender.java
 * @createTime 2022/7/14 20:02:00
 */
@Slf4j
@Data
@Component
public class DingSender {

  private static final String WEBHOOK = "webhook";
  private static final String CORP_MESSAGE = "corpMessage";
  /**
   * 钉钉发送工作通知对应的客户端
   */
  public static final DefaultDingTalkClient DEFAULT_DING_TALK_CLIENT = new DefaultDingTalkClient(
      "https://oapi.dingtalk.com/topapi/message/corpconversation/asyncsend_v2");
  /**
   * 钉钉机器人消息发送token获取对应的客户端
   */
  public static final DefaultDingTalkClient DEFAULT_DING_ACCESS_TOKEN_CLIENT = new DefaultDingTalkClient(
      "https://oapi.dingtalk.com/gettoken");
  /**
   * 钉钉根据手机号码获取用户id对应的客户端
   */
  public static final DefaultDingTalkClient DEFAULT_DING_USER_ID_CLIENT = new DefaultDingTalkClient(
      "https://oapi.dingtalk.com/topapi/v2/user/getbymobile");
  /**
   * 钉钉机器人消息发送token缓存
   */
  private static TimedCache<String, String> accessTokenTimedCache = new TimedCache<>(TimeUnit.HOURS.toMillis(1));
  /**
   * 钉钉userid缓存
   */
  private static final TimedCache<String, String> USER_ID_CACHE = new TimedCache<>(TimeUnit.MINUTES.toMillis(3));

  private final NotificationConfigService notificationConfigService;

  public DingSender(NotificationConfigService notificationConfigService) {
    this.notificationConfigService = notificationConfigService;
  }

  public TaobaoResponse send(NotificationLog notificationLog)
      throws NoSuchAlgorithmException, InvalidKeyException, ApiException {
    return send(notificationLog, this.notificationConfigService.getDingtalkConfig());
  }

  public TaobaoResponse send(NotificationLog notificationLog, DingtalkConfig dingtalkConfig)
      throws NoSuchAlgorithmException, InvalidKeyException, ApiException {
    if (dingtalkConfig.getDingtalkEnable() == 0) {
      throw new DisableSendException("钉钉配置未开启，暂不发送");
    } else {
      switch (dingtalkConfig.getDingtalkChannel()) {
        case WEBHOOK:
          return sendRobotMsg(notificationLog, dingtalkConfig);
        case CORP_MESSAGE:
          return sendWorkMsg(notificationLog, dingtalkConfig);
        default:
          throw new IllegalArgumentException("未知钉消息发送渠道:" + dingtalkConfig.getDingtalkChannel() + "。钉消息发送失败。");
      }
    }
  }

  /**
   * 钉钉发送工作通知
   *
   * @param notificationLog 告警日志对象
   * @param dingtalkConfig  钉钉信息发送配置对象
   *
   * @return void
   *
   * @author stream.shen
   * @date 2022/7/14 21:46
   */
  private OapiMessageCorpconversationAsyncsendV2Response sendWorkMsg(NotificationLog notificationLog,
      DingtalkConfig dingtalkConfig) throws ApiException {

    if (CharSequenceUtil.isBlank(notificationLog.getMessageReceiver())) {
      throw new IllegalArgumentException("消息接收人为空");
    }

    String content = DingChannelContent.getThis(notificationLog.getNotificationContent()).getDingTalkContent();
    if (CharSequenceUtil.isBlank(content)) {
      throw new IllegalArgumentException("消息为空");
    }

    String token = getAccessToken(dingtalkConfig.getDingtalkAppKey(), dingtalkConfig.getDingtalkAppSecret());

    OapiMessageCorpconversationAsyncsendV2Request request2 = new OapiMessageCorpconversationAsyncsendV2Request();
    request2.setUseridList(getUserid(notificationLog.getMessageReceiver(), token));
    request2.setAgentId(Long.valueOf(dingtalkConfig.getDingtalkAppAgent()));
    request2.setToAllUser(false);

    OapiMessageCorpconversationAsyncsendV2Request.Msg msg = new OapiMessageCorpconversationAsyncsendV2Request.Msg();
    msg.setMsgtype("text");
    msg.setText(new OapiMessageCorpconversationAsyncsendV2Request.Text());
    msg.getText().setContent(content);
    request2.setMsg(msg);

    notificationLog.setNotificationRequestDetail(
        JSONUtil.toJsonStr(dingtalkConfig) + "\n" + JSONUtil.toJsonStr(request2));

    return DEFAULT_DING_TALK_CLIENT.execute(request2, token);
  }

  /**
   * 钉钉发送机器人消息
   *
   * @param notificationLog 告警日志对象
   * @param dingtalkConfig  钉钉信息发送配置对象
   *
   * @return void
   *
   * @author stream.shen
   * @date 2022/7/14 21:47
   */
  private OapiRobotSendResponse sendRobotMsg(NotificationLog notificationLog, DingtalkConfig dingtalkConfig)
      throws ApiException, NoSuchAlgorithmException, InvalidKeyException {

    URL webhookUrl;
    try {
      webhookUrl = URI.create(dingtalkConfig.getDingtalkWebhook()).toURL();
    } catch (MalformedURLException e) {
      throw new IllegalArgumentException("webhook URL无法解析");
    }
    String host = webhookUrl.getHost();
    // 判断是否为域名，若为域名，则转换成ip
    String domainToIp = NetIpUtil.domainToIp(host);
    if (CharSequenceUtil.isNotBlank(domainToIp)) {
      host = domainToIp;
    }
    if (CharSequenceUtil.startWithAny(host, "127", "0.", "[::1") || host.contains("localhost")) {
      throw new IllegalArgumentException("webhook URL地址禁止连接");
    }

    DingTalkClient client = new DefaultDingTalkClient(
        getRobotUrl(dingtalkConfig.getDingtalkWebhook(), dingtalkConfig.getDingtalkWebhookSecret()));

    OapiRobotSendRequest request2 = new OapiRobotSendRequest();
    request2.setMsgtype("text");
    OapiRobotSendRequest.Text text = new OapiRobotSendRequest.Text();
    text.setContent(DingChannelContent.getThis(notificationLog.getNotificationContent()).getDingTalkContent());

    List<String> mobiles = CharSequenceUtil.split(notificationLog.getMessageReceiver(), StringPool.COMMA, 0, true,
        true);
    request2.setText(text);
    OapiRobotSendRequest.At at = new OapiRobotSendRequest.At();
    at.setAtMobiles(mobiles);

    request2.setAt(at);

    notificationLog.setNotificationRequestDetail(
        JSONUtil.toJsonStr(dingtalkConfig) + "\n" + JSONUtil.toJsonStr(request2));

    return client.execute(request2);
  }

  /**
   * 获取机器人url
   *
   * @param webhookUrl    钉钉机器人webhook地址
   * @param webhookSecret 钉钉机器人密钥
   *
   * @return java.lang.String
   *
   * @author stream.shen
   * @date 2022/7/15 12:28
   */
  private static String getRobotUrl(String webhookUrl, String webhookSecret)
      throws NoSuchAlgorithmException, InvalidKeyException {
    Map<String, String> map = getSign(webhookSecret);
    return webhookUrl + "&timestamp=" + map.get("timestamp") + "&sign=" + map.get("sign");
  }

  /**
   * 获取加密签名
   *
   * @param robotSecret 钉钉机器人密钥
   *
   * @return java.util.Map<java.lang.String, java.lang.String>
   *
   * @author stream.shen
   * @date 2022/7/15 12:25
   */
  private static Map<String, String> getSign(String robotSecret) throws NoSuchAlgorithmException, InvalidKeyException {
    Map<String, String> map = new HashMap<>(2);
    Long timestamp = System.currentTimeMillis();
    map.put("timestamp", timestamp.toString());
    String sign = "";
    if (CharSequenceUtil.isNotBlank(robotSecret)) {
      String stringToSign = timestamp + "\n" + robotSecret;
      Mac mac = Mac.getInstance("HmacSHA256");
      mac.init(new SecretKeySpec(robotSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
      byte[] signData = mac.doFinal(stringToSign.getBytes(StandardCharsets.UTF_8));
      sign = URLEncoder.encode(new String(Base64.encodeBase64(signData)), StandardCharsets.UTF_8);
    }
    map.put("sign", sign);
    return map;
  }

  /**
   * 获取token
   *
   * @return java.lang.String
   *
   * @author stream.shen
   * @date 2022/7/20 10:35
   */
  private static String getAccessToken(String appKey, String appSecret) throws ApiException {
    String accessToken = accessTokenTimedCache.get(appKey);
    if (CharSequenceUtil.isBlank(accessToken)) {
      OapiGettokenRequest request = new OapiGettokenRequest();
      request.setAppkey(appKey);
      request.setAppsecret(appSecret);
      request.setHttpMethod("GET");
      OapiGettokenResponse response = DEFAULT_DING_ACCESS_TOKEN_CLIENT.execute(request);
      if (response.isSuccess()) {
        accessTokenTimedCache.put(appKey, response.getAccessToken(), (response.getExpiresIn() / 2) * 1000);
      } else {
        throw new RuntimeException("发送工作通知，获取token失败：" + response.getErrmsg());
      }
      return response.getAccessToken();
    } else {
      return accessToken;
    }
  }

  /**
   * 根据手机号码获取userid
   *
   * @return java.lang.String 手机号码(英文逗号隔开)
   *
   * @author stream.shen
   * @date 2022/7/19 21:15
   */
  public static String getUserid(String userPhones, String token) throws ApiException {
    String userid = USER_ID_CACHE.get(userPhones);
    if (CharSequenceUtil.isNotBlank(userid)) {
      return userid;
    } else {
      List<String> phones = CharSequenceUtil.split(userPhones, StringPool.COMMA, 0, true, true);
      List<String> userIdList = new ArrayList<>(phones.size());
      OapiV2UserGetbymobileRequest req = new OapiV2UserGetbymobileRequest();
      for (String phone : phones) {
        req.setMobile(phone);
        OapiV2UserGetbymobileResponse rsp = DEFAULT_DING_USER_ID_CLIENT.execute(req, token);
        if (rsp.isSuccess()) {
          if (JSONUtil.isTypeJSON(rsp.getBody())) {
            JSONObject body = JSON.parseObject(rsp.getBody());
            Object result = body.get("result");
            if (result != null) {
              JSONObject resultJson = (JSONObject) result;
              userIdList.add((String) resultJson.get("userid"));
            }
          }
        } else {
          log.info("{}获取对应钉钉userid失败：{}-{}", phone, rsp.getErrcode(), rsp.getErrmsg());
        }
      }
      String userIds = CollectionUtil.join(userIdList, StringPool.COMMA);
      USER_ID_CACHE.put(userPhones, userIds);
      return userIds;
    }
  }
}
