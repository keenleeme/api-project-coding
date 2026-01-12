package com.dbappsecurity.aas.module.health.check;

import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.log.ApiLog;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 健康检测接口
 *
 * @author spike.wang
 * @ClassName HealthCheckController.java
 * @createTime 2022/5/19 11:19:00
 */
@RestController
@RequestMapping("/api/healthCheck")
public class HealthCheckController {


  /**
   * 健康检测接口，只要这个接口能调通就代表系统可用
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.lang.String> OK - 系统可用
   *
   * @author spike.wang
   * @date 2022/5/19 11:24
   */
  @GetMapping("")
  @ApiLog(value = "健康检测", loggable = false)
  public ApiResponse<String> healthCheck() {
    return ApiResponse.success("OK");
  }


}
