package com.dbappsecurity.aas.module.fake;

import com.alibaba.fastjson2.JSONArray;
import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.log.ApiLog;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 假数据、假接口，只为解决各种兼容性问题
 *
 * @author spike.wang
 * @ClassName FakeController.java
 * @createTime 2023/11/14 16:39:00
 */
@RestController
public class FakeController {


  /**
   * 模拟数审的获取系统配置接口，用于屏蔽eng_recv调用系统配置查询接口导致的404报错。eng_recv从数审迁移过来，会有接口调用
   *
   * @author spike.wang
   * @date 2024/1/18 20:24
   */
  @ApiLog(value = "模拟数审的获取系统配置接口", loggable = false)
  @GetMapping("/audit/systemConfig")
  public ApiResponse<JSONArray> systemConfig() {
    return ApiResponse.success(new JSONArray());
  }


  /**
   * 模拟数审的刷新Agent与资产绑定关系接口，用于屏蔽eng_recv调用系统配置查询接口导致的404报错。eng_recv从数审迁移过来，会有接口调用
   *
   * @author spike.wang
   * @date 2024/11/11 19:35
   */
  @ApiLog(value = "刷新Agent与资产绑定关系", loggable = false)
  @PostMapping("/audit/agent/count")
  public ApiResponse<String> agentCount() {
    return ApiResponse.success("");
  }

}
