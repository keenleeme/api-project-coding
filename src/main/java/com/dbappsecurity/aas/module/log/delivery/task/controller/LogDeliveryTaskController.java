package com.dbappsecurity.aas.module.log.delivery.task.controller;


import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.common.valid.CreateGroup;
import com.dbappsecurity.aas.common.valid.UpdateGroup;
import com.dbappsecurity.aas.module.log.delivery.task.entity.LogDeliveryTaskBO;
import com.dbappsecurity.aas.module.log.delivery.task.entity.LogDeliveryTaskDelDTO;
import com.dbappsecurity.aas.module.log.delivery.task.entity.LogDeliveryTaskQuery;
import com.dbappsecurity.aas.module.log.delivery.task.entity.LogDeliveryTaskVO;
import com.dbappsecurity.aas.module.log.delivery.task.service.LogDeliveryTaskService;
import java.util.ArrayList;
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
 * 日志外送任务 前端控制器
 *
 * @author stream.shen
 * @createTime 2022/05/26 20:13:00
 */
@RestController
@RequestMapping("/api/logDelivery/task")
public class LogDeliveryTaskController {

  /**
   * 日志外送任务 服务
   */
  private final LogDeliveryTaskService logDeliveryTaskService;

  public LogDeliveryTaskController(LogDeliveryTaskService logDeliveryTaskService) {
    this.logDeliveryTaskService = logDeliveryTaskService;
  }

  /**
   * 新增日志外送任务
   *
   * @param logDeliveryTask 新增日志外送任务实体对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.log.delivery.task.entity.LogDeliveryTask>
   *
   * @author stream.shen
   * @date 2022/5/27 10:27
   */
  @ApiLog("新增日志外送任务")
  @PostMapping
  public ApiResponse<LogDeliveryTaskBO> addLogDeliveryTask(
      @RequestBody @Validated(CreateGroup.class) LogDeliveryTaskBO logDeliveryTask) {
    return ApiResponse.success(logDeliveryTaskService.addLogDeliveryTask(logDeliveryTask));
  }

  /**
   * 修改日志外送任务
   *
   * @param logDeliveryTask 修改日志外送任务实体对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.log.delivery.task.entity.LogDeliveryTask>
   *
   * @author stream.shen
   * @date 2022/5/27 10:27
   */
  @ApiLog("修改日志外送任务")
  @PutMapping
  public ApiResponse<LogDeliveryTaskBO> updateLogDeliveryTask(
      @RequestBody @Validated(UpdateGroup.class) LogDeliveryTaskBO logDeliveryTask) {
    return ApiResponse.success(logDeliveryTaskService.updateLogDeliveryTask(logDeliveryTask));
  }

  /**
   * 查询日志外送任务列表
   *
   * @param logDeliveryTask 日志外送任务查询条件对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.common.Pages < com.dbappsecurity.aas.module.log.delivery.task.entity.LogDeliveryTaskVO>>
   *
   * @author stream.shen
   * @date 2022/5/27 10:27
   */
  @ApiLog("查询日志外送任务列表")
  @PostMapping("/query")
  public ApiResponse<Pages<LogDeliveryTaskVO>> getLogDeliveryTaskPages(
      @RequestBody @Validated LogDeliveryTaskQuery logDeliveryTask) {
    return ApiResponse.success(logDeliveryTaskService.getLogDeliveryTaskPages(logDeliveryTask));
  }

  /**
   * 获取单个日志外送任务
   *
   * @param logDeliveryTaskId 日志外送任务ID
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.log.delivery.task.entity.LogDeliveryTaskVO>
   *
   * @author stream.shen
   * @date 2022/5/27 10:27
   */
  @ApiLog("获取单个日志外送任务")
  @GetMapping("/{logDeliveryTaskId}")
  public ApiResponse<LogDeliveryTaskVO> getLogDeliveryTask(@PathVariable Long logDeliveryTaskId) {
    return ApiResponse.success(logDeliveryTaskService.getLogDeliveryTask(logDeliveryTaskId));
  }

  /**
   * 删除日志外送任务
   *
   * @param dto 日志外送任务ID，多个ID之间用逗号(,)间隔
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList < com.dbappsecurity.aas.module.log.delivery.task.entity.LogDeliveryTaskVO>>
   *
   * @author stream.shen
   * @date 2022/5/27 10:27
   */
  @ApiLog("删除日志外送任务")
  @DeleteMapping
  public ApiResponse<ArrayList<LogDeliveryTaskVO>> delete(@RequestBody LogDeliveryTaskDelDTO dto) {
    return ApiResponse.success(logDeliveryTaskService.delete(dto.getLogDeliveryTaskId()));
  }

}

