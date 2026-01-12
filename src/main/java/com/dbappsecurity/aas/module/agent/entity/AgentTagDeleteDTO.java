package com.dbappsecurity.aas.module.agent.entity;

import com.dbappsecurity.aas.common.json.CommaStr2List;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

@Data
@Accessors(chain = true)
public class AgentTagDeleteDTO {
	@CommaStr2List
	private List<String> agentTagId;
}
