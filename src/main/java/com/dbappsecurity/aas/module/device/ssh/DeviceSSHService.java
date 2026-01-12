package com.dbappsecurity.aas.module.device.ssh;

import cn.hutool.core.util.ReUtil;
import cn.hutool.core.util.RuntimeUtil;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * 设备管理-SSH控制器
 *
 * @author ning.liu
 * @ClassName DeviceSSHController.java
 * @createTime 2022/7/6 17:28:00
 */
@Slf4j
@Service
public class DeviceSSHService {

  /**
   * 获取系统防火墙状态
   *
   * @return java.lang.Integer 状态值：1可用 0不可靠用 -1未知、不支持或异常
   * @author ning.liu
   * @date 2022/7/6 18:22
   */
  public Integer getSystemFirewallStatus() {
    String cmd = "systemctl is-active firewalld";
    try {
      String cmdResult = RuntimeUtil.execForStr(StandardCharsets.UTF_8, cmd).trim();
      if ("active".equals(cmdResult)) {
        /*防火墙明确可用*/
        return 1;
      } else if ("inactive".equals(cmdResult)) {
        /*防火墙明确不可用*/
        return 0;
      } else if ("unknown".equals(cmdResult)) {
        /*无法识别*/
        return -1;
      } else {
        return -1;
      }
    } catch (Exception e) {
      log.warn("系统不支持获取防火墙状态", e);
      return -1;
    }
  }

  /**
   * 获取系统ssh服务端口状态
   *
   * @return java.lang.Integer ssh端口状态 1可用 0不可用 -1未知、不支持或异常
   * @throws
   * @author ning.liu
   * @date 2022/7/6 18:36
   */
  public Integer getSshPortStatus() {
    String cmd = "/aas/scripts/tools/port_ctl.py ssh 2";
    try {
      String cmdResult = RuntimeUtil.execForStr(StandardCharsets.UTF_8, cmd).trim();
      if ("1".equals(cmdResult)) {
        /*端口可用*/
        return 1;
      } else if ("0".equals(cmdResult)) {
        /*端口不可用*/
        return 0;
      } else {
        return -1;
      }
    } catch (Exception e) {
      log.warn("系统不支持获取ssh端口状态", e);
      return -1;
    }

  }

  /**
   * 获取密钥文件里的sshkey信息
   *
   * @param
   * @return java.lang.String 解析到的sshkey,若解析不到返回空字符串
   * @throws
   * @author ning.liu
   * @date 2022/7/7 13:50
   */
  public String getSshKey() {
    //解析结果
    String result = "";
    //文件路径
    Path path = Paths.get("/data/logs/pwdkey");
    if (Files.exists(path) && Files.isReadable(path)) {
      try (Stream<String> lines = Files.lines(path, StandardCharsets.UTF_8)) {
        result = lines
                .map(l -> ReUtil.getGroup0("\\[pwdkey:.*?\\]", l))
                .filter(Objects::nonNull)
                .map(real -> {
                  String r = real.replaceAll("^\\[pwdkey:", "")
                          .replaceAll("\\]$", "");
                  return r;
                })
                .findFirst()
                .orElse("");
      } catch (Exception e) {
        log.warn(String.format("无法解析%s文件：%s", path.toString(), e.getMessage()));
      }
    }
    return result;
  }

  /**
   * 修改SSH端口状态
   * 
   * @param sshPortStatus	端口操作 0关闭 1开启
   * @return void
   * @throws Exception 参数校验失败、防火墙不可用或非标准系统环境
   * @author ning.liu
   * @date 2022/7/8 18:58 
  */
  public void modifySshPortStatus(Integer sshPortStatus) {
    Assert.isTrue(sshPortStatus!=null && sshPortStatus>=0 && sshPortStatus<=1,"非法状态参数!");
    //系统防火墙状态
    final Integer systemFirewallStatus = getSystemFirewallStatus();
    Assert.isTrue(systemFirewallStatus==1,"防火墙不可用,无法修改端口状态!");
    String cmd = "/aas/scripts/tools/port_ctl.py ssh ";
    if (sshPortStatus==0){
      //关闭
      cmd += "0";
    }else {
      //打开
      cmd += "1";
    }
    log.info("执行系统SSH修改端口状态操作："+cmd);
    try {
      final int exitValue = RuntimeUtil.exec(cmd).waitFor();
      log.info("SSH端口修改操作返回码：{}",exitValue);
    }catch (Exception e){
      log.error("执行SSH端口状态修改操作失败。",e);
      //throw new RuntimeException("调用命令执行失败!",e);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.OPERATION_NOT_EXECUTABLE, "1", "修改SSH端口状态失败");
    }
  }
}
