package com.dbappsecurity.aas.module.resources.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.enums.SqlMethod;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dbappsecurity.aas.module.report.query.entity.CommandDistributionVO;
import com.dbappsecurity.aas.module.report.query.entity.ReportQueryDTO;
import com.dbappsecurity.aas.module.report.query.entity.ReportResAppApiRiskPolicyVO;
import com.dbappsecurity.aas.module.report.query.entity.ResAppApiRiskPolicyQuery;
import com.dbappsecurity.aas.module.report.query.entity.ResAppRiskAppQuery;
import com.dbappsecurity.aas.module.report.query.entity.ResAppRiskAppVO;
import com.dbappsecurity.aas.module.report.query.entity.ResAppRiskTop10VO;
import com.dbappsecurity.aas.module.resources.entity.ResApp;
import com.dbappsecurity.aas.module.resources.entity.ResAppIpInfo;
import com.dbappsecurity.aas.module.resources.entity.ResAppIpPortRelation;
import com.dbappsecurity.aas.module.resources.entity.ResAppQuery;
import com.dbappsecurity.aas.module.resources.entity.ResAppSelectVO;
import com.dbappsecurity.aas.module.resources.entity.ResAppVO;
import com.dbappsecurity.aas.module.resources.entity.chart.ResAppChart;
import com.dbappsecurity.aas.module.system.config.annotation.SystemConfigField;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.session.ResultHandler;

/**
 * 应用资源 Mapper 接口
 *
 * @author stream.shen
 * @createTime 2022/06/21 15:22:00
 */
@Mapper
public interface ResAppMapper extends BaseMapper<ResApp> {

  /**
   * updateActiveTimeById()方法的mapperStatementId
   *
   * @see com.baomidou.mybatisplus.extension.toolkit.SqlHelper#getSqlStatement(Class, SqlMethod)
   */
  String UPDATE_ACTIVE_TIME_BY_ID_METHOD_NAME = ResAppMapper.class.getName() + ".updateActiveTimeById";


  /**
   * 应用资源 分页查询
   *
   * @param page  分页对象
   * @param query 查询条件对象
   *
   * @author stream.shen
   * @date 2022/06/21 15:22:00
   */
  Page<ResAppVO> findResAppPage(@Param("page") Page page, @Param("query") ResAppQuery query);

  /**
   * 应用资源 分页查询
   *
   * @param page  分页对象
   * @param query 查询条件对象
   * @return com.baomidou.mybatisplus.extension.plugins.pagination.Page<com.dbappsecurity.aas.module.resources.entity.ResAppVO>
   * @throws
   * @author stream.shen
   * @date 2023/5/8 10:10
  */
  Page<ResAppVO> findResAppSimplePage(@Param("page") Page page, @Param("query") ResAppQuery query);

  /**
   * 根据查询条件查询应用资源IP信息
   *
   * @param query	查询条件对象
   * @return java.util.List<com.dbappsecurity.aas.module.resources.entity.ResAppInfo>
   *
   * @author zhen.li
   * @date 2024/7/18 10:18
  */
  List<ResAppIpInfo> findResAppIpInfo(@Param("query") ResAppQuery query);

  /**
   * 通过应用ID更新应用最后活跃时间
   *
   * @param appId      应用ID
   * @param activeTime 应用最后活跃时间
   *
   * @author spike.wang
   * @date 2022/6/29 22:22
   */
  void updateActiveTimeById(@Param("appId") String appId, @Param("activeTime") LocalDateTime activeTime);

  /**
   * 将活跃应用打上活跃标签
   *
   * @param appLifeCycleMarkPeriod 应用生命周期打标周期
   * @author zhen.li
   * @date 2022/11/22 17:01
   */
  void markResAppAsActive(@Param("appLifeCycleMarkPeriod") Integer appLifeCycleMarkPeriod);

  /**
   * 将疑似下线应用打上疑似下线标签
   *
   * @param appLifeCycleMarkPeriod 应用生命周期打标周期
   * @author zhen.li
   * @date 2022/11/22 17:01
  */
  void markResAppAsOffline(@Param("appLifeCycleMarkPeriod") Integer appLifeCycleMarkPeriod);

  /**
   * 将复活应用打上复活标签
   *
   * @param appLifeCycleMarkPeriod 应用生命周期打标周期
   * @author zhen.li
   * @date 2023/1/9 10:57
  */
  void markResAppAsRelive(@Param("appLifeCycleMarkPeriod") Integer appLifeCycleMarkPeriod);

  /**
   * 获取应用资源中部署域的所有数据去重集合
   *
   * @param query
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.ResAppSelectVO>
   * @throws
   * @author stream.shen
   * @date 2022/11/24 12:44
  */
  ArrayList<ResAppSelectVO> getResAppQueryConditionDestDomainSelect(@Param("query")ResAppQuery query);

  /**
   * 获取应用资源中访问域的所有数据去重集合
   *
   * @param query	查询条件对象
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.ResAppSelectVO>
   *
   * @author zhen.li
   * @date 2023/5/22 14:45
  */
  ArrayList<ResAppSelectVO> getResAppQueryConditionSrcDomainSelect(@Param("query")ResAppQuery query);

  /**
   * 应用生命周期分布
   *
   * @param resAppQuery
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.chart.ResAppChart>
   * @throws
   * @author stream.shen
   * @date 2022/11/24 9:44
  */
  @DS("clickhouse")
  ArrayList<ResAppChart> resAppLifeCycleDistribution(@Param("query") ResAppQuery resAppQuery);

  /**
   * 应用协议分布
   *
   * @param resAppQuery	查询条件对象
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.chart.ResAppChart>
   *
   * @author zhen.li
   * @date 2024/10/22 13:40
  */
  @DS("clickhouse")
  ArrayList<ResAppChart> resAppProtoAppDistribution(@Param("query") ResAppQuery resAppQuery);

  /**
   * 应用状态分布
   *
   * @param resAppQuery
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.chart.ResAppChart>
   * @throws
   * @author stream.shen
   * @date 2022/11/24 9:44
  */
  @DS("clickhouse")
  ArrayList<ResAppChart> resAppStatusDistribution(@Param("query") ResAppQuery resAppQuery);

  /**
   * 应用部署域分布
   *
   * @param resAppQuery
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.chart.ResAppChart>
   * @throws
   * @author stream.shen
   * @date 2022/11/24 9:45
  */
  @DS("clickhouse")
  ArrayList<ResAppChart> resAppDestDomainDistribution(@Param("query") ResAppQuery resAppQuery);

  /**
   * 应用访问域分布
   *
   * @param resAppQuery	查询条件对象
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.chart.ResAppChart>
   *
   * @author zhen.li
   * @date 2023/5/22 11:29
  */
  @DS("clickhouse")
  ArrayList<ResAppChart> resAppSrcDomainDistribution(@Param("query") ResAppQuery resAppQuery);

  /**
   * 资产暴露面分析-应用访问与分布(APP)
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.CommandDistributionVO>
   *
   * @author stream.shen
   * @date 2023/3/16 13:55
   */
  @DS("clickhouse")
  List<CommandDistributionVO> resAppDestDomainAppDistribution(@Param("query") ReportQueryDTO reportQueryDTO);

  /**
   * 资产风险情况分析-风险应用等级分布(APP)
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.CommandDistributionVO>
   * @author stream.shen
   * @date 2023/3/16 15:34
  */
  @DS("clickhouse")
  List<CommandDistributionVO> resAppRiskLevelAppDistribution(@Param("query") ReportQueryDTO reportQueryDTO);

  /**
   * 资产基本情况分析-应用生命周期分布
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.CommandDistributionVO>
   *
   * @author stream.shen
   * @date 2023/3/16 13:53
   */
  @DS("clickhouse")
  List<CommandDistributionVO> resAppLifeCycleNewDistribution(@Param("query") ReportQueryDTO reportQueryDTO);

  /**
   * 资产基本情况分析-应用状态分布
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.CommandDistributionVO>
   *
   * @author stream.shen
   * @date 2023/3/16 13:53
   */
  @DS("clickhouse")
  List<CommandDistributionVO> resAppStatusNewDistribution(@Param("query") ReportQueryDTO reportQueryDTO);

  /**
   * 资产风险情况分析-风险应用策略分布(APP)
   *
   * @param
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.CommandDistributionVO>
   * @throws
   * @author stream.shen
   * @date 2023/3/16 16:09
  */
  @DS("clickhouse")
  List<CommandDistributionVO> resAppRiskPolicyAppDistribution(@Param("query") ReportQueryDTO reportQueryDTO);

  /**
   * 资产风险情况风险-脆弱性应用TOP10(APP)
   *
   * @return java.util.List<com.dbappsecurity.aas.module.report.query.entity.ResAppRiskTop10VO>
   * @author stream.shen
   * @date 2023/3/16 17:24
  */
  @DS("clickhouse")
  List<ResAppRiskTop10VO> resAppRiskTop10(@Param("query") ReportQueryDTO reportQueryDTO);


  /**
   * 资产风险情况分析-脆弱性清单(API) 分页查询 - DescribeReportResAppApiRiskPolicyList
   *
   * @return com.baomidou.mybatisplus.extension.plugins.pagination.Page<com.dbappsecurity.aas.module.report.query.entity.ReportResAppApiRiskPolicyVO>
   * @author stream.shen
   * @date 2023/3/17 14:52
  */
  @DS("clickhouse")
  Page<ReportResAppApiRiskPolicyVO> resAppApiRiskPolicyList(@Param("page") Page page, @Param("query")ResAppApiRiskPolicyQuery query);

  /**
   * 资产基本情况分析-应用清单风险API列表查询(以风险API数量排序) - DescribeReportResAppRiskAppList
   *
   * @return com.baomidou.mybatisplus.extension.plugins.pagination.Page<com.dbappsecurity.aas.module.report.query.entity.ResAppRiskAppVO>
   * @author stream.shen
   * @date 2023/3/17 14:52
  */
  @DS("clickhouse")
  Page<ResAppRiskAppVO> resAppRiskAppList(@Param("page") Page page, @Param("query")ResAppRiskAppQuery query);

  List<String> findResAppIdList();

  /**
   * 查询app名称
   * @param   ipPort ipPort
   * @return ResApp
   */
  ResApp findNameByIpPort(@Param("ipPort")String ipPort);

  /**
   * 查询最近更新过的应用ID列表
   *
   * @param minUpdateTime 最近更新的截止时间
   *
   * @return java.util.List<java.lang.String> 最近更新过的应用ID列表
   *
   * @author spike.wang
   * @date 2024/3/13 21:20
   */
  List<String> findRecentUpdateResAppIdList(@Param("minUpdateTime") LocalDateTime minUpdateTime);

  /**
   * 根据IP端口查询应用
   *
   * @param appIp   应用IP
   * @param appPort 应用端口
   *
   * @return com.dbappsecurity.aas.module.resources.entity.ResApp 查询出来的应用，如果不存在则为空
   *
   * @author spike.wang
   * @date 2024/3/14 20:00
   */
  ResApp getByIpPort(@Param("appIp") String appIp, @Param("appPort") Integer appPort);

  /**
   * 流式查询应用的IP端口信息，根据更新时间倒序查询最近的几条
   *
   * @param count         要查询多少条
   * @param resultHandler 流式处理结果集处理器
   *
   * @author spike.wang
   * @date 2024/3/15 14:07
   */
  void listAppIpPortStreamingByCount(@Param("count") int count, ResultHandler<ResAppIpPortRelation> resultHandler);

  /**
   * 查询最上层父级应用主键ID集合
   *
   * @param appIds	应用主键ID集合
   * @return java.util.List<java.lang.String> 最上层父级应用主键ID集合
   * @throws
   * @author stream.shen
   * @date 2025/7/11 10:06
  */
  List<String> selectRootAppIds(@Param("appIds") List<String> appIds);

  /**
   * 从CK数据库查询Pg中的APP资源
   *
   * @param appIds	应用资源主键ID集合
   * @return java.util.List<com.dbappsecurity.aas.module.resources.entity.ResApp>
   * @throws
   * @author stream.shen
   * @date 2025/8/12 17:27
   */
  @DS("clickhouse")
  List<ResApp> selectByIdsFromCK(@Param("appIds") List<String> appIds);

  List<Long> selectAppIdListByAppNameViewForUpdate(@Param("appName") String appName);

  int batchUpdateAppName(@Param("originalAppName") String originalAppName, @Param("newAppName") String newAppName);

  /**
   * 查询生效的大模型审计配置信息，用于返回给后端
   *
   * @param appDefinitionSteps String 应用定义修改次数
   * @return java.util.List<com.dbappsecurity.aas.module.resources.entity.ResApp>
   * @throws
   * @author stream.shen
   * @date 2025/11/12 16:56
  */
  List<ResApp> selectLlmConfig(@Param("appDefinitionSteps") String appDefinitionSteps);

}
