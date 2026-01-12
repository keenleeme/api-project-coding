package com.dbappsecurity.aas.module.device.ssh;

import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.log.ApiLog;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 设备管理-SSH控制器
 *
 * @author ning.liu
 * @ClassName DeviceSSHController.java
 * @createTime 2022/7/6 17:28:00
 */
@RestController
@RequestMapping("/api/device")
public class DeviceSSHController {

  DeviceSSHService deviceSSHService;

  public DeviceSSHController(DeviceSSHService deviceSSHService){
    this.deviceSSHService = deviceSSHService;
  }

  /**
   * 获取ssh服务端口状态
   *
   * @param
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.device.ssh.SshPortStatusDto>
   * @throws
   * @author ning.liu
   * @date 2022/7/6 18:56
   */
  @GetMapping("/sshPortStatus")
  public ApiResponse<SshPortStatusDto> getSshPortStatus() {
    SshPortStatusDto dto = new SshPortStatusDto();
    Integer sshPortStatus = deviceSSHService.getSshPortStatus();
    Integer systemFirewallStatus = deviceSSHService.getSystemFirewallStatus();
    if (sshPortStatus == 1 || systemFirewallStatus == 0) {
      /*端口是开着的 或者 防火墙关闭*/
      /*ssh端口状态：开放*/
      dto.setSshPortStatus(1);
    } else {
      /*ssh端口状态：关闭*/
      dto.setSshPortStatus(0);
    }

    if (systemFirewallStatus == 1) {
      /*防火墙可用*/
      /*可以更改ssh状态*/
      dto.setSshPortCanModify(true);
      dto.setSshPortReason("可以控制ssh端口状态");
    } else {
      /*不可以更改ssh状态*/
      dto.setSshPortCanModify(false);

      if (systemFirewallStatus == 0) {
        /*防火墙明确为关闭状态*/
        dto.setSshPortReason("防火墙服务已关闭，无法控制ssh端口开放状态");
      } else {
        /*防火墙未知、异常、或非标准系统兼容*/
        dto.setSshPortReason("未知的防火墙信息或非标准系统不支持控制ssh端口开放状态");
      }
    }
    return ApiResponse.success(dto);
  }

  /**
   * 获取sshkey信息
   * 
   * @param 	
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.device.ssh.SshKeyDto>
   * @throws 
   * @author ning.liu
   * @date 2022/7/7 13:51 
  */
  @GetMapping("/sshKey")
  public ApiResponse<SshKeyDto> getSshLoginKey() {
    String sshKey = deviceSSHService.getSshKey();
    SshKeyDto dto = new SshKeyDto();
    dto.setSshKey(sshKey);
    return ApiResponse.success(dto);
  }

  @ApiLog("控制ssh端口状态")
  @PutMapping("/sshPortStatus")
  public ApiResponse<SshPortStatusDto> modifySshPortStatus(@RequestBody @Validated SshPortStatusQuery sshPortStatusQuery) {
    deviceSSHService.modifySshPortStatus(sshPortStatusQuery.getSshPortStatus());
    return getSshPortStatus();
  }

}
