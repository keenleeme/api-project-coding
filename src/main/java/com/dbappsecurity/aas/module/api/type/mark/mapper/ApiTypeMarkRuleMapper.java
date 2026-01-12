package com.dbappsecurity.aas.module.api.type.mark.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dbappsecurity.aas.module.api.type.mark.entity.ApiTypeMarkRule;

import java.util.List;
import java.util.Set;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 *
 * API类型打标规则 Mapper 接口
 *
 *
 * @author stream.shen
 * @createTime 2024/01/11 10:47:00
 */
@Mapper
public interface ApiTypeMarkRuleMapper extends BaseMapper<ApiTypeMarkRule> {

  /**
   * 清理历史API类型打标数据标识
   *
   * @param apiId API主键ID
   * @param apiTypeMarkNameStrs 待清除的打标数据名称集合
   * @return int
   * @throws
   * @author stream.shen
   * @date 2024/1/11 19:52
  */
  int clearHistoryApiTypeMark(@Param("apiId") Long apiId, @Param("apiTypeMarkNameStrs") Set<String> apiTypeMarkNameStrs);

  /**
   * 清理历史API类型打标数据标识
   *
   * @param urlId	URL主键ID
    * @param apiTypeMarkNameStrs	待清除的打标数据名称集合
   * @return int
   * @throws
   * @author stream.shen
   * @date 2024/3/25 16:54
  */
  int clearHistoryUrlTypeMark(@Param("urlId") Long urlId, @Param("urlTypeMarkNameStrs") Set<String> apiTypeMarkNameStrs);

  /**
   * 查询AP类型打标规则同脆弱性风险策略的关联关系
   *
   * @param ids 需要删除的API类型打标规则主键ID集合
   * @return java.util.List<java.lang.String> 存在的关联关系描述集合
   * @throws
   * @author stream.shen
   * @date 2024/1/25 20:00
  */
  List<String> checkDependenciesBetweenApiTypeMarkRuleAndFragilityPolicy(@Param("ids") List<String> ids);

  /**
   * 查询AP类型打标规则同行为风险策略的关联关系
   *
   * @param ids 需要删除的API类型打标规则主键ID集合
   * @return java.util.List<java.lang.String> 存在的关联关系描述集合
   * @throws
   * @author stream.shen
   * @date 2024/1/25 20:00
  */
  List<String> checkDependenciesBetweenApiTypeMarkRuleAndBehaviorPolicy(@Param("ids") List<String> ids);

  /**
   * 查询脆弱性风险策略中关联的API类型打标规则主键ID
   *
   * @return java.util.List<java.lang.String> API类规则住主键ID集合
   * @throws
   * @author stream.shen
   * @date 2024/1/29 12:30
  */
  List<String> getDependApiTypeMarkRuleIdsInFragilityPolicy();

  /**
   * 查询行为风险策略中关联的API类型打标规则主键ID
   *
   * @return java.util.List<java.lang.String> API类规则住主键ID集合
   * @throws
   * @author stream.shen
   * @date 2024/1/29 12:30
  */
  List<String> getDependApiTypeMarkRuleIdsInBehaviorPolicy();
}
