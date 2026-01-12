package com.dbappsecurity.aas.module.schedule.controller;


import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.common.valid.CreateGroup;
import com.dbappsecurity.aas.common.valid.UpdateGroup;
import com.dbappsecurity.aas.module.schedule.entity.ScheduleJobBO;
import com.dbappsecurity.aas.module.schedule.entity.ScheduleJobQuery;
import com.dbappsecurity.aas.module.schedule.entity.ScheduleJobVO;
import com.dbappsecurity.aas.module.schedule.service.ScheduleJobService;
import java.util.ArrayList;
import java.util.Set;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


/**
 * 定时任务表 前端控制器
 *
 * @author stream.shen
 * @createTime 2023/02/21 16:32:00
 */
@RestController
@RequestMapping("/api/scheduleJob")
public class ScheduleJobController {

  /**
   * 定时任务表 服务
   */
  private final ScheduleJobService scheduleJobService;

  public ScheduleJobController(ScheduleJobService scheduleJobService) {
    this.scheduleJobService = scheduleJobService;
  }

  /**
   * 新增定时任务表
   *
   * @param scheduleJob 新增定时任务表实体对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.schedule.entity.ScheduleJob>
   *
   * @author stream.shen
   * @date 2023/02/21 16:32:00
   */
  @ApiLog("新增定时任务表")
  @PostMapping
  public ApiResponse<ScheduleJobBO> addScheduleJob(
      @RequestBody @Validated(CreateGroup.class) ScheduleJobBO scheduleJob) {
    return ApiResponse.success(scheduleJobService.addScheduleJob(scheduleJob));
  }

  /**
   * 修改定时任务表
   *
   * @param scheduleJob 修改定时任务表实体对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.schedule.entity.ScheduleJob>
   *
   * @author stream.shen
   * @date 2023/02/21 16:32:00
   */
  @ApiLog("修改定时任务表")
  @PutMapping
  public ApiResponse<ScheduleJobBO> updateScheduleJob(
      @RequestBody @Validated(UpdateGroup.class) ScheduleJobBO scheduleJob) {
    return ApiResponse.success(scheduleJobService.updateScheduleJob(scheduleJob));
  }

  /**
   * 查询定时任务表列表
   *
   * @param scheduleJob 定时任务表查询条件对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.common.Pages < com.dbappsecurity.aas.module.schedule.entity.ScheduleJobVO>>
   *
   * @author stream.shen
   * @date 2023/02/21 16:32:00
   */
  @ApiLog("查询定时任务表列表")
  @PostMapping("/query")
  public ApiResponse<Pages<ScheduleJobVO>> getScheduleJobPages(@RequestBody @Validated ScheduleJobQuery scheduleJob) {
    return ApiResponse.success(scheduleJobService.getScheduleJobPages(scheduleJob));
  }

  /**
   * 获取单个定时任务表
   *
   * @param scheduleJobId 定时任务表ID
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.schedule.entity.ScheduleJobVO>
   *
   * @author stream.shen
   * @date 2023/02/21 16:32:00
   */
  @ApiLog("获取单个定时任务表")
  @GetMapping("/{scheduleJobId}")
  public ApiResponse<ScheduleJobVO> getScheduleJob(@PathVariable Long scheduleJobId) {
    return ApiResponse.success(scheduleJobService.getScheduleJob(scheduleJobId));
  }

  /**
   * 删除定时任务表
   *
   * @param scheduleJobId 定时任务表ID，多个ID之间用逗号(,)间隔
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList < com.dbappsecurity.aas.module.schedule.entity.ScheduleJobVO>>
   *
   * @author stream.shen
   * @date 2023/02/21 16:32:00
   */
  @ApiLog("删除定时任务表")
  @DeleteMapping
  public ApiResponse<ArrayList<ScheduleJobVO>> delete(@RequestParam Set<Long> scheduleJobId) {
    return ApiResponse.success(scheduleJobService.delete(scheduleJobId));
  }

  /**
   * 启动
   *
   * @param key	定时任务bean名称
   * @return com.dbappsecurity.aas.common.ApiResponse<java.lang.Boolean>
   * @throws
   * @author stream.shen
   * @date 2023/11/9 17:12
  */
  @GetMapping("/start/{key}")
  public ApiResponse<Boolean> startScheduleJob(@PathVariable("key") String key) {
    return ApiResponse.success(scheduleJobService.startScheduleJob(key));
  }

  /**
   * 停止
   *
   * @param key	定时任务bean名称
   * @param mayInterruptRunning	是否立即中断定时任务标识：true-立即中断 false-不立即中断(已经运行的定时任务继续执行)
   * @return com.dbappsecurity.aas.common.ApiResponse<java.lang.Boolean>
   * @throws
   * @author stream.shen
   * @date 2023/11/9 17:12
  */
  @GetMapping("/stop/{key}")
  public ApiResponse<Boolean> stopScheduleJob(@PathVariable("key") String key,@RequestParam(required = false) Boolean mayInterruptRunning) {
    return ApiResponse.success(scheduleJobService.stopScheduleJob(key,mayInterruptRunning));
  }

  /**
   * 重启
   *
   * @param key	定时任务bean名称
   * @param mayInterruptRunning	是否立即中断定时任务标识：true-立即中断 false-不立即中断(已经运行的定时任务继续执行)
   * @return com.dbappsecurity.aas.common.ApiResponse<java.lang.Boolean>
   * @throws
   * @author stream.shen
   * @date 2023/11/9 17:11
  */
  @GetMapping("/restart/{key}")
  public ApiResponse<Boolean> restartScheduleJob(@PathVariable("key") String key,@RequestParam(required = false) Boolean mayInterruptRunning) {
    return ApiResponse.success(scheduleJobService.restartScheduleJob(key,mayInterruptRunning));
  }

}

