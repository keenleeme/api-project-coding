package com.dbappsecurity.aas.module.dict.ip.service;


import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.text.StrPool;
import cn.hutool.core.thread.ThreadUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.RuntimeUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.enums.SourceEnum;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.dict.ip.entity.DictIp;
import com.dbappsecurity.aas.module.dict.ip.entity.DictIpBO;
import com.dbappsecurity.aas.module.dict.ip.entity.DictIpQuery;
import com.dbappsecurity.aas.module.dict.ip.entity.DictIpStatusBO;
import com.dbappsecurity.aas.module.dict.ip.entity.DictIpTestBO;
import com.dbappsecurity.aas.module.dict.ip.entity.DictIpVO;
import com.dbappsecurity.aas.module.dict.ip.mapper.DictIpMapper;
import com.dbappsecurity.aas.module.resources.entity.ResApi;
import com.dbappsecurity.aas.module.resources.entity.ResApp;
import com.dbappsecurity.aas.module.resources.entity.enums.EnableStatusEnum;
import com.dbappsecurity.aas.module.resources.mapper.ResApiMapper;
import com.dbappsecurity.aas.module.resources.mapper.ResAppMapper;
import com.dbappsecurity.aas.utils.NetIpUtil;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;


/**
 * IP字典 服务类
 *
 * @author stream.shen
 * @createTime 2022/05/10 14:46:00
 */
@Slf4j
@Service
public class DictIpService extends ServiceImpl<DictIpMapper, DictIp> {

  private static final String DOMAIN_FROM_DICT_IP = "domain_from_dict_ip";
  private static final String REGION_FROM_DICT_IP = "region_from_dict_ip";
  private static final String DOMAIN_NAME_FROM_DICT_ID = "domain_name_from_dict_id";

  private static final ExecutorService EXECUTOR = ThreadUtil.newFixedExecutor(1, "saveOrDel-domain-thread-pool-", false);

  private final ResAppMapper resAppMapper;

  private final ResApiMapper resApiMapper;

  public DictIpService(ResAppMapper resAppMapper, ResApiMapper resApiMapper) {
    this.resAppMapper = resAppMapper;
    this.resApiMapper = resApiMapper;
  }

  /**
   * 新增IP字典
   *
   * @param dictIp 新增IP字典实体对象
   *
   * @return com.dbappsecurity.aas.module.dict.ip.entity.DictIp
   *
   * @author stream.shen
   * @date 2022/5/27 10:27
   */
  @CacheEvict(cacheNames = {DOMAIN_FROM_DICT_IP, REGION_FROM_DICT_IP, DOMAIN_NAME_FROM_DICT_ID}, allEntries = true)
  public DictIpBO addDictIp(DictIpBO dictIp) {
    // 判断安全域名称是否已存在
    Long count = new LambdaQueryChainWrapper<>(this.baseMapper).eq(DictIp::getIpDictName,
        dictIp.getIpDictName()).count();
    if (count > 0) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.OPERATION_NOT_EXECUTABLE, "1", "当前安全域名称已存在，不可重复录入");
    }
    this.baseMapper.insert(dictIp);
    return dictIp;
  }

  /**
   * 修改IP字典
   *
   * @param dictIp 修改IP字典实体对象
   *
   * @return com.dbappsecurity.aas.module.dict.ip.entity.DictIp
   *
   * @author stream.shen
   * @date 2022/5/27 10:27
   */
  @CacheEvict(cacheNames = {DOMAIN_FROM_DICT_IP, REGION_FROM_DICT_IP, DOMAIN_NAME_FROM_DICT_ID}, allEntries = true)
  public DictIpBO updateDictIp(DictIpBO dictIp) {
    this.updateById(dictIp);
    return dictIp;
  }

  /**
   * 查询IP字典列表
   *
   * @param dictIp IP字典查询条件对象
   *
   * @return com.dbappsecurity.aas.common.Pages<com.dbappsecurity.aas.module.dict.ip.entity.DictIpVO>
   *
   * @author stream.shen
   * @date 2022/5/27 10:27
   */
  public Pages<DictIpVO> getDictIpPages(DictIpQuery dictIp) {
    Page<DictIpVO> page = this.baseMapper.findDictIpPage(dictIp.getPages().toMpPage(), dictIp);
    return Pages.fromMpPage(page);
  }

  /**
   * 获取单个IP字典
   *
   * @param dictIpId IP字典ID
   *
   * @return com.dbappsecurity.aas.module.dict.ip.entity.DictIpVO
   *
   * @author stream.shen
   * @date 2022/5/27 10:27
   */
  public DictIpVO getDictIp(Long dictIpId) {
    DictIpVO dictIpVO = new DictIpVO();
    DictIp dictIp = this.getById(dictIpId);
    if (ObjectUtil.isNotNull(dictIp)) {
      BeanUtils.copyProperties(dictIp, dictIpVO);
    } else {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_ERROR, "1");
    }
    return dictIpVO;
  }

  /**
   * 删除IP字典
   *
   * @param dictIpId IP字典ID，多个ID之间用逗号(,)间隔
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.dict.ip.entity.DictIpVO>
   *
   * @author stream.shen
   * @date 2022/5/27 10:27
   */
  @CacheEvict(cacheNames = {DOMAIN_FROM_DICT_IP, REGION_FROM_DICT_IP, DOMAIN_NAME_FROM_DICT_ID}, allEntries = true)
  public ArrayList<DictIpVO> delete(Collection<Long> dictIpId) {
    if (CollectionUtil.isEmpty(dictIpId)) {
      return new ArrayList<>(0);
    }
    //查询当前任意IP字典是否为系统IP字典
    long count = new LambdaQueryChainWrapper<>(this.getBaseMapper()).in(DictIp::getIpDictId, dictIpId)
        .eq(DictIp::getIpDictSource, SourceEnum.SYSTEM).count();
    if (count != 0) {
      log.warn("所选安全域包含系统安全域，请取消系统安全域后重试。");
      throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_CANNOT_BE_DELETED, "10");
    }
    StringBuilder checkSuggestion = new StringBuilder();
    //判断当前期望删除的IP字典是否和行为风险策略存在关联关系
    List<String> behaviorDependenciesDescList = this.getBaseMapper().checkDependenciesBehaviorPolicyBetweenAndDictIp(dictIpId);
    if (CollectionUtil.isNotEmpty(behaviorDependenciesDescList)) {
      checkSuggestion.append("请解除以下安全域同行为风险策略关联关系：");
      checkSuggestion.append(CollectionUtil.join(behaviorDependenciesDescList,"、"));
      checkSuggestion.append(";");
    }

    //查询当前期望删除的IP字典是否和脆弱性风险策略存在关联关系
    List<String> fragilityDependenciesDescList = this.getBaseMapper().checkDependenciesFragilityPolicyBetweenAndDictIp(dictIpId);
    if(CollectionUtil.isNotEmpty(fragilityDependenciesDescList)){
      checkSuggestion.append("请解除以下安全域同脆弱性风险策略关联关系：");
      checkSuggestion.append(CollectionUtil.join(fragilityDependenciesDescList,"、"));
      checkSuggestion.append(";");
    }
    //查询当前期望删除的IP字典是否和API类型打标策略存在关联关系
    List<String> apiTypeMarkDependenciesDescList = this.getBaseMapper().checkDependenciesBetweenApiTypeMarkRuleAndDictIp(dictIpId);
    if(CollectionUtil.isNotEmpty(apiTypeMarkDependenciesDescList)){
      checkSuggestion.append("请解除以下安全域同API类型打标规则关联关系：");
      checkSuggestion.append(CollectionUtil.join(apiTypeMarkDependenciesDescList,"、"));
      checkSuggestion.append(";");
    }

    if(!checkSuggestion.isEmpty()){
      throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_CANNOT_BE_DELETED,"3",checkSuggestion.toString());
    }

    Wrapper<DictIp> wrapper = new LambdaQueryChainWrapper<>(this.baseMapper).in(DictIp::getIpDictId, dictIpId)
        .getWrapper();
    List<DictIp> dictIpList = this.baseMapper.selectList(wrapper);
    ArrayList<DictIpVO> voList = dictIpList.stream().map(o -> {
      DictIpVO vo = new DictIpVO();
      BeanUtils.copyProperties(o, vo);
      return vo;
    }).collect(Collectors.toCollection(ArrayList::new));
    this.baseMapper.delete(wrapper);
    return voList;
  }

  /**
   * 测试IP字典是否包含
   *
   * @return com.dbappsecurity.aas.module.dict.ip.entity.DictIpTestBO
   *
   * @author stream.shen
   * @date 2022/5/10 15:21
   */
  public DictIpTestBO dictIpTest(DictIpTestBO dictIpTestBo) {
    final String ipPath = "/aas/backend/tools/ipMatch";
    if (FileUtil.isFile(ipPath)) {
      StringBuilder builder = new StringBuilder();
      for (String s : CharSequenceUtil.split(dictIpTestBo.getTestIpContent(), StrPool.COMMA)) {
        String[] command = new String[]{ipPath, s, dictIpTestBo.getIpDictExpression()};
        String result = RuntimeUtil.execForStr(command);
        log.info("命令行{}返回结果为{}", String.join(" ", command), result);
        if (CharSequenceUtil.equals("true", CharSequenceUtil.removeSuffix(result, StringPool.NEWLINE))) {
          builder.append(s);
          builder.append(StringPool.COMMA);
        }
      }
      dictIpTestBo.setIpMatchResult(builder.toString());
    } else {
      log.error("{}文件不存在", ipPath);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.SYSTEM_EXCEPTION, "14");
    }
    return dictIpTestBo;
  }

  /**
   * 根据IP字典计算目的IP所在的网段
   *
   * @param ip IP
   *
   * @return java.lang.String
   *
   * @author zhen.li
   * @date 2022/11/22 11:42
   */
  @Cacheable(cacheNames = DOMAIN_FROM_DICT_IP)
  public String getDomainByDictIp(String ip) {
    List<String> dictIpIds = this.getDomainListByDictIp(ip);

    return CollUtil.join(dictIpIds, StringPool.COMMA);
  }

  @Cacheable(cacheNames = DOMAIN_FROM_DICT_IP)
  public List<String> getDomainListByDictIp(String ip) {
    List<String> dictIpIds = new ArrayList<>();
    List<DictIp> dictIpList = new LambdaQueryChainWrapper<>(this.baseMapper).eq(DictIp::getIpDictStatus, EnableStatusEnum.ENABLE.getValue()).list();
    for (DictIp dictIp : dictIpList) {
      String expression = dictIp.getIpDictExpression();
      if (NetIpUtil.isMatch(ip, expression)) {
        dictIpIds.add(dictIp.getIpDictId());
      }
    }

    return dictIpIds;
  }


  /**
   * 根据IP字典计算IP所在的网段的指定地域名称
   *
   * @param ip IP
   * @return java.lang.String
   *
   * @author zhen.li
   * @date 2023/5/25 15:56
  */
  @Cacheable(cacheNames = REGION_FROM_DICT_IP, key = "#ip")
  public String getRegionNameByDictIp(String ip) {
    List<String> dictRegionNames = new ArrayList<>();
    List<DictIp> dictIpList = new LambdaQueryChainWrapper<>(this.baseMapper)
        .eq(DictIp::getIpDictStatus, EnableStatusEnum.ENABLE.getValue())
        .list().stream().filter(v -> StrUtil.isNotBlank(v.getIpDictRegionName())).collect(Collectors.toList());
    for (DictIp dictIp : dictIpList) {
      String expression = dictIp.getIpDictExpression();
      if (NetIpUtil.isMatch(ip, expression)) {
        dictRegionNames.add(dictIp.getIpDictRegionName());
      }
    }
    return CollUtil.join(dictRegionNames, StringPool.COMMA);
  }

  /**
   * 根据IP字典计算目的IP所在的网段对应的IP组
   *
   * @param ip	IP
   * @return java.util.List<com.dbappsecurity.aas.module.dict.ip.entity.DictIp>
   * @throws
   * @author stream.shen
   * @date 2023/2/8 17:42
  */
  public List<DictIp> getDomainByDictIpReturnList(String ip){
    List<DictIp> returnList = new ArrayList<>();
    List<DictIp> dictIpList = new LambdaQueryChainWrapper<>(this.baseMapper)
        .eq(DictIp::getIpDictStatus,EnableStatusEnum.ENABLE).list();
    for (DictIp dictIp : dictIpList) {
      String expression = dictIp.getIpDictExpression();
      if (NetIpUtil.isMatch(ip, expression)) {
        returnList.add(dictIp);
      }
    }
    return returnList;
  }

  /**
   * 获取所有启用的安全域IP网段配置去重集合
   *
   * @return java.util.Set<java.lang.String>
   *
   * @author zhen.li
   * @date 2023/6/6 17:12
  */
  public Set<String> getAllDomainDictIpExpression() {
    List<DictIp> dictIpList =  new LambdaQueryChainWrapper<>(this.baseMapper)
        .eq(DictIp::getIpDictStatus, EnableStatusEnum.ENABLE.getValue())
        .list();
    Set<String> dictIpExpressionSet = new HashSet<>();
    for (DictIp dictIp : dictIpList) {
      Set<String> dipExpSet = CollUtil.set(false, dictIp.getIpDictExpression().split(StringPool.COMMA));
      dictIpExpressionSet.addAll(dipExpSet);
    }
    return dictIpExpressionSet;
  }

  /**
   * 将IP字典ID转换成IP字典名称
   *
   * @param ipDictId IP字典主键ID
   *
   * @return java.lang.String
   *
   * @author zhen.li
   * @date 2022/11/24 18:57
   */
  @Cacheable(cacheNames = DOMAIN_NAME_FROM_DICT_ID, key = "#root.args")
  public String convertIpDictIdToName(String ipDictId) {
    String ipDictNames = this.baseMapper.findIpDictNameByIpDictId(ipDictId);
    if (StrUtil.isBlank(ipDictNames)) {
      return "";
    }
    List<String> ipDictNameList = CollUtil.toList(ipDictNames.split(StrPool.COMMA)).stream().filter(StrUtil::isNotBlank)
        .collect(Collectors.toList());
    return CollUtil.join(ipDictNameList, StrPool.COMMA);
  }

  /**
   * 修改IP字典启停用状态
   *
   * @param dictIpStatusBO IP字典状态 业务对象
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.dict.ip.entity.DictIpVO>
   *
   * @author zhen.li
   * @date 2022/12/16 17:20
   */
  @CacheEvict(cacheNames = {DOMAIN_FROM_DICT_IP, REGION_FROM_DICT_IP, DOMAIN_NAME_FROM_DICT_ID}, allEntries = true)
  public ArrayList<DictIpVO> updateDictIpStatus(DictIpStatusBO dictIpStatusBO) {
    ArrayList<DictIpVO> dictIpVOList = new ArrayList<>();
    List<String> dictIpIdList = CollUtil.toList(dictIpStatusBO.getIpDictId().split(StringPool.COMMA));
    for (String dictIpId : dictIpIdList) {
      DictIpVO dictIpVO = new DictIpVO();
      DictIp dictIp = this.baseMapper.selectById(dictIpId);
      dictIp.setIpDictStatus(dictIpStatusBO.getIpDictStatus());
      this.baseMapper.updateById(dictIp);
      BeanUtil.copyProperties(dictIp, dictIpVO);
      dictIpVOList.add(dictIpVO);
    }
    return dictIpVOList;
  }

  /**
   * IP组删除之后，异步刷新应用部署域
   *
   * @param dictIpIds ip字典ID集合
   *
   * @author zhen.li
   * @date 2022/11/22 19:59
   */
  public void updateAppDestDomainAfterDictIpDeleted(Collection<Long> dictIpIds) {
    EXECUTOR.execute(() -> {
      try {
        for (Long dictIpId : dictIpIds) {
          String dictIpIdStr = String.valueOf(dictIpId);
          // 查询包含该安全域ID的应用
          List<ResApp> resAppList = new LambdaQueryChainWrapper<>(resAppMapper).and(
              wrapper1 -> wrapper1.like(ResApp::getAppDestDomain, dictIpIdStr)
                  .or(wrapper2 -> wrapper2.like(ResApp::getAppSrcDomain, dictIpIdStr)))
              .list();
          for (ResApp resApp : resAppList) {
            // 删除应用部署域绑定
            List<String> appDestDomainIds = CollUtil.toList(resApp.getAppDestDomain().split(StrPool.COMMA));
            if (CollUtil.contains(appDestDomainIds, dictIpIdStr)) {
              resApp.setAppDestDomain(this.combineDomainForDeleted(resApp.getAppDestDomain(), dictIpIdStr));
            }
            // 删除应用访问域绑定
            List<String> appSrcDomainIds = CollUtil.toList(resApp.getAppSrcDomain().split(StrPool.COMMA));
            if (CollUtil.contains(appSrcDomainIds, dictIpIdStr)) {
              resApp.setAppSrcDomain(this.combineDomainForDeleted(resApp.getAppSrcDomain(), dictIpIdStr));
            }
            resAppMapper.updateById(resApp);
          }

          // 查询包含该安全域ID的API
          List<ResApi> resApiList = new LambdaQueryChainWrapper<>(resApiMapper).and(
                  wrapper1 -> wrapper1.like(ResApi::getApiDestDomain, dictIpIdStr)
                      .or(wrapper2 -> wrapper2.like(ResApi::getApiSrcDomain, dictIpIdStr)))
              .list();
          for (ResApi resApi : resApiList) {
            // 删除Api部署域绑定
            List<String> appDestDomainIds = CollUtil.toList(resApi.getApiDestDomain().split(StrPool.COMMA));
            if (CollUtil.contains(appDestDomainIds, dictIpIdStr)) {
              resApi.setApiDestDomain(this.combineDomainForDeleted(resApi.getApiDestDomain(), dictIpIdStr));
            }
            // 删除Api访问域绑定
            List<String> appSrcDomainIds = CollUtil.toList(resApi.getApiSrcDomain().split(StrPool.COMMA));
            if (CollUtil.contains(appSrcDomainIds, dictIpIdStr)) {
              resApi.setApiSrcDomain(this.combineDomainForDeleted(resApi.getApiSrcDomain(), dictIpIdStr));
            }
            resApiMapper.updateById(resApi);
          }
        }
      } catch (Exception e) {
        log.error("删除安全域时，刷新资产绑定安全域异常：{}", e);
      }
    });
  }


  private String combineDomainForDeleted(String domain, String dictIpId) {
    List<String> list = CollUtil.toList(domain.split(StringPool.COMMA));
    list.remove(dictIpId);
    return CollUtil.isEmpty(list) ? null : CollUtil.join(list, StringPool.COMMA);
  }

}
