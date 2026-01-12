package com.dbappsecurity.aas.module.time;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.RuntimeUtil;
import cn.hutool.system.oshi.OshiUtil;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 系统时间业务逻辑层
 *
 * @author stream.shen
 * @ClassName TimeService.java
 * @createTime 2022/6/8 17:18:00
 */
@Slf4j
@Service
public class TimeService {

  /**
   * 系统时间查询
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.time.TimeDto> 系统时间传输对象
   *
   * @author stream.shen
   * @date 2022/6/8 17:26
   */
  public TimeDto getSysTime() {
    return new TimeDto(DateUtil.current());
  }

  /**
   * 系统时间修改
   *
   * @param timeDto 系统时间传输对象
   *
   * @return com.dbappsecurity.aas.module.time.TimeDto 系统时间传输对象
   *
   * @author stream.shen
   * @date 2022/6/8 18:00
   */
  public TimeDto setSysTime(TimeDto timeDto) {
    String commandTemplate = "sudo /bin/date +%s -s @{} && sudo /sbin/hwclock -w";
    String command1 = CharSequenceUtil.format(commandTemplate, timeDto.getCurrentTime() / 1000);
    log.debug("指定修改系统时间指令为：{}", command1);
    long runBeforeTime = System.currentTimeMillis();
    String result = RuntimeUtil.execForStr("sh", "-c", command1);
    long runAfterTime = System.currentTimeMillis();
    log.debug("指令执行结果为：{}", result);
    if (CharSequenceUtil.containsAny(result, "/bin/date", "/sbin/hwclock")) {
      log.error("系统时间修改失败：{}", result);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.OPERATION_NOT_EXECUTABLE);
    }
    long timeDiff = runAfterTime - runBeforeTime;
    if (Math.abs(timeDiff) > 10_000L) {
      log.info("系统时间修改导致的时间差为{}毫秒，发生跳变，需要重启服务", timeDiff);
      //暂时先这样写死，后面再看看如何调整这一块，让检测重启与接口逻辑分离
      String runResult = RuntimeUtil.execForStr("systemd-run", "/aas/srv/sh_script/time_change_callback.sh");
      log.info(runResult);
    }
    return timeDto;
  }

  /**
   * 获取系统运行时间
   *
   * @return java.lang.Long 系统运行时间(秒)
   *
   * @author ning.liu
   * @date 2022/7/6 13:48 
  */
  public Long getSystemUptime() {
    Long systemUptime = OshiUtil.getOs().getSystemUptime();
    return systemUptime;
  }

}

