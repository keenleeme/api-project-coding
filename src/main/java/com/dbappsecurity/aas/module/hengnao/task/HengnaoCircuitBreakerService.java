package com.dbappsecurity.aas.module.hengnao.task;

import com.dbappsecurity.aas.module.hengnao.entity.HengnaoDbConfigVO;
import com.dbappsecurity.aas.module.hengnao.service.HengnaoService;
import com.dbappsecurity.aas.module.resources.entity.enums.EnableStatusEnum;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/**
 * 恒脑熔断检测服务
 * 专门负责定时检测熔断恢复条件，避免多个AbstractHengnaoJob子类重复执行定时任务
 *
 * @author zhen.li
 * @ClassName HengnaoCircuitBreakerService.java
 * @createTime 2024/4/1 15:41:00
 */
@Slf4j
@Service
public class HengnaoCircuitBreakerService {

  private final HengnaoService hengnaoService;

  /**
   * 全局熔断开始时间戳，所有AbstractHengnaoJob实例共享
   */
  private static final AtomicLong GLOBAL_CIRCUIT_BREAK_TIME = new AtomicLong(0L);

  public HengnaoCircuitBreakerService(HengnaoService hengnaoService) {
    this.hengnaoService = hengnaoService;
  }

  /**
   * 定时检测熔断恢复条件
   * 启动熔断恢复定时任务,定时任务执行器(用于熔断恢复检测)
   */
  @Scheduled(initialDelay = 60, fixedRate = 600, timeUnit = TimeUnit.SECONDS)
  public void checkCircuitBreaker() {
    // 首先要支持开启恒脑许可，并且如果不是手动熔断且熔断时间超过2小时，则重新开启恒脑接口
    HengnaoDbConfigVO hengnaoDbConfigVO = this.hengnaoService.getHengnaoDbConfigVO();
    if (hengnaoDbConfigVO.getHengnaoCanEnableStatus() && !this.hengnaoService.getManualCircuitBreak().get()
        && EnableStatusEnum.DISABLE.getValue().equals(hengnaoDbConfigVO.getHengnaoEnable()) &&
        getGlobalCircuitBreakTime() > 0L &&
        System.currentTimeMillis() - getGlobalCircuitBreakTime() > TimeUnit.HOURS.toMillis(2)) {
      // 恒脑开关启用
      hengnaoDbConfigVO.setHengnaoEnable(EnableStatusEnum.ENABLE.getValue());
      this.hengnaoService.updateHengnaoDbConfig(hengnaoDbConfigVO, false);
      // 手动修改成手动熔断
      this.hengnaoService.setManualCircuitBreak(true);
      log.info("熔断时间超过2小时，已重新开启恒脑接口调用");
    }
  }

  /**
   * 设置全局熔断时间
   * 供AbstractHengnaoJob子类调用
   *
   * @param circuitBreakTime 熔断时间戳
   */
  public static void setGlobalCircuitBreakTime(long circuitBreakTime) {
    GLOBAL_CIRCUIT_BREAK_TIME.set(circuitBreakTime);
  }

  /**
   * 获取全局熔断时间
   * 供AbstractHengnaoJob子类调用
   *
   * @return 熔断时间戳
   */
  public static long getGlobalCircuitBreakTime() {
    return GLOBAL_CIRCUIT_BREAK_TIME.get();
  }
}