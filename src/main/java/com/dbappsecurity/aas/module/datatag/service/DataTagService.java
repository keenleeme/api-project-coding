package com.dbappsecurity.aas.module.datatag.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.RuntimeUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.enums.StatusEnum;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.datatag.entity.*;
import com.dbappsecurity.aas.module.datatag.mapper.DataTagCategoryMapper;
import com.dbappsecurity.aas.module.datatag.mapper.DataTagClassificationTemplateMapper;
import com.dbappsecurity.aas.module.datatag.mapper.DataTagGradeMapper;
import com.dbappsecurity.aas.module.datatag.mapper.DataTagMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.common.enums.SourceEnum;
import com.dbappsecurity.aas.module.dispatch.entity.AllPolicyVO;
import com.dbappsecurity.aas.module.dispatch.entity.DataTagFilterRuleVO;
import com.dbappsecurity.aas.module.dispatch.entity.DataTagSecValueCheckRuleVO;
import com.dbappsecurity.aas.module.dispatch.entity.DataTagVO;
import com.dbappsecurity.aas.module.dispatch.service.DispatchService;
import com.dbappsecurity.aas.module.resources.entity.enums.EnableStatusEnum;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.PolicyClassEnum;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 数据标签 服务类
 *
 * @author zhen.li
 * @createTime 2022/12/22 15:17:00
 */
@Slf4j
@Service
public class DataTagService extends ServiceImpl<DataTagMapper, DataTag> {

  /**
   * 未分类ID
   */
  private static final String UNCLASSIFIED_ID = "1006000000000000000";
  /**
   * 未分级ID
   */
  private static final String UNRATED_ID = "1007000000000000000";

  private final DataTagCategoryMapper dataTagCategoryMapper;
  private final DataTagGradeMapper dataTagGradeMapper;
  private final DataTagClassificationTemplateMapper dataTagClassificationTemplateMapper;
  private final DispatchService dispatchService;
  private final Snowflake snowflake;

  public DataTagService(DataTagCategoryMapper dataTagCategoryMapper, DataTagGradeMapper dataTagGradeMapper,
      DataTagClassificationTemplateMapper dataTagClassificationTemplateMapper,
      DispatchService dispatchService, Snowflake snowflake) {
    this.dataTagCategoryMapper = dataTagCategoryMapper;
    this.dataTagGradeMapper = dataTagGradeMapper;
    this.dataTagClassificationTemplateMapper = dataTagClassificationTemplateMapper;
    this.dispatchService = dispatchService;
    this.snowflake = snowflake;
  }

  /**
   * 获取数据标签列表
   *
   * @param query 数据标签查询条件
   *
   * @return com.dbappsecurity.aas.common.Pages<com.dbappsecurity.aas.module.datatag.entity.DataTagVO>
   *
   * @author zhen.li
   * @date 2022/12/22 17:21
   */
  public Pages<com.dbappsecurity.aas.module.datatag.entity.DataTagVO> getDataTagList(DataTagQuery query) {
    // 如果为数据标签下拉列表，则仅查询启用标签
    if (100_000 == query.getPages().getPageSize()) {
      query.setDataTagStatus(EnableStatusEnum.ENABLE.getValue());
    }
    Page<com.dbappsecurity.aas.module.datatag.entity.DataTagVO> page = this.baseMapper.findDataTagList(query.getPages().toMpPage(), query);
    return Pages.fromMpPage(page);
  }

  /**
   * 获取数据标签分类下拉选择器
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.datatag.entity.DataTagCategorySelectVO>
   *
   * @author zhen.li
   * @date 2022/12/26 14:39
   */
  public ArrayList<DataTagCategorySelectVO> getDataTagCategorySelect() {
    return this.dataTagCategoryMapper.findDataTagCategorySelect();
  }

  /**
   * 获取数据标签分级下拉选择器
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.datatag.entity.DataTagGradeSelectVO>
   *
   * @author zhen.li
   * @date 2022/12/26 14:12
   */
  public ArrayList<DataTagGradeSelectVO> getDataTagGradeSelect() {
    return this.dataTagGradeMapper.findDataTagGradeSelect();
  }

  /**
   * 新增数据标签 数据标签分类和分级可能是用户手动输入 需要先判断是否为手动输入，如果是，则新增数据标签分类或分级，然后再将数据标签分类ID或分级ID绑定
   *
   * @param dataTagSaveBO 数据标签新增编辑业务类
   *
   * @return com.dbappsecurity.aas.module.datatag.entity.DataTagVO
   *
   * @author zhen.li
   * @date 2022/12/26 10:32
   */
  @Transactional(rollbackFor = Exception.class)
  public com.dbappsecurity.aas.module.datatag.entity.DataTagVO createDataTag(DataTagSaveBO dataTagSaveBO) {
    // 数据校验
    this.checkDataTagSaveBO(dataTagSaveBO);
    DataTag dataTagByName = this.getDataTagByName(dataTagSaveBO.getDataTagName());
    if (dataTagByName != null) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.OPERATION_NOT_EXECUTABLE, "1",
          "当前数据标签名称已存在，不可重复录入");
    }
    // 获取数据标签分类ID
    String dataTagCategory = dataTagSaveBO.getDataTagCategory();
    String dataTagCategoryId = this.getDataTagCategoryId(dataTagCategory);
    dataTagSaveBO.setDataTagCategoryId(dataTagCategoryId);
    // 获取数据标签分级ID
    String dataTagGrade = dataTagSaveBO.getDataTagGrade();
    String dataTagGradeId = this.getDataTagGradeId(dataTagGrade);
    dataTagSaveBO.setDataTagGradeId(dataTagGradeId);
    this.baseMapper.insert(dataTagSaveBO);

    com.dbappsecurity.aas.module.datatag.entity.DataTagVO dataTagVO = new com.dbappsecurity.aas.module.datatag.entity.DataTagVO();
    BeanUtil.copyProperties(dataTagSaveBO, dataTagVO);
    return dataTagVO;
  }

  /**
   * 对数据标签分类分级进行数据校验
   *
   * @param dataTagSaveBO 数据标签新增编辑业务类
   *
   * @author zhen.li
   * @date 2023/2/10 15:59
   */
  private void checkDataTagSaveBO(DataTagSaveBO dataTagSaveBO) {
    // 1、判断数据标签分类是否为空，若为空，赋上默认值 未分类
    if (StrUtil.isBlank(dataTagSaveBO.getDataTagCategory())) {
      dataTagSaveBO.setDataTagCategory(UNCLASSIFIED_ID);
    }
    // 2、判断数据标签分级是否为空，若为空，赋上默认值 0 未分级
    if (StrUtil.isBlank(dataTagSaveBO.getDataTagGrade())) {
      dataTagSaveBO.setDataTagGrade(UNRATED_ID);
    } else {
      // 若数据标签分级不为空，作数据格式校验 必须为数字 \\d+ 且 小于 32767
      String dataTagGrade = dataTagSaveBO.getDataTagGrade();
      if (!dataTagGrade.matches("\\d+")) {
        throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_FORMAT_VERIFICATION, "1");
      } else {
        // 判断数据标签分类是否为手动输入
        DataTagGrade grade = new LambdaQueryChainWrapper<>(this.dataTagGradeMapper).eq(DataTagGrade::getDataTagGradeId,
            dataTagGrade).one();
        // 手动输入校验分级 大小 32767
        if (grade == null && Long.parseLong(dataTagGrade) > 32767L) {
          throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_FORMAT_VERIFICATION, "2");
        }
      }
    }
  }

  /**
   * 修改数据标签
   *
   * @param dataTagSaveBO 数据标签新增编辑业务类
   *
   * @return com.dbappsecurity.aas.module.datatag.entity.DataTagVO
   *
   * @author zhen.li
   * @date 2022/12/26 11:12
   */
  @Transactional(rollbackFor = Exception.class)
  public com.dbappsecurity.aas.module.datatag.entity.DataTagVO updateDataTag(DataTagSaveBO dataTagSaveBO) {
    // 数据校验
    this.checkDataTagSaveBO(dataTagSaveBO);
    DataTag dataTagByName = this.getDataTagByName(dataTagSaveBO.getDataTagName());
    if (dataTagByName != null && !dataTagByName.getDataTagId().equals(dataTagSaveBO.getDataTagId())) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.OPERATION_NOT_EXECUTABLE, "1",
          "当前数据标签名称已存在，不可重复录入");
    }
    // 获取数据标签分类ID
    String dataTagCategoryId = this.getDataTagCategoryId(dataTagSaveBO.getDataTagCategory());
    dataTagSaveBO.setDataTagCategoryId(dataTagCategoryId);
    // 获取数据标签分级ID
    String dataTagGradeId = this.getDataTagGradeId(dataTagSaveBO.getDataTagGrade());
    dataTagSaveBO.setDataTagGradeId(dataTagGradeId);
    this.baseMapper.updateById(dataTagSaveBO);

    com.dbappsecurity.aas.module.datatag.entity.DataTagVO dataTagVO = new com.dbappsecurity.aas.module.datatag.entity.DataTagVO();
    BeanUtil.copyProperties(dataTagSaveBO, dataTagVO);
    return dataTagVO;
  }

  /**
   * 根据数据标签名称查询数据标签
   *
   * @param dataTagName 数据标签名称
   *
   * @return com.dbappsecurity.aas.module.datatag.entity.DataTag
   *
   * @author zhen.li
   * @date 2022/12/27 16:55
   */
  private DataTag getDataTagByName(String dataTagName) {
    return new LambdaQueryChainWrapper<>(this.baseMapper).eq(DataTag::getDataTagName, dataTagName).one();
  }

  /**
   * 获取数据标签分类ID
   *
   * @param dataTagCategory 数据标签分类
   *
   * @return com.dbappsecurity.aas.module.datatag.entity.DataTagCategory
   *
   * @author zhen.li
   * @date 2022/12/26 10:24
   */
  private String getDataTagCategoryId(String dataTagCategory) {
    // 先判断数据标签分类是否为手动输入
    if (dataTagCategory.matches("\\d+")) {
      DataTagCategory category = new LambdaQueryChainWrapper<>(this.dataTagCategoryMapper).eq(
          DataTagCategory::getDataTagCategoryId, dataTagCategory).one();
      if (category != null) {
        return dataTagCategory;
      }
    }

    // 判断当前分类分级模板与数据标签分类名称是否已经存在，若不存在，则新增，否在直接返回分类ID
    DataTagCategory category = new LambdaQueryChainWrapper<>(this.dataTagCategoryMapper)
        .isNull(DataTagCategory::getDataTagClassificationTemplateId)
        .eq(DataTagCategory::getDataTagCategoryName, dataTagCategory)
        .one();
    if (category != null) {
      return category.getDataTagCategoryId();
    }
    // 确定为手动输入后，需要先新增数据标签分类
    DataTagCategory dataTagCategory1 = new DataTagCategory();
    dataTagCategory1.setDataTagCategoryFirstSubClass(dataTagCategory);
    dataTagCategory1.setDataTagCategoryName(dataTagCategory);
    this.dataTagCategoryMapper.insert(dataTagCategory1);
    return dataTagCategory1.getDataTagCategoryId();
  }

  /**
   * 获取数据标签分级ID
   *
   * @param dataTagGrade 数据标签分级
   *
   * @return com.dbappsecurity.aas.module.datatag.entity.DataTagGrade
   *
   * @author zhen.li
   * @date 2022/12/26 10:29
   */
  private String getDataTagGradeId(String dataTagGrade) {
    // 先判断数据标签分类是否为手动输入
    DataTagGrade grade = new LambdaQueryChainWrapper<>(this.dataTagGradeMapper).eq(DataTagGrade::getDataTagGradeId,
        dataTagGrade).one();
    if (grade != null) {
      return dataTagGrade;
    }
    // 确定为手动输入后，需要先新增数据标签分级
    DataTagGrade dataTagGrade1 = new DataTagGrade();
    dataTagGrade1.setDataTagGradeLevel(dataTagGrade);
    dataTagGrade1.setDataTagGradeName(dataTagGrade + "级");
    dataTagGrade1.setDataTagGradeSource(SourceEnum.USER.getValue());
    this.dataTagGradeMapper.insert(dataTagGrade1);
    return dataTagGrade1.getDataTagGradeId();
  }

  /**
   * 修改数据标签状态
   *
   * @param dataTagUpdateStatusBO 数据标签状态修改业务类
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.datatag.entity.DataTagVO>
   *
   * @author zhen.li
   * @date 2022/12/26 9:54
   */
  public ArrayList<com.dbappsecurity.aas.module.datatag.entity.DataTagVO> updateDataTagStatus(DataTagUpdateStatusBO dataTagUpdateStatusBO) {
    ArrayList<com.dbappsecurity.aas.module.datatag.entity.DataTagVO> dataTagVOList = new ArrayList<>();
    List<String> dataTagIdList = CollUtil.toList(dataTagUpdateStatusBO.getDataTagId().split(StringPool.COMMA));
    for (String dataTagId : dataTagIdList) {
      DataTag dataTag = this.baseMapper.selectById(dataTagId);
      dataTag.setDataTagStatus(dataTagUpdateStatusBO.getDataTagStatus());
      this.baseMapper.updateById(dataTag);
      com.dbappsecurity.aas.module.datatag.entity.DataTagVO dataTagVO = new com.dbappsecurity.aas.module.datatag.entity.DataTagVO();
      BeanUtil.copyProperties(dataTag, dataTagVO);
      dataTagVOList.add(dataTagVO);
    }
    return dataTagVOList;
  }

  /**
   * 删除数据标签
   *
   * @param dataTagId 数据标签ID
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.datatag.entity.DataTagVO>
   *
   * @author zhen.li
   * @date 2023/2/9 19:03
   */
  public ArrayList<com.dbappsecurity.aas.module.datatag.entity.DataTagVO> deleteDataTag(String dataTagId) {
    ArrayList<com.dbappsecurity.aas.module.datatag.entity.DataTagVO> dataTagVOList = new ArrayList<>();
    List<String> dataTagIdList = CollUtil.toList(dataTagId.split(StringPool.COMMA));
    // 判断是否包含内置数据标签，内置数据标签不允许删除
    long count = new LambdaQueryChainWrapper<>(this.baseMapper).in(DataTag::getDataTagId, dataTagIdList).list()
        .stream().filter(v -> SourceEnum.SYSTEM.getValue().equals(v.getDataTagSource())).count();
    if (count > 0) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.OPERATION_NOT_EXECUTABLE, "1",
          "当前数据标签包含系统内置，不可进行删除");
    }

    for (String dataTagId1 : dataTagIdList) {
      DataTag dataTag = this.baseMapper.selectById(dataTagId1);
      // 数据标签是否被占用检查
      this.dataTagOccupancyCheck(dataTag);
      com.dbappsecurity.aas.module.datatag.entity.DataTagVO dataTagVO = new com.dbappsecurity.aas.module.datatag.entity.DataTagVO();
      BeanUtil.copyProperties(dataTag, dataTagVO);
      dataTagVOList.add(dataTagVO);
    }
    this.baseMapper.deleteByIds(dataTagIdList);
    return dataTagVOList;
  }

  /**
   * 数据标签是否被占用检查
   *
   * @param dataTag 数据标签对象
   *
   * @author zhen.li
   * @date 2023/2/14 11:51
   */
  private void dataTagOccupancyCheck(DataTag dataTag) {
    // 查询当前数据标签被策略占用情况
    List<DataTagOccupancyInfoBO> occupancyInfo = this.baseMapper.findDataTagOccupancyInfo(dataTag.getDataTagId());
    // 统计关联的策略数量
    AtomicReference<Long> policyNum = new AtomicReference<>(0L);
    StringBuilder sb = new StringBuilder();
    sb.append(dataTag.getDataTagName()).append(" 数据标签被");
    occupancyInfo.forEach(info -> {
      policyNum.updateAndGet(v -> v + info.getPolicyNum());
      if (info.getPolicyNum() > 0) {
        String desc = PolicyClassEnum.FRAGILITY.equals(info.getPolicyType()) ? "个脆弱性风险策略 " : "个行为风险策略 ";
        sb.append(info.getPolicyNum()).append(desc);
      }
    });
    // 如果关联数量大于0，说明当前数据标签被占用，不可删除
    if (policyNum.get() > 0L) {
      sb.append("占用。不可进行删除");
      throw ServiceExceptionUtil.buildException(ExceptionEnum.OPERATION_NOT_EXECUTABLE, "1", sb.toString());
    }
  }

  /**
   * 获取数据标签分类分级模板列表集合
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.datatag.entity.DataTagClassificationTemplateVO>
   *
   * @author zhen.li
   * @date 2022/12/26 15:32
   */
  public ArrayList<DataTagClassificationTemplateVO> getDataTagClassificationTemplateList() {
    ArrayList<DataTagClassificationTemplateVO> templateVOList = new ArrayList<>();
    new LambdaQueryChainWrapper<>(this.dataTagClassificationTemplateMapper)
        .orderBy(true, true, DataTagClassificationTemplate::getDataTagClassificationTemplateId)
        .list().forEach(v -> {
          DataTagClassificationTemplateVO vo = new DataTagClassificationTemplateVO();
          BeanUtil.copyProperties(v, vo);
          templateVOList.add(vo);
        });
    return templateVOList;
  }

  /**
   * 获取当前启用的数据标签分类分级模板
   *
   * @return com.dbappsecurity.aas.module.datatag.entity.DataTagClassificationTemplateVO
   *
   * @author zhen.li
   * @date 2022/12/29 14:13
   */
  public DataTagClassificationTemplateVO getEnableDataTagClassificationTemplate() {
    DataTagClassificationTemplateVO dataTagClassificationTemplateVO = new DataTagClassificationTemplateVO();
    DataTagClassificationTemplate classificationTemplate = new LambdaQueryChainWrapper<>(
        this.dataTagClassificationTemplateMapper).eq(
        DataTagClassificationTemplate::getDataTagClassificationTemplateStatus, "enable").one();
    BeanUtil.copyProperties(classificationTemplate, dataTagClassificationTemplateVO);
    return dataTagClassificationTemplateVO;
  }

  /**
   * 获取列表数据标签分级
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.datatag.entity.DataTagGradeVO>
   *
   * @author zhen.li
   * @date 2022/12/26 15:48
   */
  public ArrayList<DataTagGradeVO> getDataTagGradeList() {
    return this.dataTagGradeMapper.findDataTagGradeList();
  }

  /**
   * 判断数据标签分级级别是否已存在
   *
   * @param dataTagGradeLevel 数据标签分级级别
   *
   * @author zhen.li
   * @date 2022/12/27 9:56
   */
  private DataTagGrade getDataTagGradeLevel(String dataTagGradeLevel) {
    return new LambdaQueryChainWrapper<>(this.dataTagGradeMapper).eq(DataTagGrade::getDataTagGradeLevel,
        dataTagGradeLevel).one();
  }

  /**
   * 判断数据标签分级名称是否已存在
   *
   * @param dataTagGradeName 数据标签分级名称
   *
   * @author zhen.li
   * @date 2022/12/27 9:57
   */
  private DataTagGrade getDataTagGradeName(String dataTagGradeName) {
    return new LambdaQueryChainWrapper<>(this.dataTagGradeMapper).eq(DataTagGrade::getDataTagGradeName,
        dataTagGradeName).one();
  }

  /**
   * 新增数据标签分级
   *
   * @param dataTagGradeBO 数据标签分级业务类
   *
   * @return com.dbappsecurity.aas.module.datatag.entity.DataTagGradeVO
   *
   * @author zhen.li
   * @date 2022/12/26 20:32
   */
  public DataTagGradeVO createDataTagGrade(DataTagGradeBO dataTagGradeBO) {
    // 判断数据标签分级级别和名称是否重复插入
    if (getDataTagGradeLevel(dataTagGradeBO.getDataTagGradeLevel()) != null) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.OPERATION_NOT_EXECUTABLE, "1",
          "当前分级级别已存在，不可重复录入");
    }
    if (getDataTagGradeName(dataTagGradeBO.getDataTagGradeName()) != null) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.OPERATION_NOT_EXECUTABLE, "1",
          "当前分级名称已存在，不可重复录入");
    }
    dataTagGradeBO.setDataTagGradeSource(SourceEnum.USER.getValue());
    this.dataTagGradeMapper.insert(dataTagGradeBO);
    DataTagGradeVO dataTagGradeVO = new DataTagGradeVO();
    BeanUtil.copyProperties(dataTagGradeBO, dataTagGradeVO);
    return dataTagGradeVO;
  }

  /**
   * 修改数据标签分级
   *
   * @param dataTagGradeBO 数据标签分级业务类
   *
   * @return com.dbappsecurity.aas.module.datatag.entity.DataTagGradeVO
   *
   * @author zhen.li
   * @date 2022/12/26 20:41
   */
  public DataTagGradeVO updateDataTagGrade(DataTagGradeBO dataTagGradeBO) {
    // 判断数据标签分级级别和名称是否重复插入
    DataTagGrade dataTagGradeLevel;
    if ((dataTagGradeLevel = getDataTagGradeLevel(dataTagGradeBO.getDataTagGradeLevel())) != null &&
        !dataTagGradeLevel.getDataTagGradeId().equals(dataTagGradeBO.getDataTagGradeId())) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.OPERATION_NOT_EXECUTABLE, "1",
          "当前分级级别已存在，不可重复录入");
    }
    DataTagGrade dataTagGradeName;
    if ((dataTagGradeName = getDataTagGradeName(dataTagGradeBO.getDataTagGradeName())) != null &&
        !dataTagGradeName.getDataTagGradeId().equals(dataTagGradeBO.getDataTagGradeId())) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.OPERATION_NOT_EXECUTABLE, "1",
          "当前分级名称已存在，不可重复录入");
    }
    DataTagGrade dataTagGrade = this.dataTagGradeMapper.selectById(dataTagGradeBO.getDataTagGradeId());
    dataTagGrade.setDataTagGradeComment(dataTagGradeBO.getDataTagGradeComment());
    dataTagGrade.setDataTagGradeName(dataTagGradeBO.getDataTagGradeName());
    this.dataTagGradeMapper.updateById(dataTagGrade);
    DataTagGradeVO dataTagGradeVO = new DataTagGradeVO();
    BeanUtil.copyProperties(dataTagGrade, dataTagGradeVO);
    return dataTagGradeVO;
  }

  /**
   * 删除数据标签分级
   *
   * @param dataTagGradeId 数据标签分级ID
   *
   * @return com.dbappsecurity.aas.module.datatag.entity.DataTagGradeVO
   *
   * @author zhen.li
   * @date 2022/12/26 20:43
   */
  public DataTagGradeVO deleteDataTagGrade(String dataTagGradeId) {
    DataTagGrade dataTagGrade = this.dataTagGradeMapper.selectById(dataTagGradeId);
    // 判断是否为系统内置，系统内置不可删除
    if (dataTagGrade.getDataTagGradeSource().equals(SourceEnum.SYSTEM.getValue())) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.OPERATION_NOT_EXECUTABLE, "1",
          "当前分级为系统内置不可删除");
    }
    // 判断数据标签分级是否关联数据标签，已绑定的不允许删除
    DataTag dataTag = new LambdaQueryChainWrapper<>(this.baseMapper).eq(DataTag::getDataTagGradeId, dataTagGradeId)
        .one();
    if (dataTag != null) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.OPERATION_NOT_EXECUTABLE, "1",
          "当前数据标签分级已关联数据标签，不可删除");
    }
    this.dataTagGradeMapper.deleteById(dataTagGradeId);
    DataTagGradeVO dataTagGradeVO = new DataTagGradeVO();
    BeanUtil.copyProperties(dataTagGrade, dataTagGradeVO);
    return dataTagGradeVO;
  }

  /**
   * 修改数据标签分类分级模板 1、修改当前数据标签分类分级模板为启用状态，历史启用的为禁用状态； 2、将所有的数据标签的分类ID变更到新模板对应的分类ID
   *
   * @param dataTagClassificationTemplateId 数据标签分类分级模板ID
   *
   * @return com.dbappsecurity.aas.module.datatag.entity.DataTagClassificationTemplateVO
   *
   * @author zhen.li
   * @date 2022/12/27 15:01
   */
  @Transactional(rollbackFor = Exception.class)
  public DataTagClassificationTemplateVO updateClassificationTemplate(String dataTagClassificationTemplateId) {
    // 1、将正在启用的模板置成禁用，即将启用的置成启用状态
    this.dataTagClassificationTemplateMapper.updateClassificationTemplateStatus(dataTagClassificationTemplateId);

    // 2、将所有的系统内置数据标签的分类ID变更到新模板对应的分类ID
    List<DataTag> dataTagList = new LambdaQueryChainWrapper<>(this.baseMapper).eq(DataTag::getDataTagSource,
        SourceEnum.SYSTEM).list();
    for (DataTag dataTag : dataTagList) {
      // 数据标签ID
      String dataTagId = dataTag.getDataTagId();
      DataTagCategoryGradeRelation dataTagCategoryGradeRelation = this.dataTagCategoryMapper.findDataTagCategoryId(
          dataTagClassificationTemplateId, dataTagId);
      if (dataTagCategoryGradeRelation != null) {
        dataTag.setDataTagCategoryId(dataTagCategoryGradeRelation.getDataTagCategoryId());
        dataTag.setDataTagGradeId(dataTagCategoryGradeRelation.getDataTagGradeId());
      } else {
        dataTag.setDataTagCategoryId(UNCLASSIFIED_ID);
        dataTag.setDataTagGradeId(UNRATED_ID);
      }
      this.baseMapper.updateDataTagCategory(dataTag);
    }
    DataTagClassificationTemplate dataTagClassificationTemplate = this.dataTagClassificationTemplateMapper.selectById(
        dataTagClassificationTemplateId);
    DataTagClassificationTemplateVO dataTagClassificationTemplateVO = new DataTagClassificationTemplateVO();
    BeanUtil.copyProperties(dataTagClassificationTemplate, dataTagClassificationTemplateVO);
    return dataTagClassificationTemplateVO;
  }


  public DataTagCheckResultVO checkTestCase(DataTagSaveBO dataTagSaveBO){
    int dataTagCheckResultCode = 0;
    String dataTagCheckResultDesc = null;
    String ruleCfgTempPath = "/aas/config/json/rule_cfg_temp.json";
    dataTagSaveBO.setDataTagId(snowflake.nextIdStr());
    try {
      AllPolicyVO allPolicyVO = new AllPolicyVO();
      DataTagVO dataTagVO = new DataTagVO();
      dataTagVO.setDataTagId(dataTagSaveBO.getDataTagId());
      dataTagVO.setDataTagRecognitionRule(dataTagSaveBO.getDataTagRecognitionRule());
      dataTagVO.setDataTagName(dataTagSaveBO.getDataTagName());
      dataTagVO.setDataTagStatus(StatusEnum.ENABLE);
      dataTagVO.setDataTagSource(SourceEnum.USER);
      dataTagVO.setDataTagCategory("");
      dataTagVO.setDataTagGrade(-1);
      if(CharSequenceUtil.isNotBlank(dataTagSaveBO.getDataTagCategoryId())){
       DataTagCategory category = new LambdaQueryChainWrapper<>(this.dataTagCategoryMapper).select(DataTagCategory::getDataTagCategoryName)
            .eq(DataTagCategory::getDataTagCategoryId,dataTagSaveBO.getDataTagCategoryId())
           .one();
       if(ObjectUtil.isNotNull(category)){
         dataTagVO.setDataTagCategory(category.getDataTagCategoryName());
       }
      }
      if(CharSequenceUtil.isNotBlank(dataTagSaveBO.getDataTagGradeId())){
        DataTagGrade grade = new LambdaQueryChainWrapper<>(this.dataTagGradeMapper).select(DataTagGrade::getDataTagGradeLevel)
                .eq(DataTagGrade::getDataTagGradeId,dataTagSaveBO.getDataTagGradeId())
                    .one();
        if(ObjectUtil.isNotNull(grade)){
          dataTagVO.setDataTagGrade(Integer.valueOf(grade.getDataTagGradeLevel()));
        }
      }
      DataTag dataTag = new DataTag()
          .setDataTagId(dataTagSaveBO.getDataTagId())
          .setDataTagRecognitionRule(dataTagSaveBO.getDataTagRecognitionRule())
          .setDataTagSecValueCheckRule(dataTagSaveBO.getDataTagSecValueCheckRule())
          .setDataTagFilterRule(dataTagSaveBO.getDataTagFilterRule());
      DataTagSecValueCheckRuleVO secValueCheckRuleVO = dispatchService.dataTagSecCheckHandler(new DataTagSecValueCheckRuleVO(dataTag));
      DataTagFilterRuleVO filterRuleVO = new DataTagFilterRuleVO(dataTag);
      allPolicyVO.setDataTagList(CollectionUtil.newArrayList(dataTagVO).iterator())
          .setDataTagSecValueCheckList(CollectionUtil.newArrayList(secValueCheckRuleVO).iterator())
          .setDataTagValueFilterRuleList(CollectionUtil.newArrayList(filterRuleVO).listIterator());
      JSONObject jsonObject = new JSONObject();
      jsonObject.put("dataTagList",CollectionUtil.newArrayList(allPolicyVO.getDataTagList()));
      if("{}".equals(dataTagSaveBO.getDataTagSecValueCheckRule())){
        jsonObject.put("dataTagSecValueCheckList",CollectionUtil.newArrayList());
      }else {
        jsonObject.put("dataTagSecValueCheckList",CollectionUtil.newArrayList(allPolicyVO.getDataTagSecValueCheckList()));
      }
      if("[]".equals(dataTagSaveBO.getDataTagFilterRule())){
        jsonObject.put("dataTagValueFilterRuleList",CollectionUtil.newArrayList());
      }else {
        jsonObject.put("dataTagValueFilterRuleList",CollectionUtil.newArrayList(allPolicyVO.getDataTagValueFilterRuleList()));
      }
      ObjectMapper objectMapper = new ObjectMapper();
      String jsonStr = objectMapper.writeValueAsString(jsonObject);
      FileUtil.writeUtf8String(jsonStr,ruleCfgTempPath);
      log.info("调用后端验证脚本指令：{}","/aas/backend/tools/sec_match -i " + dataTagSaveBO.getDataTagId() + " -s " + ruleCfgTempPath + " -c " + dataTagSaveBO.getDataTagCheckValue());
      log.info("生成的临时配置文件内容为：{}",jsonStr);
      Process process = RuntimeUtil.exec("/aas/backend/tools/sec_match","-i",dataTagSaveBO.getDataTagId(),"-s",ruleCfgTempPath,"-c",dataTagSaveBO.getDataTagCheckValue());
      BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
      String line;
      List<String> resultList = new ArrayList<>();
      while ((line= reader.readLine())!=null){
        resultList.add(line);
      }
      dataTagCheckResultCode= process.waitFor();
      dataTagCheckResultDesc = JSONObject.toJSONString(resultList);
      reader.close();
    } catch (Exception e) {
      log.error("数据标签校验异常：{}",e.getMessage(),e);
    } finally {
      FileUtil.del(ruleCfgTempPath);
    }

    return new DataTagCheckResultVO(dataTagCheckResultCode,dataTagCheckResultDesc);
  }

  /***
   * 通过接口查询API审计存储的数据去重条数
   *
   * @param dto
   * @return com.dbappsecurity.aas.module.datatag.entity.DataTagNoRepeatDataVolumeVO
   * @throws
   * @author dylan.zhang1
   * @date 2025/11/21 15:20
  */
  public DataTagNoRepeatDataVolumeVO getDataTagNoRepeatDataVolume(DataTagNoRepeatDataVolumeDTO dto) {

    // 去一下重，防止用户输入过多，也能减轻后续循环的压力
    Set<String> dataTagNameSet = CollUtil.set(false, dto.getDataTagName().split(StringPool.COMMA));

    String dataTagName = String.join(StringPool.COMMA, dataTagNameSet);

    DataTagNoRepeatDataVolumeVO vo = new DataTagNoRepeatDataVolumeVO();

    //通过给定的标签，查询存在交集的所有标签，后续还要根据查询条件进行过滤
    List<DataTagNoRepeatDataVolumeBO> dataTagNoRepeatDataVolume = this.baseMapper.getDataTagNoRepeatDataVolume(dataTagName);
    if (CollectionUtil.isEmpty(dataTagNoRepeatDataVolume)) {
      return vo;
    }

    //通过给定的标签，查询存在交集的所有标签的event_time_fmt的最大值和最小值
    DataTagNoRepeatDataVolumeBO dateRange = this.baseMapper.getDataTagNoRepeatDataVolumeDateRange(dataTagName);

    vo.setStartTime(dateRange.getStartTime() / 1000);
    vo.setEndTime(dateRange.getEndTime() / 1000);

    List<DataTagNoRepeatDataVolumeVO.DataTagVolume> dataTagVolumeList = new ArrayList<>();
    for (String tagName : dataTagNameSet) {
      DataTagNoRepeatDataVolumeVO.DataTagVolume dataTagVolume = new DataTagNoRepeatDataVolumeVO.DataTagVolume();
      long dataTagNoRepeatNum = 0L;

      // 匹配用户输入的数据标签
      for (DataTagNoRepeatDataVolumeBO entity : dataTagNoRepeatDataVolume) {
        JSONObject dataTagJson = JSONObject.parseObject(entity.getDataTagHitDetails());
        // 获取用户要查询的数据标签名的kv值
        JSONArray dataTagValueArray = dataTagJson.getJSONArray(tagName);

        if (dataTagValueArray == null || dataTagValueArray.isEmpty()){
          continue;
        }

        //去重
        long count = dataTagValueArray.stream().distinct().count();
        dataTagNoRepeatNum += count;
      }

      dataTagVolume.setDataTagName(tagName);
      dataTagVolume.setDataTagNoRepeatNum(dataTagNoRepeatNum);
      dataTagVolumeList.add(dataTagVolume);
    }

    vo.setDataTagNoRepeatDataVolumeList(dataTagVolumeList);
    return vo;

  }


}
