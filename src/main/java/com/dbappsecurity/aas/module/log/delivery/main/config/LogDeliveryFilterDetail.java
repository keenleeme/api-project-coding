package com.dbappsecurity.aas.module.log.delivery.main.config;

import com.dbappsecurity.aas.common.json.CommaList;
import com.dbappsecurity.aas.module.audit.log.entity.AlarmLog.AlarmLevelEnum;
import com.dbappsecurity.aas.module.resources.entity.enums.ResStatusEnum;
import java.util.List;
import lombok.Data;

/**
 * 日志外送过滤信息配置
 *
 * @author spike.wang
 * @ClassName LogDeliveryFilterDetail.java
 * @createTime 2022/5/30 15:17:00
 */
@Data
public class LogDeliveryFilterDetail {

  /**
   * 应用层协议：多个协议用逗号隔开
   */
  @CommaList
  private String protoApp;

  /**
   * 严重等级
   * {@link AlarmLevelEnum}
   */
  private List<Integer>alarmLevel;

  /**
   * 应用状态
   * {@link ResStatusEnum}
   */
  private List<String> appStatus;


}
