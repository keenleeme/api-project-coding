package com.dbappsecurity.aas.module.ailpha;

import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.dbappsecurity.aas.module.ailpha.entity.AilphaAlarmLogMessage;
import com.dbappsecurity.aas.module.log.streaming.event.AlarmLogEvent;
import org.apache.poi.util.StringUtil;
import org.apache.tika.utils.StringUtils;

import java.net.URI;
import java.net.URL;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Classname :  BaseMessage
 * @Description : TODO
 * @Date :2023/7/12 16:54
 * @Created by   : lion.li
 */
public class AilphaMessageUtil {


  public static final int MAX_SIZE = 10*1024;


  /**
   * 构建请求头
   * @param reqLine reqLine
   * @return String
   */
  public static String buildHeader(String reqLine, Map<String, String> headerAll) {
    try {
      StringBuilder reqLineBuilder = new StringBuilder(reqLine);
      for (String key : headerAll.keySet()) {
        reqLineBuilder.append(StringPool.NEWLINE).append(key).append(": ").append(headerAll.get(key));
      }
      reqLine = reqLineBuilder.toString();
      return reqLine;
    } catch (Exception ignored) {
    }
    return reqLine;
  }

  /**
   * HTTPRefer
   * @param protoApp protoApp
   * @return String
   */
  public static String buildHttpReferer(String protoApp, String reqDomain) {
    return protoApp + "://" + reqDomain;
  }

  /**
   * 获取没有参数的url
   * @param reqUrl reqUrl
   * @return  String
   */
  public static String buildUrl(String reqUrl){
    //长度小于2，直接返回
    if (StringUtils.isBlank(reqUrl) || reqUrl.length() < 2){
      return reqUrl;
    }
    String path = null;
    try {
      URL url = new URI("http://" +reqUrl).toURL();
      path = url.getPath();
    } catch (Exception e) {
      if (reqUrl.contains(StringPool.QUESTION_MARK)) {
        path = reqUrl.substring(0,reqUrl.indexOf(StringPool.QUESTION_MARK));
      }
    }
    return path;
  }

  public static String buildTag(Map<String, Integer> dataTagLevel) {
    if (dataTagLevel != null){
      return JSONObject.toJSONString(dataTagLevel.keySet());
    }else {
      return null;
    }
  }

  /**
   * 将aas数据结果和ailpha关联
   * @param rspSuccess 成功：1 ，失败：0 尝试：2
   */
  public static String buildCatOutcome(int rspSuccess) {
    String rsp;
    switch (rspSuccess) {
      case 0:
        rsp= "FAIL";
        break;
      case 2:
        rsp = "Attempt";
        break;
      default:
        rsp = "OK";
    }
    return rsp;
  }

  /**
   * 构建消息
   * @return  String
   */
  public static String buildDataMessage(Map<String, List<String>> dataTagHitDetails) {
    if (dataTagHitDetails != null){
      try {
        List<String> collectList = new ArrayList<>();
        for (Map.Entry<String, List<String>> entry : dataTagHitDetails.entrySet()) {
          List<String> list = entry.getValue().stream().distinct().collect(Collectors.toList());
          collectList.addAll(list);
        }
        return truncateString(String.join("/", collectList));
      }catch (Exception ignored) {
      }
    }
    return null;
  }

  /**
   * 拼接消息
   * ${alert.signature}。来源：${srcAddress}/${srcPort}，目的：${destAddress}/${destPort}
   * @param alarmLogEvent alarmLogEvent
   * @return String 消息拼接
   */
  public static String buildMessage(AlarmLogEvent alarmLogEvent) {
    return alarmLogEvent.getAlarmName() +"。来源:" + alarmLogEvent.getSip() + "/" + alarmLogEvent.getSport() + ",目的：" + alarmLogEvent.getDip() + "/" + alarmLogEvent.getDport();
  }

  /**
   * 将aas告警和ailpha级别关联
   * @param alarmLevel aas端告警级别alarmLevel
   * @return String  ailpha级别
   */
  public static int buildSeverity(Integer alarmLevel) {
    int level;
    switch (alarmLevel) {
      case 1:
        level = 3;
        break;
      case 2:
        level= 5;
        break;
      case 3:
        level = 7;
        break;
      default:
        level = 0;
    }
    return level;
  }
  public static JSONObject buildAddr(String regionName,Integer isAbroad) {
    JSONObject json = new JSONObject();
    String country = "";
    String region = "";
    String city = "";
    if (CharSequenceUtil.isNotBlank(regionName)) {
      if (isAbroad == 1) {
        //境外
        country = regionName;
      } else {
        //境内
        country = "中国";
        region = CharSequenceUtil.subBefore(regionName, "/", false).replace("省","").replace("市","");
        city = CharSequenceUtil.subAfter(regionName, "/", true).replace("市","");
      }
      json.put("country", country);
      json.put("region", region);
      json.put("city", city);
    }else {
      json.put("country", "局域网");
      json.put("region", "局域网");
      json.put("city", "局域网");
    }
    return json;
  }

  public static String buildHttpVersion(String rspLine) {
    try {
      return rspLine.substring(0, rspLine.indexOf(StringPool.SPACE));
    } catch (Exception ignored) {
    }
    return null;
  }

  public static Long buildResponseTime(long rspTime) {
    if (rspTime > 0) {
      return rspTime/1000;
    }
    return null;
  }

  /**
   * 数据长度限制
   * @param body body
   * @return String
   */
  public static String truncateString(String body) {
    try {
      if (body.length() <= MAX_SIZE) {
        return body;
      } else {
        return body.substring(0, MAX_SIZE);
      }
    }catch (Exception ignored) {
    }
    return null;
  }

  /**
   * 构造攻击高亮报文
   * @param matchText matchText
   * @param msg msg
   * @return String
   */
  public static String buildHLShift(String matchText,AilphaAlarmLogMessage msg ) {
    try {
      String symbol = "|~HiGh~|";
      JSONObject jsonObject = JSONObject.parseObject(matchText);
      if (jsonObject.containsKey("regex")) {
        String regex = jsonObject.getString("regex");
        if (regex.contains(symbol)){
          String shift = Arrays.stream(CharSequenceUtil.subBetweenAll(matchText, symbol)).distinct().limit(1)
              .collect(Collectors.joining(","));
          if (StringUtil.isNotBlank(shift)) {
            if (msg.getRequestHeader()!=null && msg.getRequestHeader().contains(shift)){
              return getHLShiftCode(msg.getRequestHeader(),shift,"1");
            } else if (msg.getRequestBody()!=null && msg.getRequestBody().contains(shift)){
              return getHLShiftCode(msg.getRequestBody(),shift,"2");
            }else if (msg.getResponseHeader()!=null && msg.getResponseHeader().contains(shift)){
              return getHLShiftCode(msg.getResponseHeader(),shift,"4");
            }else if (msg.getResponseMsg()!=null && msg.getResponseMsg().contains(shift)){
              return getHLShiftCode(msg.getResponseMsg(),shift,"8");
            }
          }
        }
      }
    }catch (Exception ignored) {
    }
    return null;
  }
  private static String getHLShiftCode(String str, String shift,String type) {
    String code = "[begin-end][type]";
    int begin = str.indexOf(shift);
    return code.replace("begin",String.valueOf(begin))
        .replace("end",String.valueOf(begin+shift.length()))
        .replace("type",type);
  }

  /**
   * 数据流方向
   * @param sipRegionName sip
   * @param dipRegionName dip
   * @return String
   */
  public static String buildDirection(String sipRegionName, String dipRegionName) {
    String sipInternalIP = CharSequenceUtil.isBlank(sipRegionName) ? "0" : "1";
    String dipInternalIP = CharSequenceUtil.isBlank(dipRegionName) ? "0" : "1";
    return sipInternalIP + dipInternalIP;
  }

  public static String buildRequestContentType(Map<String, String> header) {
    if (header!=null && header.containsKey("content-type")){
      return header.get("content-type");
    }
    return null;
  }
}
