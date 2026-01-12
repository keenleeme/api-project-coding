package com.dbappsecurity.aas.module.ailpha.config;

import cn.hutool.core.util.RuntimeUtil;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.dbappsecurity.aas.event.ConfigImportEvent;
import com.dbappsecurity.aas.module.system.config.service.SystemConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.net.InetAddress;
import java.net.NetworkInterface;
import java.nio.charset.StandardCharsets;
import java.util.Enumeration;

/**
 * @Classname :  BaseHandle
 * @Description : TODO
 * @Date :2023/7/11 14:25
 * @Created by   : lion.li
 */
@Slf4j
@Component
public class AliphaBaseCache {

  public String systemUUID;

  public String systemIp;

  public AilphaDbConfig ailphaDbConfig;

  private final SystemConfigService systemConfigService;

  public boolean needRefreshDbConfig = true;

  public AliphaBaseCache(SystemConfigService systemConfigService) {
    this.systemConfigService = systemConfigService;
  }

  /**
   * 获取系统uuid
   * @return systemUUID 操作系统uuid
   */
  public String getSystemUUID(){
    if (systemUUID == null) {
      try {
        systemUUID = RuntimeUtil.execForStr(StandardCharsets.UTF_8, "sh", "-c",
            "cat /sys/class/dmi/id/product_uuid");
      } catch (Exception e) {
        log.warn("使用指令 dmidecode -s system-uuid 获取系统uuid失败！！！");
      }
      return systemUUID;
    }
    return systemUUID.replace(StringPool.NEWLINE,"");
  }
  public static String getServerIP() {
    try {
      Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
      while (interfaces.hasMoreElements()) {
        NetworkInterface networkInterface = interfaces.nextElement();
        Enumeration<InetAddress> addresses = networkInterface.getInetAddresses();
        while (addresses.hasMoreElements()) {
          InetAddress address = addresses.nextElement();
          if (!address.isLoopbackAddress() && !address.isLinkLocalAddress() && !address.isMulticastAddress()) {
            return address.getHostAddress();
          }
        }
      }
    } catch (Exception e) {
      e.printStackTrace();
    }
    return null;
  }
  /**
   * 获取操作系统ip
   * @return ip
   */
  public String getSystemIp(){
    if (systemIp == null) {
        systemIp = getServerIP();
    }
    return systemIp;
  }
  /**
   * 获取kafka连接信息
   * @return ip
   */
  public AilphaDbConfig getDbConfig(){
    if (ailphaDbConfig == null) {
      ailphaDbConfig = systemConfigService.getConfigBean(AilphaDbConfig.class);
    }
    return ailphaDbConfig;
  }

  /**
   * 修改kafka连接信息
   * @param ailphaDbConfig  ailphaDbConfig
   */
  public synchronized void updateDbConfig(AilphaDbConfig ailphaDbConfig){
    this.needRefreshDbConfig = true;
    this.ailphaDbConfig = ailphaDbConfig;
  }

  /**
   * 分布式配置导入后，触发重新加载对接配置
   *
   * @author spike.wang
   * @date 2023/9/20 10:01
   */
  @EventListener(ConfigImportEvent.class)
  public void clearConfig() {
    this.ailphaDbConfig = this.systemConfigService.getConfigBean(AilphaDbConfig.class);
    this.needRefreshDbConfig = true;
    log.info("AiLPHA配置缓存已清空");
  }

  /**
   * 获取是否需要刷新连接信息
   * @return boolean  needRefreshDbConfig
   */
  public synchronized boolean isNeedRefreshDbConfig(){
    return needRefreshDbConfig;
  }
  public synchronized void setNeedRefreshDbConfig(boolean needRefreshDbConfig){
    this.needRefreshDbConfig = needRefreshDbConfig;
  }

}
