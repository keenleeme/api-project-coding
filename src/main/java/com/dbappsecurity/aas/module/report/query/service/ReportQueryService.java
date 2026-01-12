package com.dbappsecurity.aas.module.report.query.service;

import cn.hutool.core.map.MapUtil;
import cn.hutool.core.thread.ExecutorBuilder;
import cn.hutool.core.thread.RejectPolicy;
import cn.hutool.core.thread.ThreadFactoryBuilder;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.ttl.threadpool.TtlExecutors;
import com.dbappsecurity.aas.exception.ServiceException;
import com.dbappsecurity.aas.module.report.query.entity.ReportQueryDTO;
import com.dbappsecurity.aas.module.report.query.entity.ReportResultVO;
import com.dbappsecurity.aas.module.report.query.registry.ReportCodeRegistry;
import com.dbappsecurity.aas.module.report.query.registry.ReportQueryableEntry;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.ReflectionUtils;

/**
 * 报表查询服务
 *
 * @author spike.wang
 * @ClassName ReportQueryService.java
 * @createTime 2022/6/20 10:56:00
 */
@Slf4j
@Service
public class ReportQueryService {

  private final ReportCodeRegistry reportCodeRegistry;

  private final ExecutorService reportQueryExecutorService;

  public ReportQueryService(ReportCodeRegistry reportCodeRegistry, @Value("${dbPoolSize.pg:10}") Integer pgDbPoolSize) {
    this.reportCodeRegistry = reportCodeRegistry;
    this.reportQueryExecutorService = this.buildReportQueryExecutorService(pgDbPoolSize);
  }

  /**
   * 构建报表查询异步线程池
   *
   * @return java.util.concurrent.ExecutorService 构建出来的报表查询异步线程池
   *
   * @author spike.wang
   * @date 2023/8/8 10:23
   */
  private ExecutorService buildReportQueryExecutorService(Integer pgDbPoolSize) {
    ThreadFactory threadFactory = ThreadFactoryBuilder.create()
        .setNamePrefix("report-query-async-")
        .setUncaughtExceptionHandler((t, e) -> log.warn("报表查询线程{}异常", t.getName(), e))
        .build();
    ThreadPoolExecutor threadPoolExecutor = ExecutorBuilder.create()
        .setCorePoolSize(0)
        .setMaxPoolSize(pgDbPoolSize)
        .setKeepAliveTime(0L)
        .useSynchronousQueue()
        .setThreadFactory(threadFactory)
        .setHandler(RejectPolicy.CALLER_RUNS.getValue())
        .build();

    ExecutorService ttlExecutorService = TtlExecutors.getTtlExecutorService(threadPoolExecutor);
    log.info("已创建报表查询线程池，最大线程数{}", pgDbPoolSize);

    return ttlExecutorService;
  }

  /**
   * 查询报表数据
   *
   * @param reportQueryDTO 报表查询通用参数
   *
   * @return com.dbappsecurity.aas.module.report.query.entity.ReportResultVO 报表查询结果
   *
   * @throws ServiceException 报表项不存在，或查询失败
   * @author spike.wang
   * @date 2022/6/21 17:26
   */
  public ReportResultVO getReport(ReportQueryDTO reportQueryDTO) {
    ReportResultVO reportResultVO = new ReportResultVO();
    Set<String> reportDataCodeSet = reportQueryDTO.getReportDataCode();

    List<Callable<Map<String, Object>>> callableList = reportDataCodeSet.stream()
        .map(reportDataCode ->
            (Callable<Map<String, Object>>) () -> this.callReport(reportDataCode, reportQueryDTO))
        .collect(Collectors.toList());

    List<Future<Map<String, Object>>> futureList;
    try {
      futureList = this.reportQueryExecutorService.invokeAll(callableList);
    } catch (InterruptedException e) {
      log.warn("等待全部报表查询结束时被中断", e);
      Thread.currentThread().interrupt();
      futureList = Collections.emptyList();
    }

    Map<String, Object> reportDataMap = futureList.stream()
        .map(this::getReportFuture)
        .filter(ObjectUtil::isNotNull)
        .flatMap(el -> el.entrySet().stream())
        .collect(Collectors.toMap(Entry::getKey, Entry::getValue));
    reportResultVO.getResultDataMap().putAll(reportDataMap);

    return reportResultVO;
  }

  /**
   * 调用报表查询，执行查询逻辑并返回结果
   *
   * @param reportDataCode 报表数据编码
   * @param reportQueryDTO 报表查询入参
   *
   * @return java.util.Map<java.lang.String, java.lang.Object> 报表查询结果
   *
   * @author spike.wang
   * @date 2023/8/8 10:52
   */
  private Map<String, Object> callReport(String reportDataCode, ReportQueryDTO reportQueryDTO) {
    ReportQueryableEntry queryableEntry = this.reportCodeRegistry.getEntryByReportCode(reportDataCode);
    Object bean = queryableEntry.getBean();
    Method method = queryableEntry.getMethod();
    Object[] parameters = queryableEntry.isHasParameter() ? new Object[]{reportQueryDTO} : new Object[0];
    Object reportData = ReflectionUtils.invokeMethod(method, bean, parameters);

    return MapUtil.of(reportDataCode, reportData);
  }

  /**
   * 获取报表异步查询结果
   *
   * @param future 报表查询的Future
   *
   * @return V 报表查询结果
   *
   * @author spike.wang
   * @date 2023/8/8 10:53
   */
  private <V> V getReportFuture(Future<V> future) {
    try {
      return future.get();
    } catch (ExecutionException e) {
      log.warn("报表查询失败", e);
    } catch (InterruptedException e) {
      log.warn("等待报表项查询时被中断", e);
      Thread.currentThread().interrupt();
    }

    return null;
  }


}
