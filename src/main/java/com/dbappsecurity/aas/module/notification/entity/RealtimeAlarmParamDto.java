package com.dbappsecurity.aas.module.notification.entity;


import com.dbappsecurity.aas.module.log.streaming.event.AlarmLogTag;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 实时告警模板可用参数-传输传输对象
 *
 * @author ning.liu
 * @ClassName RealtimeAlarmParamDto.java
 * @createTime 2022/7/18 11:36:00
 */
@Data
@Accessors(chain = true)
public class RealtimeAlarmParamDto implements Serializable {

  /**
   * 实时告警模板可用参数
   */
  private List<TemplateParam> realtimeAlarmParam;


  @SuppressWarnings("java:S3252")
  public static RealtimeAlarmParamDto build() {
    RealtimeAlarmParamDto realtimeAlarmParamDto = new RealtimeAlarmParamDto();
    realtimeAlarmParamDto.setRealtimeAlarmParam(new ArrayList<>(40));
    realtimeAlarmParamDto.add(AlarmLogTag.ALARM_ID, "告警日志ID", "1643060363610729666")
        .add(AlarmLogTag.AUDIT_ID_ALL, "审计日志ID列表", "1643060363610729668,1643060363610729669")
        .add(AlarmLogTag.ALARM_LEVEL, "告警等级", "3")
        .add(AlarmLogTag.ALARM_LEVEL_NAME, "告警等级名称", "高危")
        .add(AlarmLogTag.ALARM_NAME, "告警名称", "下载敏感信息")
        .add(AlarmLogTag.EVENT_TIME, "发生时间（微秒）", "1672652075106203")
        .add(AlarmLogTag.PROTO_TRANS, "传输层协议", "TCP")
        .add(AlarmLogTag.PROTO_APP, "应用层协议", "http")
        .add(AlarmLogTag.ETHX, "抓包网口", "eth0")
        .add(AlarmLogTag.SESSION_ID, "会话ID", "2016068858349134")
        .add(AlarmLogTag.VLAN_ID, "vlanID", "0")
        .add(AlarmLogTag.SMAC, "来源MAC", "60-DB-15-73-46-01")
        .add(AlarmLogTag.SIP, "来源IP", "192.168.1.1")
        .add(AlarmLogTag.SPORT, "来源端口", "44492")
        .add(AlarmLogTag.HTTP_METHOD, "HTTP方法", "POST")
        .add(AlarmLogTag.REQ_DOMAIN, "请求域名", "www.example.com")
        .add(AlarmLogTag.REQ_URL, "请求URL", "www.example.com/user/doLogin?type=1")
        .add(AlarmLogTag.USER_AGENT, "请求User-Agent",
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/108.0.0.0 Safari/537.36")
        .add(AlarmLogTag.LOGIN_USER, "登录用户", "test_user")
        .add(AlarmLogTag.API_TYPE, "API类型", "login")
        .add(AlarmLogTag.REQ_LEN, "请求信息长度（字节）", "19")
        .add(AlarmLogTag.REQ_LINE, "请求行", "POST /user/doLogin HTTP/1.1")
        .add(AlarmLogTag.REQ_HEADER_ALL, "请求头全部内容",
            "{\\\"accept\\\":\\\"application/openmetrics-text; version=0.0.1,text/plain;version=0.0.4;q=0.5,*/*;q=0.1\\\",\\\"accept-encoding\\\":\\\"gzip\\\",\\\"user-agent\\\":\\\"Prometheus/2.32.1\\\"}")
        .add(AlarmLogTag.REQ_BODY, "请求体", "email=example%40example.com")
        .add(AlarmLogTag.DMAC, "目的MAC", "08-35-71-90-80-42")
        .add(AlarmLogTag.DIP, "目的IP", "192.168.1.2")
        .add(AlarmLogTag.DPORT, "目的端口", "80")
        .add(AlarmLogTag.RSP_LEN, "响应信息长度（字节）", "120")
        .add(AlarmLogTag.RSP_LINE, "响应行", "HTTP/1.1 200 OK")
        .add(AlarmLogTag.RSP_HEADER_ALL, "响应头全部内容",
            "{\\\"content-type\\\":\\\"application/json; charset=utf-8\\\",\\\"date\\\":\\\"Mon, 02 Jan 2023 09:34:20 GMT\\\",\\\"transfer-encoding\\\":\\\"chunked\\\"}")
        .add(AlarmLogTag.RSP_BODY, "响应体", "{\\\"code\\\": 0, \\\"message\\\": \\\"success\\\"}")
        .add(AlarmLogTag.RSP_CODE, "响应码", "200")
        .add(AlarmLogTag.RSP_TIME, "响应时间（微秒）", "1000")
        .add(AlarmLogTag.RSP_SUCCESS, "响应内容是否成功", "1")
        .add(AlarmLogTag.CONTENT_TYPE, "响应头Content-Type", "application/json")
        .add(AlarmLogTag.DATA_TAG_LEVEL, "数据标签及等级", "{\\\"固定电话\\\":2,\\\"护照号\\\":3}")
        .add(AlarmLogTag.EVENT_TIME_FMT, "日志发生时间（yyyy-MM-dd HH:mm:ss）", "2023-01-02 17:34:35")
        .add(AlarmLogTag.DATA_TAG_LIST, "数据标签列表", "固定电话,护照号");

    return realtimeAlarmParamDto;
  }


  private RealtimeAlarmParamDto add(String tag, String comment, String example) {
    String exp = "${" + tag + "}";
    TemplateParam templateParam = new TemplateParam(exp, comment, example);
    this.realtimeAlarmParam.add(templateParam);

    return this;
  }

}
