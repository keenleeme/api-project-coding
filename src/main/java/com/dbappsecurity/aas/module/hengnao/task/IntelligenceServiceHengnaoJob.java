package com.dbappsecurity.aas.module.hengnao.task;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditQuery;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditQuery.ApiPathQueryCondition;
import com.dbappsecurity.aas.module.audit.log.entity.json.ApiIds2PathSegmentsConverter;
import com.dbappsecurity.aas.module.datatag.service.DataTagBusinessService;
import com.dbappsecurity.aas.module.hengnao.entity.CorrectDeviationReqData;
import com.dbappsecurity.aas.module.hengnao.entity.HengnaoApiDescEnum;
import com.dbappsecurity.aas.module.hengnao.entity.HengnaoCallLogResult;
import com.dbappsecurity.aas.module.hengnao.entity.HengnaoDbConfig;
import com.dbappsecurity.aas.module.hengnao.entity.ReqRspResultData;
import com.dbappsecurity.aas.module.hengnao.service.HengnaoService;
import com.dbappsecurity.aas.utils.PropertyDescriptorUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;

/**
 * 智能体服务-开放接口恒脑任务
 *
 * @author zhen.li
 * @ClassName IntelligenceServiceHengnaoJob.java
 * @createTime 2024/4/8 11:08:00
 */
@Slf4j
public abstract class IntelligenceServiceHengnaoJob extends AbstractHengnaoJob {

  private final HengnaoService hengnaoService;
  private final DataTagBusinessService dataTagBusinessService;

  protected IntelligenceServiceHengnaoJob() {
    this.hengnaoService = SpringUtil.getBean(HengnaoService.class);
    this.dataTagBusinessService = SpringUtil.getBean(DataTagBusinessService.class);
  }

  /**
   * 恒脑智能体服务-统一开放接口
   *
   * @return java.lang.String
   *
   * @author zhen.li
   * @date 2024/4/8 14:57
   */
  @Override
  public String hengnaoApiPath() {
    return "/open/api/v2/agent/execute";
  }

  /**
   * 智能体ID在系统配置内的key
   *
   * @author zhen.li
   * @date 2024/4/8 14:31
   */
  protected abstract String intelligenceKey();

  /**
   * 调用恒脑API接口
   *
   * @param request 请求报文
   *
   * @return java.lang.String
   *
   * @author zhen.li
   * @date 2024/4/8 14:56
   */
  @Override
  public HengnaoCallLogResult callHengnaoApi(String request) {
    try {
      // 封装请求体参数
      JSONObject wrapperJson = new JSONObject();
      // 为API打标接口调用填充请求参数
      JSONObject reqJson = fillRequestForApiInterpretation(request);
      // 唯一会话标志 格式为UUID格式的字符串
      wrapperJson.put("sid", UUID.randomUUID().toString());
      // 获取恒脑系统配置 从配置中提取智能体ID
      HengnaoDbConfig hengnaoDbConfig = getHengnaoDbConfig();
      // 智能体ID
      Object intelligenceKey = PropertyDescriptorUtil.readProperty(hengnaoDbConfig, intelligenceKey());
      wrapperJson.put("id", String.valueOf(intelligenceKey));
      // 用户输入
      wrapperJson.put("inputs", reqJson);
      // 判断该请求是否为高优先级请求
      if (reqJson.containsKey("order")) {
        wrapperJson.put("order", reqJson.getString("order"));
      }
      return super.callHengnaoApi(wrapperJson.toJSONString());
    } catch (Exception e) {
      log.error("调用恒脑API接口异常", e);
    }
    return null;
  }

  /**
   * <div>1、当调用恒脑API打标接口时，查询所有启用的业务数据标签，按照格式填充到 check_tag 字段中。check_tag为数组格式，数组内包含两个字段 tag, desc</div>
   * <div>2、当调用恒脑API聚合接口时，重新构建请求报文，仅传递【api_info】一个参数即可</div>
   *
   * @param request	请求报文
   * @return com.alibaba.fastjson.JSONObject
   *
   * @author zhen.li
   * @date 2024/7/23 19:55
  */
  private JSONObject fillRequestForApiInterpretation(String request) {
    JSONObject reqJson = JSON.parseObject(request);
    // 当智能体请求为API聚合时，构建新的请求报文
    if (HengnaoApiDescEnum.API_AGGREGATE.equals(hengnaoApiDesc())) {
      JSONObject newReqJson = new JSONObject();
      newReqJson.put("api_info", reqJson.getString("api_info"));
      newReqJson.put("appId", reqJson.getString("appId"));
      return newReqJson;
    }
    // 判断当前智能体请求是否为API打标，如果不是，则直接返回
    if (!HengnaoApiDescEnum.API_MARK.equals(hengnaoApiDesc())) {
      return reqJson;
    }
    // API打标智能体调用需要添加新的参数
    List<Map<String, String>> tagMapList = this.dataTagBusinessService.getDataTagBusinessListForHengnao();
    if (!tagMapList.isEmpty()) {
      reqJson.put("check_tag", tagMapList);
    }
    return reqJson;
  }

  /**
   * API资源AI解读恒脑任务准备请求
   *
   * @param apiId      API资源ID
   * @param auditLogId 审计日志ID
   *
   * @return java.util.List<java.lang.String>
   *
   * @author zhen.li
   * @date 2024/4/24 14:45
   */
  protected List<String> prepareRequest(String apiId, String auditLogId) {
    List<ReqRspResultData> reqRspResultData = hengnaoService.getLatestAuditLogByApi(apiId, auditLogId, false);
    if (CollUtil.isEmpty(reqRspResultData)) {
      log.warn("没有找到最新的审计日志,apiId: {}", apiId);
      return CollUtil.newArrayList();
    }
    List<String> requestList = new ArrayList<>(reqRspResultData.size());
    for (ReqRspResultData datum : reqRspResultData) {
      CorrectDeviationReqData reqData = wrapperReqData(datum);
      if (reqData == null) {
        log.debug("AI重新解读-ResApi {} 没有找到对应的ck记录，跳过", apiId);
        continue;
      }
      reqData.setApiId(apiId);
      // 对于手动执行的恒脑接口，请求增加优先级参数
      JSONObject reqJson = JSONObject.parseObject(JSON.toJSONString(reqData));
      reqJson.put("order", "priority");
      requestList.add(reqJson.toJSONString());
    }
    return requestList;
  }



}
