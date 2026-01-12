package com.dbappsecurity.aas.module.sensitive.shield.controller;


import com.dbappsecurity.aas.module.sensitive.shield.entity.SensitiveShieldDelDTO;
import java.util.ArrayList;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.common.Pages;

import com.dbappsecurity.aas.module.sensitive.shield.entity.SensitiveShieldQuery;
import com.dbappsecurity.aas.module.sensitive.shield.entity.SensitiveShieldVO;
import com.dbappsecurity.aas.module.sensitive.shield.entity.SensitiveShieldBO;

import org.springframework.web.bind.annotation.RestController;
import com.dbappsecurity.aas.module.sensitive.shield.service.SensitiveShieldService;

import com.dbappsecurity.aas.common.valid.CreateGroup;
import com.dbappsecurity.aas.common.valid.UpdateGroup;
import com.dbappsecurity.aas.common.ApiResponse;



/**
 *
 * 敏感数据掩码表 前端控制器
 *
 *
 * @author stream.shen

 * @createTime 2024/10/10 15:54:00
 */
@RestController
@RequestMapping("/api/sensitiveShield")
public class SensitiveShieldController {

  /**
   * 敏感数据掩码表 服务
   */
  private final SensitiveShieldService sensitiveShieldService;

  public SensitiveShieldController(SensitiveShieldService sensitiveShieldService) {
    this.sensitiveShieldService = sensitiveShieldService;
  }

  /**
   * 新增敏感数据掩码表
   *
   * @param sensitiveShield 新增敏感数据掩码表实体对象
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.sensitive.shield.entity.SensitiveShield>
   * @throws
   * @author stream.shen

   * @date 2024/10/10 15:54:00
  */
   @ApiLog("新增敏感数据掩码表")
   @PostMapping
   public ApiResponse<SensitiveShieldBO> addSensitiveShield(@RequestBody @Validated(CreateGroup.class) SensitiveShieldBO sensitiveShield){
     return ApiResponse.success(sensitiveShieldService.addSensitiveShield(sensitiveShield));
   }

  /**
   * 修改敏感数据掩码表
   *
   * @param sensitiveShield 修改敏感数据掩码表实体对象
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.sensitive.shield.entity.SensitiveShield>
   * @throws
   * @author stream.shen

   * @date 2024/10/10 15:54:00
   */
  @ApiLog("修改敏感数据掩码表")
  @PutMapping
  public ApiResponse<SensitiveShieldBO> updateSensitiveShield(@RequestBody @Validated(UpdateGroup.class) SensitiveShieldBO sensitiveShield){
      return ApiResponse.success(sensitiveShieldService.updateSensitiveShield(sensitiveShield));
  }

  /**
   * 查询敏感数据掩码表列表
   *
   * @param sensitiveShield 敏感数据掩码表查询条件对象
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.common.Pages<com.dbappsecurity.aas.module.sensitive.shield.entity.SensitiveShieldVO>>
   * @throws
   * @author stream.shen

   * @date 2024/10/10 15:54:00
   */
  @ApiLog("查询敏感数据掩码表列表")
  @PostMapping("/query")
  public ApiResponse<Pages<SensitiveShieldVO>> getSensitiveShieldPages(@RequestBody @Validated SensitiveShieldQuery sensitiveShield){
      return ApiResponse.success(sensitiveShieldService.getSensitiveShieldPages(sensitiveShield));
  }

  /**
   * 删除敏感数据掩码表
   *
   * @param dto 敏感数据掩码表ID，多个ID之间用逗号(,)间隔
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<com.dbappsecurity.aas.module.sensitive.shield.entity.SensitiveShieldVO>>
   * @author stream.shen
   * @date 2024/10/10 15:54:00
   */
  @ApiLog("删除敏感数据掩码表")
  @DeleteMapping
  public ApiResponse<ArrayList<SensitiveShieldVO>> delete(@RequestBody SensitiveShieldDelDTO dto) {
      return ApiResponse.success(sensitiveShieldService.delete(dto.getSensitiveShieldId()));
  }

  /**
   * 批量修改敏感数据掩码状态
   *
   * @param sensitiveShieldBO	敏感数据掩码 业务bean对象
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<java.lang.String>>
   * @throws
   * @author stream.shen
   * @date 2024/10/10 15:54:00
   */
  @ApiLog("批量修改敏感数据掩码状态")
  @PutMapping("/batchHandleStatus")
  public ApiResponse<ArrayList<String>> batchHandle(@RequestBody SensitiveShieldBO sensitiveShieldBO){
    return ApiResponse.success(sensitiveShieldService.batchHandle(sensitiveShieldBO));
  }

}

