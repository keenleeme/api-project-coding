package com.dbappsecurity.aas.module.data.task;

import com.dbappsecurity.aas.module.data.entity.DataPartitionLockBO;
import java.time.LocalDate;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 数据分区锁相关服务
 *
 * @author spike.wang
 * @ClassName DataLockService.java
 * @createTime 2022/7/27 10:12:00
 */
@Slf4j
@Service
public class DataLockService {

  /**
   * 分区日期与锁对象的对应关系
   */
  private final Map<LocalDate, DataPartitionLockBO> partitionLockMapping;


  public DataLockService() {
    this.partitionLockMapping = new ConcurrentHashMap<>();
  }

  /**
   * 根据数据日期获取数据分区锁
   *
   * @param partitionDate 数据日期
   *
   * @return com.dbappsecurity.aas.module.data.entity.DataPartitionLockBO 此日期对应的数据分区锁
   *
   * @author spike.wang
   * @date 2022/8/8 21:23
   */
  public DataPartitionLockBO getLock(LocalDate partitionDate) {
    //为了保证锁的安全，此Map中的数据永不释放，一个日期只有一条数据，设备运行十年不关机也才3650条数据，对内存无压力
    return this.partitionLockMapping.computeIfAbsent(partitionDate, DataPartitionLockBO::new);
  }


}
