package com.dbappsecurity.aas.exception;

import lombok.Getter;

/**
 * 异常枚举。（异常消息定义在语言文件中）
 *
 * @author spike.wang
 * @ClassName ExceptionEnum.java
 * @createTime 2022/4/15 11:06:00
 */
public enum ExceptionEnum {

  /**
   * 系统异常（所有异常均无法识别之后的兜底，业务代码中不能直接抛出此异常）
   */
  SYSTEM_EXCEPTION(9999),

  /**
   * 接口入参数据异常
   */
  INTERFACE_INPUT_PARAMETER_EXCEPTION(1000),

  /**
   * 数据异常
   */
  DATA_ERROR(1001),

  /**
   * 操作不可执行
   */
  OPERATION_NOT_EXECUTABLE(1002),

  /**
   * 配置项不存在
   */
  CONFIG_NOT_EXISTS(1003),

  /**
   * 报表编码不存在
   */
  REPORT_CODE_NOT_EXISTS(1004),

  /**
   * 时间范围错误
   */
  TIME_RANGE_ILLEGAL(1005),

  /**
   * 趋势图查询 interval 参数错误
   */
  TREND_UTIL_INTERVAL_EXCEPTION(1006),

  /**
   * 告警通知发送失败
   */
  NOTIFICATION_SEND_FAIL(1007),

  /**
   * 在线数据备份数据配置值太大
   */
  ONLINE_BACKUP_DATA_CONFIG_TOO_BIG(1008),

  /**
   * 排序条件不存在
   */
  ORDER_BY_NOT_EXISTS(1009),

  /**
   * 数据维护任务执行失败
   */
  DATA_MANAGE_TASK_EXECUTE_FAILED(1010),

  /**
   * Excel导出失败
   */
  EXCEL_EXPORT_ERROR(1011),

  /**
   * 配置校验失败
   */
  CONFIG_VALIDATION_FAILED(1012),

  /**
   * 许可相关动作处理失败
   */
  LICENSE_FAILED(1013),

  /**
   * 许可激活未完成（不一定是失败）
   */
  LICENSE_ACTIVATION_UNFINISHED(1014),

  /**
   * 应用升级失败
   */
  UPGRADE_FAILED(1015),

  /**
   * 数据不可删除
   */
  DATA_CANNOT_BE_DELETED(1016),

  /**
   * AiGent接口调用出错
   */
  AIGENT_API_CALL_FAILED(1017),

  /**
   * AiGent升级失败
   */
  AIGENT_UPGRADE_FAILED(1018),

  /**
   * 引擎配置更新失败
   */
  ENGINE_CONFIG_UPDATE_FAILED(1019),

  /**
   * 数据重复
   */
  DATA_DUPLICATION(1020),

  /**
   * 数据格式校验失败
   */
  DATA_FORMAT_VERIFICATION(1021),
  /**
   * 文件不存在
   */
  FILE_NOT_EXISTS(1022),
  /**
   * Aidsc对接异常
   */
  AIDSC_ERROR(1023),
  /**
   * 导入策略相关动作处理失败
   */
  IMPORT_POLICY_FAILED(1024),

  /**
   * 应用合并
   */
  APP_MERGE(1025),
  /**
   * 配置同步失败
   */
  CONFIG_SYNC_FAILED(1026),

  /**
   * Agent操作失败
   */
  AGENT_OPERATE_FAILED(1027),

  /**
   * Agent不存在
   */
  AGENT_NOT_EXISTS(1028),

  /**
   * Agent状态非法，无法修改Agent状态
   */
  AGENT_STATE_ILLEGAL(1029),

  /**
   * Agent接口参数错误
   */
  AGENT_PARAM_ERROR(1030),

  /**
   * Agent自检异常
   */
  AGENT_SELF_CHECK_ERROR(1031),

  /**
   * SSL流量解密异常
   */
  SSL_ERROR(1032),

  /**
   * API类型打标规则异常
   */
  API_TYPE_MARK_RULE_ERROR(1033),

  /**
   * 日志审计对接配置更新失败
   */
  LOG_DOCKING_CONFIG_UPDATE_FAILED(1034),

  /**
   * 敏感数据掩码：正则非法
   */
  SENSITIVE_SHIELD_PATTERN_VALIDITY(1035),

  /**
   * 敏感数据掩码：新增失败
   */
  SENSITIVE_SHIELD_INSERT_FAILED(1036),

  /**
   * 敏感数据掩码：修改失败
   */
  SENSITIVE_SHIELD_UPDATE_FAILED(1037),

  /**
   * agent标签名称不能为空
   */
  AGENT_TAG_NAME_CANNOT_BE_EMPTY(1038),

  /**
   * agent标签名称格式错误
   */
  AGENT_TAG_NAME_FORMAT_ERROR(1039),

  /**
   * agent标签名称不存在
   */
  AGENT_TAG_NOT_EXIST(1040),

  /**
   * agent标签正在被使用
   */
  AGENT_TAG_IS_USED(1041),

  /**
   * agent标签不能大于10个
   */
  AGENT_TAG_CAN_NOT_MORE_THAN_TEN(1042),

  /**
   * 线程中断异常
   */
  THREAD_INTERRUPT_EXCEPTION(1043),

  /**
   * 应用拆分异常
   */
  APP_SPLIT_NO_SRC_APP_ID_EXCEPTION(1044),

  /**
   * 恒脑接口调用失败
   */
  HENGNAO_API_CALL_FAILED(1045),

  /**
   * 应用名称导入异常
   */
  APP_NAME_IMPORT_EXCEPTION(1046),

  /**
   * cmd 命令执行失败
   */
  CMD_EXECUTE_FAIL_EXCEPTION(1047),

  /**
   * tcpdump列表异常
   */
  TCPDUMP_LIST_EXCEPTION(1048),

  /**
   * PCAP 重放异常
   */
  PCAP_ERROR(1049),

  /**
   * API资源参数化任务异常
   */
  RES_API_PARAM_TASK_ERROR(1050),

  /**
   * 资产组权限异常
   */
  RES_GROUP_AUTH_ERROR(1051);

  /**
   * 错误码
   */
  @Getter
  private final int code;


  ExceptionEnum(int code) {
    this.code = code;
  }
}
