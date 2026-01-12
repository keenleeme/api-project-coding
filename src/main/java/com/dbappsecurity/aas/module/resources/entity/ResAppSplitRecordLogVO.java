package com.dbappsecurity.aas.module.resources.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 应用拆分记录展示类
 *
 * @author yunke.cao
 * @ClassName ResAppSplitRecordLogVO.java
 * @createTime 2025/07/04 14:07:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class ResAppSplitRecordLogVO extends ResAppSplitRecordLog {

  @Override
  public String getAppIpPort() {
    String[] appIpPorts = super.getAppIpPort().replaceAll("[{}]", "").split(",");
    return String.join("、", appIpPorts);
  }
}
