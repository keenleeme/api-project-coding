package com.dbappsecurity.aas.module.log.streaming.event;

import com.dbappsecurity.aas.exception.ParsingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 日志数据翻译到事件对象
 *
 * @author spike.wang
 * @ClassName LogEventTranslator.java
 * @createTime 2022/5/20 11:46:00
 */
@Slf4j
@Component
public class LogEventTranslator {
  private final ObjectMapper objectMapper;


  public LogEventTranslator(ObjectMapper objectMapper) {
    this.objectMapper = objectMapper;
  }

  /**
   * Disruptor事件翻译：把外界的byte[]转为日志事件对象
   *
   * @param logEvent RingBuffer中已预创建的日志对象
   * @param sequence RingBuffer中此事件的序号（未使用）
   * @param logBytes 外界接收到的日志byte[]
   *
   * @author spike.wang
   * @date 2022/5/26 16:50
   */
  public <T extends AbstractLogEvent> void translateLog(T logEvent, long sequence, byte[] logBytes) {
    try {
      logEvent.clear();
      logEvent.setEventAvailable(true);
      this.objectMapper.readerForUpdating(logEvent).readValue(logBytes);
    } catch (Exception e) {
      try {
        this.objectMapper.readerForUpdating(logEvent).readValue(new String(logBytes, StandardCharsets.UTF_8));
      } catch (Exception e2) {
        //让这条日志不被后续逻辑处理
        logEvent.setEventAvailable(false);
        logEvent.clear();
        throw new ParsingException("外界日志JSON数据填充成日志对象时失败", e2);
      }
    }
  }


}
