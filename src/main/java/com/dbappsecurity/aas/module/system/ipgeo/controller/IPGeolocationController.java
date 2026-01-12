package com.dbappsecurity.aas.module.system.ipgeo.controller;

import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.file.FileUploadDTO;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.module.system.ipgeo.entity.IPGeolocationQuery;
import com.dbappsecurity.aas.module.system.ipgeo.entity.IPGeolocationVO;
import com.dbappsecurity.aas.module.system.ipgeo.service.IPGeolocationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * IP地理库控制器
 *
 * @author zhen.li
 * @ClassName IPGeolocationController.java
 * @createTime 2025/9/23 14:48:00
 */
@Slf4j
@RestController
@RequestMapping("/api/ipGeo")
public class IPGeolocationController {

  private final IPGeolocationService ipGeolocationService;

  public IPGeolocationController(IPGeolocationService ipGeolocationService) {
    this.ipGeolocationService = ipGeolocationService;
  }

  /**
   * 根据IP地址查询地理位置信息
   *
   * @param query	查询条件
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.system.ipgeo.entity.IPGeolocationVO>
   *
   * @author zhen.li
   * @date 2025/9/23 16:12
  */
  @ApiLog("查询IP地理位置信息")
  @PostMapping("/query")
  public ApiResponse<IPGeolocationVO> queryIPGeolocation(@RequestBody @Validated IPGeolocationQuery query) {
    return ApiResponse.success(ipGeolocationService.getIPGeolocation(query.getIpAddress()));
  }

  @ApiLog("更新IP地理库")
  @PostMapping("/import")
  public ApiResponse<String> importIPGeolocation(@RequestBody @Validated FileUploadDTO uploadDTO) {
    return ApiResponse.success(ipGeolocationService.importIPGeolocationUpgradePkg(uploadDTO));
  }

}
