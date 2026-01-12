package com.dbappsecurity.aas.module.log.delivery.main.filter;

import com.dbappsecurity.aas.module.log.delivery.main.config.LogDeliveryFilterDetail;
import com.dbappsecurity.aas.module.log.streaming.event.AbstractLogEvent;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;

/**
 * @author stream.shen
 * @ClassName AbstractLogDeliveryFilter.java
 * @createTime 2025/8/20 16:15:00
 */
@Slf4j
public abstract class AbstractLogDeliveryFilter {

  private final Set<ILogDeliveryFilterFactor> logDeliveryFilterFactorBiFunctionSet = new HashSet<>();

  public AbstractLogDeliveryFilter(List<ILogDeliveryFilterFactor> filterFactors){
    this.logDeliveryFilterFactorBiFunctionSet.addAll(this.loadFilterFactors(filterFactors));
  }

  public Boolean matchFilter(AbstractLogEvent logEvent, LogDeliveryFilterDetail filterDetail){
    for (ILogDeliveryFilterFactor factor : this.logDeliveryFilterFactorBiFunctionSet) {
      Boolean isMatch = factor.match(logEvent,filterDetail);
      if(Boolean.FALSE.equals(isMatch)){
        return false;
      }
    }
    return true;
  }

  /**
   * 加载日志外送过滤因子到内存中
   *
   * @param filterFactors	全量过滤因子 需要根据审计日志和告警日志区分加载
   * @return java.util.List<com.dbappsecurity.aas.module.log.delivery.main.filter.ILogDeliveryFilterFactor> 过滤后的过滤因子
   * @throws
   * @author stream.shen
   * @date 2025/8/20 17:01
  */
  public abstract List<ILogDeliveryFilterFactor> loadFilterFactors(List<ILogDeliveryFilterFactor> filterFactors);

}
