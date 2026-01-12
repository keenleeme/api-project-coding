package com.dbappsecurity.aas.module.risk.fragility.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dbappsecurity.aas.module.risk.fragility.entity.PolicyFragility;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dbappsecurity.aas.module.risk.fragility.entity.PolicyFragilityQuery;
import com.dbappsecurity.aas.module.risk.fragility.entity.PolicyFragilityVO;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 脆弱性策略配置 Mapper 接口
 *
 * @author zhen.li
 * @createTime 2022/12/08 14:07:00
 */
@Mapper
public interface PolicyFragilityMapper extends BaseMapper<PolicyFragility> {

  /**
   * 获取脆弱性风险策略列表
   *
   * @param page  分页数据
   * @param query 脆弱性风险策略查询条件
   * @return com.baomidou.mybatisplus.extension.plugins.pagination.Page<com.dbappsecurity.aas.module.risk.fragility.entity.PolicyFragilityVO>
   * @author zhen.li
   * @date 2022/12/14 10:35
   */
  Page<PolicyFragilityVO> findPolicyFragility(@Param("page") Page page, @Param("query") PolicyFragilityQuery query);

  /**
   * 查询配置了例外规则的脆弱性风险策略
   *
   * @return java.util.List<com.dbappsecurity.aas.module.risk.fragility.entity.PolicyFragilityVO>
   * @author zhen.li
   * @date 2023/4/6 9:20
  */
  List<PolicyFragilityVO> findPolicyFragilityWithIgnoreRule();

}
