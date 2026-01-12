package com.dbappsecurity.aas.module.data.controller;


import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.module.data.entity.DataTask;
import com.dbappsecurity.aas.module.data.entity.DataTaskBatchCreateResultVO;
import com.dbappsecurity.aas.module.data.entity.DataTaskQueryDTO;
import com.dbappsecurity.aas.module.data.service.DataTaskService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 数据维护任务 前端控制器
 *
 * @author spike.wang
 * @createTime 2022/07/21 22:04:00
 */
@RestController
@RequestMapping("/api/data/task")
public class DataTaskController {

  /**
   * 数据维护任务 服务
   */
  private final DataTaskService dataTaskService;


  public DataTaskController(DataTaskService dataTaskService) {
    this.dataTaskService = dataTaskService;
  }


  @ApiLog("获取数据维护任务列表分页")
  @PostMapping("/query")
  public ApiResponse<Pages<DataTask>> queryPage(@RequestBody DataTaskQueryDTO dataTaskQueryDTO) {
    return ApiResponse.success(this.dataTaskService.queryPage(dataTaskQueryDTO));
  }


  @ApiLog("创建数据维护任务")
  @PostMapping("")
  public ApiResponse<DataTaskBatchCreateResultVO> addTask(@RequestBody DataTask dataTask) {
    return ApiResponse.success(this.dataTaskService.batchCreateTask(dataTask));
  }


}

