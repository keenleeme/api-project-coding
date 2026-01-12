package com.dbappsecurity.aas.module.policy.apiDivision.service;


import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.enums.SourceEnum;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.policy.apiDivision.entity.PolicyApiDivision;
import com.dbappsecurity.aas.module.policy.apiDivision.entity.PolicyApiDivisionBO;
import com.dbappsecurity.aas.module.policy.apiDivision.entity.PolicyApiDivisionQuery;
import com.dbappsecurity.aas.module.policy.apiDivision.entity.PolicyApiDivisionVO;
import com.dbappsecurity.aas.module.policy.apiDivision.mapper.PolicyApiDivisionMapper;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


/**
 * API划分策略表 服务类
 *
 * @author stream.shen
 * @createTime 2022/12/20 14:18:00
 */
@Service
public class PolicyApiDivisionService extends ServiceImpl<PolicyApiDivisionMapper, PolicyApiDivision> {

  /**
   * 新增API划分策略表
   *
   * @param policyApiDivision 新增API划分策略表实体对象
   *
   * @return com.dbappsecurity.aas.module.policy.apiDivision.entity.PolicyApiDivision
   *
   * @author stream.shen
   * @date 2022/12/20 14:18:00
   */
  public PolicyApiDivisionBO addPolicyApiDivision(PolicyApiDivisionBO policyApiDivision) {
    this.baseMapper.insert(policyApiDivision);
    return policyApiDivision;
  }

  /**
   * 修改API划分策略表
   *
   * @param policyApiDivision 修改API划分策略表实体对象
   *
   * @return com.dbappsecurity.aas.module.policy.apiDivision.entity.PolicyApiDivision
   *
   * @author stream.shen
   * @date 2022/12/20 14:18:00
   */
  @Transactional(rollbackFor = Exception.class)
  public PolicyApiDivisionBO updatePolicyApiDivision(PolicyApiDivisionBO policyApiDivision) {
    this.updateById(policyApiDivision);
    return policyApiDivision;
  }

  /**
   * 查询API划分策略表列表
   *
   * @param policyApiDivision API划分策略表查询条件对象
   *
   * @return com.dbappsecurity.aas.common.Pages<com.dbappsecurity.aas.module.policy.apiDivision.entity.PolicyApiDivisionVO>
   *
   * @author stream.shen
   * @date 2022/12/20 14:18:00
   */
  public Pages<PolicyApiDivisionVO> getPolicyApiDivisionPages(PolicyApiDivisionQuery policyApiDivision) {
    Page<PolicyApiDivisionVO> page = this.baseMapper.findPolicyApiDivisionPage(policyApiDivision.getPages().toMpPage(),
        policyApiDivision);
    return Pages.fromMpPage(page);
  }

  /**
   * 获取单个API划分策略表
   *
   * @param policyApiDivisionId API划分策略表ID
   *
   * @return com.dbappsecurity.aas.module.policy.apiDivision.entity.PolicyApiDivisionVO
   *
   * @author stream.shen
   * @date 2022/12/20 14:18:00
   */
  public PolicyApiDivisionVO getPolicyApiDivision(Long policyApiDivisionId) {
    PolicyApiDivisionVO policyApiDivisionVO = new PolicyApiDivisionVO();
    PolicyApiDivision policyApiDivision = this.getById(policyApiDivisionId);
    if (ObjectUtil.isNotNull(policyApiDivision)) {
      BeanUtils.copyProperties(policyApiDivision, policyApiDivisionVO);
    } else {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_ERROR, "1");
    }
    return policyApiDivisionVO;
  }

  /**
   * 删除API划分策略表
   *
   * @param policyApiDivisionId API划分策略表ID，多个ID之间用逗号(,)间隔
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.policy.apiDivision.entity.PolicyApiDivisionVO>
   *
   * @author stream.shen
   * @date 2022/12/20 14:18:00
   */
  public ArrayList<PolicyApiDivisionVO> delete(Collection<Long> policyApiDivisionId) {
    if (CollectionUtil.isEmpty(policyApiDivisionId)) {
      return new ArrayList<>(0);
    }
    Wrapper<PolicyApiDivision> wrapper = new LambdaQueryChainWrapper<>(this.baseMapper).in(
        PolicyApiDivision::getPolicyApiDivisionId, policyApiDivisionId).getWrapper();
    List<PolicyApiDivision> policyApiDivisionList = this.baseMapper.selectList(wrapper);

    //判断是否包含内置行为策略(内置行为策略不可删除)
    long systemCount = policyApiDivisionList.stream().filter(el-> SourceEnum.SYSTEM.equals(el.getPolicyApiDivisionSource())).count();
    if(systemCount > 0){
      log.warn("当前API划分策略包含系统内置，不可进行删除");
      throw ServiceExceptionUtil.buildException(ExceptionEnum.OPERATION_NOT_EXECUTABLE, "1", "当前API划分策略包含系统内置，不可进行删除");
    }

    ArrayList<PolicyApiDivisionVO> voList = policyApiDivisionList.stream().map(o -> {
      PolicyApiDivisionVO vo = new PolicyApiDivisionVO();
      BeanUtils.copyProperties(o, vo);
      return vo;
    }).collect(Collectors.toCollection(ArrayList::new));
    this.baseMapper.delete(wrapper);
    return voList;
  }

  /**
   * 批量修改API划分策略状态
   *
   * @param policyApiDivision api划分策略业务对象
   *
   * @return java.util.ArrayList < java.lang.String>
   *
   * @author stream.shen
   * @date 2022/12/20 15:09
   */
  public ArrayList<String> batchEditStatus(PolicyApiDivisionBO policyApiDivision) {
    List<String> policyApiDivisionIdList = CharSequenceUtil.split(policyApiDivision.getPolicyApiDivisionId(),
        StringPool.COMMA, 0, true, true);

    if (CollectionUtil.isEmpty(policyApiDivisionIdList)) {
      return new ArrayList();
    }
    new LambdaUpdateChainWrapper<>(this.baseMapper)
        .in(PolicyApiDivision::getPolicyApiDivisionId,policyApiDivisionIdList)
        .update(new PolicyApiDivision().setPolicyApiDivisionStatus(policyApiDivision.getPolicyApiDivisionStatus()));

    return CollectionUtil.newArrayList(policyApiDivisionIdList);
  }

}
