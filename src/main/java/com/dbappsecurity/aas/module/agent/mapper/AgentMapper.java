package com.dbappsecurity.aas.module.agent.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dbappsecurity.aas.module.agent.entity.Agent;
import com.dbappsecurity.aas.module.agent.entity.AgentUpgradeListQueryDTO;
import com.dbappsecurity.aas.module.agent.entity.AgentUpgradePageVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * Agent 记录 Mapper 接口
 *
 * @author spike.wang
 * @createTime 2023/10/17 00:43:00
 */
@Mapper
public interface AgentMapper extends BaseMapper<Agent> {

  /**
   * 获取AgentUpgradePageVO中的统计数值
   *
   * @return com.dbappsecurity.aas.module.agent.entity.AgentUpgradePageVO
   * @throws
   * @author stream.shen
   * @date 2023/11/8 22:24
  */
  AgentUpgradePageVO getAgentUpgradeVO(@Param("dto") AgentUpgradeListQueryDTO agentUpgradeListQueryDTO);

}
