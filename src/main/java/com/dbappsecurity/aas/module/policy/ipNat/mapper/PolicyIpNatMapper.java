package com.dbappsecurity.aas.module.policy.ipNat.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dbappsecurity.aas.module.policy.ipNat.entity.PolicyIpNat;
import com.dbappsecurity.aas.module.policy.ipNat.entity.PolicyIpNatQuery;
import com.dbappsecurity.aas.module.policy.ipNat.entity.PolicyIpNatVO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 *
 * ip nat 策略配置表 Mapper 接口
 *
 *
 * @author stream.shen

 * @createTime 2023/03/29 17:33:00
 */
@Mapper
public interface PolicyIpNatMapper extends BaseMapper<PolicyIpNat> {

  /**
   * ip nat 策略配置表 分页查询
   *
   * @param page 分页对象
   * @param query 查询条件对象
   * @return
   * @throws
   * @author stream.shen

   * @date 2023/03/29 17:33:00
  */
    Page<PolicyIpNatVO> findPolicyIpNatPage(@Param("page") Page page, @Param("query") PolicyIpNatQuery query);

}
