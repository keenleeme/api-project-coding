package com.dbappsecurity.aas.utils;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.net.NetUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.thread.ThreadUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;

import java.math.BigInteger;
import java.util.List;

/**
 * 网络IP处理工具类
 *
 * @author zhen.li
 * @ClassName NetIpUtil.java
 * @createTime 2022/11/22 10:40:00
 */
@Slf4j
public class NetIpUtil {

  /**
   * IPV6地址正则表达式
   */
  private static final String IPV6_REGEX = "^(([\\da-fA-F]{1,4}:){7}[\\da-fA-F]{1,4}|([\\da-fA-F]{1,4}:){1,7}:|([\\da-fA-F]{1,4}:){1,6}:[\\da-fA-F]{1,4}|([\\da-fA-F]{1,4}:){1,5}(:[\\da-fA-F]{1,4}){1,2}|([\\da-fA-F]{1,4}:){1,4}(:[\\da-fA-F]{1,4}){1,3}|([\\da-fA-F]{1,4}:){1,3}(:[\\da-fA-F]{1,4}){1,4}|([\\da-fA-F]{1,4}:){1,2}(:[\\da-fA-F]{1,4}){1,5}|[\\da-fA-F]{1,4}:((:[\\da-fA-F]{1,4}){1,6})|:((:[\\da-fA-F]{1,4}){1,7}|:)|fe80:(:[\\da-fA-F]{0,4}){0,4}%[\\da-zA-Z]+|::(ffff(:0{1,4})?:)?((25[0-5]|(2[0-4]|1?\\d)?\\d)\\.){3}(25[0-5]|(2[0-4]|1?\\d)?\\d)|([\\da-fA-F]{1,4}:){1,4}:((25[0-5]|(2[0-4]|1?\\d)?\\d)\\.){3}(25[0-5]|(2[0-4]|1?\\d)?\\d))$";

  /**
   * 判断IP是否匹配表达式
   *
   * @param ip         IP
   * @param expression 表达式
   *
   * @return boolean 返回IP是否匹配表达式结果
   *
   * @author zhen.li
   * @date 2022/11/22 11:31
   */
  public static boolean isMatch(String ip, String expression) {
    try {
      // 如果IP为IPV6格式，则通过IPV6格式匹配
      if (isIpv6(ip)) {
        return ipv6Match(ip, expression);
      }

      // 如果IP为IP4格式，则通过IPV4格式匹配
      return ipv4Match(ip, expression);
    } catch (Exception e) {
      log.error("IP匹配表达式异常", e);
      return false;
    }
  }

  /**
   * 通过IPV6格式匹配
   *
   * @param ip         IP
   * @param expression 表达式
   *
   * @return boolean
   *
   * @author zhen.li
   * @date 2023/8/16 15:36
   */
  public static boolean ipv6Match(String ip, String expression) {
    List<String> ipGroup = CollUtil.toList(expression.split(StringPool.COMMA));
    for (String ipExp : ipGroup) {
      // 判断IP表达式，是否包含 - 符号
      if (ipExp.contains(StringPool.DASH)) {
        String startIp = ipExp.split(StringPool.DASH)[0];
        String endIp = ipExp.split(StringPool.DASH)[1];
        // 如果表达式不是IPV6配置，则忽略匹配
        if (isIpv6(startIp) && isIpv6(endIp)) {
          if (isIpv6InRange(ip, startIp, endIp)) {
            return true;
          }
        }
      }

      // 不满足以上的条件，就是单纯的IP段
      if (ip.equals(ipExp)) {
        return true;
      }
    }
    return false;
  }

  /**
   * 通过IPV4格式匹配
   *
   * @param ip         IP
   * @param expression 表达式
   *
   * @return boolean
   *
   * @author zhen.li
   * @date 2023/8/16 15:21
   */
  public static boolean ipv4Match(String ip, String expression) {
    List<String> ipGroup = CollUtil.toList(expression.split(StringPool.COMMA));
    for (String ipExp : ipGroup) {
      // 判断IP表达式，是否包含 - 符号
      if (ipExp.contains(StringPool.DASH)) {
        String startIp = ipExp.split(StringPool.DASH)[0];
        String endIp = ipExp.split(StringPool.DASH)[1];
        if (isIpv4InRange(ip, startIp, endIp)) {
          return true;
        }
      }

      // 判断IP表达式，是否包含 * 符号
      if (ipExp.contains(StringPool.ASTERISK)) {
        String[] ipDotArray = ip.split("\\.");
        String[] ipExpDotArray = ipExp.split("\\.");
        boolean match = true;
        for (int i = 0; i < ipDotArray.length; i++) {
          if (i == 0) {
            if (!ipDotArray[i].equals(ipExpDotArray[i])) {
              match = false;
            }
          } else {
            if (!(ipDotArray[i].equals(ipExpDotArray[i]) || ipExpDotArray[i].equals(StringPool.ASTERISK))) {
              match = false;
            }
          }
        }
        if (match) {
          return true;
        }
      }

      // 判断IP表达式，是否包含 / 符号
      if (ipExp.contains(StringPool.SLASH)) {
        return NetUtil.isInRange(ip, ipExp);
      }

      // 不满足以上的条件，就是单纯的IP段
      if (ip.equals(ipExp)) {
        return true;
      }
    }
    return false;
  }

  /**
   * 判断IP地址是否为IPV6格式
   *
   * @param ip IP地址
   *
   * @author zhen.li
   * @date 2023/6/29 10:59
   */
  public static boolean isIpv6(String ip) {
    return ip.matches(IPV6_REGEX);
  }

  /**
   * 判断IP是否在IP组范围内 -- 仅适用于IPV6
   *
   * @param ip      原IP
   * @param startIp 起始IP
   * @param endIp   结束IP
   *
   * @return boolean
   *
   * @author zhen.li
   * @date 2023/8/16 15:35
   */
  public static boolean isIpv6InRange(String ip, String startIp, String endIp) {
    try {
      //不是ipv6 返回false
      if (!isIpv6(ip) || !isIpv6(startIp) || !isIpv6(endIp)){
        return false;
      }
      BigInteger ipBigInteger = NetUtil.ipv6ToBigInteger(ip);
      BigInteger startIpBigInteger = NetUtil.ipv6ToBigInteger(startIp);
      BigInteger endIpBigInteger = NetUtil.ipv6ToBigInteger(endIp);
      return ipBigInteger.compareTo(startIpBigInteger) > -1 && ipBigInteger.compareTo(endIpBigInteger) < 1;
    }catch (Exception e) {
      log.error("isIpv6InRange 异常,ip:{},startIp:{},endIp:{}",ip,startIp,endIp);
      return false;
    }
  }

  /**
   * 判断IP是否在IP组范围内 -- 仅适用于IPV4
   *
   * @param ip      原IP
   * @param startIp 起始IP
   * @param endIp   结束IP
   *
   * @return boolean
   *
   * @author zhen.li
   * @date 2022/11/22 11:08
   */
  public static boolean isIpv4InRange(String ip, String startIp, String endIp) {
    try {
      //有ipv6 返回false
      if (isIpv6(ip) || isIpv6(startIp) || isIpv6(endIp)){
        return false;
      }
      long ipLong = NetUtil.ipv4ToLong(ip);
      long startIpLong = NetUtil.ipv4ToLong(startIp);
      long endIpLong = NetUtil.ipv4ToLong(endIp);
      return ipLong >= startIpLong && ipLong <= endIpLong;
    }catch (Exception e) {
      log.error("isIpv4InRange 异常,ip:{},startIp:{},endIp:{}",ip,startIp,endIp);
      return false;
    }
  }

  /**
   * 将域名转换成IP
   *
   * @param domain 域名
   * @return java.lang.String
   *
   * @author zhen.li
   * @date 2024/11/27 10:44
   */
  public static String domainToIp(String domain) {
    if (StrUtil.isBlank(domain)) {
      return null;
    }
    // 1、先判断域名是否符合正在表达式
    String patten = "^(?!-)[A-Za-z0-9-]{1,63}(?<!-)(\\.(?!-)[A-Za-z0-9-]{1,63}(?<!-))*\\.[A-Za-z]{2,}$";
    // 如果不符合，则直接返回空
    if (!domain.matches(patten)) {
      return null;
    }
    try {
      // 2、获取域名对应的IP，需联网请求DNS服务器
      InetAddress inetAddresses = InetAddress.getByName(domain);
      if (inetAddresses != null) {
        return inetAddresses.getHostAddress();
      }
    } catch (UnknownHostException e) {
      log.error("域名转换IP异常, 域名:{}", domain);
    }
    return null;
  }


  /**
   * 将ipv6缩写转化为展开形式
   * fd:6:206 -> 00fd:0006:0206:0000:0000:0000:0000:0000
   * @return java.lang.String
   * @throws
   * @author stream.shen
   * @date 2025/9/9 15:31
   */
  public static String expandIPv6(String shortForm) {
    try {
      if(!shortForm.contains(":")){
        return shortForm;
      }
      // 移除可能存在的空格
      shortForm = shortForm.trim();

      // 处理双冒号的情况
      if (shortForm.contains("::")) {
        String[] parts = shortForm.split("::");
        String beforeDoubleColon = parts[0];
        String afterDoubleColon = parts.length > 1 ? parts[1] : "";

        // 计算需要补充的0段数量
        String[] beforeParts = beforeDoubleColon.isEmpty() ? new String[0] : beforeDoubleColon.split(":");
        String[] afterParts = afterDoubleColon.isEmpty() ? new String[0] : afterDoubleColon.split(":");
        int totalParts = beforeParts.length + afterParts.length;
        int missingParts = 8 - totalParts;

        // 构建完整的地址
        StringBuilder expanded = new StringBuilder();

        // 添加双冒号前的部分
        for (String part : beforeParts) {
          if (expanded.length() > 0) expanded.append(":");
          expanded.append(String.format("%04x", Integer.parseInt(part, 16)));
        }

        // 添加中间缺失的0段
        for (int i = 0; i < missingParts; i++) {
          if (expanded.length() > 0) expanded.append(":");
          expanded.append("0000");
        }

        // 添加双冒号后的部分
        for (String part : afterParts) {
          if (expanded.length() > 0) expanded.append(":");
          expanded.append(String.format("%04x", Integer.parseInt(part, 16)));
        }

        return expanded.toString();
      } else {
        // 处理没有双冒号的情况
        String[] parts = shortForm.split(":");
        StringBuilder expanded = new StringBuilder();

        for (int i = 0; i < parts.length; i++) {
          if (i > 0) expanded.append(":");
          expanded.append(String.format("%04x", Integer.parseInt(parts[i], 16)));
        }

        // 补充缺失的段
        while (expanded.toString().split(":").length < 8) {
          expanded.append(":0000");
        }

        return expanded.toString();
      }
    }catch (Exception e){
      log.warn("将ipv6缩写转化为展开形式异常，直接范围原ip",e);
      return shortForm;
    }
  }

  public static boolean checkPortConnectivity(String host, int port, int timeoutSeconds) {
    if (CharSequenceUtil.isBlank(host) || port <= 0) {
      return false;
    }

    try {
      CompletableFuture<Boolean> future = CompletableFuture.supplyAsync(() -> {
        try (Socket socket = new Socket()) {
          socket.connect(new InetSocketAddress(host, port), timeoutSeconds * 1000);
          return true;
        } catch (Exception e) {
          return false;
        }
      }, ThreadUtil.newExecutor());

      Boolean result = future.get(timeoutSeconds, TimeUnit.SECONDS);
      if (result != null && result) {
        return true;
      } else {
        return false;
      }
    } catch (Exception e) {
      log.warn("网络连通性测试异常",e);
      return false;
    }
  }

  public static void main(String[] args) {
    String ip = "10.23.30.16";
    String expression = "fe80::d494:0dee:672c:01a1-fe80:0000:0000:0000:c98a:690a:d607:d8e9";
    System.out.println("IPV4匹配结果：" + isMatch(ip, expression));
    //ip:10.23.30.16,startIp:fe80::d494:0dee:672c:01a1,endIp:fe80:0000:0000:0000:c98a:690a:d607:d8e9
    String ipv6 = "2403:c980:7004::ac13:ff13";
    String expressionIpv6 = "2403:c980:7004::ac13:ff13";
    System.out.println("IPV6匹配结果：" + isMatch(ipv6, expressionIpv6));
    String domain = "www.baidu.com";
    System.out.println(domainToIp(domain));

    System.out.println(expandIPv6("127.0.0.1"));
    System.out.println(expandIPv6("fd00::6:206"));
    System.out.println(expandIPv6("fd00::6:152"));
    System.out.println(expandIPv6("10.28.96.92"));
    System.out.println(expandIPv6("fd00:fd::6:206"));
    System.out.println(expandIPv6("fd00:fg::6:206"));
    System.out.println(expandIPv6("fd00:0000:0000:0000:0000:0000:0006:0206"));
  }

}
