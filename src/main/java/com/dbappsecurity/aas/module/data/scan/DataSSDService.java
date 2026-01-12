package com.dbappsecurity.aas.module.data.scan;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.file.PathUtil;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.config.DataManageConfig;
import com.dbappsecurity.aas.module.data.entity.ClickHousePart;
import com.dbappsecurity.aas.module.data.mapper.DataManageMapper;
import com.dbappsecurity.aas.module.data.service.DataConfigService;
import java.io.File;
import java.nio.file.FileStore;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 固态硬盘数据存储控制服务
 *
 * @author spike.wang
 * @ClassName DataSSDService.java
 * @createTime 2025/9/12 16:34:00
 */
@Slf4j
@Service
public class DataSSDService {

  private static final String SSD_DISK_NAME = "disk_ssd";


  private final DataConfigService dataConfigService;

  private final DataManageConfig dataManageConfig;

  private final DataManageMapper dataManageMapper;

  public DataSSDService(DataConfigService dataConfigService, AppConfig appConfig, DataManageMapper dataManageMapper) {
    this.dataConfigService = dataConfigService;
    this.dataManageConfig = appConfig.getDataManage();
    this.dataManageMapper = dataManageMapper;
  }


  public void checkAndMoveSSD() {
    String clickhouseSSDBasePath = this.dataManageConfig.getClickhouseSSDBasePath();
    Path ssdPath = Path.of(clickhouseSSDBasePath);
    if (!PathUtil.exists(ssdPath, true) || !PathUtil.isDirectory(ssdPath, true)) {
      log.debug("{}不存在或不是目录，跳过固态硬盘自动移动", ssdPath);
      return;
    }
    log.info("开始检查固态硬盘存储");

    long ssdOnlineSize = this.dataManageMapper.getSSDOnlineSize(SSD_DISK_NAME);
    if (ssdOnlineSize <= 0) {
      log.info("ClickHouse中没有在固态硬盘存储数据，跳过固态硬盘存储检查");
      return;
    }

    long ssdTotalSize = this.getSSDTotalSize(ssdPath);

    Integer onlineSSDMaxPercent = this.dataConfigService.getCleanupConfig().getOnlineSSDMaxPercent();

    long ssdOnlineMaxSize = ssdTotalSize * onlineSSDMaxPercent / 100L;

    if (ssdOnlineMaxSize > ssdOnlineSize) {
      log.info("固态硬盘{}所在分区总大小{}，固态硬盘中的日志在线数据最大占用百分比{}%，最大占用空间{}，当前占用空间{}，未达到上限，无需移动",
          ssdPath, FileUtil.readableFileSize(ssdTotalSize), onlineSSDMaxPercent,
          FileUtil.readableFileSize(ssdOnlineMaxSize), FileUtil.readableFileSize(ssdOnlineSize));
      return;
    }

    // 至少要移动多大的大小，才能让固态中的在线数据的大小降到最大百分比以下
    long minMoveSize = ssdOnlineSize - ssdOnlineMaxSize;
    List<ClickHousePart> partsToBeMoved = this.dataManageMapper.getPartsWithSumSize(minMoveSize, SSD_DISK_NAME);

    // 计算要移动的part总大小
    long totalMoveSize = partsToBeMoved.stream().mapToLong(ClickHousePart::getBytesOnDisk).sum();

    log.info("固态硬盘{}所在分区总大小{}，固态硬盘中的日志在线数据最大占用百分比{}%，最大占用空间{}，当前占用空间{}，需要移动的part总大小：{}，列表为：{}",
        ssdPath, FileUtil.readableFileSize(ssdTotalSize), onlineSSDMaxPercent,
        FileUtil.readableFileSize(ssdOnlineMaxSize), FileUtil.readableFileSize(ssdOnlineSize), 
        FileUtil.readableFileSize(totalMoveSize), partsToBeMoved);

    // 逐个移动part
    for (ClickHousePart part : partsToBeMoved) {
      String tableName = part.getTableName();
      String partName = part.getPartName();
      log.info("正在移动表{}的part {}到机械硬盘", tableName, partName);
      try {
        this.dataManageMapper.movePartToDefault(tableName, partName);
        log.info("已移动表{}的part {}到机械硬盘", tableName, partName);
      } catch (Exception e) {
        log.warn("移动表{}的part {}到机械硬盘时异常，已跳过此part：{}", tableName, partName, e.getMessage());
      }
    }
    log.info("已完成固态硬盘中的数据迁移到机械硬盘");

  }


  /**
   * 获取固态硬盘分区总大小
   *
   * @return long data分区总大小
   *
   * @author spike.wang
   * @date 2025-9-12 16:57
   */
  private long getSSDTotalSize(Path ssdPath) {
    long ssdTotalSize;
    try {
      FileStore fileStore = Files.getFileStore(ssdPath);
      ssdTotalSize = fileStore.getTotalSpace();
    } catch (Exception e) {
      log.warn("无法获取{}的FileStore，使用传统方式计算分区容量", ssdPath, e);
      File file = ssdPath.toFile();
      ssdTotalSize = file.getTotalSpace();
    }

    return ssdTotalSize;
  }

}
