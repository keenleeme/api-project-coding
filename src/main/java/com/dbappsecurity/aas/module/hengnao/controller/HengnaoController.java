package com.dbappsecurity.aas.module.hengnao.controller;

import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.common.valid.UpdateGroup;
import com.dbappsecurity.aas.module.hengnao.entity.CockpitStatisticsInfoVO;
import com.dbappsecurity.aas.module.hengnao.entity.CorrectDeviationApi;
import com.dbappsecurity.aas.module.hengnao.entity.CorrectDeviationApiQuery;
import com.dbappsecurity.aas.module.hengnao.entity.CorrectDeviationRiskFragility;
import com.dbappsecurity.aas.module.hengnao.entity.CorrectDeviationRiskFragilityQuery;
import com.dbappsecurity.aas.module.hengnao.entity.CorrectDeviationSensitiveApi;
import com.dbappsecurity.aas.module.hengnao.entity.CorrectDeviationSensitiveApiQuery;
import com.dbappsecurity.aas.module.hengnao.entity.HengnaoDbConfig;
import com.dbappsecurity.aas.module.hengnao.entity.HengnaoDbConfigVO;
import com.dbappsecurity.aas.module.hengnao.service.HengnaoService;
import java.util.HashMap;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * API对接恒脑控制层
 *
 * @author zhen.li
 * @ClassName HengnaoController.java
 * @createTime 2024/4/1 10:45:00
 */
@RestController
@RequestMapping("/api/hengnao")
public class HengnaoController {

  private final HengnaoService hengnaoService;

  public HengnaoController(HengnaoService hengnaoService) {
    this.hengnaoService = hengnaoService;
  }

  /**
   * 获取驾驶舱大屏统计信息
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.hengnao.entity.CockpitStatisticsInfoVO>
   *
   * @author zhen.li
   * @date 2024/4/1 14:46
   */
  @ApiLog("获取驾驶舱大屏统计信息")
  @GetMapping("/cockpit/statistics")
  public ApiResponse<CockpitStatisticsInfoVO> getCockpitStatistics() {
    return new ApiResponse<>(hengnaoService.getCockpitStatisticsInfo());
  }

  /**
   * 获取恒脑对接参数配置信息
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.hengnao.entity.HengnaoDbConfig>
   *
   * @author stream.shen
   * @date 2024/4/11 15:44
   */
  @ApiLog("获取恒脑对接参数配置信息")
  @GetMapping("/config")
  public ApiResponse<HengnaoDbConfigVO> getHengnaoDbConfig() {
    return ApiResponse.success(hengnaoService.getHengnaoDbConfigVO());
  }

  /**
   * 修改恒脑对接参数配置信息
   *
   * @param config 恒脑对接参数配置实体类
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.hengnao.entity.HengnaoDbConfig>
   *
   * @author stream.shen
   * @date 2024/4/11 15:45
   */
  @ApiLog("修改恒脑对接参数配置信息")
  @PutMapping("/config")
  public ApiResponse<HengnaoDbConfig> updateHengnaoDbConfig(@RequestBody HengnaoDbConfig config) {
    return ApiResponse.success(hengnaoService.updateHengnaoDbConfig(config, true));
  }

  /**
   * 删除恒脑对接参数配置信息
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.hengnao.entity.HengnaoDbConfig>
   *
   * @author stream.shen
   * @date 2024/4/30 10:33
   */
  @ApiLog("删除恒脑对接参数配置信息")
  @DeleteMapping("/config")
  public ApiResponse<HengnaoDbConfig> deleteHengnaoDbConfig() {
    return ApiResponse.success(hengnaoService.deleteHengnaoDbConfig());
  }

  /**
   * 修改API纠偏表
   *
   * @param correctDeviationApi 修改API纠偏表实体对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.hengnao.entity.CorrectDeviationApi>
   *
   * @author stream.shen
   * @date 2024/04/08 20:04:00
   */
  @ApiLog("修改API纠偏表")
  @PutMapping("/correctDeviation/api")
  public ApiResponse<CorrectDeviationApi> updateCorrectDeviationApi(
      @RequestBody @Validated(UpdateGroup.class) CorrectDeviationApi correctDeviationApi) {
    return ApiResponse.success(hengnaoService.updateCorrectDeviationApi(correctDeviationApi));
  }

  /**
   * 查询API纠偏表列表
   *
   * @param correctDeviationApi API纠偏表查询条件对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.common.Pages < com.dbappsecurity.aas.module.hengnao.entity.CorrectDeviationApiVO>>
   *
   * @author stream.shen
   * @date 2024/04/08 20:04:00
   */
  @ApiLog("查询API纠偏表列表")
  @PostMapping("/correctDeviation/api")
  public ApiResponse<Pages<CorrectDeviationApi>> getCorrectDeviationApiPages(
      @RequestBody @Validated CorrectDeviationApiQuery correctDeviationApi) {
    return ApiResponse.success(hengnaoService.getCorrectDeviationApiPages(correctDeviationApi));
  }

  /**
   * 修改风险行为纠偏表
   *
   * @param correctDeviationRiskFragility 修改风险行为纠偏表实体对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.hengnao.entity.CorrectDeviationRiskFragility>
   *
   * @author stream.shen
   * @date 2024/04/09 10:01:00
   */
  @ApiLog("修改风险行为纠偏表")
  @PutMapping("/correctDeviation/riskFragility")
  public ApiResponse<CorrectDeviationRiskFragility> updateCorrectDeviationRiskFragility(
      @RequestBody @Validated(UpdateGroup.class) CorrectDeviationRiskFragility correctDeviationRiskFragility) {
    return ApiResponse.success(this.hengnaoService.updateCorrectDeviationRiskFragility(correctDeviationRiskFragility));
  }

  /**
   * 查询风险行为纠偏表列表
   *
   * @param correctDeviationRiskFragility 风险行为纠偏表查询条件对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.common.Pages < com.dbappsecurity.aas.module.hengnao.entity.CorrectDeviationRiskFragility>>
   *
   * @author stream.shen
   * @date 2024/04/09 10:01:00
   */
  @ApiLog("查询风险行为纠偏表列表")
  @PostMapping("/correctDeviation/riskFragility")
  public ApiResponse<Pages<CorrectDeviationRiskFragility>> getCorrectDeviationRiskFragilityPages(
      @RequestBody @Validated CorrectDeviationRiskFragilityQuery correctDeviationRiskFragility) {
    return ApiResponse.success(
        this.hengnaoService.getCorrectDeviationRiskFragilityPages(correctDeviationRiskFragility));
  }

  /**
   * 修改敏感API纠偏表
   *
   * @param correctDeviationSensitiveApi 修改敏感API纠偏表实体对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.hengnao.entity.CorrectDeviationSensitiveApi>
   *
   * @author stream.shen
   * @date 2024/04/09 16:01:00
   */
  @ApiLog("修改敏感API纠偏表")
  @PutMapping("/correctDeviation/sensitiveApi")
  public ApiResponse<CorrectDeviationSensitiveApi> updateCorrectDeviationSensitiveApi(
      @RequestBody @Validated(UpdateGroup.class) CorrectDeviationSensitiveApi correctDeviationSensitiveApi) {
    return ApiResponse.success(this.hengnaoService.updateCorrectDeviationSensitiveApi(correctDeviationSensitiveApi));
  }

  /**
   * 查询敏感API纠偏表列表
   *
   * @param correctDeviationSensitiveApi 敏感API纠偏表查询条件对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.common.Pages < com.dbappsecurity.aas.module.hengnao.entity.CorrectDeviationSensitiveApi>>
   *
   * @author stream.shen
   * @date 2024/04/09 16:01:00
   */
  @ApiLog("查询敏感API纠偏表列表")
  @PostMapping("/correctDeviation/sensitiveApi")
  public ApiResponse<Pages<CorrectDeviationSensitiveApi>> getCorrectDeviationSensitiveApiPages(
      @RequestBody @Validated CorrectDeviationSensitiveApiQuery correctDeviationSensitiveApi) {
    return ApiResponse.success(this.hengnaoService.getCorrectDeviationSensitiveApiPages(correctDeviationSensitiveApi));
  }

  /**
   * API对接恒脑任务手动执行
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.lang.String>
   *
   * @author zhen.li
   * @date 2024/4/11 19:50
   */
  @ApiLog("API对接恒脑任务手动执行")
  @GetMapping("/hengnaoJob/exec")
  public ApiResponse<HashMap<String, Object>> execHengnaoJob() {
    this.hengnaoService.autoExecHengnaoJob(null);
    HashMap<String, Object> execResult = new HashMap<>();
    execResult.put("execResult", "执行成功");
    return ApiResponse.success(execResult);
  }

  @ApiLog("API对接恒脑任务自定义手动执行接口")
  @GetMapping("/hengnaoJob/exec/{jobName}")
  public ApiResponse<HashMap<String, Object>> autoExecHengnaoCustomJob(@PathVariable String jobName) {
    this.hengnaoService.autoExecHengnaoJob(jobName);
    HashMap<String, Object> execResult = new HashMap<>();
    execResult.put("execResult", "执行成功");
    return ApiResponse.success(execResult);
  }

}
