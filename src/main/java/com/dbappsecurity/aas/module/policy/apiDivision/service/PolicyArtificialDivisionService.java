package com.dbappsecurity.aas.module.policy.apiDivision.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.StrPool;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.policy.apiDivision.entity.PolicyArtificialDivision;
import com.dbappsecurity.aas.module.policy.apiDivision.entity.PolicyArtificialDivisionQuery;
import com.dbappsecurity.aas.module.policy.apiDivision.entity.PolicyArtificialDivisionTypeAggVO;
import com.dbappsecurity.aas.module.policy.apiDivision.entity.PolicyArtificialDivisionVO;
import com.dbappsecurity.aas.module.policy.apiDivision.mapper.PolicyArtificialDivisionMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

/**
 * 人工划分策略表 服务类
 *
 * @author zhen.li
 * @createTime 2024/01/11 10:34:00
 */
@Service
public class PolicyArtificialDivisionService extends
    ServiceImpl<PolicyArtificialDivisionMapper, PolicyArtificialDivision> {

  /**
   * 获取人工划分策略列表
   *
   * @param query 人工划分策略查询条件
   * @return com.dbappsecurity.aas.common.Pages<PolicyArtificialDivisionVO>
   * @author zhen.li
   * @date 2024/1/11 13:52
   */
  public Pages<PolicyArtificialDivisionVO> getPolicyArtificialDivisionPages(PolicyArtificialDivisionQuery query) {
    Page<PolicyArtificialDivisionVO> page = this.baseMapper.findPolicyArtificialDivisionPages(
        query.getPages().toMpPage(), query);
    return Pages.fromMpPage(page);
  }

  /**
   * 删除人工划分策略
   *
   * @param policyArtificialDivisionId 人工划分策略ID
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.policy.apiDivision.entity.PolicyArtificialDivisionVO>
   * @author zhen.li
   * @date 2024/1/11 19:46
  */
  public ArrayList<PolicyArtificialDivisionVO> deletePolicyArtificialDivision(String policyArtificialDivisionId) {
    List<String> policyArtificialDivisionIdList = CollUtil.toList(policyArtificialDivisionId.split(StrPool.COMMA));
    ArrayList<PolicyArtificialDivisionVO> policyArtificialDivisions = new ArrayList<>();
    policyArtificialDivisionIdList.forEach(id -> {
      PolicyArtificialDivision policyArtificialDivision = this.baseMapper.selectById(id);
      if (null == policyArtificialDivision) {
        throw ServiceExceptionUtil.buildException(ExceptionEnum.INTERFACE_INPUT_PARAMETER_EXCEPTION, "人工划分策略不存在，删除异常");
      }
      PolicyArtificialDivisionVO policyArtificialDivisionVO = new PolicyArtificialDivisionVO();
      BeanUtils.copyProperties(policyArtificialDivision, policyArtificialDivisionVO);
      policyArtificialDivisions.add(policyArtificialDivisionVO);
    });
    this.baseMapper.deleteByIds(policyArtificialDivisionIdList);
    return policyArtificialDivisions;
  }

  /**
   * 获取人工划分策略资源类型聚合
   *
   * @param query	人工划分策略查询条件
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.policy.apiDivision.entity.PolicyArtificialDivisionTypeAggVO>
   * @author zhen.li
   * @date 2024/1/22 10:40
  */
  public ArrayList<PolicyArtificialDivisionTypeAggVO> getPolicyArtificialDivisionTypeAgg(PolicyArtificialDivisionQuery query) {
    return this.baseMapper.findPolicyArtificialDivisionTypeAgg(query);
  }

}
