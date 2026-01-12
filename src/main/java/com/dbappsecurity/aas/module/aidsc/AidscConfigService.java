package com.dbappsecurity.aas.module.aidsc;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.net.NetUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.thread.ThreadUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.RuntimeUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.QueryChainWrapper;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.dbappsecurity.aas.common.enums.SourceEnum;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.event.ConfigImportEvent;
import com.dbappsecurity.aas.event.EventPublisher;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.aidsc.delivery.AidscDbConfig;
import com.dbappsecurity.aas.module.aidsc.delivery.AidscDbConfig.AidscExtraConfig;
import com.dbappsecurity.aas.module.aidsc.delivery.AidscResponseResult;
import com.dbappsecurity.aas.module.aidsc.delivery.OpenApiUtils;
import com.dbappsecurity.aas.module.aidsc.delivery.OpenApiUtils.OpenApiRequestBody;
import com.dbappsecurity.aas.module.aidsc.delivery.OpenApiUtils.OpenApiResponseBody;
import com.dbappsecurity.aas.module.audit.log.entity.AlarmLog;
import com.dbappsecurity.aas.module.audit.log.entity.AuditLog;
import com.dbappsecurity.aas.module.audit.log.entity.FileLog;
import com.dbappsecurity.aas.module.audit.log.mapper.LogAlarmMapper;
import com.dbappsecurity.aas.module.audit.log.mapper.LogAuditMapper;
import com.dbappsecurity.aas.module.audit.log.mapper.LogFileMapper;
import com.dbappsecurity.aas.module.policy.behavior.entity.PolicyBehavior;
import com.dbappsecurity.aas.module.policy.behavior.entity.config.PolicyIgnoreRuleConfig;
import com.dbappsecurity.aas.module.policy.behavior.mapper.PolicyBehaviorMapper;
import com.dbappsecurity.aas.module.resources.mapper.ResAccountMapper;
import com.dbappsecurity.aas.module.risk.behavior.entity.enums.PolicyIgnoreRuleClassEnum;
import com.dbappsecurity.aas.module.schedule.entity.ScheduleJob;
import com.dbappsecurity.aas.module.schedule.mapper.ScheduleJobMapper;
import com.dbappsecurity.aas.module.system.config.entity.SystemConfig;
import com.dbappsecurity.aas.module.system.config.service.SystemConfigService;
import com.dbappsecurity.aas.utils.NetIpUtil;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.event.EventListener;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 数据安全管控平台业务逻辑层
 *
 * @author stream.shen
 * @ClassName AidscService.java
 * @createTime 2022/9/3 17:18:00
 */
@Slf4j
@Service
public class AidscConfigService {

  private final SystemConfigService systemConfigService;

  private final PolicyBehaviorMapper policyBehaviorMapper;

  private final ResAccountMapper resAccountMapper;

  private final LogAuditMapper logAuditMapper;

  private final LogAlarmMapper logAlarmMapper;

  private final LogFileMapper logFileMapper;

  private final ScheduleJobMapper scheduleJobMapper;

  private final AppConfig appConfig;

  public AidscConfigService(SystemConfigService systemConfigService, AppConfig appConfig,
      PolicyBehaviorMapper policyBehaviorMapper, ResAccountMapper resAccountMapper, LogAuditMapper logAuditMapper,
      LogAlarmMapper logAlarmMapper, LogFileMapper logFileMapper, ScheduleJobMapper scheduleJobMapper) {
    this.systemConfigService = systemConfigService;
    this.policyBehaviorMapper = policyBehaviorMapper;
    this.resAccountMapper = resAccountMapper;
    this.logAuditMapper = logAuditMapper;
    this.logAlarmMapper = logAlarmMapper;
    this.logFileMapper = logFileMapper;
    this.scheduleJobMapper = scheduleJobMapper;
    this.appConfig = appConfig;
  }

  /**
   * 获取数据安全管控平台对接配置
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.log.delivery.aidsc.AidscConfig> `
   *
   * @author stream.shen
   * @date 2022/9/3 17:03
   */
  @Cacheable(cacheNames = SystemConfigService.CACHE_NAME_SYSTEM_CONFIG_BEAN, key = "#root.method.returnType")
  public AidscDbConfig getAidscConfig() {
    return systemConfigService.getConfigBean(AidscDbConfig.class);
  }

  /**
   * 分布式配置导入后触发重新加载配置
   *
   * @return com.dbappsecurity.aas.module.aidsc.delivery.AidscDbConfig 一定为空，只是为了保持缓存key写法统一，用于定位缓存key
   *
   * @author spike.wang
   * @date 2023/9/20 10:11
   */
  @EventListener(ConfigImportEvent.class)
  @CacheEvict(cacheNames = SystemConfigService.CACHE_NAME_SYSTEM_CONFIG_BEAN, key = "#root.method.returnType")
  public AidscDbConfig clearCache() {
    log.info("DSC配置缓存已清空");
    return null;
  }

  /**
   * 修改数据安全管控平台配置
   *
   * @param aidscDbConfig 数据安全管控平台配置对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.log.delivery.aidsc.AidscConfig>
   *
   * @author stream.shen
   * @date 2022/9/3 17:15
   */
  @CacheEvict(cacheNames = SystemConfigService.CACHE_NAME_SYSTEM_CONFIG_BEAN, key = "#root.method.returnType")
  public AidscDbConfig updateAidsConfig(AidscDbConfig aidscDbConfig) {
    String aidscEndonit = aidscDbConfig.getAidscEndpoint();
    // 修改时,地址若不是null,就验证格式
    if (aidscEndonit != null && !(aidscEndonit.startsWith("http://") || aidscEndonit.startsWith("https://"))) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.INTERFACE_INPUT_PARAMETER_EXCEPTION,
          "数据安全管控平台地址异常!");
    }
    this.updateScheduleJobExeCursor(aidscDbConfig);
    AidscDbConfig config = systemConfigService.updateByConfigBean(aidscDbConfig);
    EventPublisher.publishEventAsync(aidscDbConfig);
    return config;
  }

  /**
   * 启用aidsc配置修改定时任务游标
   * <br>
   * 不考虑定时任何运行和本方法执行同时修改数据库游标带来的问题。 本方法只在aidsc配置状态有关闭改为启用 并且两次修改间隔在一天以上才会执行， 因此在逻辑上本方法修改数据库游标不会被定时任务修改游标覆盖。
   *
   * @param aidscDbConfig 前端发送过来的 aidsc 配置
   *
   * @return void
   *
   * @author stream.shen
   * @date 2023/8/1 15:21
   */
  private void updateScheduleJobExeCursor(AidscDbConfig aidscDbConfig) {
    SystemConfig systemConfig = new LambdaQueryChainWrapper<>(systemConfigService.getBaseMapper()).eq(
            SystemConfig::getSystemConfigGroup, "aidsc").eq(SystemConfig::getSystemConfigKey, "aidscEnable").last("LIMIT 1")
        .one();
    if (aidscDbConfig.getAidscEnable() == 1 && "0".equals(systemConfig.getSystemConfigValue())) {
      if (ObjectUtil.isNotNull(systemConfig.getUpdateTime())) {
        // 为null说明是系统安装后第一次配置
        Duration duration = Duration.between(systemConfig.getUpdateTime(), LocalDateTime.now());
        if (duration.toDays() < 1) {
          return;
        }
      }
      log.info("修改定时任务游标 启用aidsc配置，开始修改定时任务时间游标");
      // 启用 只有aidsc配置状态有关闭改为启用 并且两次修改间隔在一天以上
      // 只对审计日志 告警日志相关的数据分析更新游标 资产上报不做修改
      AuditLog auditLog = new QueryChainWrapper<>(logAuditMapper).select("MAX(event_time) AS event_time")
          .last("LIMIT 1").one();
      AlarmLog alarmLog = new QueryChainWrapper<>(logAlarmMapper).select("MAX(event_time) AS event_time")
          .last("LIMIT 1").one();
      FileLog fileLog = new QueryChainWrapper<>(logFileMapper).select("MAX(event_time) AS event_time").last("LIMIT 1")
          .one();
      List<String> beanNameList = new ArrayList<>();
      ScheduleJob scheduleJob = new ScheduleJob();
      if (ObjectUtil.isNotNull(auditLog.getEventTime()) && !ObjectUtil.equal(0L, auditLog.getEventTime())) {
        scheduleJob.setScheduleJobExeCursor(auditLog.getEventTime().toString());
        beanNameList.add("dataEyeAuditDeliveryJob");
        new LambdaUpdateChainWrapper<>(scheduleJobMapper).in(ScheduleJob::getScheduleJobBeanName, beanNameList)
            .update(scheduleJob);
        log.info("修改定时任务游标 修改dataEyeAuditDeliveryJob游标为：{}", scheduleJob.getScheduleJobExeCursor());

        beanNameList.clear();
        beanNameList.add("aidscPolicy3Job");
        beanNameList.add("aidscPolicy4Job");
        beanNameList.add("aidscPolicy5Job");
        beanNameList.add("aidscResAppPreStatisticsJob");
        beanNameList.add("dataEyeDataOutSecurityMonitorPreStatisticsJob");
        scheduleJob.setScheduleJobExeCursor(this.roundDown(auditLog.getEventTime()).toString());
        new LambdaUpdateChainWrapper<>(scheduleJobMapper).in(ScheduleJob::getScheduleJobBeanName, beanNameList)
            .update(scheduleJob);
        log.info(
            "修改定时任务游标 修改aidscPolicy3Job、aidscPolicy4Job、aidscPolicy5Job、aidscResAppPreStatisticsJob、dataEyeDataOutSecurityMonitorPreStatisticsJob"
                + "游标为：{}",
            scheduleJob.getScheduleJobExeCursor());
      }

      if (ObjectUtil.isNotNull(alarmLog.getEventTime()) && !ObjectUtil.equal(0L, alarmLog.getEventTime())) {
        beanNameList.clear();
        beanNameList.add("dataEyeAlarmDeliveryJob");
        scheduleJob.setScheduleJobExeCursor(alarmLog.getEventTime().toString());
        new LambdaUpdateChainWrapper<>(scheduleJobMapper).in(ScheduleJob::getScheduleJobBeanName, beanNameList)
            .update(scheduleJob);
        log.info("修改定时任务游标 修改dataEyeAlarmDeliveryJob游标为：{}", scheduleJob.getScheduleJobExeCursor());
      }

      if (ObjectUtil.isNotNull(fileLog.getEventTime()) && !ObjectUtil.equal(0L, fileLog.getEventTime())) {
        beanNameList.clear();
        beanNameList.add("aidscResFilePreStatisticsJob");
        scheduleJob.setScheduleJobExeCursor(this.roundDown(fileLog.getEventTime()).toString());
        new LambdaUpdateChainWrapper<>(scheduleJobMapper).in(ScheduleJob::getScheduleJobBeanName, beanNameList)
            .update(scheduleJob);
        log.info("修改定时任务游标 修改aidscResFilePreStatisticsJob游标为：{}", scheduleJob.getScheduleJobExeCursor());
      }

    }
  }

  private Long roundDown(Long time) {
    Calendar calendar = DateUtil.calendar(time / 1000);
    calendar.set(Calendar.SECOND, 0);
    calendar.set(Calendar.MINUTE, calendar.get(Calendar.MINUTE) / 10 * 10);
    return calendar.getTimeInMillis() * 1000;
  }

  /**
   * 清空数据安全管控平台配置
   *
   * @return com.dbappsecurity.aas.common.ApiResponse
   *
   * @author stream.shen
   * @date 2022/9/3 17:14
   */
  @CacheEvict(cacheNames = SystemConfigService.CACHE_NAME_SYSTEM_CONFIG_BEAN, key = "#root.method.returnType")
  public AidscDbConfig deleteAidscConfig() {
    systemConfigService.restoreConfig(AidscDbConfig.CONFIG_GROUP);
    AidscDbConfig aidscDbConfig = systemConfigService.getConfigBean(AidscDbConfig.class);
    EventPublisher.publishEventAsync(aidscDbConfig);
    return aidscDbConfig;
  }

  /**
   * 创建数据安全管控平台连接测试(Kafka连通性)
   *
   * <ul>
   * <li>检测端口联通性，异常提示：端口不可达</li>
   * <li>检测kafka broker连通性，异常提示：kafka不可达</li>
   * <li>检测kafka topic连通性，异常提示：topic 缺失</li>
   * <li>向kafka发送测试数据 hello world 到主题raweven，不进行消费验证</li>
   * </ul>
   *
   * @return com.dbappsecurity.aas.module.aidsc.delivery.AidscResponseResult
   *
   * @author stream.shen
   * @date 2025/8/22 13:14
   */
  public AidscResponseResult createAidscTestKafka(AidscDbConfig aidscDbConfig) {
    boolean isValidAll = true;
    // Kafka连通性测试指令模板-kafka连通性
    String kafkaConnectTestCommandTemplateKafkaBroker = this.appConfig.getAidsc()
        .getKafkaConnectTestCommandTemplateKafkaBroker();
    // Kafka连通性测试指令模板-kafka主题连通性
    String kafkaConnectTestCommandTemplateKafkaTopicProducer = this.appConfig.getAidsc()
        .getKafkaConnectTestCommandTemplateKafkaTopicProducer();
    String kafkaConnectTestCommandTemplateKafkaTopicConsumer = this.appConfig.getAidsc()
        .getKafkaConnectTestCommandTemplateKafkaTopicConsumer();
    // Kafka联通失败关键字集合
    List<String> kafkaConnectKafkaBrokerFailedKeyWords = this.appConfig.getAidsc()
        .getKafkaConnectKafkaBrokerFailedKeyWords();
    // Kafka主题联通失败关键字集合
    List<String> kafkaConnectKafkaTopicFailedKeyWords = this.appConfig.getAidsc()
        .getKafkaConnectKafkaTopicFailedKeyWords();
    // kafka连通性测试主题集合
    List<String> kafkaConnectTestKafkaTopics = this.appConfig.getAidsc()
        .getKafkaConnectTestKafkaTopics();
    // kafka连通性测试加载等待时间
    Duration kafkaConnectTestLoadTime = this.appConfig.getAidsc()
        .getKafkaConnectTestLoadTime();
    // kafka连通性你测试接收数据等待时间
    Duration kafkaConnectReceiveTime = this.appConfig.getAidsc()
        .getKafkaConnectTestLoadTime();
    String kafkaAddress = aidscDbConfig.getAidscKafkaAddress();
    List<Pair<String, String>> kafkaBrokerList = CharSequenceUtil.split(kafkaAddress, ",", 0, true, true)
        .stream().map(el -> {
          List<String> kafkaBroker = CharSequenceUtil.split(el, ":");
          return Pair.of(kafkaBroker.getFirst(), kafkaBroker.getLast());
        }).toList();
    StringBuilder errorDescBuilder = new StringBuilder();
    for (Pair<String, String> kafkaBroker : kafkaBrokerList) {
      boolean isValid = true;
      errorDescBuilder.append(kafkaBroker.getFirst())
          .append(":")
          .append(kafkaBroker.getSecond())
          .append(" ");
      // 检查端口是否可达
      if (!NetIpUtil.checkPortConnectivity(kafkaBroker.getFirst(), Integer.parseInt(kafkaBroker.getSecond()), 3)) {
        // 检查主机是否可达
        if (!NetUtil.ping(kafkaBroker.getFirst(), 3)) {
          // 主机不可达
          errorDescBuilder.append("主机不可达；");
        } else {
          // 端口不可达
          errorDescBuilder.append("端口不可达；");
        }
        isValidAll = false;
        continue;
      }

      // 检查kafka是否可达
      String kafkaConnectTestCommandKafkaBroker = CharSequenceUtil.format(kafkaConnectTestCommandTemplateKafkaBroker,
          kafkaBroker.getFirst(), kafkaBroker.getSecond());
      String execResult = RuntimeUtil.execForStr(kafkaConnectTestCommandKafkaBroker);
      log.info("测试aidsc连通性-指令{}返回数据{}", kafkaConnectTestCommandKafkaBroker, execResult);
      boolean isContain = kafkaConnectKafkaBrokerFailedKeyWords.stream().anyMatch(execResult::contains);
      if (isContain) {
        errorDescBuilder.append("kafka不可达；");
        isValidAll = false;
        continue;
      }

      for (String topic : kafkaConnectTestKafkaTopics) {
        boolean isTopicValid = true;
        Process producerProcess = null;
        BufferedWriter producer = null;

        // 构建消费者
        String kafkaConnectTestCommandKafkaTopicConsumer = CharSequenceUtil.format(
            kafkaConnectTestCommandTemplateKafkaTopicConsumer, kafkaBroker.getFirst(), kafkaBroker.getSecond(),
            topic);
        Process consumerProcess = RuntimeUtil.exec(kafkaConnectTestCommandKafkaTopicConsumer);
        BufferedReader consumer = consumerProcess.inputReader();
        //等待消费者注册完成 必不可少的步骤 并且等待时间不能太短 2s起步
        ThreadUtil.sleep(kafkaConnectTestLoadTime.toMillis());

        try {
          // 构建生产者
          String kafkaConnectTestCommandKafkaTopicProducer = CharSequenceUtil.format(
              kafkaConnectTestCommandTemplateKafkaTopicProducer, kafkaBroker.getFirst(), kafkaBroker.getSecond(),
              topic);
          producerProcess = RuntimeUtil.exec(kafkaConnectTestCommandKafkaTopicProducer);
          producer = producerProcess.outputWriter();

          producer.write("hello world\n");
          producer.flush();
          //等待生产者发送完成 必不可少的步骤 并且等待时间不能太短 2s起步
          ThreadUtil.sleep(kafkaConnectTestLoadTime.toMillis());

          // 异步接收消息
          CompletableFuture<String> readFuture = CompletableFuture.supplyAsync(() -> {
            try {
              return consumer.readLine();
            } catch (IOException e) {
              log.warn("测试aidsc连通性-监听kafka消息异常");
              throw new RuntimeException(e);
            }
          });

          String receivedMessage = readFuture.get(kafkaConnectReceiveTime.getSeconds(), TimeUnit.SECONDS);
          log.info("测试aidsc连通性-kafka-{}:{}，topic-{}接收数据为:{}", kafkaBroker.getFirst(), kafkaBroker.getSecond(),
              topic, receivedMessage);
          isContain = kafkaConnectKafkaTopicFailedKeyWords.stream().anyMatch(receivedMessage::contains);
          if (isContain) {
            isTopicValid = false;
            isValid = false;
            isValidAll = false;
            break;
          }
        } catch (RuntimeException | TimeoutException e) {
          log.warn("测试aidsc连通性-监听指定主题数据异常", e);
          isTopicValid = false;
          isValid = false;
          isValidAll = false;
        } catch (Exception e) {
          log.error("测试aidsc连通性-未知异常", e);
          isValid = false;
          isValidAll = false;
          errorDescBuilder.setLength(0);
          errorDescBuilder.append("未知异常");
        } finally {
          if (!isTopicValid) {
            errorDescBuilder.append("topic缺失；");
          }
          if (consumerProcess != null && consumerProcess.isAlive()) {
            consumerProcess.destroy();
          }
          if (producerProcess != null && producerProcess.isAlive()) {
            producerProcess.destroy();
          }
          try {
            if (consumer != null) {
              consumer.close();
            }
            if (producer != null) {
              producer.close();
            }
          } catch (Exception e) {
            log.warn("测试kafka主题连通性关闭字符流异常", e);
          }
        }
      }

      if(isValid){
        errorDescBuilder.append("联通成功；");
      }

      Process producerProcessTest = null;
      BufferedWriter producerTest = null;
      try {
        // 构建生产者
        String kafkaConnectTestCommandKafkaTopicProducerTest = CharSequenceUtil.format(
            kafkaConnectTestCommandTemplateKafkaTopicProducer, kafkaBroker.getFirst(), kafkaBroker.getSecond(),
            "raweven");
        producerProcessTest = RuntimeUtil.exec(kafkaConnectTestCommandKafkaTopicProducerTest);
        producerTest = producerProcessTest.outputWriter();
        // 发送测试数据到测试主题
        producerTest.write("hello world\n");
        producerTest.flush();
        //等待生产者发送完成 必不可少的步骤 并且等待时间不能太短 2s起步
        ThreadUtil.sleep(kafkaConnectTestLoadTime.toMillis());
      } catch (Exception e) {
        log.warn("测试aidsc连通性-外送kafka数据异常",e);
      } finally {
        if (producerProcessTest != null && producerProcessTest.isAlive()) {
          producerProcessTest.destroy();
        }
        try {
          if (producerTest != null) {
            producerTest.close();
          }
        } catch (Exception e) {
          log.warn("测试kafka主题连通性关闭字符流异常", e);
        }
      }
    }

    if(isValidAll){
      return new AidscResponseResult().setAidscTestResult(1).setAidscTestResultDetail("kafka联通成功");
    }else {
      return new AidscResponseResult().setAidscTestResult(0).setAidscTestResultDetail(CharSequenceUtil.removeSuffix(errorDescBuilder.toString(),"；"));
    }
  }

  /**
   * 创建数据安全管控平台连接测试
   *
   * @param aidscDbConfig 数据安全管控平台配置对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.log.delivery.aidsc.AidscResponseResult>
   *
   * @author stream.shen
   * @date 2022/9/3 17:11
   */
  public AidscResponseResult createAidscTest(AidscDbConfig aidscDbConfig) {
    String aidscEndonit = aidscDbConfig.getAidscEndpoint();
    // 测试时,地址不能是null
    if (aidscEndonit == null || !(aidscEndonit.startsWith("http://") || aidscEndonit.startsWith("https://"))) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.INTERFACE_INPUT_PARAMETER_EXCEPTION,
          "数据安全管控平台地址异常!");
    }
    AidscResponseResult result = new AidscResponseResult();
    try {
      AidscExtraConfig aidscExtraConfig = aidscDbConfig.getAidscExtraConfigObj();
      if (!CharSequenceUtil.isAllNotBlank(aidscExtraConfig.getUser(), aidscExtraConfig.getToken())) {
        log.error("数据安全管控平台数据发送其他配置错误，user或token为空");
        result.setAidscTestResult(0);
        result.setAidscTestResultDetail(
            "数据安全管控平台数据发送其他配置错误，配置格式示例为：{\"user\":\"admin\",\"token\":\"acvqcvj8lt\"}");
        return result;
      }
      String api = "/open/api/v1/ds/connectivity";
      String requestUrl = aidscEndonit + api;

      OpenApiRequestBody requestBody = OpenApiUtils.reqBodyBuild(aidscExtraConfig.getUser(),
          aidscExtraConfig.getToken()).build();

      HttpRequest request = HttpRequest.post(requestUrl).body(JSONObject.toJSONString(requestBody));
      CompletableFuture<HttpResponse> future = CompletableFuture.supplyAsync(request::execute);
      HttpResponse httpResponse = future.get(Duration.ofSeconds(3).toMillis(),
          TimeUnit.MILLISECONDS);
      if (httpResponse.isOk()) {
        OpenApiResponseBody<Object> rspBody = JSONUtil.toBean(httpResponse.body(), OpenApiResponseBody.class);
        if (rspBody.isSuccess()) {
          result.setAidscTestResult(1);
          result.setAidscTestResultDetail("请求成功");
        } else {
          if ("参数校验失败".equals(rspBody.getErrorMessage())) {
            result.setAidscTestResultDetail("请求失败：user和token不能为空");
          } else if (CharSequenceUtil.containsAny(rspBody.getErrorMessage(), "该签名认证失败", "无法获取到配置")) {
            result.setAidscTestResultDetail("请求失败：鉴权失败，请填写正确的user和token");
          } else {
            result.setAidscTestResultDetail("请求失败：" + rspBody.getErrorMessage());
          }
          result.setAidscTestResult(0);
        }
      } else {
        result.setAidscTestResult(0);
        result.setAidscTestResultDetail("请求返回响应码：" + httpResponse.getStatus());
      }
    } catch (TimeoutException timeoutException) {
      log.error("数据安全管控平台连接测试超时", timeoutException);
      result.setAidscTestResult(0);
      result.setAidscTestResultDetail("请求执行超时");
    } catch (Exception e) {
      log.error("数据安全管控平台连接测试异常", e);
      if (e instanceof InterruptedException) {
        Thread.currentThread().interrupt();
      }
      result.setAidscTestResult(0);
      result.setAidscTestResultDetail("请求失败");
    }

    return result;
  }

  /**
   * Aidsc平台指定策略添加例外规则
   *
   * @param aidscIgnoreRuleBO Aidsc平台添加例外规则实体对象
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.aidsc.AidscIgnoreRuleBO>
   *
   * @author stream.shen
   * @date 2023/3/14 10:08
   */
  @Transactional
  public ArrayList<AidscIgnoreRuleBO> addIgnoreRuleAidsc(AidscIgnoreRuleBO aidscIgnoreRuleBO) {
    ArrayList<AidscIgnoreRuleBO> aidscIgnoreRuleBOArrayList = new ArrayList<>();
    List<String> policyIdList = CharSequenceUtil.split(aidscIgnoreRuleBO.getPolicyId(), StringPool.COMMA, 0, true,
        true);
    if (CollectionUtil.isNotEmpty(policyIdList)) {
      List<PolicyBehavior> policyBehaviorList = new LambdaQueryChainWrapper<>(this.policyBehaviorMapper).in(
          PolicyBehavior::getPolicyBehaviorId, policyIdList).list();
      if (CollectionUtil.isNotEmpty(policyBehaviorList)) {
        final List<IgnoreAccount> finalIgnoreAccountList = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(aidscIgnoreRuleBO.getIgnoreAccountList())) {
          List<IgnoreAccount> ignoreAccountList = aidscIgnoreRuleBO.getIgnoreAccountList().stream().filter(
                  el -> CharSequenceUtil.isNotBlank(el.getLoginUser()) && CharSequenceUtil.isNotBlank(el.getDip())
                      && ObjectUtil.isNotNull(el.getDport()))
              .collect(Collectors.toList());
          if (CollectionUtil.isNotEmpty(ignoreAccountList)) {
            finalIgnoreAccountList.addAll(this.resAccountMapper.getResAccountList(ignoreAccountList));
          }
        }
        for (PolicyBehavior behavior : policyBehaviorList) {
          AidscIgnoreRuleBO ruleBO = new AidscIgnoreRuleBO();
          ruleBO.setPolicyId(behavior.getPolicyBehaviorId());
          aidscIgnoreRuleBOArrayList.add(ruleBO);
          List<PolicyIgnoreRuleConfig> policyIgnoreRuleConfigList = JSONObject.parseArray(
              behavior.getPolicyBehaviorIgnoreRule(), PolicyIgnoreRuleConfig.class);
          if (CollectionUtil.isNotEmpty(aidscIgnoreRuleBO.getIgnoreIpList())) {
            policyIgnoreRuleConfigList.stream().filter(
                    el -> SourceEnum.SYSTEM.equals(el.getIgnoreRuleSource()) && PolicyIgnoreRuleClassEnum.IP.equals(
                        el.getIgnoreRuleClass()))
                .findAny().ifPresentOrElse(policyIgnoreRuleConfig -> {
                  Set<String> ignoreValueSet = CollectionUtil.newHashSet(policyIgnoreRuleConfig.getIgnoreValueList());
                  ignoreValueSet.addAll(aidscIgnoreRuleBO.getIgnoreIpList());
                  policyIgnoreRuleConfig.setIgnoreValueList(CollectionUtil.newArrayList(ignoreValueSet));
                }, () -> {
                  PolicyIgnoreRuleConfig policyIgnoreRuleConfig = new PolicyIgnoreRuleConfig();
                  policyIgnoreRuleConfig.setIgnoreRuleSource(SourceEnum.SYSTEM);
                  policyIgnoreRuleConfig.setIgnoreRuleClass(PolicyIgnoreRuleClassEnum.IP);
                  policyIgnoreRuleConfig.setIgnoreValueList(
                      CollectionUtil.newArrayList(aidscIgnoreRuleBO.getIgnoreIpList()));
                  policyIgnoreRuleConfigList.add(policyIgnoreRuleConfig);
                });
            ruleBO.setIgnoreIpList(aidscIgnoreRuleBO.getIgnoreIpList());
          }
          if (CollectionUtil.isNotEmpty(finalIgnoreAccountList)) {
            policyIgnoreRuleConfigList.stream().filter(
                    el -> SourceEnum.SYSTEM.equals(el.getIgnoreRuleSource()) && PolicyIgnoreRuleClassEnum.ACCOUNT.equals(
                        el.getIgnoreRuleClass()))
                .findAny().ifPresentOrElse(policyIgnoreRuleConfig -> {
                  Set<String> ignoreValueSet = CollectionUtil.newHashSet(policyIgnoreRuleConfig.getIgnoreValueList());
                  ignoreValueSet.addAll(
                      finalIgnoreAccountList.stream().map(IgnoreAccount::getAccountId).collect(Collectors.toList()));
                  policyIgnoreRuleConfig.setIgnoreValueList(CollectionUtil.newArrayList(ignoreValueSet));
                }, () -> {
                  PolicyIgnoreRuleConfig policyIgnoreRuleConfig = new PolicyIgnoreRuleConfig();
                  policyIgnoreRuleConfig.setIgnoreRuleSource(SourceEnum.SYSTEM);
                  policyIgnoreRuleConfig.setIgnoreRuleClass(PolicyIgnoreRuleClassEnum.ACCOUNT);
                  policyIgnoreRuleConfig.setIgnoreValueList(CollectionUtil.newArrayList(
                      finalIgnoreAccountList.stream().map(IgnoreAccount::getAccountId).collect(Collectors.toList())));
                  policyIgnoreRuleConfigList.add(policyIgnoreRuleConfig);
                });
            ruleBO.setIgnoreAccountList(finalIgnoreAccountList);
          }
          behavior.setPolicyBehaviorIgnoreRule(JSONUtil.toJsonStr(policyIgnoreRuleConfigList));
          this.policyBehaviorMapper.updateById(behavior);
        }
      }
    }
    return aidscIgnoreRuleBOArrayList;
  }

}
