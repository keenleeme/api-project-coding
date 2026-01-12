package com.dbappsecurity.aas.module.dict.region.controller;


import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.module.dict.region.entity.DictSelectVO;
import java.util.ArrayList;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.dbappsecurity.aas.module.dict.region.service.DictRegionService;

/**
 * 地域名称字典表 前端控制器
 *
 * @author zhen.li
 * @createTime 2023/05/25 19:15:00
 */
@RestController
@RequestMapping("/api/dictRegion")
public class DictRegionController {

  /**
   * 地域名称字典表 服务
   */
  private final DictRegionService dictRegionService;

  public DictRegionController(DictRegionService dictRegionService) {
    this.dictRegionService = dictRegionService;
  }

  /**
   * 地域字段名称下拉选择器
   *
   * @param regionDictName 地域名称
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList < com.dbappsecurity.aas.module.dict.region.entity.DictSelectVO>>
   *
   * @author zhen.li
   * @date 2023/5/25 19:30
   */
  @ApiLog("地域字段名称下拉选择器")
  @GetMapping("/regionNameSelect")
  public ApiResponse<ArrayList<DictSelectVO>> getDictRegionSelector(@RequestParam String regionDictName) {
    return new ApiResponse<>(dictRegionService.getDictRegionSelector(regionDictName));
  }

}

