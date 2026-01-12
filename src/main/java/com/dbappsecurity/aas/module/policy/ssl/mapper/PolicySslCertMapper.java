package com.dbappsecurity.aas.module.policy.ssl.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dbappsecurity.aas.module.policy.ssl.entity.PolicySslCert;
import com.dbappsecurity.aas.module.policy.ssl.entity.PolicySslCertQuery;
import com.dbappsecurity.aas.module.policy.ssl.entity.PolicySslCertVO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 *
 * ssl证书策略配置表 Mapper 接口
 *
 *
 * @author stream.shen

 * @createTime 2023/03/30 17:37:00
 */
@Mapper
public interface PolicySslCertMapper extends BaseMapper<PolicySslCert> {

  /**
   * ssl证书策略配置表 分页查询
   *
   * @param page 分页对象
   * @param query 查询条件对象
   * @return
   * @throws
   * @author stream.shen
   * @date 2023/03/30 17:37:00
  */
    Page<PolicySslCertVO> findPolicySslCertPage(@Param("page") Page page, @Param("query") PolicySslCertQuery query);

}
