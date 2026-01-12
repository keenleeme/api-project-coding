package com.dbappsecurity.aas.module.data.entity;

import java.io.Serializable;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 数据远程备份测试结果VO
 *
 * @author spike.wang
 * @ClassName DataRemoteBackupConfigTestVO.java
 * @createTime 2022/7/26 17:21:00
 */
@Data
@Accessors(chain = true)
public class DataRemoteBackupConfigTestVO implements Serializable {

  /**
   * 数据远程备份测试是否成功
   */
  private Boolean remoteBackupTestSuccess;

  /**
   * 远程数据备份测试结果描述
   */
  private String remoteBackupTestDesc;

}
