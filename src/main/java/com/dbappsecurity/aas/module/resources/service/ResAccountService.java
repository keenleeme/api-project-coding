package com.dbappsecurity.aas.module.resources.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.event.EventPublisher;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.report.query.mapper.ResAccountReportQueryMapper;
import com.dbappsecurity.aas.module.resources.entity.RelateAppGroupVO;
import com.dbappsecurity.aas.module.resources.entity.ResAccount;
import com.dbappsecurity.aas.module.resources.entity.ResAccountBO;
import com.dbappsecurity.aas.module.resources.entity.ResAccountLifeCycleConfig;
import com.dbappsecurity.aas.module.resources.entity.ResAccountQuery;
import com.dbappsecurity.aas.module.resources.entity.ResAccountVO;
import com.dbappsecurity.aas.module.resources.entity.chart.ReportChart;
import com.dbappsecurity.aas.module.resources.entity.enums.ResStatusEnum;
import com.dbappsecurity.aas.module.resources.mapper.ResAccountMapper;
import com.dbappsecurity.aas.module.risk.behavior.entity.config.RiskBehaviorBodyInfoConfig;
import com.dbappsecurity.aas.module.risk.behavior.entity.config.RiskBehaviorBodyInfoViewConfig;
import com.dbappsecurity.aas.module.system.config.service.SystemConfigService;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 账号资源 服务类
 *
 * @author zhen.li
 * @createTime 2022/08/25 15:45:00
 */
@Slf4j
@Service
public class ResAccountService extends ServiceImpl<ResAccountMapper, ResAccount> {

  private static final String CACHE_NAME = "ACCOUNT_LIFE_CYCLE_CONFIG";

  private final SystemConfigService systemConfigService;

  private final AppConfig appConfig;

  private final ResAccountReportQueryMapper resAccountReportQueryMapper;

  public ResAccountService(SystemConfigService systemConfigService, AppConfig appConfig,
      ResAccountReportQueryMapper resAccountReportQueryMapper) {
    this.systemConfigService = systemConfigService;
    this.appConfig = appConfig;
    this.resAccountReportQueryMapper = resAccountReportQueryMapper;
  }

  /**
   * 账号资源信息 分页查询
   *
   * @param query 分页查询条件对象
   *
   * @return com.dbappsecurity.aas.common.Pages<ResAccountVO>
   *
   * @author zhen.li
   * @date 2022/8/29 11:19
   */
  public Pages<ResAccountVO> getResAccountPages(ResAccountQuery query) {
    Page<ResAccountVO> pages = this.baseMapper.findResAccountPages(query.getPages().toMpPage(ResAccountVO.class), query);
    return Pages.fromMpPage(pages);
  }

  /**
   * 账号资源信息 分页查询
   *
   * @param query	分页查询条件对象
   * @return com.dbappsecurity.aas.common.Pages<com.dbappsecurity.aas.module.resources.entity.ResAccountVO>
   * @throws
   * @author stream.shen
   * @date 2023/5/8 16:16
  */
  public Pages<ResAccountVO> getResAccountSimplePages(ResAccountQuery query) {
    Page<ResAccountVO> pages = this.baseMapper.findResAccountSimplePages(query.getPages().toMpPage(ResAccountVO.class), query);
    return Pages.fromMpPage(pages);
  }

  /**
   * 获取单个账号资源信息
   *
   * @param resAccountId 账号资源信息ID
   *
   * @return com.dbappsecurity.aas.module.resources.entity.ResAccountVO
   *
   * @author zhen.li
   * @date 2022/8/29 11:23
   */
  public ResAccountVO getResAccount(Long resAccountId) {
    ResAccountVO resAccountVO = new ResAccountVO();
    ResAccount resAccount = this.getById(resAccountId);
    if (ObjectUtil.isNotNull(resAccount)) {
      BeanUtil.copyProperties(resAccount, resAccountVO);
      String departmentName = this.resAccountReportQueryMapper.findResAccountDepartmentName(resAccountId.toString());
      resAccountVO.setDepartmentName(departmentName);
    } else {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_ERROR, "1");
    }
    return resAccountVO;
  }

  /**
   * 修改账号资源信息
   *
   * @param resAccountBO 账号资源信息业务bean对象
   *
   * @return com.dbappsecurity.aas.module.resources.entity.ResAccountVO
   *
   * @author zhen.li
   * @date 2022/8/29 13:53
   */
  public ResAccountVO updateResAccount(ResAccountBO resAccountBO) {
    ResAccount resAccount = this.getById(resAccountBO.getAccountId());
    if (ObjectUtil.isNull(resAccount)) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_ERROR, "1");
    }
    if (ObjectUtil.isNull(resAccountBO.getAccountComment())) {
      resAccount.setAccountComment("");
    } else {
      resAccount.setAccountComment(resAccountBO.getAccountComment());
    }
    this.baseMapper.updateById(resAccount);
    ResAccountVO resAccountVO = new ResAccountVO();
    BeanUtil.copyProperties(resAccount, resAccountVO);
    return resAccountVO;
  }

  /**
   * 根据账号内容和应用id查询账号资源信息
   *
   * @param accountValue 账号内容
   * @param appId        应用id
   *
   * @return com.dbappsecurity.aas.module.resources.entity.ResAccount
   *
   * @author zhen.li
   * @date 2022/9/6 14:13
   */
  public ResAccount getByAccountValueAndAppId(String accountValue, Long appId) {
    return new LambdaQueryChainWrapper<>(this.baseMapper).eq(ResAccount::getAccountValue, accountValue)
        .eq(ResAccount::getAppId, appId).one();
  }

  /**
   * 获取账号生命周期自动打标周期配置
   *
   * @return com.dbappsecurity.aas.module.resources.entity.ResAccountLifeCycleConfig
   *
   * @author zhen.li
   * @date 2022/11/22 14:58
   */
  @Cacheable(cacheNames = CACHE_NAME, key = "#root.method.returnType")
  public ResAccountLifeCycleConfig getAccountLifeCycleConfig() {
    return systemConfigService.getConfigBean(ResAccountLifeCycleConfig.class);
  }

  /**
   * 更新账号生命周期自动打标周期配置
   *
   * @param accountLifeCycleConfig 账号生命周期自动打标周期配置
   *
   * @return com.dbappsecurity.aas.module.resources.entity.ResAccountLifeCycleConfig
   *
   * @author zhen.li
   * @date 2022/11/22 14:59
   */
  @CacheEvict(cacheNames = CACHE_NAME, key = "#root.method.returnType")
  public ResAccountLifeCycleConfig updateAccountLifeCycleConfig(ResAccountLifeCycleConfig accountLifeCycleConfig) {
    ResAccountLifeCycleConfig resAccountLifeCycleConfig = systemConfigService.updateByConfigBean(accountLifeCycleConfig);
    EventPublisher.publishEventAsync(resAccountLifeCycleConfig);

    return resAccountLifeCycleConfig;
  }

  /**
   * 将复活账号打上复活标签
   *
   * @param accountLifeCycleMarkPeriod 账号生命周期打标周期
   *
   * @author zhen.li
   * @date 2023/1/9 11:30
  */
  public void markResAccountAsRelive(Integer accountLifeCycleMarkPeriod) {
    this.baseMapper.markResAccountAsRelive(accountLifeCycleMarkPeriod);
  }
  /**
   * 将活跃应用打上活跃标签
   *
   * @param accountLifeCycleMarkPeriod 账号生命周期打标周期
   *
   * @author zhen.li
   * @date 2022/12/20 16:08
  */
  public void markResAccountAsActive(Integer accountLifeCycleMarkPeriod) {
    this.baseMapper.markResAccountAsActive(accountLifeCycleMarkPeriod);
  }

  /**
   * 将疑似下线账号打上疑似下线标签
   *
   * @param accountLifeCycleMarkPeriod 账号生命周期打标周期
   *
   * @author zhen.li
   * @date 2022/11/22 17:24
   */
  public void markResAccountAsOffline(Integer accountLifeCycleMarkPeriod) {
    this.baseMapper.markResAccountAsOffline(accountLifeCycleMarkPeriod);
  }

  /**
   * 统计账号组织架构TOP10
   *
   * @param resAccount 查询条件对象
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.chart.ReportChart>
   *
   * @author zhen.li
   * @date 2022/11/23 16:15
   */
  public ArrayList<ReportChart> getResAccountDepartmentTop10(ResAccountQuery resAccount) {
    return this.baseMapper.findResAccountDepartmentTop10(resAccount);
  }

  /**
   * 统计应用账号统计TOP10
   *
   * @param resAccount 查询条件对象
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.chart.ReportChart>
   *
   * @author zhen.li
   * @date 2022/11/23 16:15
   */
  public ArrayList<ReportChart> getResAccountAppTop10(ResAccountQuery resAccount) {
    return this.baseMapper.findResAccountAppTop10(resAccount);
  }

  /**
   * 导出账号资源文件 导出的字段为页面展示字段
   *
   * @param resAccountQuery 账号资源查询条件对象
   *
   * @return com.alibaba.fastjson.JSONObject
   *
   * @author stream.shen
   * @date 2022/11/23 20:47
   */
  public JSONObject exportResAccount(ResAccountQuery resAccountQuery) {
    String exportTemplatePath;
    String exportResultPath = "";
    try {
      exportTemplatePath =
          appConfig.getExcelTemplateFilePath() + StringPool.SLASH + appConfig.getExcelTemplateResAccountName();
      exportResultPath =
          appConfig.getExcelExportDir() + "账号清单" + DateUtil.format(new Date(), "_yyyyMMdd_HHmm_ss_SSS") + ".xlsx";
      //输入输出文件路径处理
      if (FileUtil.exist(exportResultPath) || FileUtil.isDirectory(exportResultPath)) {
        log.warn("查询不到用于导出账号资源的Excel模板文件：{}", exportTemplatePath);
        throw ServiceExceptionUtil.buildException(ExceptionEnum.EXCEL_EXPORT_ERROR, "0",
            "查询不到用于导出账号资源的Excel模板文件，请联系管理员配置");
      }
      FileUtil.mkParentDirs(exportResultPath);
      //查询下拉框数据
      Map<Integer, List<String>> selectMap = new HashMap<>();
      //应用状态
      selectMap.put(4,
          Arrays.stream(ResStatusEnum.values()).map(ResStatusEnum::getDesc).filter(CharSequenceUtil::isNotBlank)
              .collect(Collectors.toList()));
      //查询数据库数据
      resAccountQuery.getPages().setCurrentPage(-1L).setPageSize(-1L);
      Page<ResAccountVO> pages = this.baseMapper.exportResAccountPages(resAccountQuery.getPages().toMpPage(ResAccountVO.class),
          resAccountQuery);
      EasyExcel.write(exportResultPath).withTemplate(exportTemplatePath).sheet(0, "账号清单")
          .registerWriteHandler(new SelectSheetWriteHandler(selectMap)).doFill(pages.getRecords());
      JSONObject jsonObject = new JSONObject();
      jsonObject.put("downloadFilePath", exportResultPath);
      return jsonObject;
    } catch (Exception e) {
      log.warn("导出账号资源Excel失败：", e);
      FileUtil.del(exportResultPath);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.EXCEL_EXPORT_ERROR, "0", e.getMessage());
    }
  }

  public RiskBehaviorBodyInfoViewConfig getRiskBehaviorBodyInfoViewConfig(RiskBehaviorBodyInfoConfig config){
    return this.getBaseMapper().getRiskBehaviorBodyInfoViewConfig(config);
  }

  /**
   * 流式拉取最近更新过的账号资源的账号ID和应用ID信息
   *
   * @param count           拉取最近多少条
   * @param accountConsumer 结果消费者
   *
   * @author spike.wang
   * @date 2024/3/15 14:15
   */
  @Transactional // PG的流式查询要求setAutoCommit(false)
  public void listAccountIdAppIdStreamingByCount(int count, Consumer<ResAccount> accountConsumer) {
    this.baseMapper.listAccountIdAppIdStreamingByCount(count,
        resultContext -> accountConsumer.accept(resultContext.getResultObject()));
  }

  /**
   * 获取账号资源关联应用分组筛选
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.RelateAppGroupVO>
   * @throws
   * @author stream.shen
   * @date 2024/8/22 18:17
  */
  public ArrayList<RelateAppGroupVO> resAccountRelateAppGroup(ResAccountQuery resAccount){
    return this.baseMapper.resAccountRelateAppGroup(resAccount);
  }
}
