package com.dbappsecurity.aas.module.risk.behavior.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.QueryChainWrapper;
import com.dbappsecurity.aas.module.risk.behavior.RiskBehaviorRelateResApiMain;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehavior;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorHandleLog;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorIpPortRelation;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorResApiRelation;
import com.dbappsecurity.aas.module.risk.behavior.entity.enums.RiskBehaviorBodyClassEnum;
import com.dbappsecurity.aas.module.risk.behavior.mapper.RiskBehaviorHandleLogMapper;
import com.dbappsecurity.aas.module.risk.behavior.mapper.RiskBehaviorIpPortRelationMapper;
import com.dbappsecurity.aas.module.risk.behavior.mapper.RiskBehaviorMapper;
import com.dbappsecurity.aas.module.risk.behavior.mapper.RiskBehaviorResApiRelationMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.context.annotation.Lazy;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 行为风险与API资源关联表 服务类
 *
 * @author zhen.li
 * @createTime 2024/09/14 17:10:00
 */
@Service
public class RiskBehaviorResApiRelationService extends
    ServiceImpl<RiskBehaviorResApiRelationMapper, RiskBehaviorResApiRelation> {

  private final RiskBehaviorResApiRelationMapper riskBehaviorResApiRelationMapper;
  private final RiskBehaviorIpPortRelationMapper riskBehaviorIpPortRelationMapper;
  private final RiskBehaviorMapper riskBehaviorMapper;
  private final RiskBehaviorHandleLogMapper riskBehaviorHandleLogMapper;
  private final RiskBehaviorRelateResApiMain riskBehaviorRelateResApiMain;
  private final Set<String> uniqueKeySet = Collections.synchronizedSet(new HashSet<>());

  public RiskBehaviorResApiRelationService(@Lazy RiskBehaviorRelateResApiMain riskBehaviorRelateResApiMain,
      RiskBehaviorResApiRelationMapper riskBehaviorResApiRelationMapper,
      RiskBehaviorIpPortRelationMapper riskBehaviorIpPortRelationMapper,
      RiskBehaviorMapper riskBehaviorMapper,
      RiskBehaviorHandleLogMapper riskBehaviorHandleLogMapper) {
    this.riskBehaviorRelateResApiMain = riskBehaviorRelateResApiMain;
    this.riskBehaviorResApiRelationMapper = riskBehaviorResApiRelationMapper;
    this.riskBehaviorIpPortRelationMapper = riskBehaviorIpPortRelationMapper;
    this.riskBehaviorMapper = riskBehaviorMapper;
    this.riskBehaviorHandleLogMapper = riskBehaviorHandleLogMapper;
  }

  /**
   *  处理行为风险与API资源关联表
   *
   * @param riskBehaviorId   行为风险ID
   * @param apiId            API资源ID
   * @param policyBehaviorId 行为风险策略ID
   * @param auditIdAll       审计日志ID
   */
  public void handleRiskBehaviorResApiRelation(String riskBehaviorId, String apiId, String policyBehaviorId, List<Long> auditIdAll) {
    // 1、保存行为风险与API资源关联表
    this.saveRiskBehaviorResApiRelation(riskBehaviorId, apiId);
    // 2、处理行为风险可能存在的关联关系
    this.riskBehaviorRelateResApiMain.syncHandleOtherRelation(riskBehaviorId, policyBehaviorId, auditIdAll);
  }

  /**
   * 保存行为风险与API资源关联表
   *
   * @param riskBehaviorId 行为风险ID
   * @param apiId          API资源ID
   *
   * @author zhen.li
   * @date 2024/9/14 17:16
   */
  public void saveRiskBehaviorResApiRelation(String riskBehaviorId, String apiId) {
    if (CharSequenceUtil.hasBlank(riskBehaviorId, apiId)) {
      log.error("行为风险ID或API资源ID为空，无法保存行为风险与API资源关联表");
      return;
    }
    // 拼成唯一键
    String uniqueKey = riskBehaviorId + "_" + apiId;
    // 判断缓存中是否包含该唯一键，若包含，则直接返回
    if (uniqueKeySet.contains(uniqueKey)) {
      if (log.isDebugEnabled()) {
        log.warn("该行为风险与API资源的关联关系已存在");
      }
      return;
    }
    // 保存行为风险与API资源关联表
    try {
      // 查询行为风险与API资源关联表中是否存在该记录
      LambdaQueryWrapper<RiskBehaviorResApiRelation> queryWrapper = new LambdaQueryWrapper<>();
      queryWrapper.eq(RiskBehaviorResApiRelation::getRiskBehaviorId, riskBehaviorId)
          .eq(RiskBehaviorResApiRelation::getApiId, apiId);
      if (CollUtil.isNotEmpty(this.baseMapper.selectList(queryWrapper))) {
        if (log.isDebugEnabled()) {
          log.warn("该行为风险与API资源的关联关系已存在");
        }
        return;
      }

      RiskBehaviorResApiRelation riskBehaviorResApiRelation = new RiskBehaviorResApiRelation()
          .setRiskBehaviorId(riskBehaviorId)
          .setApiId(apiId);
      this.baseMapper.insert(riskBehaviorResApiRelation);
    } catch (DuplicateKeyException e) {
      if (log.isDebugEnabled()) {
        log.error("该行为风险与API资源的关联关系已存在，无需重复保存。");
      }
    } catch (Exception e) {
      log.error("保存行为风险与API资源关联表时发生错误。", e);
    } finally {
      uniqueKeySet.add(uniqueKey);
    }
  }

  /**
   * 根据API资源ID集合获取行为风险ID集合
   *
   * @param resApiIdList API资源ID集合
   * @return java.util.Set<java.lang.String>
   *
   * @author zhen.li
   * @date 2024/10/12 15:44
  */
  public Set<String> getRiskBehaviorIdListByApiIdList(List<String> resApiIdList) {
     return new LambdaQueryChainWrapper<>(this.baseMapper).in(RiskBehaviorResApiRelation::getApiId, resApiIdList)
         .list().stream().map(RiskBehaviorResApiRelation::getRiskBehaviorId).collect(Collectors.toSet());
  }

  /**
   * 根据行为风险ID获取API资源ID集合
   *
   *
   * @param riskBehaviorId 行为风险ID集合
   * @return java.util.List<java.lang.String>
   *
   * @author zhen.li
   * @date 2024/10/12 15:44
   */
  public List<String> getApiIdListByRiskBehaviorId(String riskBehaviorId) {
    return new LambdaQueryChainWrapper<>(this.baseMapper).eq(RiskBehaviorResApiRelation::getRiskBehaviorId, riskBehaviorId)
        .list().stream().map(RiskBehaviorResApiRelation::getApiId).toList();
  }

  /**
   * 处理行为风险与API资源关联表，删除与API资源ID相关的记录
   *
   * @param resApiIdList API资源ID集合
   */
  public void handleRiskBehaviorResApiRelationByResApi(List<String> resApiIdList) {
    LambdaQueryWrapper<RiskBehaviorResApiRelation> wrapper = new LambdaQueryWrapper<>();
    wrapper.in(RiskBehaviorResApiRelation::getApiId, resApiIdList);
    this.baseMapper.delete(wrapper);
  }

  /**
   * 处理行为风险与API资源关联表，删除与行为风险资源ID相关的记录
   *
   * @param riskBehaviorIdList 行为风险资源ID集合
   */
  public void handleRiskBehaviorResApiRelationByRiskBehavior(Collection<String> riskBehaviorIdList) {
    LambdaQueryWrapper<RiskBehaviorResApiRelation> wrapper = new LambdaQueryWrapper<>();
    wrapper.in(RiskBehaviorResApiRelation::getRiskBehaviorId, riskBehaviorIdList);
    this.baseMapper.delete(wrapper);
  }

  /**
   * API资源后处理行为风险与API资源关联表
   *
   * @param apiId        合并后的API资源ID
   * @param resApiIdList 被合并的API资源ID集合
   *
   * @author zhen.li
   * @date 2024/9/30 11:09
   */
  @Transactional
  public void handleRiskBehaviorResApiRelationByResApiMerge(String apiId, List<String> resApiIdList) {
    // 根据所有的API资源ID查询关联的行为风险ID集合
    resApiIdList.add(apiId);
    List<String> riskBehaviorIdList = new LambdaQueryChainWrapper<>(this.baseMapper).in(RiskBehaviorResApiRelation::getApiId,
        resApiIdList).list().stream().map(RiskBehaviorResApiRelation::getRiskBehaviorId).distinct().toList();
    if (CollUtil.isNotEmpty(riskBehaviorIdList)) {
      for (String riskBehaviorId : riskBehaviorIdList) {
        // 删除行为风险与API资源关联表中与行为风险ID相关的记录
        LambdaQueryWrapper<RiskBehaviorResApiRelation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RiskBehaviorResApiRelation::getRiskBehaviorId, riskBehaviorId)
            .in(RiskBehaviorResApiRelation::getApiId, resApiIdList);
        this.baseMapper.delete(wrapper);

        // 新增行为风险与API资源关联表中行为风险ID相关的记录
        this.saveRiskBehaviorResApiRelation(riskBehaviorId, apiId);
      }
    }
  }


  /**
   * 合并API维度触发的行为风险
   *
   * @param mergedApiId	合并后的api主键id
   * @param apiIdList 被合并的api主键id集合
   * @return void
   * @throws
   * @author stream.shen
   * @date 2025/3/13 14:38
   */
  @Transactional
  public void mergeRiskBehaviorAfterMergeApi(String apiMethod,String apiPath, String mergedApiId, List<String> apiIdList){
    if(CollUtil.isNotEmpty(apiIdList) && CharSequenceUtil.isNotBlank(mergedApiId)){
      //将合并后的API资源id，添加进备选删除风险集合
      List<String> allApiIdList = CollectionUtil.newArrayList(apiIdList);
      allApiIdList.add(mergedApiId);
      //查询出合并后的行为风险基本数据 更新数据到数据库
      List<RiskBehavior> riskBehaviorList4MergeColumn = this.riskBehaviorMapper.findRiskBehaviorMergeColumn(allApiIdList);
      if(CollectionUtil.isEmpty(riskBehaviorList4MergeColumn)){
        return;
      }
      //合并后保留的所有行为风险主键ID集合
      List<String> riskBehaviorIdHoldList = riskBehaviorList4MergeColumn.stream().map(RiskBehavior::getRiskBehaviorId).toList();
      //所有参与合并的行为风险主键ID集合
      List<String> riskBehaviorIdAllList = riskBehaviorList4MergeColumn.stream()
          .flatMap(riskBehavior -> CharSequenceUtil.split(riskBehavior.getRiskBehaviorIdAll(), StringPool.COMMA).stream())
          .collect(Collectors.toList());
      //所有最终被删除的行为风险主键Id集合
      List<String> riskBehaviorIdDeleteList = CollectionUtil.subtractToList(riskBehaviorIdAllList,riskBehaviorIdHoldList);
      //查询获取所有不变字段数据
      JSONObject riskBehaviorBodyInfo = new JSONObject();
      riskBehaviorBodyInfo.put("apiId",mergedApiId);
      riskBehaviorBodyInfo.put("apiMethod", apiMethod);
      riskBehaviorBodyInfo.put("apiPath", apiPath);
      String riskBehaviorBodyInfoStr = riskBehaviorBodyInfo.toJSONString();
      for (RiskBehavior riskBehavior : riskBehaviorList4MergeColumn) {
        riskBehavior.setRiskBehaviorBodyInfo(riskBehaviorBodyInfoStr);
        riskBehavior.setRiskBehaviorBodyClass(RiskBehaviorBodyClassEnum.API);
        riskBehavior.setRiskBehaviorReqDataTagName(CollectionUtil.join(CollectionUtil.distinct(CharSequenceUtil.splitTrim(riskBehavior.getRiskBehaviorReqDataTagName(),StringPool.COMMA)),StringPool.COMMA));
        riskBehavior.setRiskBehaviorRspDataTagName(CollectionUtil.join(CollectionUtil.distinct(CharSequenceUtil.splitTrim(riskBehavior.getRiskBehaviorRspDataTagName(),StringPool.COMMA)),StringPool.COMMA));
      }
      List<String> riskBehaviorIdDeleteteList =  new QueryChainWrapper<>(this.riskBehaviorMapper)
          .select(RiskBehavior.RISK_BEHAVIOR_ID)
          .in(RiskBehavior.RISK_BEHAVIOR_BODY_INFO+" ->> 'apiId' ",allApiIdList)
          .eq(RiskBehavior.RISK_BEHAVIOR_BODY_CLASS,RiskBehaviorBodyClassEnum.API.getValue())
          .notIn(RiskBehavior.RISK_BEHAVIOR_ID,riskBehaviorIdHoldList)
          .list().stream().map(RiskBehavior::getRiskBehaviorId).collect(Collectors.toList());

      //删除其他行为风险
      this.riskBehaviorMapper.deleteByIds(riskBehaviorIdDeleteteList);

      //删除其他行为风险关联的风险状态处置记录
      Wrapper<RiskBehaviorHandleLog> riskBehaviorHandleLogWrapper = new QueryChainWrapper<>(this.riskBehaviorHandleLogMapper)
          .in(RiskBehaviorHandleLog.RISK_BEHAVIOR_ID,riskBehaviorIdDeleteteList)
          .getWrapper();
      this.riskBehaviorHandleLogMapper.delete(riskBehaviorHandleLogWrapper);

      //删除其他行为风险同API的关联关系
      Wrapper<RiskBehaviorResApiRelation> relationWrapper = new LambdaQueryChainWrapper<>(this.riskBehaviorResApiRelationMapper)
          .in(RiskBehaviorResApiRelation::getRiskBehaviorId,riskBehaviorIdDeleteList)
          .getWrapper();
      this.riskBehaviorResApiRelationMapper.delete(relationWrapper);

      //删除其他行为风险同端口的关联关系
      Wrapper<RiskBehaviorIpPortRelation> riskBehaviorIpPortRelationWrapper =
              new LambdaQueryChainWrapper<>(this.riskBehaviorIpPortRelationMapper)
                      .in(RiskBehaviorIpPortRelation::getRiskBehaviorId,riskBehaviorIdDeleteList)
                      .getWrapper();
      this.riskBehaviorIpPortRelationMapper.delete(riskBehaviorIpPortRelationWrapper);

      // 更新合并后的数据到数据库
      this.riskBehaviorMapper.updateById(riskBehaviorList4MergeColumn,1000);

    }
  }

  public void removeFromUniqueKeySet(List<String> uniqueKeyList){
    this.uniqueKeySet.removeAll(uniqueKeyList);
  }


}
