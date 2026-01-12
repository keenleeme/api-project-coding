package com.dbappsecurity.aas.module.agent.entity;

import com.dbappsecurity.aas.common.json.CommaStr2List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AgentTagRelationDTO {
	/**
	 * Agent的Id
	 */
	@CommaStr2List
	List<String> agentId;

	/**
	 * Tag的Id
	 */
	@CommaStr2List
	List<String> agentTagId;
}
