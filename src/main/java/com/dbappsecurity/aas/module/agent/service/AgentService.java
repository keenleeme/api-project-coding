package com.dbappsecurity.aas.module.agent.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.date.DateUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.PageDTO;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.config.AgentAppConfig;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.agent.entity.*;
import com.dbappsecurity.aas.module.agent.mapper.AgentMapper;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Agent 记录对象的基础操作服务类
 *
 * @author spike.wang
 * @createTime 2023/10/17 00:43:00
 */
@Slf4j
@Service
public class AgentService extends ServiceImpl<AgentMapper, Agent> {

  private final AgentAppConfig agentAppConfig;

  private final AgentKafkaMessageSendAdapter agentKafkaMessageSendAdapter;

  private final AgentTagRelationService agentTagRelationService;

	private final AppConfig appConfig;

  public AgentService(AppConfig appConfig, AgentKafkaMessageSendAdapter agentKafkaMessageSendAdapter, AgentTagRelationService agentTagRelationService) {
    this.agentAppConfig = appConfig.getAgent();
    this.agentKafkaMessageSendAdapter = agentKafkaMessageSendAdapter;
    this.agentTagRelationService = agentTagRelationService;
		this.appConfig = appConfig;
	}

  /**
   * 根据Agent IP列表获取已有的Agent或生成新的Agent。只有Agent上线时才会调用此方法，且只有Agent第一次上线时才会生成新的Agent记录。
   * 生成新的Agent记录只有这一处，且此处是个低频逻辑，加synchronized可以最简单的方式避免多线程插入问题。
   *
   * @param agentIpList Agent的IP列表
   *
   * @return java.util.List<com.dbappsecurity.aas.module.agent.entity.Agent> 查询到的或者创建出的Agent列表
   *
   * @author spike.wang
   * @date 2023/10/20 0:10
   */
  @Transactional(rollbackFor = Exception.class)
  public synchronized List<Agent> getOrCreateAgent(List<String> agentIpList) {
    if (CollUtil.isEmpty(agentIpList)) {
      return Collections.emptyList();
    }

    QueryWrapper<Agent> queryWrapper = new QueryWrapper<Agent>()
        .in(Agent.AGENT_IP, agentIpList);
    List<Agent> existingAgentList = this.list(queryWrapper);

    // 根据Agent IP找出已存在的Agent列表
    List<String> existingAgentIpList = existingAgentList.stream()
        .map(Agent::getAgentIp)
        .collect(Collectors.toList());

    //找出查询条件中存在，但数据库中不存在的agent ip列表
    List<String> notExistIpList = CollUtil.subtractToList(agentIpList, existingAgentIpList);
    List<Agent> newAgentList = notExistIpList.stream()
        .map(this::createAgent)
        .collect(Collectors.toList());

    return CollUtil.unionAll(existingAgentList, newAgentList);
  }


  private Agent createAgent(String agentIp) {
    String defaultConfigPath = this.agentAppConfig.getDefaultConfigPath();
    //Agent默认配置文件不缓存，当现场需要修改默认配置时，无需考虑缓存刷新的问题，即可对新的Agent生效
    String defaultConfig = FileUtil.readUtf8String(defaultConfigPath);

    Agent agent = new Agent()
        .setAgentIp(agentIp)
        .setAgentConfig(defaultConfig);

    this.save(agent);
    log.info("已创建新的Agent，IP为：{}，ID为：{}", agent.getAgentIp(), agent.getAgentId());

    return agent;
  }

  public Pages<Agent> listPages(AgentQueryDTO agentQueryDTO) {
    QueryWrapper<Agent> queryWrapper = new QueryWrapper<Agent>()
        .in(CollUtil.isNotEmpty(agentQueryDTO.getAgentId()), Agent.AGENT_ID, agentQueryDTO.getAgentId())
        .in(CollUtil.isNotEmpty(agentQueryDTO.getAgentState()), Agent.AGENT_CLIENT_STATE, agentQueryDTO.getAgentState())
        .in(CollUtil.isNotEmpty(agentQueryDTO.getAgentUpgradeState()), Agent.AGENT_UPGRADE_STATE,
            agentQueryDTO.getAgentUpgradeState())
        .in(CollUtil.isNotEmpty(agentQueryDTO.getAgentVersion()), Agent.AGENT_VERSION, agentQueryDTO.getAgentVersion())
        .in(CollUtil.isNotEmpty(agentQueryDTO.getAgentSystemType()), Agent.AGENT_SYSTEM_TYPE,
            agentQueryDTO.getAgentSystemType())
        .and(CollUtil.isNotEmpty(agentQueryDTO.getAgentIp()),agentQueryWrapper -> {
          for (String s : agentQueryDTO.getAgentIp()) {
            agentQueryWrapper.or().like(Agent.AGENT_IP,s);
          }
        });

    PageDTO<Agent> agentPageDTO = agentQueryDTO.getPages().toMpPage(Agent.class);

    PageDTO<Agent> resultPage = this.page(agentPageDTO, queryWrapper);
		List<String> agents = resultPage.getRecords().stream().map(Agent::getAgentId).toList();
		Map<String, List<AgentTag>> agentTagMap = agentTagRelationService.getTagsByAgentIds(agents);
		resultPage.getRecords().forEach(agent -> {
			agent.setAgentTags(agentTagMap.getOrDefault(agent.getAgentId(), Collections.emptyList()));
		});
		if (CollUtil.isNotEmpty(agentQueryDTO.getAgentTagId())) {
			resultPage.getRecords().removeIf(agent -> {
				List<AgentTag> tags = agent.getAgentTags();
				return tags == null || tags.stream().noneMatch(tag -> agentQueryDTO.getAgentTagId().contains(tag.getAgentTagId()));
			});
      resultPage.setTotal(resultPage.getRecords().size());
		}

    return Pages.fromMpPage(resultPage);
  }


  /**
   * 列出所有Agent的基础信息，用于扫描Redis
   *
   * @return java.util.List<com.dbappsecurity.aas.module.agent.entity.Agent> 列出的Agent基础信息
   *
   * @author spike.wang
   * @date 2023/11/1 17:04
   */
  public List<Agent> listAgentWithBasic() {
    QueryWrapper<Agent> queryWrapper = new QueryWrapper<Agent>()
        .select(Agent.AGENT_ID, Agent.AGENT_IP, Agent.AGENT_CLIENT_STATE,
            Agent.AGENT_VERSION, Agent.AGENT_SYSTEM_TYPE,
            Agent.AGENT_LAST_CONTROL_TIME);

    return this.list(queryWrapper);
  }

  /**
   * 更新Agent的基础信息。从Redis中扫描到Agent的版本号和操作系统类型，并更新到表中
   *
   * @param agent 字段已经更新过的Agent信息
   *
   * @author spike.wang
   * @date 2023/11/1 17:01
   */
  public void updateBasicInfo(Agent agent) {
    UpdateWrapper<Agent> updateWrapper = new UpdateWrapper<>();
    updateWrapper.set(Agent.AGENT_VERSION, agent.getAgentVersion())
        .set(Agent.AGENT_SYSTEM_TYPE, agent.getAgentSystemType())
        .set(Agent.UPDATE_TIME, LocalDateTime.now())
        .eq(Agent.AGENT_ID, agent.getAgentId());
    boolean updateSuccess = this.update(updateWrapper);
    if (updateSuccess) {
      log.info("Agent {}已更新版本号{}和操作系统类型{}", agent.getAgentId(), agent.getAgentVersion(), agent.getAgentSystemType());
    }
  }


  /**
   * 根据扫描结果更新Agent状态
   *
   * @param agent    正在更新的Agent。状态字段尚未更新
   * @param newState 要更新成的新状态
   *
   * @author spike.wang
   * @date 2023/11/1 17:02
   */
  public void updateStateFromScan(Agent agent, AgentStateEnum newState) {
    UpdateWrapper<Agent> agentUpdateWrapper = new UpdateWrapper<>();
    AgentStateEnum oldState = agent.getAgentClientState();
    agentUpdateWrapper.set(Agent.AGENT_CLIENT_STATE, newState)
        .set(Agent.UPDATE_TIME, LocalDateTime.now())
        .eq(Agent.AGENT_ID, agent.getAgentId())
        .eq(Agent.AGENT_CLIENT_STATE, oldState);
    log.debug("准备更新agent {} 的状态，由{}更新为{}", agent.getAgentId(), oldState, newState);
    boolean updateSuccess = this.update(agentUpdateWrapper);
    if (updateSuccess) {
      log.info("Agent {} 的状态已由{}自动更新为{}", agent.getAgentId(), oldState, newState);
    }
  }

  /**
   * 根据ID获取Agent
   *
   * @return com.dbappsecurity.aas.module.agent.entity.Agent
   *
   * @author stream.shen
   * @date 2023/10/30 13:47
   */
  public Agent agentById(String agentId) {
    Agent agent = this.getBaseMapper().selectById(agentId);
    if (ObjectUtil.isNull(agent)) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_ERROR, "1");
    } else {
      return agent;
    }
  }

  /**
   * 获取Agent升级回退状态
   *
   * @return com.dbappsecurity.aas.module.agent.entity.AgentUpgradePageVO
   *
   * @author stream.shen
   * @date 2023/10/30 13:45
   */
  public AgentUpgradePageVO agentUpgradeList(AgentUpgradeListQueryDTO agentUpgradeListQueryDTO) {
    AgentUpgradePageVO vo = this.getBaseMapper().getAgentUpgradeVO(agentUpgradeListQueryDTO);
    if(ObjectUtil.isNull(vo)){
      vo = new AgentUpgradePageVO()
          .setAgentUpgradeInProgressCount(0L)
          .setAgentUpgradeSuccessCount(0L)
          .setAgentUpgradeFailedCount(0L)
          .setAgentRollbackInProgressCount(0L)
          .setAgentRollbackSuccessCount(0L)
          .setAgentRollbackFailedCount(0L)
          .setPages(Pages.emptyPage());
    }else {
      Wrapper<Agent> pageWrapper = new LambdaQueryChainWrapper<>(this.getBaseMapper())
          .in(CollectionUtil.isNotEmpty(agentUpgradeListQueryDTO.getAgentUpgradeState())
              , Agent::getAgentUpgradeState, agentUpgradeListQueryDTO.getAgentUpgradeState())
          .in(CollectionUtil.isNotEmpty(agentUpgradeListQueryDTO.getAgentId())
              , Agent::getAgentId, agentUpgradeListQueryDTO.getAgentId())
          .and(CollUtil.isNotEmpty(agentUpgradeListQueryDTO.getAgentIp()),agentQueryWrapper -> {
            for (String s : agentUpgradeListQueryDTO.getAgentIp()) {
              agentQueryWrapper.or().like(Agent::getAgentIp,s);
            }
          }).getWrapper();

			Pages<Agent> pages = Pages.fromMpPage(this.page(agentUpgradeListQueryDTO.getPages().toMpPage(), pageWrapper));
			Map<String, List<AgentTag>> agentTagsMap = agentTagRelationService.getTagsByAgentIds(pages.getData().stream().map(Agent::getAgentId).collect(Collectors.toList()));
			pages.getData().forEach(agent -> {
				agent.setAgentTags(agentTagsMap.get(agent.getAgentId()));
							});
			vo.setPages(pages);
    }
    return vo;
  }

  /**
   * 卸载或删除Agent
   * <br>
   * <ul>
   *   <li>前端调用 Java 接口</li>
   *   <li>Java 检查 Agent 状态是否为异常，异常情况下不允许卸载</li>
   *   <li>Java 把 Agent 标记为卸载，发送 Kafka 通知</li>
   *   <li>Agent 服务端给客户端发送卸载指令</li>
   *   <li>Java 从 pg 中删除Agent</li>
   * </ul>
   *
   * <ul>
   *   <li>前端调用 Java 接口</li>
   *   <li>Java 检查 Agent 状态是否为异常，只有异常的情况下(配置连接异常、数据连接异常、配置数据异常)才能直接删，其他情况下不允许直接删</li>
   *   <li>Java 从 pg 中删除Agent</li>
   * </ul>
   *
   *
   * Agent状态是否为异常，只有异常的情况下（配置连接异常、数据连接异常、配置数据都异常）才能直接删
   *
   * @param agentIds
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.agent.entity.Agent>
   * @throws
   * @author stream.shen
   * @date 2023/10/30 19:35
  */
  public ArrayList<Agent> agentDelete(Collection<Long> agentIds){
    if(CollectionUtil.isEmpty(agentIds)){
      return new ArrayList<>();
    }

    List<Agent> agents = new LambdaQueryChainWrapper<>(this.getBaseMapper())
        .in(Agent::getAgentId,agentIds)
        .list();

    if(CollectionUtil.isEmpty(agents)){
      return new ArrayList<>();
    }

		Map<String, List<AgentTag>> agentTagMap = agentTagRelationService.getTagsByAgentIds(agents.stream().map(Agent::getAgentId).collect(Collectors.toList()));
		agents.forEach(agent -> {
			agent.setAgentTags(agentTagMap.get(agent.getAgentId()));
			agentTagRelationService.deleteByAgentId(agent.getAgentId());
		});

    ArrayList<Agent> kafkaSends = new ArrayList<>();
    for (Agent agent : agents) {
      if(!agent.getAgentClientState().isAgentStateError()){
        //将Agent标记为卸载 加入到集合中 等待kafka发送
        kafkaSends.add(agent.setAgentClientState(AgentStateEnum.UNINSTALLED));
      }else {
        log.info("Agent-{}-{}状态为{}属于异常情况，不允许卸载",agent.getAgentId(),agent.getAgentIp(),agent.getAgentClientState().getStateName());
      }
    }
    if(CollectionUtil.isNotEmpty(kafkaSends)){
      //发送需要进行卸载的Agent数据到Kafka
      this.agentKafkaMessageSendAdapter.sendUpdateMessages(kafkaSends,false);
    }

    //删除PG中的Agent
    this.removeBatchByIds(agentIds);

    return CollectionUtil.newArrayList(agents);
  }

  /**
   * 修改Agent的配置文件
   *
   * @param agentConfigDTO
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.agent.entity.Agent>
   * @throws
   * @author stream.shen
   * @date 2023/10/30 19:50
  */
  public ArrayList<Agent> agentConfig(AgentConfigDTO agentConfigDTO){
    if(CollectionUtil.isNotEmpty(agentConfigDTO.getAgentId())){
      new LambdaUpdateChainWrapper<>(this.getBaseMapper())
          .in(Agent::getAgentId,agentConfigDTO.getAgentId())
          .update(
              new Agent()
                  .setAgentConfig(agentConfigDTO.getAgentConfig())
                  //记录控制命令时间，屏蔽一定时间内agent的状态基于扫描结果的自动变化
                  .setAgentLastControlTime(LocalDateTime.now())
          );
      List<Agent> agents = new LambdaQueryChainWrapper<>(this.getBaseMapper())
          .in(Agent::getAgentId,agentConfigDTO.getAgentId())
          .list();
			Map<String, List<AgentTag>> agentTagMap = agentTagRelationService.getTagsByAgentIds(agents.stream().map(Agent::getAgentId).collect(Collectors.toList()));
			agents.forEach(agent -> {
				agent.setAgentTags(agentTagMap.get(agent.getAgentId()));
			});
      this.agentKafkaMessageSendAdapter.sendUpdateMessages(agents,true);
      return CollectionUtil.newArrayList(agents);
    }else {
      return new ArrayList<>();
    }
  }

  /**
   * 批量修改Agent的配置文件
   *
   * @param agentConfigsDTO
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.agent.entity.Agent>
   * @throws
   * @author stream.shen
   * @date 2023/11/14 14:01
  */
  @Transactional(rollbackFor = Exception.class)
  public ArrayList<Agent> agentConfigs(AgentConfigsDTO agentConfigsDTO){
    if(CollectionUtil.isNotEmpty(agentConfigsDTO.getAgentConfigs())){
      this.updateBatchById(agentConfigsDTO.getAgentConfigs());
      List<Agent> agents = this.listByIds(agentConfigsDTO.getAgentConfigs().stream().map(Agent::getAgentId).collect(Collectors.toList()));
			Map<String, List<AgentTag>> agentTagMap = agentTagRelationService.getTagsByAgentIds(agents.stream().map(Agent::getAgentId).collect(Collectors.toList()));
			agents.forEach(agent -> {
				agent.setAgentTags(agentTagMap.get(agent.getAgentId()));
			});
			this.agentKafkaMessageSendAdapter.sendUpdateMessages(agents,true);
      return CollectionUtil.newArrayList(agents);
    }else {
      return new ArrayList<>();
    }
  }

  /**
   * 更新Agent升级回退状态
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.agent.entity.Agent>
   * @throws
   * @author stream.shen
   * @date 2023/11/10 11:11
  */
  public ArrayList<Agent> reportAgentUpgradeState(AgentStateReportDTO agentStateReportDTO){
    List<String> agentIps = agentStateReportDTO.getAgentIp();
    if(CollectionUtil.isEmpty(agentIps)){
      throw ServiceExceptionUtil.buildException(ExceptionEnum.AGENT_PARAM_ERROR,"1","agentIp");
    }

    if(agentStateReportDTO.getUpgradeState() == null){
      throw ServiceExceptionUtil.buildException(ExceptionEnum.AGENT_PARAM_ERROR,"1","upgradeState");
    }

    Optional<AgentUpgradeStateEnum> upgradeStateEnumOptional = AgentUpgradeStateEnum.getByStateCode(agentStateReportDTO.getUpgradeState());

    if(upgradeStateEnumOptional.isEmpty()){
      throw ServiceExceptionUtil.buildException(ExceptionEnum.AGENT_PARAM_ERROR,"2","upgradeState");
    }

    List<Agent> agents = new LambdaQueryChainWrapper<>(this.getBaseMapper())
        .in(Agent::getAgentIp,agentIps)
        .list();
    if(CollectionUtil.isNotEmpty(agentIps)){
      for (Agent agent : agents) {
        agent.setAgentUpgradeState(upgradeStateEnumOptional.get());
      }
      this.updateBatchById(agents);
    }
    return CollectionUtil.newArrayList(agents);
  }

  /**
   * 获取Agent默认配置信息
   *
   * @return com.dbappsecurity.aas.module.agent.entity.Agent
   * @throws
   * @author stream.shen
   * @date 2023/12/6 11:33
   */
  public Agent agentDefaultConfig(){
    String defaultConfigPath = this.agentAppConfig.getDefaultConfigPath();
    //Agent默认配置文件不缓存，当现场需要修改默认配置时，无需考虑缓存刷新的问题，即可对新的Agent生效
    String defaultConfig = FileUtil.readUtf8String(defaultConfigPath);
    return new Agent().setAgentConfig(defaultConfig);
  }

	/**
	   * 删除agent标签关联关系
	   *
	   * @param agentTagRelationDTO 要删除的agent ID列表
	   *
	   * @return ArrayList<AgentTagRelationVo> 返回更新后的关联关系列表
	   */
	  public ArrayList<Agent> deleteAgentTagRelation(AgentTagRelationDTO agentTagRelationDTO) {
			List<String> agentIds= agentTagRelationDTO.getAgentId();
			List<String> agentTagIds = agentTagRelationDTO.getAgentTagId();
			// 检查参数是否为空
			if (CollUtil.isEmpty(agentIds) || CollUtil.isEmpty(agentTagIds)) {
				return new ArrayList<>();
			}
			// 批量删除
			agentTagRelationService.remove(new QueryWrapper<AgentTagRelation>()
							.in(AgentTagRelation.AGENT_ID, agentIds)
							.in(AgentTagRelation.AGENT_TAG_ID, agentTagIds));

    // 为每个agentId构建关联关系并返回
    return agentIds.stream()
          .distinct()
          .map(this::buildAgent)
          .collect(Collectors.toCollection(ArrayList::new));
	  }

	  /**
	   * 创建agent标签关联关系
	   *
	   * @param agentTagRelationDTO 包含要添加的agent ID列表和标签ID列表
	   * @return AgentTagRelationVo 返回更新后的关联关系
	   */
	  public ArrayList<Agent> createAgentTagRelation(AgentTagRelationDTO agentTagRelationDTO) {
			List<String> agentIds = agentTagRelationDTO.getAgentId();
			List<String> agentTagIds = agentTagRelationDTO.getAgentTagId();

			if (CollUtil.isEmpty(agentIds) || CollUtil.isEmpty(agentTagIds)) {
				return new ArrayList<>();
			}

	    // 构建新的关联关系
	    List<AgentTagRelation> agentTagRelationList = new ArrayList<>();
			// tag数量超标队列
			List<String> overLimitAgentIds = new ArrayList<>();

	    for (String agentId: agentTagRelationDTO.getAgentId()) {

	      // 获取已存在的标签
				Set<String> existingTagIds = agentTagRelationService.getTagsByAgentId(agentId).stream()
								.map(AgentTag::getAgentTagId)
								.collect(Collectors.toSet());
				Set<String> newTagIds = new HashSet<>(agentTagIds);

				// 检查标签数量
				int allTagCount = existingTagIds.size() + newTagIds.size();
				Set<String> repeatTags = new HashSet<>(existingTagIds);
				repeatTags.retainAll(newTagIds);

				if (allTagCount-repeatTags.size() > 10){
					overLimitAgentIds.add(agentId);
				}else {
					// 创建新的关联关系
					for (String tagId : agentTagIds) {
						if (!existingTagIds.contains(tagId)){
							AgentTagRelation agentTagRelation = new AgentTagRelation()
											.setAgentId(agentId)
											.setAgentTagId(tagId);
							agentTagRelationList.add(agentTagRelation);
						}
					}
				}
	    }
	    return this.checkAndSaveTagRelation(agentTagRelationList, agentTagRelationDTO.getAgentId(), overLimitAgentIds, false);
	  }

	/**
	 * 构建返回的Agent对象
	 * @param agentId agent id
	 * @return agent与tag关系
	 */
	private Agent buildAgent(String agentId) {
	    // 查询Agent信息
	    Agent agent = this.lambdaQuery()
	        .eq(Agent::getAgentId, agentId)
	        .one();

	    // 查询关联的标签列表
	    List<AgentTag> agentTags = agentTagRelationService.getTagsByAgentId(agentId);

	    // 构建返回对象
	    return agent.setAgentTags(agentTags);
	  }

	/**
	 * 导出agent
	 *
	 * @param queryModel 查询条件
	 * @return 下载地址
	 */
	public JSONObject exportAgent(AgentQueryDTO queryModel) {
		String exportTemplatePath ;
		String exportResultPath = "";

		try{
			exportTemplatePath =
							appConfig.getExcelTemplateFilePath() + StringPool.SLASH + appConfig.getExcelTemplateAgentTagRelationName();

			exportResultPath = appConfig.getExcelExportDir() + "Agent清单" + DateUtil.format(new Date(),"_yyyyMMdd_HHmm_ss_SSS")
							+ ".xlsx";
			// 路径处理
			if (FileUtil.exist(exportResultPath) || FileUtil.isDirectory(exportResultPath)) {
				log.warn("查询不到用于导出Agent清单险的Excel模板文件：{}", exportTemplatePath);
				throw ServiceExceptionUtil.buildException(ExceptionEnum.EXCEL_EXPORT_ERROR, "0",
								"查询不到用于导出行为风险的Excel模板文件，请联系管理员配置");
			}
			FileUtil.mkParentDirs(exportResultPath);

			//数据库查询
			queryModel.getPages().setCurrentPage(-1L).setPageSize(-1L);
			Pages<Agent> exportAgent= listPages(queryModel);
			List<AgentDataExportVo> agentTagRelationVoList = exportAgent.getData().stream().
							map(agent -> new AgentDataExportVo().
											setAgentIp(agent.getAgentIp()).
											setAgentClientState(agent.getAgentClientState().getDescription()).
											setAgentTagName(agent.getAgentTags().isEmpty()?
															"":agent.getAgentTags().stream().
															map(AgentTag::getAgentTagName).
															collect(Collectors.joining("，"))).
											setAgentVersion(agent.getAgentVersion()).
											setAgentSystemType(agent.getAgentSystemType().getSystemName()).
											setCreateTime(agent.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")))
							).toList();

			EasyExcel.write(exportResultPath).withTemplate(exportTemplatePath).sheet(0,"Agent清单").doFill(agentTagRelationVoList);
			JSONObject jsonObject = new JSONObject();
			jsonObject.put("downloadFilePath", exportResultPath);
			return jsonObject;
		}catch (Exception e){
			log.error("导出Agent清单失败", e);
			FileUtil.del(exportResultPath);
			throw ServiceExceptionUtil.buildException(ExceptionEnum.EXCEL_EXPORT_ERROR, (Object) e.getMessage());
		}
	}

	/**
	 * 覆盖标签
	 *
	 * @param agentTagRelationDTO 查询条件
	 * @return
	 */

	public ArrayList<Agent> coverAgentTagRelation(AgentTagRelationDTO agentTagRelationDTO) {
		List<String> agentIds = agentTagRelationDTO.getAgentId();
		List<String> tags = agentTagRelationDTO.getAgentTagId();

		// 构建待处理的新关联关系
		List<AgentTagRelation> agentTagRelationList = new ArrayList<>();
		// tag数量超标队列
		List<String> overLimitAgentIds = new ArrayList<>();

		for (String agentId : agentIds) {
			if (tags.size() > 10) {
				overLimitAgentIds.add(agentId);
			}else {
				for (String tagId : tags) {
					AgentTagRelation agentTagRelation = new AgentTagRelation()
									.setAgentId(agentId)
									.setAgentTagId(tagId);
					agentTagRelationList.add(agentTagRelation);
				}
			}
		}

		return this.checkAndSaveTagRelation(agentTagRelationList, agentTagRelationDTO.getAgentId(), overLimitAgentIds, true);
	}

	/**
	 * 检查tag是否超过限制，不超过限制则保存
	 *
	 * @param agentTagRelationList agent与tag对应关系
	 * @param agentIds agentId集合
	 * @param overLimitAgentIds 超过限制agent id列表
	 * @param isCover 针对覆盖操作，true为覆盖，false为新增
	 * @return ArrayList<Agent>
	 */
	private ArrayList<Agent> checkAndSaveTagRelation(List<AgentTagRelation> agentTagRelationList, List<String> agentIds, List<String> overLimitAgentIds, boolean isCover) {
		// 检查是否有Agent超出标签数量限制
		if (!overLimitAgentIds.isEmpty()) {
			List<String> agentIps = this.listByIds(overLimitAgentIds).stream()
							.map(Agent::getAgentIp)
							.collect(Collectors.toList());

			throw ServiceExceptionUtil.buildException(
							ExceptionEnum.AGENT_TAG_CAN_NOT_MORE_THAN_TEN, (Object) String.join("、", agentIps)
			);
		}else {

			// 批量删除旧关联关系
			if (isCover) {
				agentTagRelationService.remove(new QueryWrapper<AgentTagRelation>()
								.in(AgentTagRelation.AGENT_ID, agentIds));
			}

			// 批量保存新的关联关系
			if (CollUtil.isNotEmpty(agentTagRelationList)) {
				agentTagRelationService.saveBatch(agentTagRelationList);
			}
		}

		// 返回更新后的关联关系
		return agentIds.stream()
						.distinct()
						.map(this::buildAgent)
						.collect(Collectors.toCollection(ArrayList::new));

	}

}
