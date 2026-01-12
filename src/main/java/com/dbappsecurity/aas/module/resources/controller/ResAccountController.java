package com.dbappsecurity.aas.module.resources.controller;


import com.alibaba.fastjson.JSONObject;
import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.module.resources.collect.account.AccountIncrementCache;
import com.dbappsecurity.aas.module.resources.entity.RelateAppGroupVO;
import com.dbappsecurity.aas.module.resources.entity.ResAccountLifeCycleConfig;
import com.dbappsecurity.aas.module.resources.entity.ResAccountQuery;
import com.dbappsecurity.aas.module.resources.entity.ResAccountVO;
import com.dbappsecurity.aas.module.resources.entity.ResPersistResultVO;
import com.dbappsecurity.aas.module.resources.entity.ResPersistenceStatus;
import com.dbappsecurity.aas.module.resources.entity.chart.ReportChart;
import com.dbappsecurity.aas.module.resources.service.ResAccountService;
import java.util.ArrayList;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 账号资源 前端控制器
 *
 * @author zhen.li
 * @createTime 2022/08/25 15:45:00
 */
@RestController
@RequestMapping("/api/resAccount")
public class ResAccountController {

  /**
   * 账号资源 服务
   */
  private final ResAccountService resAccountService;


  private final AccountIncrementCache accountIncrementCache;

  public ResAccountController(ResAccountService resAccountService, AccountIncrementCache accountIncrementCache) {
    this.resAccountService = resAccountService;
    this.accountIncrementCache = accountIncrementCache;
  }

  /**
   * 获取账号资源信息
   *
   * @param query 账号资源信息 分页查询对象
   * @return com.dbappsecurity.aas.common.ApiResponse<Pages < ResAccountVO>>
   * @author zhen.li
   * @date 2022/8/29 13:45
   */
  @ApiLog("获取账号资源信息")
  @PostMapping("/query")
  public ApiResponse<Pages<ResAccountVO>> getResAccountPages(@RequestBody @Validated ResAccountQuery query) {
    return ApiResponse.success(resAccountService.getResAccountPages(query));
  }

  /**
   * 获取账号资源信息(用于下拉框选择文件资源)
   *
   * @param query
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.common.Pages<com.dbappsecurity.aas.module.resources.entity.ResAccountVO>>
   * @throws
   * @author stream.shen
   * @date 2023/5/8 16:16
  */
  @ApiLog("获取账号资源信息(用于下拉框选择文件资源)")
  @PostMapping("/query/simple")
  public ApiResponse<Pages<ResAccountVO>> getResAccountSimplePages(@RequestBody @Validated ResAccountQuery query){
    return ApiResponse.success(resAccountService.getResAccountSimplePages(query));
  }

  /**
   * 根据ID获取账号资源信息
   *
   * @param accountId 账号资源信息ID
   * @return com.dbappsecurity.aas.common.ApiResponse<ResAccountVO>
   * @author zhen.li
   * @date 2022/8/29 13:46
   */
  @ApiLog("根据ID获取账号资源信息")
  @GetMapping("/{accountId}")
  public ApiResponse<ResAccountVO> getResAccount(@PathVariable Long accountId) {
    return ApiResponse.success(resAccountService.getResAccount(accountId));
  }

  /**
   * 统计账号组织架构TOP10
   *
   * @param query 账号资源信息 查询对象
   * @return com.dbappsecurity.aas.common.ApiResponse<ArrayList<ReportChart>>
   * @author zhen.li
   * @date 2022/11/21 16:34
   */
  @ApiLog("账号组织架构TOP10")
  @PostMapping("/top10/accountDepartment")
  public ApiResponse<ArrayList<ReportChart>> accountDepartmentTop10(@RequestBody ResAccountQuery query) {
    return ApiResponse.success(resAccountService.getResAccountDepartmentTop10(query));
  }

  /**
   * 统计应用账号统计TOP10
   *
   * @param query 账号资源信息 查询对象
   * @return com.dbappsecurity.aas.common.ApiResponse<ReportChart>
   * @author zhen.li
   * @date 2022/11/21 16:35
   */
  @ApiLog("应用账号统计TOP10")
  @PostMapping("/top10/appAccount")
  public ApiResponse<ArrayList<ReportChart>> appAccountTop10(@RequestBody ResAccountQuery query) {
    return ApiResponse.success(resAccountService.getResAccountAppTop10(query));
  }

  /**
   * 获取账号生命周期自动打标周期配置
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<ResAccountLifeCycleConfig>
   * @author zhen.li
   * @date 2022/11/22 15:02
  */
  @ApiLog("查询账号生命周期自动打标配置")
  @GetMapping("/config/accountLifeCycle")
  public ApiResponse<ResAccountLifeCycleConfig> getAccountLifeCycleConfig() {
    return ApiResponse.success(resAccountService.getAccountLifeCycleConfig());
  }

  /**
   * 更新账号生命周期自动打标周期配置
   *
   * @param accountLifeCycleConfig 账号生命周期自动打标周期配置
   * @return com.dbappsecurity.aas.common.ApiResponse<ResAccountLifeCycleConfig>
   * @author zhen.li
   * @date 2022/11/22 15:03
  */
  @ApiLog("更新账号生命周期自动打标配置")
  @PutMapping("/config/accountLifeCycle")
  public ApiResponse<ResAccountLifeCycleConfig> updateAccountLifeCycleConfig(@RequestBody ResAccountLifeCycleConfig accountLifeCycleConfig) {
    return ApiResponse.success(resAccountService.updateAccountLifeCycleConfig(accountLifeCycleConfig));
  }


  /**
   * 导出账号资源文件
   *
   * @param resAccountQuery 账号资源查询条件对象
   * @return com.dbappsecurity.aas.common.ApiResponse<com.alibaba.fastjson.JSONObject>
   * @throws
   * @author stream.shen
   * @date 2022/11/22 14:07
   */
  @ApiLog("导出账号资源文件")
  @PostMapping("/export")
  public ApiResponse<JSONObject> exportResAccount(@RequestBody ResAccountQuery resAccountQuery){
    return ApiResponse.success(resAccountService.exportResAccount(resAccountQuery));
  }


  /**
   * 账号内存增量缓存立即入库
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.resources.entity.ResPersistResultVO>
   * 入库结果
   *
   * @author spike.wang
   * @date 2024/3/25 14:17
   */
  @ApiLog("账号缓存手动入库")
  @PutMapping("/persist")
  public ApiResponse<ResPersistResultVO> persistCache() {
    return ApiResponse.success(this.accountIncrementCache.manualPersist());
  }

  /**
   * 获取账号资源入库状态
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.resources.entity.ResPersistenceStatus>
   * 账号资源入库状态
   *
   * @author spike.wang
   * @date 2024/3/25 14:19
   */
  @ApiLog("获取账号资源入库状态")
  @GetMapping("/persistenceStatus")
  public ApiResponse<ResPersistenceStatus> getPersistenceStatus() {
    return ApiResponse.success(this.accountIncrementCache.getResPersistenceStatus());
  }

  /**
   * 获取账号资源关联应用分组筛选
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.RelateAppGroupVO>>
   * @throws
   * @author stream.shen
   * @date 2024/8/22 17:51
   */
  @ApiLog("获取账号资源关联应用分组筛选")
  @PostMapping("/group/app")
  public ApiResponse<ArrayList<RelateAppGroupVO>> resAccountRelateAppGroup(@RequestBody ResAccountQuery resAccount){
    return ApiResponse.success(this.resAccountService.resAccountRelateAppGroup(resAccount));
  }

}

