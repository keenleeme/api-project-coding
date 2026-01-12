package com.dbappsecurity.aas.module.report.query.cache;

import cn.hutool.core.util.ArrayUtil;
import com.dbappsecurity.aas.module.report.query.entity.ReportQueryDTO;
import com.dbappsecurity.aas.module.report.query.annotation.ReportData;
import java.lang.reflect.Method;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.stereotype.Component;

/**
 * 报表缓存条件判断工具
 *
 * @author spike.wang
 * @ClassName ReportCacheConditionHelper.java
 * @createTime 2022/6/22 14:00:00
 */
@Slf4j
@Component
public class ReportCacheConditionHelper {

  /**
   * 判断报表查询方法是否走缓存
   *
   * @param args         报表查询方法入参
   * @param targetMethod 报表查询方法
   *
   * @return boolean true - 报表查询方法可以被缓存管理，false - 报表查询方法不能被缓存管理
   *
   * @author spike.wang
   * @date 2022/6/22 14:12
   */
  public boolean cacheable(Method targetMethod, Object[] args) {
    ReportData reportDataAnnotation = AnnotationUtils.findAnnotation(targetMethod, ReportData.class);
    if (reportDataAnnotation != null && !reportDataAnnotation.cacheable()) {
      log.trace("报表查询方法注解@ReportData设置了不走缓存");
      return false;
    }

    if (ArrayUtil.isEmpty(args)) {
      //报表查询方法无参，所以无法判断时间范围是否包含未来，所以不走缓存
      log.trace("报表查询方法入参为空，不走缓存");
      return false;
    }

    Object firstArg = args[0];
    if (!(firstArg instanceof ReportQueryDTO)) {
      //第一个参数不是ReportQueryDTO，也就没法判断查询时间范围，不走缓存
      log.trace("报表查询方法入参第一个参数不是ReportQueryDTO，不走缓存");
      return false;
    }

    ReportQueryDTO reportQueryDTO = (ReportQueryDTO) firstArg;
    if (!reportQueryDTO.isPast()) {
      log.trace("报表入参reportQueryDTO查询范围不是过去的时间，不走缓存");
      return false;
    }

    log.trace("报表查询缓存条件全部满足");
    return true;
  }


}
