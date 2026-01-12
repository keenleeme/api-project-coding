package com.dbappsecurity.aas.module.aidsc;

import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.module.aidsc.delivery.AidscDbConfig;
import com.dbappsecurity.aas.module.aidsc.delivery.AidscResponseResult;
import java.util.ArrayList;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 数据安全管控平台配置 前端控制器
 *
 * @author stream.shen
 * @ClassName AidscController.java
 * @createTime 2022/9/3 16:54:00
 */
@RestController
@RequestMapping("/api/aidsc")
public class AidscController {

  private final AidscConfigService aidscConfigService;

  private final AidscService aidscService;

  public AidscController(AidscConfigService aidscConfigService, AidscService aidscService) {
    this.aidscConfigService = aidscConfigService;
    this.aidscService = aidscService;
  }

  /**
   * 获取数据安全管控平台对接配置
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.log.delivery.aidsc.AidscConfig>
   * `
   *
   * @author stream.shen
   * @date 2022/9/3 17:03
   */
  @ApiLog("获取数据安全管控平台对接配置")
  @GetMapping("/config")
  public ApiResponse<AidscDbConfig> getAidscConfig() {
    return ApiResponse.success(aidscConfigService.getAidscConfig());
  }

  /**
   * 修改数据安全管控平台配置
   *
   * @param aidscDbConfig 数据安全管控平台配置对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.log.delivery.aidsc.AidscConfig>
   *
   * @author stream.shen
   * @date 2022/9/3 17:15
   */
  @ApiLog("修改数据安全管控平台配置")
  @PutMapping("/config")
  public ApiResponse<AidscDbConfig> updateAidsConfig(@RequestBody AidscDbConfig aidscDbConfig) {
    return ApiResponse.success(aidscConfigService.updateAidsConfig(aidscDbConfig));
  }

  /**
   * 清空数据安全管控平台配置
   *
   * @return com.dbappsecurity.aas.common.ApiResponse
   *
   * @author stream.shen
   * @date 2022/9/3 17:14
   */
  @ApiLog("清空数据安全管控平台配置")
  @DeleteMapping("/config")
  public ApiResponse<AidscDbConfig> deleteAidscConfig() {
    return ApiResponse.success(aidscConfigService.deleteAidscConfig());
  }

  /**
   * 创建数据安全管控平台连接测试
   *
   * @param aidscDbConfig 数据安全管控平台配置对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.log.delivery.aidsc.AidscResponseResult>
   *
   * @author stream.shen
   * @date 2022/9/3 17:11
   */
  @ApiLog("创建数据安全管控平台连接测试")
  @PostMapping("/config/test")
  public ApiResponse<AidscResponseResult> createAidscTest(@RequestBody AidscDbConfig aidscDbConfig) {
    return ApiResponse.success(aidscConfigService.createAidscTestKafka(aidscDbConfig));
  }

  /**
   * Aidsc平台指定策略添加例外规则
   *
   * @param aidscIgnoreRuleBO	Aidsc平台添加例外规则实体对象
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<com.dbappsecurity.aas.module.aidsc.AidscIgnoreRuleBO>>
   * @throws
   * @author stream.shen
   * @date 2023/3/14 10:08
  */
  @ApiLog("Aidsc平台指定策略添加例外规则")
  @PostMapping("/ignoreRule")
  public ApiResponse<ArrayList<AidscIgnoreRuleBO>> addIgnoreRuleAidsc(@RequestBody @Validated AidscIgnoreRuleBO aidscIgnoreRuleBO){
    return ApiResponse.success(aidscConfigService.addIgnoreRuleAidsc(aidscIgnoreRuleBO));
  }

  /**
   * 立即向Aidsc平台同步全量API资源
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.lang.String>
   * @throws
   * @author stream.shen
   * @date 2023/4/23 18:36
  */
  @ApiLog("立即向Aidsc平台同步全量API资源")
  @GetMapping("/resApi/sync")
  public ApiResponse<String> syncResApiImmediately(AidscDbConfig aidscDbConfig){
    return ApiResponse.success(aidscService.syncResApiImmediately(aidscDbConfig));
  }

  /**
   * 立即向Aidsc平台同步全量APP资源
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.lang.String>
   * @throws
   * @author stream.shen
   * @date 2024/8/12 17:45
  */
  @ApiLog("立即向Aidsc平台同步全量APP资源")
  @GetMapping("/resApp/sync")
  public ApiResponse<String> syncResAppImmediately(AidscDbConfig aidscDbConfig){
    return ApiResponse.success(aidscService.syncResAppImmediately(aidscDbConfig));
  }

  /**
   * 立即向Aidsc平台同步资源
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.lang.String>
   * @throws
   * @author stream.shen
   * @date 2023/6/13 17:18
  */
  @ApiLog("立即向Aidsc平台同步资源")
  @GetMapping("/res/sync")
  public ApiResponse<String> syncResAllImmediately(AidscDbConfig aidscDbConfig){
    return ApiResponse.success(aidscService.syncResAllImmediately(aidscDbConfig));
  }

  /**
   * 根据查询条件获取应用IP端口同应用主键之间的映射关系
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.aidsc.AidscResAppIdByConditionVO>
   * @throws
   * @author stream.shen
   * @date 2025/8/18 15:10
  */
  @ApiLog("根据ipPort获取对应appId")
  @PostMapping("/resApp/appIdByIpPort")
  public ApiResponse<AidscResAppIdByConditionVO> getResAppIdByCondition(@RequestBody AidscResAppIdByConditionQuery query){
    return ApiResponse.success(aidscService.getResAppIdByCondition(query));
  }

  /**
   * 立即向Aidsc平台同步全量API资源V2
   *
   * @param query	Aidsc资源外送查询条件实体类
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.aidsc.AidscResDeliveryResult>
   * @throws
   * @author stream.shen
   * @date 2025/8/18 15:24
  */
  @ApiLog("立即向Aidsc平台同步全量API资源V2")
  @PostMapping("/resApi/sync/v2")
  public ApiResponse<AidscResDeliveryResult> syncResApiImmediatelyV2(@RequestBody AidscResDeliveryConditionQuery query){
    return ApiResponse.success(aidscService.syncResApiImmediatelyV2(query));
  }

}
