package com.dbappsecurity.aas.module.resources.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dbappsecurity.aas.module.report.query.entity.CommandDistributionVO;
import com.dbappsecurity.aas.module.report.query.entity.ResAccountAccessApiVO;
import com.dbappsecurity.aas.module.resources.entity.RelateAppGroupVO;
import com.dbappsecurity.aas.module.resources.entity.ResApi;
import com.dbappsecurity.aas.module.resources.entity.ResApiContentTypeSelectVO;
import com.dbappsecurity.aas.module.resources.entity.ResApiDestDomainSelectVO;
import com.dbappsecurity.aas.module.resources.entity.ResApiMergeTemplate;
import com.dbappsecurity.aas.module.resources.entity.ResApiQuery;
import com.dbappsecurity.aas.module.resources.entity.ResApiSrcDomainSelectVO;
import com.dbappsecurity.aas.module.resources.entity.ResApiVO;
import com.dbappsecurity.aas.module.resources.entity.chart.ReportChart;
import com.dbappsecurity.aas.module.resources.entity.chart.ResApiChart;
import com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragility;
import com.dbappsecurity.aas.module.system.filterRule.entity.FilterBodyInfoBO;
import com.dbappsecurity.aas.module.system.filterRule.entity.ResourceFilterQuery;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedList;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.session.ResultHandler;
import org.springframework.data.util.Pair;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * API资源 Mapper 接口
 *
 * @author stream.shen
 * @createTime 2022/06/29 21:04:00
 */
@Mapper
public interface ResApiMapper extends BaseMapper<ResApi> {

  /**
   * API资源 分页查询
   *
   * @param page  分页对象
   * @param query 查询条件对象
   *
   * @author stream.shen
   * @date 2022/06/29 21:04:00
   */
  Page<ResApiVO> findResApiPage(@Param("page") Page page, @Param("query") ResApiQuery query);

  /**
   * API资源脆弱性风险数量TOP10
   *
   * @param
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.ResApiVO>
   * @throws
   * @author stream.shen
   * @date 2024/7/10 14:33
  */
   ArrayList<ResApiVO> getRiskFragilityCountTop10();

  /**
   * API资源 分页查询
   *
   * @param page  分页对象
   * @param query 查询条件对象
   *
   * @return com.baomidou.mybatisplus.extension.plugins.pagination.Page<com.dbappsecurity.aas.module.resources.entity.ResApiVO>
   * @throws
   * @author stream.shen
   * @date 2023/5/8 14:33
  */
  Page<ResApiVO> findResApiSimplePage(@Param("page") Page page, @Param("query") ResApiQuery query);

  /**
   * 应用画像查询API资源列表
   *
   * @param query API资源查询条件对象
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.ResApiVO>
   *
   * @author stream.shen
   * @date 2022/12/6 16:03
   */
  ArrayList<ResApiVO> findResApiTree(@Param("query") ResApiQuery query);

  /**
   * 根据API路径分片信息和应用系统ID查询所有符合条件的ResApi
   *
   * @param apiPathSegments API路径分片信息(单个)
   * @param apiPathLength   API路径分片原始长度
   * @param httpMethod      请求方式
   * @param appId           应用系统ID
   * @param apiId           API资源ID
   *
   * @return java.util.List<com.dbappsecurity.aas.module.resources.entity.ResApi>
   *
   * @author stream.shen
   * @date 2022/8/22 13:43
   */
  List<ResApi> findAllResApiByPathSegmentsAppId(@Param("apiPathSegments") String apiPathSegments,
      @Param("apiPathLength") Integer apiPathLength,
      @Param("httpMethod") String httpMethod, @Param("appId") String appId, @Param("apiId") String apiId);

  /**
   * 根据API路径分片信息、应用系统ID和API资源ID查询所有符合条件的ResApi
   *
   * @param apiPathSegments API路径分片信息(单个)
   * @param apiPathLength   API路径分片原始长度
   * @param httpMethod      请求方式
   * @param appId           应用系统ID
   * @param apiId           API资源ID
   *
   * @return java.util.List<com.dbappsecurity.aas.module.resources.entity.ResApi>
   *
   * @author zhen.li
   * @date 2024/9/9 14:50
   */
  List<ResApi> findAllResApiByPathSegmentsAppIdApiId(@Param("apiPathSegments") String apiPathSegments,
      @Param("apiPathLength") Integer apiPathLength,
      @Param("httpMethod") String httpMethod, @Param("appId") String appId, @Param("apiId") String apiId);

  /**
   * 查询API列表并加行锁。如果此时有另一个事务正在更新，则会等待事务完成
   *
   * @param apiIdList API ID列表
   *
   * @return java.util.List<com.dbappsecurity.aas.module.resources.entity.ResApi> 查询出来的API列表并加了行锁
   *
   * @author spike.wang
   * @date 2024/3/13 21:19
   */
  @Transactional(propagation = Propagation.MANDATORY)
  List<ResApi> selectResApiForUpdate(@Param("apiIdList") Collection<String> apiIdList);

  /**
   * API部署域分布
   *
   * @param resApiQuery 查询条件对象
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.ResApiVO>
   *
   * @author stream.shen
   * @date 2022/11/23 11:27
   */
  ArrayList<ResApiChart> resApiDestDomainDistribution(@Param("query") ResApiQuery resApiQuery);

  /**
   * 将复活应用打上复活标签
   *
   * @param apiLifeCycleMarkPeriod API生命周期打标周期
   *
   * @author zhen.li
   * @date 2023/1/9 16:07
   */
  void markResApiAsRelive(@Param("apiLifeCycleMarkPeriod") Integer apiLifeCycleMarkPeriod);

  /**
   * 将活跃应用打上活跃标签
   *
   * @param apiLifeCycleMarkPeriod API生命周期打标周期
   *
   * @author zhen.li
   * @date 2022/12/20 16:05
   */
  void markResApiAsActive(@Param("apiLifeCycleMarkPeriod") Integer apiLifeCycleMarkPeriod);

  /**
   * 将疑似下线API打上疑似下线标签
   *
   * @param apiLifeCycleMarkPeriod API生命周期打标周期
   *
   * @author zhen.li
   * @date 2022/11/22 17:12
   */
  void markResApiAsOffline(@Param("apiLifeCycleMarkPeriod") Integer apiLifeCycleMarkPeriod);

  /**
   * 统计API生命周期分布
   *
   * @param query 查询条件对象
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.chart.ReportChart>
   *
   * @author zhen.li
   * @date 2022/11/23 11:31
   */
  @DS("clickhouse")
  ArrayList<ReportChart> findResApiLifeCycleDistribution(@Param("query") ResApiQuery query);

  /**
   * 统计返回类型分布
   *
   * @param query 查询条件对象
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.chart.ReportChart>
   *
   * @author zhen.li
   * @date 2022/11/23 13:35
   */
  ArrayList<ReportChart> findResApiContentTypeDistribution(@Param("query") ResApiQuery query);

  /**
   * 统计请求敏感数据特征分布
   *
   * @param query 查询条件对象
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.chart.ReportChart>
   *
   * @author zhen.li
   * @date 2022/11/23 14:07
   */
  @DS("clickhouse")
  ArrayList<ReportChart> findResApiReqSensitiveDataDistribution(@Param("query") ResApiQuery query);

  /**
   * 统计返回敏感数据特征分布
   *
   * @param query 查询条件对象
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.chart.ReportChart>
   * @throws
   * @author stream.shen
   * @date 2023/6/2 10:45
  */
  @DS("clickhouse")
  ArrayList<ReportChart> findResApiRspSensitiveDataDistribution(@Param("query") ResApiQuery query);

  /**
   * 获取API部署域下拉框集合
   *
   * @param query 查询条件对象
   *
   * @return java.util.List<java.lang.String>
   *
   * @author zhen.li
   * @date 2022/11/23 21:17
   */
  @DS("clickhouse")
  ArrayList<ResApiDestDomainSelectVO> findResApiDestDomainSelect(@Param("query") ResApiQuery query);

  /**
   * 获取API访问域下拉框集合
   *
   * @param query	查询条件对象
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.ResApiSrcDomainSelectVO>
   *
   * @author zhen.li
   * @date 2023/5/22 16:58
  */
  @DS("clickhouse")
  ArrayList<ResApiSrcDomainSelectVO> findResApiSrcDomainSelect(@Param("query") ResApiQuery query);

  /**
   * 获取API返回类型下拉框集合
   *
   * @param query 查询条件对象
   *
   * @return java.util.List<java.lang.String>
   *
   * @author zhen.li
   * @date 2022/11/23 21:17
   */
  ArrayList<ResApiContentTypeSelectVO> findResApiContentTypeSelect(@Param("query") ResApiQuery query);

  /**
   * 获取所有API的访问次数总和
   *
   * @param startLocalDateTime 开始时间
   * @param endLocalDateTime   结束时间
   *
   * @return java.lang.Long
   *
   * @author stream.shen
   * @date 2023/2/28 16:54
   */
  Long getSumVisitNum(@Param("startLocalDateTime") LocalDateTime startLocalDateTime,
      @Param("endLocalDateTime") LocalDateTime endLocalDateTime);

  /**
   * 资产风险情况分析-风险应用等级分布(API)
   *
   * @param appId 应用主键ID(英文逗号间隔)
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.CommandDistributionVO>
   *
   * @author stream.shen
   * @date 2023/3/16 15:38
   */
  @DS("clickhouse")
  List<CommandDistributionVO> resAppRiskLevelApiDistribution(@Param("appId") String appId);

  /**
   * 资产暴露面分析-应用访问域分布(API)
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.CommandDistributionVO>
   *
   * @author stream.shen
   * @date 2023/3/16 13:52
   */
  List<CommandDistributionVO> resAppSrcDomainApiDistribution(@Param("appId") String appId);

  /**
   * 资产风险情况风险-风险应用策略分布(API)
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.CommandDistributionVO>
   *
   * @author stream.shen
   * @date 2023/3/16 17:03
   */
  @DS("clickhouse")
  List<CommandDistributionVO> resAppRiskPolicyApiDistribution(@Param("appId") String appId);

  Long findResApiFilterBodyInfoCount();

  /**
   * 获取API资源过滤主体信息
   *
   * @return java.util.List<com.dbappsecurity.aas.module.system.filterRule.entity.FilterBodyInfoBO>
   *
   * @author zhen.li
   * @date 2023/3/29 16:16
   */
  List<FilterBodyInfoBO> findResApiFilterBodyInfo(@Param("query") ResourceFilterQuery query);

  /**
   * 根据API资源ID获取应用资源ID集合
   *
   * @param apiIds API资源ID
   *
   * @return java.util.List<java.lang.String>
   *
   * @author zhen.li
   * @date 2023/3/29 16:17
   */
  List<String> findResAppIdListByResApiIds(@Param("apiIds") List<String> apiIds);

  /**
   * 判断应用资源是否需要删除
   *
   * @param appId  APP资源ID
   * @param apiIds API资源ID集合
   *
   * @return java.lang.Long
   *
   * @author zhen.li
   * @date 2023/3/29 16:18
   */
  Long checkNeedDeleteResApp(@Param("appId") String appId, @Param("apiIds") List<String> apiIds);

  /**
   * 根据API自动合并阈值获取应用ID分组
   *
   * @param apiAutoMergeThreshold	API自动合并阈值
   * @return java.util.List<java.lang.String>
   *
   * @author zhen.li
   * @date 2023/7/7 13:45
  */
  List<String> findAppIdListByGroup(@Param("apiAutoMergeThreshold") Long apiAutoMergeThreshold);

  /**
   * 获取API合并模板数据集合
   *
   * @param hasApiParamConfig	API参数配置是否为空参数
   * @param appId	应用ID
   * @return java.util.List<com.dbappsecurity.aas.module.resources.entity.ResApiMergeTemplate>
   *
   * @author zhen.li
   * @date 2023/7/7 13:45
  */
  List<ResApiMergeTemplate> findResApiListWithApiParamConfigByCursor(@Param("hasApiParamConfig") Boolean hasApiParamConfig,
      @Param("appId") String appId, @Param("maxApiId") Long maxApiId, @Param("pageSize") int pageSize);

  ResApiVO findResApiInfoByApiId(@Param("apiId") String apiId);

  ArrayList<ResAccountAccessApiVO> findResAccountAccessApiRelatedInfoList(@Param("apiId") String apiId);

  void listApiStreamingByApp(@Param("appId") String appId, ResultHandler<ResApi> resultHandler);

  /**
   * 根据API ID列表获取对应的去重后的应用ID列表
   *
   * @param apiIdList API ID列表
   *
   * @return java.util.List<java.lang.Long> 这些API对应的去重后的应用ID列表
   *
   * @author spike.wang
   * @date 2024/4/15 11:30
   */
  List<Long> findAppIdByApiId(@Param("apiIdList") List<String> apiIdList);

  /**
   * API资源对应脆弱性风险等级分布
   *
   * @param resApi	API资源查询条件对象
   * @return java.util.LinkedList<com.dbappsecurity.aas.module.resources.entity.chart.ReportChart>
   * @throws
   * @author stream.shen
   * @date 2024/7/1 18:46
   */
  LinkedList<ReportChart> riskFragilityLevelDistribution(@Param("query") ResApiQuery resApi);

  /**
   * API资源对应脆弱性策略分布接口
   *
   * @param resApi	API资源查询条件对象
   * @return java.util.LinkedList<com.dbappsecurity.aas.module.resources.entity.chart.ReportChart>
   * @throws
   * @author stream.shen
   * @date 2024/7/1 18:48
   */
  @DS("clickhouse")
  LinkedList<ReportChart> riskFragilityPolicyDistribution(@Param("query") ResApiQuery resApi);

  /**
   * 查询API资源关联脆弱性风险策略信息
   *
   * @param query	API资源查询条件对象
   * @return java.util.List<com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragility>
   * @throws
   * @author stream.shen
   * @date 2024/7/2 9:59
  */
  List<RiskFragility> getResApiPolicyFragility(@Param("query") ResApiQuery query);

  /**
   * 快速获取批量处理主键范围
   *
   * @param cursorId	API主键游标
   * @param limitCount 查询范围限制
   * @return org.springframework.data.util.Pair<java.lang.Long,java.lang.Long>
   * @throws
   * @author stream.shen
   * @date 2024/7/2 16:09
  */
  Pair<Long,Long> fastGetIdRange4BatchProcessing(@Param("cursorId") Long cursorId,@Param("limitCount") Long limitCount);

  /**
   * 更新API资源关联脆弱性风险数量
   *
   * @param apiIdRange	API主键ID范围
   * @return java.lang.Long
   * @throws
   * @author stream.shen
   * @date 2024/7/3 14:05
  */
  Long updateResApiRiskFragilityCount(@Param("apiIdRange") Pair<Long,Long> apiIdRange);

  /**
   * 获取API资源关联应用分组筛选
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.RelateAppGroupVO>
   * @throws
   * @author stream.shen
   * @date 2024/8/22 17:51
   */
  @DS("clickhouse")
  ArrayList<RelateAppGroupVO> resApiRelateAppGroup(@Param("query") ResApiQuery resApi);

  /**
   * 获取ai解读业务数据标签下拉框集合
   *
   * @return java.util.ArrayList<java.lang.String>
   *
   * @author stream.shen
   * @date 2024/4/29 14:12
   */
  ArrayList<String> aiInInterpretationBusinessDataSelect(@Param("query") ResApiQuery resApi);

  /**
   * 获取ai解读业务类型下拉框集合
   *
   * @return java.util.ArrayList<java.lang.String>
   *
   * @author stream.shen
   * @date 2024/4/29 14:12
   */
  ArrayList<String> aiInterpretationBusinessTypeSelect(@Param("query") ResApiQuery resApi);

  /**
   * 根据apiHash集合查询api信息
   *
   * @param apiHashList	apiHash集合
   * @return java.util.List<com.dbappsecurity.aas.module.resources.entity.ResApi>
   *
   * @author zhen.li
   * @date 2025/10/31 14:54
   */
  List<ResApi> findResApiListByApiHash(@Param("apiHash") List<Long> apiHashList);


  /**
   * 按API与应用ID进行筛选，流式获取API Hash
   *
   * @param apiIds API资源ID集合
   * @param appIds 应用资源ID集合
   * @param resultHandler 流式处理回调，逐条处理ResApi结果
   *
   * @author spike.wang
   * @date 2025/11/26 15:58:59
   */
  void streamAllResApiHashId(@Param("apiIds") Collection<String> apiIds, @Param("appIds") Collection<String> appIds, ResultHandler<ResApi> resultHandler);

  /**
   * 按API与应用ID进行筛选，流式获取API Mask
   *
   * @param apiIds API资源ID集合
   * @param appIds 应用资源ID集合
   * @param resultHandler 流式处理回调，逐条处理ResApi结果
   *
   * @author spike.wang
   * @date 2025/11/26 15:58:59
   */
  void streamAllResApiMask(@Param("apiIds") Collection<String> apiIds, @Param("appIds") Collection<String> appIds, ResultHandler<ResApi> resultHandler);
  
}
