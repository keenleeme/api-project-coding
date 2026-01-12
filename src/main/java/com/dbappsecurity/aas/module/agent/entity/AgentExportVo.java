package com.dbappsecurity.aas.module.agent.entity;

import lombok.Data;

import java.io.Serializable;

@Data
public class AgentExportVo implements Serializable {

	/**
	 * 导出的文件在磁盘上的路径
	 *
	 */
	private String filePath;
}
