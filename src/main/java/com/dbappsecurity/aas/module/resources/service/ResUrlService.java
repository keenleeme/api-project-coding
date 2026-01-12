package com.dbappsecurity.aas.module.resources.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.text.StrPool;
import cn.hutool.crypto.digest.DigestUtil;
import com.alibaba.excel.EasyExcelFactory;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.QueryChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.event.EventPublisher;
import com.dbappsecurity.aas.event.ResUrlToApiEvent;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.dict.ip.service.DictIpService;
import com.dbappsecurity.aas.module.policy.apiDivision.entity.PolicyArtificialDivision;
import com.dbappsecurity.aas.module.policy.apiDivision.mapper.PolicyArtificialDivisionMapper;
import com.dbappsecurity.aas.module.resources.entity.ResApi;
import com.dbappsecurity.aas.module.resources.entity.ResApp;
import com.dbappsecurity.aas.module.resources.entity.ResUrl;
import com.dbappsecurity.aas.module.resources.entity.ResUrlBO;
import com.dbappsecurity.aas.module.resources.entity.ResUrlContentTypeSelectVO;
import com.dbappsecurity.aas.module.resources.entity.ResUrlDestDomainSelectVO;
import com.dbappsecurity.aas.module.resources.entity.ResUrlQuery;
import com.dbappsecurity.aas.module.resources.entity.ResUrlSrcDomainSelectVO;
import com.dbappsecurity.aas.module.resources.entity.ResUrlVO;
import com.dbappsecurity.aas.module.resources.entity.enums.ApiClassEnum;
import com.dbappsecurity.aas.module.resources.entity.enums.ResStatusEnum;
import com.dbappsecurity.aas.module.resources.mapper.ResApiMapper;
import com.dbappsecurity.aas.module.resources.mapper.ResAppMapper;
import com.dbappsecurity.aas.module.resources.mapper.ResUrlMapper;
import com.dbappsecurity.aas.utils.TransactionCallbackUtil;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * URL资源 服务类
 *
 * @author spike.wang
 * @createTime 2024/01/15 17:16:00
 */
@Slf4j
@Service
public class ResUrlService extends ServiceImpl<ResUrlMapper, ResUrl> {

  private final DictIpService dictIpService;
  private final AppConfig appConfig;
  private final ResApiMapper resApiMapper;
  private final PolicyArtificialDivisionMapper policyArtificialDivisionMapper;
  private final ResApiService resApiService;
  private final ResAppMapper resAppMapper;

  public ResUrlService(DictIpService dictIpService, AppConfig appConfig, ResApiMapper resApiMapper,
      PolicyArtificialDivisionMapper policyArtificialDivisionMapper, ResApiService resApiService,
      ResAppMapper resAppMapper) {
    this.dictIpService = dictIpService;
    this.appConfig = appConfig;
    this.resApiMapper = resApiMapper;
    this.policyArtificialDivisionMapper = policyArtificialDivisionMapper;
    this.resApiService = resApiService;
    this.resAppMapper = resAppMapper;
  }

  /**
   * 查询URL资源列表
   *
   * @param query	URL资源查询条件
   * @return com.dbappsecurity.aas.common.Pages<com.dbappsecurity.aas.module.resources.entity.ResUrlVO>
   * @author zhen.li
   * @date 2024/1/19 11:34
   */
  public Pages<ResUrlVO> getResUrlPages(ResUrlQuery query) {
    Page<ResUrlVO> page = this.baseMapper.findResUrlPage(query.getPages().toMpPage(ResUrlVO.class), query);
    if (Boolean.TRUE.equals(!query.getSubstepQuery()) || Boolean.TRUE.equals(query.getRelatedQuery())) {
      fillResUrlVo(page.getRecords());
    }
    fillResUrlVoWithApp(page.getRecords());
    return Pages.fromMpPage(page);
  }

  private void fillResUrlVoWithApp(List<ResUrlVO> records){
    if(CollectionUtil.isEmpty(records)){
      return;
    }
    List<String> appIds = records.parallelStream().map(ResUrlVO::getAppId).distinct().collect(Collectors.toList());
    if(CollectionUtil.isEmpty(appIds)){
      return;
    }
    Map<String, ResApp> resAppMap  = new HashMap<>();
    CollectionUtil.split(appIds, 2000).parallelStream().forEach(el->{
      Map<String,ResApp> map = new QueryChainWrapper<>(this.resAppMapper)
          .select("app_name_view AS app_name",
              "proto_app",
              "app_status",
              "app_id"
          )
          .in(ResApp.APP_ID,el)
          .list().parallelStream().collect(Collectors.toMap(ResApp::getAppId,o->o,(o1,o2)->o1));
      resAppMap.putAll(map);
    });
    if(MapUtil.isNotEmpty(resAppMap)){
      records.parallelStream().forEach(record->{
        ResApp resApp = resAppMap.get(record.getAppId());
        if(resApp != null){
          record.setAppName(resApp.getAppName());
          record.setProtoApp(resApp.getProtoApp());
          record.setAppStatus(resApp.getAppStatus());
        }
      });
    }
  }

  /**
   * 填充URL资源关联数据
   *
   * @param records 分页记录数据
   * @author zhen.li
   * @date 2024/1/19 11:35
   */
  private void fillResUrlVo(List<ResUrlVO> records) {
    if (records.isEmpty()) {
      return;
    }
    try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
      records.forEach(resUrlVO -> executor.submit(() -> {
        try {
          String urlDestDomain = dictIpService.convertIpDictIdToName(resUrlVO.getUrlDestDomain());
          String urlSrcDomain = dictIpService.convertIpDictIdToName(resUrlVO.getUrlSrcDomain());
          if (CharSequenceUtil.isBlank(urlDestDomain)) {
            resUrlVO.setUrlDestDomain("互联网");
            resUrlVO.setUrlDestDomainId("-1");
          } else {
            resUrlVO.setUrlDestDomain(urlDestDomain);
          }
          if (CharSequenceUtil.isBlank(urlSrcDomain)) {
            resUrlVO.setUrlSrcDomain("互联网");
            resUrlVO.setUrlSrcDomainId("-1");
          } else {
            resUrlVO.setUrlSrcDomain(urlSrcDomain);
          }
        } catch (Exception e) {
          log.warn("填充URL安全域数据异常", e);
        }
      }));
    }
  }

  /**
   * 导出URL资源列表
   *
   * @param query	URL资源查询条件
   * @return com.alibaba.fastjson.JSONObject
   * @author zhen.li
   * @date 2024/1/23 15:14
   */
  public JSONObject exportResUrl(ResUrlQuery query) {
    String exportTemplatePath;
    String exportResultPath = "";
    try {
      exportTemplatePath =
          appConfig.getExcelTemplateFilePath() + StringPool.SLASH + appConfig.getExcelTemplateResUrlName();
      exportResultPath =
          appConfig.getExcelExportDir() + "URL清单" + DateUtil.format(new Date(), "_yyyyMMdd_HHmm_ss_SSS") + ".xlsx";
      //输入输出文件路径处理
      if (FileUtil.exist(exportResultPath) || FileUtil.isDirectory(exportResultPath)) {
        log.warn("查询不到用于导出URL资源的Excel模板文件：{}", exportTemplatePath);
        throw ServiceExceptionUtil.buildException(ExceptionEnum.EXCEL_EXPORT_ERROR, "0",
            "查询不到用于导出URL资源的Excel模板文件，请联系管理员配置");
      }
      FileUtil.mkParentDirs(exportResultPath);
      //查询数据库数据
      query.setPages(new Pages<ResUrlVO>().setPageSize(Long.MAX_VALUE).setCurrentPage(1L));
      Page<ResUrlVO> pages = this.baseMapper.findResUrlPage(query.getPages().toMpPage(), query);
      this.fillResUrlVoWithApp(pages.getRecords());
      this.fillResUrlVo(pages.getRecords());
      //查询下拉框数据
      Map<Integer, List<String>> selectMap = new HashMap<>();
      //应用状态
      selectMap.put(3,
          Arrays.stream(ResStatusEnum.values()).map(ResStatusEnum::getDesc).filter(CharSequenceUtil::isNotBlank)
              .toList());
      //部署域
      selectMap.put(5, this.baseMapper.findResUrlDestDomainSelect(query).stream()
          .map(ResUrlDestDomainSelectVO::getUrlDestDomainName).toList());
      //访问域
      selectMap.put(6, this.baseMapper.findResUrlSrcDomainSelect(query).stream()
          .map(ResUrlSrcDomainSelectVO::getUrlSrcDomainName).toList());
      EasyExcelFactory.write(exportResultPath).withTemplate(exportTemplatePath).sheet(0, "URL资源")
          .registerWriteHandler(new SelectSheetWriteHandler(selectMap)).doFill(pages.getRecords());
      JSONObject jsonObject = new JSONObject();
      jsonObject.put("downloadFilePath", exportResultPath);
      return jsonObject;
    } catch (Exception e) {
      log.warn("导出URL资源Excel失败：", e);
      FileUtil.del(exportResultPath);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.EXCEL_EXPORT_ERROR, "0", e.getMessage());
    }
  }

  /**
   * 修改URL资源信息
   *
   * @param resUrlBO URL资源业务类
   * @return com.dbappsecurity.aas.module.resources.entity.ResUrlVO
   * @author zhen.li
   * @date 2024/1/23 15:44
   */
  public ResUrlVO updateResUrl(ResUrlBO resUrlBO) {
    Wrapper<ResUrl> wrapper = new LambdaQueryChainWrapper<>(this.baseMapper).in(ResUrl::getUrlId,
        CharSequenceUtil.split(resUrlBO.getUrlId(), StrPool.COMMA, 0, true, true)).getWrapper();
    this.update(resUrlBO, wrapper);
    ResUrlVO resUrlVO = new ResUrlVO();
    BeanUtils.copyProperties(resUrlBO, resUrlVO);
    return resUrlVO;
  }

  /**
   * 修改URL资源类型
   *
   * @param resUrlBO URL资源业务类
   * @return com.dbappsecurity.aas.module.resources.entity.ResUrlVO
   * @author zhen.li
   * @date 2024/1/23 19:39
   */
  @Transactional(rollbackFor = Exception.class)
  public ResUrlVO updateResUrlResourceType(ResUrlBO resUrlBO) {
    List<String> urlIdList = CharSequenceUtil.split(resUrlBO.getUrlId(), StrPool.COMMA);
    //记录URL与API的ID映射，用于通知缓存，让其在入库时可顺着API找到URL
    Map<String, String> urlApiIdMapping = HashMap.newHashMap(urlIdList.size());
    //记录操作的资源的应用ID列表，用于通知匹配服务，让其清理掉这些应用缓存
    Set<String> appIdSet = HashSet.newHashSet(urlIdList.size());
    for (String urlId : urlIdList) {
      log.info("将URL资源移动到API资源中：{}", urlId);
      // 1、判断当前URL资源是否存在
      ResUrl resUrl = baseMapper.selectById(urlId);
      if (null == resUrl) {
        log.warn("URL资源不存在：{}", urlId);
        continue;
      }
      ResApi resApi = ResApi.buildResApi(resUrl);
      String apiId = resApi.getApiId();
      // URL转到API时，不直接插入数据，先判断是否存在能合入的API
      String apiPathSegments = JSON.toJSONString(resUrl.getApiPathSegments());
      log.info("判断是否存在能合入的API：{}，{}，{}", apiPathSegments, resUrl.getHttpMethod(), resUrl.getAppId());
      ResApi srcResApi = resApiService.getByPathSegmentsMethodAppId(apiPathSegments,
          resUrl.getHttpMethod(), resUrl.getAppId());
      // 存在能合入的API，且API路径段数相同，则合入API资源
      if (srcResApi != null && srcResApi.getApiPathSegments().size() == resApi.getApiPathSegments().size()) {
        log.info("存在能合入的API，合入API资源");
        // 将URL合入到可合并的API上
        resApiService.mergeApiResFromKafka(srcResApi, resApi);
        apiId = srcResApi.getApiId();
      } else {
        // 没有能合入的API，则判断API资源表是否存在相同的API
        log.info("不存在能合入的API，判断API资源表是否存在相同的API");
        // 根据 <appId + apiMethod + apiPath> 判断当前API资源是否存在
        QueryWrapper<ResApi> queryWrapper = new QueryWrapper<ResApi>()
            .eq(ResApi.API_METHOD, resApi.getApiMethod())
            .eq("md5(" + ResApi.API_PATH + ")", DigestUtil.md5Hex(resApi.getApiPath()))
            .eq(ResApi.APP_ID, resApi.getAppId())
            .last("LIMIT 1");
        ResApi existedApi = this.resApiService.getOne(queryWrapper, false);
        if (existedApi != null) {
          // 将URL合入到可合并的API上
          log.info("存在相同的API，将URL合入到可合并的API上：{}", existedApi.getApiId());
          resApiService.mergeApiResFromKafka(existedApi, resApi);
          apiId = existedApi.getApiId();
        } else {
          log.info("不存在能合入的API，也不存在相同的API，插入API资源");
          // 插入API资源
          resApiMapper.insert(resApi);
        }
      }

      // 2、在人工划分策略表里保存一条数据
      PolicyArtificialDivision artificialDivision = new LambdaQueryChainWrapper<>(this.policyArtificialDivisionMapper)
          .eq(PolicyArtificialDivision::getResourceId, apiId).one();
      if (artificialDivision != null) {
        artificialDivision.setResourceType(ApiClassEnum.API.getValue());
        policyArtificialDivisionMapper.updateById(artificialDivision);
      } else {
        log.info("新增一条新的人工划分策略");
        PolicyArtificialDivision policyArtificialDivision = new PolicyArtificialDivision();
        policyArtificialDivision.setResourceId(apiId)
            .setResourceType(ApiClassEnum.API.getValue());
        policyArtificialDivisionMapper.insert(policyArtificialDivision);
      }

      urlApiIdMapping.put(urlId, apiId);
      appIdSet.add(resUrl.getAppId());
    }
    // 将URL资源表的数据批量删除
    baseMapper.deleteByIds(urlIdList);

    ResUrlVO resUrlVO = new ResUrlVO();
    BeanUtils.copyProperties(resUrlBO, resUrlVO);

    // 合并完成，等事务结束后发布事件，标识这些URL被转到了API
    TransactionCallbackUtil.registerCommitCallback(() -> EventPublisher.publishEventAsync(new ResUrlToApiEvent(urlApiIdMapping, appIdSet)));

    return resUrlVO;
  }

  /**
   * 获取URL资源返回类型选择器
   *
   * @param query	URL资源查询条件
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.ResUrlContentTypeSelectVO>
   * @author zhen.li
   * @date 2024/1/19 14:08
   */
  public ArrayList<ResUrlContentTypeSelectVO> getResUrlContentTypeSelect(ResUrlQuery query) {
    return this.baseMapper.findResUrlContentTypeSelect(query);
  }

  /**
   * 查询URL资源部署域选择器
   *
   * @param query	URL资源查询条件
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.ResUrlDestDomainSelectVO>
   * @author zhen.li
   * @date 2024/1/19 16:07
   */
  public ArrayList<ResUrlDestDomainSelectVO> getResUrlDestDomainSelect(ResUrlQuery query) {
    return this.baseMapper.findResUrlDestDomainSelect(query);
  }

  /**
   * 查询URL资源访问域选择器
   *
   * @param query	URL资源查询条件
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.ResUrlSrcDomainSelectVO>
   * @author zhen.li
   * @date 2024/1/19 16:07
   */
  public ArrayList<ResUrlSrcDomainSelectVO> getResUrlSrcDomainSelect(ResUrlQuery query) {
    return this.baseMapper.findResUrlSrcDomainSelect(query);
  }

  public void copyData() {
    List<ResApi> resApiList = new LambdaQueryChainWrapper<>(this.resApiMapper).eq(ResApi::getApiClass, ApiClassEnum.URL)
        .list();
    // 1、从API资源表内查询出所有的URL资源
    for (ResApi resApi : resApiList) {
      try {
        ResUrl resUrl = ResUrl.buildResUrl(resApi);
        this.baseMapper.insert(resUrl);
      } catch (Exception e) {
        log.error("当前URL已存在，不需要重复保存");
      }
    }
    // 2、删除API资源表中的URL类型的数据
    this.resApiMapper.deleteByIds(resApiList.stream().map(ResApi::getApiId).toList());
  }

  /**
   * 根据URL信息获取URL ID
   *
   * @param urlPath    URL路径信息（去参数）
   * @param httpMethod HTTP方法
   * @param appId      应用ID
   *
   * @return java.lang.Long 找到的URL ID，如果为空则说明不存在
   *
   * @author spike.wang
   * @date 2024/3/13 11:53
   */
  public Long getIdByUrl(String urlPath, String httpMethod, String appId) {
    return this.getBaseMapper().getIdByUrlInfo(urlPath, httpMethod, appId);
  }

  /**
   * 保存URL资源并获取ID(忽略冲突)
   *
   * @param resUrl URL资源
   * @return java.lang.Long
   *
   * @author zhen.li
   * @date 2025/12/25 9:44
  */
  public Long saveIgnoreConflictAndGetId(ResUrl resUrl) {
    int inserted = this.getBaseMapper().insertIgnoreOnConflict(resUrl);
    if (inserted > 0) {
      return Long.valueOf(resUrl.getUrlId());
    }
    return this.getIdByUrl(resUrl.getUrlPath(), resUrl.getHttpMethod(), resUrl.getAppId());
  }

  /**
   * 流式查询URL列表，查出按更新时间最近的几条
   *
   * @param count       要查询最近的几条
   * @param urlConsumer 流式结果消费者
   *
   * @author spike.wang
   * @date 2024/3/13 13:39
   */
  @Transactional
  public void listUrlStreamingByCount(int count, Consumer<ResUrl> urlConsumer) {
    this.baseMapper.listUrlStreamingByCount(count,
        resultContext -> urlConsumer.accept(resultContext.getResultObject()));
  }

  /**
   * 获取ai解读业务数据标签下拉框集合
   *
   * @return java.util.ArrayList<java.lang.String>
   *
   * @author zhen.li
   * @date 2024/5/13 10:36
   */
  public ArrayList<String> aiInInterpretationBusinessDataSelect(ResUrlQuery query){
    return this.getBaseMapper().aiInInterpretationBusinessDataSelect(query);
  }

  /**
   * 获取ai解读业务类型下拉框集合
   *
   * @return java.util.ArrayList<java.lang.String>
   *
   * @author zhen.li
   * @date 2024/5/13 10:36
   */
  public ArrayList<String> aiInterpretationBusinessTypeSelect(ResUrlQuery query){
    return this.getBaseMapper().aiInterpretationBusinessTypeSelect(query);
  }

}
