package com.dbappsecurity.aas.module.time;

import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.log.ApiLog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 系统时间前端控制器
 *
 * @author stream.shen
 * @ClassName TimeController.java
 * @createTime 2022/6/8 17:15:00
 */
@Slf4j
@RestController
@RequestMapping("/api/time")
public class TimeController {

  private final TimeService timeService;

  public TimeController(TimeService timeService) {
    this.timeService = timeService;
  }

  /**
   * 系统时间查询
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.time.TimeDto> 系统时间传输对象
   *
   * @author stream.shen
   * @date 2022/6/8 17:26
   */
  @ApiLog(value = "查询系统时间", loggable = false)
  @GetMapping
  public ApiResponse<TimeDto> getSysTime() {
    return ApiResponse.success(timeService.getSysTime());
  }

  /**
   * 系统时间修改
   *
   * @param timeDto 系统时间传输对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.time.TimeDto> 系统时间传输对象
   *
   * @author stream.shen
   * @date 2022/6/8 17:26
   */
  @ApiLog("修改系统时间")
  @PutMapping
  public ApiResponse<TimeDto> setSysTime(@RequestBody @Validated TimeDto timeDto) {
    return ApiResponse.success(timeService.setSysTime(timeDto));
  }

  /**
   * 查询系统运行时间(秒)
   *
   * @param 	
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.time.SystemUptimeDto>
   *
   * @author ning.liu
   * @date 2022/7/6 14:33 
  */
  @ApiLog("查询系统运行时间(秒)")
  @GetMapping("/upTime")
  public ApiResponse<SystemUptimeDto> getSystemUptime() {
    Long systemUptime = timeService.getSystemUptime();
    SystemUptimeDto dto = new SystemUptimeDto();
    dto.setSystemUptime(systemUptime);
    return ApiResponse.success(dto);
  }

}
