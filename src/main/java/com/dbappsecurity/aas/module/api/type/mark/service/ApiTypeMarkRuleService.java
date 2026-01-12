package com.dbappsecurity.aas.module.api.type.mark.service;


import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.dbappsecurity.aas.common.enums.SourceEnum;
import com.dbappsecurity.aas.module.api.type.mark.entity.ApiTypeMarkRuleQuery;
import com.dbappsecurity.aas.module.api.type.mark.entity.ApiTypeMarkRuleBO;

import com.dbappsecurity.aas.module.api.type.mark.entity.ApiTypeMarkRule;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.module.api.type.mark.mapper.ApiTypeMarkRuleMapper;
import com.dbappsecurity.aas.module.audit.log.entity.enums.YesNoEnum;
import java.util.Collection;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;
import com.baomidou.mybatisplus.core.conditions.Wrapper;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.common.Pages;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import cn.hutool.core.text.CharSequenceUtil;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;


/**
 * API类型打标规则 服务类
 *
 * @author stream.shen
 * @createTime 2024/01/11 10:47:00
 */
@Service
public class ApiTypeMarkRuleService extends
    ServiceImpl<ApiTypeMarkRuleMapper, ApiTypeMarkRule> {

  private final ApiTypeMarkGraphHandler apiTypeMarkGraphHandler;

  private final ApiTypeMarkClearHandler apiTypeMarkClearHandler;

  public ApiTypeMarkRuleService(ApiTypeMarkGraphHandler apiTypeMarkGraphHandler, ApiTypeMarkClearHandler apiTypeMarkClearHandler) {
    this.apiTypeMarkGraphHandler = apiTypeMarkGraphHandler;
    this.apiTypeMarkClearHandler = apiTypeMarkClearHandler;
  }

  /**
   * 新增API类型打标规则
   *
   * @param apiTypeMarkRule 新增API类型打标规则实体对象
   *
   * @return com.dbappsecurity.aas.module.api.type.mark.entity.ApiTypeMarkRule
   *
   * @author stream.shen
   * @date 2024/01/11 10:47:00
   */
  public ApiTypeMarkRuleBO addApiTypeMarkRule(ApiTypeMarkRuleBO apiTypeMarkRule) {
    boolean isExists = new LambdaQueryChainWrapper<>(this.getBaseMapper())
        .eq(ApiTypeMarkRule::getApiTypeMarkRuleName, apiTypeMarkRule.getApiTypeMarkRuleName())
        .exists();
    if (isExists) {
      //apiTypeMarkRuleName名称不能重复，如果重复返回提示信息
      throw ServiceExceptionUtil.buildException(ExceptionEnum.API_TYPE_MARK_RULE_ERROR, "1");
    }
    apiTypeMarkRule.setApiTypeMarkRuleSource(SourceEnum.USER);
    this.baseMapper.insert(apiTypeMarkRule);
    this.apiTypeMarkGraphHandler.loadGraphMap();
    return apiTypeMarkRule;
  }

  /**
   * 修改API类型打标规则
   *
   * @param apiTypeMarkRule 修改API类型打标规则实体对象
   *
   * @return com.dbappsecurity.aas.module.api.type.mark.entity.ApiTypeMarkRule
   *
   * @author stream.shen
   * @date 2024/01/11 10:47:00
   */
  @Transactional(rollbackFor = Exception.class)
  public ApiTypeMarkRuleBO updateApiTypeMarkRule(ApiTypeMarkRuleBO apiTypeMarkRule) {
    //校验修改是否会导致出现环结构
    List<String> apiTypeMarkRuleNames = apiTypeMarkGraphHandler
        .check(apiTypeMarkRule.getApiTypeMarkRuleConfig(), apiTypeMarkRule.getApiTypeMarkRuleId());
    if (CollectionUtil.isNotEmpty(apiTypeMarkRuleNames)) {
      //修改API类型打标规则失败，当前修改将导致API类型打标规则之间产生循环引用，请确保未选择以下API类型作为打标规则：
      throw ServiceExceptionUtil.buildException(ExceptionEnum.API_TYPE_MARK_RULE_ERROR, "2",
          CollectionUtil.join(apiTypeMarkRuleNames, "、"));
    }
    this.updateById(apiTypeMarkRule);
    this.apiTypeMarkGraphHandler.loadGraphMap();
    ApiTypeMarkRule rule = this.getById(apiTypeMarkRule.getApiTypeMarkRuleId());
    BeanUtil.copyProperties(rule, apiTypeMarkRule);
    return apiTypeMarkRule;
  }

  /**
   * 查询API类型打标规则列表
   *
   * @param apiTypeMarkRule API类型打标规则查询条件对象
   *
   * @return com.dbappsecurity.aas.common.Pages<com.dbappsecurity.aas.module.api.type.mark.entity.ApiTypeMarkRule>
   *
   * @author stream.shen
   * @date 2024/01/11 10:47:00
   */
  public Pages<ApiTypeMarkRule> getApiTypeMarkRulePages(ApiTypeMarkRuleQuery apiTypeMarkRule) {
    Page<ApiTypeMarkRule> apiTypeMarkRulePage = new LambdaQueryChainWrapper<>(this.getBaseMapper())
        .select(ApiTypeMarkRule::getApiTypeMarkRuleId,
            ApiTypeMarkRule::getApiTypeMarkRuleName,
            ApiTypeMarkRule::getApiTypeMarkRuleComment,
            ApiTypeMarkRule::getApiTypeMarkRuleSource,
            ApiTypeMarkRule::getApiTypeMarkRuleStatus,
            ApiTypeMarkRule::getApiTypeMarkRuleConfig)
        .like(CharSequenceUtil.isNotBlank(apiTypeMarkRule.getApiTypeMarkRuleName()),
            ApiTypeMarkRule::getApiTypeMarkRuleName, apiTypeMarkRule.getApiTypeMarkRuleName())
        .in(CharSequenceUtil.isNotBlank(apiTypeMarkRule.getApiTypeMarkRuleSource()),
            ApiTypeMarkRule::getApiTypeMarkRuleSource,
            CharSequenceUtil.split(apiTypeMarkRule.getApiTypeMarkRuleSource(),
                StringPool.COMMA, 0, true, true))
        .in(CharSequenceUtil.isNotBlank(apiTypeMarkRule.getApiTypeMarkRuleStatus()),
            ApiTypeMarkRule::getApiTypeMarkRuleStatus,
            CharSequenceUtil.split(apiTypeMarkRule.getApiTypeMarkRuleStatus(),
                StringPool.COMMA, 0, true, true))
        .page(apiTypeMarkRule.getPages().toMpPage());
    return Pages.fromMpPage(apiTypeMarkRulePage);
  }

  /**
   * 获取单个API类型打标规则
   *
   * @param apiTypeMarkRuleId API类型打标规则ID
   *
   * @return com.dbappsecurity.aas.module.api.type.mark.entity.ApiTypeMarkRuleVO
   *
   * @author stream.shen
   * @date 2024/01/11 10:47:00
   */
  public ApiTypeMarkRule getApiTypeMarkRule(Long apiTypeMarkRuleId) {
    ApiTypeMarkRule apiTypeMarkRule = this.getById(apiTypeMarkRuleId);
    if (ObjectUtil.isNull(apiTypeMarkRule)) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_ERROR, "1");
    }
    return apiTypeMarkRule;
  }

  /**
   * 删除API类型打标规则
   *
   * @param apiTypeMarkRuleIds API类型打标规则主键ID集合
   * @param isClearHistoryApiTypeMark 清理历史API类型打标数据标识：0否 1是
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.api.type.mark.entity.ApiTypeMarkRuleVO>
   *
   * @author stream.shen
   * @date 2024/01/11 10:47:00
   */
  @Transactional(rollbackFor = Exception.class)
  public ArrayList<ApiTypeMarkRule> delete(Collection<Long> apiTypeMarkRuleIds, Integer isClearHistoryApiTypeMark) {
    if (CollectionUtil.isEmpty(apiTypeMarkRuleIds)) {
      return new ArrayList<>(0);
    }

    long systemCount = new LambdaQueryChainWrapper<>(this.getBaseMapper())
        .in(ApiTypeMarkRule::getApiTypeMarkRuleId, apiTypeMarkRuleIds)
        .eq(ApiTypeMarkRule::getApiTypeMarkRuleSource,SourceEnum.SYSTEM)
        .count();
    if (systemCount > 0) {
      log.warn("当前删除的API类型打标规则包含系统内置，不可进行删除");
      throw ServiceExceptionUtil.buildException(ExceptionEnum.OPERATION_NOT_EXECUTABLE, "1", "当前删除的API类型打标规则包含系统内置，不可进行删除");
    }

    Wrapper<ApiTypeMarkRule> wrapper = new LambdaQueryChainWrapper<>(this.baseMapper)
        .in(ApiTypeMarkRule::getApiTypeMarkRuleId, apiTypeMarkRuleIds)
        .eq(ApiTypeMarkRule::getApiTypeMarkRuleSource,SourceEnum.USER)
        .getWrapper();
    List<ApiTypeMarkRule> apiTypeMarkRuleList = this.baseMapper.selectList(wrapper);
    if(CollectionUtil.isNotEmpty(apiTypeMarkRuleList)){
      List<String> idsList = apiTypeMarkRuleList.stream().map(ApiTypeMarkRule::getApiTypeMarkRuleId).toList();
      this.checkDependenciesAboutApiTypeMarkRule(idsList);
      this.baseMapper.deleteByIds(idsList);
      this.apiTypeMarkGraphHandler.loadGraphMap();
      this.apiTypeMarkClearHandler.delete(YesNoEnum.getByValue(isClearHistoryApiTypeMark),apiTypeMarkRuleList);
    }
    return CollectionUtil.newArrayList(apiTypeMarkRuleList);
  }

  /**
   * 如果同脆弱性风险和行为风险已经存在关联关系则不允许删除，整体删除失败，并提示详细的信息给前端
   *
   * @param ids	需要删除的API类型打标规则主键ID集合
   * @return void
   * @throws
   * @author stream.shen
   * @date 2024/1/25 10:22
  */
  private void checkDependenciesAboutApiTypeMarkRule(List<String> ids){
    if(CollectionUtil.isEmpty(ids)){
      return;
    }
    //API类型打标规则 同 脆弱性风险策略的关联关系
    List<String> fragilityDependenciesDescList = this.getBaseMapper().checkDependenciesBetweenApiTypeMarkRuleAndFragilityPolicy(ids);
    //API类型打标规则 同 行为风险策略的关联关系
    List<String> behaviorDependenciesDescList = this.getBaseMapper().checkDependenciesBetweenApiTypeMarkRuleAndBehaviorPolicy(ids);
    //API类型打标规则 同 其他API类型打标规则的关联关
    List<String> apiTypeMarkDependenciesDescList = this.apiTypeMarkGraphHandler.checkDependenciesAroundApiTypeMarkRule(ids);
    StringBuilder checkSuggestion = new StringBuilder();
    if(CollectionUtil.isNotEmpty(fragilityDependenciesDescList)){
      checkSuggestion.append("请解除以下脆弱性风险策略同API类型打标规则关联关系：");
        checkSuggestion.append(CollectionUtil.join(fragilityDependenciesDescList,"、"));
        checkSuggestion.append(";");
    }
    if(CollectionUtil.isNotEmpty(behaviorDependenciesDescList)){
      checkSuggestion.append("请解除以下行为风险策略同API类型打标规则关联关系：");
      checkSuggestion.append(CollectionUtil.join(behaviorDependenciesDescList,"、"));
      checkSuggestion.append(";");
    }
    if(CollectionUtil.isNotEmpty(apiTypeMarkDependenciesDescList)){
      checkSuggestion.append("存在以下API类型规则依赖路径，请选择路径上的所有API类型规则进行删除：");
      checkSuggestion.append(CollectionUtil.join(apiTypeMarkDependenciesDescList,"，"));
      checkSuggestion.append(";");
    }
    if(!checkSuggestion.isEmpty()){
      throw ServiceExceptionUtil.buildException(ExceptionEnum.API_TYPE_MARK_RULE_ERROR,"3",checkSuggestion.toString());
    }
  }

  /**
   * 批量修改API类型打标规则状态
   *
   * @param apiTypeMarkRuleBO API类型打标规则 业务bean对象
   *
   * @return java.util.ArrayList<java.lang.String>
   *
   * @author stream.shen
   * @date 2024/1/11 19:18
   */
  public ArrayList<String> batchHandle(ApiTypeMarkRuleBO apiTypeMarkRuleBO) {
    List<String> apiTypeIdList = CharSequenceUtil.split(apiTypeMarkRuleBO.getApiTypeMarkRuleId(), StringPool.COMMA, 0,
        true, true);
    if (CollectionUtil.isNotEmpty(apiTypeIdList)) {
      new LambdaUpdateChainWrapper<>(this.getBaseMapper())
          .set(ApiTypeMarkRule::getApiTypeMarkRuleStatus, apiTypeMarkRuleBO.getApiTypeMarkRuleStatus())
          .in(ApiTypeMarkRule::getApiTypeMarkRuleId, apiTypeIdList)
          .update();
      this.apiTypeMarkGraphHandler.loadGraphMap();
      return CollectionUtil.newArrayList(apiTypeIdList);
    } else {
      return CollectionUtil.newArrayList();
    }
  }

  /**
   * API类型打标规则下拉框数据查询
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.api.type.mark.entity.ApiTypeMarkRule>
   *
   * @author stream.shen
   * @date 2024/1/19 13:44
   */
  public ArrayList<ApiTypeMarkRule> select(ApiTypeMarkRuleBO apiTypeMarkRuleBO) {
    //需要排除的API类型打标规则主键ID，因为一旦关联上会存在循环依赖 用于API类型打标规则新增修改页面下拉查询
    List<String> notInIds = apiTypeMarkGraphHandler.getLoopApiTypeMarkRuleIds(
        apiTypeMarkRuleBO.getApiTypeMarkRuleIdAvoidLoops());
    //查询apiTypeMarkRuleIdAvoidLoops指定的API类型打标规则已经添加的其他API打标类型
    List<String> existDependIds = apiTypeMarkGraphHandler.getExistDependApiTypeMarkRuleIds(apiTypeMarkRuleBO.getApiTypeMarkRuleIdAvoidLoops());
    //需要查询的API类型打标规则主键ID 用于脆弱性风险策略和行为风险策略下拉查询
    List<String> inIds = CharSequenceUtil.split(apiTypeMarkRuleBO.getApiTypeMarkRuleId(), StringPool.COMMA, 0, true,
        true);
    inIds.addAll(existDependIds);
    //inIds和notIds两个集合不应该同时都具有参数
    List<ApiTypeMarkRule> apiTypeMarkRuleList = new LambdaQueryChainWrapper<>(this.getBaseMapper())
        .select(ApiTypeMarkRule::getApiTypeMarkRuleId, ApiTypeMarkRule::getApiTypeMarkRuleStatus,
            ApiTypeMarkRule::getApiTypeMarkRuleName)
        .and(ObjectUtil.isNotNull(apiTypeMarkRuleBO.getApiTypeMarkRuleStatus())||CollectionUtil.isNotEmpty(inIds)
            ,el->el.in(ObjectUtil.isNotNull(apiTypeMarkRuleBO.getApiTypeMarkRuleStatus()),
            ApiTypeMarkRule::getApiTypeMarkRuleStatus, apiTypeMarkRuleBO.getApiTypeMarkRuleStatus())
            .or().in(CollectionUtil.isNotEmpty(inIds), ApiTypeMarkRule::getApiTypeMarkRuleId, inIds)
        ).notIn(CollectionUtil.isNotEmpty(notInIds), ApiTypeMarkRule::getApiTypeMarkRuleId, notInIds)
        .orderByDesc(ApiTypeMarkRule::getCreateTime)
        .list();
    return CollectionUtil.newArrayList(apiTypeMarkRuleList);
  }

}
