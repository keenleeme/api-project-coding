package com.dbappsecurity.aas.module.dict.department.service;


import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.dict.department.entity.DictDepartment;
import com.dbappsecurity.aas.module.dict.department.entity.DictDepartmentBO;
import com.dbappsecurity.aas.module.dict.department.entity.DictDepartmentVO;
import com.dbappsecurity.aas.module.dict.department.entity.PersonDepartmentRelation;
import com.dbappsecurity.aas.module.dict.department.mapper.DictDepartmentMapper;
import com.dbappsecurity.aas.module.policy.behavior.entity.PolicyBehaviorVO;
import com.dbappsecurity.aas.module.policy.behavior.mapper.PolicyBehaviorMapper;
import com.dbappsecurity.aas.module.search.condition.service.SearchConditionService;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


/**
 * 部门组织字典 服务类
 *
 * @author stream.shen
 * @createTime 2022/05/12 09:43:00
 */
@Slf4j
@Service
public class DictDepartmentService extends ServiceImpl<DictDepartmentMapper, DictDepartment> {


  private final PersonDepartmentRelationService personDepartmentRelationService;

  private final PolicyBehaviorMapper policyBehaviorMapper;

  private final SearchConditionService searchConditionService;

  public DictDepartmentService(PersonDepartmentRelationService personDepartmentRelationService,
      PolicyBehaviorMapper policyBehaviorMapper, SearchConditionService searchConditionService) {
    this.personDepartmentRelationService = personDepartmentRelationService;
    this.policyBehaviorMapper = policyBehaviorMapper;
    this.searchConditionService = searchConditionService;
  }

  /**
   * 新增部门组织字典
   *
   * @param dictDepartment 新增部门组织字典实体对象
   *
   * @return com.dbappsecurity.aas.module.dict.department.entity.DictDepartment
   *
   * @author stream.shen
   * @date 2022/5/27 10:27
   */
  public DictDepartmentBO addDictDepartment(DictDepartmentBO dictDepartment) {
    this.baseMapper.insert(dictDepartment);
    return dictDepartment;
  }

  /**
   * 修改部门组织字典
   *
   * @param dictDepartment 修改部门组织字典实体对象
   *
   * @return com.dbappsecurity.aas.module.dict.department.entity.DictDepartment
   *
   * @author stream.shen
   * @date 2022/5/27 10:27
   */
  @Transactional(rollbackFor = Exception.class)
  public DictDepartmentBO updateDictDepartment(DictDepartmentBO dictDepartment) {
    if (isExistRing(dictDepartment.getDepartmentId(), dictDepartment.getDepartmentParentId())) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.OPERATION_NOT_EXECUTABLE, "1", "当前部门组织试图将子级绑定为父级");
    }

    this.updateById(dictDepartment);
    return dictDepartment;
  }

  /**
   * 查询全部部门组织字典列表
   *
   * @author stream.shen
   * @date 2022/5/12 20:05
   */
  public Pages<DictDepartmentVO> getDictDepartmentAllList() {
    return new Pages<DictDepartmentVO>().setData(this.baseMapper.findDictDepartmentAllList());
  }

  /**
   * 获取单个部门组织字典
   *
   * @param dictDepartmentId 部门组织字典ID
   *
   * @return com.dbappsecurity.aas.module.dict.department.entity.DictDepartmentVO
   *
   * @author stream.shen
   * @date 2022/5/27 10:27
   */
  public DictDepartmentVO getDictDepartment(Long dictDepartmentId) {
    DictDepartmentVO dictDepartmentVO = new DictDepartmentVO();
    DictDepartment dictDepartment = this.getById(dictDepartmentId);
    if (ObjectUtil.isNotNull(dictDepartment)) {
      BeanUtils.copyProperties(dictDepartment, dictDepartmentVO);
      dictDepartmentVO.setDepartmentPath(String.valueOf(dictDepartmentId));
    } else {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_ERROR, "1");
    }
    return dictDepartmentVO;
  }

  /**
   * 删除部门组织字典
   *
   * <br>部门下绑定人员 不可删除
   * <br>默认删除单位组织以及其下子单位
   *
   * @param dictDepartmentId 部门组织字典ID，多个ID之间用逗号(,)间隔
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.dict.department.entity.DictDepartment>
   *
   * @author stream.shen
   * @date 2022/5/27 10:27
   */
  public ArrayList<DictDepartment> delete(Collection<String> dictDepartmentId) {
    if (CollectionUtil.isEmpty(dictDepartmentId)) {
      return new ArrayList<>(0);
    }

    //查询当前部门及其子部门id
    List<String> ids = this.baseMapper.findUpDownList("down", dictDepartmentId).stream()
        .map(DictDepartment::getDepartmentId).collect(Collectors.toList());

    //查询当前部门及其子部门下是否绑定人员信息
    List<PersonDepartmentRelation> personDepartmentRelationList = new LambdaQueryChainWrapper<>(
        personDepartmentRelationService.getBaseMapper()).in(PersonDepartmentRelation::getDepartmentId, ids).list();
    if (CollectionUtil.isNotEmpty(personDepartmentRelationList)) {
      log.warn("已有人员关联所选部门，请删除关联人员后重试。");
      if (log.isDebugEnabled()) {
        String relationStr = personDepartmentRelationList.stream()
            .map(el -> String.format("department(%s)-person(%s)", el.getDepartmentId(), el.getPersonId()))
            .collect(Collectors.joining(","));
        log.debug("查询到的关联关系为：{}", relationStr);
      }
      throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_CANNOT_BE_DELETED, "1");
    }

    //查询当前部门及其子部门下是否关联了行为风险策略
    String idsStr = CollectionUtil.join(ids, StringPool.COMMA);
    List<PolicyBehaviorVO> policyBehaviorList = policyBehaviorMapper.findPolicyBehaviorByDictDepartmentIds(
        idsStr);
    if(CollUtil.isNotEmpty(policyBehaviorList)){
      log.warn("已有行为风险策略关联所选部门，请删除相应行为风险策略后重试。");
      if (log.isDebugEnabled()) {
        log.debug("存在关联关系的行为风险策略为：{}", JSON.toJSONString(policyBehaviorList));
      }
      throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_CANNOT_BE_DELETED,"9");
    }

    //查询当前单位组织以及下面的所有级联单位组织
    ArrayList<DictDepartment> downDepartList = this.baseMapper.findUpDownList("down", dictDepartmentId);
    if (CollectionUtil.isNotEmpty(downDepartList)) {
      this.baseMapper.deleteByIds(downDepartList);
    }

    // 组织架构删除后，处理账号资源页面配置了组织架构ID的查询视图
    searchConditionService.handleSearchConditionAfterDepartmentDeleted(dictDepartmentId);

    return downDepartList;
  }

  /**
   * 判断期望绑定关系是否会造成环结构
   * <br>
   * A-B-C-D-E-F __ /  \ A-B C-D-E-F
   *
   * @param id  当前单位组织ID
   * @param pid 期望绑定的父级单位组织ID
   *
   * @return boolean true-存在环结构 false-不存在环结构
   *
   * @author stream.shen
   * @date 2022/6/14 11:16
   */
  private boolean isExistRing(String id, String pid) {
    if (CharSequenceUtil.isBlank(pid)) {
      return false;
    }
    return this.baseMapper.findUpDownList("down", CollectionUtil.newArrayList(id)).stream()
        .anyMatch(el -> CharSequenceUtil.equals(el.getDepartmentId(), pid));
  }

  /**
   * 查询包含账号的部门列表
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.dict.department.entity.DictDepartment>
   *
   * @author zhen.li
   * @date 2023/5/31 16:41
   */
  public ArrayList<DictDepartment> getDictDepartmentsRelatedResAccount() {
    ArrayList<DictDepartment> dictDepartments = new ArrayList<>();
    // 1、查询所有关联账号的部门
    ArrayList<DictDepartment> ddrraList = this.baseMapper.findDictDepartmentsRelatedResAccount();
    if (CollUtil.isEmpty(ddrraList)) {
      return dictDepartments;
    }

    // 2、整合去重获得部门主键ID
    // 提取所有部门的主键ID
    Set<String> dictDeptIdSet = ddrraList.stream().map(DictDepartment::getDepartmentId).collect(Collectors.toSet());
    // 提取所有部门的上级部门的主键ID
    Set<String> dictParentDeptIdSet = ddrraList.stream().map(DictDepartment::getDepartmentParentId)
        .collect(Collectors.toSet());
    if (CollUtil.isNotEmpty(dictParentDeptIdSet)) {
      dictDeptIdSet.addAll(dictParentDeptIdSet);
    }

    // 3、查询所有部门集合
    return (ArrayList<DictDepartment>) new LambdaQueryChainWrapper<>(this.baseMapper).in(
        DictDepartment::getDepartmentId,
        dictDeptIdSet).list();
  }

  /**
   * 根据指定部门找到关联账号内容集合
   *
   * @param dictDepartmentId 部门组织字典ID集合
   *
   * @return java.util.ArrayList<java.lang.String>
   *
   * @author zhen.li
   * @date 2023/5/31 17:28
   */
  public ArrayList<String> getResAccountValueListByDictDepartmentIds(List<String> dictDepartmentId) {
    ArrayList<String> resAccountIdList = new ArrayList<>();
    //查询当前部门及其子部门id
    List<String> ids = this.baseMapper.findUpDownList("down", dictDepartmentId).stream()
        .map(DictDepartment::getDepartmentId).collect(Collectors.toList());
    if (CollUtil.isEmpty(ids)) {
      return resAccountIdList;
    }
    return this.baseMapper.findResAccountValueListByDictDepartmentIds(ids);
  }

}
