package com.dbappsecurity.aas.module.notification.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.extra.mail.MailAccount;
import cn.hutool.extra.mail.MailUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceException;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.notification.entity.DingtalkBO;
import com.dbappsecurity.aas.module.notification.entity.config.DingtalkConfig;
import com.dbappsecurity.aas.module.notification.entity.MailBO;
import com.dbappsecurity.aas.module.notification.entity.config.MailConfig;
import com.dbappsecurity.aas.module.notification.entity.MailNormalBO;
import com.dbappsecurity.aas.module.notification.entity.MailNormalBO.MailAttachment;
import com.dbappsecurity.aas.module.notification.entity.NotificationLog;
import com.dbappsecurity.aas.module.notification.entity.NotificationStatusEnum;
import com.dbappsecurity.aas.module.notification.entity.SmsBO;
import com.dbappsecurity.aas.module.notification.entity.config.SmsConfig;
import com.dbappsecurity.aas.module.notification.mapper.NotificationLogMapper;
import com.dbappsecurity.aas.module.notification.send.dingtalk.DingChannel.DingChannelContent;
import com.dbappsecurity.aas.module.notification.send.dingtalk.DingSender;
import com.dbappsecurity.aas.module.notification.send.mail.MailChannel.MailNotificationContent;
import com.dbappsecurity.aas.module.notification.send.mail.MailSender;
import com.dbappsecurity.aas.module.notification.send.sms.HttpSendSms.HttpSendResult;
import com.dbappsecurity.aas.module.notification.send.sms.SmsChannel.SmsNotificationContent;
import com.dbappsecurity.aas.module.notification.send.sms.SmsSender;
import com.dbappsecurity.aas.module.system.config.service.SystemConfigService;
import com.taobao.api.ApiException;
import com.taobao.api.TaobaoResponse;
import java.io.File;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 通知发送测试服务
 *
 * @author spike.wang
 * @ClassName NotificationTestService.java
 * @createTime 2022/7/22 17:46:00
 */
@Slf4j
@Service
public class NotificationTestService {

  private final NotificationLogMapper notificationLogMapper;
  private final SystemConfigService systemConfigService;
  private final MailSender mailSender;
  private final SmsSender smsSender;
  private final DingSender dingSender;

  public NotificationTestService(NotificationLogMapper notificationLogMapper, SystemConfigService systemConfigService,
      MailSender mailSender, SmsSender smsSender, DingSender dingSender) {
    this.notificationLogMapper = notificationLogMapper;
    this.systemConfigService = systemConfigService;
    this.mailSender = mailSender;
    this.smsSender = smsSender;
    this.dingSender = dingSender;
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
  @Transactional(rollbackFor = Exception.class, noRollbackFor = ServiceException.class)
  public ApiResponse<NotificationLog> createDingtalkTest(DingtalkBO dingtalkBO) {
    dingtalkBO.setDingtalkEnable(1);
    if (CharSequenceUtil.isBlank(dingtalkBO.getDingtalkAppSecret())) {
      dingtalkBO.setDingtalkAppSecret(systemConfigService.getConfigBean(DingtalkConfig.class).getDingtalkAppSecret());
    }
    if (CharSequenceUtil.isBlank(dingtalkBO.getDingtalkWebhookSecret())) {
      dingtalkBO.setDingtalkWebhookSecret(
          systemConfigService.getConfigBean(DingtalkConfig.class).getDingtalkWebhookSecret());
    }
    NotificationLog notificationLog = new NotificationLog();
    notificationLog.setNotificationSendResult("测试钉消息发送成功").setNotificationSendStatus(NotificationStatusEnum.SUCCESS)
        .setNotificationChannel(DingtalkConfig.CONFIG_GROUP).setNotificationSource("createDingtalkTest")
        .setNotificationPriority(0).setNotificationCreateTime(LocalDateTime.now())
        .setMessageReceiver(dingtalkBO.getDingtalkTo())
        .setNotificationContent(new DingChannelContent(dingtalkBO.getDingtalkBody()).toString());
    try {
      TaobaoResponse response = dingSender.send(notificationLog, dingtalkBO);
      if (!response.isSuccess()) {
        notificationLog.setNotificationResponseDetail(response.getErrorCode());
        throw new RuntimeException(JSONObject.toJSONString(response));
      } else {
        notificationLog.setNotificationResponseDetail(JSONUtil.toJsonStr(response));
      }
    } catch (Exception e) {
      log.warn("发送测试钉消息失败", e);
      String errorCode = notificationLog.getNotificationResponseDetail();
      notificationLog.setNotificationSendResult("测试钉消息发送失败").setNotificationResponseDetail("测试钉消息发送失败：" + e)
          .setNotificationSendStatus(NotificationStatusEnum.FAILED);
      if (e instanceof ApiException) {
        throw ServiceExceptionUtil.buildException(ExceptionEnum.NOTIFICATION_SEND_FAIL, "1", "钉钉", CharSequenceUtil.subAfter(e.getMessage(),":",true));
      } else {
        String errorDesc = "错误代码为" + errorCode;
        switch (errorCode){
          case "-1" : errorDesc += "（系统繁忙）。"; break;
          case "310000" : {
            JSONObject response = JSONObject.parseObject(e.getMessage());
            String msg = response.getString("msg");
            String msgDesc = null;
            if(CharSequenceUtil.isNotBlank(msg)){
              msgDesc = CharSequenceUtil.subBetween(msg,"description:",";");
            }
            if(CharSequenceUtil.isBlank(msgDesc)){
              msgDesc = CharSequenceUtil.subBetween(msg,"错误描述:",";");
            }
            if(CharSequenceUtil.isBlank(msgDesc)){
              msgDesc = msg;
            }
            errorDesc += ("（" + msgDesc + "）");
          } break;
          case "400013" : errorDesc += "（群已被解散）。"; break;
          case "400102" :errorDesc += "（机器人已停用）。"; break;
          case "400106" : errorDesc += "（机器人不存在）。"; break;
          case "88" : {
            JSONObject response = JSONObject.parseObject(e.getMessage());
            errorDesc += ("（" + response.getString("subMsg") + "）");
          }break;
          default:
        }
        throw ServiceExceptionUtil.buildException(ExceptionEnum.NOTIFICATION_SEND_FAIL, "1", "钉钉",errorDesc );
      }
    } finally {
      notificationLogMapper.insert(notificationLog);
    }
    return ApiResponse.success(notificationLog);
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
  @Transactional(rollbackFor = Exception.class, noRollbackFor = ServiceException.class)
  public ApiResponse<NotificationLog> createMailTest(MailBO mailBO) {
    mailBO.setMailEnable(1);
    if (CharSequenceUtil.isBlank(mailBO.getMailAuthPassword())) {
      mailBO.setMailAuthPassword(systemConfigService.getConfigBean(MailConfig.class).getMailAuthPassword());
    }
    NotificationLog notificationLog = new NotificationLog();
    notificationLog.setNotificationSendResult("测试邮件发送成功").setNotificationSendStatus(NotificationStatusEnum.SUCCESS)
        .setNotificationChannel(MailConfig.CONFIG_GROUP).setNotificationSource("createMailTest")
        .setNotificationPriority(0).setNotificationCreateTime(LocalDateTime.now())
        .setMessageReceiver(mailBO.getMailTo())
        .setNotificationContent(new MailNotificationContent(mailBO.getMailBody(), mailBO.getMailSubject()).toString());
    try {
      String result = mailSender.send(notificationLog, mailBO);
      notificationLog.setNotificationResponseDetail("测试邮件发送返回信息：" + result);
    } catch (Exception e) {
      log.warn("发送测试邮件失败", e);
      notificationLog.setNotificationSendResult("测试邮件发送失败").setNotificationResponseDetail("测试邮件发送失败：" + e)
          .setNotificationSendStatus(NotificationStatusEnum.FAILED);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.NOTIFICATION_SEND_FAIL, "1", "邮件", e.getMessage());
    } finally {
      notificationLogMapper.insert(notificationLog);
    }
    return ApiResponse.success(notificationLog);
  }

  /**
   * 发送邮件普通消息
   *
   * @param mailBO 发送邮件普通消息业务对象
   *
   * @return com.dbappsecurity.aas.module.notification.entity.NotificationLog
   *
   * @author stream.shen
   * @date 2022/9/27 15:50
   */
  @Transactional(rollbackFor = Exception.class, noRollbackFor = ServiceException.class)
  public NotificationLog createMailMessage(MailNormalBO mailBO) {
    NotificationLog notificationLog = new NotificationLog();
    notificationLog.setNotificationSendResult("邮件普通消息发送成功").setNotificationSendStatus(NotificationStatusEnum.SUCCESS)
        .setNotificationChannel(MailConfig.CONFIG_GROUP).setNotificationSource("createMailMessage")
        .setNotificationPriority(0).setNotificationCreateTime(LocalDateTime.now())
        .setMessageReceiver(mailBO.getMailTo())
        .setNotificationContent(new MailNotificationContent(mailBO.getMailBody(), mailBO.getMailSubject()).toString());
    try {
      MailAccount mailAccount = mailSender.getMailAccount(systemConfigService.getConfigBean(MailConfig.class));
      List<String> tos = CharSequenceUtil.split(notificationLog.getMessageReceiver(), StringPool.COMMA);
      List<File> files = new ArrayList<>();
      if (CollectionUtil.isNotEmpty(mailBO.getMailAttachmentList())) {
        for (MailAttachment attachment : mailBO.getMailAttachmentList()) {
          files.add(new File(attachment.getMailAttachmentPath()));
        }
      }
      String result = MailUtil.send(mailAccount, tos, null, null, mailBO.getMailSubject(), mailBO.getMailBody(), true,
          files.toArray(new File[0]));
      notificationLog.setNotificationResponseDetail(result);
    } catch (Exception e) {
      log.warn("发送普通邮件失败", e);
      notificationLog.setNotificationSendResult("发送普通邮件失败").setNotificationResponseDetail("发送普通邮件失败：" + e)
          .setNotificationSendStatus(NotificationStatusEnum.FAILED);
    } finally {
      notificationLogMapper.insert(notificationLog);
    }
    return notificationLog;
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
  @Transactional(rollbackFor = Exception.class, noRollbackFor = ServiceException.class)
  public NotificationLog createSmsTest(SmsBO smsBO) {
    String httpSmsURL = smsBO.getHttpSmsURL();
    //地址若不是null,就验证格式
    if (httpSmsURL != null && !(httpSmsURL.startsWith("http://") || httpSmsURL.startsWith("https://") )){
      throw ServiceExceptionUtil.buildException(ExceptionEnum.INTERFACE_INPUT_PARAMETER_EXCEPTION, "HTTP短信调用URL地址异常!");
    }
    smsBO.setSmsEnable(1);
    if (CharSequenceUtil.isBlank(smsBO.getDbSmsPassword())) {
      smsBO.setDbSmsPassword(systemConfigService.getConfigBean(SmsConfig.class).getDbSmsPassword());
    }
    NotificationLog notificationLog = new NotificationLog();
    notificationLog.setNotificationSendResult("测试短信发送成功").setNotificationSendStatus(NotificationStatusEnum.SUCCESS)
        .setNotificationChannel(SmsConfig.CONFIG_GROUP)
        .setNotificationContent(new SmsNotificationContent(smsBO.getSmsBody()).toString())
        .setNotificationSource("createSmsTest").setNotificationPriority(0)
        .setNotificationCreateTime(LocalDateTime.now()).setMessageReceiver(smsBO.getSmsTo());

    try {
      Object result = smsSender.send(notificationLog, smsBO);
      if (result instanceof HttpSendResult) {
        HttpSendResult sendResult = (HttpSendResult) result;
        notificationLog.setNotificationRequestDetail(sendResult.getReq())
            .setNotificationResponseDetail(sendResult.getRes());
        if (!sendResult.isSuccess()) {
          throw new RuntimeException(notificationLog.getNotificationResponseDetail());
        }
      }
    } catch (Exception e) {
      log.warn("发送短信告警测试消息失败", e);
      notificationLog.setNotificationSendResult("测试短信发送失败").setNotificationResponseDetail("测试短信发送失败：" + e)
          .setNotificationSendStatus(NotificationStatusEnum.FAILED);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.NOTIFICATION_SEND_FAIL, "1", "短信", e.getMessage());
    } finally {
      notificationLogMapper.insert(notificationLog);
    }
    return notificationLog;
  }

  public static void main(String[] args) {
    String ff = """
        {"body":"{\\"errcode\\":310000,\\"errmsg\\":\\"错误描述:关键词不匹配;解决方案:请联系群管理员查看此机器人的关键词，并在发送的信息中包含此关键词;\\"}","errcode":310000,"errmsg":"错误描述:关键词不匹配;解决方案:请联系群管理员查看此机器人的关键词，并在发送的信息中包含此关键词;","errorCode":"310000","msg":"错误描述:关键词不匹配;解决方案:请联系群管理员查看此机器人的关键词，并在发送的信息中包含此关键词;","params":{"msgtype":"text","at":"{\\"atMobiles\\":[]}","text":"{\\"content\\":\\"这是测试消息，如果您收到该消息，说明您的钉钉外送配置是可用的\\"}"},"subCode":"","subMsg":"","success":false}
        """;
    JSONObject response = JSONObject.parseObject(ff);
    String msg = response.getString("msg");
  }
}
