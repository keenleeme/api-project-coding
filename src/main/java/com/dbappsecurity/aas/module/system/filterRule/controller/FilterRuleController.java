package com.dbappsecurity.aas.module.system.filterRule.controller;

import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.aop.ReturningAdviceKafka;
import com.dbappsecurity.aas.module.system.filterRule.annotation.ResourceFilter;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.common.valid.CreateGroup;
import com.dbappsecurity.aas.common.valid.UpdateGroup;
import com.dbappsecurity.aas.module.system.filterRule.entity.FilterRuleDelDTO;
import com.dbappsecurity.aas.module.system.filterRule.util.ThreadLocalUtil;
import com.dbappsecurity.aas.module.system.filterRule.entity.FilterRuleBO;
import com.dbappsecurity.aas.module.system.filterRule.entity.FilterRuleQuery;
import com.dbappsecurity.aas.module.system.filterRule.entity.FilterRuleVO;
import com.dbappsecurity.aas.module.system.filterRule.handler.FilterRuleHandler;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.dbappsecurity.aas.module.system.filterRule.service.FilterRuleService;

import java.util.ArrayList;

/**
 * 前端控制器
 *
 * @author zhen.li
 * @createTime 2022/09/02 09:37:00
 */
@RestController
@RequestMapping("/api/filterRule")
public class FilterRuleController {

  private static final String FILTER_RULE_CONFIG = "filterRuleConfig";

  /**
   * 服务
   */
  private final FilterRuleService filterRuleService;

  public FilterRuleController(FilterRuleService filterRuleService) {
    this.filterRuleService = filterRuleService;
  }

  /**
   * 获取过滤规则信息
   *
   * @param query 过滤规则分页查询条件
   * @return com.dbappsecurity.aas.common.ApiResponse<Pages < FilterRuleVO>>
   * @author zhen.li
   * @date 2022/9/2 14:31
   */
  @ApiLog("获取过滤规则信息")
  @PostMapping("/query")
  public ApiResponse<Pages<FilterRuleVO>> getFilterRulePages(@RequestBody @Validated FilterRuleQuery query) {
    return ApiResponse.success(filterRuleService.getFilterRulePages(query));
  }

  /**
   * 获取过滤规则详情
   *
   * @param filterRuleId 过滤规则ID
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.system.filterRule.entity.FilterRuleVO>
   * @author zhen.li
   * @date 2023/6/6 19:56
  */
  @ApiLog("获取过滤规则详情")
  @GetMapping("/{filterRuleId}")
  public ApiResponse<FilterRuleVO> getFilterRuleById(@PathVariable String filterRuleId) {
    return ApiResponse.success(filterRuleService.getFilterRuleById(filterRuleId));
  }

  /**
   * 增加过滤规则
   *
   * @param filterRuleBO 过滤规则业务Bean对象
   * @return com.dbappsecurity.aas.common.ApiResponse<FilterRuleBO>
   * @author zhen.li
   * @date 2022/9/2 14:32
   */
  @ApiLog("增加过滤规则")
  @ResourceFilter
  @ReturningAdviceKafka(handler = {FilterRuleHandler.class})
  @PostMapping
  public ApiResponse<FilterRuleBO> addFilterRule(@RequestBody @Validated(CreateGroup.class) FilterRuleBO filterRuleBO) {
    FilterRuleBO filterRule = filterRuleService.addFilterRule(filterRuleBO);
    ThreadLocalUtil.put(FILTER_RULE_CONFIG, filterRuleBO);
    return ApiResponse.success(filterRule);
  }

  /**
   * 修改过滤规则
   *
   * @param filterRuleBO 过滤规则业务Bean对象
   * @return com.dbappsecurity.aas.common.ApiResponse<FilterRuleBO>
   * @author zhen.li
   * @date 2022/9/2 14:33
   */
  @ApiLog("修改过滤规则")
  @ResourceFilter
  @ReturningAdviceKafka(handler = {FilterRuleHandler.class})
  @PutMapping
  public ApiResponse<FilterRuleBO> updateFilterRule(@RequestBody @Validated(UpdateGroup.class) FilterRuleBO filterRuleBO) {
    ThreadLocalUtil.put(FILTER_RULE_CONFIG, filterRuleBO);
    return ApiResponse.success(filterRuleService.updateFilterRule(filterRuleBO));
  }

  /**
   * 修改过滤规则的启用状态
   *
   * @param filterRuleBO 过滤规则业务Bean对象
   * @return com.dbappsecurity.aas.common.ApiResponse<ArrayList < FilterRuleVO>>
   * @throws
   * @author zhen.li
   * @date 2022/9/2 14:59
   */
  @ApiLog("修改过滤规则的启用状态")
  @ResourceFilter
  @ReturningAdviceKafka(handler = {FilterRuleHandler.class})
  @PutMapping("/status")
  public ApiResponse<ArrayList<FilterRuleVO>> updateFilterRuleStatus(@RequestBody FilterRuleBO filterRuleBO) {
    ThreadLocalUtil.put(FILTER_RULE_CONFIG, filterRuleBO);
    return ApiResponse.success(filterRuleService.updateFilterRuleStatus(filterRuleBO));
  }

  /**
   * 删除过滤规则
   *
   * @param dto 过滤规则ID
   * @return com.dbappsecurity.aas.common.ApiResponse<ArrayList < FilterRuleVO>>
   * @author zhen.li
   * @date 2022/9/2 14:33
   */
  @ApiLog("删除过滤规则")
  @ReturningAdviceKafka(handler = {FilterRuleHandler.class})
  @DeleteMapping
  public ApiResponse<ArrayList<FilterRuleVO>> delete(@RequestBody @Validated FilterRuleDelDTO dto) {
    return ApiResponse.success(filterRuleService.deleteFilterRule(dto.getFilterRuleId()));
  }

}

