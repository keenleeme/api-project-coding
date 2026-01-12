package com.dbappsecurity.aas.module.log.streaming.event;

/**
 * 告警日志标签
 *
 * @author spike.wang
 * @ClassName AlarmLogTag.java
 * @createTime 2022/5/30 15:33:00
 */
public class AlarmLogTag extends AbstractLogTag {

  /**
   * 告警日志ID
   *
   * 1935680672622200
   */
  public static final String ALARM_ID = "alarmId";

  /**
   * 审计日志ID列表
   *
   * 1935680672622200
   */
  public static final String AUDIT_ID_ALL = "auditIdAll";

  /**
   * 告警等级
   *
   * 3
   */
  public static final String ALARM_LEVEL = "alarmLevel";

  /**
   * 告警等级名称
   *
   * 中危
   */
  public static final String ALARM_LEVEL_NAME = "alarmLevelName";

  /**
   * 告警名称
   *
   * 敏感数据
   */
  public static final String ALARM_NAME = "alarmName";

  /**
   * 文件日志ID
   *
   * 不对外开放
   */
  public static final String FILE_ID_ALL = "fileIdAll";

  /**
   * 文件MD5
   *
   * 不对外开放
   */
  public static final String FILE_MD5_ALL = "fileMd5All";

  /**
   * 文件名称
   *
   * 不对外开放
   */
  public static final String FILE_NAME_ALL = "fileNameAll";

  /**
   * 规则ID
   *
   * [1547138126727200768]
   */
  public static final String RULE_ID_ALL = "ruleIdAll";

  /**
   * 规则名称
   *
   * [规则1,规则2]
   */
  public static final String RULE_NAME_ALL = "ruleNameAll";

  /**
   * 匹配内容
   */
  public static final String MATCH_TEXT = "matchText";


}
