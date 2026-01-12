package com.dbappsecurity.aas.module.api.type.mark.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.dbappsecurity.aas.common.enums.SourceEnum;
import com.dbappsecurity.aas.module.api.type.mark.entity.ApiTypeMarkRule;
import com.dbappsecurity.aas.module.api.type.mark.mapper.ApiTypeMarkRuleMapper;
import com.dbappsecurity.aas.module.dispatch.service.PolicyCheckRuleConfigHandler.PolicyRuleExpressionConfig;
import com.dbappsecurity.aas.module.resources.entity.enums.EnableStatusEnum;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock.ReadLock;
import java.util.concurrent.locks.ReentrantReadWriteLock.WriteLock;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.set.ListOrderedSet;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * API类型打标规则图结构处理器
 *
 * @author stream.shen
 * @ClassName ApiTypeMarkGraphHandler.java
 * @createTime 2024/1/19 11:00:00
 */
@Slf4j
@Component
public class ApiTypeMarkGraphHandler {
  /**
   * 对外数据接口缓存名称
   */
  public static final String LOAD_GRAPH_MAP_CACHE = "loadGraphMapCache";
  /**
   * 所有API类型打标规则形成的图结构
   */
  private final Map<String, GraphNode> graphMap;

  /**
   * 当前处理器的读锁
   */
  private final ReadLock readLock;

  /**
   * 当前处理器的写锁
   */
  private final WriteLock writeLock;

  private final ApiTypeMarkRuleMapper apiTypeMarkRuleMapper;

  public ApiTypeMarkGraphHandler(ApiTypeMarkRuleMapper apiTypeMarkRuleMapper) {
    this.apiTypeMarkRuleMapper = apiTypeMarkRuleMapper;
    this.graphMap = new HashMap<>();
    ReentrantReadWriteLock readWriteLock = new ReentrantReadWriteLock();
    this.readLock = readWriteLock.readLock();
    this.writeLock = readWriteLock.writeLock();
  }

  /**
   * 初始化所有API类型打标规则形成的图结构
   *
   * @return void
   *
   * @author stream.shen
   * @date 2024/1/19 11:10
   */
  @EventListener(ApplicationStartedEvent.class)
  @CacheEvict(value = LOAD_GRAPH_MAP_CACHE, allEntries = true)
  public void loadGraphMap() {
    try {
      this.acquireWriteLock();
      this.graphMap.clear();
      List<ApiTypeMarkRule> apiTypeMarkRuleList = new LambdaQueryChainWrapper<>(apiTypeMarkRuleMapper)
          .select(ApiTypeMarkRule::getApiTypeMarkRuleId, ApiTypeMarkRule::getApiTypeMarkRuleConfig,ApiTypeMarkRule::getApiTypeMarkRuleName)
          .list();
      for (ApiTypeMarkRule rule : apiTypeMarkRuleList) {
        this.add(rule.getApiTypeMarkRuleConfig(), rule.getApiTypeMarkRuleId(),rule.getApiTypeMarkRuleName());
      }
      log.info("API类型打标规则图结构处理-当前图结构为：{}", JSONObject.toJSONString(this.graphMap));
    }catch (Exception e){
      log.error("API类型打标规则图结构处理-全量初始化所有API类型打标规则形成的图结构异常:{}", e.getMessage(),e);
    }finally {
      this.releaseWriteLock();
    }
  }

  /**
   * 校验入参是否会导致图出现环
   *
   * @param config            API类型打标规则配置
   * @param apiTypeMarkRuleId API类型打标规则主键ID
   *
   * @return java.util.List<java.lang.String> 入参会导致的环情况集合
   *
   * @author stream.shen
   * @date 2024/1/23 11:18
   */
  @Cacheable(value = LOAD_GRAPH_MAP_CACHE, key = "#root.args")
  public List<String> check(String config, String apiTypeMarkRuleId) {
    List<String> apiTypeMarkRuleNames = new ArrayList<>();
    try {
      this.acquireReadLock();
      PolicyRuleExpressionConfig policyRuleExpressionConfig = JSON.parseObject(config,
          PolicyRuleExpressionConfig.class);
      Set<String> idsFromConfig = new HashSet<>();
      this.recursiveGetIds(idsFromConfig, policyRuleExpressionConfig);
      Set<String> ids = CollectionUtil.newHashSet(apiTypeMarkRuleId);
      GraphNode graphNode = this.graphMap.get(apiTypeMarkRuleId);
      if (graphNode != null) {
        Set<String> idsFromGraph = this.getAllNegativePaths(graphNode).stream().flatMap(Collection::stream)
            .collect(Collectors.toSet());
        ids.addAll(idsFromGraph);
      }
      Collection<String> intersectionIds = CollectionUtil.intersection(idsFromConfig, ids);
      if (CollectionUtil.isNotEmpty(intersectionIds)) {
        //不为空说明会导致出现环
        return new LambdaQueryChainWrapper<>(this.apiTypeMarkRuleMapper)
            .select(ApiTypeMarkRule::getApiTypeMarkRuleName)
            .in(ApiTypeMarkRule::getApiTypeMarkRuleId, ids)
            .list().stream().map(ApiTypeMarkRule::getApiTypeMarkRuleName).toList();
      }
    } catch (Exception e) {
      log.error("API类型打标规则图结构处理-简查新增规则是否会出现异常失败：{}", e.getMessage(), e);
      //直接抛出异常，不允许任何异常情况下程序正常执行，防止数据库数据出现环结构
      throw e;
    } finally {
      this.releaseReadLock();
    }
    return apiTypeMarkRuleNames;
  }

  /**
   * 遍历获取API类型打标规则配置内嵌的所有API类型打标规则主键ID
   *
   * @param resIds 用于保存结果的集合
   * @param config API类型打标规则配置
   *
   * @return void
   *
   * @author stream.shen
   * @date 2024/1/23 14:47
   */
  private void recursiveGetIds(Set<String> resIds, PolicyRuleExpressionConfig config) {
    if (config == null) {
      return;
    }
    if ("ruleApiTypeMarkApiType".equals(config.getRuleClass())) {
      JSONArray jsonArray = config.getRuleConfig().getJSONArray("apiTypeIdList");
      if (jsonArray != null) {
        resIds.addAll(jsonArray.toJavaList(String.class));
      }
    }
    if (CollectionUtil.isNotEmpty(config.getSubItemList())) {
      for (PolicyRuleExpressionConfig expressionConfig : config.getSubItemList()) {
        this.recursiveGetIds(resIds, expressionConfig);
      }
    }
  }

  /**
   * 添加规则关系到图
   *
   * @param config            API类型打标规则配置
   * @param apiTypeMarkRuleId API类型打标规则主键ID
   * @param apiTypeMarkRuleName API类型打标规则名称
   *
   * @return void
   *
   * @author stream.shen
   * @date 2024/1/23 14:49
   */
  private void add(String config, String apiTypeMarkRuleId, String apiTypeMarkRuleName) {
    if (CharSequenceUtil.isNotBlank(config) && CharSequenceUtil.isNotBlank(apiTypeMarkRuleId)) {
      try {
        PolicyRuleExpressionConfig policyConfig = JSONObject.parseObject(config, PolicyRuleExpressionConfig.class);
        this.graphMap.computeIfAbsent(apiTypeMarkRuleId,k->new GraphNode().setId(apiTypeMarkRuleId)).setName(apiTypeMarkRuleName);
        this.recursiveAdd(policyConfig, apiTypeMarkRuleId,apiTypeMarkRuleName);
      } catch (Exception e) {
        log.error("API类型打标规则图结构处理-解析API类型打标规则配置异常：{}", e.getMessage(), e);
        log.info("API类型打标规则图结构处理-忽略当前数据：id-{}，config-{}", apiTypeMarkRuleId,
            JSONObject.toJSONString(config));
      }
    }
  }

  private void recursiveAdd(PolicyRuleExpressionConfig config, String apiTypeMarkRuleId,String apiTypeMarkRuleName) {
    if (config == null || CharSequenceUtil.isBlank(apiTypeMarkRuleId)) {
      return;
    }
    if ("ruleApiTypeMarkApiType".equals(config.getRuleClass())) {
      JSONArray jsonArray = config.getRuleConfig().getJSONArray("apiTypeIdList");
      if (jsonArray != null) {
        List<String> apiTypeIdList = jsonArray.toJavaList(String.class);
        this.graphMap.computeIfAbsent(apiTypeMarkRuleId, s -> new GraphNode().setId(apiTypeMarkRuleId).setName(apiTypeMarkRuleName))
            .addWIds(apiTypeIdList);
        if (CollectionUtil.isNotEmpty(apiTypeIdList)) {
          for (String subGraphNodeId : apiTypeIdList) {
            this.graphMap.computeIfAbsent(subGraphNodeId, s -> new GraphNode().setId(subGraphNodeId))
                .addVId(apiTypeMarkRuleId);
          }
        }
      }
    }
    if (CollectionUtil.isNotEmpty(config.getSubItemList())) {
      for (PolicyRuleExpressionConfig expressionConfig : config.getSubItemList()) {
        this.recursiveAdd(expressionConfig, apiTypeMarkRuleId,null);
      }
    }
  }

  /**
   * 获取所有启用的API打标规则以及其引用的API打标规则主键ID集合
   *
   * @return java.util.Set<java.lang.String> 所有启用的API打标规则以及其引用的API打标规则主键ID集合，返 回主键ID满足后端解析顺序要求，被引用的规则相对位置永远在引用该规则的规则之前
   *
   * @author stream.shen
   * @date 2024/1/23 14:50
   */
  @Cacheable(value = LOAD_GRAPH_MAP_CACHE, key = "#root.method")
  public Set<String> getSortedIdsFromReversePaths() {
    Map<Integer, Set<String>> allSortedIdsMap = new HashMap<>();
    Set<String> sortedIds = new ListOrderedSet<>();
    int maxLength = 0;
    try {
      this.acquireReadLock();
      //启用的API类型打标规则
      List<String> enableIds = new LambdaQueryChainWrapper<>(this.apiTypeMarkRuleMapper).eq(
              ApiTypeMarkRule::getApiTypeMarkRuleStatus, EnableStatusEnum.ENABLE)
          .list().stream().map(ApiTypeMarkRule::getApiTypeMarkRuleId).collect(Collectors.toCollection(ArrayList::new));
      //脆弱性风险策略关联的API类型打标规则
      List<String> inFragilityIds =  this.apiTypeMarkRuleMapper.getDependApiTypeMarkRuleIdsInFragilityPolicy();
      //行为风险策略关联的API类型打标规则
      List<String> inBehaviorIds = this.apiTypeMarkRuleMapper.getDependApiTypeMarkRuleIdsInBehaviorPolicy();
      CollectionUtil.addAll(enableIds,inFragilityIds);
      CollectionUtil.addAll(enableIds,inBehaviorIds);
      Iterator<GraphNode> iterator = this.graphMap.values().iterator();
      while (iterator.hasNext()) {
        GraphNode graphNode = iterator.next();
        if(enableIds.contains(graphNode.getId())){
            List<List<String>> lists = this.getAllPositivePaths(graphNode);
            for (List<String> list : lists) {
              list = list.reversed();
              maxLength = Math.max(maxLength, CollectionUtil.size(list));
              if (CollectionUtil.isNotEmpty(list)) {
                for (int i = 0; i < list.size(); i++) {
                  allSortedIdsMap.computeIfAbsent(i, integer -> new HashSet<>()).add(list.get(i));
                }
              }
          }
        }
      }
      for (int i = 0; i <= maxLength; ++i) {
        Set<String> ids = allSortedIdsMap.get(i);
        if (CollectionUtil.isNotEmpty(ids)) {
          sortedIds.forEach(ids::remove);
          sortedIds.addAll(ids);
        }
      }
      //将所有内置策略全部排序到集合顶端
      Set<String> apiTypeMarkRuleSystemIds = new LambdaQueryChainWrapper<>(this.apiTypeMarkRuleMapper)
          .select(ApiTypeMarkRule::getApiTypeMarkRuleId)
          .eq(ApiTypeMarkRule::getApiTypeMarkRuleSource, SourceEnum.SYSTEM)
          .orderByAsc(ApiTypeMarkRule::getApiTypeMarkRuleId)
          .list().stream().map(ApiTypeMarkRule::getApiTypeMarkRuleId).collect(Collectors.toCollection(ListOrderedSet::new));
      sortedIds.removeAll(apiTypeMarkRuleSystemIds);
      apiTypeMarkRuleSystemIds.addAll(sortedIds);
      return apiTypeMarkRuleSystemIds;
    } finally {
      this.releaseReadLock();
    }
  }

  @Cacheable(value = LOAD_GRAPH_MAP_CACHE,key = "(#root.methodName)+(#root.args[0])")
  public List<String> getExistDependApiTypeMarkRuleIds(String apiTypeMarkRuleId){
    Set<String> ids = new HashSet<>();
    GraphNode graphNode = null;
    try {
      this.acquireReadLock();
      graphNode = this.graphMap.get(apiTypeMarkRuleId);
      if (graphNode != null) {
        List<String> idList = this.getAllPositivePaths(graphNode).stream().flatMap(Collection::stream)
            .toList();
        ids.addAll(idList);
      }
    }catch (Exception e){
      log.error("API类型打标规则图结构处理-获取指定主键ID已经依赖的主键ID集合异常：{}", e.getMessage(), e);
      log.info("API类型打标规则图结构处理-id：{}，graphNode：{}", apiTypeMarkRuleId, graphNode);
    }finally {
      this.releaseReadLock();
    }
    ids.remove(apiTypeMarkRuleId);
    return ids.stream().toList();
  }

  /**
   * 获取同指定主键ID会产生环的主键ID集合
   *
   * @param apiTypeMarkRuleId 指定主键ID
   *
   * @return java.util.List<java.lang.String>
   *
   * @author stream.shen
   * @date 2024/1/23 9:53
   */
  @Cacheable(value = LOAD_GRAPH_MAP_CACHE, key = "(#root.methodName)+(#root.args[0])")
  public List<String> getLoopApiTypeMarkRuleIds(String apiTypeMarkRuleId) {
    Set<String> ids = new HashSet<>();
    GraphNode graphNode = null;
    try {
      this.acquireReadLock();
      graphNode = this.graphMap.get(apiTypeMarkRuleId);
      if (graphNode != null) {
        List<String> idList = this.getAllNegativePaths(graphNode).stream().flatMap(Collection::stream)
            .toList();
        ids.addAll(idList);
      }
    } catch (Exception e) {
      log.error("API类型打标规则图结构处理-获取指定主键ID会产生环的主键ID集合异常：{}", e.getMessage(), e);
      log.info("API类型打标规则图结构处理-id：{}，graphNode：{}", apiTypeMarkRuleId, graphNode);
    } finally {
      this.releaseReadLock();
    }
    return ids.stream().toList();
  }

  /**
   * 检测删除的API类型打标规则是否会导致异常数据残留
   *
   * @param ids	期望删除的API类型打标规则主键ID
   * @return java.util.List<java.lang.String>
   * @throws
   * @author stream.shen
   * @date 2024/1/26 16:09
  */
  public List<String> checkDependenciesAroundApiTypeMarkRule(List<String> ids){
    List<String> checkSuggestionList = new ArrayList<>();
    if(CollectionUtil.isEmpty(ids)){
      return checkSuggestionList;
    }
    try {
      this.acquireReadLock();
      for (String id : ids) {
        GraphNode graphNode = this.graphMap.get(id);
        if(graphNode!=null){
          List<List<String>> allNegativePaths = this.getAllNegativePaths(graphNode);
          if(CollectionUtil.isNotEmpty(allNegativePaths)){
            for (List<String> negativePath : allNegativePaths) {
              List<String> copyNegativePath = CollectionUtil.newArrayList(negativePath);
              copyNegativePath.removeAll(ids);
              if(CollectionUtil.isNotEmpty(copyNegativePath)){
                //期望删除的规则未包含反向依赖路径中的所有数据 会导致构成的图结构异常
                String pathName = CollectionUtil.join(this.getNodeName(negativePath.reversed()),"->");
                String nodeName = CollectionUtil.join(this.getNodeName(copyNegativePath),"、");
                checkSuggestionList.add("路径 "+pathName+" 中的 "+ nodeName +" 未选择");
              }
            }
          }
        }
      }
    }catch (Exception e){
      log.error("API类型打标规则图结构处理-检测删除的API类型打标规则是否会导致异常数据残留异常",e);
    }finally {
      this.releaseReadLock();
    }
    return checkSuggestionList;
  }

  @Cacheable(value = LOAD_GRAPH_MAP_CACHE, key = "#root.args")
  public List<String> getApiTypeMarkRuleNames(Collection<String> ids){
    List<String> ruleTypeNameList = new ArrayList<>();
    try {
      this.acquireReadLock();
      for (String s : ids) {
        GraphNode node = this.graphMap.get(s);
        if(node!=null){
          ruleTypeNameList.add(node.getName());
        }else{
          log.warn("API类型打标规则图结构处理-API缓存入库获取API类型名称失败，没有该id-{}对应API类型，丢弃",s);
        }
      }
      return ruleTypeNameList;
    }catch (Exception e){
      log.error("API类型打标规则图结构处理-API缓存入库获取API类型名称异常",e);
      return ruleTypeNameList;
    }finally {
      this.releaseReadLock();
    }
  }


  private List<String> getNodeName(List<String> ids){
    List<String> ruleTypeNameList = new ArrayList<>();
    for (String s : ids) {
      GraphNode node = this.graphMap.get(s);
      if(node!=null){
        ruleTypeNameList.add(node.getName());
      }else{
        ruleTypeNameList.add("未知规则");
      }
    }
    return ruleTypeNameList;
  }

  /**
   * 正向获取指定顶点的路径
   * <br>
   * 遍历{@link GraphNode#wIds}集合获取路径
   *
   * @param graphNode 顶点
   *
   * @return java.util.List<java.util.List < java.lang.String>>
   *
   * @author stream.shen
   * @date 2024/1/19 17:42
   */
  private List<List<String>> getAllPositivePaths(GraphNode graphNode) {
    List<List<String>> allPathList = new ArrayList<>();
    List<String> res = new ArrayList<>();
    res.add(graphNode.getId());
    this.dfs(allPathList, res, graphNode, GraphNode::getWIds);
    return allPathList;
  }

  /**
   * 反向获取指定顶点的路径
   * <br>
   * 遍历{@link GraphNode#vIds}集合获取路径
   *
   * @param graphNode 顶点
   *
   * @return java.util.List<java.util.List < java.lang.String>>
   *
   * @author stream.shen
   * @date 2024/1/19 17:43
   */
  private List<List<String>> getAllNegativePaths(GraphNode graphNode) {
    List<List<String>> allPathList = new ArrayList<>();
    List<String> res = new ArrayList<>();
    res.add(graphNode.getId());
    this.dfs(allPathList, res, graphNode, GraphNode::getVIds);
    return allPathList;
  }

  private void dfs(List<List<String>> allPathList, List<String> res, GraphNode graphNode,
      Function<GraphNode, Set<String>> getSubNodesFunc) {
    //终止条件
    if (graphNode == null) {
      return;
    }
    Set<String> subIds = getSubNodesFunc.apply(graphNode);
    //存放结果
    if (CollectionUtil.isEmpty(subIds)) {
      allPathList.add(CollectionUtil.newArrayList(res));
      return;
    }
    //遍历当前顶点的所有邻接顶点
    for (String id : subIds) {
      GraphNode subGraphNode = this.graphMap.get(id);
      if (subGraphNode != null) {
        //遍历到的顶点加入到路径中
        res.add(id);
        //进入下一层递归
        this.dfs(allPathList, res, subGraphNode, getSubNodesFunc);
        //回溯，删除本顶点
        res.remove(id);
      }
    }
  }

  private void acquireReadLock() {
    this.readLock.lock();
  }

  private void releaseReadLock() {
    this.readLock.unlock();
  }

  private void acquireWriteLock() {
    this.writeLock.lock();
  }

  private void releaseWriteLock() {
    this.writeLock.unlock();
  }

  /**
   * 顶点类
   */
  @Getter
  @ToString
  @Accessors(chain = true)
  public static class GraphNode {

    /**
     * 顶点标识
     * <br>
     * API类型打标规则主键ID
     */
    @Setter
    private String id;

    /**
     * 顶点名称
     * <br>
     * API类型打标规则名称
     */
    @Setter
    private String name;

    /**
     * 邻接顶点标识集合(弧尾)
     * <br>
     * 内嵌当前API类型打标规则的其他规则主键ID
     */
    private final Set<String> vIds;

    /**
     * 邻接顶点标识集合(弧头)
     * <br>
     * API类型打标规则内嵌规则的主键ID
     */
    private final Set<String> wIds;

    public GraphNode() {
      this.id = null;
      this.name = null;
      this.vIds = new HashSet<>();
      this.wIds = new HashSet<>();
    }

    /**
     * 入度的数量
     * <br>
     * API类型打标规则被其他规则内嵌的数量
     */
    public int getInDegree() {
      return CollectionUtil.size(this.vIds);
    }

    /**
     * 出度的数量
     * <br>
     * API类型打标规则内嵌其他规则的数量
     */
    public int getOutDegree() {
      return CollectionUtil.size(this.wIds);
    }

    public GraphNode addVIds(Collection<String> ids) {
      this.vIds.addAll(ids);
      return this;
    }

    public GraphNode addVId(String id) {
      this.vIds.add(id);
      return this;
    }

    public GraphNode addWIds(Collection<String> ids) {
      this.wIds.addAll(ids);
      return this;
    }

    public GraphNode addWId(String id) {
      this.wIds.add(id);
      return this;
    }
  }

}
