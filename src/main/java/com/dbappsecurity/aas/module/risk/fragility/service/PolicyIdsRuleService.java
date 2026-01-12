package com.dbappsecurity.aas.module.risk.fragility.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.thread.ThreadUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.dbappsecurity.aas.common.enums.StatusEnum;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.audit.log.entity.enums.YesNoEnum;
import com.dbappsecurity.aas.module.risk.fragility.entity.PolicyIdsRule;
import com.dbappsecurity.aas.module.risk.fragility.entity.PolicyIdsRuleStatusUpdateBO;
import com.dbappsecurity.aas.module.risk.fragility.entity.PolicyIdsRuleVO;
import com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityHandleBO;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.RiskFragilityHandleStatusEnum;
import com.dbappsecurity.aas.module.risk.fragility.mapper.PolicyIdsRuleMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.module.system.config.service.SystemConfigService;

import java.io.*;
import java.util.concurrent.ExecutorService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.yaml.snakeyaml.Yaml;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;


/**
 *
 * ids规则
 * @author lion.li
 * @createTime 2023/07/03 14:07:00
 */
@Slf4j
@Service
public class PolicyIdsRuleService extends ServiceImpl<PolicyIdsRuleMapper, PolicyIdsRule> {

  @Value("${app.ids-rule.ids-rule-file:/aas/config/ids_rule/rule_desc.yaml}")
  private String idsRuleFilePath;

  private final SystemConfigService systemConfigService;

  private final RiskFragilityService riskFragilityService;

  @Autowired
  public PolicyIdsRuleService(SystemConfigService systemConfigService, @Lazy RiskFragilityService riskFragilityService) {
    this.systemConfigService = systemConfigService;
    this.riskFragilityService = riskFragilityService;
  }

  /**
   * 重新加载ids规则文件
   * @throws Exception Exception
   */
  @Transactional(rollbackFor = Exception.class)
  public void loadIdsRule() throws Exception {
    //读取文件内容
    List<PolicyIdsRule> newIdsRules = readIdsFile();
    //获取表中的数据
    List<PolicyIdsRule> oldIdsRules = this.baseMapper.selectList(new QueryWrapper<>());
    //转换成map，方便处理数据
    Map<String, PolicyIdsRule> oldIdsRuleMap = oldIdsRules.stream()
        .collect(Collectors.toMap(PolicyIdsRule::getIdsRuleId, rule -> rule));
    newIdsRules.forEach(policyIdsRule ->{
      //维护旧数据中的启用状态
      if (oldIdsRuleMap.containsKey(policyIdsRule.getIdsRuleId())) {
        policyIdsRule.setIdsRuleStatus(oldIdsRuleMap.get(policyIdsRule.getIdsRuleId()).getIdsRuleStatus());
      }
    });
    //删除表中数据
    this.baseMapper.delete(new QueryWrapper<>());
    // 若数据量太大，每次插入1000条数据
    int chunkSize = 1000;
    List<List<PolicyIdsRule>> splitLists = IntStream.range(0, newIdsRules.size())
        .boxed()
        .collect(Collectors.groupingBy(index -> index / chunkSize))
        .values()
        .stream()
        .map(indices -> indices.stream()
            .map(newIdsRules::get)
            .collect(Collectors.toList()))
        .collect(Collectors.toList());
    for (List<PolicyIdsRule> rules : splitLists){
      //批量插入
      this.baseMapper.saveBatch(rules);
    }
    //获取文件MD5
    String fileMd5 = DigestUtil.md5Hex(new File(idsRuleFilePath));
    //维护新的MD5
    systemConfigService.updateConfig("idsRule", "idsRuleFileMD5",fileMd5);
  }

  /**
   * 校验ids文件是否发生变动
   * @return boolean 发生变动则返回true
   */
  public boolean checkIdsRuleFile() {
    File file = new File(idsRuleFilePath);
    if (!file.exists()) {
      log.warn("加载ids规则文件失败,文件不存在，路径:{}",idsRuleFilePath);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.FILE_NOT_EXISTS);
    }
    //获取文件MD5
    String fileMd5 = DigestUtil.md5Hex(new File(idsRuleFilePath));
    return !fileMd5.equals(systemConfigService.getConfigValue("idsRule", "idsRuleFileMD5"));
  }
  /**
   * 读取yaml文件，获取ids规则信息
   * @return List<PolicyIdsRule> ids规则list
   * @throws Exception Exception
   */
  private List<PolicyIdsRule> readIdsFile() throws Exception {
    List<PolicyIdsRule> newIdsRules = new ArrayList<>();
    // 创建Yaml对象
    Yaml yaml = new Yaml();
    // 读取YAML文件
    FileInputStream inputStream = new FileInputStream(idsRuleFilePath);
    InputStreamReader reader = new InputStreamReader(inputStream);
    try (BufferedReader bufferedReader = new BufferedReader(reader)) {
      StringBuilder yamlContent = new StringBuilder();
      //考虑文件过大问题，这里采用一行一行读取。
      while (true) {
        String line = bufferedReader.readLine();
        if (line == null) {
          break;
        }
        if (line.startsWith("'") && !yamlContent.isEmpty()) {
          extractIdsRule(newIdsRules, yaml, yamlContent);
          // 重置当前部分
          yamlContent.setLength(0);
        }
        yamlContent.append(line).append("\n");
      }
      if (!yamlContent.isEmpty()) {
        extractIdsRule(newIdsRules, yaml, yamlContent);
      }
    }
    inputStream.close();
    reader.close();
    return newIdsRules;
  }

  /**
   * 提取ids规则信息
   *
   * @param newIdsRules	ids规则list
   * @param yaml Yaml对象
   * @param yamlContent	文件内容
   *
   * @author zhen.li
   * @date 2025/12/25 13:32
  */
  private void extractIdsRule(List<PolicyIdsRule> newIdsRules, Yaml yaml, StringBuilder yamlContent) {
    Map<String, Object> yamlData = yaml.load(yamlContent.toString());
    for (Map.Entry<String, Object> entry : yamlData.entrySet()) {
      PolicyIdsRule rule = new PolicyIdsRule();
      //获取规则id
      rule.setIdsRuleId(entry.getKey());
      //获取规则名称
      String ruleName = (String) JSONPath.read(JSONObject.toJSONString(entry.getValue()), "$.name_cn");
      //获取tagId
      Integer tagId = (Integer) JSONPath.read(JSONObject.toJSONString(entry.getValue()), "$.belongs_product.aas.tag_id");
      //协议
      String protocol = (String) JSONPath.read(JSONObject.toJSONString(entry.getValue()), "$.protocol");
      //获取tagId
      Integer reliability = (Integer) JSONPath.read(JSONObject.toJSONString(entry.getValue()), "$.reliability");
      //defaultEnable
      Integer defaultEnable = (Integer) JSONPath.read(JSONObject.toJSONString(entry.getValue()), "$.default_enable");
      //没有 tagId  默认9999
      if (tagId == null) {
        tagId = 9999;
      }
      //过滤一些数据
      if (ruleName != null && "http".equals(protocol) && reliability <= 6 && defaultEnable != 0) {
        rule.setIdsRuleName(ruleName);
        rule.setIdsTagId(tagId);
        //默认为启用
        rule.setIdsRuleStatus("enable");
        newIdsRules.add(rule);
      }
    }
  }

  /**
   * 根据ids规则tagId查询
   * @param idsTagId ids规则tagId
   * @return ArrayList<PolicyIdsRuleVO> ids规则列表
   */
  public ArrayList<PolicyIdsRuleVO> getPolicyIdsRuleListByTagId(Integer idsTagId) {
    List<PolicyIdsRule> ruleList = new LambdaQueryChainWrapper<>(this.baseMapper)
        .eq(PolicyIdsRule::getIdsTagId, idsTagId)
        .orderByAsc(PolicyIdsRule::getIdsRuleId)
        .list();
    List<PolicyIdsRuleVO> ruleVOList = ruleList.stream().map(rule -> {
      PolicyIdsRuleVO ruleVO = new PolicyIdsRuleVO();
      BeanUtil.copyProperties(rule, ruleVO);
      return ruleVO;
    }).collect(Collectors.toList());
    return (ArrayList<PolicyIdsRuleVO>) ruleVOList;
  }
  /**
   * 通过tagId获取禁用的ids规则
   * @param idsTagId ids规则tagId
   * @return List<PolicyIdsRule> ids规则列表
   */
  public List<PolicyIdsRule> getIgnoreIdsRuleListByTagId(Integer idsTagId) {
    return new LambdaQueryChainWrapper<>(this.baseMapper)
        .eq(PolicyIdsRule::getIdsTagId, idsTagId)
        .eq(PolicyIdsRule::getIdsRuleStatus,"disable")
        .orderByAsc(PolicyIdsRule::getIdsRuleId)
        .list();
  }
  /**
   * 修改ids规则启用状态
   * @param statusUpdateBO ids启用状态更新业务类
   * @return ArrayList<PolicyIdsRuleVO> 修改后的数据集合
   */
  @Transactional(rollbackFor = Exception.class)
  public ArrayList<PolicyIdsRuleVO> updatePolicyIdsRuleStatus(PolicyIdsRuleStatusUpdateBO statusUpdateBO) {
    ArrayList<PolicyIdsRuleVO> policyIdsRuleVOList = new ArrayList<>();
    List<String> idsRuleIdList = CollUtil.toList(statusUpdateBO.getIdsRuleId().split(StringPool.COMMA));
    for (String idsRuleId : idsRuleIdList) {
      PolicyIdsRule policyIdsRule = this.baseMapper.selectById(idsRuleId);
      policyIdsRule.setUpdateTime(LocalDateTime.now());
      policyIdsRule.setIdsRuleStatus(statusUpdateBO.getIdsRuleStatus());
      this.baseMapper.updateById(policyIdsRule);
      PolicyIdsRuleVO policyIdsRuleVO = new PolicyIdsRuleVO();
      BeanUtil.copyProperties(policyIdsRule, policyIdsRuleVO);
      policyIdsRuleVOList.add(policyIdsRuleVO);
    }
    // 关闭ids规则的同时，将当前ids规则触发的脆弱性风险改成已排除状态
    if (statusUpdateBO.getIdsRuleStatus().equals(StatusEnum.DISABLE.getValue())) {
      this.updateFragilityRiskStatusToExcluded(idsRuleIdList, statusUpdateBO.getPolicyFragilityId());
    }
    return policyIdsRuleVOList;
  }

  /**
   * 关闭ids规则的同时，将当前ids规则触发的脆弱性风险改成已排除状态
   *
   * @param idsRuleIdList	    ids规则ID集合
   * @param policyFragilityId	脆弱性风险策略ID
   *
   * @author zhen.li
   * @date 2023/8/17 19:30
  */
  private void updateFragilityRiskStatusToExcluded(List<String> idsRuleIdList, String policyFragilityId) {
    // 通过开启单个线程池的方式，实现异步执行排除脆弱性风险的操作
    ExecutorService executor = ThreadUtil.newFixedExecutor(1, "excluded-riskFragility-thread-pool-", false);
    executor.submit(() -> {
      for (String idsRuleId : idsRuleIdList) {
        List<String> riskFragilityIdList = this.baseMapper.findRiskFragilityIdList(policyFragilityId, idsRuleId);
        for (String riskFragilityId : riskFragilityIdList) {
          try {
            RiskFragilityHandleBO riskFragilityHandleBO = new RiskFragilityHandleBO();
            riskFragilityHandleBO.setRiskFragilityId(riskFragilityId);
            riskFragilityHandleBO.setRiskFragilityCurrHandleStatus(RiskFragilityHandleStatusEnum.EXCLUDED);
            riskFragilityHandleBO.setRiskFragilityCurrHandleComment("已排除该脆弱性风险");
            riskFragilityHandleBO.setIsNoMoreAlarm(YesNoEnum.NO.getValue());
            riskFragilityHandleBO.setHandleUserId("admin");
            riskFragilityService.batchHandleRiskFragility(riskFragilityHandleBO);
          } catch (Exception e) {
            log.error("关闭ids规则：{}，引发的排除脆弱性风险：{} 操作异常：{}", idsRuleId, riskFragilityId, e);
          }
        }
      }
    });
    // 关闭线程池
    executor.shutdown();
  }

  /**
   * 保存ids规则启用状态
   * @param disableIdsRuleId 禁用的id 多个以”,“分割
   */
  @Transactional(rollbackFor = Exception.class)
  public void savePolicyIdsRuleStatus(Integer idsTagId,String disableIdsRuleId) {
    //1、全部修改为启用状态
    new LambdaUpdateChainWrapper<>(this.baseMapper)
        .eq(PolicyIdsRule::getIdsTagId, idsTagId)
        .eq(PolicyIdsRule::getIdsRuleStatus, "disable")
        .set(PolicyIdsRule::getUpdateTime, LocalDateTime.now())
        .set(PolicyIdsRule::getIdsRuleStatus, "enable").update();
    if (StringUtils.isNotBlank(disableIdsRuleId)) {
      //2、修改禁用状态
      List<String> idsRuleIdList = CollUtil.toList(disableIdsRuleId.split(StringPool.COMMA));
      new LambdaUpdateChainWrapper<>(this.baseMapper)
          .in(PolicyIdsRule::getIdsRuleId,idsRuleIdList)
          .eq(PolicyIdsRule::getIdsTagId, idsTagId)
          .set(PolicyIdsRule::getUpdateTime, LocalDateTime.now())
          .set(PolicyIdsRule::getIdsRuleStatus, "disable").update();
    }
  }
}
