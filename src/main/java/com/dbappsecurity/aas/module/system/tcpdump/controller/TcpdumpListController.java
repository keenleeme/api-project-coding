package com.dbappsecurity.aas.module.system.tcpdump.controller;

import com.alibaba.fastjson.JSONObject;
import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.module.system.tcpdump.entity.TcpdumpList;
import com.dbappsecurity.aas.module.system.tcpdump.entity.TcpdumpListBO;
import com.dbappsecurity.aas.module.system.tcpdump.entity.TcpdumpListQuery;
import com.dbappsecurity.aas.module.system.tcpdump.entity.TcpdumpListVo;
import com.dbappsecurity.aas.module.system.tcpdump.service.TcpdumpListService;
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
 * 前端控制器
 *
 * @author zhen.li
 * @createTime 2025/9/18 20:15
 */
@RestController
@RequestMapping("/api/tcpdump")
public class TcpdumpListController {

  private final TcpdumpListService tcpdumpListService;

  public TcpdumpListController(TcpdumpListService tcpdumpListService) {
    this.tcpdumpListService = tcpdumpListService;
  }

  /**
   * 查询tcpdump抓包任务列表接口
   *
   * @param tcpdumpListQuery 查询条件
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.common.Pages < com.dbappsecurity.aas.module.system.tcpdump.entity.TcpdumpListVo>>
   *
   * @author zhen.li
   * @date 2025/9/22 20:02
   */
  @ApiLog("查询tcpdump抓包任务列表接口")
  @PostMapping("/query")
  public ApiResponse<Pages<TcpdumpListVo>> getTcpdumpFileList(
      @RequestBody @Validated TcpdumpListQuery tcpdumpListQuery) {
    return ApiResponse.success(tcpdumpListService.getTcpdumpList(tcpdumpListQuery));
  }

  /**
   * 创建tcpdump抓包任务接口
   *
   * @param tcpdumpBo tcpdump抓包业务类
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.lang.String>
   *
   * @author zhen.li
   * @date 2025/9/22 20:03
   */
  @ApiLog("创建tcpdump抓包任务接口")
  @PostMapping
  public ApiResponse<String> createTcpdumpTask(@RequestBody @Validated TcpdumpListBO tcpdumpBo) {
    tcpdumpListService.createTcpdumpTask(tcpdumpBo);
    return ApiResponse.success("创建tcpdump抓包任务成功");
  }

  /**
   * 删除tcpdump抓包任务接口
   *
   * @param tcpdumpListId tcpdump抓包主键ID
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.lang.String>
   *
   * @author zhen.li
   * @date 2025/9/22 20:03
   */
  @ApiLog("删除tcpdump抓包任务接口")
  @DeleteMapping("/{tcpdumpListId}")
  public ApiResponse<String> deleteTcpdumpFile(@PathVariable String tcpdumpListId) {
    tcpdumpListService.deleteTcpdumpFile(tcpdumpListId);
    return ApiResponse.success("删除tcpdump抓包任务成功");
  }

  /**
   * 更新tcpdump抓包任务接口
   *
   * @param tcpdumpList tcpdump抓包业务类
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.lang.String>
   *
   * @author zhen.li
   * @date 2025/9/22 20:04
   */
  @ApiLog("更新tcpdump抓包任务接口")
  @PutMapping
  public ApiResponse<String> updateTcpdumpTask(@RequestBody TcpdumpList tcpdumpList) {
    tcpdumpListService.updateTcpdumpTask(tcpdumpList);
    return ApiResponse.success("更新tcpdump抓包任务接口");
  }

  /**
   * 停止tcpdump抓包任务接口
   *
   * @param tcpdumpListId tcpdump抓包主键ID
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.lang.String>
   *
   * @author zhen.li
   * @date 2025/9/22 20:04
   */
  @ApiLog("停止tcpdump抓包任务接口")
  @PostMapping("/stop/{tcpdumpListId}")
  public ApiResponse<String> stopTcpdumpTask(@PathVariable String tcpdumpListId) {
    tcpdumpListService.stopTcpdumpTask(tcpdumpListId);
    return ApiResponse.success("停止tcpdump抓包任务接口");
  }

  /**
   * 下载tcpdump抓包文件接口
   *
   * @param tcpdumpListId	tcpdump抓包主键ID
   * @return com.dbappsecurity.aas.common.ApiResponse<com.alibaba.fastjson.JSONObject>
   *
   * @author zhen.li
   * @date 2025/9/23 11:16
  */
  @ApiLog("下载tcpdump抓包文件接口")
  @GetMapping("/download/{tcpdumpListId}")
  public ApiResponse<JSONObject> downloadTcpdumpFile(@PathVariable String tcpdumpListId) {
    return ApiResponse.success(tcpdumpListService.downloadTcpdumpFile(tcpdumpListId));
  }

}

