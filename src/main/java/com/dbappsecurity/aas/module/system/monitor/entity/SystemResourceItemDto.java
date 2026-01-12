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
 * @author ning.liu
 * @ClassName systemMonitorItemDto.java
 * @createTime 2022/7/29 9:52:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ToString(callSuper = true)
public class SystemResourceItemDto implements Serializable {
  List<SystemResourceItem> data = new ArrayList<>();
}
