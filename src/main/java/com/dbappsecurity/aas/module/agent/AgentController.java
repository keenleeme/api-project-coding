package com.dbappsecurity.aas.module.agent;


import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.module.agent.entity.*;
import com.dbappsecurity.aas.module.agent.service.AgentCommandService;
import com.dbappsecurity.aas.module.agent.service.AgentMetricService;
import com.dbappsecurity.aas.module.agent.service.AgentSelfCheckService;
import com.dbappsecurity.aas.module.agent.service.AgentService;
import com.alibaba.fastjson.JSONObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Agent 记录 前端控制器
 *
 * @author spike.wang
 * @createTime 2023/10/17 00:43:00
 */
@RestController
@RequestMapping("/api/agent")
public class AgentController {

  /**
   * Agent 记录 服务
   */
  private final AgentService agentService;

  private final AgentCommandService agentCommandService;

  private final AgentMetricService agentMetricService;

  private final AgentSelfCheckService agentSelfCheckService;


  public AgentController(AgentService agentService, AgentCommandService agentCommandService,
      AgentMetricService agentMetricService, AgentSelfCheckService agentSelfCheckService) {
    this.agentService = agentService;
    this.agentCommandService = agentCommandService;
    this.agentMetricService = agentMetricService;
    this.agentSelfCheckService = agentSelfCheckService;
  }

  @ApiLog("获取Agent列表")
  @PostMapping("/list")
  public ApiResponse<Pages<Agent>> list(@RequestBody AgentQueryDTO agentQueryDTO) {
    return ApiResponse.success(this.agentService.listPages(agentQueryDTO));
  }

  /**
   * 获取Agent性能数据
   *
   * @param agentMetricQueryDTO
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.agent.entity.AgentMetricResultVO>
   * @throws
   * @author stream.shen
   * @date 2023/10/30 13:46
  */
  @ApiLog("获取Agent性能数据")
  @PostMapping("/metric")
  public ApiResponse<AgentMetricResultVO> metric(@RequestBody AgentMetricQueryDTO agentMetricQueryDTO){
    return ApiResponse.success(this.agentMetricService.metric(agentMetricQueryDTO));
  }

  /**
   * 根据ID获取Agent
   * 
   * @param agentId	
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.agent.entity.Agent>
   * @throws 
   * @author stream.shen
   * @date 2023/10/30 13:46 
  */
  @ApiLog("根据ID获取Agent")
  @GetMapping("/{agentId}")
  public ApiResponse<Agent> agentById(@PathVariable String agentId){
    return ApiResponse.success(this.agentService.agentById(agentId));
  }

  /**
   * 获取Agent最新的性能数据
   *
   * @param agentIds
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.agent.entity.AgentLatestMetricVO>
   * @throws
   * @author stream.shen
   * @date 2023/10/30 13:46
  */
  @ApiLog("获取Agent最新的性能数据")
  @GetMapping("/latestMetric")
  public ApiResponse<AgentLatestMetricVO> agentLatestMetric(@RequestParam("agentId") Set<Long> agentIds){
    return ApiResponse.success(this.agentMetricService.agentLatestMetric(agentIds));
  }

  /**
   * 获取Agent升级回退状态
   *
   * @param agentUpgradeListQueryDTO
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.agent.entity.AgentUpgradePageVO>
   * @throws
   * @author stream.shen
   * @date 2023/10/30 13:46
  */
  @ApiLog("获取Agent升级回退状态")
  @PostMapping("/upgrade/list")
  public ApiResponse<AgentUpgradePageVO> agentUpgradeList(@RequestBody AgentUpgradeListQueryDTO agentUpgradeListQueryDTO){
    return ApiResponse.success(this.agentService.agentUpgradeList(agentUpgradeListQueryDTO));
  }

  /**
   * 开始Agent升级回退命令
   *
   * @param agentUpgradeCmdDTO
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<com.dbappsecurity.aas.module.agent.entity.Agent>>
   * @throws
   * @author stream.shen
   * @date 2023/10/30 14:21
  */
  @ApiLog("开始Agent升级回退命令")
  @PutMapping("/upgradeCmd")
  public ApiResponse<ArrayList<Agent>> agentUpgradeCmd(@RequestBody AgentUpgradeCmdDTO agentUpgradeCmdDTO){
    return ApiResponse.success(this.agentCommandService.agentUpgradeCmd(agentUpgradeCmdDTO));
  }

  /**
   * 开始Agent状态控制命令
   *
   * @param agentStateCmdDTO
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<com.dbappsecurity.aas.module.agent.entity.Agent>>
   * @throws
   * @author stream.shen
   * @date 2023/10/30 14:12
  */
  @ApiLog("开始Agent状态控制命令")
  @PutMapping("/agentStateCmd")
  public ApiResponse<ArrayList<Agent>> agentStateCmd(@RequestBody AgentStateCmdDTO agentStateCmdDTO){
    return ApiResponse.success(this.agentCommandService.agentStateCmd(agentStateCmdDTO));
  }

  /**
   * 卸载或删除Agent
   * <br>
   * Agent状态是否为异常，只有异常的情况下（配置连接异常、数据连接异常、配置数据都异常）才能直接删
   *
   * @param dto
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<com.dbappsecurity.aas.module.agent.entity.Agent>>
   * @throws
   * @author stream.shen
   * @date 2023/10/30 19:32
  */
  @ApiLog("卸载或删除Agent")
  @DeleteMapping
  public ApiResponse<ArrayList<Agent>> agentDelete(@RequestBody AgentDelDTO dto){
    return ApiResponse.success(this.agentService.agentDelete(dto.getAgentId()));
  }

  /**
   * 修改Agent的配置文件
   *
   * @param agentConfigDTO
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<com.dbappsecurity.aas.module.agent.entity.Agent>>
   * @throws
   * @author stream.shen
   * @date 2023/10/30 19:49
  */
  @ApiLog("修改Agent的配置文件")
  @PostMapping("/config")
  public ApiResponse<ArrayList<Agent>> agentConfig(@RequestBody AgentConfigDTO agentConfigDTO){
    return ApiResponse.success(this.agentService.agentConfig(agentConfigDTO));
  }

  /**
   * 批量修改Agent的配置文件
   *
   * @param agentConfigsDTO
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<com.dbappsecurity.aas.module.agent.entity.Agent>>
   * @throws
   * @author stream.shen
   * @date 2023/11/14 13:59
  */
  @ApiLog("批量修改Agent的配置文件")
  @PostMapping("/configs")
  public ApiResponse<ArrayList<Agent>> agentConfigs(@RequestBody AgentConfigsDTO agentConfigsDTO){
    return ApiResponse.success(this.agentService.agentConfigs(agentConfigsDTO));
  }

  /**
   * 获取Agent自检结果
   * <br>
   * 前端在触发自检之后，定期调用此接口，当agentSelfCheckFinish为true则说明自检完成，把agentSelfCheckResult展示出来即可。
   *
   * @param agentId
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.agent.entity.AgentSelfCheckResultVO>
   * @throws
   * @author stream.shen
   * @date 2023/10/31 9:32
  */
  @ApiLog("获取Agent自检结果")
  @GetMapping("/{agentId}/selfCheck")
  public ApiResponse<AgentSelfCheckResultVO> getSelfCheck(@PathVariable("agentId") String agentId){
    return ApiResponse.success(this.agentSelfCheckService.getSelfCheck(agentId));
  }

  /**
   * Agent开始自检
   * <br>
   * 全局只允许同时自检一个agent
   * 
   * @param agentId	
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.agent.entity.Agent>
   * @throws 
   * @author stream.shen
   * @date 2023/10/31 9:37 
  */
  @ApiLog("Agent开始自检")
  @PutMapping("/{agentId}/selfCheck")
  public ApiResponse<Agent> createSelfCheck(@PathVariable("agentId") String agentId){
    return ApiResponse.success(this.agentSelfCheckService.createSelfCheck(agentId));
  }

  /**
   * 获取Agent默认配置信息
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.agent.entity.Agent>
   * @throws
   * @author stream.shen
   * @date 2023/12/6 11:33
  */
  @ApiLog("获取Agent默认配置信息")
  @GetMapping("/config/default")
  public ApiResponse<Agent> agentDefaultConfig(){
    return  ApiResponse.success(this.agentService.agentDefaultConfig());
  }

  /**
   * 批量删除agent标签
   *
   */
  @ApiLog("批量删除agent标签")
  @DeleteMapping("/tagRelation")
  public ApiResponse<ArrayList<Agent>> deleteAgentTagRelation(@RequestBody AgentTagRelationDTO agentTagRelationDTO){
    return ApiResponse.success(this.agentService.deleteAgentTagRelation(agentTagRelationDTO));
  }
  /**
   * 批量创建agent标签
   *
   */
  @ApiLog("批量创建agent标签")
  @PostMapping("/tagRelation")
  public ApiResponse<ArrayList<Agent>> createAgentTagRelation(@RequestBody AgentTagRelationDTO agentTagRelationDTO){
    return ApiResponse.success(this.agentService.createAgentTagRelation(agentTagRelationDTO));
  }

  /**
   * 导出Agent列表
   *
   */
  @ApiLog("Agent列表导出")
  @PostMapping("/export")
  public ApiResponse<JSONObject> exportAgent(@RequestBody AgentQueryDTO query) {
    return ApiResponse.success(this.agentService.exportAgent(query));
  }

  @ApiLog("覆盖Agent与标签的关联关系")
  @PutMapping("/tagRelation")
  public ApiResponse<ArrayList<Agent>> modifyAgentTagRelation(@RequestBody AgentTagRelationDTO agentTagRelationDTO){
    return ApiResponse.success(this.agentService.coverAgentTagRelation(agentTagRelationDTO));
  }
}
