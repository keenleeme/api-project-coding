package com.dbappsecurity.aas.module.upgrade;

import java.io.Serializable;
import lombok.Data;

/**
 * 升级任务返回对象
 *
 * 目前为空，将来再填内容
 *
 * @author spike.wang
 * @ClassName UpgradeTask.java
 * @createTime 2022/9/24 10:43:00
 */
@Data
public class UpgradeTask implements Serializable {

  /**
   * 升级是否已经开始
   */
  private Boolean start = true;

}
