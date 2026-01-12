package com.dbappsecurity.aas.module.resources.controller;


import com.alibaba.fastjson.JSONObject;
import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.SubstepQuery;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.module.resources.entity.RelateAppGroupVO;
import com.dbappsecurity.aas.module.resources.entity.ResFileQuery;
import com.dbappsecurity.aas.module.resources.entity.ResFileVO;
import com.dbappsecurity.aas.module.resources.entity.chart.ReportChart;
import com.dbappsecurity.aas.module.resources.service.ResFileService;
import java.util.ArrayList;
import java.util.LinkedList;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


/**
 * 文件资源 前端控制器
 *
 * @author stream.shen
 * @createTime 2022/06/21 15:22:00
 */
@RestController
@RequestMapping("/api/resFile")
public class ResFileController extends SubstepQuery {

  /**
   * 文件资源 服务
   */
  private final ResFileService resFileService;

  public ResFileController(ResFileService resFileService) {
    this.resFileService = resFileService;
  }

  /**
   * 查询文件资源列表
   *
   * @param resFile 文件资源查询条件对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.common.Pages <
      * com.dbappsecurity.aas.module.resources.entity.ResFileVO>>
   *
   * @author stream.shen
   * @date 2022/06/21 15:22:00
   */
  @ApiLog("查询文件资源列表")
  @PostMapping("/query")
  public ApiResponse<Pages<ResFileVO>> getResFilePages(@RequestBody @Validated ResFileQuery resFile) {
    return ApiResponse.success(resFileService.getResFilePages(resFile));
  }

  /**
   * 查询文件资源列表(用于下拉框查询文件资源)
   *
   * @param resFile	文件资源查询条件对象
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.common.Pages<com.dbappsecurity.aas.module.resources.entity.ResFileVO>>
   * @throws
   * @author stream.shen
   * @date 2023/5/8 16:37
  */
  @ApiLog("查询文件资源列表(用于下拉框查询文件资源)")
  @PostMapping("/query/simple")
  public ApiResponse<Pages<ResFileVO>> getResFileSimplePages(@RequestBody @Validated ResFileQuery resFile){
    return ApiResponse.success(resFileService.getResFileSimplePages(resFile));
  }

  /**
   * 获取单个文件资源
   *
   * @param fileResId 文件资源ID
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<ResFileVO>
   *
   * @author stream.shen
   * @date 2022/06/24 16:42:00
   */
  @ApiLog("获取单个文件资源")
  @GetMapping("/{fileResId}")
  public ApiResponse<ResFileVO> getResFile(@PathVariable Long fileResId) {
    return ApiResponse.success(resFileService.getResFile(fileResId));
  }

  /**
   * 导出文件资源文件
   *
   * @param resFile 文件资源查询条件对象
   * @return com.dbappsecurity.aas.common.ApiResponse<com.alibaba.fastjson.JSONObject>
   * @throws
   * @author stream.shen
   * @date 2022/11/22 14:07
  */
  @ApiLog("导出文件资源文件")
  @PostMapping("/export")
  public ApiResponse<JSONObject> exportResFile(@RequestBody ResFileQuery resFile){
    return ApiResponse.success(resFileService.exportResFile(resFile));
  }

  /**
   * 统计文件类型TOP10
   *
   * @param resFile 文件资源查询条件对象
   * @return com.dbappsecurity.aas.common.ApiResponse<ArrayList<ReportChart>>
   * @author zhen.li
   * @date 2022/11/21 17:30
  */
  @ApiLog("文件类型TOP10")
    @PostMapping("/top10/fileType")
  public ApiResponse<ArrayList<ReportChart>> fileTypeTop10(@RequestBody ResFileQuery resFile) {
    return ApiResponse.success(resFileService.getResFileTypeTop10(resFile));
  }

  /**
   * 应用文件统计TOP10
   *
   * @param resFile 文件资源查询条件对象
   * @return com.dbappsecurity.aas.common.ApiResponse<ReportChart>
   * @author zhen.li
   * @date 2022/11/21 17:33
  */
  @ApiLog("应用文件统计TOP10")
  @PostMapping("/top10/appFile")
  public ApiResponse<ArrayList<ReportChart>> appFileTop10(@RequestBody ResFileQuery resFile) {
    return ApiResponse.success(resFileService.getResFileAppTop10(resFile));
  }

  /**
   * 统计文件敏感数据特征分布
   *
   * @param resFile 文件资源查询条件对象
   * @return com.dbappsecurity.aas.common.ApiResponse<ReportChart>
   * @author zhen.li
   * @date 2022/11/21 17:34
  */
  @ApiLog("文件敏感数据特征分布")
  @PostMapping("/distribution/sensitiveData")
  public ApiResponse<LinkedList<ReportChart>> sensitiveDataDistribution(@RequestBody ResFileQuery resFile) {
    return ApiResponse.success(resFileService.getResFileSensitiveData(resFile));
  }

  /**
   * 获取文件资源文件类型下拉框集合
   *
   * @param resFile
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<java.lang.String>>
   * @throws
   * @author stream.shen
   * @date 2023/2/17 17:43
  */
  @ApiLog("获取文件资源文件类型下拉框集合")
  @PostMapping("/select/fileType")
  public ApiResponse<ArrayList<String>> getResFileFileTypeSelect(@RequestBody ResFileQuery resFile){
    return ApiResponse.success(resFileService.getResFileFileTypeSelect(resFile));
  }

  /**
   * 获取文件资源关联应用分组筛选
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.RelateAppGroupVO>>
   * @throws
   * @author stream.shen
   * @date 2024/8/22 17:51
  */
  @ApiLog("获取文件资源关联应用分组筛选")
  @PostMapping("/group/app")
  public ApiResponse<ArrayList<RelateAppGroupVO>> resFileRelateAppGroup(@RequestBody ResFileQuery resFile){
    return ApiResponse.success(resFileService.resFileRelateAppGroup(resFile));
  }

}

