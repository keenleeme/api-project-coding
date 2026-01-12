package com.dbappsecurity.aas.module.resources.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.UserAuthAssetQuery;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.audit.log.entity.enums.YesNoEnum;
import com.dbappsecurity.aas.module.dispatch.entity.AllAccountPickVO;
import com.dbappsecurity.aas.module.resources.entity.*;
import com.dbappsecurity.aas.module.resources.entity.*;
import com.dbappsecurity.aas.module.resources.entity.enums.AccountPickSourceEnum;
import com.dbappsecurity.aas.module.resources.entity.enums.AccountPickStatusEnum;
import com.dbappsecurity.aas.module.resources.mapper.AccountPickMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.module.system.config.service.SystemConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 账号提取配置 服务类
 *
 * @author zhen.li
 * @createTime 2022/08/25 15:45:00
 */
@Slf4j
@Service
public class AccountPickService extends ServiceImpl<AccountPickMapper, AccountPick> {

  private final SystemConfigService systemConfigService;
  private final AppConfig appConfig;

  public AccountPickService(SystemConfigService systemConfigService, AppConfig appConfig) {
    this.systemConfigService = systemConfigService;
    this.appConfig = appConfig;
  }

  /**
   * 查询账号提取配置列表
   *
   * @param accountPick 账号提取配置 查询条件对象
   * @return com.dbappsecurity.aas.common.Pages<AccountPickVO>
   * @author zhen.li
   * @date 2022/8/25 19:42
   */
  public Pages<AccountPickVO> getAccountPickPages(AccountPickQuery accountPick) {
    Page<AccountPickVO> page = this.baseMapper.findAccountPickPage(accountPick.getPages().toMpPage(), accountPick);
    return Pages.fromMpPage(page);
  }

  /**
   * 获取单个账号提取配置
   *
   * @param accountPickId 账号提取配置ID
   * @return com.dbappsecurity.aas.module.resources.entity.AccountPickVO
   * @author zhen.li
   * @date 2022/8/25 19:48
   */
  public AccountPickVO getAccountPick(Long accountPickId) {
    AccountPickVO accountPickVO = new AccountPickVO();
    AccountPick accountPick = this.getById(accountPickId);
    if (ObjectUtil.isNotNull(accountPick)) {
      BeanUtil.copyProperties(accountPick, accountPickVO);
    } else {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_ERROR, "1");
    }
    return accountPickVO;
  }

  /**
   * 修改账号提取配置状态
   *
   * @param updateBO 账号提取配置 业务Bean对象
   * @return com.dbappsecurity.aas.module.resources.entity.AccountPickUpdateVO
   * @author zhen.li
   * @date 2022/8/26 10:53
   */
  public AccountPickUpdateVO updateAccountPickStatus(AccountPickUpdateBO updateBO) {
    AccountPickUpdateVO updateVO = new AccountPickUpdateVO();
    List<AccountPickVO> accountPickList = this.baseMapper.findAccountPickList(updateBO);
    if (CollUtil.isNotEmpty(accountPickList)) {
      Integer newAccountPickStatus = updateBO.getNewAccountPickStatus().intValueOf();
      accountPickList.stream().map(AccountPickVO::getAccountPickId).forEach(v -> {
        AccountPick accountPick = this.getById(Long.parseLong(v));
        accountPick.setAccountPickStatus(newAccountPickStatus);
        this.updateById(accountPick);
      });
    } else {
      log.warn("修改账号提取配置状态数据为空！");
      throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_ERROR, "1");
    }
    BeanUtil.copyProperties(updateBO, updateVO);
    return updateVO;
  }

  /**
   * 新增账号提取配置
   *
   * @param accountPick 账号提取配置
   * @return com.dbappsecurity.aas.module.resources.entity.AccountPickBO
   * @author zhen.li
   * @date 2022/8/26 16:23
   */
  public AccountPickBO addAccountPick(AccountPickBO accountPick) {
    //判断appId参数是否在权限范围内
    List<String> authAppIdList = accountPick.getAuthAppIdList();
    if(CollectionUtil.isNotEmpty(authAppIdList) && (!authAppIdList.contains(accountPick.getAppId().toString()))){
        throw ServiceExceptionUtil.buildException(ExceptionEnum.OPERATION_NOT_EXECUTABLE,"1","新增账号提取配置所选应用不在当前账号授权资产范围内");
    }
    accountPick.setAccountPickSource(AccountPickSourceEnum.USER.getValue());
    // 引入限制条件：同一应用ID同一API的ID只能存在一条账号提取
    AccountPick existPick = this.getAnotherAccountPickByAppIdAndApiId(accountPick.getAppId(), accountPick.getApiId(), null);
    if (ObjectUtil.isNotNull(existPick)) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.OPERATION_NOT_EXECUTABLE, "1", "同一应用ID且同一API的ID只能存在一条账号提取配置");
    }
    this.baseMapper.insert(accountPick);
    return accountPick;
  }

  /**
   * 修改账号提取配置
   *
   * @param updateBO 账号提取配置 业务Bean对象
   * @return com.dbappsecurity.aas.module.resources.entity.AccountPickUpdateVO
   * @author zhen.li
   * @date 2022/8/29 10:34
   */
  public AccountPickUpdateVO updateAccountPick(AccountPickUpdateBO updateBO) {
    AccountPick accountPick = this.getById(Long.parseLong(updateBO.getAccountPickId()));
    if (ObjectUtil.isNull(accountPick)) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_ERROR, "1");
    }
    //判断appId参数是否在权限范围内
    List<String> authAppIdList = updateBO.getAuthAppIdList();
    if(CollectionUtil.isNotEmpty(authAppIdList) && (!authAppIdList.contains(accountPick.getAppId().toString()))){
      throw ServiceExceptionUtil.buildException(ExceptionEnum.OPERATION_NOT_EXECUTABLE,"1","修改账号提取配置所选应用不在当前账号授权资产范围内");
    }
    // 引入限制条件：同一应用ID同一API的ID只能存在一条账号提取
    AccountPick existPick = this.getAnotherAccountPickByAppIdAndApiId(accountPick.getAppId(), accountPick.getApiId(), Long.valueOf(updateBO.getAccountPickId()));
    if (ObjectUtil.isNotNull(existPick)) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.OPERATION_NOT_EXECUTABLE, "1", "同一应用ID且同一API的ID只能存在一条账号提取配置");
    }
    String accountPickComment = updateBO.getAccountPickComment() != null ? updateBO.getAccountPickComment() : "";
    accountPick.setApiId(Long.valueOf(updateBO.getApiId()))
        .setAppId(Long.valueOf(updateBO.getAppId()))
        .setAccountPickStatus(Integer.valueOf(updateBO.getAccountPickStatus()))
        .setAccountPickComment(accountPickComment)
        .setAccountPickLocation(updateBO.getAccountPickLocation())
        .setAccountTokenLocation(updateBO.getAccountTokenLocation());
    this.baseMapper.updateById(accountPick);
    AccountPickUpdateVO accountPickUpdateVO = new AccountPickUpdateVO();
    BeanUtil.copyProperties(updateBO, accountPickUpdateVO);
    return accountPickUpdateVO;
  }

  /**
   * 根据应用ID、API的ID查询数据库是否已存在账号提取配置信息
   *
   * @param appId 应用ID
   * @param apiId API的ID
   * @param accountPickId 账号提取配置ID
   * @return com.dbappsecurity.aas.module.resources.entity.AccountPick
   * @author zhen.li
   * @date 2022/9/6 11:24
   */
  public AccountPick getAnotherAccountPickByAppIdAndApiId(Long appId, Long apiId, Long accountPickId) {
    return new LambdaQueryChainWrapper<>(this.baseMapper)
        .eq(AccountPick::getAppId, appId)
        .eq(AccountPick::getApiId, apiId)
        // 如果账号提取配置ID不为空，增加不等于当前账号提取配置ID条件
        .ne(ObjectUtil.isNotNull(accountPickId), AccountPick::getAccountPickId, accountPickId)
        .one();
  }

  /**
   * 删除账号提取配置
   *
   * @param accountPickId 账号提取配置id，多个用,拼接
   * @return java.util.ArrayList<AccountPickVO>
   * @author zhen.li
   * @date 2022/8/26 14:29
   */
  @Transactional(rollbackFor = Exception.class)
  public ArrayList<AccountPickVO> deleteAccountPick(String accountPickId) {
    if (StrUtil.isBlank(accountPickId)) {
      return new ArrayList<>(0);
    }
    Set<Long> collectAccountPickId = CollUtil.newHashSet(accountPickId.split(",")).stream().map(Long::parseLong).collect(Collectors.toSet());
    //对accountPickId根据权限范围过滤
    List<Long> authAppIdList = new UserAuthAssetQuery().getAuthAppIdList().stream().map(Long::valueOf).collect(Collectors.toList());
    if(CollectionUtil.isNotEmpty(authAppIdList)){
      if(authAppIdList.contains(-1L)){
        return new ArrayList<>();
      }else {
        collectAccountPickId = CollectionUtil.intersectionDistinct(collectAccountPickId,authAppIdList);
      }
    }
    if(CollectionUtil.isEmpty(collectAccountPickId)){
      return new ArrayList<>();
    }
    Wrapper<AccountPick> wrapper = new LambdaQueryChainWrapper<>(this.baseMapper)
        .in(AccountPick::getAccountPickId, collectAccountPickId)
        .getWrapper();
    List<AccountPick> accountPicks = this.baseMapper.selectList(wrapper);
    ArrayList<AccountPickVO> voList = accountPicks.stream().map(o -> {
      AccountPickVO vo = new AccountPickVO();
      BeanUtils.copyProperties(o, vo);
      return vo;
    }).collect(Collectors.toCollection(ArrayList::new));
    this.baseMapper.delete(wrapper);
    return voList;
  }

  /**
   * 查询所有启用的账号提取配置
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.AccountPickVO>
   * @author zhen.li
   * @date 2022/8/26 18:04
   */
  public ArrayList<AccountPickVO> getAllEnableAccountPick() {
    AccountPickUpdateBO query = new AccountPickUpdateBO();
    query.setAccountPickStatus(AccountPickStatusEnum.ENABLE.getValue());
    List<AccountPickVO> accountPickList = this.baseMapper.findAccountPickList(query);
    return (ArrayList<AccountPickVO>) accountPickList;
  }

  public List<AllAccountPickVO> getAllEnableAccountPickDispatch(){
    return this.baseMapper.getAllEnableAccountPickDispatch();
  }

  /**
   * 获取账号提取设置
   *
   * @return com.dbappsecurity.aas.module.resources.entity.AccountPickConfig
   * @author zhen.li
   * @date 2022/8/26 18:49
   */
  public AccountPickConfig getAccountPickConfig() {
    return systemConfigService.getConfigBean(AccountPickConfig.class);
  }

  /**
   * 修改账号提取设置
   *
   * @param accountPickConfig 账号提取设置
   * @return com.dbappsecurity.aas.module.resources.entity.AccountPickConfig
   * @author zhen.li
   * @date 2022/8/26 18:52
   */
  public AccountPickConfig updateAccountPickConfig(AccountPickConfig accountPickConfig) {
    AccountPickConfig config = systemConfigService.updateByConfigBean(accountPickConfig);
    // 更新账号提取内部使用配置
    AccountPickInnerConfig accountPickInnerConfig = getAccountPickInnerConfig();
    String httpLoginConfig = accountPickInnerConfig.getHttpLoginConfig();
    JSONObject httpLoginConfigJson = JSONObject.parseObject(httpLoginConfig);
    httpLoginConfigJson.put("account_pick_auto_config_enable", YesNoEnum.YES.getValue().equals(Integer.valueOf(accountPickConfig.getAccountPickAutoConfig())));
    accountPickInnerConfig.setHttpLoginConfig(httpLoginConfigJson.toJSONString());
    this.updateAccountPickInnerConfig(accountPickInnerConfig);
    return config;
  }

  /**
   * 获取账号提取内部使用配置信息
   *
   * @return com.dbappsecurity.aas.module.resources.entity.AccountPickInnerConfig
   * @author zhen.li
   * @date 2024/1/17 11:12
  */
  public AccountPickInnerConfig getAccountPickInnerConfig() {
    // 1、获取账号提取内部使用配置
    AccountPickInnerConfig accountPickInnerConfig = systemConfigService.getConfigBean(AccountPickInnerConfig.class);
    // 2、判断系统配置信息是否为空，若不为空直接返回
    if (CharSequenceUtil.isNotBlank(accountPickInnerConfig.getHttpLoginConfig())) {
      return accountPickInnerConfig;
    }
    // 3、从服务器的配置文件中读取，并返回
    String accountPickHttpLoginConfPath = appConfig.getAccountPickHttpLoginConfPath();
    if (!FileUtil.exist(accountPickHttpLoginConfPath)) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.OPERATION_NOT_EXECUTABLE, "1", "服务器的配置文件不存在，读取异常");
    }
    String httpLoginConfig = FileUtil.readUtf8String(accountPickHttpLoginConfPath);
    accountPickInnerConfig.setHttpLoginConfig(JSON.parseObject(httpLoginConfig).toJSONString());
    return accountPickInnerConfig;
  }

  /**
   * 修改账号提取内部使用配置信息
   *
   * @param accountPickInnerConfig 账号提取内部使用配置
   * @return com.dbappsecurity.aas.module.resources.entity.AccountPickInnerConfig
   * @author zhen.li
   * @date 2024/1/17 11:12
  */
  public AccountPickInnerConfig updateAccountPickInnerConfig(AccountPickInnerConfig accountPickInnerConfig) {
    // 1、更新账号提取内部使用配置
    AccountPickInnerConfig innerConfig = systemConfigService.updateByConfigBean(accountPickInnerConfig);
    // 2、将账号提取内部使用配置保存到服务器配置文件
    String accountPickHttpLoginConfPath = appConfig.getAccountPickHttpLoginConfPath();
    if (!FileUtil.exist(accountPickHttpLoginConfPath)) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.OPERATION_NOT_EXECUTABLE, "1", "服务器的配置文件不存在，写入异常");
    }
    FileUtil.writeUtf8String(accountPickInnerConfig.getHttpLoginConfig(), accountPickHttpLoginConfPath);
    // 3、更新账号提取配置
    JSONObject httpLoginConfigJson = JSONObject.parseObject(accountPickInnerConfig.getHttpLoginConfig());
    AccountPickConfig accountPickConfig = new AccountPickConfig()
        .setAccountPickAutoConfig(Boolean.TRUE.equals(httpLoginConfigJson.getBoolean("account_pick_auto_config_enable")) ? "1" : "0");
    this.systemConfigService.updateByConfigBean(accountPickConfig);
    return innerConfig;
  }

}
