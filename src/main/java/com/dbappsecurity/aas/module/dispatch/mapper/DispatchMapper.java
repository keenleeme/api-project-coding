package com.dbappsecurity.aas.module.dispatch.mapper;

import com.dbappsecurity.aas.module.dispatch.entity.*;

import java.util.List;

import com.dbappsecurity.aas.module.dispatch.entity.*;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * Dispatch Mapper 接口
 *
 * @author stream.shen
 * @ClassName DispatchMapper.java
 * @createTime 2022/4/24 14:13:00
 */
@Mapper
public interface DispatchMapper {

  /**
   * 查询所有IP字典
   *
   * @return java.util.List<com.dbappsecurity.aas.module.dispatch.entity.AllIpDictVO>
   *
   * @author stream.shen
   * @date 2022/5/10 17:38
   */
  List<IpDictsVO> findIpDicts(@Param("ids") List<String> ids);
  
  /**
   * 获取所有脆弱性策略
   * 
   * @param ids	
   * @return java.util.List<com.dbappsecurity.aas.module.dispatch.entity.PolicyFragilityVO>
   * @throws 
   * @author stream.shen
   * @date 2023/1/2 17:49 
  */
  List<PolicyFragilityVO> findPolicyFragilities(@Param("ids") List<String> ids);
  /**
   * 获取所有脆弱性策略-ids
   *
   * @param ids
   * @return java.util.List<com.dbappsecurity.aas.module.dispatch.entity.PolicyIdsVO>
   * @throws
   * @author lxq
   * @date 2023/06/06 17:49
   */
  List<PolicyIdsVO> findPolicyIds(@Param("ids") List<String> ids);
  /**
   * 获取所有行为策略
   * 
   * @param ids	
   * @return java.util.List<com.dbappsecurity.aas.module.dispatch.entity.PolicyBehaviorVO>
   * @throws 
   * @author stream.shen
   * @date 2023/1/2 16:15 
  */
  List<PolicyBehaviorVO> findPolicyBehaviors(@Param("ids") List<String> ids);

  /**
   * 查询所有app资源
   *
   * @param ids
   * @return java.util.List<com.dbappsecurity.aas.module.dispatch.entity.ResAppVO>
   * @throws
   * @author stream.shen
   * @date 2023/1/2 15:17
  */
  List<ResAppVO> findResApps(@Param("ids") List<String> ids);

  /**
   * 查询所有api资源
   *
   * @param ids
   * @return java.util.List<com.dbappsecurity.aas.module.dispatch.entity.ResApiVO>
   * @throws
   * @author stream.shen
   * @date 2023/1/2 15:33
  */
  List<ResApiVO> findResApis(@Param("ids") List<String> ids);

  /**
   *查询所有URL资源
   *
   * @param ids	URL资源ID集合
   * @return java.util.List<com.dbappsecurity.aas.module.dispatch.entity.ResUrlVO>
   * @author zhen.li
   * @date 2024/1/15 17:37
  */
  List<ResUrlVO> findResUrls(@Param("ids") List<String> ids);

  /**
   * 查询所有账号资源
   *
   * @param ids
   * @return java.util.List<com.dbappsecurity.aas.module.dispatch.entity.ResAccountVO>
   * @throws
   * @author stream.shen
   * @date 2023/1/2 16:08
  */
  List<ResAccountVO> findResAccounts(@Param("ids") List<String> ids);

  /**
   * 查询所有数据标签
   *
   * @param ids
   * @return java.util.List<com.dbappsecurity.aas.module.dispatch.entity.DataTagVO>
   * @throws
   * @author stream.shen
   * @date 2023/1/2 16:13
  */
  List<DataTagVO> findDataTags(@Param("ids") List<String> ids);

  /***
   * 查询所有ip nat策略配置信息，根据优先级递增排序
   *
   * @param
   * @return java.util.List<com.dbappsecurity.aas.module.dispatch.entity.AllIpNatPolicyVO>
   * @throws
   * @author stream.shen
   * @date 2023/3/30 15:09
  */
  List<AllIpNatPolicyVO> findPolicyIpNats();

  /**
   * 查询所有ssl证书策略配置信息
   *
   * @param
   * @return java.util.List<com.dbappsecurity.aas.module.dispatch.entity.AllSslCertPolicyVO>
   * @throws
   * @author stream.shen
   * @date 2023/3/31 16:58
  */
  List<AllSslCertPolicyVO> findPolicySslCerts();

  /**
   * 查询行为风险策略内配置的指定状态应用下应用资源ID集合
   *
   * @return java.util.List<java.lang.String>
   * @author zhen.li
   * @date 2024/1/10 9:08
  */
  List<String> findResAppIdListByAppStatus();

  /**
   * 获取所有API类型打标规则
   *
   * @param ids
   * @return java.util.List<com.dbappsecurity.aas.module.dispatch.entity.AllApiTypeMarkRuleVO>
   * @throws
   * @author stream.shen
   * @date 2023/1/2 17:49
   */
  List<AllApiTypeMarkRuleVO> findRuleApiTypeMarks(@Param("ids") List<String> ids);

}
