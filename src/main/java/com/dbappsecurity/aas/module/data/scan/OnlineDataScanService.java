package com.dbappsecurity.aas.module.data.scan;

import com.dbappsecurity.aas.module.data.entity.DataPartition;
import com.dbappsecurity.aas.module.data.mapper.DataManageMapper;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 在线数据扫描服务
 *
 * @author spike.wang
 * @ClassName OnlineDataScanService.java
 * @createTime 2022/7/27 21:49:00
 */
@Slf4j
@Service
public class OnlineDataScanService {


  private final DataManageMapper dataManageMapper;

  public OnlineDataScanService(DataManageMapper dataManageMapper) {
    this.dataManageMapper = dataManageMapper;
  }

  /**
   * 列举在线数据分区名称与大小的对应关系，一个日期一旦出现在此集合中，说明此日期的数据在线
   *
   * @return java.util.Map<java.time.LocalDate, java.lang.Long> 在线数据分区日期与在线数据大小的对应关系，key为分区日期，value为数据大小
   *
   * @author spike.wang
   * @date 2022/8/8 17:05
   */
  Map<LocalDate, Long> listOnlineDataSize() {
    //从数据库中列出所有的数据分区名称
    List<String> logPartitions = this.listLogPartitions();

    //构建出日期和分区名称的对应关系
    Map<LocalDate, String> datePartitionListMapping = this.buildDatePartitionMapping(logPartitions);

    //开始构建数据日期与分区大小的对应关系
    Map<LocalDate, Long> dateSizeMapping = new HashMap<>(datePartitionListMapping.size());
    for (Entry<LocalDate, String> datePartitionEntry : datePartitionListMapping.entrySet()) {
      //此日期对应的数据分区
      String partitionsOfDate = datePartitionEntry.getValue();
      //计算三大日志分区总大小
      long size = this.getPartitionSize(partitionsOfDate);
      LocalDate partitionDate = datePartitionEntry.getKey();

      dateSizeMapping.put(partitionDate, size);
    }

    return dateSizeMapping;
  }

  /**
   * 列出所有的数据分区列表
   *
   * @return java.util.List<java.lang.String> 数据分区列表
   *
   * @author spike.wang
   * @date 2022/8/8 17:12
   */
  private List<String> listLogPartitions() {
    //列出所有的数据分区列表
    return new ArrayList<>(this.dataManageMapper.getDataPartitions());
  }

  /**
   * 构建数据日期与数据分区的对应关系
   *
   * @param partitionList 所有的数据分区列表
   *
   * @return java.util.Map<java.time.LocalDate, java.lang.String> map的key为数据日期，value为数据分区名称列表
   *
   * @author spike.wang
   * @date 2022/8/8 17:15
   */
  private Map<LocalDate, String> buildDatePartitionMapping(List<String> partitionList) {
    Map<LocalDate, String> datePartitionMapping = new HashMap<>();
    for (String partition : partitionList) {
      LocalDate localDate = DataPartition.getDateByPartitionName(partition);
      //符合格式的才取，不符合格式的就扔
      if (localDate != null) {
        datePartitionMapping.put(localDate, partition);
      }
    }

    return datePartitionMapping;
  }

  /**
   * 获取数据分区的大小
   *
   * @param partitionName 数据分区名称
   *
   * @return long 数据分区大小
   *
   * @author spike.wang
   * @date 2022/8/8 19:54
   */
  private long getPartitionSize(String partitionName) {
    return this.dataManageMapper.getPartitionSize(partitionName);
  }

}
