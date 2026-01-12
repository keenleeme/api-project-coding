package com.dbappsecurity.aas.module.agent.entity;

import com.dbappsecurity.aas.common.json.CommaStr2List;
import lombok.Data;

import java.util.List;

/**
 * agent标签查询条件
 *
 * @author: jinxiang.liao
 * @date: 2025/5/20
 *
 */
@Data
public class AgentTagQueryVo {
	/**
	 * 当前页
	 */
	private Integer currentPage;

	/**
	 * 页大小
	 */
	private Integer pageSize;

	/**
	 * agent标签id
	 */
	@CommaStr2List
	private List<String> agentTagId;

	/**
	 * agent标签名称(左右模糊查询)
	 */
	private String agentTagName;
}
