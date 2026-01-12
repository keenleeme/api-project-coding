package com.dbappsecurity.aas.module.policy.apiDivision.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dbappsecurity.aas.module.policy.apiDivision.entity.PolicyApiDivision;
import com.dbappsecurity.aas.module.policy.apiDivision.entity.PolicyApiDivisionQuery;
import com.dbappsecurity.aas.module.policy.apiDivision.entity.PolicyApiDivisionVO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 *
 * API划分策略表 Mapper 接口
 *
 *
 * @author stream.shen

 * @createTime 2022/12/20 14:18:00
 */
@Mapper
public interface PolicyApiDivisionMapper extends BaseMapper<PolicyApiDivision> {

  /**
   * API划分策略表 分页查询
   *
   * @param page 分页对象
   * @param query 查询条件对象
   * @return
   * @throws
   * @author stream.shen

   * @date 2022/12/20 14:18:00
  */
    Page<PolicyApiDivisionVO> findPolicyApiDivisionPage(@Param("page") Page page, @Param("query") PolicyApiDivisionQuery query);

}
