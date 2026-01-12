package com.dbappsecurity.aas.module.resources.controller;


import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.aop.ReturningAdviceKafka;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.common.valid.CreateGroup;
import com.dbappsecurity.aas.common.valid.UpdateGroup;
import com.dbappsecurity.aas.module.resources.entity.*;
import com.dbappsecurity.aas.module.resources.entity.*;
import com.dbappsecurity.aas.module.resources.handler.AccountAutoPickHandler;
import com.dbappsecurity.aas.module.resources.handler.AccountPickHandler;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.dbappsecurity.aas.module.resources.service.AccountPickService;

import java.util.ArrayList;

/**
 * 账号提取配置 前端控制器
 *
 * @author zhen.li
 * @createTime 2022/08/25 15:45:00
 */
@RestController
@RequestMapping("/api/accountPick")
public class AccountPickController {

  /**
   * 账号提取配置 服务
   */
  private final AccountPickService accountPickService;

  public AccountPickController(AccountPickService accountPickService) {
    this.accountPickService = accountPickService;
  }

  /**
   * 查询账号提取配置列表
   *
   * @param accountPick 账号提取配置查询条件对象
   * @return com.dbappsecurity.aas.common.ApiResponse<AccountPickVO>
   * @author zhen.li
   * @date 2022/8/25 16:58
   */
  @ApiLog("查询账号提取配置列表")
  @PostMapping("/query")
  public ApiResponse<Pages<AccountPickVO>> getAccountPickPages(@RequestBody @Validated AccountPickQuery accountPick) {
    return ApiResponse.success(accountPickService.getAccountPickPages(accountPick));
  }

  /**
   * 获取单个账号提取配置
   *
   * @param accountPickId 账号提取配置id
   * @return com.dbappsecurity.aas.common.ApiResponse<AccountPickVO>
   * @author zhen.li
   * @date 2022/8/25 17:01
   */
  @ApiLog("获取单个账号提取配置")
  @GetMapping("/{accountPickId}")
  public ApiResponse<AccountPickVO> getAccountPick(@PathVariable Long accountPickId) {
    return ApiResponse.success(accountPickService.getAccountPick(accountPickId));
  }

  /**
   * 修改账号提取配置状态
   *
   * @param accountPickUpdateBO 账号提取配置 业务Bean对象
   * @return com.dbappsecurity.aas.common.ApiResponse<AccountPickUpdateVO>
   * @author zhen.li
   * @date 2022/8/26 10:54
   */
  @ApiLog("修改账号提取配置状态")
  @ReturningAdviceKafka(handler = {AccountPickHandler.class})
  @PutMapping("/status")
  public ApiResponse<AccountPickUpdateVO> updateAccountPickStatus(@RequestBody @Validated AccountPickUpdateBO accountPickUpdateBO) {
    return ApiResponse.success(accountPickService.updateAccountPickStatus(accountPickUpdateBO));
  }

  /**
   * 新增账号提取配置
   *
   * @param accountPickBO 账号提取配置 新增业务Bean对象
   * @return com.dbappsecurity.aas.common.ApiResponse<AccountPickBO>
   * @author zhen.li
   * @date 2022/8/26 16:27
   */
  @ApiLog("新增账号提取配置")
  @ReturningAdviceKafka(handler = {AccountPickHandler.class})
  @PostMapping
  public ApiResponse<AccountPickBO> addAccountPick(@RequestBody @Validated(CreateGroup.class) AccountPickBO accountPickBO) {
    return ApiResponse.success(accountPickService.addAccountPick(accountPickBO));
  }

  /**
   * 修改账号提取配置
   *
   * @param accountPickUpdateBO	账号提取配置 更新业务Bean对象
   * @return com.dbappsecurity.aas.common.ApiResponse<AccountPickUpdateVO>
   * @author zhen.li
   * @date 2022/8/26 16:47
  */
  @ApiLog("修改账号提取配置")
  @ReturningAdviceKafka(handler = {AccountPickHandler.class})
  @PutMapping
  public ApiResponse<AccountPickUpdateVO> updateAccountPick(@RequestBody @Validated(UpdateGroup.class) AccountPickUpdateBO accountPickUpdateBO) {
    return ApiResponse.success(accountPickService.updateAccountPick(accountPickUpdateBO));
  }

  /**
   * 删除账号提取配置
   *
   * @param dto 账号提取配置id集合
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<AccountPickVO>>
   * @author zhen.li
   * @date 2022/8/26 16:28
   */
  @ApiLog("删除账号提取配置")
  @ReturningAdviceKafka(handler = {AccountPickHandler.class})
  @DeleteMapping
  public ApiResponse<ArrayList<AccountPickVO>> deleteAccountPick(@RequestBody @Validated AccountPickDelDTO dto) {
    return ApiResponse.success(accountPickService.deleteAccountPick(dto.getAccountPickId()));
  }

  /**
   * 获取所有的账号提取配置接口
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<AccountPickVO>>
   * @author zhen.li
   * @date 2022/8/26 18:05
  */
  @Deprecated
  @ApiLog("获取所有的账号提取配置接口")
  @GetMapping("/getAllEnable")
  public ApiResponse<ArrayList<AccountPickVO>> getAllEnableAccountPick() {
    return ApiResponse.success(accountPickService.getAllEnableAccountPick());
  }

  /**
   * 获取账号提取设置
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<AccountPickConfig>
   * @author zhen.li
   * @date 2022/8/26 18:49
  */
  @ApiLog("获取账号提取设置")
  @GetMapping("/config")
  public ApiResponse<AccountPickConfig> getAccountPickConfig() {
    return ApiResponse.success(accountPickService.getAccountPickConfig());
  }

  @ApiLog("修改账号提取设置")
  @ReturningAdviceKafka(handler = {AccountAutoPickHandler.class})
  @PutMapping("/config")
  public ApiResponse<AccountPickConfig> updateAccountPickConfig(@RequestBody @Validated(UpdateGroup.class) AccountPickConfig accountPickConfig) {
    return ApiResponse.success(accountPickService.updateAccountPickConfig(accountPickConfig));
  }

  /**
   * 获取账号提取内部使用配置信息
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<AccountPickInnerConfig>
   * @author zhen.li
   * @date 2024/1/16 19:52
  */
  @ApiLog("获取账号提取内部使用配置信息")
  @GetMapping("/innerConfig")
  public ApiResponse<AccountPickInnerConfig> getAccountPickInnerConfig() {
    return ApiResponse.success(accountPickService.getAccountPickInnerConfig());
  }

  /**
   * 修改账号提取内部使用配置信息
   *
   * @param accountPickInnerConfig 账号提取内部使用配置
   * @return com.dbappsecurity.aas.common.ApiResponse<AccountPickInnerConfig>
   * @author zhen.li
   * @date 2024/1/16 19:52
  */
  @ApiLog("修改账号提取内部使用配置信息")
  @ReturningAdviceKafka(handler = {AccountAutoPickHandler.class})
  @PutMapping("/innerConfig")
  public ApiResponse<AccountPickInnerConfig> updateAccountPickInnerConfig(@RequestBody @Validated(UpdateGroup.class) AccountPickInnerConfig accountPickInnerConfig) {
    return ApiResponse.success(accountPickService.updateAccountPickInnerConfig(accountPickInnerConfig));
  }

}

