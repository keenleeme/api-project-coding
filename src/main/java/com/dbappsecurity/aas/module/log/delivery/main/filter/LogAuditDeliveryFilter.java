package com.dbappsecurity.aas.module.log.delivery.main.filter;

import cn.hutool.core.collection.CollectionUtil;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 审计日志外送数据过滤器
 *
 * @author stream.shen
 * @ClassName LogAlarmDeliveryFilter.java
 * @createTime 2025/8/20 16:01:00
 */
@Slf4j
@Component
public class LogAuditDeliveryFilter extends AbstractLogDeliveryFilter {

  public LogAuditDeliveryFilter(List<ILogDeliveryFilterFactor> filterFactors) {
    super(filterFactors);
  }

  @Override
  public List<ILogDeliveryFilterFactor> loadFilterFactors(List<ILogDeliveryFilterFactor> filterFactors) {
    List<Class<?>> filterFactorClassList = CollectionUtil.newArrayList(
        LogDeliveryProtoAppFilterFactor.class,
        LogDeliveryAppStatusFilterFactor.class
    );
    return filterFactors.stream().filter(factor -> filterFactorClassList.contains(factor.getClass())).toList();
  }

}
