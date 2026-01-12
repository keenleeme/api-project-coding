package com.dbappsecurity.aas.module.hengnao.entity;

import com.dbappsecurity.aas.module.system.config.annotation.SystemConfigField;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * API对接恒脑系统配置
 *
 * @author zhen.li
 * @ClassName HengnaoConfig.java
 * @createTime 2024/4/1 10:27:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ToString
public class HengnaoDbConfig implements Serializable {

  private static final String CONFIG_GROUP = "hengnao";

  /**
   * 对接恒脑是否启用
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "hengnaoEnable")
  private String hengnaoEnable;

  /**
   * 对接恒脑设备上线时间
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "installTime")
  private Long installTime;

  /**
   * 对接恒脑聚合API批量调用大小 默认: 1000
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "batchSize")
  private Integer batchSize;

  /**
   * 对接恒脑应用标识
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "appKey")
  private String appKey;

  /**
   * 对接恒脑应用密钥
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "appSecret", encrypt = true)
  private String appSecret;

  /**
   * 对接恒脑服务地址
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "serverUrl")
  private String serverUrl;

  /**
   * 对接恒脑API研判ID
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "apiJudgeId")
  private String apiJudgeId;

  /**
   * 对接恒脑API聚合ID
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "apiAggregateId")
  private String apiAggregateId;

  /**
   *  对接恒脑API打标ID
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "apiMarkId")
  private String apiMarkId;

  /**
   * 对接恒脑上次执行时间
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "lastExecuteTime")
  private String lastExecuteTime;

  /**
   * AI自动纠偏是否启用
   * 默认开启,将相信AI处理的结果,自动对资产和风险进行处理
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "aiAutoCorrectEnable")
  private String aiAutoCorrectEnable;

  /**
   * 小安小恒机器人是否启用 开关不受恒脑
   * 开关打开,系统将启用小安小恒机器人,开启智能问答
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "anHengRobotEnable")
  private String anHengRobotEnable;

  /**
   * 对接恒脑最大连接数
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "maxConnectCount")
  private Integer maxConnectCount;

  /**
   * 对接恒脑最大报文长度
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "maxPacketLength")
  private Integer maxPacketLength;

  /**
   * 对接恒脑API打标最大报文长度
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "apiMarkMaxPacketLength")
  private Integer apiMarkMaxPacketLength;

  /**
   * 对接恒脑风险研判ID
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "riskFragilityJudgeId")
  private String riskFragilityJudgeId;

  /**
   * 对接恒脑行为风险研判ID
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "riskBehaviorJudgeId")
  private String riskBehaviorJudgeId;

  /**
   * 对接恒脑智能体研判的风险策略名称
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "intelligenceJudgePolicyName")
  private String intelligenceJudgePolicyName;

  /**
   * 对接恒脑攻击性风险研判开关
   * <p>默认开启：enable 针对海量客户现场设置成禁用 disable</p>
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "attackRiskJudgeEnable")
  private String attackRiskJudgeEnable;

  /**
   * 对接恒脑AI自动解读API是否启用 enable: 启用 disable:禁用 默认启用
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "aiAutoInterpretationApiEnable")
  private String aiAutoInterpretationApiEnable;

  /**
   * 行为风险的账号暴力破解每批次报文条数
   */
  @SystemConfigField(group = CONFIG_GROUP, key = "accountBruteForcePacketCount")
  private Integer accountBruteForcePacketCount;

}
