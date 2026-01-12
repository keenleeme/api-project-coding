package com.dbappsecurity.aas.module.content.analysis;

import cn.hutool.core.collection.CollUtil;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

/**
 * 文件消息监听器
 *
 * @author spike.wang
 * @ClassName FileMessageListener.java
 * @createTime 2022/4/15 16:28:00
 */
@Slf4j
@Component
public class FileMessageListener {

  /**
   * 文件分析任务主题
   */
  private static final String ANALYSIS_TASK_TOPIC = "analysis.task";

  private final AnalysisContentMain analysisContentMain;

  private final AnalysisMonitor analysisMonitor;

  public FileMessageListener(AnalysisContentMain analysisContentMain, AnalysisMonitor analysisMonitor) {
    this.analysisContentMain = analysisContentMain;
    this.analysisMonitor = analysisMonitor;
  }

  /***
   * 文件内容分析监听器
   *
   * @param recordList
   * @param acknowledgment
   * @return void
   * @throws
   * @author stream.shen
   * @date 2022/4/18 10:50
   */
  @KafkaListener(topics = ANALYSIS_TASK_TOPIC, properties = {
      ConsumerConfig.GROUP_INSTANCE_ID_CONFIG + "=" + ANALYSIS_TASK_TOPIC,
      ConsumerConfig.MAX_POLL_RECORDS_CONFIG + "=40",
      ConsumerConfig.SESSION_TIMEOUT_MS_CONFIG + "=60000",
      ConsumerConfig.HEARTBEAT_INTERVAL_MS_CONFIG + "=20000"})
  public void listenContentAnalysis(List<ConsumerRecord<byte[], String>> recordList, Acknowledgment acknowledgment) {
    if (CollUtil.isEmpty(recordList)) {
      return;
    }
    acknowledgment.acknowledge();
    long startTime = System.currentTimeMillis();
    analysisMonitor.modifyAnalysisTaskCount(recordList.size());
    for (ConsumerRecord<byte[], String> consumerRecord : recordList) {
      try {
        analysisContentMain.acceptAnalysisTask(consumerRecord.value());
      } catch (Exception e) {
        log.warn("文件内容提取-文件分析任务JSON数据消费失败", e);
      }
    }
    log.info("文件内容提取-文件分析任务消费完成，本批次消息数：{}，耗时：{}ms", recordList.size(), System.currentTimeMillis() - startTime);
  }

}
