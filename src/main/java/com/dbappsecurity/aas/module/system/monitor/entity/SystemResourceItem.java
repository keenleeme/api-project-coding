package com.dbappsecurity.aas.module.system.monitor.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 系统监控项-前端返回
 *
 * @author lxq
 * @ClassName SystemResourceItem.java
 * @createTime 2022/7/29 9:52:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ToString(callSuper = true)
public class SystemResourceItem implements Serializable {
  /**
   * 系统监控项id
   */
  String systemResourceItemKey;
  /**
   * 系统监控项结果数据
   */
  List<SystemResourceItemValueDto> systemResourceItemValues = new ArrayList<>();

}
