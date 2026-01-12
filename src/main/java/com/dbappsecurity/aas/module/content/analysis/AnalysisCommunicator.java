package com.dbappsecurity.aas.module.content.analysis;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.annotation.JSONField;
import com.dbappsecurity.aas.module.content.analysis.AnalysisCommunicator.AnalysisEventData;
import com.dbappsecurity.aas.module.kafka.KafkaSender;
import com.lmax.disruptor.EventTranslatorOneArg;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import lombok.Data;
import lombok.Getter;
import lombok.ToString;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;
import org.apache.tika.metadata.HttpHeaders;
import org.apache.tika.metadata.Metadata;
import org.springframework.stereotype.Component;

/**
 * 文件分析数据交互者
 *
 * @author stream.shen
 * @ClassName AnalysisCommunicator.java
 * @createTime 2022/8/5 15:05:00
 */
@Slf4j
@Component
public class AnalysisCommunicator implements EventTranslatorOneArg<AnalysisEventData, String> {


  /**
   * Kafka发送实例
   */
  private final KafkaSender kafkaSender;

  /**
   * 文件分析结果主题
   */
  private static final String ANALYSIS_RESULT_TOPIC = "analysis.result";

  public AnalysisCommunicator(KafkaSender kafkaSender) {
    this.kafkaSender = kafkaSender;
  }

  /**
   * 返回文件分析结果信息到kafka指定主题
   *
   * @param eventData 文件分析事件实例
   *
   * @return void
   *
   * @author stream.shen
   * @date 2022/8/6 23:30
   */
  public void returnAnalysisResult(AnalysisEventData eventData) {
    kafkaSender.sendMessage(ANALYSIS_RESULT_TOPIC, eventData.translateTo());
  }

  /**
   * 翻译从Kafka拉取的数据为消费数据实例
   * <br>
   * 注意：ringBuffer中的对象循环复用 因此每次翻译每个变量都需要重新赋值， 不然副作用会导致很多莫名其妙的问题， 例如：消费大量数据后isLock变量始终为true（该数据翻译正确并且没有被消费）。
   *
   * @param event    RingBuffer中已预创建的日志对象
   * @param sequence RingBuffer中此事件的序号（未使用）
   * @param jsonStr  从Kafka拉取的数据(json格式字符串)
   *
   * @return com.dbappsecurity.aas.module.content.analysis.refactor.AnalysisCommunicator.AnalysisEventData
   *
   * @author stream.shen
   * @date 2022/8/5 17:59
   */
  @Override
  public void translateTo(AnalysisEventData event, long sequence, String jsonStr) {
    try {
      event.setIsLock(new AtomicBoolean(false));
      //jsonStr预处理 防止JSONObject.parseObject自动会把json字符串中的unicode码进行转换 导致jsonStr字符串内容发生变化
      event.setInteractiveMetaData(JSONObject.parseObject(jsonStr));
      JSONArray fileInfoArray = (JSONArray) event.getInteractiveMetaData().get("fileinfo");
      if (CollectionUtil.isNotEmpty(fileInfoArray)) {
        List<AnalysisFileInfo> fileInfoList = new ArrayList<>(fileInfoArray.size());
        for (Object o : fileInfoArray) {
          JSONObject element = (JSONObject) o;
          AnalysisFileInfo fileInfo = new AnalysisFileInfo();
          fileInfo.setInteractiveMetaDataFileInfoElement(element);
          Object filePath = element.get("final_filename");
          if (ObjectUtil.isNotNull(filePath)) {
            String filePathStr = (String) filePath;
            fileInfo.setFinalFilePath(filePathStr);
          }
          Object fileMd5 = element.get("md5");
          if (ObjectUtil.isNotNull(fileMd5)) {
            String fileMd5Str = (String) fileMd5;
            fileInfo.setFinalFileMd5(fileMd5Str);
          }
          Object fileName = element.get("filename");
          if (ObjectUtil.isNotNull(fileName)) {
            String fileNameStr = (String) fileName;
            fileInfo.setFinalFileName(fileNameStr);
          }
          fileInfoList.add(fileInfo);
        }
        event.setAnalysisFileInfoList(fileInfoList);
      }
    } catch (Exception e) {
      event.lock();
      log.warn("文件内容提取-kafka数据翻译为消费数据实例失败", e);
    }
  }

  /**
   * 文件分析事件数据信息对象
   */
  @Data
  @Slf4j
  public static class AnalysisEventData implements Serializable {

    /**
     * 数据消费锁，用户标识当前数据是否已经被消费或正在被消费
     * <br>
     * true-锁定 false-未锁定
     */
    private AtomicBoolean isLock;

    /**
     * 待解析的文件集合
     */
    private List<AnalysisFileInfo> analysisFileInfoList;

    /**
     * 从Kafka消费到的原始json对象
     * <br>将改该对象追加分析结果后发送到Kafka
     */
    private JSONObject interactiveMetaData;

    public AnalysisEventData() {
      this.isLock = new AtomicBoolean(false);
      this.analysisFileInfoList = new ArrayList<>(0);
      this.interactiveMetaData = new JSONObject();
    }

    /**
     * 判断当前分析事件数据信息对象是否已经/正在被消费
     *
     * @return java.lang.Boolean
     *
     * @author stream.shen
     * @date 2022/8/6 22:59
     */
    public boolean markLock() {
      return !this.isLock.compareAndSet(false, true);
    }

    /**
     * 锁定当前对象
     *
     * @return void
     *
     * @author stream.shen
     * @date 2022/8/6 23:19
     */
    public void lock() {
      this.isLock.set(true);
    }

    /**
     * 构造返回结果数据格式，渲染成json对象
     *
     * @return com.alibaba.fastjson.JSONObject
     *
     * @author stream.shen
     * @date 2022/8/6 23:28
     */
    public JSONObject translateTo() {
      JSONArray fileInfoJSONArray = new JSONArray();
      for (AnalysisFileInfo fileInfo : this.analysisFileInfoList) {
        fileInfo.getInteractiveMetaDataFileInfoElement().put("analysisResult", fileInfo.getAnalysisResult());
        fileInfoJSONArray.add(fileInfo.getInteractiveMetaDataFileInfoElement());
      }
      this.interactiveMetaData.put("fileinfo", fileInfoJSONArray);
      return this.interactiveMetaData;
    }

    /**
     * 清除事件信息，释放内存
     *
     * @return void
     *
     * @author stream.shen
     * @date 2022/8/6 23:39
     */
    public void clear() {
      this.analysisFileInfoList = null;
      this.interactiveMetaData = null;
    }

  }

  /**
   * 待解析文件信息
   */
  @Data
  @ToString
  @Accessors(chain = true)
  public static class AnalysisFileInfo implements Serializable {

    /**
     * 文件路径(待解析)
     */
    private String finalFilePath;

    /**
     * 文件名称
     */
    private String finalFileName;

    /**
     * 文件Md5
     */
    private String finalFileMd5;

    /**
     * Java端追加返回的数据对象
     */
    private AnalysisResult analysisResult;

    /**
     * 从Kafka消费到的原始json对象
     * <br>fileinfo对应数组中的元素，需要将
     * AnalysisResult实例追加到该元素中。
     */
    private JSONObject interactiveMetaDataFileInfoElement;

    public AnalysisFileInfo() {
      this.finalFilePath = "";
      this.finalFileMd5 = "";
      this.finalFileName = "";
      this.analysisResult = AnalysisResult.success();
      this.interactiveMetaDataFileInfoElement = new JSONObject();
    }
  }

  /**
   * 解析结果信息实体类
   */
  @Data
  @ToString
  @Accessors(chain = true)
  public static class AnalysisResult implements Serializable {

    private final transient Lock clearLock;

    private final transient AtomicBoolean cacheAvailable;

    /**
     * 文件解析结果缓存key
     */
    private String resultCacheKey;

    /**
     * 保存文件内容的文件路径
     */
    private String resultPath;

    /**
     * 文件分析结果码
     */
    private String resultCode;

    /**
     * 文件分析结果详情
     */
    private String resultMessage;

    /**
     * 文件标识码
     */
    private String resultMimeType;

    /**
     * 文件解析耗时(Unix毫秒)
     */
    private Long resultParsedTimeMills;

    /**
     * 文件解析结果文件大小(bytes)
     */
    private Long resultFileSizeBytes;

    /**
     * 文件解析元数据
     */
    @JSONField(serialize = false)
    private Metadata metadata;

    /**
     * 缓存创建时间
     */
    @Getter
    private final transient AtomicLong cacheCreateTime;

    public AnalysisResult() {
      this.clearLock = new ReentrantLock();
      this.cacheAvailable = new AtomicBoolean(true);
      this.resultPath = "";
      this.resultCode = AnalysisResultStatusEnum.SUCCESS.getCode();
      this.resultMessage = AnalysisResultStatusEnum.SUCCESS.getDesc();
      this.resultMimeType = "";
      this.resultParsedTimeMills = 0L;
      this.resultFileSizeBytes = 0L;
      this.cacheCreateTime = new AtomicLong(System.currentTimeMillis());
    }

    public static AnalysisResult success() {
      return new AnalysisResult()
          .setResultPath("").setResultCode(AnalysisResultStatusEnum.SUCCESS.getCode())
          .setResultMessage(AnalysisResultStatusEnum.SUCCESS.getDesc()).setResultMimeType("")
          .setResultParsedTimeMills(0L).setResultFileSizeBytes(0L);
    }

    public static AnalysisResult fail(AnalysisResultStatusEnum statusEnum) {
      return new AnalysisResult()
          .setResultPath("").setResultCode(statusEnum.getCode()).setResultMessage(statusEnum.getDesc())
          .setResultMimeType("").setResultParsedTimeMills(0L).setResultFileSizeBytes(0L);
    }

    public AnalysisResult fillField(Metadata metadata) {
      this.metadata = metadata;
      this.resultMimeType = Optional.ofNullable(metadata.get(HttpHeaders.CONTENT_TYPE)).orElse("");
      this.resultFileSizeBytes = Long.valueOf(Optional.ofNullable(metadata.get("resultFileSizeBytes")).orElse("0"));
      this.resultPath = Optional.ofNullable(metadata.get("resultPath")).orElse("");
      this.resultParsedTimeMills = Long.valueOf(Optional.ofNullable(metadata.get("resultParsedTimeMills")).orElse("0"));

      return this;
    }

    public void flushCacheCreateTime(){
      this.cacheCreateTime.set(System.currentTimeMillis());
    }

    /**
     * 加锁，如果当前对象被别的逻辑占用，则一直等待，直到锁释放
     *
     * @return boolean true - 当前对象可用，false - 当前对象已被其他逻辑标记为不可用
     * @throws
     * @author stream.shen
     * @date 2023/9/20 15:54
    */
    public boolean waitLock(){
      this.clearLock.lock();
      boolean available = this.cacheAvailable.get();
      if(!available){
        this.clearLock.unlock();
      }
      return available;
    }

    /**
     * 释放锁
     *
     * @return void
     * @author stream.shen
     * @date 2023/9/20 15:54
    */
    public void releaseLock(){
      this.clearLock.unlock();
    }

  }

  /**
   * 分析文件内容状态枚举
   *
   * @author stream.shen
   * @ClassName AnalysisStatusEnum.java
   * @createTime 2022/4/19 12:08:00
   */
  @Getter
  public enum AnalysisResultStatusEnum implements Serializable {

    /**
     * 分析文件内容成功
     */
    SUCCESS("1000", "成功"),
    /**
     * 运行错误，用于标记所有代码中检测到的不合规情况
     */
    RUNTIME_ERROR("1001", "运行异常"),
    /**
     * 待分析的目标文件为加密文件
     */
    FILE_IS_ENCRYPTED("1002", "文件为加密文件"),
    /**
     * 异常
     */
    ERROR("1003", "异常");

    private final String code;
    private final String desc;

    AnalysisResultStatusEnum(String code, String desc) {
      this.code = code;
      this.desc = desc;
    }
  }

  /**
   * 分析文件过程状态枚举 用于标识当前文件执行状态
   *
   * @author stream.shen
   * @ClassName AnalysisStatusEnum.java
   * @createTime 2022/4/19 12:08:00
   */
  @Getter
  public enum AnalysisFileParseStatusEnum implements Serializable {
    /**
     * 待分析
     */
    TO_BE_PARSED,
    /**
     * 分析中
     */
    PARSING,
    /**
     * 分析结束
     */
    PARSED
  }

}
