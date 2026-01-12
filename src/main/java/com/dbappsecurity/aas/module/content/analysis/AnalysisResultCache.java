package com.dbappsecurity.aas.module.content.analysis;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.thread.ThreadFactoryBuilder;
import cn.hutool.core.thread.ThreadUtil;
import cn.hutool.core.util.RuntimeUtil;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.exception.ParsingException;
import com.dbappsecurity.aas.module.content.analysis.AnalysisCommunicator.AnalysisResult;
import com.dbappsecurity.aas.module.content.analysis.AnalysisCommunicator.AnalysisResultStatusEnum;
import com.dbappsecurity.aas.module.content.analysis.AnalysisConfig.ResultConfig;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.apache.tika.exception.EncryptedDocumentException;
import org.apache.tika.metadata.Metadata;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * 文件分析结果缓存管理
 *
 * <br>
 * 主要职责：
 * <ul>
 *   <li>1.缓存文件解析结果</li>
 *   <li>2.定时清除过期缓存文件</li>
 *   <li>3.定时检测实际缓存大小，缓存过大主动清除文件</li>
 *   <li>4.提供可以根据缓存存在时间大小清除部分缓存文件的函数，
 *   用于在缓存占满无法写入文件时主动清除部分缓存的文件，
 *   需要对文件无法写入磁盘对应异常进行捕获</li>
 * </ul>
 *
 * @author stream.shen
 * @ClassName AnalysisResultCache.java
 * @createTime 2023/9/18 19:48:00
 */
@Slf4j
@Component
public class AnalysisResultCache {

  /**
   * 文件解析结果缓存
   */
  private final Map<String, AnalysisResult> analysisResultConcurrentHashMap;

  /**
   * 定时任务线程池
   */
  private ScheduledExecutorService executorService;

  private final AnalysisContentParser analysisContentParser;

  /**
   * 文件缓存生命周期
   */
  @Getter
  private final Duration resultPeriodDuration;

  /**
   * 文件解析结果保存目录
   */
  @Getter
  private final String resultSaveDirPath;

  /**
   * 缓存清除定时任务周期(单位s)
   */
  private final Long clearSchedulerPeriod;

  /**
   * 内存占用监控定时任务周期(单位s)
   */
  private final Long monitorSchedulerPeriod;


  /**
   * 文件解析结果缓存开启标识：true-开启缓存 false-关闭缓存
   * <br>
   * 注意：缓存开启标识结果开启标识仅用于代码调试使用，关闭缓存后内存中依然会设置缓存信息用于定时清理解析结果文件， 但是获取缓存时都返回to_be_parsed状态。
   */
  private final boolean resultEnableCache;

  private final Lock tryReleaseCacheResultLock;

  public AnalysisResultCache(AppConfig appConfig, AnalysisContentParser analysisContentParser) {
    this.analysisContentParser = analysisContentParser;
    ResultConfig resultConfig = appConfig.getAnalysis().getResult();
    this.resultPeriodDuration = resultConfig.getPeriodDuration();
    this.resultEnableCache = resultConfig.getEnableCache();
    this.resultSaveDirPath = this.initResultSaveDirPath(resultConfig);
    this.clearSchedulerPeriod = resultConfig.getClearSchedulerPeriod();
    this.monitorSchedulerPeriod = resultConfig.getMonitorSchedulerPeriod();
    this.analysisResultConcurrentHashMap = new ConcurrentHashMap<>();
    this.tryReleaseCacheResultLock = new ReentrantLock();
    this.initResultParamPrint();
  }

  @EventListener(ApplicationStartedEvent.class)
  public void start() {
    this.initClearCacheResultScheduler();
  }

  public AnalysisResult getOrBuildCacheAnalysisResult(String fileMd5, String fileName, String filePath) {
    String key = fileMd5 + StringPool.UNDERSCORE + fileName;
    if (!this.resultEnableCache) {
      return this.buildCacheAnalysisResult(key, filePath,0);
    } else {
      //如果存在立即刷新缓存生命周期
      AnalysisResult analysisResult = this.analysisResultConcurrentHashMap.get(key);
      if (analysisResult != null) {
        try {
          analysisResult.waitLock();
          log.debug("文件内容提取-刷新缓存-{}的创建时间", key);
          analysisResult.flushCacheCreateTime();
        }finally {
          analysisResult.releaseLock();
        }
      }

      //如果不存在开始进行解析
      return this.analysisResultConcurrentHashMap.computeIfAbsent(key,s -> this.buildCacheAnalysisResult(s, filePath,0));
    }
  }

  /**
   * 构建文件解析结果缓存
   *
   * @param fileMd5Name	待解析文件md5
   * @param fileSrcPath	待解析文件原始路径
   * @param recursions	循环解析计数
   * @return com.dbappsecurity.aas.module.content.analysis.AnalysisCommunicator.AnalysisResult
   * @throws
   * @author stream.shen
   * @date 2024/6/20 14:40
  */
  private AnalysisResult buildCacheAnalysisResult(String fileMd5Name,String fileSrcPath,
      Integer recursions) {

    log.debug("文件内容提取-解析文件构建缓存-{}", fileMd5Name);
    String saveResultNamePath = this.getResultSaveDirPath() + fileMd5Name + ".txt";
    AnalysisResult result;
    try {
      Metadata metadata = analysisContentParser.analysis(fileSrcPath, saveResultNamePath);
      result = AnalysisResult.success().fillField(metadata);
    } catch (IOException e) {
      log.warn("文件内容提取-文件解析异常", e);
      if (this.tryReleaseCacheResult()) {
        log.info("文件内容提取-当前IOException是磁盘空间占满导致，已经释放磁盘空间，立即再次提取文件内容");
        if(recursions <= 2){
          //如果crond被关闭导致/data/input/file目录不能定时清除将会导致一直递归
          //实际上不会 因为tryReleaseCacheResult会阻塞 直到磁盘释放出空间
          //这里冗余的对递归做一层限制 限制递归次数。
          result = this.buildCacheAnalysisResult(fileMd5Name, fileSrcPath,++recursions);
        }else {
          result = AnalysisResult.fail(AnalysisResultStatusEnum.RUNTIME_ERROR).setResultMessage("磁盘空间占满，尝试释放磁盘空间后再次解析多次失败");
        }
      } else {
        result = AnalysisResult.fail(AnalysisResultStatusEnum.RUNTIME_ERROR).setResultMessage(e.getMessage());
      }
    } catch (EncryptedDocumentException e) {
      log.warn("文件内容提取-加密文件无法解析", e);
      result = AnalysisResult.fail(AnalysisResultStatusEnum.FILE_IS_ENCRYPTED);
    } catch (Exception e) {
      log.warn("文件内容提取-文件解析异常", e);
      result = AnalysisResult.fail(AnalysisResultStatusEnum.RUNTIME_ERROR).setResultMessage(e.getMessage());
    }
    return result.setResultCacheKey(fileMd5Name);
  }

  private void initClearCacheResultScheduler() {
    log.info("文件内容提取-初始化定时任务-开始");
    ThreadFactory threadFactory = new ThreadFactoryBuilder().setNamePrefix("analysis-result-cache-clear-")
        .setDaemon(true)
        .setUncaughtExceptionHandler((t, e) -> log.warn("文件内容提取-清除缓存结果文件未知异常", e)).build();
    this.executorService = Executors.newScheduledThreadPool(1, threadFactory);
    this.executorService.scheduleAtFixedRate(this::clearCacheResultPeriodically, 60L, this.clearSchedulerPeriod, TimeUnit.SECONDS);
    this.executorService.scheduleAtFixedRate(() -> {
      log.info("文件内容提取-当前缓存提取结果{}个，磁盘占用{}%", CollectionUtil.size(this.analysisResultConcurrentHashMap),
          this.getCacheDirDiskUsagePercentage());
    }, 10, this.monitorSchedulerPeriod, TimeUnit.SECONDS);
    log.info("文件内容提取-初始化定时任务-结束");
  }

  private void stopClearCacheResultScheduler() {
    log.info("文件内容提取-停止定时任务-开始");
    this.executorService.shutdown();
    log.info("文件内容提取-停止定时任务-结束");
  }

  /**
   * 定时任务：定时清除过期缓存文件
   *
   * @return void
   *
   * @author stream.shen
   * @date 2023/9/20 15:40
   */
  private void clearCacheResultPeriodically() {
    try {
      this.clearCacheResult(this.resultPeriodDuration.toMillis());
    } catch (Exception e) {
      log.warn("文件内容提取-定时任务清除过期缓存文件异常", e);
    }
  }

  /**
   * 以文件缓存目录中已经存在的文件为基础碰撞内存中的数据进行删除
   *
   * @param expireDurationMs 文件解析结果缓存时间周期
   * @return void
   * @throws
   * @author stream.shen
   * @date 2024/4/17 13:58
  */
  private void clearCacheResult(long expireDurationMs){
    log.info("文件内容提取-开始清除过期缓存以及无效的残留文件");
    String resultSaveDirPath = this.getResultSaveDirPath();
    //读取缓存目录下的所有缓存文件
    List<File> existsFileList = Arrays.stream(FileUtil.ls(resultSaveDirPath)).toList();
    long now = System.currentTimeMillis();
    int clearCacheCount = 0;
    int clearResultFileCount = 0;
    for (File file : existsFileList) {
      try {
        if(file.isDirectory()){
          //当前缓存目录下不允许存在目录，直接删除整个目录
          FileUtil.del(resultSaveDirPath+file.getName());
        }else {
          String fileName = file.getName();
          String cacheKey = CharSequenceUtil.removeSuffix(fileName,".txt");
          AnalysisResult result = this.analysisResultConcurrentHashMap.computeIfAbsent(cacheKey,s->null);
          if(result !=null){
            try {
              result.waitLock();
              if(now - result.getCacheCreateTime().get() >= expireDurationMs){
                result.getCacheAvailable().set(false);
                boolean removeFlag = true;
                try {
                  if (AnalysisResultStatusEnum.SUCCESS.getCode().equals(result.getResultCode())) {
                    if (CharSequenceUtil.isNotEmpty(result.getResultPath())) {
                      FileUtil.del(result.getResultPath());
                      ++clearResultFileCount;
                    }
                  }
                }catch (Exception e){
                  //出现文件删除异常 判断下文件是否还在存在 如果存在则更新缓存创建时间 忽略本次删除
                  if(FileUtil.exist(file)){
                    removeFlag = false;
                  }
                }finally {
                  if(removeFlag){
                    log.debug("文件内容提取-清除map中的过期缓存-{}", result.getResultCacheKey());
                    this.analysisResultConcurrentHashMap.remove(result.getResultCacheKey());
                    clearCacheCount++;
                  }else {
                    log.debug("文件内容提取-删除{}失败-更新缓存{}的创建时间，等待下一次清除", result.getResultPath(),result.getResultCacheKey());
                    result.getCacheCreateTime().set(now);
                    result.getCacheAvailable().set(true);
                  }
                }
              }
            } finally {
              result.releaseLock();
            }
          }else {
            //当前文件不存在在缓存中 直接清除
            FileUtil.del(file);
          }
        }
      }catch (Exception e) {
        log.error("文件内容提取-结束清除过期缓存以及无效的残留文件异常，忽略删除 {} 文件",file.getAbsolutePath());
      }
    }
    if (clearCacheCount > 0) {
      log.info("文件内容提取-清除过期缓存{}条", clearCacheCount);
    }
    if (clearResultFileCount > 0) {
      log.info("文件内容提取-清除文件内容提取结果{}个", clearResultFileCount);
    }
    log.info("文件内容提取-结束清除过期缓存以及无效的残留文件");
  }

  private void initResultParamPrint() {
    log.info("文件内容提取-初始化AnalysisResultCache完毕："
            + "文件缓存生命周期/resultPeriodMills-{}mills；"
            + "文件解析结果保存路径/resultSaveDirPath-{}；"
            + "文件解析结果缓存开启标识/resultEnableCache-{}。",
        this.resultPeriodDuration,
        this.resultSaveDirPath,
        this.resultEnableCache);
  }

  private String initResultSaveDirPath(ResultConfig resultConfig) {
    //初始化文件分析结果保存目录
    String savePath;
    try {
      savePath = RuntimeUtil.execForStr(StandardCharsets.UTF_8, "sh", "-c",
          "cat /aas/config/common/eng_run.conf | grep cache_file_path | awk {'printf $2'}") + "/analysis/";
    } catch (Exception e) {
      log.warn(
          "文件内容提取-使用指令 cat /aas/config/common/eng_run.conf | grep cache_file_path | awk {'printf $2'} 获取内存盘路径失败！！！");
      savePath = resultConfig.getSaveDirPath();
    }
    File saveFile = new File(savePath);
    FileUtil.mkdir(saveFile);
    if (!FileUtil.isDirectory(saveFile)) {
      throw new ParsingException("文件分析结果保存目录设置错误：" + savePath);
    }
    return savePath;
  }

  /**
   * 尝试释放磁盘空间
   * <br>
   * 该方法会进行阻塞，直到磁盘空间被释放为止。
   *
   * @return boolean true 判定需要释放磁盘空间 false 判断不需要释放磁盘空间
   *
   * @author stream.shenappli
   * @date 2023/9/19 19:36
   */
  private boolean tryReleaseCacheResult() {
    try {
      this.tryReleaseCacheResultLock.lock();
      int beforeClearDiskUsage = this.getCacheDirDiskUsagePercentage();
      if(beforeClearDiskUsage > 99){
        try {
          this.stopClearCacheResultScheduler();
          int afterClearDiskUsage;
          int clearCount = 0;
          while ((afterClearDiskUsage = this.getCacheDirDiskUsagePercentage())>99){
            if(clearCount>2){
              log.info("文件内容提取-多次尝试清除磁盘空间未能将磁盘空间占用下降到99%以下，程序静默60s");
              //已经循环清除磁盘空间三次磁盘占用率依旧还在99以上，等待一分钟后再次清除，对于高端配置机型
              //有可能99%占用下还是大的磁盘空间，100%的占用下依旧还有可以使用的微量磁盘空间，这里不管这些极限情况
              //出货的最低端机型内存为32GB，虚拟机分配过16GB，分配给/data/input/analysis/最小内存为2GB或1GB，百分之一的内存分别为20.24MB和10.24MB
              //这两个内存大小本身就不完全满足解析的最大场景，纯文本格式50MB(允许解析的文件大小上限是50MB)解析出来的文件大小就是50MB。
              ThreadUtil.safeSleep(TimeUnit.SECONDS.toMillis(60));
            }
            // this.clearCacheResultRadical()
            //将缓存周期缩短预先设值一半进行缓存清除
            this.clearCacheResult(this.resultPeriodDuration.toMillis()>>1);
            ++clearCount;
          }
          log.info("文件内容提取-成功释放{}%磁盘空间",beforeClearDiskUsage - afterClearDiskUsage);
        } finally {
          this.initClearCacheResultScheduler();
        }
      }else {
        return false;
      }
    } finally {
      this.tryReleaseCacheResultLock.unlock();
    }
    return true;
  }

  private int getCacheDirDiskUsagePercentage() {
    int sagePercentage = 100;
    try {
      List<String> stringList = RuntimeUtil.execForLines("df -h " + this.getResultSaveDirPath());
      if (CollectionUtil.isNotEmpty(stringList)) {
        for (String s : stringList) {
          log.debug("文件内容提取-{}", s);
        }
        List<String> strings = CharSequenceUtil.split(stringList.get(1), " ", 0, true, true);
        sagePercentage = Integer.parseInt(CharSequenceUtil.removeSuffix(strings.get(4), StringPool.PERCENT));
      }
    } catch (Exception e) {
      log.warn("文件内容提取-获取缓存目录磁盘占用百分比异常", e);
    }
    return sagePercentage;
  }

}
