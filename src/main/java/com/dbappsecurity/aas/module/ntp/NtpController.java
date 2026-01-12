package com.dbappsecurity.aas.module.ntp;

import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.log.ApiLog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * NTP同步接口
 *
 * @author spike.wang
 * @version 1.0.0
 * @ClassName NtpController.java
 * @Description NTP同步接口
 * @createTime 2020/4/7 11:29:00
 */
@Slf4j
@RestController
@RequestMapping("/api/ntpConfig")
public class NtpController {

  private final NtpService ntpService;

  public NtpController(NtpService ntpService) {
    this.ntpService = ntpService;
  }


  @GetMapping
  @ApiLog("时间同步配置查询")
  public ApiResponse<NtpConfig> getConfig() {
    return ApiResponse.success(ntpService.getConfig());
  }


  @PutMapping
  @ApiLog("时间同步配置修改")
  public ApiResponse<NtpConfig> updateConfig(@RequestBody NtpConfig ntpConfig) {
    return ApiResponse.success(ntpService.updateConfig(ntpConfig));
  }


  @GetMapping("/execute")
  @ApiLog("时间同步立即执行")
  public ApiResponse<NtpExecuteResult> execute() {
    return ApiResponse.success(ntpService.execute());
  }



}
