package com.dbappsecurity.aas.module.data.service;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.query.QueryWrapperBuilder;
import com.dbappsecurity.aas.module.data.entity.DataPartition;
import com.dbappsecurity.aas.module.data.entity.DataPartitionQueryDTO;
import com.dbappsecurity.aas.module.data.entity.DataTask;
import com.dbappsecurity.aas.module.data.entity.LocalBackupDataStatusEnum;
import com.dbappsecurity.aas.module.data.entity.OnlineDataStatusEnum;
import com.dbappsecurity.aas.module.data.entity.RemoteBackupDataStatusEnum;
import com.dbappsecurity.aas.module.data.mapper.DataPartitionMapper;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 数据分区 服务类
 *
 * @author spike.wang
 * @createTime 2022/07/21 22:04:00
 */
@Slf4j
@Service
public class DataPartitionService extends ServiceImpl<DataPartitionMapper, DataPartition> {

  private final DataTaskService dataTaskService;
  private final Lock getOrCreateLock;

  public DataPartitionService(DataTaskService dataTaskService) {
    this.dataTaskService = dataTaskService;
    this.getOrCreateLock = new ReentrantLock();
  }


  /**
   * 查询数据分区列表分页
   *
   * @param dataPartitionQueryDTO 查询条件
   *
   * @return com.dbappsecurity.aas.common.Pages<com.dbappsecurity.aas.module.data.entity.DataPartition>
   * 数据分区列表分页
   *
   * @author spike.wang
   * @date 2022/7/26 9:27
   */
  public Pages<DataPartition> queryPage(DataPartitionQueryDTO dataPartitionQueryDTO) {
    QueryWrapper<DataPartition> queryWrapper = QueryWrapperBuilder.buildQueryWrapper(dataPartitionQueryDTO);
    Pages<DataPartition> pages = dataPartitionQueryDTO.getPages();

    Page<DataPartition> mpPage = pages.toMpPage(DataPartition.class);
    Page<DataPartition> dataPartitionPage = this.page(mpPage, queryWrapper);
    for (DataPartition dataPartition : dataPartitionPage.getRecords()) {
      String dataPartitionId = dataPartition.getDataPartitionId();
      List<DataTask> taskList = this.dataTaskService.getPartitionLastTaskList(dataPartitionId);
      dataPartition.setDataTaskList(taskList);
    }

    return Pages.fromMpPage(dataPartitionPage);
  }

  /**
   * 根据日期获取此天的数据分区对象，如果不存在则创建新的数据分区对象
   *
   * @param partitionDate 数据分区日期
   *
   * @return com.dbappsecurity.aas.module.data.entity.DataPartition 获取到的数据分区对象
   *
   * @author spike.wang
   * @date 2022/7/27 21:31
   */
  public DataPartition getOrCreateByDate(LocalDate partitionDate, boolean onlineDataExists, boolean backupDataExists) {
    getOrCreateLock.lock();
    try {
      QueryWrapper<DataPartition> queryWrapper = new QueryWrapper<>();
      queryWrapper.eq(DataPartition.DATA_PARTITION_DATE, partitionDate);

      DataPartition dataPartition = this.getOne(queryWrapper, false);
      if (dataPartition == null) {
        dataPartition = this.createNewPartition(partitionDate);
        this.save(dataPartition);
        log.info("数据分区{}已入库", partitionDate);
        this.dataTaskService.createLog(dataPartition,
            //数据分区 20241001 在线数据 备份数据已记录
            "数据分区 " +
            dataPartition.getLogPartitionName() +
                (onlineDataExists ? " 在线数据" : "") +
                (backupDataExists ? " 备份数据" : "") +
                "已记录");
      }

      return dataPartition;
    } finally {
      getOrCreateLock.unlock();
    }
  }

  /**
   * 创建新的数据分区对象
   *
   * @param partitionDate 数据分区日期
   *
   * @return com.dbappsecurity.aas.module.data.entity.DataPartition 创建的数据分区对象
   *
   * @author spike.wang
   * @date 2022/7/28 15:23
   */
  private DataPartition createNewPartition(LocalDate partitionDate) {
    return new DataPartition()
        .setDataPartitionDate(partitionDate)
        .setOnlineDataSize(0L)
        .setOnlineDataStatus(OnlineDataStatusEnum.ONLINE)
        .setBackupDataSize(0L)
        .setLocalBackupDataStatus(LocalBackupDataStatusEnum.NO_BACKUP)
        .setRemoteBackupDataStatus(RemoteBackupDataStatusEnum.NO_UPLOAD);
  }


  /**
   * 更新或创建数据分区的大小信息，如果数据分区不存在，则根据在线数据和备份数据是否存在的信息创建对应的分区记录，如果数据分区已存在，则更新此天的信息
   *
   * @param partitionDate 分区日期
   * @param onlineSize    在线数据大小
   * @param backupSize    备份数据大小
   *
   * @return com.dbappsecurity.aas.module.data.entity.DataPartition 更新或创建后的此天分区实体
   *
   * @author spike.wang
   * @date 2022/7/28 14:18
   */
  public DataPartition updateOrCreatePartitionSize(LocalDate partitionDate, Long onlineSize, Long backupSize) {
    boolean onlineDataExists = onlineSize != null && onlineSize > 0L;
    boolean backupDataExists = backupSize != null && backupSize > 0L;
    DataPartition partition = this.getOrCreateByDate(partitionDate, onlineDataExists, backupDataExists);
    this.updateOnlineSizeStatus(partition, onlineSize);
    this.updateBackupSizeStatus(partition, backupSize);

    //重新获取一下分区信息，刷新最新数据
    return this.getOrCreateByDate(partitionDate, onlineDataExists, backupDataExists);
  }

  /**
   * 更新数据分区的在线数据大小和状态
   *
   * @param dataPartition 数据分区
   * @param onlineSize    在线数据大小
   *
   * @author spike.wang
   * @date 2022/7/28 15:25
   */
  private void updateOnlineSizeStatus(DataPartition dataPartition, Long onlineSize) {
    OnlineDataStatusEnum onlineDataStatus = dataPartition.getOnlineDataStatus();
    OnlineDataStatusEnum newOnlineDataStatus = null;
    if (onlineSize != null && onlineDataStatus == OnlineDataStatusEnum.CLEARED) {
      //在线数据存在，但当前数据状态为已清理，则说明此天的数据被人工恢复，更新此天的数据状态为在线
      //（不更新为已还原，因为已还原的数据永远不会被自动清理，这里要考虑人工换盘拷数据的情况，在线的状态适配性更广）
      log.info("日期{}在磁盘上发现在线数据，在表中的在线状态更新为{}", dataPartition.getDataPartitionDate(), OnlineDataStatusEnum.ONLINE);
      newOnlineDataStatus = OnlineDataStatusEnum.ONLINE;
    } else if (onlineSize == null && (onlineDataStatus == OnlineDataStatusEnum.ONLINE
        || onlineDataStatus == OnlineDataStatusEnum.RESTORED)) {
      //在线数据不存在，但当前数据状态为在线或已还原，说明此天的数据被人工清理，更新此天的数据状态为已清理
      newOnlineDataStatus = OnlineDataStatusEnum.CLEARED;
      log.info("日期{}在磁盘上未发现在线数据，但在表中的在线状态为{}，更新为{}", dataPartition.getDataPartitionDate(), onlineDataStatus,
          newOnlineDataStatus);
    }

    onlineSize = ObjectUtil.defaultIfNull(onlineSize, 0L);
    UpdateWrapper<DataPartition> updateWrapper = new UpdateWrapper<>();
    updateWrapper.set(DataPartition.ONLINE_DATA_SIZE, onlineSize)
        .set(newOnlineDataStatus != null, DataPartition.ONLINE_DATA_STATUS, newOnlineDataStatus)
        .eq(DataPartition.DATA_PARTITION_ID, dataPartition.getDataPartitionId())
        //考虑并发更新的情况，加入旧条件限制
        .eq(newOnlineDataStatus != null, DataPartition.ONLINE_DATA_STATUS, onlineDataStatus);
    this.update(updateWrapper);
  }

  /**
   * 更新备份数据大小和状态
   *
   * @param dataPartition 数据分区
   * @param backupSize    备份数据大小
   *
   * @author spike.wang
   * @date 2022/7/28 15:44
   */
  private void updateBackupSizeStatus(DataPartition dataPartition, Long backupSize) {
    LocalBackupDataStatusEnum localBackupDataStatus = dataPartition.getLocalBackupDataStatus();
    LocalBackupDataStatusEnum newBackupStatus = null;
    if (backupSize != null && (localBackupDataStatus == LocalBackupDataStatusEnum.NO_BACKUP
        || localBackupDataStatus == LocalBackupDataStatusEnum.CLEARED)) {
      //备份数据存在，但备份状态为未备份或已清理，说明此天的备份数据被人工加入，把备份状态改为已备份
      newBackupStatus = LocalBackupDataStatusEnum.BACKED_UP;
      log.info("日期{}在磁盘上发现备份数据，但在表中的备份状态为{}，更新为{}", dataPartition.getDataPartitionDate(), localBackupDataStatus,
          newBackupStatus);
    } else if (backupSize == null && localBackupDataStatus == LocalBackupDataStatusEnum.BACKED_UP) {
      //备份数据不存在，但备份状态为已备份，说明此天的备份数据被人工清理，把备份状态改为已清理
      newBackupStatus = LocalBackupDataStatusEnum.CLEARED;
      log.info("日期{}在磁盘上未发现备份数据，但在表中的备份状态为{}，更新为{}", dataPartition.getDataPartitionDate(), localBackupDataStatus,
          newBackupStatus);
    }

    backupSize = ObjectUtil.defaultIfNull(backupSize, 0L);
    UpdateWrapper<DataPartition> updateWrapper = new UpdateWrapper<>();
    updateWrapper.set(DataPartition.BACKUP_DATA_SIZE, backupSize)
        .set(newBackupStatus != null, DataPartition.LOCAL_BACKUP_DATA_STATUS, newBackupStatus)
        .eq(DataPartition.DATA_PARTITION_ID, dataPartition.getDataPartitionId())
        .eq(newBackupStatus != null, DataPartition.LOCAL_BACKUP_DATA_STATUS, localBackupDataStatus);
    this.update(updateWrapper);
  }

  /**
   * 列出所有的在线和恢复的分区对象，按日期从小到大排序
   *
   * @return java.util.List<com.dbappsecurity.aas.module.data.entity.DataPartition> 所有的在线和恢复的分区对象
   *
   * @author spike.wang
   * @date 2022/8/8 19:56
   */
  public List<DataPartition> listOnlineAndRestorePartitions() {
    QueryWrapper<DataPartition> queryWrapper = new QueryWrapper<>();
    queryWrapper.in(DataPartition.ONLINE_DATA_STATUS, OnlineDataStatusEnum.ONLINE, OnlineDataStatusEnum.RESTORED)
        .orderByAsc(DataPartition.DATA_PARTITION_DATE);

    return this.list(queryWrapper);
  }

  /**
   * 列出所有的备份过的分区对象，按日期从小到大排序
   *
   * @return java.util.List<com.dbappsecurity.aas.module.data.entity.DataPartition> 所有的备份过的分区对象
   *
   * @author spike.wang
   * @date 2022/8/8 19:57
   */
  public List<DataPartition> listBackupPartitions() {
    QueryWrapper<DataPartition> queryWrapper = new QueryWrapper<>();
    queryWrapper.eq(DataPartition.LOCAL_BACKUP_DATA_STATUS, LocalBackupDataStatusEnum.BACKED_UP)
        .orderByAsc(DataPartition.DATA_PARTITION_DATE);

    return this.list(queryWrapper);
  }

  /**
   * 获取几天前的所有的未备份的分区列表
   *
   * @param beforeDays 往前推的天数
   *
   * @return java.util.List<com.dbappsecurity.aas.module.data.entity.DataPartition> 未备份的分区列表，按日期从小到大排序
   *
   * @author spike.wang
   * @date 2022/8/8 19:58
   */
  public List<DataPartition> getUnBackupPartitions(Integer beforeDays) {
    //当前时间减去用户配置的几天之前，就等于扫描的截止日期。扫描范围小于等于此日期
    //这里用负号太不明显了，写成 -1L * 会比较显眼
    LocalDate scanEndDate = LocalDate.now().plusDays(-1L * beforeDays);
    log.info("扫描未备份的数据分区列表，截止日期为{}", scanEndDate);
    QueryWrapper<DataPartition> queryWrapper = new QueryWrapper<DataPartition>()
        .eq(DataPartition.LOCAL_BACKUP_DATA_STATUS, LocalBackupDataStatusEnum.NO_BACKUP)
        .le(DataPartition.DATA_PARTITION_DATE, scanEndDate)
        .orderByAsc(DataPartition.DATA_PARTITION_DATE);

    return this.list(queryWrapper);
  }
}
