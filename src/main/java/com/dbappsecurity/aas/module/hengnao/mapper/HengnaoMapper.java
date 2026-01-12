package com.dbappsecurity.aas.module.hengnao.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.dbappsecurity.aas.module.hengnao.entity.CockpitStatisticsInfoVO;
import com.dbappsecurity.aas.module.hengnao.entity.ReqRspResultData;
import com.dbappsecurity.aas.module.hengnao.entity.ResApiAggregateBO;
import com.dbappsecurity.aas.module.resources.entity.ResApi;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * API对接恒脑Mapper接口
 *
 * @author zhen.li
 * @ClassName HengnaoMapper.java
 * @createTime 2024/4/8 15:44:00
 */
@Mapper
public interface HengnaoMapper {

  /**
   * 根据API信息查询最新一条审计日志
   *
   * @param apiId 查询条件对象
   *
   * @return com.dbappsecurity.aas.module.hengnao.entity.ReqRspResultData
   *
   * @author zhen.li
   * @date 2024/4/1 19:38
   */
  @DS("clickhouse")
  List<ReqRspResultData> findLatestAuditLogByApi(@Param("apiId") String apiId, @Param("auditId") String auditId, @Param("withDataTag") Boolean withDataTag);

  /**
   * 根据创建时间查询API资源ID集合
   *
   * @param startTime      开始时间
   * @param endTime        结束时间
   * @param withDataTag    是否包含数据标签
   *
   * @return java.util.List<java.lang.String>
   *
   * @author zhen.li
   * @date 2024/4/8 15:47
   */
  List<String> findResApiIdByCreateTime(@Param("startTime") LocalDateTime startTime,
      @Param("endTime") LocalDateTime endTime,
      @Param("withDataTag") Boolean withDataTag,
      @Param("maxId") Long maxId,
      @Param("pageSize") Integer pageSize);

  /**
   * 根据创建时间查询最新一条风险脆弱性日志
   *
   * @param startTime 开始时间
   * @param endTime   结束时间
   */
  @DS("clickhouse")
  List<ReqRspResultData> findLatestRiskFragilityLog(@Param("startTime") LocalDateTime startTime,
      @Param("endTime") LocalDateTime endTime,
      @Param("offset") Integer offset,
      @Param("pageSize") Integer pageSize);

  /**
   * 根据创建时间查询脆弱性风险数量
   *
   * @param startTime	开始时间
   * @param endTime	结束时间
   * @return java.lang.Long
   * @author zhen.li
   * @date 2024/5/13 19:47
  */
  Long findLatestRiskFragilityLogCount(@Param("startTime") LocalDateTime startTime,
      @Param("endTime") LocalDateTime endTime);

  /**
   * 统计API数量、敏感API数量、风险行为数量分别对应的AI已分析和待人工纠偏的数值
   *
   * @return com.dbappsecurity.aas.module.hengnao.entity.CockpitStatisticsInfoVO
   *
   * @author stream.shen
   * @date 2024/4/18 15:23
   */
  CockpitStatisticsInfoVO generateCockpitStatisticsInfo();

  /**
   * 根据创建时间查询应用ID集合
   *
   * @param startTime 开始时间
   * @param endTime   结束时间
   *
   * @return java.util.List<java.lang.String>
   *
   * @author zhen.li
   * @date 2024/4/11 14:14
   */
  List<String> findResAppListByCreateTime(@Param("startTime") LocalDateTime startTime,
      @Param("endTime") LocalDateTime endTime);

  /**
   * 根据应用ID和创建时间查询API资源ID集合
   *
   * @param startTime 开始时间
   * @param endTime   结束时间
   * @param appId     应用资源ID
   *
   * @return java.util.List<java.lang.String>
   *
   * @author zhen.li
   * @date 2024/4/11 15:06
   */
  List<String> findResApiIdByAppIdAndCreateTime(@Param("startTime") LocalDateTime startTime,
      @Param("endTime") LocalDateTime endTime, @Param("appId") String appId);

  /**
   * 查询API资源集合
   *
   * @param maxId     最大的API资源ID
   * @param appId     应用ID
   * @param pageSize  分页数量
   * @param apiPathLength API路径长度
   * @param apiMethod API请求方式
   *
   * @return java.util.List<com.dbappsecurity.aas.module.resources.entity.ResApi>
   *
   * @author zhen.li
   * @date 2024/4/11 15:50
   */
  List<ResApi> findResApiList(@Param("maxId") Long maxId, @Param("appId") String appId,
      @Param("pageSize") Integer pageSize,
      @Param("apiPathLength") Integer apiPathLength,
      @Param("apiMethod") String apiMethod);

  List<ResApiAggregateBO> findResApiPathLengthByAppId(@Param("appId") String appId);

  List<ResApiAggregateBO> findResApiMethodByAppIdAndApiPathLength(@Param("appId") String appId,
      @Param("apiPathLength") Integer apiPathLength);

}
