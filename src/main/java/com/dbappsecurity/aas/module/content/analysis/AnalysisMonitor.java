package com.dbappsecurity.aas.module.content.analysis;

import cn.hutool.core.util.ObjectUtil;
import com.dbappsecurity.aas.module.content.analysis.AnalysisCommunicator.AnalysisResult;
import com.dbappsecurity.aas.module.content.analysis.AnalysisCommunicator.AnalysisResultStatusEnum;
import java.util.concurrent.atomic.AtomicLong;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 文件分析监控者
 *
 * @author stream.shen
 * @ClassName AnalysisMonitor.java
 * @createTime 2022/8/17 14:36:00
 */
@Slf4j
@Component
public class AnalysisMonitor {

  /**
   * 接收到的文件分析任务数量（仅表示从kafka拉取到的消息数量）
   */
  private final AtomicLong analysisTaskPullCount;

  /**
   * 文件分析任务执行数量（表示从kafka消费到的结构正常的数据）
   */
  private final AtomicLong analysisTaskHandleCount;

  /**
   * 需要分析的文件数量
   */
  private final AtomicLong analysisFileCount;

  /**
   * 成功解析的文件数量
   */
  private final AtomicLong analysisFileSuccessCount;

  public AnalysisMonitor() {
    this.analysisTaskPullCount = new AtomicLong(0);
    this.analysisTaskHandleCount = new AtomicLong(0);
    this.analysisFileCount = new AtomicLong(0);
    this.analysisFileSuccessCount = new AtomicLong(0);
  }

  /**
   * 修改文件任务数量
   *
   * @param count 数量
   *
   * @return void
   *
   * @author stream.shen
   * @date 2022/8/17 14:50
   */
  public void modifyAnalysisTaskCount(long count) {
    this.analysisTaskPullCount.addAndGet(count);
  }

  /**
   * 修改文件分析任务执行数量（表示消费到的结构正常数据）
   *
   * @param count 数量
   *
   * @return void
   *
   * @author stream.shen
   * @date 2022/8/17 14:50
   */
  public void modifyAnalysisHandleCount(long count) {
    this.analysisTaskHandleCount.addAndGet(count);
  }

  /**
   * 修改需要分析的文件数量
   *
   * @param count 数量
   *
   * @return void
   *
   * @author stream.shen
   * @date 2022/8/17 14:50
   */
  public void modifyAnalysisFileCount(long count) {
    this.analysisFileCount.addAndGet(count);
  }

  /**
   * 修改成功解析的文件数量
   *
   * @param count 数量
   *
   * @return void
   *
   * @author stream.shen
   * @date 2022/8/17 14:50
   */
  public void modifyAnalysisFileSuccessCount(long count) {
    this.analysisFileSuccessCount.addAndGet(count);
  }

  /**
   * 修改成功解析的文件数量
   *
   * @param analysisResult 分析结果对象
   *
   * @return void
   *
   * @author stream.shen
   * @date 2022/8/17 14:50
   */
  public void modifyAnalysisFileSuccessCount(AnalysisResult analysisResult) {
    if (ObjectUtil.equal(analysisResult.getResultCode(), AnalysisResultStatusEnum.SUCCESS.getCode())) {
      this.analysisFileSuccessCount.addAndGet(1);
    }
  }

  /**
   * 定时输出统计日志
   */
  @Scheduled(cron = "${app.monitor.statisticsCron:0/30 * * * * ?}")
  public void outputStatisticInfo() {
    log.debug("文件内容提取-文件分析监控参数输出：");
    log.debug("文件内容提取-接收到的文件分析任务数量（仅表示从kafka拉取到的消息数量）-{};"
            + "文件分析任务执行数量（表示从kafka消费到的结构正常的数据）-{};"
            + "需要分析的文件数量-{};"
            + "成功解析的文件数量-{}。",
        this.analysisTaskPullCount.getAndSet(0),
        this.analysisTaskHandleCount.getAndSet(0),
        this.analysisFileCount.getAndSet(0),
        this.analysisFileSuccessCount.getAndSet(0));
  }

}
