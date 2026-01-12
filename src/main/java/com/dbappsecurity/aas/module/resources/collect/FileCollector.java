package com.dbappsecurity.aas.module.resources.collect;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.dbappsecurity.aas.module.log.streaming.event.FileLogEvent;
import com.dbappsecurity.aas.module.resources.entity.ResAppFileRelate;
import com.dbappsecurity.aas.module.resources.entity.ResFile;
import com.dbappsecurity.aas.module.resources.entity.enums.ResOpTypeEnum;
import com.dbappsecurity.aas.module.resources.service.ResAppFileRelateService;
import com.dbappsecurity.aas.module.resources.service.ResFileService;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.google.common.base.Joiner;
import com.google.common.base.Splitter;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Component;

/**
 * 文件资源收集器
 *
 * @author spike.wang
 * @ClassName FileCollector.java
 * @createTime 2022/6/30 14:57:00
 */
@Slf4j
@Component
public class FileCollector {

  /**
   * 缓存值的占位符，缓存只需判断是否存在，值无意义，因此使用此空对象当做缓存值来占位
   */
  private static final Object CACHE_VALUE_OBJ = new Object();

  private final ResFileService resFileService;

  private final ResAppFileRelateService resAppFileRelateService;

  /**
   * 文件资源是否存在的缓存，缓存了每一个文件资源是否存在的标识
   */
  private final Cache<String, Object> fileCache;

  public FileCollector(ResFileService resFileService, ResAppFileRelateService resAppFileRelateService) {
    this.resFileService = resFileService;
    this.resAppFileRelateService = resAppFileRelateService;
    this.fileCache = this.buildCache();
  }

  /**
   * 构建文件资源是否存在的缓存
   *
   * @return com.github.benmanes.caffeine.cache.Cache<java.lang.String, java.lang.Object> 构建出的文件资源是否存在的缓存
   *
   * @author spike.wang
   * @date 2022/6/30 17:29
   */
  private Cache<String, Object> buildCache() {
    return Caffeine.newBuilder()
        .expireAfterAccess(1L, TimeUnit.MINUTES)
        .maximumSize(10_000L)
        .build();
  }

  /**
   * 从文件日志中收集文件资源
   *
   * @param fileLogEvent 文件日志
   * @param appId        文件日志所属的应用ID
   *
   * @author spike.wang
   * @date 2022/6/30 17:30
   */
  public void collectFileLog(FileLogEvent fileLogEvent, String appId) {
    String fileMd5 = fileLogEvent.getFileMd5();
    String fileName = fileLogEvent.getFileName();
    if (CharSequenceUtil.hasEmpty(fileMd5, fileName)) {
      //文件MD5与文件名有任意一个为空则直接放弃入库，一般情况下文件日志中不可能出现这种数据
      log.trace("文件日志fileId={}的文件名或文件MD5为空，放弃收集文件资源", fileLogEvent.getFileId());
      return;
    }

    this.saveFile(fileLogEvent, appId);
  }

  /**
   * 保存文件资源，如果文件资源已存在则忽略，不存在则入库
   *
   * @param fileLogEvent 文件日志
   * @param appId        文件日志所属的应用ID
   *
   * @author spike.wang
   * @date 2022/6/30 17:31
   */
  private void saveFile(FileLogEvent fileLogEvent, String appId) {
    String fileMd5 = fileLogEvent.getFileMd5();
    String fileName = fileLogEvent.getFileName();

    //入库分为两步：1. 保存文件资源，2. 保存文件资源与应用资源的关联关系
    //保存文件资源时，如果文件资源已存在则复用现成的，如果文件资源不存在则新增进去
    //在第二步保存文件资源与应用资源的关系时，需要判断一下这条关系是否存在，如果不存在则插入，已存在则无动作
    //如果第一步的文件资源是新增进去的，则第二步保存时大概率不存在“这条关系”，也就免去了判断过程
    //所以这里使用一个变量去标识文件资源是复用的还是新增的，如果是新增的，则在第二步就无需提前判断关系，直接插入
    boolean isNewFile;
    //先根据文件的MD5和文件名判断此文件是否存在，不存在则插入
    ResFile resFile = this.resFileService.getByChecksumAndFileName(fileMd5, fileName);
    if (resFile == null) {
      //文件资源不存在，认为这是新增的文件资源
      isNewFile = true;
      resFile = this.saveNewResFile(fileLogEvent);
    } else {
      isNewFile = false;
      this.updateResFile(fileLogEvent, resFile);
    }

    if (resFile == null) {
      //出现了意外，既不存在此文件资源，也新增失败，直接抛弃了
      log.warn("文件资源md5={}入库失败，不再插入文件资源与应用资源的关联关系", fileMd5);
      return;
    }

    String fileResId = resFile.getFileResId();
    fileLogEvent.setFileResId(fileResId);
    if (appId == null) {
      //上一步应用资源入库失败，此时无法判断此文件属于哪个应用，直接终止接下来的入库流程
      log.debug("文件资源fileResId={}入库成功，但应用资源ID为空，不保存文件资源与应用资源的关系", fileResId);
      return;
    }

    log.debug("开始保存文件资源fileResId={}与应用资源appId={}的对应关系", fileResId, appId);
    if (!isNewFile) {
      //文件资源不是新生成的，意味着可能存在以前的旧数据，这里在插入文件与应用的关联关系时，先查询再插入
      ResAppFileRelate appFileRelate = this.resAppFileRelateService.getByAppIdFileResId(appId, fileResId);
      if (appFileRelate != null) {
        log.debug("已存在fileResId={}与应用资源appId={}的对应关系，不再插入", fileResId, appId);
        return;
      }
    }
    //保存文件资源与应用资源的关系
    this.saveNewResAppFileRelate(appId, fileResId);
  }

  /**
   * 根据文件日志生成新的文件资源并插入
   *
   * @param fileLogEvent 文件日志
   *
   * @return com.dbappsecurity.aas.module.resources.entity.ResFile 生成的文件资源
   *
   * @author spike.wang
   * @date 2022/6/30 19:19
   */
  private ResFile saveNewResFile(FileLogEvent fileLogEvent) {
    String fileMd5 = fileLogEvent.getFileMd5();
    String fileName = fileLogEvent.getFileName();
    // 因为当前文件是新文件，所以文件日志的发现时间即为最近活跃时间
    LocalDateTime logTime = fileLogEvent.getLogLocalTime();
    // 操作类型 当前只统计download下载、upload上传次数
    String opType = fileLogEvent.getFileOpType();
    // 文件下载次数
    Long fileDownloadCount = this.getOpTypeCount(opType, ResOpTypeEnum.DOWNLOAD);
    // 文件上传次数
    Long fileUploadCount = this.getOpTypeCount(opType, ResOpTypeEnum.UPLOAD);
    // 数据标签名称
    String dataTagName = null;
    if (fileLogEvent.getDataTagLevel() != null) {
      Map<String, Integer> dataTagLevel = fileLogEvent.getDataTagLevel();
      dataTagName = CollUtil.join(dataTagLevel.keySet(), ",");
    }

    ResFile resFile = new ResFile()
        .setFileName(fileName)
        .setFileChecksum(fileMd5)
        .setFilePath(fileLogEvent.getFileStorePath())
        .setFileSize(fileLogEvent.getFileSize())
        .setFileType(fileLogEvent.getFileType())
        .setDiscoverTime(logTime)
        .setLastActiveTime(logTime)
        .setDataTagName(dataTagName)
        .setFileDownloadCount(fileDownloadCount)
        .setFileUploadCount(fileUploadCount)
        .setIsDepartFrontier(fileLogEvent.getIsDepartFrontier())
        .setIsDepartSecurityDomain(fileLogEvent.getIsDepartSecurityDomain());
    try {
      this.resFileService.save(resFile);
      log.debug("文件资源md5={}，fileName={}入库成功", fileMd5, fileName);
    } catch (DuplicateKeyException e) {
      log.debug("文件资源md5={}入库时出现数据重复，重新查询", fileMd5, e);
      resFile = this.resFileService.getByChecksumAndFileName(fileMd5, fileName);
      if (resFile == null) {
        log.warn("文件资源md5={}，fileName={}入库时出现数据重复，从数据库中也找不到记录，此条数据已丢弃", fileMd5, fileName);
      } else {
        log.debug("文件资源md5={}重新查询数据库成功查到已存在的数据", fileMd5);
      }
    } catch (Exception e) {
      //入库失败后续不再重试，因为这类失败短时间之内一般不会恢复，而日志量又很大，因此直接丢弃
      log.warn("文件资源md5={}，fileName={}入库失败，此条数据已丢弃", fileMd5, fileName, e);
      resFile = null;
    }

    return resFile;
  }

  /**
   * 获取文件日志操作类型的数量
   *
   * @param opType 文件日志的操作类型
   *
   * @return java.lang.Long
   *
   * @author zhen.li
   * @date 2022/8/20 16:28
   */
  private Long getOpTypeCount(String opType, ResOpTypeEnum opTypeEnum) {
    return opTypeEnum.getValue().equals(opType) ? 1L : 0;
  }

  /**
   * 解析数据标签名称
   *
   * @param gradeName 文件资源的分类名称
   *
   * @return java.util.Set<java.lang.String>
   *
   * @author zhen.li
   * @date 2022/8/22 11:03
   */
  private Set<String> parseDataTagName(String gradeName) {
    Set<String> dataTagNameSet = null;
    if (StrUtil.isNotBlank(gradeName)) {
      try {
        dataTagNameSet = Splitter.on(StringPool.SEMICOLON).omitEmptyStrings().trimResults().splitToStream(gradeName)
            .map(el -> CharSequenceUtil.subBefore(el, StringPool.COLON, false)).filter(StringUtils::isNotBlank)
            .collect(Collectors.toSet());
      } catch (Exception e) {
        log.warn("从gradeName字段：{} 中解析dataTagName失败！", gradeName);
      }
    }
    return dataTagNameSet;
  }

  /**
   * 资源文件再次被发现时，更新资源文件相关数据
   *
   * @param fileLogEvent 文件日志
   * @param resFile      资源文件数据
   *
   * @author zhen.li
   * @date 2022/8/20 16:45
   */
  private void updateResFile(FileLogEvent fileLogEvent, ResFile resFile) {
    // 新的文件日志的发现时间
    LocalDateTime logTime = fileLogEvent.getLogLocalTime();
    // 数据库内保存的最新活跃时间
    LocalDateTime currentLastActiveTime = resFile.getLastActiveTime();
    // 取最大的日志时间作为最后活跃时间
    boolean isLatestTime = currentLastActiveTime == null || logTime.compareTo(currentLastActiveTime) > 0;
    resFile.setLastActiveTime(isLatestTime ? logTime : currentLastActiveTime);
    // 文件上传/下载次数
    String opType = fileLogEvent.getFileOpType();
    resFile.setFileUploadCount(resFile.getFileUploadCount() + this.getOpTypeCount(opType, ResOpTypeEnum.UPLOAD));
    resFile.setFileDownloadCount(resFile.getFileDownloadCount() + this.getOpTypeCount(opType, ResOpTypeEnum.DOWNLOAD));
    // 数据标签名称
    Set<String> dataTagNameSet = new HashSet<>();
    if (fileLogEvent.getDataTagLevel() != null) {
      dataTagNameSet = CollUtil.newHashSet(fileLogEvent.getDataTagLevel().keySet());
    }
    if (!dataTagNameSet.isEmpty()) {
      // 资源文件已存在数据标签名称
      String oldDataTagName = resFile.getDataTagName();
      if (StrUtil.isNotBlank(oldDataTagName)) {
        Set<String> sets = CollUtil.newHashSet(oldDataTagName.split(","));
        dataTagNameSet.addAll(sets);
      }
      // 处理数据标签名称
      String dataTagName = Joiner.on(",").join(CollectionUtil.removeEmpty(dataTagNameSet));
      resFile.setDataTagName(dataTagName);
    }
    //是否出域
    resFile.setIsDepartFrontier(fileLogEvent.getIsDepartFrontier());
    //是否出境
    resFile.setIsDepartSecurityDomain(fileLogEvent.getIsDepartSecurityDomain());
    try {
      this.resFileService.getBaseMapper().updateResFile(resFile);
      log.debug("文件资源md5={}，fileName={}更新成功", fileLogEvent.getFileMd5(), fileLogEvent.getFileName());
    } catch (Exception e) {
      // 更新失败后续不再重试，因为这类失败短时间之内一般不会恢复，而日志量又很大，因此直接丢弃
      log.warn("文件资源md5={}，fileName={}更新失败，此条数据已丢弃", fileLogEvent.getFileMd5(), fileLogEvent.getFileName(), e);
    }
  }

  /**
   * 生成文件资源与应用资源的关联关系并入库
   *
   * @param appId     应用资源的ID
   * @param fileResId 文件资源的ID
   *
   * @author spike.wang
   * @date 2022/6/30 19:21
   */
  private void saveNewResAppFileRelate(String appId, String fileResId) {
    ResAppFileRelate resAppFileRelate = new ResAppFileRelate()
        .setFileResId(fileResId)
        .setAppId(appId);
    try {
      this.resAppFileRelateService.save(resAppFileRelate);
      log.debug("已保存resFileId={}，appId={}的对应关系", fileResId, appId);
    } catch (DuplicateKeyException e) {
      log.debug("resFileId={}，appId={}的对应关系入库时出现数据冲突，忽略", fileResId, appId, e);
    } catch (Exception e) {
      log.warn("resFileId={}，appId={}的对应关系入库失败，已丢弃此数据", fileResId, appId, e);
    }
  }

}
