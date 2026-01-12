package com.dbappsecurity.aas.module.aidsc.sync;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.text.StrFormatter;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.dbappsecurity.aas.module.aidsc.AidscConfigService;
import com.dbappsecurity.aas.module.aidsc.delivery.AidscDbConfig;
import com.dbappsecurity.aas.module.aidsc.delivery.AidscDbConfig.AidscExtraConfig;
import com.dbappsecurity.aas.module.aidsc.delivery.OpenApiUtils;
import com.dbappsecurity.aas.module.aidsc.delivery.OpenApiUtils.OpenApiRequestBody;
import com.dbappsecurity.aas.module.aidsc.delivery.OpenApiUtils.OpenApiResponseBody;
import com.dbappsecurity.aas.module.schedule.core.IScheduledJob;
import com.dbappsecurity.aas.module.schedule.core.ScheduledJobResultException;
import com.dbappsecurity.aas.module.schedule.entity.ScheduleJob;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.client.HttpServerErrorException;

/**
 * 定时向Aidsc同步资源公共父类
 *
 * @author stream.shen
 * @ClassName AidscResAbstractSyncJob.java
 * @createTime 2023/6/12 16:44:00
 */
@Slf4j
@Data
public abstract class AidscResAbstractSyncJob implements IScheduledJob {

  private final AidscConfigService aidscConfigService;

  /**
   * 是否忽略判断 数据管控平台是否启用标识，该字段用于立即同步功能。
   */
  private boolean isIgnoreAidscEnable = false;

  private final JdbcTemplate postgresJdbcTemplate;

  private AidscDbConfig interfaceIncomingAidscDbConfig;

  protected AidscResAbstractSyncJob(AidscConfigService aidscConfigService, JdbcTemplate postgresJdbcTemplate) {
    this.aidscConfigService = aidscConfigService;
    this.postgresJdbcTemplate = postgresJdbcTemplate;
  }

  @Override
  public void exec() throws InterruptedException {
    log.debug("开始资源同步");

    //根据bean_name查询对应的scheduleJob 并对关键参数进行校验
    String key = this.getClassBeanName();
    ScheduleJob scheduleJob = this.getScheduleJob();
    if (ObjectUtil.isNull(scheduleJob)) {
      log.error("获取定时任务{}配置信息失败，结束定时任务", key);
      throw new ScheduledJobResultException(0, "获取定时任务" + key + "配置信息失败，结束定时任务", scheduleJob);
    }

    String aidscUrl;
    String extractConfig;
    Integer aidscEnable;
    AidscDbConfig dbConfig = this.aidscConfigService.getAidscConfig();

    if (Boolean.FALSE.equals(this.isIgnoreAidscEnable)) {
      aidscEnable = dbConfig.getAidscEnable();
      aidscUrl = dbConfig.getAidscEndpoint();
      extractConfig = dbConfig.getAidscExtraConfig();
    } else {
      aidscEnable = 1;
      if (ObjectUtil.isNotNull(this.interfaceIncomingAidscDbConfig)) {
        aidscUrl = this.interfaceIncomingAidscDbConfig.getAidscEndpoint();
        extractConfig = this.interfaceIncomingAidscDbConfig.getAidscExtraConfig();
      } else {
        aidscUrl = "";
        extractConfig = "";
      }
    }

    //校验是否启用数据管控平台
    if (aidscEnable == 0) {
      log.debug("数据管控平台未启用，结束定时任务");
      throw new ScheduledJobResultException(1, "数据管控平台未启用，结束定时任务", scheduleJob)
          .setWriteSystemAlarm(false);
    }

    if (CharSequenceUtil.isBlank(aidscUrl)) {
      log.debug("Aidsc未配置平台地址(AidscEndpoint)，结束定时任务");
      throw new ScheduledJobResultException(0, "Aidsc未配置平台地址(AidscEndpoint)，结束定时任务", scheduleJob);
    }

    if (CharSequenceUtil.isBlank(extractConfig)) {
      log.debug("Aidsc未配置其他配置(AidscExtraConfig={\"user\":\"\",\"token\":\"\"})，结束定时任务");
      throw new ScheduledJobResultException(0, "Aidsc未配置其他配置(AidscExtraConfig={\"user\":\"\",\"token\":\"\"})，结束定时任务",
          scheduleJob);
    }

    String parameter = scheduleJob.getScheduleJobParameter();
    if (CharSequenceUtil.isBlank(parameter)) {
      log.error("定时任务{}配置信息 schedule_job_parameter字段为空，结束定时任务", key);
      throw new ScheduledJobResultException(0, "定时任务" + key + "配置信息 schedule_job_parameter字段为空，结束定时任务", scheduleJob);
    }

    if (!JSONUtil.isTypeJSON(parameter)) {
      log.error(
          "定时任务{}配置信息 schedule_job_parameter字段格式异常，请配置{\"sendCount\":0,\"sendUrl\":\"\",\"sqlTemplate\":\"\",\"sendTemplate\":\"\"}格式字符串，结束定时任务",
          key);
      throw new ScheduledJobResultException(0, "定时任务" + key
          + "配置信息 schedule_job_parameter字段格式异常，请配置{\"sendCount\":0,\"sendUrl\":\"\",\"sqlTemplate\":\"\",\"sendTemplate\":\"\"}格式字符串，结束定时任务",
          scheduleJob);
    }

    JSONObject jobParameter;
    try {
      jobParameter = JSONObject.parseObject(parameter);
    } catch (Exception e) {
      log.error("定时任务{}配置信息schedule_job_parameter字段解析为jsonObject异常，解析原始字段为{}", key, parameter, e);
      throw new ScheduledJobResultException(0,
          "定时任务" + key + "配置信息schedule_job_parameter字段解析为jsonObject异常，解析原始字段为" + parameter, scheduleJob);
    }

    String sqlTemplate = (String) jobParameter.get("sqlTemplate");
    if (CharSequenceUtil.isBlank(sqlTemplate)) {
      log.error(
          "定时任务{}配置信息 schedule_job_parameter字段配置的 sqlTemplate 为空，请配置{\"sendCount\":0,\"sendUrl\":\"\",\"sqlTemplate\":\"\",\"sendTemplate\":\"\"}格式字符串，结束定时任务",
          key);
      throw new ScheduledJobResultException(0, "定时任务" + key
          + "配置信息 schedule_job_parameter字段配置的 sqlTemplate 为空，请配置{\"sendCount\":0,\"sendUrl\":\"\",\"sqlTemplate\":\"\",\"sendTemplate\":\"\"}格式字符串，结束定时任务",
          scheduleJob);
    } else {
      log.debug("执行sql为：{}", sqlTemplate);
    }

    String sendTemplate = (String) jobParameter.get("sendTemplate");
    if (CharSequenceUtil.isBlank(sqlTemplate)) {
      log.error(
          "定时任务{}配置信息 schedule_job_parameter字段配置的 sendTemplate 为空，请配置{\"sendCount\":0,\"sendUrl\":\"\",\"sqlTemplate\":\"\",\"sendTemplate\":\"\"}格式字符串，结束定时任务",
          key);
      throw new ScheduledJobResultException(0, "定时任务" + key
          + "配置信息 schedule_job_parameter字段配置的 sendTemplate 为空，请配置{\"sendCount\":0,\"sendUrl\":\"\",\"sqlTemplate\":\"\",\"sendTemplate\":\"\"}格式字符串，结束定时任务",
          scheduleJob);
    } else {
      log.debug("数据模板为：{}", sendTemplate);
    }

    String sendUrl = (String) jobParameter.get("sendUrl");
    if (CharSequenceUtil.isBlank(sendUrl)) {
      log.error(
          "定时任务{}配置信息 schedule_job_paramter字段配置的sendUrl为空，请配置{\"sendCount\":0,\"sendUrl\":\"\",\"sqlTemplate\":\"\",\"sendTemplate\":\"\"}格式字符串，结束定时任务",
          key);
      throw new ScheduledJobResultException(0, "定时任务" + key
          + "配置信息 schedule_job_paramter字段配置的sendUrl为空，请配置{\"sendCount\":0,\"sendUrl\":\"\",\"sqlTemplate\":\"\",\"sendTemplate\":\"\"}格式字符串，结束定时任务",
          scheduleJob);
    } else {
      log.debug("发送url为：{}", sendUrl);
    }

    Integer sendCount = (Integer) jobParameter.get("sendCount");
    if (ObjectUtil.isNull(sendCount)) {
      sendCount = 1000;
    } else {
      sendCount = sendCount > 1000 ? 1000 : sendCount;
      sendCount = sendCount < 50 ? 50 : sendCount;
    }
    log.debug("单次发送数量上限为：{}", sendCount);

    AidscExtraConfig aidscExtraConfig = JSONObject.parseObject(extractConfig, AidscExtraConfig.class);
    String requestUrl = aidscUrl + sendUrl;

    int successSendResCount = 0;
    OpenApiRequestBody requestBody = null;
    //缓存所有发送成功的数据
    List<JSONObject> allSendSuccessList = new ArrayList<>();
    //记录处理异常的数据
    Integer dataProcessingError = 0;
    //查询需要发送的全部资源数量
    Long count = this.getLogCount(scheduleJob);
    //查询需要发送的全部资源主键ID
    List<String> resIdList;
    while (count>0){
      resIdList = this.getResIdList(scheduleJob);
      int length = resIdList.size();
      log.debug("查询到{}条资源信息", length);
      //批量发送资源
      for (int i = 0; i < length; i += sendCount) {
        List<String> idList = null;
        try {
          idList = CollectionUtil.sub(resIdList, i, i + sendCount);
          if (CollectionUtil.isNotEmpty(idList)) {
            //生成真正的sql模板，用?,?......替换?
            String finalSql = CharSequenceUtil.replace(sqlTemplate, "#{p}",
                IntStream.range(0, idList.size()).mapToObj(el -> "?")
                    .collect(Collectors.joining(StringPool.COMMA)));
            //根据主键ID查询数据库中的资源信息
            List<Map<String, Object>> mapSelectList = this.postgresJdbcTemplate.queryForList(finalSql,
                idList.toArray());
            List<JSONObject> jsonSelectList = new ArrayList<>();
            for (Map<String, Object> map : mapSelectList) {
              JSONObject object = this.dataProcessing(map, sendTemplate);
              if (ObjectUtil.isNotNull(object)) {
                jsonSelectList.add(object);
              } else {
                ++dataProcessingError;
              }
            }
            if (CollectionUtil.isNotEmpty(mapSelectList)) {
              //发送数据到Aidsc
              requestBody = OpenApiUtils.reqBodyBuild(aidscExtraConfig.getUser(), aidscExtraConfig.getToken())
                  .dataValues(jsonSelectList).build();
              log.debug("构建OpenApiRequestBody完毕：{}", JSONObject.toJSONString(requestBody));
              HttpRequest request = cn.hutool.http.HttpRequest.post(requestUrl)
                  .body(JSONObject.toJSONString(requestBody));
              CompletableFuture<HttpResponse> future = CompletableFuture.supplyAsync(request::execute);
              HttpResponse httpResponse = future.get(Duration.ofMinutes(3).toMillis(), TimeUnit.MILLISECONDS);
              log.debug("http请求响应：{}", JSONObject.toJSONString(httpResponse));
              //对请求结果做后续判断
              if (httpResponse.isOk()) {
                OpenApiResponseBody<Object> rspBody = JSONUtil.toBean(httpResponse.body(), OpenApiResponseBody.class);
                if (rspBody.isSuccess()) {
                  successSendResCount += jsonSelectList.size();
                  if (log.isDebugEnabled() && CollectionUtil.size(allSendSuccessList)<30000) {
                    allSendSuccessList.addAll(jsonSelectList);
                  }
                } else {
                  //对方服务业务出错 直接抛出异常
                  log.warn("发送资源到数据安全管控平台成功，接口返回信息错误：{}-{}", rspBody.getErrorCode(), rspBody.getErrorMessage());
                  throw new RuntimeException(
                      StrFormatter.format("发送资源到数据安全管控平台成功，接口返回信息错误：{}-{}", rspBody.getErrorCode(),
                          rspBody.getErrorMessage()));
                }
              } else {
                //非200响应码 对方服务出错 直接抛出异常
                log.warn("发送资源到数据安全管控平台失败：请求返回状态码为-{},响应体为-{}", httpResponse.getStatus(), httpResponse);
                throw new HttpServerErrorException(HttpStatus.valueOf(httpResponse.getStatus()));
              }
            }
          }
        } catch (Exception e) {
          log.info("sendCount为：{}，sendUrl为：{}，sqlTemplate为：{}，sendTemplate为：{}，构建OpenApiRequestBody为：{}", sendCount,
              sendUrl, sqlTemplate, sendTemplate, JSONObject.toJSONString(requestBody));
          log.error("发送资源到Aidsc失败", e);
          throw new ScheduledJobResultException(0,
              "发送资源到Aidsc失败，结束定时任务。\n" + e.getMessage() + "\n" + Arrays.toString(e.getStackTrace()) + "\n"
                  + "sendCount为：" + sendCount + ";sendUrl为：" + sendUrl + ";sqlTemplate为：" + sqlTemplate
                  + ";sendTemplate为：" + sendTemplate + ";OpenApiRequestBody为：" + JSONObject.toJSONString(requestBody),
              scheduleJob);
        }
        //更新定时任务游标信息
        if (CollectionUtil.isNotEmpty(idList)) {
          this.updateScheduleJobExeCursor(scheduleJob, idList.get(idList.size() - 1));
        }
      }
      count-=length;
    }
    log.debug("结束资源同步");

    String detailMessage = "";
    if (log.isDebugEnabled()) {
      detailMessage = "发送的所有资源为：" + JSONObject.toJSONString(allSendSuccessList);
    }

    throw new ScheduledJobResultException(1, "成功，共计发送资源" + successSendResCount + "条，处理异常未发送" + dataProcessingError +
        "条;" + detailMessage, scheduleJob);
  }

  @Override
  public void run() {
    try {
      IScheduledJob.super.run();
    }finally {
      this.isIgnoreAidscEnable = false;
    }
  }

  /**
   * 获取当前定时任务需要发送的资源数量
   *
   * @param scheduleJob 定时任务实体对象
   *
   * @return java.lang.Long
   *
   * @author stream.shen
   * @date 2023/7/28 9:41
   */
  abstract Long getLogCount(ScheduleJob scheduleJob);

  /**
   * 获取当前定时任务需要发送的资源主键ID集合
   *
   * @param scheduleJob 定时任务实体对象
   *
   * @return java.util.List<java.lang.Long>
   *
   * @author stream.shen
   * @date 2023/6/13 13:50
   */
  abstract List<String> getResIdList(ScheduleJob scheduleJob);

  /**
   * 更新定时任务游标信息
   *
   * @param scheduleJob 定时任务实体对象
   * @param resId       资源主键ID
   *
   * @return void
   *
   * @author stream.shen
   * @date 2023/6/13 14:39
   */
  abstract void updateScheduleJobExeCursor(ScheduleJob scheduleJob, String resId);

  public void dataDeal(Map<String, Object> data) {
    String ipPorts = (String) data.get("ip_ports");
    List<JSONObject> ipPortsList = new ArrayList<>();
    if (CharSequenceUtil.isNotBlank(ipPorts)) {
      List<String> ipPortList = CharSequenceUtil.split(ipPorts,StringPool.COMMA,0,true,true);
      for (String s : ipPortList) {
        List<String> stringList = CharSequenceUtil.split(s, StringPool.UNDERSCORE);
        JSONObject ipPortsJsonObject = new JSONObject();
        ipPortsJsonObject.put("ip", stringList.get(0));
        ipPortsJsonObject.put("port", stringList.get(1));
        ipPortsList.add(ipPortsJsonObject);
      }
    }
    data.put("ip_ports", ipPortsList);

    String tagInfoStr = (String) data.get("tag_info_str");
    if (CharSequenceUtil.isNotBlank(tagInfoStr)) {
      Set<String> tahSet = new HashSet<>(CharSequenceUtil.split(tagInfoStr, ",", 0, true, true));
      data.put("tag_info_str", CollectionUtil.join(tahSet, ","));
    }
  }

}
