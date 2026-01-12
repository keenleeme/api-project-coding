package com.dbappsecurity.aas.module.resources.controller;


import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.module.resources.service.ResAppHashKeyRelationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 应用哈希值与应用ID的管理关系表 前端控制器
 *
 * @author zhen.li
 * @createTime 2025/07/04 14:54:00
 */
@RestController
@RequestMapping("/api/resAppHashKeyRelation")
public class ResAppHashKeyRelationController {

  /**
   * 应用哈希值与应用ID的管理关系表 服务
   */
  private final ResAppHashKeyRelationService resAppHashKeyRelationService;

  public ResAppHashKeyRelationController(ResAppHashKeyRelationService resAppHashKeyRelationService) {
    this.resAppHashKeyRelationService = resAppHashKeyRelationService;
  }

  @ApiLog("查询应用哈希值与应用ID的对应关系")
  @GetMapping("/query")
  public ApiResponse<String> queryResAppHashKeyRelation() {
    this.resAppHashKeyRelationService.getAppHashKeyRelationList();
    return ApiResponse.success("查询成功");
  }
}

