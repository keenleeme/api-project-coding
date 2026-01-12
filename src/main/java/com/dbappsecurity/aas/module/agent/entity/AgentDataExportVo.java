package com.dbappsecurity.aas.module.agent.entity;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Data
@Accessors(chain = true)
public class AgentDataExportVo implements Serializable {

	/**
	 * Agent IP
	 */
	private String agentIp;

	/**
	 * 标签信息
	 */
	private String agentTagName;

	/**
	 * Agent状态
	 */
	private String agentClientState;

	/**
	 * 终端版本
	 */
	private String agentVersion;

	/**
	 * 操作系统
	 */
	private String agentSystemType;

	/**
	 * 安装时间
	 */
	private String createTime;
}
