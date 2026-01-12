package com.dbappsecurity.aas.module.audit.log.task;

import com.dbappsecurity.aas.module.audit.log.service.LogAuditApiSampleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * API审计日志样例定时任务
 *
 * @author system
 * @createTime 2024/12/19 10:00:00
 */
@Slf4j
@Component
public class ApiAuditSampleTask {

  private final LogAuditApiSampleService logAuditApiSampleService;

  public ApiAuditSampleTask(LogAuditApiSampleService logAuditApiSampleService) {
    this.logAuditApiSampleService = logAuditApiSampleService;
  }

  /**
   * 定时处理队列中的API审计日志样例数据 每3分钟执行一次
   */
  @Scheduled(fixedRate = 180000)
  public void processApiAuditSampleQueue() {
    try {
      int queueSize = logAuditApiSampleService.getQueueSize();
      if (queueSize == 0) {
        log.debug("API审计日志样例队列为空，跳过处理");
        return;
      }

      log.info("开始处理API审计日志样例队列，当前队列大小: {}", queueSize);

      logAuditApiSampleService.processQueueData();

      log.info("API审计日志样例队列异步处理中");
    } catch (Exception e) {
      log.error("处理API审计日志样例队列时发生异常", e);
    }
  }

  /**
   * 定时清理队列统计信息 每5分钟执行一次，记录队列状态
   */
  @Scheduled(fixedRate = 300000)
  public void logQueueStatus() {
    try {
      int queueSize = logAuditApiSampleService.getQueueSize();
      if (queueSize > 0) {
        log.info("API审计日志样例队列状态检查，当前队列大小: {}", queueSize);

        // 如果队列积压过多，发出警告
        if (queueSize > 100000) {
          log.warn("API审计日志样例队列积压过多，当前大小: {}，建议检查处理性能", queueSize);
        }
      }
    } catch (Exception e) {
      log.error("检查API审计日志样例队列状态时发生异常", e);
    }
  }

}