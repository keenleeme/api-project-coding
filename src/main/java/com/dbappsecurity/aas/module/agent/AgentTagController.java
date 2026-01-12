package com.dbappsecurity.aas.module.agent;


import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.module.agent.entity.AgentTag;
import com.dbappsecurity.aas.module.agent.entity.AgentTagDeleteDTO;
import com.dbappsecurity.aas.module.agent.entity.AgentTagQueryVo;
import com.dbappsecurity.aas.module.agent.service.AgentTagService;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Agent标签 前端控制器
 *
 * @author spike.wang
 * @createTime 2025/05/20 15:18:00
 */
@RestController
@RequestMapping("/api/agentTag")
public class AgentTagController {

  /**
   * Agent标签 服务
   */
  private final AgentTagService agentTagService;

  public AgentTagController(AgentTagService agentTagService) {
    this.agentTagService = agentTagService;
  }

  @PostMapping
  @ApiLog("新增agent标签")
  public ApiResponse<AgentTag> insert(@RequestBody AgentTag agentTag) {
    return ApiResponse.success(agentTagService.addTag(agentTag));
  }

  @PutMapping
  @ApiLog("修改agent标签")
  public ApiResponse<AgentTag> update(@RequestBody AgentTag agentTag) {
    return ApiResponse.success(agentTagService.updateTag(agentTag));
  }

  @DeleteMapping
  @ApiLog("删除agent标签")
  public ApiResponse<ArrayList<AgentTag>> delete(@RequestBody AgentTagDeleteDTO agentTagId) {
    return ApiResponse.success(agentTagService.deleteTag(agentTagId));
  }

  @PostMapping("/list")
  @ApiLog("根据条件查询agent标签列表")
  public ApiResponse<Pages<AgentTag>> update(@RequestBody AgentTagQueryVo queryVo) {
    return ApiResponse.success(agentTagService.listTag(queryVo));
  }


}

