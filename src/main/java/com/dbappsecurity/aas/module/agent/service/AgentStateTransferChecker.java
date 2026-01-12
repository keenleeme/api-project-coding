package com.dbappsecurity.aas.module.agent.service;

import com.dbappsecurity.aas.module.agent.entity.AgentStateEnum;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MultiValuedMap;
import org.apache.commons.collections4.multimap.HashSetValuedHashMap;

/**
 * Agent状态转移检查工具
 *
 * @author spike.wang
 * @ClassName AgentStateTransferChecker.java
 * @createTime 2023/10/30 16:42:00
 */
@Slf4j
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class AgentStateTransferChecker {

  /**
   * 采集数据过程中agent状态转移允许的对应关系。
   *
   * agent状态转移是个有向图，此map定义了采集数据过程中状态转移图的“边”，即可以由哪个状态转移到哪个状态。
   */
  private static final MultiValuedMap<AgentStateEnum, AgentStateEnum> AVAILABLE_STATE_MAPPING_SCAN = new HashSetValuedHashMap<>();

  static {
    //正常运行，可以到配置连接异常、数据连接异常、连接异常
    AVAILABLE_STATE_MAPPING_SCAN.put(AgentStateEnum.RUNNING, AgentStateEnum.LINK_ERROR);
    AVAILABLE_STATE_MAPPING_SCAN.put(AgentStateEnum.RUNNING, AgentStateEnum.DATA_LINK_ERROR);
    AVAILABLE_STATE_MAPPING_SCAN.put(AgentStateEnum.RUNNING, AgentStateEnum.LINK_ERROR);

    //配置连接异常，可以到正常运行、数据连接异常、连接异常
    AVAILABLE_STATE_MAPPING_SCAN.put(AgentStateEnum.CONFIG_LINK_ERROR, AgentStateEnum.RUNNING);
    AVAILABLE_STATE_MAPPING_SCAN.put(AgentStateEnum.CONFIG_LINK_ERROR, AgentStateEnum.DATA_LINK_ERROR);
    AVAILABLE_STATE_MAPPING_SCAN.put(AgentStateEnum.CONFIG_LINK_ERROR, AgentStateEnum.LINK_ERROR);

    //数据连接异常，可以到正常运行、配置连接异常、连接异常
    AVAILABLE_STATE_MAPPING_SCAN.put(AgentStateEnum.DATA_LINK_ERROR, AgentStateEnum.RUNNING);
    AVAILABLE_STATE_MAPPING_SCAN.put(AgentStateEnum.DATA_LINK_ERROR, AgentStateEnum.CONFIG_LINK_ERROR);
    AVAILABLE_STATE_MAPPING_SCAN.put(AgentStateEnum.DATA_LINK_ERROR, AgentStateEnum.LINK_ERROR);

    //连接异常，可以到正常运行、数据连接异常、配置连接异常
    AVAILABLE_STATE_MAPPING_SCAN.put(AgentStateEnum.LINK_ERROR, AgentStateEnum.RUNNING);
    AVAILABLE_STATE_MAPPING_SCAN.put(AgentStateEnum.LINK_ERROR, AgentStateEnum.DATA_LINK_ERROR);
    AVAILABLE_STATE_MAPPING_SCAN.put(AgentStateEnum.LINK_ERROR, AgentStateEnum.CONFIG_LINK_ERROR);

    //agent因CPU、内存、IO原因自动挂起，可以到连接异常
    AVAILABLE_STATE_MAPPING_SCAN.put(AgentStateEnum.SUSPENDED_DUE_TO_AGENT_CPU, AgentStateEnum.LINK_ERROR);
    AVAILABLE_STATE_MAPPING_SCAN.put(AgentStateEnum.SUSPENDED_DUE_TO_AGENT_MEM, AgentStateEnum.LINK_ERROR);
    AVAILABLE_STATE_MAPPING_SCAN.put(AgentStateEnum.SUSPENDED_DUE_TO_SYS_READ_IO, AgentStateEnum.LINK_ERROR);
    AVAILABLE_STATE_MAPPING_SCAN.put(AgentStateEnum.SUSPENDED_DUE_TO_SYS_WRITE_IO, AgentStateEnum.LINK_ERROR);
  }

  /**
   * 判断扫描Redis过程中是否允许进行这样的Agent状态转移
   *
   * @param fromState 从哪个状态
   * @param toState   更新到哪个状态
   *
   * @return boolean true - 此状态转移允许，false - 此状态转移不允许
   *
   * @author spike.wang
   * @date 2023/11/1 17:08
   */
  public static boolean canTransferStateByScan(AgentStateEnum fromState, AgentStateEnum toState) {
    return AVAILABLE_STATE_MAPPING_SCAN.containsMapping(fromState, toState);
  }


}
