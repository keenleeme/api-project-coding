package com.dbappsecurity.aas.module.agent;

import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.module.agent.entity.Agent;
import com.dbappsecurity.aas.module.agent.entity.AgentClientStateDTO;
import com.dbappsecurity.aas.module.agent.entity.AgentSelfCheckResultDTO;
import com.dbappsecurity.aas.module.agent.entity.AgentStateReportDTO;
import com.dbappsecurity.aas.module.agent.service.AgentClientStateService;
import com.dbappsecurity.aas.module.agent.service.AgentSelfCheckService;
import com.dbappsecurity.aas.module.agent.service.AgentService;
import java.util.ArrayList;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * Agent客户端状态上报相关控制器
 *
 * @author spike.wang
 * @ClassName AgentClientStateController.java
 * @createTime 2023/10/19 10:16:00
 */
@RestController
public class AgentClientStateController {

  private final AgentClientStateService agentClientStateService;

  private final AgentSelfCheckService agentSelfCheckService;

  private final AgentService agentService;

  public AgentClientStateController(AgentClientStateService agentClientStateService,
      AgentSelfCheckService agentSelfCheckService, AgentService agentService) {
    this.agentClientStateService = agentClientStateService;
    this.agentSelfCheckService = agentSelfCheckService;
    this.agentService = agentService;
  }


  @PostMapping({"/api/agent/client/connect", "/audit/agent/online"})
  public ApiResponse<Pages<Agent>> connect(@RequestBody AgentClientStateDTO agentClientStateDTO) {
    return ApiResponse.success(this.agentClientStateService.connect(agentClientStateDTO));
  }

  @PostMapping("/audit/agent/selfCheckResult")
  public ApiResponse<Agent> reportAgentSelfCheckResult(@RequestBody AgentSelfCheckResultDTO agentSelfCheckResultDTO){
    return ApiResponse.success(this.agentSelfCheckService.reportAgentSelfCheckResult(agentSelfCheckResultDTO));
  }

  @PostMapping("/audit/agent/upgradeState")
  public ApiResponse<ArrayList<Agent>> reportAgentUpgradeState(@RequestBody AgentStateReportDTO agentStateReportDTO){
    return ApiResponse.success(this.agentService.reportAgentUpgradeState(agentStateReportDTO));
  }

}
