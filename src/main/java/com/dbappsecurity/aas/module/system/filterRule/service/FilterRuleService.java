package com.dbappsecurity.aas.module.system.filterRule.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.common.enums.SourceEnum;
import com.dbappsecurity.aas.module.dict.ip.service.DictIpService;
import com.dbappsecurity.aas.module.license.service.DataEyeConfigService;
import com.dbappsecurity.aas.module.system.filterRule.entity.FilterRule;
import com.dbappsecurity.aas.module.system.filterRule.entity.FilterRuleBO;
import com.dbappsecurity.aas.module.system.filterRule.entity.FilterRuleForResourceBO;
import com.dbappsecurity.aas.module.system.filterRule.entity.FilterRuleQuery;
import com.dbappsecurity.aas.module.system.filterRule.entity.FilterRuleVO;
import com.dbappsecurity.aas.module.system.filterRule.mapper.FilterRuleMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 服务类
 *
 * @author zhen.li
 * @createTime 2022/09/02 09:37:00
 */
@Slf4j
@Service
public class FilterRuleService extends ServiceImpl<FilterRuleMapper, FilterRule> {

  private static final String SECURITY_DOMAIN_STR = "安全域";

  private final DictIpService dictIpService;
  private final DataEyeConfigService dataEyeConfigService;

  public FilterRuleService(DictIpService dictIpService, DataEyeConfigService dataEyeConfigService) {
    this.dictIpService = dictIpService;
    this.dataEyeConfigService = dataEyeConfigService;
  }

  /**
   * 获取过滤规则信息
   *
   * @param query 过滤规则 分页查询条件bean对象
   * @return com.dbappsecurity.aas.common.Pages<FilterRuleVO>
   * @author zhen.li
   * @date 2022/9/2 10:53
   */
  public Pages<FilterRuleVO> getFilterRulePages(FilterRuleQuery query) {
    query.setFilterRuleType(dataEyeConfigService.getDataEyeRuleTypeEnum());
    Page<FilterRuleVO> pages = this.baseMapper.findFilterRulePages(query.getPages().toMpPage(), query);
    List<FilterRuleVO> list = pages.getRecords().stream().peek(v -> {
      JSONArray jsonArray = new JSONArray();
      JSONArray array = JSONObject.parseArray(v.getFilterRuleConfig());
      for (Object obj : array) {
        JSONObject config = JSONObject.parseObject(JSONObject.toJSONString(obj));
        String filterType = config.getString("filterType");
        if ("urlInFile".equals(filterType)) {
          config.put("urlFilePath", "");
        }
        if ("sip".equals(filterType) || "dip".equals(filterType)) {
          JSONArray ipDictExpressionArray = config.getJSONArray("ipDictExpressionList");
          List<String> ipDictExpressionList = ipDictExpressionArray.toJavaList(String.class);
          if (ipDictExpressionArray.contains(SECURITY_DOMAIN_STR)) {
            Set<String> dictIpExpressionSet = dictIpService.getAllDomainDictIpExpression();
            dictIpExpressionSet.addAll(ipDictExpressionList);
            dictIpExpressionSet.remove(SECURITY_DOMAIN_STR);
            config.put("filterType", filterType);
            config.put("ipDictExpressionList", CollUtil.join(dictIpExpressionSet, ","));
          }
        }
        jsonArray.add(config);
      }
      v.setFilterRuleConfigView(jsonArray.toJSONString());
    }).collect(Collectors.toList());
    pages.setRecords(list);
    return Pages.fromMpPage(pages);
  }

  /**
   * 获取过滤规则详情
   *
   * @param filterRuleId 过滤规则ID
   * @return com.dbappsecurity.aas.module.system.filterRule.entity.FilterRuleVO
   *
   * @author zhen.li
   * @date 2023/6/6 19:55
  */
  public FilterRuleVO getFilterRuleById(String filterRuleId) {
    FilterRule filterRule = this.baseMapper.selectById(filterRuleId);
    FilterRuleVO ruleVO = new FilterRuleVO();
    BeanUtil.copyProperties(filterRule, ruleVO);
    return ruleVO;
  }

  /**
   * 添加过滤规则
   *
   * @param filterRule 过滤规则 业务Bean对象
   * @return com.dbappsecurity.aas.module.system.filterRule.entity.FilterRuleBO
   * @author zhen.li
   * @date 2022/9/2 11:05
   */
  public FilterRuleBO addFilterRule(FilterRuleBO filterRule) {
    // 新增过滤规则时，黑/白 名单中的过滤规则名称不可重复，但黑和白名单之间的过滤规则名称可重复。
    if (this.existFilterRuleName(filterRule.getFilterRuleClass().getValue(), filterRule.getFilterRuleName(), null)) {
      String ruleName = filterRule.getFilterRuleClass().getDesc();
      throw ServiceExceptionUtil.buildException(ExceptionEnum.OPERATION_NOT_EXECUTABLE, "1", ruleName + "中的过滤规则名称不可重复");
    }
    filterRule.setFilterRuleSource(SourceEnum.USER);
    filterRule.setFilterRuleType(dataEyeConfigService.getDataEyeRuleTypeEnum());
    this.baseMapper.insert(filterRule);
    return filterRule;
  }

  /**
   * 判断过滤规则名称是否已存在
   *
   * @param filterRuleClass 过滤规则分类
   * @param filterRuleName  过滤规则名称
   * @param filterRuleId    过滤规则ID
   * @return boolean 过滤规则名称是否已存在
   * @author zhen.li
   * @date 2022/9/2 14:08
   */
  private boolean existFilterRuleName(String filterRuleClass, String filterRuleName, String filterRuleId) {
    List<FilterRule> filterRules = new LambdaQueryChainWrapper<>(this.baseMapper)
        .eq(StrUtil.isNotEmpty(filterRuleClass), FilterRule::getFilterRuleClass, filterRuleClass)
        .eq(StrUtil.isNotEmpty(filterRuleName), FilterRule::getFilterRuleName, filterRuleName)
        .ne(ObjectUtil.isNotNull(filterRuleId), FilterRule::getFilterRuleId, filterRuleId)
        .list();
    return CollUtil.isNotEmpty(filterRules);
  }

  /**
   * 更新过滤规则
   *
   * @param filterRuleBO 过滤规则 业务Bean对象
   * @return com.dbappsecurity.aas.module.system.filterRule.entity.FilterRuleBO
   * @author zhen.li
   * @date 2022/9/2 14:09
   */
  public FilterRuleBO updateFilterRule(FilterRuleBO filterRuleBO) {
    filterRuleBO.setFilterRuleSource(SourceEnum.USER);
    FilterRule filterRule = this.baseMapper.selectById(filterRuleBO.getFilterRuleId());
    if (ObjectUtil.isNull(filterRule)) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_ERROR, "1");
    }
    // 更新过滤规则时，黑/白 名单中的过滤规则名称不可重复，但黑和白名单之间的过滤规则名称可重复。
    if (this.existFilterRuleName(filterRuleBO.getFilterRuleClass().getValue(), filterRuleBO.getFilterRuleName(), filterRuleBO.getFilterRuleId())) {
      String ruleName = filterRule.getFilterRuleClass().getDesc();
      log.warn(ruleName + "中的过滤规则名称不可重复");
      throw ServiceExceptionUtil.buildException(ExceptionEnum.OPERATION_NOT_EXECUTABLE, "1", ruleName + "中的过滤规则名称不可重复");
    }
    if (ObjectUtil.equal(filterRule.getFilterRuleSource(), SourceEnum.SYSTEM)){
      filterRuleBO.setFilterRuleName(null);

      // 如果原有规则来源为system，则不变
      filterRuleBO.setFilterRuleSource(SourceEnum.SYSTEM);
    }
    this.baseMapper.updateById(filterRuleBO);
    return filterRuleBO;
  }

  /**
   * 删除过滤规则
   *
   * @param filterRuleId 过滤规则ID
   * @return java.util.ArrayList<FilterRuleVO>
   * @author zhen.li
   * @date 2022/9/2 14:30
   */
  public ArrayList<FilterRuleVO> deleteFilterRule(String filterRuleId) {
    if (StrUtil.isBlank(filterRuleId)) {
      return new ArrayList<>(0);
    }
    List<String> idList = CollUtil.toList(filterRuleId.split(","));
    Wrapper<FilterRule> wrapper = new LambdaQueryChainWrapper<>(this.baseMapper)
        .in(FilterRule::getFilterRuleId, idList)
        .getWrapper();
    List<FilterRule> filterRuleList = this.baseMapper.selectList(wrapper);
    if (CollUtil.isEmpty(filterRuleList)) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_ERROR, "1");
    }
    // 判断需要删除的过滤规则中是否有系统内置规则，内置规则不可删除
    long count = filterRuleList.stream().filter(v -> ObjectUtil.equal(v.getFilterRuleSource(), SourceEnum.SYSTEM)).count();
    if (count > 0) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_CANNOT_BE_DELETED, "7");
    }

    this.baseMapper.delete(wrapper);
    return filterRuleList.stream().map(v -> {
      FilterRuleVO ruleVO = new FilterRuleVO();
      BeanUtil.copyProperties(v, ruleVO);
      return ruleVO;
    }).collect(Collectors.toCollection(ArrayList::new));
  }

  /**
   * 修改过滤规则的状态
   *
   * @param filterRule 过滤规则 业务Bean对象
   * @return java.util.ArrayList<FilterRuleVO>
   * @throws
   * @author zhen.li
   * @date 2022/9/2 14:58
   */
  public ArrayList<FilterRuleVO> updateFilterRuleStatus(FilterRuleBO filterRule) {
    // 参数判空
    if (StrUtil.isBlank(filterRule.getFilterRuleId()) || ObjectUtil.isNull(filterRule.getFilterRuleStatus())) {
      return new ArrayList<>(0);
    }
    List<String> idList = CollUtil.toList(filterRule.getFilterRuleId().split(","));
    List<FilterRule> filterRuleList = new LambdaQueryChainWrapper<>(this.baseMapper)
        .in(FilterRule::getFilterRuleId, idList)
        .list();
    if (CollUtil.isEmpty(filterRuleList)) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_ERROR, "1");
    }

    // 更新过滤规则启动状态
    this.baseMapper.updateFilterRuleStatus(filterRule.getFilterRuleId(), filterRule.getFilterRuleStatus());
    return filterRuleList.stream().map(v -> {
      FilterRuleVO ruleVO = new FilterRuleVO();
      BeanUtil.copyProperties(v, ruleVO);
      ruleVO.setFilterRuleStatus(filterRule.getFilterRuleStatus());
      return ruleVO;
    }).collect(Collectors.toCollection(ArrayList::new));
  }

  public void handleFilterRuleConfig(List<FilterRuleForResourceBO> filterRuleList) {
    for (FilterRuleForResourceBO rule : filterRuleList) {
      String filterRuleConfig = rule.getFilterRuleConfig();
      JSONArray newConfigArray = new JSONArray();
      JSONArray configArray = JSONArray.parseArray(filterRuleConfig);
      for (Object config : configArray) {
        JSONObject newConfigJson = new JSONObject();
        JSONObject configJson = JSONObject.parseObject(JSONObject.toJSONString(config));
        String filterType = configJson.getString("filterType");
        if ("sip".equals(filterType) || "dip".equals(filterType)) {
          JSONArray ipDictExpressionArray = configJson.getJSONArray("ipDictExpressionList");
          List<String> ipDictExpressionList = ipDictExpressionArray.toJavaList(String.class);
          if (ipDictExpressionArray.contains(SECURITY_DOMAIN_STR)) {
            Set<String> dictIpExpressionSet = dictIpService.getAllDomainDictIpExpression();
            dictIpExpressionSet.addAll(ipDictExpressionList);
            dictIpExpressionSet.remove(SECURITY_DOMAIN_STR);
            newConfigJson.put("filterType", filterType);
            newConfigJson.put("ipDictExpressionList", dictIpExpressionSet);
            newConfigArray.add(newConfigJson);
          } else {
            newConfigArray.add(config);
          }
        } else {
          newConfigArray.add(config);
        }
      }
      rule.setFilterRuleConfig(newConfigArray.toJSONString());
    }
  }
}
