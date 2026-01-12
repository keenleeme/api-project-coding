package com.dbappsecurity.aas.module.dispatch.entity;

import com.dbappsecurity.aas.module.policy.apiDivision.entity.PolicyArtificialDivision;
import java.io.Serializable;
import java.util.Iterator;
import java.util.List;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 所有策略视图类
 * <br>
 * 脆弱性策略、行为策略
 *
 * @author stream.shen
 * @ClassName AllPolicyVO.java
 * @createTime 2022/12/30 15:53:00
 */
@Data
@Accessors(chain = true)
public class AllPolicyVO implements Serializable {

  /**
   * 脆弱性策略集合
   */
  private Iterator<PolicyFragilityVO> policyFragilityList;

  /**
   * 行为策略集合
   */
  private Iterator<PolicyBehaviorVO> policyBehaviorList;

  /**
   * IP字典集合
   */
  private Iterator<IpDictsVO> ipDictList;

  /**
   * app资源集合
   */
  private Iterator<ResAppVO> resAppList;

  /**
   * 行为风险指定状态应用下app资源集合
   */
  private Iterator<ResAppVO> appointAppStatusResAppList;

  /**
   * api资源集合
   */
  private Iterator<ResApiVO> resApiList;

  /**
   * 账号资源集合
   */
  private Iterator<ResAccountVO> resAccountList;

  /**
   * 数据标签配置集合
   */
  private Iterator<DataTagVO> dataTagList;

  /**
   * 数据标签二次校验规则集合
   */
  private Iterator<DataTagSecValueCheckRuleVO> dataTagSecValueCheckList;

  /**
   * 数据标签过滤规则集合
   */
  private Iterator<DataTagFilterRuleVO> dataTagValueFilterRuleList;

  /**
   * 脆弱性策略ids集合
   */
  private Iterator<PolicyIdsVO> policyIdsList;

  /**
   * URL资源集合
   */
  private Iterator<ResUrlVO> resUrlList;

  /**
   * 人工划分策略集合
   */
  private List<PolicyArtificialDivision> policyArtificialDivisionList;

}
