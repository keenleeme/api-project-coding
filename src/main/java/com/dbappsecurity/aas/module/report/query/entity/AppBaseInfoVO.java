package com.dbappsecurity.aas.module.report.query.entity;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.text.StrPool;
import com.dbappsecurity.aas.module.resources.entity.ResApp;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 应用基础信息视图类
 *
 * @author stream.shen
 * @ClassName AppBaseInfoVO.java
 * @createTime 2022/7/4 20:54:00
 */
@Data
@NoArgsConstructor
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
public class AppBaseInfoVO extends BaseInfoVO {

  /**
   * 应用名称
   */
  private String appName;

  /**
   * 应用系统访问次数
   */
  private Long appAccessTotalCount;

  /**
   * 应用系统访问告警次数
   */
  private Long appAccessAlarmCount;

  /**
   * 应用系统类型名称
   */
  private String appTypeName;

  /**
   * 应用IP_Port集合
   */
  private String appIpPort;

  /**
   * 应用访问者数量(应用访问来源IP数量)
   */
  private Long appVisitorCount;

  /**
   * 应用系统涉文件数量(去重)
   */
  private Long appRelateFileCount;

  /**
   * 应用系统发现时间
   */
  private LocalDateTime appDiscoverTime;

  /**
   * 应用系统最近活跃时间
   */
  private LocalDateTime appLastActiveTime;

  public AppBaseInfoVO(ReportQueryDTO reportQueryDTO) {
    super(reportQueryDTO);
  }

  public AppBaseInfoVO setResAppInfo(ResApp resApp) {
    if(CharSequenceUtil.isNotBlank(resApp.getAppNameUser())){
      this.appName = resApp.getAppNameUser();
    }else {
      this.appName = resApp.getAppName();
    }
    this.appTypeName = resApp.getAppMainClass() + StrPool.SLASH + resApp.getAppSubClass();
    this.appDiscoverTime = resApp.getDiscoverTime();
    this.appLastActiveTime = resApp.getLastActiveTime();
    this.appIpPort = resApp.getAppIpPortCommandStr();
    return this;
  }

}
