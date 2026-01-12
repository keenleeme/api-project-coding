package com.dbappsecurity.aas.module.device.intf;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.net.Ipv4Util;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.RuntimeUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.device.intf.NetworkInterface.NetIntfTypeEnum;
import com.dbappsecurity.aas.utils.ShellParamCheckUtil;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author jia.dong
 * @version 1.0.0
 * @ClassName NetworkPortManagerService.java
 * @Description 网口管理服务类
 * @createTime 2020/3/18 13:04:00
 */
@Slf4j
@Service
public class NetworkInterfaceService {

  private final static String IPADDR = "IPADDR=";

  private final static String GATEWAY = "GATEWAY=";

  private final static String NETMASK = "NETMASK=";

  private final static String MTU = "MTU=";

  private final static String PREFIX = "PREFIX=";

  private final static String IPV6_ADDRESS = "IPV6ADDR=";

  private final static String IPV6_PREFIX = "IPV6PREFIX=";

  private final static String IPV6_AUTO_CONF = "IPV6_AUTOCONF=";

  private final static String IPV6_DEFAULT_GW = "IPV6_DEFAULTGW=";

  private final static String NETWORK_CONFIG_PATH = "/etc/sysconfig/network-scripts/";

  /**
   * 检测IPv4的正则
   */
  private static final Pattern IPV4_PATTERN = Pattern.compile(
      "^(25[0-5]|2[0-4]\\d|[01]?\\d\\d?)\\.(25[0-5]|2[0-4]\\d|[01]?\\d\\d?)\\.((25[0-5]|2[0-4]\\d|[01]?\\d\\d?)|\\[(25[0-5]|2[0-4]\\d|[01]?\\d\\d?)\\-(25[0-5]|2[0-4]\\d|[01]?\\d\\d?)\\])\\.((25[0-5]|2[0-4]\\d|[01]?\\d\\d?)|\\[(25[0-5]|2[0-4]\\d|[01]?\\d\\d?)\\-(25[0-5]|2[0-4]\\d|[01]?\\d\\d?)\\])$");

  /**
   * 检测IPv6的正则
   */
  private static final Pattern IPV6_PATTERN = Pattern.compile(
      "^((([0-9A-Fa-f]{1,4}:){7}[0-9A-Fa-f]{1,4})|(([0-9A-Fa-f]{1,4}:){6}:[0-9A-Fa-f]{1,4})|(([0-9A-Fa-f]{1,4}:){5}:([0-9A-Fa-f]{1,4}:)?[0-9A-Fa-f]{1,4})|(([0-9A-Fa-f]{1,4}:){4}:([0-9A-Fa-f]{1,4}:){0,2}[0-9A-Fa-f]{1,4})|(([0-9A-Fa-f]{1,4}:){3}:([0-9A-Fa-f]{1,4}:){0,3}[0-9A-Fa-f]{1,4})|(([0-9A-Fa-f]{1,4}:){2}:([0-9A-Fa-f]{1,4}:){0,4}[0-9A-Fa-f]{1,4})|(([0-9A-Fa-f]{1,4}:){6}((\\b((25[0-5])|(1\\d{2})|(2[0-4]\\d)|(\\d{1,2}))\\b)\\.){3}(\\b((25[0-5])|(1\\d{2})|(2[0-4]\\d)|(\\d{1,2}))\\b))|(([0-9A-Fa-f]{1,4}:){0,5}:((\\b((25[0-5])|(1\\d{2})|(2[0-4]\\d)|(\\d{1,2}))\\b)\\.){3}(\\b((25[0-5])|(1\\d{2})|(2[0-4]\\d)|(\\d{1,2}))\\b))|(::([0-9A-Fa-f]{1,4}:){0,5}((\\b((25[0-5])|(1\\d{2})|(2[0-4]\\d)|(\\d{1,2}))\\b)\\.){3}(\\b((25[0-5])|(1\\d{2})|(2[0-4]\\d)|(\\d{1,2}))\\b))|([0-9A-Fa-f]{1,4}::([0-9A-Fa-f]{1,4}:){0,5}[0-9A-Fa-f]{1,4})|(::([0-9A-Fa-f]{1,4}:){0,6}[0-9A-Fa-f]{1,4})|(([0-9A-Fa-f]{1,4}:){1,7}:)|(::))$");


  /**
   * 子网掩码的正则
   */
  private static final Pattern NETMASK_PATTERN = Pattern.compile(
      "^((128|192)|2(24|4[08]|5[245]))(\\.(0|(128|192)|2((24)|(4[08])|(5[245])))){3}$");

  /**
   * 数字格式的正则
   */
  private static final Pattern NUMBER_PATTERN = Pattern.compile("^[-\\+]?[\\d]*$");


  /**
   * 获取网络信息列表
   *
   * @param queryParams 查询参数
   *
   * @return com.dbappsecurity.utils.entity.Pages<java.util.List < * * * com.dbappsecurity.audit.module.network.port.manager.entry.NetWorkManager>>
   *
   * @author jia.dong
   * @date 2020/3/19 15:46
   */
  public Pages<NetworkInterface> getNetworkInterfaceList(NetworkInterfaceQuery queryParams) {
    Long currentPage = 1L;
    Long pageSize = 10L;

    Pages pages = queryParams.getPages();
    if (pages != null) {
      currentPage = pages.getCurrentPage();
      pageSize = pages.getPageSize();
    }

    int totalCount = 0;
    List<NetworkInterface> netWorkInterfaceList = new ArrayList<>();

    List<NetworkInterface> resultList = getNetworkInterfaces(queryParams).stream()
        .filter(el -> this.filterWithCondition(el, queryParams)).collect(Collectors.toList());
    if (CollUtil.isNotEmpty(resultList)) {
      totalCount = resultList.size();

      // 计算分页信息
      long realPageCount = (totalCount + pageSize - 1) / pageSize;
      currentPage = Math.min(currentPage, realPageCount);
      long start = (currentPage - 1) * pageSize;

      for (; netWorkInterfaceList.size() < pageSize && start < totalCount; start++) {
        netWorkInterfaceList.add(resultList.get((int) start));
      }
    }

    return new Pages<NetworkInterface>().setCurrentPage(currentPage).setPageSize(pageSize)
        .setTotalCount((long) totalCount).setData(netWorkInterfaceList);
  }

  /**
   * 网络管理-启禁用接口
   *
   * @param networkInterfaceBatchEdit 网口管理-启禁用实体类
   *
   * @return com.dbappsecurity.audit.module.network.port.manager.entry.NetworkManagerEnable
   *
   * @author jia.dong
   * @date 2020/3/23 9:31
   */
  public ArrayList<NetworkInterface> updateNetworkInterfaceBatch(NetworkInterfaceBatchEdit networkInterfaceBatchEdit) {
    List<String> validNetworkNameList = new ArrayList<>();
    String netConfigFullPath;
    String cmd;
    Boolean enable = networkInterfaceBatchEdit.getNetIntfEnable();
    String netName = networkInterfaceBatchEdit.getNetIntfName();
    ShellParamCheckUtil.checkParam(netName, "网口名称");
    for (String s : CharSequenceUtil.split(netName, StringPool.COMMA, -1, true, true)) {
      netConfigFullPath = NETWORK_CONFIG_PATH + "ifcfg-" + s;
      File netConfigFile = new File(netConfigFullPath);
      if (!netConfigFile.exists()) {
        log.info("网卡{}配置文件不存在，忽略该网卡", s);
        continue;
      }
      cmd = "ifconfig " + s;
      try {
        if (!enable) {
          cmd = cmd + " down";
          // 禁用的时候，把开机自启动标志改为no
          replaceInfo("ONBOOT=yes", "ONBOOT=no", s);
        } else {
          cmd = cmd + " up";
          // 启动的时候，把开机自启动标志改为yes
          replaceInfo("ONBOOT=no", "ONBOOT=yes", s);
        }
      } catch (Exception e) {
        // 失败继续执行下面的命令
        log.warn("修改开机自启动标志失败");
      }
      execCommand(cmd);

      validNetworkNameList.add(s);
    }

    return this.getNetworkInterfaces(new NetworkInterfaceQuery().setNetIntfNameList(validNetworkNameList));
  }

  /**
   * 更新指定网口的信息
   *
   * @param netWorkInterface 网络信息-实体类
   *
   * @return NetworkInterface
   *
   * @author jia.dong
   * @date 2020/3/19 15:47
   */
  public NetworkInterface updateNetworkInterface(NetworkInterface netWorkInterface) {
    String netName = netWorkInterface.getNetIntfName();
    if (StrUtil.isEmpty(netName)) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.INTERFACE_INPUT_PARAMETER_EXCEPTION, "网卡名称不能为空");
    }

    ShellParamCheckUtil.checkParam(netName, "网口名称");

    // 网卡配置文件全路径
    String netConfigFullPath = NETWORK_CONFIG_PATH + "ifcfg-" + netName;
    File netConfigFile = new File(netConfigFullPath);
    if (!netConfigFile.exists()) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.INTERFACE_INPUT_PARAMETER_EXCEPTION,
          "网卡" + netName + "配置文件不存在");
    }

    File file = new File(NETWORK_CONFIG_PATH);

    String netAliasName = getNetAliasName(netName);

    //修改IP（管理口的ip地址不能为空）
    String ip = netWorkInterface.getNetIpv4();
    if (StrUtil.isEmpty(ip) && "admin".equals(netAliasName)) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.INTERFACE_INPUT_PARAMETER_EXCEPTION, "管理口的IP不能为空");
    }
    setNetIp(file, netName, ip);

    // 修改子网掩码
    setNetMask(file, netName, netWorkInterface.getNetMask());

    // 修改网关(仅管理口)
    if (StrUtil.isNotEmpty(netAliasName) && "admin".equals(netAliasName)) {
      setGateway(file, netName, netWorkInterface.getNetIpv4Gateway());
    }

    // 修改MTU
    setMtu(file, netName, netWorkInterface.getNetIntfMTU());

    Boolean ipv6AutoConf = netWorkInterface.getNetIpv6AutoConf();
    if (ipv6AutoConf != null) {
      if (ipv6AutoConf) {
        // 设置IPv6自动配置为“自动获取”
        setIpv6AutoConf(file, netName, "yes");
        // 将IPv6地址行置空
        String ipv6Address = getInfo(netName, IPV6_ADDRESS);
        replaceInfo(IPV6_ADDRESS + ipv6Address, IPV6_ADDRESS, netName);
        // 将IPv6网关行置空
        String ipv6Gateway = getInfo(netName, IPV6_DEFAULT_GW);
        replaceInfo(IPV6_DEFAULT_GW + ipv6Gateway, IPV6_DEFAULT_GW, netName);
        // 将IPv6前缀行置空
        String ipv6Prefix = getInfo(netName, IPV6_PREFIX);
        replaceInfo(IPV6_PREFIX + ipv6Prefix, IPV6_PREFIX, netName);
      } else {
        // 设置IPv6自动配置为“手动配置”
        setIpv6AutoConf(file, netName, "no");
        // 设置IPv6地址
        setIpv6Address(file, netName, netWorkInterface.getNetIpv6());
        // 设置IPv6网关
        setIpv6Gateway(file, netName, netWorkInterface.getNetIpv6Gateway());
        // 设置IPv6前缀
        String ipv6Prefix = netWorkInterface.getNetIpv6Prefix();
        if (StrUtil.isNotEmpty(ipv6Prefix)) {
          // 校验IPv6前缀
          ShellParamCheckUtil.checkParam(ipv6Prefix, "IPv6前缀");
          setIpv6Prefix(file, netName, ipv6Prefix);
        } else {
          setIpv6Prefix(file, netName, ipv6Prefix);
        }
      }
    }

    restartNetWork(netName);
    return netWorkInterface;
  }

  /**
   * 根据查询条件进行数据过滤
   *
   * @return java.lang.Boolean
   *
   * @author stream.shen
   * @date 2022/6/7 17:09
   */
  private Boolean filterWithCondition(NetworkInterface networkInterface, NetworkInterfaceQuery query) {
    if (ObjectUtil.isNull(query)) {
      return true;
    }
    if (ObjectUtil.isNull(networkInterface)) {
      return false;
    }
    if (ObjectUtil.isNotNull(query.getNetIntfAlias())) {
      if (!CharSequenceUtil.equals(networkInterface.getNetIntfAlias(), query.getNetIntfAlias().getValue())) {
        return false;
      }
    }
    if (CharSequenceUtil.isNotBlank(query.getNetIntfName())) {
      if (!CharSequenceUtil.contains(networkInterface.getNetIntfName(), query.getNetIntfName())) {
        return false;
      }
    }
    if (ObjectUtil.isNotNull(query.getNetIntfEnable())) {
      if (!query.getNetIntfEnable().equals(networkInterface.getNetIntfEnable())) {
        return false;
      }
    }
    if (CharSequenceUtil.isNotBlank(query.getNetIntfType())) {
      if (!CharSequenceUtil.equals(networkInterface.getNetIntfType().getValue(), query.getNetIntfType())) {
        return false;
      }
    }
    if (ObjectUtil.isNotNull(query.getNetLinkUp())) {
      if (!ObjectUtil.equal(networkInterface.getNetLinkUp(), query.getNetLinkUp())) {
        return false;
      }
    }

    return true;
  }

  /**
   * 根据网口名称获取指定类型的信息
   *
   * @param netName 网口名称
   * @param type    类型
   *
   * @return java.lang.String
   *
   * @author jia.dong
   * @date 2020/3/18 19:08
   */
  private String getInfo(String netName, String type) {
    String cmd = "grep " + type + " " + NETWORK_CONFIG_PATH + "ifcfg-" + netName;
    try {
      String result = execCommand(cmd);
      if (StrUtil.isEmpty(result)) {
        return "";
      }
      return StrUtil.subAfter(result, type, true);
    } catch (Exception e) {
      log.warn("获取[{}]失败, ", type, e);
    }
    return "";
  }

  /**
   * 根据网口名称获取MTU
   *
   * @param netName 网口名称
   *
   * @return int MTU大小
   *
   * @author jia.dong
   * @date 2020/3/19 8:47
   */
  private String getMtu(String netName) {
    String cmd = "ifconfig " + netName + "|grep mtu";
    try {
      String result = execCommand(cmd);
      String mtu = StrUtil.subAfter(result, "mtu", true);
      return mtu.trim();
    } catch (Exception e) {
      log.warn("获取MTU失败, ", e);
    }
    return "";
  }

  /**
   * 根据网口名称获取网口别名
   *
   *
   * @param netName 网口名称
   *
   * @return java.lang.String
   *
   * @author jia.dong
   * @date 2020/3/19 10:17
   */
  protected String getNetAliasName(String netName) {
    File file = new File("/aas/config/common/net_device");
    if (!file.exists()) {
      return "";
    }

    try (FileInputStream fileInputStream = new FileInputStream(
        file); InputStreamReader inputStreamReader = new InputStreamReader(
        fileInputStream); BufferedReader bufferedReader = new BufferedReader(inputStreamReader)) {
      String line = null;
      Map<String, String> map = new HashMap<>();
      while ((line = bufferedReader.readLine()) != null) {
        List<String> stringList = CharSequenceUtil.split(line, ": ", 0, true, true);
        if(CollectionUtil.size(stringList)==2){
          map.put(stringList.get(1),stringList.get(0));
        }
      }
      String aliasName = map.get(netName);
      if(CharSequenceUtil.isNotBlank(aliasName)){
        return CharSequenceUtil.removePrefix(CharSequenceUtil.removeSuffix(aliasName,"_nic"),"biz_");
      }else {
        return "";
      }
    } catch (IOException e) {
      log.warn("读取/aas/config/common/net_device文件失败, ", e);
      return "";
    }
  }

  /**
   * 根据网口名称获取子网掩码
   *
   * @param netName 网口名称
   *
   * @return java.lang.String
   *
   * @author jia.dong
   * @date 2020/3/30 18:53
   */
  private String getNetmask(String netName) {
    String cmd = "ifconfig " + netName + "|grep netmask";
    try {
      String result = execCommand(cmd);
      if (StrUtil.isEmpty(result)) {
        return "";
      }
      return StrUtil.subBetween(result, "netmask ", " ");
    } catch (Exception e) {
      log.warn("获取子网掩码失败, ", e);
    }
    return "";
  }

  /**
   * 根据网口名称获取网口速度
   *
   * @param netName 网口名称
   *
   * @return java.lang.String
   *
   * @author jia.dong
   * @date 2020/5/18 19:40
   */
  private String getNetSpeed(String netName) {
    String cmd = "ethtool " + netName;
    try {
      String result = execCommand(cmd);
      if (StrUtil.isEmpty(result)) {
        return "";
      }
      result = StrUtil.subBetween(result, "Supported link modes:", "Supported pause frame use");
      if (result.contains("10000base")) {
        return "10Gbit/s";
      } else if (result.contains("1000base")) {
        return "1Gbit/s";
      } else if (result.contains("100base")) {
        return "100Mbit/s";
      } else if (result.contains("10base")) {
        return "10Mbit/s";
      }
    } catch (Exception ignored) {
    }
    return "";
  }

  private String AnalyzeLineArray(String netInfo, NetworkInterface netWorkInterface) {
    if (StrUtil.isEmpty(netInfo)) {
      return null;
    }
    //分段网卡时截取了"network",这里还原
    netInfo = "network" + netInfo;
    String[] lineArray = netInfo.split(" {7}");
    String netName = null;
    for (String line : lineArray) {
      if (StrUtil.isEmpty(line)) {
        continue;
      }
      // 网口名称
      if (line.contains("logical name")) {
        netName = StrUtil.subAfter(line, "logical name: ", true);
        netName = netName.trim();
        netWorkInterface.setNetIntfName(netName);
      }
      // 是否启用（1-是，0-否）
      if (line.contains("network")) {
        if (line.contains("DISABLED")) {
          netWorkInterface.setNetIntfEnable(false);
        } else {
          netWorkInterface.setNetIntfEnable(true);
        }
      }
      // MAC地址
      if (line.contains("serial")) {
        String mac = StrUtil.subAfter(line, "serial:", true);
        if (StrUtil.isNotEmpty(mac)) {
          netWorkInterface.setNetIntfMac(mac.trim());
        }
      }
      // 网卡速度
      if (line.contains("capacity")) {
        String netSpeed = StrUtil.subAfter(line, "capacity: ", true);
        netWorkInterface.setNetIntfSpeed(netSpeed);
      }
      // 网口类型（1-光口、2-电口）
      if (line.contains("capabilities")) {
        if (line.contains("fibre")) {
          netWorkInterface.setNetIntfType(NetIntfTypeEnum.FIBER);
        } else {
          netWorkInterface.setNetIntfType(NetIntfTypeEnum.CABLE);
        }
      }
      if (line.contains("configuration")) {
        // IP
        String ip = StrUtil.subBetween(line, "ip=", " ");
        if (StrUtil.isEmpty(ip)) {
          ip = getInfo(netName, IPADDR);
        }
        netWorkInterface.setNetIpv4(ip);
        // 链路是否正常（1-是，0-否）
        String linkedNormal = StrUtil.subBetween(line, "link=", " ");
        if (StrUtil.isNotEmpty(linkedNormal)) {
          if (linkedNormal.equals("yes")) {
            netWorkInterface.setNetLinkUp(true);
          } else {
            netWorkInterface.setNetLinkUp(false);
          }
        }
      }
    }
    // if (netWorkInterface.getNetIntfEnable() == null) {
    //   //并非所有情况下都能识别出是否启用，如果未启用，则这里强制把状态设为启用。
    //   // 目前已知virtio架构下的虚拟网卡无法识别启用状态（禅道bug 3443）
    //   netWorkInterface.setNetIntfEnable(true);
    // }
    return netName;
  }

  private void setIpv6Info(NetworkInterface netWorkInterface) {
    String netName = netWorkInterface.getNetIntfName();
    String ipv6AutoConf = getInfo(netName, IPV6_AUTO_CONF);
    if (ipv6AutoConf.contains("yes")) {
      netWorkInterface.setNetIpv6AutoConf(true);
    } else {
      netWorkInterface.setNetIpv6AutoConf(false);
    }

    String result;
    String cmd = "ifconfig " + netName + " | grep inet6 | grep global";
    try {
      result = RuntimeUtil.execForStr(StandardCharsets.UTF_8, "sh", "-c", cmd);
      // 返回结果为空时获取默认的
      if (StrUtil.isEmpty(result)) {
        cmd = "ifconfig " + netName + " | grep inet6 | grep link";
        result = RuntimeUtil.execForStr("sh", "-c", cmd);
      }
    } catch (Exception e) {
      result = "";
    }

    // 设置IPv6地址
    String ipv6Address = StrUtil.subBetween(result, "inet6 ", " ");
    if (StrUtil.isEmpty(ipv6Address)) {
      ipv6Address = getInfo(netName, IPV6_ADDRESS);
      ipv6Address = ipv6Address.replaceAll("\"", "");
    }
    netWorkInterface.setNetIpv6(ipv6Address);

    // 设置IPv6前缀
    String ipv6Prefix = getInfo(netName, IPV6_PREFIX);
    ipv6Prefix = ipv6Prefix.replaceAll("\"", "");
    netWorkInterface.setNetIpv6Prefix(ipv6Prefix);

    // 设置IPv6网关
    try {
      cmd = "ip -6 route show dev " + netName;
      result = execCommand(cmd);
    } catch (Exception ignored) {
    }
    String ipv6Gateway = StrUtil.subBetween(result, "default via ", " ");
    if (StrUtil.isEmpty(ipv6Gateway)) {
      ipv6Gateway = getInfo(netName, IPV6_DEFAULT_GW);
      ipv6Gateway = ipv6Gateway.replaceAll("\"", "");
    }
    netWorkInterface.setNetIpv6Gateway(ipv6Gateway);
  }

  /**
   * 根据网口名称获取网关
   *
   * @param netName 网口名称
   *
   * @return java.lang.String
   *
   * @author jia.dong
   * @date 2020/5/18 16:28
   */
  private String getGateway(String netName) {
    String result;
    try {
      String cmd = "ip route show dev " + netName;
      result = execCommand(cmd);
      if (StrUtil.isEmpty(result)) {
        return "";
      }
      return StrUtil.subBetween(result, "default via ", " ");
    } catch (Exception ignored) {
    }
    return "";
  }

  /**
   * 获取网络管理列表
   *
   * @return java.util.List<com.dbappsecurity.audit.module.network.port.manager.entry.NetWorkManager>
   *
   * @author jia.dong
   * @date 2020/3/19 15:46
   */
  public ArrayList<NetworkInterface> getNetworkInterfaces(NetworkInterfaceQuery queryParams) {
    ArrayList<NetworkInterface> networkInterfaceList = new ArrayList<>();
    String cmd = "lshw -C network";
    try {
      String result = execCommand(cmd);
      if (StrUtil.isNotEmpty(result)) {
        String[] netInfoArray = result.split("\\*-network");
        for (String netInfo : netInfoArray) {
          NetworkInterface netWorkInterface = new NetworkInterface();
          String netName = AnalyzeLineArray(netInfo, netWorkInterface);
          // 过滤掉网口名称为空的
          if (StrUtil.isEmpty(netName)) {
            continue;
          }
          //过滤掉网口名称以lo、br为前缀的网口
          if(CharSequenceUtil.startWithAny(netName,"lo","br")){
            continue;
          }
          // 限制网口名称范围
          if (CollectionUtil.isNotEmpty(queryParams.getNetIntfNameList())) {
            if (!CollectionUtil.contains(queryParams.getNetIntfNameList(), netName)) {
              continue;
            }
          }
          String netAliasName = getNetAliasName(netName);
          // 网口别名
          netWorkInterface.setNetIntfAlias(netAliasName);
          // MTU
          String mtu = getMtu(netName);
          if (StrUtil.isEmpty(mtu)) {
            mtu = getInfo(netName, MTU);
            mtu = mtu.replaceAll("\"", "");
          }
          netWorkInterface.setNetIntfMTU(mtu);
          // 子网掩码
          String netMask = getNetmask(netName);
          if (StrUtil.isEmpty(netMask)) {
            netMask = getInfo(netName, NETMASK);
            netMask = netMask.replaceAll("\"", "");
          }
          netWorkInterface.setNetMask(netMask);
          // 网关
          String gateway = getGateway(netName);
          if (StrUtil.isEmpty(gateway)) {
            gateway = getInfo(netName, GATEWAY);
          }
          gateway = gateway.replaceAll("\"", "");
          netWorkInterface.setNetIpv4Gateway(gateway);
          // 网卡速度为空时，使用 “ethtool + 网口名称”方式获取
          String netSpeed = netWorkInterface.getNetIntfSpeed();
          if (StrUtil.isEmpty(netSpeed)) {
            netSpeed = getNetSpeed(netName);
            netWorkInterface.setNetIntfSpeed(netSpeed);
          }
          // 设置IPv6相关信息
          setIpv6Info(netWorkInterface);
          networkInterfaceList.add(netWorkInterface);
        }
      }
    } catch (Exception e) {
      log.warn("获取网络管理信息失败, ", e);
    }
    return networkInterfaceList;
  }

  /***
   * 获取所有网卡名称
   *
   * @return java.util.List<java.lang.String>
   * @author qiang.chen
   * @date 2021/5/24 21:14
   */
  public List<String> getNetNameList() {
    String cmd = "lshw -C network";
    String result = execCommand(cmd);
    List<String> netNames = new ArrayList<>();
    if (StrUtil.isNotEmpty(result)) {
      String[] netInfoArray = result.split("\\*-network");
      for (String netInfo : netInfoArray) {
        NetworkInterface netWorkInterface = new NetworkInterface();
        String netName = AnalyzeLineArray(netInfo, netWorkInterface);
        netNames.add(netName);
      }
    }
    return netNames;
  }

  /***
   * 获取所有网卡名称（ifconfig）
   *
   * @return java.util.List<java.lang.String>
   * @author qiang.chen
   * @date 2021/7/9 17:18
   */
  public List<String> getNetNames() {
    String cmd = "ifconfig -a";
    String result = execCommand(cmd);
    List<String> netNames = new ArrayList<>();
    if (StrUtil.isNotEmpty(result)) {
      String[] netInfoArray = result.split("\n");
      for (String line : netInfoArray) {
        if (line.contains(": flags")) {
          String netName = line.split(": flags")[0].trim();
          if (!"lo".equals(netName)) {
            netNames.add(netName);
          }
        }
      }
    }
    return netNames;
  }

  /**
   * 替换指定网口的文件内容
   *
   * @param srcStr  被替换的字符串
   * @param destStr 要替换的字符串
   * @param netName 网口名称
   *
   * @author jia.dong
   * @date 2020/3/19 15:44
   */
  private void replaceInfo(String srcStr, String destStr, String netName) {
    File file = new File(NETWORK_CONFIG_PATH);
    if (srcStr.contains("\"")) {
      srcStr = srcStr.replaceAll("\"", "\\\\\"");
    }
    // 替换文件内容
    String cmd = "sed -i s/" + srcStr + "/" + destStr + "/g ifcfg-" + netName;
    Process process = RuntimeUtil.exec(null, file, "sh", "-c", cmd);
    RuntimeUtil.getResult(process, StandardCharsets.UTF_8);
  }

  /**
   * 判断网口文件中是否存在查找的字符串
   *
   * @param netName 网口名称
   * @param findStr 查找的字符串
   *
   * @return boolean
   *
   * @author jia.dong
   * @date 2020/3/24 13:18
   */
  private boolean fileExistFindStr(String netName, String findStr) {
    String cmd = "grep " + findStr + " " + NETWORK_CONFIG_PATH + "ifcfg-" + netName;
    try {
      String result = execCommand(cmd);
      if (StrUtil.isNotEmpty(result)) {
        return result.contains(findStr);
      }
    } catch (Exception ignored) {
    }
    return false;
  }

  /**
   * 根据网口名称设置IP信息
   *
   * @param file     执行命令行的路径
   * @param netName  网口名称
   * @param newNetIp IP信息
   *
   * @author jia.dong
   * @date 2020/3/24 13:17
   */
  private void setNetIp(File file, String netName, String newNetIp) {
    if (StrUtil.isNotEmpty(newNetIp)) {
      Matcher ipv4Matcher = IPV4_PATTERN.matcher(newNetIp);
      if (!ipv4Matcher.find()) {
        log.warn("网络管理: IPv4地址[{}]非法", newNetIp);
        throw ServiceExceptionUtil.buildException(ExceptionEnum.INTERFACE_INPUT_PARAMETER_EXCEPTION,
            "IPv4地址" + newNetIp + "非法");
      }
    } else {
      newNetIp = "";
    }

    if (fileExistFindStr(netName, IPADDR)) {
      String ip = getInfo(netName, IPADDR);
      replaceInfo(IPADDR + ip, IPADDR + newNetIp, netName);
    } else {
      String appendCmd = "echo " + IPADDR + newNetIp + " >> ifcfg-" + netName;
      Process process = RuntimeUtil.exec(null, file, "sh", "-c", appendCmd);
      RuntimeUtil.getResult(process, StandardCharsets.UTF_8);
    }
  }

  /**
   * 根据网口名称删除网口文件中的指定行
   *
   * @param netName 网口名称
   *
   * @author jia.dong
   * @date 2020/4/1 10:28
   */
  private void deleteSpecifiedLine(String netName) {
    String cmd = "sed -i '/^PREFIX/d' " + NETWORK_CONFIG_PATH + "ifcfg-" + netName;
    execCommand(cmd);
  }

  /**
   * 根据网口名称设置子网掩码
   *
   * @param file       执行命令行的路径
   * @param netName    网口名称
   * @param newNetMask 子网掩码
   *
   * @author jia.dong
   * @date 2020/3/24 13:17
   */
  private void setNetMask(File file, String netName, String newNetMask) {
    if (StrUtil.isNotEmpty(newNetMask)) {
      if (!Ipv4Util.isMaskValid(newNetMask)) {
        log.warn("网络管理: 子网掩码非法");
        throw ServiceExceptionUtil.buildException(ExceptionEnum.INTERFACE_INPUT_PARAMETER_EXCEPTION,
            "子网掩码" + newNetMask + "非法");
      }
    } else {
      newNetMask = "";
    }

    // 删除网口文件中带"PREFIX="行
    if (fileExistFindStr(netName, PREFIX)) {
      deleteSpecifiedLine(netName);
    }

    if (fileExistFindStr(netName, NETMASK)) {
      String netMask = getInfo(netName, NETMASK);
      replaceInfo(NETMASK + netMask, NETMASK + newNetMask, netName);
    } else {
      String appendCmd = "echo " + NETMASK + newNetMask + " >> ifcfg-" + netName;
      Process process = RuntimeUtil.exec(null, file, "sh", "-c", appendCmd);
      RuntimeUtil.getResult(process, StandardCharsets.UTF_8);
    }
  }

  /**
   * 根据网口名称设置网关信息
   *
   * @param file       执行命令行的路径
   * @param netName    网口名称
   * @param newGateway 网关信息
   *
   * @author jia.dong
   * @date 2020/3/24 11:37
   */
  private void setGateway(File file, String netName, String newGateway) {
    if (StrUtil.isNotEmpty(newGateway)) {
      Matcher ipv4Matcher = IPV4_PATTERN.matcher(newGateway);
      if (!ipv4Matcher.find()) {
        log.warn("网络管理: 网关[{}]非法", newGateway);
        throw ServiceExceptionUtil.buildException(ExceptionEnum.INTERFACE_INPUT_PARAMETER_EXCEPTION,
            "网关" + newGateway + "非法");
      }
    } else {
      newGateway = "";
    }

    if (fileExistFindStr(netName, GATEWAY)) {
      String gateway = getInfo(netName, GATEWAY);
      replaceInfo(GATEWAY + gateway, GATEWAY + newGateway, netName);
    } else {
      String appendCmd = "echo " + GATEWAY + newGateway + " >> ifcfg-" + netName;
      Process process = RuntimeUtil.exec(null, file, "sh", "-c", appendCmd);
      RuntimeUtil.getResult(process, StandardCharsets.UTF_8);
    }
  }

  /**
   * 根据网口名称修改MTU
   *
   * @param file      执行命令行的路径
   * @param netName   网口名称
   * @param newMtuStr MTU
   *
   * @author jia.dong
   * @date 2020/3/19 15:44
   */
  private void setMtu(File file, String netName, String newMtuStr) {
    if (StrUtil.isNotEmpty(newMtuStr)) {
      Matcher numMatcher = NUMBER_PATTERN.matcher(newMtuStr);
      if (!numMatcher.find()) {
        log.warn("字符串转换数字失败", newMtuStr);
        throw ServiceExceptionUtil.buildException(ExceptionEnum.INTERFACE_INPUT_PARAMETER_EXCEPTION,
            "MTU" + newMtuStr + "非法");
      }
      Integer number = Integer.valueOf(newMtuStr);
      if (number > 9000) {
        throw ServiceExceptionUtil.buildException(ExceptionEnum.INTERFACE_INPUT_PARAMETER_EXCEPTION,
            "MTU" + number + "非法，应不大于9000");
      }
    } else {
      newMtuStr = "";
    }

    // 步骤1：先用 echo "newMtu" > /sys/class/net/netName/mtu 的方式设置一遍，校验参数是否合法
    String cmd = "echo " + newMtuStr + " > /sys/class/net/" + netName + "/mtu";
    Process process = RuntimeUtil.exec(null, file, "sh", "-c", cmd);
    RuntimeUtil.getResult(process, StandardCharsets.UTF_8);
    // 步骤2往网卡配置文件中写入MTU信息，存在则替换，不存在追加一行MTU=newMtu
    if (fileExistFindStr(netName, MTU)) {
      String mtu = getInfo(netName, MTU);
      replaceInfo(MTU + mtu, MTU + newMtuStr, netName);
    } else {
      cmd = "echo " + MTU + newMtuStr + " >> ifcfg-" + netName;
      RuntimeUtil.getResult(RuntimeUtil.exec(null, file, "sh", "-c", cmd), StandardCharsets.UTF_8);
    }
  }

  /**
   * 重启指定网口
   *
   * @author jia.dong
   * @date 2020/3/24 11:37
   */
  private void restartNetWork(String netName) {
    if (isNetwork()) {
      // network 重启网口
      boolean restartSuccess = isNetworkRestartSuccess();
      if (!restartSuccess) {
        // 如果通过 network 重启网口失败，则通过 NetworkManager 操作网口
        log.info("通过 network 重启网口失败，则通过 NetworkManager 操作网口");
        restartNetworkManager(netName);
      }
    } else {
      restartNetworkManager(netName);
    }
  }

  private void restartNetworkManager(String netName) {
    //执行nmcli connection up时，连接名不一定等于设备名，这里走一遍nmcli connection show查找一下设备名对应的连接名。bug 109207
    String connectionName = getNetworkManagerConnectionNameByDevice(netName);
    if (CharSequenceUtil.isBlank(connectionName)) {
      log.warn("网卡设备名{}未解析出对应的连接名，使用原始设备名作为连接名执行命令", netName);
      //也可能解析过程有bug，这里保险起见直接取设备名。命令注入的问题在上一步查找网卡配置文件时已天然过滤
      connectionName = netName;
    }
    String cmd = "nmcli connection reload && nmcli connection up '" + connectionName + "'";
    if (!isNetworkForDasOs()) {
      cmd = "systemctl restart NetworkManager && " + cmd;
    }
    log.info("执行重启网络服务命令：{}", cmd);
    execCommand(cmd);
  }


  /**
   * 根据设备名查找nmcli中的连接名，用于下一步重启连接。不走awk是因为尝试写出来的awk语句较长，难以debug，且万一此方法被复用到其他功能，可能有命令注入的风险。 查找时，取此设备的第一个非空连接名
   *
   * @param deviceName 要查找的设备名
   *
   * @return java.lang.String 查找到的连接名，可能为空
   *
   * @author spike.wang
   * @date 2024/5/20 15:13
   */
  private static String getNetworkManagerConnectionNameByDevice(String deviceName) {
    //输出格式：
    // DEVICE:dasv-network
    // NAME:dasv:network
    // DEVICE:docker0
    // NAME:docker0
    // DEVICE:ens192
    // NAME:ens192
    // DEVICE:
    // NAME:ens192
    //不指定-m tabular是因为怕设备名或连接名出现冒号和反斜杠，还要关心转义的解析问题麻烦
    //-c no是因为怕颜色控制字符干扰解析，-t是因为不想处理那么多空白字符和表头，
    //-f选择列是因为只需要这两列，列中DEVICE开头是因为想把设备名作为多个连接分割的标志，可以快速判断此连接是不是想要的
    String nmcliOutput = RuntimeUtil.execForStr(StandardCharsets.UTF_8, "nmcli", "-c", "no", "-m", "multiline", "-t",
        "-f", "DEVICE,NAME", "connection", "show");

    //查找结果：要查找的设备的连接名
    String connectionName = null;
    //查找过程变量：当前遍历到的设备名，是否为要查找的设备
    boolean deviceNameMatches = false;
    //遍历nmcli的命令输出结果行，逐行解析
    for (String nmcliLine : nmcliOutput.split("\n")) {
      nmcliLine = nmcliLine.strip();
      if (nmcliLine.startsWith("DEVICE:")) {
        //碰到DEVICE行，说明此行是输出设备名，判断当前遍历到的设备名是否为要查找的设备
        String thisConnectionDevice = CharSequenceUtil.subAfter(nmcliLine, "DEVICE:", false);
        deviceNameMatches = deviceName.equals(thisConnectionDevice);
      } else if (deviceNameMatches && nmcliLine.startsWith("NAME:")) {
        //如果当前遍历到的设备也是要查找的设备，且碰到NAME行，说明此行是连接名，取此行连接名，作为要查找的连接名
        connectionName = CharSequenceUtil.subAfter(nmcliLine, "NAME:", false);
        if (CharSequenceUtil.isNotBlank(connectionName)) {
          //如果要查找的连接名已找到，且非空，则认为查找结束，结束循环。如果为空，则说明此连接并非要查找的连接，继续遍历
          break;
        }
      }
    }

    return connectionName;
  }

  /**
   * 服务器是否开启 network service
   * @return  boolean
   */
  private boolean isNetwork() {
    try {
      // 执行系统命令
      Process process = RuntimeUtil.exec("sh", "-c", "service network status");
      // 等待命令执行完成
      int exitCode = process.waitFor();
      log.info("当前服务器是否开启 network service status:{}",exitCode);
      return exitCode == 0;
    } catch (Exception e) {
      e.printStackTrace();
      return false;
    }
  }

  private boolean isNetworkRestartSuccess() {
    // 执行系统命令
    Process process = RuntimeUtil.exec("sh", "-c", "service network restart");
    // 等待命令执行完成
    try {
      int exitCode = process.waitFor();
      log.info("当前服务器重启结果： network service restart:{}", exitCode);
      return exitCode == 0;
    } catch (InterruptedException e) {
      return false;
    }
  }

  /**
   * DAS-OS服务器是否开启 NetworkManager
   *
   * @return boolean
   * @author zhen.li
   * @date 2023/12/8 14:37
  */
  private boolean isNetworkForDasOs() {
    try {
      // 执行系统命令
      Process process = RuntimeUtil.exec("sh", "-c", "systemctl status NetworkManager");
      // 等待命令执行完成
      int exitCode = process.waitFor();
      log.info("当前DAS-OS服务器是否开启 systemctl status NetworkManager:{}",exitCode);
      return exitCode == 0;
    } catch (Exception e) {
      e.printStackTrace();
      return false;
    }
  }

  /**
   * 设置IPv6自动配置
   *
   * @param file            执行命令行的路径
   * @param netName         网口名称
   * @param newIpv6AutoConf IPv6自动配置
   *
   * @author jia.dong
   * @date 2020/4/11 11:05
   */
  private void setIpv6AutoConf(File file, String netName, String newIpv6AutoConf) {
    if (fileExistFindStr(netName, IPV6_AUTO_CONF)) {
      String ipv6AutoConf = getInfo(netName, IPV6_AUTO_CONF);
      replaceInfo(IPV6_AUTO_CONF + ipv6AutoConf, IPV6_AUTO_CONF + newIpv6AutoConf, netName);
    } else {
      String cmd = "echo " + IPV6_AUTO_CONF + newIpv6AutoConf + " >> ifcfg-" + netName;
      RuntimeUtil.getResult(RuntimeUtil.exec(null, file, "sh", "-c", cmd), StandardCharsets.UTF_8);
    }
  }

  /**
   * 设置IPv6前缀
   *
   * @param file          执行命令行的路径
   * @param netName       网口名称
   * @param newIpv6Prefix IPv6前缀
   *
   * @author jia.dong
   * @date 2020/4/11 11:05
   */
  private void setIpv6Prefix(File file, String netName, String newIpv6Prefix) {
    if (fileExistFindStr(netName, IPV6_PREFIX)) {
      String ipv6Prefix = getInfo(netName, IPV6_PREFIX);
      replaceInfo(IPV6_PREFIX + ipv6Prefix, IPV6_PREFIX + newIpv6Prefix, netName);
    } else {
      String cmd = "echo " + IPV6_PREFIX + newIpv6Prefix + " >> ifcfg-" + netName;
      RuntimeUtil.getResult(RuntimeUtil.exec(null, file, "sh", "-c", cmd));
    }
  }

  /**
   * 设置IPv6地址
   *
   * @param file           执行命令行的路径
   * @param netName        网口名称
   * @param newIpv6Address IPv6地址
   *
   * @author jia.dong
   * @date 2020/4/11 11:05
   */
  private void setIpv6Address(File file, String netName, String newIpv6Address) {
    if (StrUtil.isNotEmpty(newIpv6Address)) {
      Matcher ipv6Matcher = IPV6_PATTERN.matcher(newIpv6Address);
      if (!ipv6Matcher.find()) {
        log.warn("网络管理: IPv6地址[{}]非法", newIpv6Address);
        throw ServiceExceptionUtil.buildException(ExceptionEnum.INTERFACE_INPUT_PARAMETER_EXCEPTION,
            "IPv6地址" + newIpv6Address + "非法");
      }
    } else {
      newIpv6Address = "";
    }

    if (fileExistFindStr(netName, IPV6_ADDRESS)) {
      String ipv6Address = getInfo(netName, IPV6_ADDRESS);
      replaceInfo(IPV6_ADDRESS + ipv6Address, IPV6_ADDRESS + newIpv6Address, netName);
    } else {
      String cmd = "echo " + IPV6_ADDRESS + newIpv6Address + " >> ifcfg-" + netName;
      RuntimeUtil.getResult(RuntimeUtil.exec(null, file, "sh", "-c", cmd));
    }
  }

  /**
   * 设置IPv6网关
   *
   * @param file           执行命令行的路径
   * @param netName        网口名称
   * @param newIpv6Gateway IPv6网关
   *
   * @author jia.dong
   * @date 2020/4/11 11:05
   */
  private void setIpv6Gateway(File file, String netName, String newIpv6Gateway) {
    if (StrUtil.isNotEmpty(newIpv6Gateway)) {
      Matcher ipv6Matcher = IPV6_PATTERN.matcher(newIpv6Gateway);
      if (!ipv6Matcher.find()) {
        log.warn("网络管理: IPv6网关[{}]非法", newIpv6Gateway);
        throw ServiceExceptionUtil.buildException(ExceptionEnum.INTERFACE_INPUT_PARAMETER_EXCEPTION,
            "IPv6网关" + newIpv6Gateway + "非法");
      }
    } else {
      newIpv6Gateway = "";
    }

    if (fileExistFindStr(netName, IPV6_DEFAULT_GW)) {
      String ipv6Gateway = getInfo(netName, IPV6_DEFAULT_GW);
      replaceInfo(IPV6_DEFAULT_GW + ipv6Gateway, IPV6_DEFAULT_GW + newIpv6Gateway, netName);
    } else {
      String cmd = "echo " + IPV6_DEFAULT_GW + newIpv6Gateway + " >> ifcfg-" + netName;
      RuntimeUtil.getResult(RuntimeUtil.exec(null, file, "sh", "-c", cmd));
    }
  }

  /**
   * 执行命令
   *
   * @param command 命令
   *
   * @return java.lang.String
   *
   * @author jia.dong
   * @date 2020/4/23 19:13
   */
  private String execCommand(String command) {
    log.debug("command-[{}]", command);
    try {
      String result = RuntimeUtil.execForStr("sh", "-c", command);
      log.debug("result-[{}]", result);
      return result.trim();
    } catch (Exception e) {
      log.warn("网络管理：执行命令[{}]失败, [{}].", command, e.getMessage());
    }
    return "";
  }

}
