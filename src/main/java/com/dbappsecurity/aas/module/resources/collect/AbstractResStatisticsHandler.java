package com.dbappsecurity.aas.module.resources.collect;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.thread.ThreadFactoryBuilder;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.extension.conditions.query.QueryChainWrapper;
import com.dbappsecurity.aas.module.audit.log.entity.AuditLog;
import com.dbappsecurity.aas.module.audit.log.service.LogAuditService;
import com.dbappsecurity.aas.module.resources.ResStatisticsSystemConfig;
import com.dbappsecurity.aas.module.resources.entity.ResPersistResultVO;
import com.dbappsecurity.aas.module.resources.entity.ResPersistenceStatus;
import com.dbappsecurity.aas.module.resources.entity.ResStatisticsAggDesc;
import com.dbappsecurity.aas.module.system.config.service.SystemConfigService;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.ThreadPoolExecutor.AbortPolicy;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import java.util.function.Function;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.task.TaskExecutor;

/**
 * 资源数据统计抽象处理器
 * <br>
 * 当前类用于执行统计CK数据库log_audit表中间隔时间内资源相关统计信息。
 * 执行逻辑为：调用流式查询接口
 * 查询第一次聚合后的数据并推送到有界阻塞队列
 * (必须初始化队列容量，否则就是无界队列)，初始化指定数量的用于数据二次聚合的任务到线程池。
 * 显而易见，流式查询、有界阻塞队列和数据二次聚合消费线程池 三者构成生产消费者模式，这样有利于提高处理性能、降低内存占用。
 *
 * @author stream.shen
 * @ClassName AbstractResStatisticsHandler.java
 * @createTime 2024/11/11 20:01:00
 */
@Slf4j
public abstract class AbstractResStatisticsHandler<T> {

  private static final String DATE_TIME_FORMAT_STR = "yyyy-MM-dd HH:mm:ss";

  public static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern(DATE_TIME_FORMAT_STR);

  private final LogAuditService logAuditService;

  private final SystemConfigService systemConfigService;

  private final boolean enbale;

  /**
   * 资源标识 用于日志打印
   */
  private final String resCode;

  /**
   * CK数据统计范围结束时间向前偏移量
   */
  private final Duration statisticsOffsetDuration;

  /**
   * CK数据库统计二次聚合线程池最大线程数量
   */
  private final int statisticsAggMaximumThreadPoolSize;

  /**
   * CK数据库统计二次聚合线程任务拉取消费数据最大数量
   */
  @Getter
  private final int statisticsAggTaskPullMaximumSize;

  /**
   * CK数据库统计二次聚合线程任务拉取超时时间
   */
  @Getter
  private final Duration statisticsAggTaskPullTimeout;

  /**
   * CK数据库统计持久化模式 单线程-single 多线程分批-batch
  */
  @Getter
  private final String  statisticsPersistenceModel;

  /**
   * CK数据库统计持久化触发阈值 只有在多线程分批持久化下有用
   */
  @Getter
  private final Integer statisticsPersistenceTriggerShieldNum;

  /**
   * CK数据库统计持久化触发校验频率因子 因子越大校验的频率越低
   * 该数值应合理数值 如果高于实际执行时能达到的最大增量缓存数量 则分批持久化无效
   */
  @Getter
  private final Integer statisticsPersistenceTriggerShieldCheckFrequency;

  /**
   * 资源起始游标获取函数
   */
  private final Function<ResStatisticsSystemConfig,String> resStatisticsCursorGetter;

  /**
   * 手动触发缓存入库时的线程执行器
   */
  private final TaskExecutor taskExecutor;

  /**
   * CK统计数据二次聚合线程池
   */
  private final ExecutorService resStatisticsAggExecutorService;

  /**
   * 资源统计运行标识
   */
  @Getter
  private final ResPersistenceStatus resStatisticsStatus;

  /**
   * 从CK数据库流式查询第一次聚合数据标识，true-正在执行，false-结束执行
   */
  @Getter
  private final AtomicBoolean streamingQueryExecFlag;

  /**
   * 资源统计聚合业务类缓存阻塞队列，用于保存从CK中第一次聚合后查询得到的数据，必须初始化队列容量
   */
  @Getter
  private final LinkedBlockingQueue<T> resStatisticsAggBOLinkedBlockingQueue;

  public AbstractResStatisticsHandler(
      LogAuditService logAuditService,
      SystemConfigService systemConfigService, boolean enbale,
      String resCode,
      Duration statisticsOffsetDuration,
      Function<ResStatisticsSystemConfig, String> resStatisticsCursorGetter,
      int statisticsAggTaskPullMaximumSize,
      Duration statisticsAggTaskPullTimeout,
      int statisticsBoundedBlockingQueueCapacity,
      int statisticsAggMaximumThreadPoolSize,
      String statisticsPersistenceModel,
      int statisticsPersistenceTriggerShieldNum,
      int statisticsPersistenceTriggerShieldCheckFrequency,
      TaskExecutor taskExecutor) {
    this.logAuditService = logAuditService;
    this.systemConfigService = systemConfigService;
    this.enbale = enbale;
    this.resStatisticsCursorGetter = resStatisticsCursorGetter;
    this.streamingQueryExecFlag = new AtomicBoolean(true);
    this.resStatisticsAggBOLinkedBlockingQueue = new LinkedBlockingQueue<>(
        statisticsBoundedBlockingQueueCapacity);
    this.resStatisticsStatus = new ResPersistenceStatus();
    this.taskExecutor = taskExecutor;
    ThreadFactory threadFactory = ThreadFactoryBuilder.create()
        .setNamePrefix("res-"+ resCode.toLowerCase() +"-statistics-async-")
        .build();
    this.resStatisticsAggExecutorService = new ThreadPoolExecutor(
        0, statisticsAggMaximumThreadPoolSize
        , 0L, TimeUnit.MILLISECONDS
        , new SynchronousQueue<>(), threadFactory
        , new AbortPolicy());
    this.resCode = resCode;
    this.statisticsAggTaskPullMaximumSize = statisticsAggTaskPullMaximumSize;
    this.statisticsAggTaskPullTimeout = statisticsAggTaskPullTimeout;
    this.statisticsAggMaximumThreadPoolSize = statisticsAggMaximumThreadPoolSize;
    this.statisticsOffsetDuration = statisticsOffsetDuration;
    this.statisticsPersistenceModel = statisticsPersistenceModel;
    this.statisticsPersistenceTriggerShieldNum = statisticsPersistenceTriggerShieldNum;
    this.statisticsPersistenceTriggerShieldCheckFrequency = statisticsPersistenceTriggerShieldCheckFrequency;
  }

  /**
   * 自动执行统计
   *
   * @return void
   * @throws
   * @author stream.shen
   * @date 2024/11/7 13:19
   */
  public void autoStatistics() {
    boolean startLockSuccess = this.resStatisticsStatus.lockForPersistence();
    if (!startLockSuccess) {
      log.info("{}资源统计入库正在执行中，本次任务退出",this.resCode);
      return;
    }

    log.info("{}资源统计自动开始",this.resCode);
    long startTime = System.currentTimeMillis();
    try {
      this.statistics();
    }catch (Exception e){
      log.warn("{}资源统计自动入库出现未知异常",this.resCode,e);
    }finally {
      this.finallyCallback();
      this.resStatisticsStatus.unlockAfterPersistence();
    }
    log.info("{}资源统计自动入库结束，耗时{}ms",this.resCode,System.currentTimeMillis() - startTime);
  }

  /**
   * 手动执行统计
   *
   * @return com.dbappsecurity.aas.module.resources.entity.ResStatisticsResultVO
   * @throws
   * @author stream.shen
   * @date 2024/11/7 13:19
   */
  public ResPersistResultVO manualStatistics(){
    boolean startLockSuccess = this.resStatisticsStatus.lockForPersistence();
    if (!startLockSuccess) {
      return new ResPersistResultVO()
          .setResPersistStart(false)
          .setResPersistDescription(this.resCode+"资源统计正在入库中，请等待入库完成");
    }

    Integer estimatedCount = this.getEstimatedCount();
    log.info("{}资源统计手动入库开始",this.resCode);
    this.taskExecutor.execute(() -> {
      long startTime = System.currentTimeMillis();
      try {
        this.statistics();
        log.info("{}资源统计手动入库结束，耗时{}ms",this.resCode,System.currentTimeMillis() - startTime);
      }catch (Exception e){
        log.warn("{}资源统计手动入库出现未知异常",this.resCode,e);
      }finally {
        this.finallyCallback();
        this.resStatisticsStatus.unlockAfterPersistence();
      }
    });
    return new ResPersistResultVO()
        .setResPersistStart(true)
        .setResPersistEstimatedCount(estimatedCount);
  }

  /**
   * 资源统计入库
   *
   * @return void
   * @throws
   * @author stream.shen
   * @date 2024/11/7 14:07
   */
  private void statistics(){
    //从t_system_config中查询startCursor 从log_audit中查询endCursor
    CursorRange<String,String> cursorRange = this.getCursorRange();

    // 资源收集开关是否开启
    if (Boolean.FALSE.equals(enbale)) {
      //更新数据库游标
      this.updateResStatisticsCursor(cursorRange.getEnd());
      return ;
    }

    //将缓存中待入库的数据立即新增入库
    this.doBefore();

    CursorRange<String,String> currCursorRange = new CursorRange<>(cursorRange.getStart(), cursorRange.getEnd());

    //第一次聚合流式查询开始前，设置标识为true，保证线程池消费者永久存活
    this.streamingQueryStart();

    //初始化线程池执行任务，准备处理第一次聚合数据，直接加入线程消费者。
    // PS：需要注意，如果提交任务到线程池后返回的是流，一定要返回并行流，否则最终只会有一个任务被执行；
    // 如果返回的是集合则没有该问题。但是这里不能使用流，因为流的特性，submit不会立即执行，因此一开始没有消费任务提交到线程池
    // 如果数据库查询的数量大于有界队列容量，则会出现卡死。
    List<Future<ResStatisticsAggDesc>> taskFutures = new ArrayList<>();
    for(int i = 0; i < this.statisticsAggMaximumThreadPoolSize; ++i){
      Future<ResStatisticsAggDesc> taskFuture = this.resStatisticsAggExecutorService.submit(this.generateTask());
      taskFutures.add(taskFuture);
    }
    boolean isNormal = false;
    List<ResStatisticsAggDesc> taskResultDescs = new ArrayList<>();
    try {
      //从log_audit中流式查询第一次聚合数据，提交到有界阻塞队列中
      //出现过如下异常
      //java.sql.SQLException: java.net.SocketException: Connection reset
      //java.sql.SQLException: org.apache.hc.core5.http.MalformedChunkCodingException: Unexpected content at the end of chunk
      this.streamingQuery(cursorRange.getStart(),cursorRange.getEnd()
          ,el->this.addResStatisticsAggBO2LinkedBlockingQueue(el,currCursorRange));
      isNormal = true;
    }catch (Exception e){
      log.warn("{}资源统计入库查询数据库异常，已经查询({},{}]时间范围内的数据统计，再次尝试统计后续时间范围内数据"
          ,this.resCode,cursorRange.getStart(),currCursorRange.getStart(),e);
      try {
        this.streamingQuery(currCursorRange.getStart(),currCursorRange.getEnd()
            ,el->this.addResStatisticsAggBO2LinkedBlockingQueue(el,currCursorRange));
        isNormal = true;
      }catch (Exception e2){
        log.warn("{}资源统计入库查询数据库再次异常，放弃({},{}]时间范围内的数据统计"
            ,this.resCode,currCursorRange.getStart(),currCursorRange.getEnd(),e2);
      }
    }finally {
      //使用finally包覆 防止数据库查询异常导致二次聚合任务无法执行完

      //第一次聚合流式查询完毕，设置标识为false，允许线程池任务执行完后退出
      this.streamingQueryEnd();
      //等待线程池中所有任务执行完毕
      taskResultDescs = taskFutures.stream().map(future -> {
        try {
          return future.get();
        } catch (InterruptedException e) {
          log.warn("{}资源统计入库等待二次聚合线程结束异常",this.resCode,e);
          return null;
        } catch (ExecutionException e) {
          log.warn("{}资源统计入库等待二次聚合线程结束异常",this.resCode,e);
          return null;
        }
      }).filter(ObjectUtil::isNotNull).toList();

      //更新数据库游标
      if(isNormal){
        this.updateResStatisticsCursor(cursorRange.getEnd());
      }else {
        this.updateResStatisticsCursor(currCursorRange.getStart());
      }

      //开始批量写入最终统计数据到PG
      //TODO:1.持久化到PG数据库改为多线程能分批写入有利于降低内存 2.持久化查询数据库是否可以加入ResApi预加载机制 减少一次数据库查询的io
      this.persist();

      //打印二次聚合各个线程聚合情况
      int aggSucessAllCount = 0;
      int aggErrorAllCount = 0;
      int index = 0;
      for (ResStatisticsAggDesc desc : taskResultDescs) {
        log.info("{}资源统计入库二次聚合线程{}聚合成功数据{}条，失败数据{}条，耗时{}ms",this.resCode,++index,
            desc.getAggSuccessCount(),desc.getAggErrorCount(),desc.getAggTime());
        aggSucessAllCount += desc.getAggSuccessCount();
        aggErrorAllCount += desc.getAggErrorCount();
      }
      log.info("{}资源统计入库二次聚合总计成功聚合数据{}条，失败数据{}条",resCode,aggSucessAllCount,aggErrorAllCount);
    }
  }

  public abstract void doBefore();

  public abstract Integer getEstimatedCount();

  public abstract void finallyCallback();

  /**
   * 更新数据库游标
   *
   * @param cursor	时间游标字符串
   * @return void
   * @throws
   * @author stream.shen
   * @date 2024/11/11 16:35
   */
  public abstract void updateResStatisticsCursor(String cursor);

  public abstract Callable<ResStatisticsAggDesc> generateTask();

  public abstract void streamingQuery(String startCursor,String endCursor, Consumer<T> consumer);

  public abstract void persist();

  public abstract void updateCurrCursor(T t,CursorRange<String,String> cursorRange);

  /**
   * 推送初次聚合数据到有界队列{@link AbstractResStatisticsHandler#resStatisticsAggBOLinkedBlockingQueue}
   *
   * @param t	需要推送的初次聚合数据实体类
   * @param cursorRange	本次统计查询时间范围
   * @return void
   * @throws
   * @author stream.shen
   * @date 2024/11/8 13:29
   */
  private void addResStatisticsAggBO2LinkedBlockingQueue(T t, CursorRange<String,String> cursorRange){
    try {
      //TODO:加入超时时间，正常情况下这里不可能出现超时
      this.resStatisticsAggBOLinkedBlockingQueue.offer(t,15,TimeUnit.MINUTES);
      this.updateCurrCursor(t,cursorRange);
    } catch (InterruptedException e) {
      throw new RuntimeException(e);
    }
  }

  protected CursorRange<String,String> getCursorRange(){
    String startCursor;
    String endCursor;

    AuditLog auditLog =  new QueryChainWrapper<>(this.logAuditService.getBaseMapper())
        .select("MAX("+ AuditLog.CREATE_TIME +") AS " + AuditLog.CREATE_TIME)
        .one();

    //如果log_audit中查询到的聚合数据为空 则 返回Unix时间戳起点 这里时区选用CST，一般性不可能出现这种情况 不做过多处理
    if(auditLog != null && auditLog.getCreateTime() != null
        && !"1970-01-01 08:00:00".equals(auditLog.getCreateTime().format(DATE_TIME_FORMATTER))){
      endCursor = auditLog.getCreateTime()
          .minus(statisticsOffsetDuration.toMillis(), ChronoUnit.MILLIS)
          .format(DATE_TIME_FORMATTER);
    }else {
      log.warn("{}资源统计入库获取结束时间游标错误：获取为空或为UTC起始时间，设置结束时间游标为当前系统时间",this.resCode);
      endCursor = LocalDateTime.now().minus(statisticsOffsetDuration.toMillis(),ChronoUnit.MILLIS)
          .format(DATE_TIME_FORMATTER);
    }

    ResStatisticsSystemConfig config = this.systemConfigService.getConfigBean(ResStatisticsSystemConfig.class);
    if(config != null
        //判断时间游标是否为空
        && CharSequenceUtil.isNotBlank(this.resStatisticsCursorGetter.apply(config))
        //判断时间游标是否正确
        && this.isValidDateTimeFormat(this.resStatisticsCursorGetter.apply(config))){
      startCursor = this.resStatisticsCursorGetter.apply(config);
    }else {
      log.warn("{}资源统计入库获取结束时间游标错误，设置起始时间游标为结束时间游标",this.resCode);
      startCursor = endCursor;
    }

    //比较起始时间游标是否小于等于结束时间游标
    //如果起始时间游标大于结束时间游标将会空跑一次统计，并更新保存在数据库中的游标，等到下次统计时间范围即为正常，因此不做任何处理

    log.info("{}资源统计入库时间游标为({},{}]",resCode,startCursor,endCursor);
    return new CursorRange(startCursor,endCursor);
  }

  /**
   * 校验字符串格式是否符合要求
   *
   * @param dateTimeString	待校验的时间格式字符串
   * @return boolean
   * @throws
   * @author stream.shen
   * @date 2024/11/11 13:41
   */
  private  boolean isValidDateTimeFormat(String dateTimeString) {
    try {
      LocalDateTime.parse(dateTimeString, DATE_TIME_FORMATTER);
      return true;
    } catch (DateTimeParseException e) {
      log.warn("{}资源统计入库校验系统配置表时间游标异常，异常字符串为:{}",this.resCode,dateTimeString,e);
      return false;
    }
  }

  /**
   * 流式查询开始标识位
   * <br>
   * 线程池消费者实现逻辑中采用while循环用于持续消费有界缓存队列中的数据，在流式查询图送数据之前有一段时间队列为空的状态，
   * 因此除队列非空外 需要有一个额外标识来保持循环的执行和退出。
   * 这个额外的标识也可以是本次待消费的数据总量使用信号量实现，但是这样需要额外查询一次数据库。
   *
   * @return void
   * @throws
   * @author stream.shen
   * @date 2024/11/8 13:30
   */
  private void streamingQueryStart(){
    this.streamingQueryExecFlag.set(true);
  }

  /**
   * 流式查询结束标识位
   *
   * @return void
   * @throws
   * @author stream.shen
   * @date 2024/11/8 13:31
   */
  private void streamingQueryEnd(){
    this.streamingQueryExecFlag.set(false);
  }

  /**
   * 程序关闭时的事件处理
   *
   * @return void
   * @throws
   * @author stream.shen
   * @date 2024/11/11 13:54
  */
  public void onShutdown() {
    log.info("程序退出时等待统计程序执行完毕，{}资源统计正在运行",this.resCode);
    try {
      this.resStatisticsStatus.waitUtilCanBePersisted(30,TimeUnit.MINUTES);
      log.info("程序退出时等待统计程序执行完毕，{}资源统计完毕",this.resCode);
    } catch (Exception e) {
      log.warn("程序退出时等待{}资源统计程序执行出现异常",this.resCode, e);
    }
  }

  @Data
  @AllArgsConstructor
  public class CursorRange<K, V> {
    private K start;
    private V end;
  }

}
