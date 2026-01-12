package com.dbappsecurity.aas.module.resources.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import java.util.Collection;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 应用合并操作同步数据mapper层
 *
 * @author stream.shen
 * @ClassName ResAppMergeSyncMapper.java
 * @createTime 2025/11/28 16:23:00
 */
@Mapper
@DS("clickhouse")
public interface ResAppMergeSyncMapper {

  /**
   * 根据应用主键ID删除API资产
   *
   * @param appIds	应用主键ID集合
   * @return int 删除API数量
   * @author stream.shen
   * @date 2025/11/28 17:21
  */
  int deleteResApi(@Param("appIds")List<String> appIds);

  /**
   * 根据应用主键ID同步PG中的API写入CK中
   *
   * @param appIds	应用主键ID集合
   * @return int 新增应用数量
   * @author stream.shen
   * @date 2025/11/28 17:23
  */
  int insertResApiFromPg(@Param("appIds")List<String> appIds);

  /**
   * 根据主键ID删除应用
   *
   * @param appIds	应用主键ID集合
   * @return int 删除应用数量
   * @author stream.shen
   * @date 2025/11/28 16:25
  */
  int deleteResApp(@Param("appIds")List<String> appIds);

  /**
   * 根据主键ID同步PG中的应用写入CK中
   *
   * @param appIds	应用主键ID集合
   * @return int 新增应用数量
   * @author stream.shen
   * @date 2025/11/28 16:26
  */
  int insertResAppFromPg(@Param("appIds")List<String> appIds);

  /**
   * 根据主键ID删除行为风险同应用关联关系
   *
   * @param appIds	应用主键ID集合
   * @return int 删除数量
   * @throws
   * @author stream.shen
   * @date 2025/12/1 9:55
  */
  int deleteRiskBehaviorIpPortRelation(@Param("appIds")List<String> appIds);

  /**
   * 根据主键ID同步PG中的行为风险同应用关联关系写入CK中
   *
   * @param appIds	应用主键ID集合
   * @return int 新增数量
   * @throws
   * @author stream.shen
   * @date 2025/12/1 9:56
  */
  int insertRiskBehaviorIpPortRelation(@Param("appIds")List<String> appIds);

  /**
   * 根据主键ID删除应用同文件关联关系
   *
   * @param appIds	应用主键集合
   * @return int 删除数量
   * @throws
   * @author stream.shen
   * @date 2025/12/1 11:01
  */
  int deleteResAppFileRelate(@Param("appIds")List<String> appIds);

  /**
   * 根据主键ID同步PG中的文件同应用关联关系写入CK中
   *
   * @param appIds	应用主键集合
   * @return int 新增数量
   * @throws
   * @author stream.shen
   * @date 2025/12/1 11:02
  */
  int insertResAppFileRelate(@Param("appIds")List<String> appIds);

  /**
   * 根据主键ID删除账号
   *
   * @param appIds	应用主键ID集合
   * @return int 删除数量
   * @throws
   * @author stream.shen
   * @date 2025/12/1 11:08
  */
  int deleteResAccount(@Param("appIds")List<String> appIds);

  /**
   * 根据主键ID同步PG中的账号写入CK中
   *
   * @param appIds	应用主键ID集合
   * @return int 新增数量
   * @throws
   * @author stream.shen
   * @date 2025/12/1 11:10
  */
  int insertResAccount(@Param("appIds")List<String> appIds);

  /**
   * 根据主键ID删除脆弱性风险
   *
   * @param appIds	应用主键ID集合
   * @return int 删除数量
   * @throws
   * @author stream.shen
   * @date 2025/12/1 16:19
  */
  int deleteRiskFragility(@Param("appIds")List<String> appIds);

  /**
   * 根据主键ID同步PG中的脆弱性风险写入CK中
   *
   * @param appIds	应用主键ID集合
   * @return int 新增数量
   * @throws
   * @author stream.shen
   * @date 2025/12/1 16:20
  */
  int insertRiskFragility(@Param("appIds")List<String> appIds);

  /**
   * 根据主键ID同步PG中的行为风险写入CK中
   *
   * @param appIds	应用主键ID集合
   * @return int 新增数量
   * @throws
   * @author stream.shen
   * @date 2025/12/1 16:32
  */
  int insertRiskBehavior(@Param("appIds")List<String> appIds);

  /**
   * 根据主键ID删除行为风险
   *
   * @param appIds	应用主键ID集合
   * @return int 删除数量
   * @throws
   * @author stream.shen
   * @date 2025/12/1 16:35
  */
  int deleteRiskBehavior(@Param("appIds")List<String> appIds);

  /**
   * 根据主键ID删除行为风险API关联关系
   *
   * @param appIds	应用主键ID集合
   * @return int 删除数量
   * @throws
   * @author stream.shen
   * @date 2025/12/1 16:48
  */
  int deleteRiskBehaviorApiRelation(@Param("appIds")List<String> appIds);

  /**
   * 根据主键ID同步PG中的行为风险API关联关系写入CK中
   *
   * @param appIds	应用主键ID集合
   * @return int 新增数量
   * @throws
   * @author stream.shen
   * @date 2025/12/1 16:47
  */
  int insertRiskBehaviorApiRelation(@Param("appIds")List<String> appIds);

  /**
   * 根据主键ID删除脆弱性风险分布统计数据
   *
   * @param appIds	应用主键ID集合
   * @param apiIds	API主键ID集合
   * @Param riskFragilityIds 脆弱性风险主键ID集合
   * @return int
   * @throws
   * @author stream.shen
   * @date 2025/12/2 13:18
  */
  int deleteReportRiskFragilityDistribution(@Param("appIds")List<String> appIds,@Param("apiIds")List<String> apiIds, @Param("riskFragilityIds") List<String> riskFragilityIds);

  /**
   * 根据主键ID统计PG中数据写入到CK中
   *
   * @param appIds 应用主键ID集合
   * @param apiIds API主键ID集合
   * @Param riskFragilityIds 脆弱性风险主键ID集合
   * @return int
   * @throws
   * @author stream.shen
   * @date 2025/12/2 13:23
  */
  int insertReportRiskFragilityDistribution(@Param("appIds")List<String> appIds,@Param("apiIds")List<String> apiIds, @Param("riskFragilityIds") List<String> riskFragilityIds);

  int deleteRportRiskApiBehaviorRiskIncreasingConfirmedTrend(@Param("appIds")List<String> appIds);

  int insertRportRiskApiBehaviorRiskIncreasingConfirmedTrend(@Param("appIds")List<String> appIds);

  int deleteRiskApiFragilityRiskIncreasingRepairedTrend(@Param("appIds")List<String> appIds);

  int insertRiskApiFragilityRiskIncreasingRepairedTrend(@Param("appIds")List<String> appIds);

  int deleteReportRiskBehavior(@Param("appIds")List<String> appIds);

  int insertReportRiskBehavior(@Param("appIds")List<String> appIds);

  int deleteReportRiskBehaviorDistribution(@Param("appIds")List<String> appIds,@Param("apiIds")List<String> apiIds, @Param("riskBehaviorIds") List<String> riskBehaviorIds);

  int insertReportRiskBehaviorDistribution(@Param("appIds")List<String> appIds,@Param("apiIds")List<String> apiIds, @Param("riskBehaviorIds") List<String> riskBehaviorIds);

  int deleteReportRiskFragility(@Param("appIds")List<String> appIds,@Param("apiIds")List<String> apiIds);

  int insertReportRiskFragility(@Param("appIds")List<String> appIds,@Param("apiIds")List<String> apiIds);

}
