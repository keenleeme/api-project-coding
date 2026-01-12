package com.dbappsecurity.aas.module.ailpha.controller;

import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.module.ailpha.config.AilphaDbConfig;
import com.dbappsecurity.aas.module.ailpha.entity.AliphaDbConfigVO;
import com.dbappsecurity.aas.module.ailpha.service.AilphaService;
import org.springframework.web.bind.annotation.*;

/**
 * @Classname :  ailphaController
 * @Description : TODO
 * @Date :2023/7/11 19:09
 * @Created by   : lion.li
 */
@RestController
@RequestMapping("/api/ailpha")
public class AilphaController {

  final AilphaService ailphaService;

  public AilphaController(AilphaService ailphaService) {
    this.ailphaService = ailphaService;
  }

  /**
   * 获取Ailpha平台对接配置
   * @return ApiResponse<AilphaDbConfig>
   */
  @ApiLog("获取Ailpha平台对接配置")
  @GetMapping("/config")
  public ApiResponse<AliphaDbConfigVO> getAilphaDbConfig() {
    return ApiResponse.success(ailphaService.getAilphaDbConfig());
  }

  /**
   * 修改Ailpha平台配置
   *
   * @param ailphaDbConfig Ailpha平台配置对象
   * @author stream.shen
   * @date 2022/9/3 17:15
   */
  @ApiLog("修改Ailpha平台配置")
  @PutMapping("/config")
  public ApiResponse<AilphaDbConfig> updateAilphaDbConfig(@RequestBody AilphaDbConfig ailphaDbConfig) {
    return ApiResponse.success(ailphaService.updateAilphaDbConfig(ailphaDbConfig));
  }
  @ApiLog("获取Ailpha平台对接配置")
  @GetMapping("/systemUuid")
  public ApiResponse<String> getSystemUUID() {
    return ApiResponse.success(ailphaService.getSystemUUID());
  }
  /**
   * 清空数据安全管控平台配置
   * @author stream.shen
   * @date 2022/9/3 17:14
   */
  @ApiLog("清空Ailpha平台配置")
  @DeleteMapping("/config")
  public ApiResponse<AilphaDbConfig> deleteAilphaDbConfig() {
    return ApiResponse.success(ailphaService.deleteAilphaDbConfig());
  }
  @ApiLog("获取Ailpha平台对接配置")
  @PostMapping("/config/test")
  public ApiResponse<AliphaDbConfigVO> testClient(@RequestBody AilphaDbConfig ailphaDbConfig) {
    return ApiResponse.success(ailphaService.testClient(ailphaDbConfig));
  }
}