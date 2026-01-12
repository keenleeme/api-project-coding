package com.dbappsecurity.aas.module.policy.ipNat.service;


import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.policy.ipNat.entity.PolicyIpNat;
import com.dbappsecurity.aas.module.policy.ipNat.entity.PolicyIpNatBO;
import com.dbappsecurity.aas.module.policy.ipNat.entity.PolicyIpNatConfig;
import com.dbappsecurity.aas.module.policy.ipNat.entity.PolicyIpNatPriorityBO;
import com.dbappsecurity.aas.module.policy.ipNat.entity.PolicyIpNatQuery;
import com.dbappsecurity.aas.module.policy.ipNat.entity.PolicyIpNatVO;
import com.dbappsecurity.aas.module.policy.ipNat.mapper.PolicyIpNatMapper;
import com.dbappsecurity.aas.module.system.config.service.SystemConfigService;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


/**
 * ip nat 策略配置表 服务类
 *
 * @author stream.shen
 * @createTime 2023/03/29 17:33:00
 */
@Service
public class PolicyIpNatService extends ServiceImpl<PolicyIpNatMapper, PolicyIpNat> {

  private final SystemConfigService systemConfigService;

  public PolicyIpNatService(SystemConfigService systemConfigService) {
    this.systemConfigService = systemConfigService;
  }

  /**
   * 新增ip nat 策略配置表
   *
   * @param policyIpNat 新增ip nat 策略配置表实体对象
   *
   * @return com.dbappsecurity.aas.module.policy.ipNat.entity.PolicyIpNat
   *
   * @author stream.shen
   * @date 2023/03/29 17:33:00
   */
  public PolicyIpNatBO addPolicyIpNat(PolicyIpNatBO policyIpNat) {
    this.checkPolicyIpNat(policyIpNat);
    policyIpNat.setPolicyIpNatPriority(this.getNextPriority());
    this.baseMapper.insert(policyIpNat);
    return policyIpNat;
  }

  /**
   * 修改ip nat 策略配置表
   *
   * @param policyIpNat 修改ip nat 策略配置表实体对象
   *
   * @return com.dbappsecurity.aas.module.policy.ipNat.entity.PolicyIpNat
   *
   * @author stream.shen
   * @date 2023/03/29 17:33:00
   */
  @Transactional(rollbackFor = Exception.class)
  public PolicyIpNatBO updatePolicyIpNat(PolicyIpNatBO policyIpNat) {
    this.checkPolicyIpNat(policyIpNat);
    this.updateById(policyIpNat);
    return policyIpNat;
  }

  /**
   * 查询ip nat 策略配置表列表
   *
   * @param policyIpNat ip nat 策略配置表查询条件对象
   *
   * @return com.dbappsecurity.aas.common.Pages<com.dbappsecurity.aas.module.policy.ipNat.entity.PolicyIpNatVO>
   *
   * @author stream.shen
   * @date 2023/03/29 17:33:00
   */
  public Pages<PolicyIpNatVO> getPolicyIpNatPages(PolicyIpNatQuery policyIpNat) {
    Page<PolicyIpNatVO> page = this.baseMapper.findPolicyIpNatPage(policyIpNat.getPages().toMpPage(), policyIpNat);
    return Pages.fromMpPage(page);
  }

  /**
   * 获取单个ip nat 策略配置表
   *
   * @param policyIpNatId ip nat 策略配置表ID
   *
   * @return com.dbappsecurity.aas.module.policy.ipNat.entity.PolicyIpNatVO
   *
   * @author stream.shen
   * @date 2023/03/29 17:33:00
   */
  public PolicyIpNatVO getPolicyIpNat(Long policyIpNatId) {
    PolicyIpNatVO policyIpNatVO = new PolicyIpNatVO();
    PolicyIpNat policyIpNat = this.getById(policyIpNatId);
    if (ObjectUtil.isNotNull(policyIpNat)) {
      BeanUtils.copyProperties(policyIpNat, policyIpNatVO);
    } else {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_ERROR, "1");
    }
    return policyIpNatVO;
  }

  /**
   * 删除ip nat 策略配置表
   *
   * @param policyIpNatId ip nat 策略配置表ID，多个ID之间用逗号(,)间隔
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.policy.ipNat.entity.PolicyIpNatVO>
   *
   * @author stream.shen
   * @date 2023/03/29 17:33:00
   */
  public ArrayList<PolicyIpNatVO> delete(Collection<Long> policyIpNatId) {
    if (CollectionUtil.isEmpty(policyIpNatId)) {
      return new ArrayList<>(0);
    }
    Wrapper<PolicyIpNat> wrapper = new LambdaQueryChainWrapper<>(this.baseMapper).in(PolicyIpNat::getPolicyIpNatId,
        policyIpNatId).getWrapper();
    List<PolicyIpNat> policyIpNatList = this.baseMapper.selectList(wrapper);
    ArrayList<PolicyIpNatVO> voList = policyIpNatList.stream().map(o -> {
      PolicyIpNatVO vo = new PolicyIpNatVO();
      BeanUtils.copyProperties(o, vo);
      return vo;
    }).collect(Collectors.toCollection(ArrayList::new));
    this.baseMapper.delete(wrapper);
    return voList;
  }

  /**
   * 批量修改ip nat策略配置状态
   *
   * @param policyIpNatBO ip nat策略配置表批量修改状态对象
   *
   * @return java.util.ArrayList<java.lang.String>
   *
   * @author stream.shen
   * @date 2023/3/29 19:23
   */
  public ArrayList<String> batchEditStatus(PolicyIpNatBO policyIpNatBO) {
    List<String> policyIpNatIdList = CharSequenceUtil.split(policyIpNatBO.getPolicyIpNatId(), StringPool.COMMA, 0, true,
        true);
    if (CollectionUtil.isEmpty(policyIpNatIdList)) {
      return new ArrayList();
    }
    new LambdaUpdateChainWrapper<>(this.baseMapper)
        .in(PolicyIpNat::getPolicyIpNatId, policyIpNatIdList)
        .update(new PolicyIpNat().setPolicyIpNatStatus(policyIpNatBO.getPolicyIpNatStatus()));
    return CollectionUtil.newArrayList(policyIpNatIdList);
  }

  /**
   * 修改ip nat策略配置优先级
   *
   * @param policyIpNatPriorityBO ip nat策略优先级更改实体类
   *
   * @return com.dbappsecurity.aas.module.policy.ipNat.entity.PolicyIpNat
   *
   * @author stream.shen
   * @date 2023/3/29 19:55
   */
  @Transactional
  public PolicyIpNat updatePolicyIpNatPriority(PolicyIpNatPriorityBO policyIpNatPriorityBO) {
    PolicyIpNat policyIpNat = this.baseMapper.selectById(policyIpNatPriorityBO.getPolicyIpNatId());
    if (ObjectUtil.isNull(policyIpNat)) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_ERROR, "1");
    }
    String model = policyIpNatPriorityBO.getPolicyIpNatPriorityModel();

    int adjustCount = 0;
    Integer priority = policyIpNat.getPolicyIpNatPriority();
    if ("0".equals(model)) {
      //上升
      policyIpNat.setPolicyIpNatPriority(priority - 1);
      adjustCount += adjustPreviousOnePriority(priority);
    } else {
      //下降
      policyIpNat.setPolicyIpNatPriority(priority + 1);
      adjustCount += adjustNextOnePriority(priority);
    }
    adjustCount += this.baseMapper.updateById(policyIpNat);
    if (adjustCount > 0) {
      this.resetPriority();
    }
    return this.baseMapper.selectById(policyIpNatPriorityBO.getPolicyIpNatId());
  }

  /**
   * 修改ip nat策略系统配置
   *
   * @return com.dbappsecurity.aas.module.policy.ipNat.entity.PolicyIpNatConfig
   *
   * @author stream.shen
   * @date 2023/3/30 10:02
   */
  public PolicyIpNatConfig updateIpNatConfig(PolicyIpNatConfig policyIpNatConfig) {
    return systemConfigService.updateByConfigBean(policyIpNatConfig);
  }

  /**
   * 查询ip nat策略系统配置
   *
   * @return com.dbappsecurity.aas.module.policy.ipNat.entity.PolicyIpNatConfig
   *
   * @author stream.shen
   * @date 2023/3/30 10:02
   */
  public PolicyIpNatConfig getPolicyIpNatConfig() {
    return systemConfigService.getConfigBean(PolicyIpNatConfig.class);
  }

  /**
   * 校验ip nat策略配置
   *
   * @param policyIpNat ip nat测录配置对象
   *
   * @return void
   *
   * @author stream.shen
   * @date 2023/3/29 18:45
   */
  private void checkPolicyIpNat(PolicyIpNat policyIpNat) {
    //校验XFF名称是否重复
    Long count = new LambdaQueryChainWrapper<>(this.baseMapper).eq(PolicyIpNat::getPolicyIpNatXffKey,
            policyIpNat.getPolicyIpNatXffKey())
        .ne(CharSequenceUtil.isNotBlank(policyIpNat.getPolicyIpNatId()), PolicyIpNat::getPolicyIpNatId,
            policyIpNat.getPolicyIpNatId()).count();
    if (count > 0) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_ERROR, "2");
    }
  }

  /**
   * 获取当前数据库下一个优先级数量
   *
   * @return java.lang.Integer
   *
   * @author stream.shen
   * @date 2023/3/29 18:43
   */
  private Integer getNextPriority() {
    Integer priority = 1;
    QueryWrapper<PolicyIpNat> queryWrapper = new QueryWrapper<>();
    queryWrapper.select("Max(policy_ip_nat_priority) AS policyIpNatPriority");
    PolicyIpNat policyIpNat = this.getBaseMapper().selectOne(queryWrapper);
    if (ObjectUtil.isNotNull(policyIpNat)) {
      priority = policyIpNat.getPolicyIpNatPriority();
      if (ObjectUtil.isNotNull(priority)) {
        return priority + 1;
      }
    }
    return priority;
  }

  /**
   * 调整前一条的优先级
   *
   * @param priority 要设置的优先级
   *
   * @return int
   *
   * @author stream.shen
   * @date 2023/3/29 20:12
   */
  private int adjustPreviousOnePriority(Integer priority) {
    PolicyIpNat policyIpNat = new LambdaQueryChainWrapper<>(this.baseMapper)
        .lt(PolicyIpNat::getPolicyIpNatPriority, priority)
        .orderByDesc(PolicyIpNat::getPolicyIpNatPriority)
        .last("LIMIT 1").one();
    if (ObjectUtil.isNotNull(policyIpNat)) {
      policyIpNat.setPolicyIpNatPriority(priority);
      return this.baseMapper.updateById(policyIpNat);
    }
    return 0;
  }

  /**
   * 调整后一条的优先级
   *
   * @param priority 要设置的优先级
   *
   * @return int
   *
   * @author stream.shen
   * @date 2023/3/29 20:12
   */
  private int adjustNextOnePriority(Integer priority) {
    PolicyIpNat policyIpNat = new LambdaQueryChainWrapper<>(this.baseMapper)
        .gt(PolicyIpNat::getPolicyIpNatPriority, priority)
        .orderByAsc(PolicyIpNat::getPolicyIpNatPriority)
        .last("LIMIT 1").one();
    if (ObjectUtil.isNotNull(policyIpNat)) {
      policyIpNat.setPolicyIpNatPriority(priority);
      return this.baseMapper.updateById(policyIpNat);
    }
    return 0;
  }

  private void resetPriority() {
    List<PolicyIpNat> policyIpNatList = new LambdaQueryChainWrapper<>(this.baseMapper).orderByAsc(
        PolicyIpNat::getPolicyIpNatPriority).list();
    if (CollectionUtil.isEmpty(policyIpNatList)) {
      return;
    }
    for (int i = 0; i < policyIpNatList.size(); i++) {
      Integer dbPriority = policyIpNatList.get(0).getPolicyIpNatPriority();
      if (ObjectUtil.isNotNull(dbPriority) && !dbPriority.equals(i + 1)) {
        policyIpNatList.get(i).setPolicyIpNatPriority(i + 1);
        this.baseMapper.updateById(policyIpNatList.get(i));
      }
    }

  }

}
