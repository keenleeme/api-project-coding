package com.dbappsecurity.aas.module.dns;

import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.log.ApiLog;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * DNS配置 - 控制器
 *
 * @author spike.wang
 * @ClassName DnsConfigController.java
 * @createTime 2022/6/2 17:01:00
 */
@RestController
@RequestMapping("/api/dnsConfig")
public class DnsConfigController {


  private final DnsConfigService dnsConfigService;


  public DnsConfigController(DnsConfigService dnsConfigService) {
    this.dnsConfigService = dnsConfigService;
  }


  @ApiLog("DNS 配置查询")
  @GetMapping
  public ApiResponse<DnsConfig> getDnsConfig() {
    return ApiResponse.success(this.dnsConfigService.getDnsConfig());
  }


  @ApiLog("DNS 配置修改")
  @PutMapping
  public ApiResponse<DnsConfig> updateDnsConfig(@RequestBody DnsConfig dnsConfig) {
    return ApiResponse.success(this.dnsConfigService.updateDnsConfig(dnsConfig));
  }

}
