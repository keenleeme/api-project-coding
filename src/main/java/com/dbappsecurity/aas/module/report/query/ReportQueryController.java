package com.dbappsecurity.aas.module.report.query;

import com.alibaba.fastjson.JSONObject;
import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.module.report.query.data.ResAccountAccessApiReportQueryService;
import com.dbappsecurity.aas.module.report.query.data.ResAccountReportQueryService;
import com.dbappsecurity.aas.module.report.query.data.ResApiDataSecurityReportQueryService;
import com.dbappsecurity.aas.module.report.query.data.ResApiSingleReportQueryService;
import com.dbappsecurity.aas.module.report.query.entity.ReportQueryDTO;
import com.dbappsecurity.aas.module.report.query.entity.ReportResAppApiRiskPolicyVO;
import com.dbappsecurity.aas.module.report.query.entity.ReportResultVO;
import com.dbappsecurity.aas.module.report.query.entity.ResAccountAccessApiQuery;
import com.dbappsecurity.aas.module.report.query.entity.ResAccountAccessApiRelatedInfoQuery;
import com.dbappsecurity.aas.module.report.query.entity.ResAccountAccessApiVO;
import com.dbappsecurity.aas.module.report.query.entity.ResAccountRiskBehaviorQuery;
import com.dbappsecurity.aas.module.report.query.entity.ResAccountRiskBehaviorVO;
import com.dbappsecurity.aas.module.report.query.entity.ResAccountRiskQuery;
import com.dbappsecurity.aas.module.report.query.entity.ResAccountRiskVO;
import com.dbappsecurity.aas.module.report.query.entity.ResApiRiskPolicyQuery;
import com.dbappsecurity.aas.module.report.query.entity.ResApiRiskPolicyVO;
import com.dbappsecurity.aas.module.report.query.entity.ResAppApiRiskPolicyQuery;
import com.dbappsecurity.aas.module.report.query.entity.ResAppRiskAppQuery;
import com.dbappsecurity.aas.module.report.query.entity.ResAppRiskAppVO;
import com.dbappsecurity.aas.module.report.query.service.ReportQueryService;
import java.util.ArrayList;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 报表查询controller
 *
 * @author spike.wang
 * @ClassName ReportQueryController.java
 * @createTime 2022/6/20 10:46:00
 */
@Slf4j
@RestController
@RequestMapping("/api/reportData")
public class ReportQueryController {

  private final ReportQueryService reportQueryService;
  private final ResApiDataSecurityReportQueryService resApiDataSecurityReportQueryService;
  private final ResApiSingleReportQueryService resApiSingleReportQueryService;
  private final ResAccountReportQueryService resAccountReportQueryService;
  private final ResAccountAccessApiReportQueryService resAccountAccessApiReportQueryService;

  public ReportQueryController(ReportQueryService reportQueryService,
      ResApiDataSecurityReportQueryService resApiDataSecurityReportQueryService,
      ResApiSingleReportQueryService resApiSingleReportQueryService,
      ResAccountReportQueryService resAccountReportQueryService,
      ResAccountAccessApiReportQueryService resAccountAccessApiReportQueryService) {
    this.reportQueryService = reportQueryService;
    this.resApiSingleReportQueryService = resApiSingleReportQueryService;
    this.resApiDataSecurityReportQueryService = resApiDataSecurityReportQueryService;
    this.resAccountReportQueryService = resAccountReportQueryService;
    this.resAccountAccessApiReportQueryService = resAccountAccessApiReportQueryService;
  }

  @ApiLog("获取报表数据")
  @GetMapping
  public ApiResponse<ReportResultVO> getReportData(ReportQueryDTO reportQueryDTO) {
    reportQueryDTO.validParams();
    return ApiResponse.success(reportQueryService.getReport(reportQueryDTO));
  }

  /**
   * 资产风险情况分析-脆弱性清单(API) 分页查询 - DescribeReportResAppApiRiskPolicyList
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.common.Pages<com.dbappsecurity.aas.module.report.query.entity.ReportResAppApiRiskPolicyVO>>
   * @author stream.shen
   * @date 2023/3/17 11:40
  */
  @ApiLog("资产风险情况分析-脆弱性清单(API) 分页查询")
  @PostMapping("/page/resAppApiRiskPolicyList")
  public ApiResponse<Pages<ReportResAppApiRiskPolicyVO>> resAppApiRiskPolicyList(@RequestBody @Validated ResAppApiRiskPolicyQuery query){
    return ApiResponse.success(this.resApiDataSecurityReportQueryService.resAppApiRiskPolicyList(query));
  }

/**
 * 资产基本情况分析-应用清单风险API列表查询(以风险API数量排序) - DescribeReportResAppRiskAppList
 *
 * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.common.Pages<com.dbappsecurity.aas.module.report.query.entity.ResAppRiskAppVO>>
 * @author stream.shen
 * @date 2023/3/17 11:40
*/
  @ApiLog("资产基本情况分析-应用清单风险API列表查询(以风险API数量排序)")
  @PostMapping("/page/resAppRiskAppList")
  public ApiResponse<Pages<ResAppRiskAppVO>> resAppRiskAppList(@RequestBody @Validated ResAppRiskAppQuery query){
    return ApiResponse.success(this.resApiDataSecurityReportQueryService.resAppRiskAppList(query));
  }

  /**
   * 获取API脆弱性风险清单
   *
   * @param query 查询条件对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.common.Pages <
      * ResApiRiskPolicyVO>>
   *
   * @author zhen.li
   * @date 2023/3/20 14:31
   */
  @ApiLog("获取API脆弱性风险清单")
  @PostMapping("/page/resApiRiskFragilityList")
  public ApiResponse<Pages<ResApiRiskPolicyVO>> getResApiRiskFragilityList(
      @RequestBody @Validated ResApiRiskPolicyQuery query) {
    return ApiResponse.success(resApiSingleReportQueryService.getResApiRiskFragilityList(query));
  }

  /**
   * 获取账号清单
   *
   * @param query 查询条件对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.common.Pages < com.dbappsecurity.aas.module.report.query.entity.ResAccountRiskVO>>
   *
   * @author zhen.li
   * @date 2023/3/21 16:43
   */
  @ApiLog("获取账号清单")
  @PostMapping("/page/resAccountRiskList")
  public ApiResponse<Pages<ResAccountRiskVO>> getResAccountRiskList(
      @RequestBody @Validated ResAccountRiskQuery query) {
    return ApiResponse.success(resAccountReportQueryService.getResAccountRiskList(query));
  }

  /**
   * 获取行为清单
   *
   * @param query 查询条件对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.common.Pages < com.dbappsecurity.aas.module.report.query.entity.ResAccountRiskBehaviorVO>>
   *
   * @author zhen.li
   * @date 2023/3/22 10:33
   */
  @ApiLog("获取行为清单")
  @PostMapping("/page/resAccountRiskBehaviorList")
  public ApiResponse<Pages<ResAccountRiskBehaviorVO>> getResAccountRiskBehaviorList(
      @RequestBody @Validated ResAccountRiskBehaviorQuery query) {
    return ApiResponse.success(resAccountReportQueryService.getResAccountRiskBehaviorList(query));
  }

  @ApiLog("获取账号访问API次数列表")
  @PostMapping("/page/accountAccessApiNumList")
  public ApiResponse<Pages<ResAccountAccessApiVO>> getResAccountAccessApiNumList(
      @RequestBody @Validated ResAccountAccessApiQuery query) {
    return ApiResponse.success(resAccountAccessApiReportQueryService.getResAccountAccessApiTimesList(query));
  }

  @ApiLog("获取账号访问API次数关联信息")
  @PostMapping("/page/accountAccessApiRelatedInfo")
  public ApiResponse<ArrayList<ResAccountAccessApiVO>> getResAccountAccessApiRelatedInfo(
      @RequestBody @Validated ResAccountAccessApiRelatedInfoQuery query) {
    return ApiResponse.success(resAccountAccessApiReportQueryService.getResAccountAccessApiRelatedInfo(query));
  }

  @ApiLog("导出账号访问API次数列表")
  @PostMapping("/page/exportAccountAccessApiNumList")
  public ApiResponse<JSONObject> exportResAccountAccessApiTimesList(
      @RequestBody ResAccountAccessApiQuery query) {
    return ApiResponse.success(resAccountAccessApiReportQueryService.exportResAccountAccessApiTimesList(query));
  }

}
