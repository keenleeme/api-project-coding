package com.dbappsecurity.aas.module.agent.service;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.module.agent.entity.AgentTag;
import com.dbappsecurity.aas.module.agent.entity.AgentTagRelation;
import com.dbappsecurity.aas.module.agent.mapper.AgentTagRelationMapper;
import org.springframework.stereotype.Service;

import javax.print.DocFlavor;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * agent标签关联类
 *
 */
@Service
public class AgentTagRelationService extends ServiceImpl<AgentTagRelationMapper, AgentTagRelation> {
	
	private final AgentTagService agentTagService;

	public AgentTagRelationService(AgentTagService agentTagService) {
		this.agentTagService = agentTagService;
	}

	/**
	 * 根据agentId获取关联的标签信息（单个agentId）
	 *
	 * @param agentId agent ID
	 * @return 关联的标签列表
	 */
	public List<AgentTag> getTagsByAgentId(String agentId) {
	    // 查询关联关系，获取标签ID列表
	    List<String> tagIds = this.lambdaQuery()
	        .eq(AgentTagRelation::getAgentId, agentId)
	        .select(AgentTagRelation::getAgentTagId)
	        .list()
	        .stream()
	        .map(AgentTagRelation::getAgentTagId)
	        .distinct()
	        .collect(Collectors.toList());

	    if (tagIds.isEmpty()) {
	        return new ArrayList<>();
	    }

	    // 查询标签详细信息
	    return agentTagService.lambdaQuery()
	        .in(AgentTag::getAgentTagId, tagIds)
	        .list();
	}
	/**
	 * 批量根据agentId获取关联的标签信息（多个agentId）
	 *
	 * @param agentIds agent ID列表
	 * @return 关联标签的HashMap
	 */
	public Map<String, List<AgentTag>> getTagsByAgentIds(List<String> agentIds) {
		if (CollectionUtil.isEmpty(agentIds)) {
			return new HashMap<>();
		}
		// 查询关联关系，获取标签ID列表
		List<AgentTagRelation> relations = this.lambdaQuery()
						.in(AgentTagRelation::getAgentId, agentIds)
						.select(AgentTagRelation::getAgentId, AgentTagRelation::getAgentTagId)
						.list();

		if (relations.isEmpty()) {
			return new HashMap<>();
		}

		// 根据agentId分组
		Map<String, List<String>> agentTagIdsMap = relations.stream()
						.collect(Collectors.groupingBy(
										AgentTagRelation::getAgentId,
										Collectors.mapping(AgentTagRelation::getAgentTagId, Collectors.toList())
						));

		// 查询所有标签详细信息
		List<String> allTagIds = relations.stream()
						.map(AgentTagRelation::getAgentTagId)
						.distinct()
						.collect(Collectors.toList());

		List<AgentTag> allTags = agentTagService.lambdaQuery()
						.in(AgentTag::getAgentTagId, allTagIds)
						.list();

		// 构建返回结果
		Map<String, List<AgentTag>> result = new HashMap<>();
		agentTagIdsMap.forEach((agentId, tagIds) -> {
			List<AgentTag> tags = allTags.stream()
							.filter(tag -> tagIds.contains(tag.getAgentTagId()))
							.collect(Collectors.toList());
			result.put(agentId, tags);
		});

		return result;
	}

	/**
	 * 根据agentId删除关联的标签信息
	 */
	public void deleteByAgentId(String agentId) {
		this.lambdaUpdate().eq(AgentTagRelation::getAgentId, agentId).remove();
	}

}
