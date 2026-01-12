package com.dbappsecurity.aas.config;

import cn.hutool.extra.spring.SpringUtil;
import com.dbappsecurity.aas.config.license.LicenseConfig;
import com.dbappsecurity.aas.module.content.analysis.AnalysisConfig;
import com.dbappsecurity.aas.module.aidsc.delivery.AidscYmlConfig;
import com.dbappsecurity.aas.module.pcap.config.PcapConfig;
import com.dbappsecurity.aas.module.report.query.service.FrontPageConfig;
import java.time.Duration;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 应用配置信息
 *
 * @author spike.wang
 * @ClassName AppConfig.java
 * @createTime 2022/4/15 10:51:00
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "app")
@EnableConfigurationProperties(TcpdumpConfig.class)
public class AppConfig {

  /**
   * Excel模板文件存放路径
   */
  private String excelTemplateFilePath;

  /**
   * 审计日志Excel导出模板文件名称
   */
  private String excelTemplateAuditLogName;

  /**
   * 告警日志Excel导出模板文件名称
   */
  private String excelTemplateAlarmLogName;

  /**
   * Agent标签Excel导出模板文件名称
   */
  private String excelTemplateAgentTagRelationName;
  /**
   * 应用资源Excel导出模板文件名称
   */
  private String excelTemplateResAppName;

  /**
   * API资源Excel导出模板文件名称
   */
  private String excelTemplateResApiName;

  /**
   * URL资源Excel导出模板文件名称
   */
  private String excelTemplateResUrlName;

  /**
   * 账号资源Excel导出模板文件名称
   */
  private String excelTemplateResAccountName;

  /**
   * 文件资源Excel导出模板文件名称
   */
  private String excelTemplateResFileName;

  /**
   * 脆弱性风险Excel导出模板文件名称
   */
  private String excelTemplateRiskFragilityName;

  /**
   * 行为风险Excel导出模板文件名称
   */
  private String excelTemplateRiskBehaviorName;

  /**
   * 账号调用接口次数Excel导出模板文件名称
   */
  private String excelTemplateResAccountAccessApiTimesName;
  /**
   * 业务数据标签导出模板文件名称
   */
  private String excelTemplateDataTagBusinessName;

  /**
   * 批量导入应用名称模板文件名称
   */
  private String excelTemplateImportResAppNameTemplateName;

  /**
   * 应用名称导入结果导出模板文件名称
   */
  private String excelTemplateResAppNameImportResultName;

  /**
   * Excel文件导出暂存目录
   */
  private String excelExportDir;

  /**
   * JSON文件导出暂存目录
   */
  private String jsonExportDir;

  /**
   * 配置模板文件存放路径
   */
  private String confTemplateFilePath;

  /**
   * 缓存目录路径
   */
  private String cachePath;

  /**
   * API资源和文件资源默认敏感数据标签名称
   */
  private String defaultSensitiveDataTagName;

  /**
   * 数据出域个人数据标签
   */
  private String defaultPersonalSensitiveDataTagName;

  /**
   * 账号提取内部使用的HTTP登录配置路径
   */
  private String accountPickHttpLoginConfPath;

  /**
   * 日志流处理相关配置
   */
  private StreamingConfig streaming;

  /**
   * 日志外送相关配置
   */
  private LogDeliveryConfig logDelivery;

  /**
   * 通知发送相关配置
   */
  private NotificationConfig notification;

  /**
   * 文件分析相关配置
   */
  private AnalysisConfig analysis = new AnalysisConfig();

  /**
   * 数据维护（备份清理等）相关配置
   */
  private DataManageConfig dataManage;

  /**
   * 数据安全管控平台相关配置参数
   */
  private AidscYmlConfig aidsc;

  /**
   * DAS-License 相关配置
   */
  private LicenseConfig license;

  /**
   * 应用升级包相关配置
   */
  private UpgradeConfig upgrade;

  /**
   * 用户配置数据处理相关配置
   */
  private UserConfigDataConfig userConfigData;

  /**
   * 引擎管理相关配置
   */
  private EngineManagementConfig engineManagement;

  /**
   * 分布式相关配置
   */
  private DistributedSystemConfig distributedSystem;

  /**
   * Agent相关配置
   */
  private AgentAppConfig agent;

  /**
   * API资源采集配置
   */
  private ApiCollectingConfig apiCollecting;

  /**
   * URL资源采集配置
   */
  private UrlCollectingConfig urlCollecting;

  /**
   * 应用资源采集配置
   */
  private AppCollectingConfig appCollecting;

  /**
   * 行为风险采集配置
   */
  private RiskBehaviorCollectingConfig riskBehaviorCollecting;

  /**
   * 脆弱性风险采集配置
   */
  private RiskFragilityCollectingConfig riskFragilityCollecting;

  /**
   * 账号资源采集配置
   */
  private AccountCollectingConfig accountCollecting;

  /**
   * 首页接口缓存
   */
  private FrontPageConfig frontPageQuery;

  /**
   * 告警日志延迟入库时间
   */
  private Duration alarmLogDelayDuration;

  /**
   * pcap放包相关配置
   */
  private PcapConfig pcapManage;

  /**
   * tcpdump抓包并发数
   */
  private TcpdumpConfig tcpdump;

  /**
   * 从Spring容器中获取当前配置实例
   *
   * @return com.dbappsecurity.aas.config.AppConfig 从Spring容器中获取到的当前配置实例
   *
   * @author spike.wang
   * @date 2022/5/30 14:35
   */
  public static AppConfig getInstance() {
    return SpringUtil.getBean("appConfig", AppConfig.class);
  }

}
