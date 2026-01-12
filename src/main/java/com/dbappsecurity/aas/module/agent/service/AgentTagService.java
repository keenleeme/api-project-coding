package com.dbappsecurity.aas.module.agent.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.EscapeUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.agent.entity.AgentTag;
import com.dbappsecurity.aas.module.agent.entity.AgentTagDeleteDTO;
import com.dbappsecurity.aas.module.agent.entity.AgentTagQueryVo;
import com.dbappsecurity.aas.module.agent.entity.AgentTagRelation;
import com.dbappsecurity.aas.module.agent.mapper.AgentTagMapper;
import com.dbappsecurity.aas.module.agent.mapper.AgentTagRelationMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Agent标签 服务类
 *
 * @author spike.wang
 * @createTime 2025/05/20 15:18:00
 */
@Service
public class AgentTagService extends ServiceImpl<AgentTagMapper, AgentTag> {


  private final AgentTagRelationMapper agentTagRelationMapper;


  public AgentTagService(AgentTagRelationMapper agentTagRelationMapper) {
    this.agentTagRelationMapper = agentTagRelationMapper;
  }


  /**
   * 添加agent标签
   * @param agentTag 标签信息
   * @return 新增标签信息
   */
  public AgentTag addTag(AgentTag agentTag) {
    checkTagName(agentTag);
    agentTag.setAgentTagId(null);
    this.save(agentTag);
    return agentTag;
  }

  /**
   * 更新agent标签
   * @param agentTag 标签信息
   * @return 标签信息
   */
  public AgentTag updateTag(AgentTag agentTag) {
    AgentTag oldTag = this.getById(agentTag.getAgentTagId());
    if (oldTag == null) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.AGENT_TAG_NOT_EXIST);
    }
    checkTagName(agentTag);
    this.updateById(agentTag);
    return agentTag;
  }

  /**
   * 删除agent标签
   *
   * @param tagIdListDto 标签信息列表
   * @return 删除的标签信息列表
   */
  @Transactional(rollbackFor = Exception.class)
  public ArrayList<AgentTag> deleteTag(AgentTagDeleteDTO tagIdListDto) {
    List<String> tagIdList = tagIdListDto.getAgentTagId();
    if (CollUtil.isEmpty(tagIdList)) {
      return new ArrayList<>();
    }

    QueryWrapper<AgentTagRelation> queryWrapper = new QueryWrapper<>();
    queryWrapper.in(AgentTagRelation.AGENT_TAG_ID, tagIdList);
    long count = agentTagRelationMapper.selectCount(queryWrapper);

    ArrayList<AgentTag> agentTags = (ArrayList<AgentTag>) this.listByIds(tagIdList);
    if (count > 0) {
      //标签被使用，不能删除
      //获取被使用的标签名称
      String tagNames = agentTags.stream()
              .map(AgentTag::getAgentTagName)
              .reduce((a, b) -> a + "," + b)
              .orElse("");
      throw ServiceExceptionUtil.buildException(ExceptionEnum.AGENT_TAG_IS_USED, (Object) tagNames);
    }

    //删除标签
    this.removeByIds(tagIdList);
    return agentTags;
  }

  /**
   * 查询agent标签列表
   *
   * @param queryVo 查询条件
   * @return 分页信息
   */
  public Pages<AgentTag> listTag(AgentTagQueryVo queryVo) {
      
      // 构建查询条件
      QueryWrapper<AgentTag> queryWrapper = new QueryWrapper<AgentTag>()
              .in(CollUtil.isNotEmpty(queryVo.getAgentTagId()), AgentTag.AGENT_TAG_ID, queryVo.getAgentTagId())
              .like(CharSequenceUtil.isNotEmpty(queryVo.getAgentTagName()),
                    AgentTag.AGENT_TAG_NAME, EscapeUtil.escape(queryVo.getAgentTagName()))
              .orderByDesc(AgentTag.CREATE_TIME);
      
      // 执行查询
      Page<AgentTag> page = this.page(
        new Page<>(queryVo.getCurrentPage(), queryVo.getPageSize()), queryWrapper);
      
      // 转换为分页信息
      return Pages.fromMpPage(page);
  }

  private void checkTagName(AgentTag agentTag) {
    String tagName = agentTag.getAgentTagName();
    if (CharSequenceUtil.isEmpty(tagName)){
      throw ServiceExceptionUtil.buildException(ExceptionEnum.AGENT_TAG_NAME_CANNOT_BE_EMPTY);
    }
    if (!tagName.matches("^[\\u4e00-\\u9fa5a-zA-Z0-9_.-]{1,16}$")) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.AGENT_TAG_NAME_FORMAT_ERROR);
    }


  }
}
