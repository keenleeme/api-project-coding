package com.dbappsecurity.aas.module.report.query.entity;

import com.dbappsecurity.aas.module.resources.entity.enums.ResLifeCycleEnum;
import java.io.Serializable;
import lombok.Data;

/**
 * 资产风险情况分析-脆弱性清单(API)查询视图类
 *
 * @author stream.shen
 * @ClassName ReportResAppApiRiskPolicyVO.java
 * @createTime 2023/3/17 11:15:00
 */
@Data
public class ReportResAppApiRiskPolicyVO implements Serializable {

  /**
   * API资源主键ID
   */
  private String apiId;

  /**
   * API请求方式
   */
  private String apiMethod;

  /**
   * API路径
   */
  private String apiUrl;

  /**
   * API生命周期
   */
  private ResLifeCycleEnum apiLifeCycle;

  /**
   * API触发的所有策略名称集合(英文逗号间隔)
   */
  private String policyFragilityName;

  /**
   * API触发的所有策略等级集合(英文逗号间隔)
   */
  private String policyFragilityLevel;

}
