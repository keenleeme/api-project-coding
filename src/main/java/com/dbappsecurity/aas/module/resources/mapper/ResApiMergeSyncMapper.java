package com.dbappsecurity.aas.module.resources.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * API合并操作同步数据mapper层
 *
 * @author stream.shen
 * @ClassName ResApiMergeSyncMapper.java
 * @createTime 2025/11/28 16:23:00
 */
@Mapper
@DS("clickhouse")
public interface ResApiMergeSyncMapper {

  /**
   * 根据API主键ID删除API资产
   *
   * @param apiIds	API主键ID集合
   * @return int 删除API数量
   * @author stream.shen
   * @date 2025/11/28 17:21
  */
  int deleteResApi(@Param("apiIds")List<String> apiIds);

  /**
   * 根据API主键ID同步PG中的API写入CK中
   *
   * @param apiIds	API主键ID集合
   * @return int 新增应用数量
   * @author stream.shen
   * @date 2025/11/28 17:23
  */
  int insertResApiFromPg(@Param("apiIds")List<String> apiIds);

  /**
   * 根据API主键ID集合删除API
   *
   * @param apiIds	API主键ID集合
   * @Param riskFragilityIds 脆弱性风险主键ID集合
   * @return int 删除数量
   * @throws
   * @author stream.shen
   * @date 2025/12/1 11:39
  */
  int deleteRiskFragility(@Param("apiIds")List<String> apiIds,@Param("riskFragilityIds") List<String> riskFragilityIds);

  /**
   * 根据API主键ID同步PG中的API写入CK中
   *
   * @param apiIds	API主键ID集合
   * @Param riskFragilityIds 脆弱性风险主键ID集合
   * @return int 新增数量
   * @throws
   * @author stream.shen
   * @date 2025/12/1 11:41
  */
  int insertRiskFragility(@Param("apiIds")List<String> apiIds,@Param("riskFragilityIds") List<String> riskFragilityIds);

  /**
   * 根据API主键ID集合删除行为风险同API关联关系
   *
   * @param apiIds	API主键ID集合
   * @return int 删除数量
   * @throws
   * @author stream.shen
   * @date 2025/12/1 13:53
  */
  int deleteRiskBehaviorResApiRelation(@Param("apiIds")List<String> apiIds);

  /**
   * 根据API主键ID同步PG中行为风险同API关联关系的写入CK中
   *
   * @param apiIds	API主键ID集合
   * @return int 新增数量
   * @throws
   * @author stream.shen
   * @date 2025/12/1 13:55
  */
  int insertRiskBehaviorResApiRelation(@Param("apiIds")List<String> apiIds);

  /**
   * 根据API主键ID集合删除行为风险
   *
   * @param apiIds	API主键ID集合
   * @param riskBehaviorIds 行为风险主键ID集合
   * @return int 删除数量
   * @throws
   * @author stream.shen
   * @date 2025/12/1 17:27
  */
  int deleteRiskBehavior(@Param("apiIds")List<String> apiIds, @Param("riskBehaviorIds") List<String> riskBehaviorIds);

  /**
   * 根据API主键ID同步PG中行为风险写入CK中
   *
   * @param apiIds	API主键ID集合
   * @param riskBehaviorIds 行为风险主键ID集合
   * @return int 新增数量
   * @throws
   * @author stream.shen
   * @date 2025/12/1 17:27
  */
  int insertRiskBehavior(@Param("apiIds")List<String> apiIds, @Param("riskBehaviorIds") List<String> riskBehaviorIds);
}
