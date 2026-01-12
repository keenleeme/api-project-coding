package com.dbappsecurity.aas.module.policy.apiDivision.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dbappsecurity.aas.module.policy.apiDivision.entity.PolicyArtificialDivision;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dbappsecurity.aas.module.policy.apiDivision.entity.PolicyArtificialDivisionQuery;
import com.dbappsecurity.aas.module.policy.apiDivision.entity.PolicyArtificialDivisionTypeAggVO;
import com.dbappsecurity.aas.module.policy.apiDivision.entity.PolicyArtificialDivisionVO;
import java.util.ArrayList;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 人工划分策略表 Mapper 接口
 *
 * @author zhen.li
 * @createTime 2024/01/11 10:34:00
 */
@Mapper
public interface PolicyArtificialDivisionMapper extends BaseMapper<PolicyArtificialDivision> {

  /**
   * 获取人工划分策略列表
   *
   * @param query 人工划分策略查询条件
   * @return com.baomidou.mybatisplus.extension.plugins.pagination.Page<PolicyArtificialDivisionVO>
   * @author zhen.li
   * @date 2024/1/11 11:40
   */
  Page<PolicyArtificialDivisionVO> findPolicyArtificialDivisionPages(
      @Param("page") Page<PolicyArtificialDivisionVO> page, @Param("query") PolicyArtificialDivisionQuery query);

  /**
   * 获取人工划分策略资源类型聚合
   *
   * @param query	人工划分策略查询条件
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.policy.apiDivision.entity.PolicyArtificialDivisionTypeAggVO>
   * @author zhen.li
   * @date 2024/1/22 11:27
  */
  ArrayList<PolicyArtificialDivisionTypeAggVO> findPolicyArtificialDivisionTypeAgg(@Param("query") PolicyArtificialDivisionQuery query);

}
