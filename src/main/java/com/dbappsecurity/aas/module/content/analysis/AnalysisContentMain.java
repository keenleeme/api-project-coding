package com.dbappsecurity.aas.module.content.analysis;

import cn.hutool.core.lang.hash.MurmurHash;
import cn.hutool.core.thread.ThreadFactoryBuilder;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.module.content.analysis.AnalysisCommunicator.AnalysisEventData;
import com.dbappsecurity.aas.module.content.analysis.AnalysisCommunicator.AnalysisFileInfo;
import com.lmax.disruptor.EventHandler;
import com.lmax.disruptor.ExceptionHandler;
import com.lmax.disruptor.LiteTimeoutBlockingWaitStrategy;
import com.lmax.disruptor.RingBuffer;
import com.lmax.disruptor.dsl.Disruptor;
import com.lmax.disruptor.dsl.ProducerType;
import java.lang.Thread.UncaughtExceptionHandler;
import java.util.Arrays;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 文件内容检测提取主入口
 *
 * @author stream.shen
 * @ClassName AnalysisContentMain.java
 * @createTime 2022/8/4 14:27:00
 */
@Slf4j
@Component
public class AnalysisContentMain {

  /**
   * 文件分析数据交互者
   */
  private final AnalysisCommunicator analysisCommunicator;

  /**
   * 文件分析Disruptor
   */
  private final Disruptor<AnalysisEventData> analysisTaskDisruptor;

  public AnalysisContentMain(AppConfig appConfig, AnalysisCommunicator analysisCommunicator,
      AnalysisResultCache analysisResultCache, AnalysisMonitor analysisMonitor) {
    AnalysisConfig analysisConfig = appConfig.getAnalysis();
    this.analysisCommunicator = analysisCommunicator;

    AnalysisExceptionHandler analysisExceptionHandler = new AnalysisExceptionHandler();
    ThreadFactory threadFactory = new ThreadFactoryBuilder().setNamePrefix("analysis-task-disruptor-thread-pool-")
        .setDaemon(false).setUncaughtExceptionHandler(analysisExceptionHandler).build();
    //文件解析任务处理者集合
    EventHandler<AnalysisEventData>[] analysisTaskHandlers = new EventHandler[analysisConfig.getDisruptorHandlerCount()];
    Arrays.fill(analysisTaskHandlers,
        new AnalysisTaskHandler(analysisCommunicator, analysisResultCache, analysisMonitor));

    //初始化文件分析Disruptor
    this.analysisTaskDisruptor = new Disruptor<>(AnalysisEventData::new, analysisConfig.getDisruptorRingBufferCount(),
        threadFactory, ProducerType.SINGLE, new LiteTimeoutBlockingWaitStrategy(5, TimeUnit.SECONDS));
    //必须设置异常处理，否则消费时抛出异常将导致消费者卡死
    this.analysisTaskDisruptor.setDefaultExceptionHandler(analysisExceptionHandler);
    this.analysisTaskDisruptor.handleEventsWith(analysisTaskHandlers);
    //启动文件分析Disruptor
    this.analysisTaskDisruptor.start();

    log.info("文件内容提取-初始化AnalysisContentMain完毕：");
    log.info("文件内容提取-初始化analysisTaskDisruptor完毕：" + "ringBuffer数量-{}；" + "handler数量-{}。",
        analysisConfig.getDisruptorRingBufferCount(), analysisConfig.getDisruptorHandlerCount());
  }

  /**
   * 发布文件分析任务
   *
   * @param analysisTaskJsonStr 从Kafka拉取的数据(json格式字符串)
   *
   * @return void
   *
   * @author stream.shen
   * @date 2022/8/6 22:54
   */
  public void acceptAnalysisTask(String analysisTaskJsonStr) {
    RingBuffer<AnalysisEventData> ringBuffer = this.analysisTaskDisruptor.getRingBuffer();
    ringBuffer.publishEvent(analysisCommunicator, analysisTaskJsonStr);
  }

  /**
   * 文件分析任务处理器
   */
  public static class AnalysisTaskHandler implements EventHandler<AnalysisEventData> {

    /**
     * 文件分析数据交互者
     */
    private final AnalysisCommunicator analysisCommunicator;

    /**
     * 文件分析结果缓存管理
     */
    private final AnalysisResultCache analysisResultCache;

    /**
     * 文件分析监控者
     */
    private final AnalysisMonitor analysisMonitor;

    public AnalysisTaskHandler(AnalysisCommunicator analysisCommunicator,
        AnalysisResultCache analysisResultCache, AnalysisMonitor analysisMonitor) {
      this.analysisCommunicator = analysisCommunicator;
      this.analysisResultCache = analysisResultCache;
      this.analysisMonitor = analysisMonitor;
    }

    /**
     * 文件分析主要执行逻辑
     *
     * @return void
     *
     * @author stream.shen
     * @date 2022/8/7 23:15
     */
    public void onEvent(AnalysisEventData event, long sequence, boolean endOfBatch) {
      if (event.markLock()) {
        log.trace("文件内容提取-当前数据已经被其他处理器消费，忽略当前数据");
        return;
      }
      //分析数据统计
      this.analysisMonitor.modifyAnalysisHandleCount(1);
      this.analysisMonitor.modifyAnalysisFileCount(event.getAnalysisFileInfoList().size());
      for (AnalysisFileInfo info : event.getAnalysisFileInfoList()) {
        String fileMd5 = info.getFinalFileMd5();
        String fileName = String.valueOf(MurmurHash.hash64(info.getFinalFileName()));
        String filePath = info.getFinalFilePath();
        info.setAnalysisResult(analysisResultCache.getOrBuildCacheAnalysisResult(fileMd5, fileName,filePath));
        this.analysisMonitor.modifyAnalysisFileSuccessCount(info.getAnalysisResult());
      }
      //发送分析结果到外界
      analysisCommunicator.returnAnalysisResult(event);
      //清空内存
      event.clear();
    }
  }

  /**
   * 文件分析异常处理
   *
   * @author stream.shen
   * @ClassName AnalysisExceptionHandler.java
   * @createTime 2022/8/10 12:04:00
   */
  @Slf4j
  public static class AnalysisExceptionHandler implements UncaughtExceptionHandler,
      ExceptionHandler<AnalysisEventData> {

    @Override
    public void handleEventException(Throwable ex, long sequence, AnalysisEventData event) {
      event.lock();
      log.warn("文件内容提取-文件分析时出现异常，消费数据：{}", event, ex);
    }

    @Override
    public void handleOnStartException(Throwable ex) {
      log.warn("文件内容提取-文件分析Disruptor启动异常", ex);
    }

    @Override
    public void handleOnShutdownException(Throwable ex) {
      log.warn("文件内容提取-文件分析Disruptor关闭异常", ex);
    }

    @Override
    public void uncaughtException(Thread t, Throwable e) {
      log.info("文件内容提取-{}线程处理时出现未知异常", Thread.currentThread().getName(), e);
    }
  }
}
