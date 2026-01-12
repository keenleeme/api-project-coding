package com.dbappsecurity.aas.module.risk.fragility.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.RuntimeUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.conditions.update.UpdateChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.enums.SourceEnum;
import com.dbappsecurity.aas.common.enums.StatusEnum;
import com.dbappsecurity.aas.common.file.FileUploadDTO;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceException;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.api.type.mark.service.ApiTypeMarkGraphHandler;
import com.dbappsecurity.aas.module.datatag.entity.DataTag;
import com.dbappsecurity.aas.module.datatag.service.DataTagService;
import com.dbappsecurity.aas.module.notification.service.NotificationGroupService;
import com.dbappsecurity.aas.module.policy.behavior.entity.config.PolicyIgnoreRuleConfig;
import com.dbappsecurity.aas.module.policy.behavior.service.PolicyNotificationGroupRelationService;
import com.dbappsecurity.aas.module.risk.behavior.entity.enums.PolicyIgnoreRuleClassEnum;
import com.dbappsecurity.aas.module.risk.fragility.entity.PolicyFragility;
import com.dbappsecurity.aas.module.risk.fragility.entity.PolicyFragilityBO;
import com.dbappsecurity.aas.module.risk.fragility.entity.PolicyFragilityQuery;
import com.dbappsecurity.aas.module.risk.fragility.entity.PolicyFragilityStatusUpdateBO;
import com.dbappsecurity.aas.module.risk.fragility.entity.PolicyFragilityVO;
import com.dbappsecurity.aas.module.risk.fragility.entity.PolicyIdsRuleVO;
import com.dbappsecurity.aas.module.risk.fragility.entity.PolicyIgnoreRelation;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.PolicyClassEnum;
import com.dbappsecurity.aas.module.risk.fragility.mapper.PolicyFragilityMapper;
import com.dbappsecurity.aas.utils.RuleConfigParserUtil;
import com.dbappsecurity.aas.utils.ShellParamCheckUtil;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 脆弱性策略配置 服务类
 *
 * @author zhen.li
 * @createTime 2022/12/08 14:07:00
 */
@Slf4j
@Service
public class PolicyFragilityService extends ServiceImpl<PolicyFragilityMapper, PolicyFragility> {

  public static final String POLICY_FRAGILITY_CACHE_VALUE = "policy_fragility_cache_value";

  private final PolicyResApiIgnoreRelationService policyResApiIgnoreRelationService;

  private final PolicyNotificationGroupRelationService policyNotificationGroupRelationService;

  private final PolicyIdsRuleService policyIdsRuleService;

  private final DataTagService dataTagService;

  public PolicyFragilityService(PolicyResApiIgnoreRelationService policyResApiIgnoreRelationService,
                                PolicyNotificationGroupRelationService policyNotificationGroupRelationService,
                                PolicyIdsRuleService policyIdsRuleService, DataTagService dataTagService) {
    this.policyResApiIgnoreRelationService = policyResApiIgnoreRelationService;
    this.policyNotificationGroupRelationService = policyNotificationGroupRelationService;
    this.policyIdsRuleService = policyIdsRuleService;
    this.dataTagService = dataTagService;
  }

  /**
   * 获取脆弱性风险策略列表
   *
   * @param query 脆弱性风险策略查询条件
   *
   * @return com.dbappsecurity.aas.common.Pages<com.dbappsecurity.aas.module.risk.fragility.entity.PolicyFragilityVO>
   *
   * @author zhen.li
   * @date 2022/12/14 10:42
   */
  public Pages<PolicyFragilityVO> getPolicyFragilityList(PolicyFragilityQuery query) {
    Page<PolicyFragilityVO> page = this.baseMapper.findPolicyFragility(query.getPages().toMpPage(), query);
    return Pages.fromMpPage(page);
  }

  /**
   * 获取脆弱性风险策略详情
   *
   * @param policyFragilityId 脆弱性风险策略ID
   *
   * @return com.dbappsecurity.aas.module.risk.fragility.entity.PolicyFragilityVO
   *
   * @author zhen.li
   * @date 2022/12/14 11:05
   */
  @Cacheable(cacheNames = POLICY_FRAGILITY_CACHE_VALUE)
  public PolicyFragilityVO getPolicyFragilityById(String policyFragilityId) {
    PolicyFragilityVO policyFragilityVO = new PolicyFragilityVO();
    PolicyFragility policyFragility = this.baseMapper.selectById(policyFragilityId);
    BeanUtil.copyProperties(policyFragility, policyFragilityVO);
    return policyFragilityVO;
  }

  /**
   * 新增脆弱性风险策略
   *
   * @param policyFragilityBO 脆弱性风险策略业务类
   *
   * @return com.dbappsecurity.aas.module.risk.fragility.entity.PolicyFragilityVO
   *
   * @author zhen.li
   * @date 2022/12/14 14:10
   */
  @CacheEvict(value = {NotificationGroupService.NOTIFICATION_RULE_CONFIG_CACHE_VALUE,POLICY_FRAGILITY_CACHE_VALUE,ApiTypeMarkGraphHandler.LOAD_GRAPH_MAP_CACHE},allEntries = true)
  @Transactional(rollbackFor = Exception.class)
  public PolicyFragilityVO createPolicyFragility(PolicyFragilityBO policyFragilityBO) {
    // 判断风险名称是否已存在
    Long count = new LambdaQueryChainWrapper<>(this.baseMapper).eq(PolicyFragility::getPolicyFragilityName,
        policyFragilityBO.getPolicyFragilityName()).count();
    if (count > 0) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.OPERATION_NOT_EXECUTABLE, "1", "当前脆弱性风险名称已存在，不可重复录入");
    }
    PolicyFragility policyFragility = new PolicyFragility();
    BeanUtil.copyProperties(policyFragilityBO, policyFragility);
    policyFragility.setPolicyFragilitySource(SourceEnum.USER.getValue());
    this.baseMapper.insert(policyFragility);
    // 新增脆弱性风险策略完成之后，维护策略与API资源例外关联关系
    this.policyResApiIgnoreRelationService.savePolicyResIgnoreRelationForUpdatePolicy(
        policyFragility.getPolicyFragilityId(), PolicyClassEnum.FRAGILITY,
        policyFragility.getPolicyFragilityIgnoreRule());
    // 保存脆弱性风险策略同通知分组配置之间的关联关系
    this.policyNotificationGroupRelationService.savePolicyNotificationGroupRelation(
        policyFragility.getPolicyFragilityId(), PolicyClassEnum.FRAGILITY,
        policyFragility.getPolicyFragilityNotification());
    PolicyFragilityVO policyFragilityVO = new PolicyFragilityVO();
    BeanUtil.copyProperties(policyFragility, policyFragilityVO);
    return policyFragilityVO;
  }

  /**
   * 修改脆弱性风险策略
   *
   * @param policyFragilityBO 脆弱性风险策略业务类
   *
   * @return com.dbappsecurity.aas.module.risk.fragility.entity.PolicyFragilityVO
   *
   * @author zhen.li
   * @date 2022/12/14 14:21
   */
  @CacheEvict(value = {NotificationGroupService.NOTIFICATION_RULE_CONFIG_CACHE_VALUE,POLICY_FRAGILITY_CACHE_VALUE,ApiTypeMarkGraphHandler.LOAD_GRAPH_MAP_CACHE},allEntries = true)
  @Transactional(rollbackFor = Exception.class)
  public PolicyFragilityVO updatePolicyFragility(PolicyFragilityBO policyFragilityBO) {
    PolicyFragility policyFragility = this.baseMapper.selectById(policyFragilityBO.getPolicyFragilityId());
    // 判断脆弱性风险名称是否已存在
    PolicyFragility policyFragilityByName = new LambdaQueryChainWrapper<>(this.baseMapper).eq(PolicyFragility::getPolicyFragilityName,
        policyFragilityBO.getPolicyFragilityName()).one();
    if (policyFragilityByName != null && !policyFragilityByName.getPolicyFragilityId().equals(policyFragility.getPolicyFragilityId())) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.OPERATION_NOT_EXECUTABLE, "1", "当前脆弱性风险名称已存在，不可重复录入");
    }
    // 保存ids规则启用状态
    if (policyFragility.getIdsTagId() != null) {
      this.policyIdsRuleService.savePolicyIdsRuleStatus(policyFragility.getIdsTagId(),policyFragilityBO.getIgnoreIdsRuleId());
    }
    BeanUtil.copyProperties(policyFragilityBO, policyFragility);
    policyFragility.setUpdateTime(LocalDateTime.now());
    this.baseMapper.updateById(policyFragility);
    // 修改脆弱性风险策略完成之后，维护策略与API资源例外关联关系
    this.policyResApiIgnoreRelationService.savePolicyResIgnoreRelationForUpdatePolicy(
        policyFragility.getPolicyFragilityId(), PolicyClassEnum.FRAGILITY,
        policyFragility.getPolicyFragilityIgnoreRule());
    // 保存脆弱性风险策略同通知分组配置之间的关联关系
    this.policyNotificationGroupRelationService.savePolicyNotificationGroupRelation(
        policyFragility.getPolicyFragilityId(), PolicyClassEnum.FRAGILITY,
        policyFragility.getPolicyFragilityNotification());
    // 如果规则处于启用状态，则判断规则中是否包含数据标签配置；如果有，则判断数据标签是否启用，若未启用，则启用数据标签
    if (StatusEnum.ENABLE.getValue().equals(policyFragility.getPolicyFragilityStatus())) {
      this.checkAndHandlePolicyRelatedDataTag(policyFragility);
    }
    PolicyFragilityVO policyFragilityVO = new PolicyFragilityVO();
    BeanUtil.copyProperties(policyFragility, policyFragilityVO);
    return policyFragilityVO;
  }

  private void checkAndHandlePolicyRelatedDataTag(PolicyFragility policyFragility) {
    String policyFragilityCheckRule = policyFragility.getPolicyFragilityCheckRule();
    // 判断是否包含 dataTagIdList 匹配类型, 不包含则直接返回
    if (!policyFragilityCheckRule.contains("dataTagIdList")) {
      return;
    }
    // 解析规则配置，提取到 dataTagIdList
    List<String> dataTagIdList = RuleConfigParserUtil.extractDataTagIds(policyFragilityCheckRule);
    if (CollUtil.isEmpty(dataTagIdList)) {
      return;
    }
    // 则启用数据标签
    new UpdateChainWrapper<>(this.dataTagService.getBaseMapper())
        .set(DataTag.DATA_TAG_STATUS, StatusEnum.ENABLE.getValue())
        .in(DataTag.DATA_TAG_ID, dataTagIdList)
        .update();
  }

  /**
   * 修改脆弱性风险策略启停用状态
   *
   * @param statusUpdateBO 脆弱性风险策略状态更新业务类
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.risk.fragility.entity.PolicyFragilityVO>
   *
   * @author zhen.li
   * @date 2022/12/14 15:29
   */
  @CacheEvict(value = ApiTypeMarkGraphHandler.LOAD_GRAPH_MAP_CACHE,allEntries = true)
  @Transactional(rollbackFor = Exception.class)
  public ArrayList<PolicyFragilityVO> updatePolicyFragilityStatus(PolicyFragilityStatusUpdateBO statusUpdateBO) {
    ArrayList<PolicyFragilityVO> policyFragilityVOList = new ArrayList<>();
    List<String> policyFragilityIdList = CollUtil.toList(statusUpdateBO.getPolicyFragilityId().split(StringPool.COMMA));
    for (String policyFragilityId : policyFragilityIdList) {
      PolicyFragility policyFragility = this.baseMapper.selectById(policyFragilityId);
      if (null == policyFragility) {
        continue;
      }
      policyFragility.setPolicyFragilityStatus(statusUpdateBO.getPolicyFragilityStatus());
      this.baseMapper.updateById(policyFragility);
      PolicyFragilityVO policyFragilityVO = new PolicyFragilityVO();
      BeanUtil.copyProperties(policyFragility, policyFragilityVO);
      policyFragilityVOList.add(policyFragilityVO);
    }
    return policyFragilityVOList;
  }

  /**
   * 删除脆弱性风险策略
   *
   * @param policyFragilityId 脆弱性风险策略ID
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.risk.fragility.entity.PolicyFragilityVO>
   *
   * @author zhen.li
   * @date 2022/12/14 15:57
   */
  @CacheEvict(value = {NotificationGroupService.NOTIFICATION_RULE_CONFIG_CACHE_VALUE,POLICY_FRAGILITY_CACHE_VALUE,ApiTypeMarkGraphHandler.LOAD_GRAPH_MAP_CACHE},allEntries = true)
  @Transactional(rollbackFor = Exception.class)
  public ArrayList<PolicyFragilityVO> deletePolicyFragility(String policyFragilityId) {
    ArrayList<PolicyFragilityVO> policyFragilityVOList = new ArrayList<>();
    List<String> policyFragilityIdList = CollUtil.toList(policyFragilityId.split(StringPool.COMMA));
    // 判断是否包含内置策略，内置策略不可删除
    long systemCount = new LambdaQueryChainWrapper<>(this.baseMapper).in(PolicyFragility::getPolicyFragilityId,
            policyFragilityIdList).list()
        .stream().filter(v -> SourceEnum.SYSTEM.getValue().equals(v.getPolicyFragilitySource())).count();
    if (systemCount > 0) {
      log.warn("当前脆弱性风险策略包含系统内置，不可进行删除");
      throw ServiceExceptionUtil.buildException(ExceptionEnum.OPERATION_NOT_EXECUTABLE, "1", "当前脆弱性风险策略包含系统内置，不可进行删除");
    }

    for (String policyId : policyFragilityIdList) {
      PolicyFragility policyFragility = this.baseMapper.selectById(policyId);
      PolicyFragilityVO policyFragilityVO = new PolicyFragilityVO();
      BeanUtil.copyProperties(policyFragility, policyFragilityVO);
      policyFragilityVOList.add(policyFragilityVO);
    }
    this.baseMapper.deleteByIds(policyFragilityIdList);
    //删除脆弱性策略同通知分组配置的关联关系
    this.policyNotificationGroupRelationService.deletePolicyNotificationGroupRelation(policyFragilityIdList,
        PolicyClassEnum.FRAGILITY);
    this.policyResApiIgnoreRelationService.deletePolicyResIgnoreRelation(policyFragilityIdList,PolicyClassEnum.FRAGILITY);
    return policyFragilityVOList;
  }

  /**
   * 处理脆弱性风险策略例外规则API关联关系
   *
   * @param resApiIds	API资源ID集合
   *
   * @author zhen.li
   * @date 2023/3/27 13:57
  */
  public void handlePolicyFragilityResApiIgnoreRelation(List<String> resApiIds) {
    this.updatePolicyFragilityIgnoreRelation(resApiIds, PolicyIgnoreRuleClassEnum.API);
  }

  /**
   * 处理脆弱性风险策略例外规则APP关联关系
   *
   * @param resAppIds	APP资源ID集合
   *
   * @author zhen.li
   * @date 2023/3/27 13:58
  */
  public void handlePolicyFragilityResAppIgnoreRelation(List<String> resAppIds) {
    this.updatePolicyFragilityIgnoreRelation(resAppIds, PolicyIgnoreRuleClassEnum.APP);
  }

  /**
   * 更新脆弱性风险例外规则配置信息
   *
   * @param ids	资产ID集合
   * @param ruleClassEnum 例外规则类型枚举
   *
   * @author zhen.li
   * @date 2023/3/27 11:56
  */
  public void updatePolicyFragilityIgnoreRelation(List<String> ids, PolicyIgnoreRuleClassEnum ruleClassEnum) {
    // 获取所有例外规则不为空的脆弱性风险策略
    List<PolicyFragilityVO> policyFragilities = this.baseMapper.findPolicyFragilityWithIgnoreRule();
    log.debug("获取所有脆弱性风险策略配置的例外规则：{}", JSONObject.toJSONString(policyFragilities));

    // 需要删除的脆弱性风险与APP资源ID或API资源ID绑定的关联关系
    List<PolicyIgnoreRelation> policyIgnoreRelations = new ArrayList<>();
    // 遍历策略
    for (PolicyFragilityVO policyFragility : policyFragilities) {
      // 是否需要更新例外规则配置标识
      boolean updateConfigFlag = false;
      // 例外规则
      String policyFragilityIgnoreRule = policyFragility.getPolicyFragilityIgnoreRule();
      log.debug("当前脆弱性风险策略配置的例外规则：{}", policyFragilityIgnoreRule);
      List<PolicyIgnoreRuleConfig> policyIgnoreRuleConfigs = JSONObject.parseArray(policyFragilityIgnoreRule, PolicyIgnoreRuleConfig.class);
      List<PolicyIgnoreRuleConfig> newPolicyIgnoreRuleConfigs = new ArrayList<>();
      for (PolicyIgnoreRuleConfig config : policyIgnoreRuleConfigs) {
        // 处理例外规则中配置的API资源ID | APP资源ID
        if (ruleClassEnum.equals(config.getIgnoreRuleClass())) {
          List<String> ignoreValueList = config.getIgnoreValueList();
          Set<String> newIgnoreValueSet = new HashSet<>();
          for (String v : ignoreValueList) {
            // 如果ids集合中包含当前ID，说明当前ID需要被删除，要解除当前关联关系
            if (ids.contains(v)) {
              PolicyIgnoreRelation policyIgnoreRelation = new PolicyIgnoreRelation()
                  .setPolicyId(policyFragility.getPolicyFragilityId())
                  .setPolicyClass(PolicyClassEnum.FRAGILITY)
                  .setIgnoreRuleClassEnum(ruleClassEnum)
                  .setAssetId(v);
              policyIgnoreRelations.add(policyIgnoreRelation);
              updateConfigFlag = true;
            } else {
              newIgnoreValueSet.add(v);
            }
          }
          if (CollUtil.isNotEmpty(newIgnoreValueSet)) {
            config.setIgnoreValueList(CollUtil.newArrayList(newIgnoreValueSet));
            newPolicyIgnoreRuleConfigs.add(config);
          }
        } else {
          newPolicyIgnoreRuleConfigs.add(config);
        }
      }
      // 如果当前策略配置需要更新，则更新例外规则配置
      if (updateConfigFlag) {
        policyFragility.setPolicyFragilityIgnoreRule(JSONUtil.toJsonStr(newPolicyIgnoreRuleConfigs));
        this.baseMapper.updateById(policyFragility);
      }
    }

    // 如果绑定关联关系集合不为空，则删除APP资源ID或API资源ID绑定的关联关系
    if (CollUtil.isNotEmpty(policyIgnoreRelations)) {
      log.debug("需要删除的关联关系信息：{}", JSONObject.toJSONString(policyIgnoreRelations));
      this.policyResApiIgnoreRelationService.deletePolicyIgnoreRelation(policyIgnoreRelations);
    }
  }

  /**
   * 将文件存入本地
   *
   * @param ins	输入流
   * @param file 文件
   * @author zhen.li
   * @date 2023/6/25 14:49
  */
  private void inputStreamToFile(InputStream ins, File file) {
    try {
      try (OutputStream os = new FileOutputStream(file)) {
        int bytesRead;
        byte[] buffer = new byte[8192];
        while ((bytesRead = ins.read(buffer, 0, 8192)) != -1) {
          os.write(buffer, 0, bytesRead);
        }
        os.flush();
      }
    } catch (Exception e) {
      log.error("文件写入本地异常", e);
    }
  }

  /**
   * 导入脆弱性风险策略
   * 非堆成解密命令：smenc -d -k "$KEY_FILE" -i "$upgrade_package_name" -o -
   *
   * @param fileUploadDTO	文件上传通用类
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.risk.fragility.entity.PolicyFragilityVO>
   *
   * @author zhen.li
   * @date 2023/6/20 19:36
  */
  @CacheEvict(value = ApiTypeMarkGraphHandler.LOAD_GRAPH_MAP_CACHE,allEntries = true)
  public ArrayList<PolicyFragilityVO> importRiskFragilityUpgradeRule(FileUploadDTO fileUploadDTO) {
    String riskFragilityFilePath = fileUploadDTO.getUploadFilePath();
    File policyFile = new File(riskFragilityFilePath);

    //校验并解密文件，解密之后，文件即为标准的zip文件
    decryptRulePackage(policyFile);

    File zipFile = null;
    InputStream ins = null;
    ZipFile zip = null;
    try {
      zipFile = new File(policyFile.getName());
      ins = Files.newInputStream(policyFile.toPath());
      inputStreamToFile(ins, zipFile);
      zip = new ZipFile(zipFile, StandardCharsets.UTF_8);
      File engAudFile = null;
      for (Enumeration enumeration = zip.entries(); enumeration.hasMoreElements();) {
        ZipEntry entry = (ZipEntry) enumeration.nextElement();
        if (entry.isDirectory()) {
          continue;
        }
        String entryName = entry.getName();
        if (StrUtil.isBlank(entryName)) {
          continue;
        }
        // entryName 格式: upgrade_rule/rule_cfg.json upgrade_rule/upgrade_program/install.sh
        // 截取文件名称
        String fileName = entryName.substring(entryName.lastIndexOf(StringPool.SLASH) + 1);
        if (fileName.contains("..")) {
          throw ServiceExceptionUtil.buildException(ExceptionEnum.INTERFACE_INPUT_PARAMETER_EXCEPTION, "导入脆弱性风险策略文件名异常!");
        }
        InputStream inputStream = zip.getInputStream(entry);
        File entryFile = new File(fileName);
        inputStreamToFile(inputStream, entryFile);
        if (!(fileName.endsWith(".json") || fileName.endsWith(".sh"))) {
          engAudFile = entryFile;
        }
        // 判断文件是否为脆弱性策略json配置文件，如果是，解析json数据，并导入策略配置
        if (fileName.endsWith(".json")) {
          try {
            String ruleConfig = FileUtils.readFileToString(new File(fileName), CharsetUtil.UTF_8);
            // 根据策略配置覆盖或者新增策略
            coverOrInsertPolicyFragility(ruleConfig);
            continue;
          } catch (Exception e) {
            log.error("脆弱性策略导入入库异常：{}", e);
            throw ServiceExceptionUtil.buildException(ExceptionEnum.IMPORT_POLICY_FAILED, (Object) " 脆弱性策略导入入库异常");
          } finally {
            FileUtil.del(entryFile);
          }
        }
        // 判断文件是否为shell脚本文件，如果是，导入策略配置后，执行shell脚本
        if (fileName.endsWith(".sh")) {
          try {
            Runtime runtime = Runtime.getRuntime();
            Process exec = runtime.exec(new String[]{"sh", entryFile.getAbsolutePath()});
            exec.waitFor();
          } catch (Exception e) {
            log.error("脆弱性策略入库成功后，shell脚本执行异常：{}", e);
            throw ServiceExceptionUtil.buildException(ExceptionEnum.IMPORT_POLICY_FAILED, (Object) " shell脚本执行异常");
          } finally {
            if (engAudFile != null) {
              FileUtil.del(engAudFile);
            }
            FileUtil.del(entryFile);
          }
        }
      }
    } catch (Exception e) {
      log.error("脆弱性策略文件导入失败", e);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.IMPORT_POLICY_FAILED, (Object) " 脆弱性策略文件导入失败");
    } finally {
      try {
        if (ins != null) {
          ins.close();
        }
        if (zip != null) {
          zip.close();
        }
      } catch (IOException e) {
        log.error("文件资源关闭异常", e);
      }
      if (zipFile != null) {
        FileUtil.del(zipFile);
      }
    }
    return getPolicyFragilityVOList();
  }

  /**
   * 解密策略包，解密结果覆盖掉原来的文件。如果解密失败则删除上传的文件。
   *
   * @param ruleFile 上传的文件
   *
   * @throws ServiceException 策略包解密失败
   * @author spike.wang
   * @date 2023/7/20 22:56
   */
  private void decryptRulePackage(File ruleFile) {
    String fileAbsolutePath = ruleFile.getAbsolutePath();
    if (!fileAbsolutePath.endsWith(".pkg")) {
      //文件名校验不通过，则不删除文件，防止SSRF场景下删除其他文件（安全检测不通过）
      throw ServiceExceptionUtil.buildException(ExceptionEnum.IMPORT_POLICY_FAILED, (Object) "：策略包文件名格式错误");
    }
    ShellParamCheckUtil.checkParam(fileAbsolutePath, "策略包文件名");
    log.info("开始解密策略包文件{}", fileAbsolutePath);

    Process process = RuntimeUtil.exec("sh", "/aas/srv/sh_script/decrypt_policy_pkg.sh", fileAbsolutePath);

    //进程输出，已经重定向错误流到标准输出流
    String processResult = RuntimeUtil.getResult(process, StandardCharsets.UTF_8);

    //解密脚本退出码
    int processExitValue;
    try {
      processExitValue = process.waitFor();
    } catch (Exception e) {
      log.warn("策略包解密进程等待结束时被中断", e);
      Thread.currentThread().interrupt();
      FileUtil.del(ruleFile);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.IMPORT_POLICY_FAILED, (Object) "：策略包处理时被中断");
    }

    if (processExitValue != 0) {
      //校验失败、文件损坏等
      log.warn("策略包解密失败，进程输出：{}", processResult);
      FileUtil.del(ruleFile);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.IMPORT_POLICY_FAILED, (Object) "：策略包文件解密失败，请检查策略包文件是否损坏");
    }
    log.info("策略包文件{}解密完成", fileAbsolutePath);
  }


  /**
   * 覆盖或新增脆弱性风险策略配置
   *
   * @param ruleConfig 脆弱性风险策略配置
   * @author zhen.li
   * @date 2023/6/25 14:52
  */
  private void coverOrInsertPolicyFragility(String ruleConfig) {
    List<PolicyFragility> policyFragilityList = JSONObject.parseArray(ruleConfig, PolicyFragility.class);
    for (PolicyFragility importPolicy : policyFragilityList) {
      importPolicy.setPolicyFragilityNotification("{}");
      importPolicy.setPolicyFragilityIgnoreRule("[]");
      String policyFragilityName = importPolicy.getPolicyFragilityName();
      // 根据策略名称判断该策略是覆盖还是新增 如果已经存在就覆盖 否则新增
      PolicyFragility policyFragility = new LambdaQueryChainWrapper<>(baseMapper).eq(
          PolicyFragility::getPolicyFragilityName, policyFragilityName).one();
      // 脆弱性策略名称已存在 覆盖更新
      if (ObjectUtil.isNotNull(policyFragility)) {
        importPolicy.setPolicyFragilityId(policyFragility.getPolicyFragilityId());
        BeanUtils.copyProperties(importPolicy, policyFragility);
        this.baseMapper.updateById(policyFragility);
        continue;
      }
      // 脆弱性策略名称不存在 新增
      this.save(importPolicy);
    }
  }

  private ArrayList<PolicyFragilityVO> getPolicyFragilityVOList() {
    List<PolicyFragility> selectList = this.list();
    ArrayList<PolicyFragilityVO> policyFragilityVOList = new ArrayList<>();
    selectList.forEach(el -> {
      PolicyFragilityVO riskFragilityVO = new PolicyFragilityVO();
      BeanUtils.copyProperties(el, riskFragilityVO);
      policyFragilityVOList.add(riskFragilityVO);
    });
    return policyFragilityVOList;
  }
  /**
   * 根据脆弱性风险id，查询ids规则列表
   * @param policyFragilityId 风险id
   * @return ArrayList<PolicyIdsRuleVO>  规则列表
   */
  public ArrayList<PolicyIdsRuleVO> getPolicyIdsRuleListByPolicyFragilityId(String policyFragilityId) {
    //查询脆弱性风险
    PolicyFragility policyFragility = this.getBaseMapper().selectById(policyFragilityId);
    //判断是否为ids风险
    if (policyFragility != null && policyFragility.getIdsTagId() != null) {
      return policyIdsRuleService.getPolicyIdsRuleListByTagId(policyFragility.getIdsTagId());
    }
    return new ArrayList<>();
  }
}
