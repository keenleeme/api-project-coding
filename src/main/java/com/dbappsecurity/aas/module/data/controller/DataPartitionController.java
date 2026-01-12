package com.dbappsecurity.aas.module.data.controller;


import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.module.data.entity.DataPartition;
import com.dbappsecurity.aas.module.data.entity.DataPartitionQueryDTO;
import com.dbappsecurity.aas.module.data.service.DataPartitionService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 数据分区 前端控制器
 *
 * @author spike.wang
 * @createTime 2022/07/21 22:04:00
 */
@RestController
@RequestMapping("/api/data/partition")
public class DataPartitionController {

  /**
   * 数据分区 服务
   */
  private final DataPartitionService dataPartitionService;

  public DataPartitionController(DataPartitionService dataPartitionService) {
    this.dataPartitionService = dataPartitionService;
  }


  /**
   * 获取数据分区列表
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.baomidou.mybatisplus.extension.plugins.pagination.Page < com.dbappsecurity.aas.module.data.entity.DataPartition>>
   * 数据分区列表
   *
   * @author spike.wang
   * @date 2022/7/25 10:34
   */
  @ApiLog("获取数据分区列表")
  @PostMapping("/query")
  public ApiResponse<Pages<DataPartition>> queryPage(@RequestBody DataPartitionQueryDTO dataPartitionQueryDTO) {
    return ApiResponse.success(this.dataPartitionService.queryPage(dataPartitionQueryDTO));
  }

}

