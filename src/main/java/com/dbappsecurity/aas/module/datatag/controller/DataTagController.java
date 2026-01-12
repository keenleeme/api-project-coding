package com.dbappsecurity.aas.module.datatag.controller;


import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.aop.ReturningAdviceKafka;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.common.valid.CreateGroup;
import com.dbappsecurity.aas.common.valid.UpdateGroup;
import com.dbappsecurity.aas.module.datatag.entity.*;
import com.dbappsecurity.aas.module.datatag.entity.*;
import com.dbappsecurity.aas.module.datatag.service.DataTagService;
import com.dbappsecurity.aas.module.policy.behavior.service.PolicyConfHandler;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;

/**
 * 数据标签 前端控制器
 *
 * @author zhen.li
 * @createTime 2022/12/22 15:17:00
 */
@RestController
@RequestMapping("/api/dataTag")
public class DataTagController {

  /**
   * 数据标签 服务
   */
  private final DataTagService dataTagService;

  public DataTagController(DataTagService dataTagService) {
    this.dataTagService = dataTagService;
  }

  /**
   * 获取数据标签列表
   *
   * @param query 数据标签查询条件
   * @return com.dbappsecurity.aas.common.ApiResponse<Pages < DataTagVO>>
   * @author zhen.li
   * @date 2022/12/26 9:21
   */
  @ApiLog("获取数据标签列表")
  @PostMapping("/query")
  public ApiResponse<Pages<DataTagVO>> getDataTagList(@RequestBody DataTagQuery query) {
    return ApiResponse.success(dataTagService.getDataTagList(query));
  }

  /**
   * 获取数据标签分类下拉选择器
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<ArrayList<DataTagCategorySelectVO>>
   * @author zhen.li
   * @date 2022/12/26 14:41
  */
  @ApiLog("获取数据标签分类下拉选择器")
  @GetMapping("/select/category")
  public ApiResponse<ArrayList<DataTagCategorySelectVO>> getDataTagCategorySelect() {
    return ApiResponse.success(dataTagService.getDataTagCategorySelect());
  }

  /**
   * 获取数据标签分级下拉选择器
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<ArrayList<DataTagGradeSelectVO>>
   * @author zhen.li
   * @date 2022/12/26 14:15
  */
  @ApiLog("获取数据标签分级下拉选择器")
  @GetMapping("/select/grade")
  public ApiResponse<ArrayList<DataTagGradeSelectVO>> getDataTagGradeSelect() {
    return ApiResponse.success(dataTagService.getDataTagGradeSelect());
  }

  /**
   * 新增数据标签
   *
   * @param dataTagSaveBO 数据标签新增编辑业务类
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.datatag.entity.DataTagVO>
   * @author zhen.li
   * @date 2022/12/26 11:13
  */
  @ApiLog("新增数据标签")
  @PostMapping
  @ReturningAdviceKafka(handler = PolicyConfHandler.class)
  public ApiResponse<DataTagVO> createDataTag(@RequestBody @Validated(CreateGroup.class) DataTagSaveBO dataTagSaveBO) {
    return ApiResponse.success(dataTagService.createDataTag(dataTagSaveBO));
  }

  /**
   * 修改数据标签
   *
   * @param dataTagSaveBO 数据标签新增编辑业务类
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.datatag.entity.DataTagVO>
   * @author zhen.li
   * @date 2022/12/26 11:13
  */
  @ApiLog("修改数据标签")
  @PutMapping
  @ReturningAdviceKafka(handler = PolicyConfHandler.class)
  public ApiResponse<DataTagVO> updateDataTag(@RequestBody @Validated(UpdateGroup.class) DataTagSaveBO dataTagSaveBO) {
    return ApiResponse.success(dataTagService.updateDataTag(dataTagSaveBO));
  }

  /**
   * 修改数据标签状态
   *
   * @param dataTagUpdateStatusBO 数据标签状态修改业务类
   * @return com.dbappsecurity.aas.common.ApiResponse<ArrayList < DataTagVO>>
   * @author zhen.li
   * @date 2022/12/26 9:55
   */
  @ApiLog("修改数据标签状态")
  @PutMapping("/status")
  @ReturningAdviceKafka(handler = PolicyConfHandler.class)
  public ApiResponse<ArrayList<DataTagVO>> updateDataTagStatus(@RequestBody DataTagUpdateStatusBO dataTagUpdateStatusBO) {
    return ApiResponse.success(dataTagService.updateDataTagStatus(dataTagUpdateStatusBO));
  }

  /**
   * 删除数据标签
   *
   * @param dto	数据标签ID
   * @return com.dbappsecurity.aas.common.ApiResponse<ArrayList<DataTagVO>>
   * @author zhen.li
   * @date 2023/2/9 19:04
  */
  @ApiLog("删除数据标签")
  @DeleteMapping
  @ReturningAdviceKafka(handler = PolicyConfHandler.class)
  public ApiResponse<ArrayList<DataTagVO>> deleteDataTag(@RequestBody @Validated DataTagDelDTO dto) {
    return ApiResponse.success(dataTagService.deleteDataTag(dto.getDataTagId()));
  }

  /**
   * 获取数据标签分类分级模板列表集合
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<ArrayList<DataTagClassificationTemplateVO>>
   * @author zhen.li
   * @date 2022/12/26 15:36
  */
  @ApiLog("获取数据标签分类分级模板列表集合")
  @GetMapping("/select/template")
  public ApiResponse<ArrayList<DataTagClassificationTemplateVO>> getDataTagClassificationTemplateList() {
    return ApiResponse.success(dataTagService.getDataTagClassificationTemplateList());
  }

  /**
   * 获取当前启用的数据标签分类分级模板
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<DataTagClassificationTemplateVO>
   * @author zhen.li
   * @date 2022/12/29 14:13
  */
  @ApiLog("获取当前启用的数据标签分类分级模板")
  @GetMapping("/enable/template")
  public ApiResponse<DataTagClassificationTemplateVO> getEnableDataTagClassificationTemplate() {
    return ApiResponse.success(dataTagService.getEnableDataTagClassificationTemplate());
  }

  /**
   * 获取列表数据标签分级
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<ArrayList<DataTagGradeVO>>
   * @author zhen.li
   * @date 2022/12/26 15:50
  */
  @ApiLog("获取列表数据标签分级")
  @GetMapping("/gradeList")
  public ApiResponse<ArrayList<DataTagGradeVO>> getDataTagGradeList() {
    return ApiResponse.success(dataTagService.getDataTagGradeList());
  }

  /**
   * 新增数据标签分级
   *
   * @param dataTagGradeBO 数据标签分级业务类
   * @return com.dbappsecurity.aas.common.ApiResponse<DataTagGradeVO>
   * @author zhen.li
   * @date 2022/12/26 20:44
  */
  @ApiLog("新增数据标签分级")
  @PostMapping("/grade")
  public ApiResponse<DataTagGradeVO> createDataTagGrade(@RequestBody @Validated(CreateGroup.class) DataTagGradeBO dataTagGradeBO) {
    return ApiResponse.success(dataTagService.createDataTagGrade(dataTagGradeBO));
  }

  /**
   * 修改数据标签分级
   *
   * @param dataTagGradeBO 数据标签分级业务类
   * @return com.dbappsecurity.aas.common.ApiResponse<DataTagGradeVO>
   * @author zhen.li
   * @date 2022/12/26 20:46
  */
  @ApiLog("修改数据标签分级")
  @PutMapping("/grade")
  public ApiResponse<DataTagGradeVO> updateDataTagGrade(@RequestBody @Validated(UpdateGroup.class) DataTagGradeBO dataTagGradeBO) {
    return ApiResponse.success(dataTagService.updateDataTagGrade(dataTagGradeBO));
  }

  /**
   * 删除数据标签分级
   *
   * @param dto 数据标签分级ID
   * @return com.dbappsecurity.aas.common.ApiResponse<DataTagGradeVO>
   * @author zhen.li
   * @date 2022/12/26 20:48
  */
  @ApiLog("删除数据标签分级")
  @DeleteMapping("/grade")
  public ApiResponse<DataTagGradeVO> deleteDataTagGrade(@RequestBody @Validated DataTagGradeDelDTO dto) {
    return ApiResponse.success(dataTagService.deleteDataTagGrade(dto.getDataTagGradeId()));
  }

  /**
   * 修改数据标签分类分级模板
   *
   * @param dataTagClassificationTemplate	数据标签分类分级模板ID
   * @return com.dbappsecurity.aas.common.ApiResponse<DataTagClassificationTemplateVO>
   * @author zhen.li
   * @date 2022/12/27 15:28
  */
  @ApiLog("修改数据标签分类分级模板")
  @PutMapping("/template")
  @ReturningAdviceKafka(handler = PolicyConfHandler.class)
  public ApiResponse<DataTagClassificationTemplateVO> updateClassificationTemplate(@RequestBody @Validated DataTagClassificationTemplateBO dataTagClassificationTemplate) {
    return ApiResponse.success(dataTagService.updateClassificationTemplate(dataTagClassificationTemplate.getDataTagClassificationTemplateId()));
  }

  /**
   * 校验测试用例
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.datatag.entity.DataTagCheckResultVO>
   * @throws
   * @author stream.shen
   * @date 2024/3/5 21:21
  */
  @ApiLog("校验测试用例")
  @PostMapping("/testCase")
  public ApiResponse<DataTagCheckResultVO> checkTestCase(@RequestBody @Validated(DataTagTestCheckGroup.class) DataTagSaveBO dataTagSaveBO){
    return ApiResponse.success(dataTagService.checkTestCase(dataTagSaveBO));
  }

  /***
   * 通过接口查询API审计存储的数据去重条数，入参支持数据标签
   *
   * @param dto
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.datatag.entity.DataTagNoRepeatDataVolumeVO>
   * @throws
   * @author dylan.zhang1
   * @date 2025/11/21 15:20
  */
  @ApiLog("通过接口查询API审计存储的数据去重条数")
  @PostMapping("/noRepeat/dataVolume")
  public ApiResponse<DataTagNoRepeatDataVolumeVO> getDataTagNoRepeatDataVolume(@RequestBody @Validated DataTagNoRepeatDataVolumeDTO dto){
    return ApiResponse.success(dataTagService.getDataTagNoRepeatDataVolume(dto));
  }

}

