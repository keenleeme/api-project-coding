package com.dbappsecurity.aas.module.content.analysis;

import cn.hutool.core.util.RuntimeUtil;
import java.time.Duration;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.unit.DataSize;

/**
 * 文件分析配置
 *
 * @author stream.shen
 * @ClassName AnalysisConfig.java
 * @createTime 2022/8/5 15:26:00
 */
@Data
@Slf4j
public class AnalysisConfig {

  /**
   * 文件分析任务消费者数量
   */
  private Integer disruptorHandlerCount = 4;

  /**
   * 文件分析任务事件队列大小（必须是2的正整数次方）
   */
  private Integer disruptorRingBufferCount = 1 << 7;

  /**
   * 文件分析解析器配置对象
   */
  private ParseConfig parse = new ParseConfig();

  /**
   * 文件分析结果保存配置对象
   */
  private ResultConfig result = new ResultConfig();

  public void setDisruptorHandlerCount(Integer disruptorHandlerCount) {
    int processorCount = RuntimeUtil.getProcessorCount();
    this.disruptorHandlerCount = Math.min(Math.max(Math.abs(disruptorHandlerCount), 1), processorCount);
  }

  public void setDisruptorRingBufferCount(Integer disruptorRingBufferCount) {
    int ringBufferCount = Math.abs(disruptorRingBufferCount);
    if (Integer.bitCount(ringBufferCount) != 1) {
      ringBufferCount = Integer.highestOneBit(ringBufferCount);
    }
    this.disruptorRingBufferCount = Math.min(Math.max(ringBufferCount, 1 << 3), 1 << 11);
  }

  /**
   * 文件分析解析器配置对象
   */
  @Data
  public static class ParseConfig {

    /**
     * 允许解析的文件大小上限
     */
    private DataSize maxFileSize = DataSize.ofMegabytes(50);

    /**
     * 文件解析图像识别开启标识 true-开启 false-不开启
     */
    private Boolean enableOcr = false;

  }

  /**
   * 文件分析结果保存配置对象
   */
  @Data
  public static class ResultConfig {

    /**
     * 缓存清除定时任务周期(单位s)
     */
    private Long clearSchedulerPeriod = 60L;

    /**
     * 内存占用监控定时任务周期(单位s)
     */
    private Long monitorSchedulerPeriod = 30L;

    /**
     * 文件保存周期
     */
    private Duration periodDuration = Duration.ofMinutes(5);

    /**
     * 缓存开启标志位(仅用于调试，及时关闭也会清理过期文件)
     */
    private Boolean enableCache = true;

    /**
     * 文件保存路径
     */
    private String saveDirPath = "/data/input/analysis/";
  }

}
