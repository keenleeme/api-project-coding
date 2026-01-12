package com.dbappsecurity.aas.module.datatag.controller;

import com.alibaba.fastjson.JSONObject;
import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.file.FileUploadDTO;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.module.datatag.entity.DataTagBusinessBO;
import com.dbappsecurity.aas.module.datatag.entity.DataTagBusinessQuery;
import com.dbappsecurity.aas.module.datatag.entity.DataTagBusinessVO;
import com.dbappsecurity.aas.module.datatag.service.DataTagBusinessService;
import java.util.ArrayList;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 业务数据标签表 前端控制器
 *
 * @author zhen.li
 * @createTime 2024/07/18 20:31:00
 */
@RestController
@RequestMapping("/api/dataTagBusiness")
public class DataTagBusinessController {

  /**
   * 业务数据标签表 服务
   */
  private final DataTagBusinessService dataTagBusinessService;

  public DataTagBusinessController(DataTagBusinessService dataTagBusinessService) {
    this.dataTagBusinessService = dataTagBusinessService;
  }

  /**
   * 查询业务数据标签列表
   *
   * @param query 业务数据标签查询对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<Pages < DataTagBusinessVO>>
   *
   * @author zhen.li
   * @date 2024/7/19 9:35
   */
  @ApiLog("查询业务数据标签列表")
  @PostMapping("/query")
  public ApiResponse<Pages<DataTagBusinessVO>> getDataTagBusinessList(
      @RequestBody @Validated DataTagBusinessQuery query) {
    return ApiResponse.success(dataTagBusinessService.getDataTagBusinessList(query));
  }

  /**
   * 新增业务数据标签
   *
   * @param dataTagBusiness 业务数据标签业务对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.datatag.entity.DataTagBusinessVO>
   *
   * @author zhen.li
   * @date 2024/7/19 11:18
   */
  @ApiLog("新增业务数据标签")
  @PostMapping
  public ApiResponse<DataTagBusinessVO> insertDataTagBusiness(
      @RequestBody @Validated DataTagBusinessBO dataTagBusiness) {
    return ApiResponse.success(dataTagBusinessService.insertDataTagBusiness(dataTagBusiness));
  }

  /**
   * 修改业务数据标签
   *
   * @param dataTagBusiness 业务数据标签业务对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.datatag.entity.DataTagBusinessVO>
   *
   * @author zhen.li
   * @date 2024/7/19 11:19
   */
  @ApiLog("修改业务数据标签")
  @PutMapping
  public ApiResponse<DataTagBusinessVO> updateDataTagBusiness(
      @RequestBody @Validated DataTagBusinessBO dataTagBusiness) {
    return ApiResponse.success(dataTagBusinessService.updateDataTagBusiness(dataTagBusiness));
  }

  /**
   * 修改业务数据标签状态
   *
   * @param dataTagBusiness 业务数据标签业务对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList < com.dbappsecurity.aas.module.datatag.entity.DataTagBusinessVO>>
   *
   * @author zhen.li
   * @date 2024/7/19 11:19
   */
  @ApiLog("修改业务数据标签状态")
  @PutMapping("/status")
  public ApiResponse<ArrayList<DataTagBusinessVO>> updateDataTagBusinessStatus(
      @RequestBody DataTagBusinessBO dataTagBusiness) {
    return ApiResponse.success(dataTagBusinessService.updateDataTagBusinessStatus(dataTagBusiness));
  }

  /**
   * 删除业务数据标签
   *
   * @param dataTagBusinessId 业务数据标签ID
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList < com.dbappsecurity.aas.module.datatag.entity.DataTagBusinessVO>>
   *
   * @author zhen.li
   * @date 2024/7/19 11:19
   */
  @ApiLog("删除业务数据标签")
  @DeleteMapping("/{dataTagBusinessId}")
  public ApiResponse<ArrayList<DataTagBusinessVO>> deleteDataTagBusiness(@PathVariable String dataTagBusinessId) {
    return ApiResponse.success(dataTagBusinessService.deleteDataTagBusiness(dataTagBusinessId));
  }

  /**
   * 导入业务数据标签升级规则
   *
   * @param fileUploadDTO	文件上传接口通用入参
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<com.dbappsecurity.aas.module.datatag.entity.DataTagBusinessVO>>
   *
   * @author zhen.li
   * @date 2024/11/14 20:01
  */
  @ApiLog("导入业务数据标签升级规则")
  @PutMapping("/import")
  public ApiResponse<ArrayList<DataTagBusinessVO>> importDataTagBusinessUpgradeRule(@RequestBody @Validated FileUploadDTO fileUploadDTO) {
    return ApiResponse.success(dataTagBusinessService.importDataTagBusinessUpgradeRule(fileUploadDTO));
  }

  @ApiLog("导出业务数据标签")
  @PostMapping("/export")
  public ApiResponse<JSONObject> exportDataTagBusiness(@RequestBody @Validated DataTagBusinessQuery query) {
    return ApiResponse.success(dataTagBusinessService.exportDataTagBusiness(query));
  }

}

