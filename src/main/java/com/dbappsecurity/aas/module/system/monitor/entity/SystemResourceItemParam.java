package com.dbappsecurity.aas.module.system.monitor.entity;

import cn.hutool.core.date.DateUtil;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.Accessors;


/**
 * 系统监控项查询参数
 *
 * @author lxq
 * @ClassName SystemResourceItemParam.java
 * @createTime 2023/9/29 9:37:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ToString(callSuper = true)
public class SystemResourceItemParam {
  Long startTime = (DateUtil.current()-1000*60*10)/1000;
  Long endTime = DateUtil.current()/1000;
  String systemResourceItemKey;


}
