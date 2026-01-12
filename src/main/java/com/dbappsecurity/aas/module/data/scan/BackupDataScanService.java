package com.dbappsecurity.aas.module.data.scan;

import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.config.DataManageConfig;
import com.dbappsecurity.aas.module.data.entity.DataPartition;
import java.io.IOException;
import java.nio.file.FileVisitOption;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 备份数据扫描服务
 *
 * @author spike.wang
 * @ClassName BackupDataScanService.java
 * @createTime 2022/7/27 21:50:00
 */
@Slf4j
@Service
public class BackupDataScanService {

  /**
   * 备份文件相对于备份基础目录的深度
   */
  private static final int BACKUP_FILE_DEPTH = 3;

  /**
   * 数据维护配置
   */
  private final DataManageConfig dataManageConfig;


  public BackupDataScanService(AppConfig appConfig) {
    this.dataManageConfig = appConfig.getDataManage();
  }

  /**
   * 列举磁盘上所有备份数据日期与大小的对应关系，某个日期出现在此集合中说明磁盘上有此天的备份数据
   *
   * @return java.util.Map<java.time.LocalDate, java.lang.Long> map的key为数据日期，value为数据大小
   *
   * @author spike.wang
   * @date 2022/8/8 15:50
   */
  Map<LocalDate, Long> listBackupDataSizeOnDisk() throws IOException {
    //要扫描的备份数据目录
    String baseDirName = this.dataManageConfig.getBackupBasePath();

    Path basePath = Path.of(baseDirName);

    //备份数据基础目录的路径名称数量，用于扫描时快速判断深度层级
    int baseNameCount = basePath.getNameCount();

    try (Stream<Path> pathStream = Files.walk(basePath, BACKUP_FILE_DEPTH, FileVisitOption.FOLLOW_LINKS)) {
      return pathStream.filter(
              //只扫描普通文件，不扫描目录。只扫描指定深度的文件
              path -> Files.isRegularFile(path) && path.getNameCount() - baseNameCount == BACKUP_FILE_DEPTH)
          //尝试把文件名解析为日期，解析成功说明此文件名符合格式要求
          .map(path -> this.pathToDate(path, basePath))
          //解析失败的会转成null，过滤掉null，得到所有符合格式的文件列表
          .filter(Objects::nonNull)
          //读取每个日期的备份数据文件大小
          .map(localDate -> Map.entry(localDate, this.getDateBackupPathSize(localDate, basePath)))
          //无法读取的文件和空文件的大小都为0，过滤掉这些异常数据
          .filter(entry -> entry.getValue() > 0)
          //构建日期与备份数据大小的对应关系
          .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }
  }

  /**
   * 备份文件的Path转为日期
   *
   * @param path     备份文件的Path
   * @param basePath 本地备份的基础路径
   *
   * @return java.time.LocalDate 备份文件对应的日期，如果不符合格式，则为null
   *
   * @author spike.wang
   * @date 2022/8/8 15:58
   */
  private LocalDate pathToDate(Path path, Path basePath) {
    String filePathString = basePath.relativize(path).toString();

    LocalDate localDate;
    try {
      localDate = LocalDate.parse(filePathString, DataPartition.BACKUP_FILE_FORMATTER);
    } catch (Exception e) {
      log.debug("备份目录下的文件{}不符合日期格式", filePathString, e);
      localDate = null;
    }

    return localDate;
  }

  /**
   * 根据日期获取备份文件大小
   *
   * @param localDate 数据日期
   * @param basePath  备份文件基础目录
   *
   * @return long 此日期的备份文件大小
   *
   * @author spike.wang
   * @date 2022/8/8 16:01
   */
  private long getDateBackupPathSize(LocalDate localDate, Path basePath) {
    String backupFileString = localDate.format(DataPartition.BACKUP_FILE_FORMATTER);
    Path backFilePath = basePath.resolve(backupFileString);
    long size;
    try {
      size = Files.size(backFilePath);
    } catch (IOException e) {
      log.warn("计算备份文件{}大小失败，跳过此文件", backFilePath, e);
      size = 0L;
    }

    return size;
  }


}
