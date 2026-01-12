package com.dbappsecurity.aas.module.report.query.entity;

import com.dbappsecurity.aas.module.resources.entity.enums.ResStatusEnum;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 资产基本情况分析-应用清单风险API列表查询视图类
 *
 * @author stream.shen
 * @ClassName ResAppRiskAppVO.java
 * @createTime 2023/3/17 11:27:00
 */
@Data
public class ResAppRiskAppVO implements Serializable {

  /**
   * 应用主键ID
   */
  private String appId;

  /**
   * 应用域名
   */
  private String appDomain;

  /**
   * 应用状态
   */
  private ResStatusEnum appStatus;

  /**
   * 风险API次数
   */
  private Long riskApiNum;

  /**
   * 最近活跃时间
   */
  private LocalDateTime lastActiveTime;
}
