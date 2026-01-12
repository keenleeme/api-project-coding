package com.dbappsecurity.aas.module.report.query.registry;

import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.exception.ServiceException;
import com.dbappsecurity.aas.module.report.query.annotation.ReportData;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanCreationException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.core.annotation.MergedAnnotations;
import org.springframework.stereotype.Component;
import org.springframework.util.ReflectionUtils;

/**
 * 报表数据编码注册中心
 *
 * @author spike.wang
 * @ClassName ReportCodeRegistry.java
 * @createTime 2022/6/21 16:01:00
 */
@Slf4j
@Component
public class ReportCodeRegistry implements BeanPostProcessor {

  private final Map<String, ReportQueryableEntry> registry;

  public ReportCodeRegistry() {
    this.registry = new HashMap<>();
  }

  /**
   * 通过报表编码查询注册项，如果不存在则抛异常
   *
   * @param reportCode 报表编码
   *
   * @return com.dbappsecurity.aas.module.report.query.registry.ReportQueryableEntry 报表查询方法注册项，如果不存在则抛异常
   *
   * @throws ServiceException 根据报表编码找不到报表项
   * @author spike.wang
   * @date 2022/6/21 16:42
   */
  public ReportQueryableEntry getEntryByReportCode(String reportCode) {
    ReportQueryableEntry reportQueryableEntry = this.registry.get(reportCode);
    if (reportQueryableEntry == null) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.REPORT_CODE_NOT_EXISTS,
          (Object[]) new String[]{reportCode});
    }

    return reportQueryableEntry;
  }

  /**
   * 获取所有支持的报表数据编码
   *
   * @return java.util.Set<java.lang.String> 所有支持的报表数据编码
   *
   * @author spike.wang
   * @date 2022/6/21 17:18
   */
  public Set<String> getAllReportCodes() {
    return this.registry.keySet();
  }

  @Override
  public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
    //此bean的实际的class，直接获取class的话可能会获取到被增强后的class
    Class<?> targetClass = AopUtils.getTargetClass(bean);
    //扫描class中的所有方法，找到被@ReportData注解修饰的方法
    ReflectionUtils.doWithMethods(targetClass, method -> {
      ReportData reportDataAnnotation = AnnotationUtils.findAnnotation(method, ReportData.class);
      if (reportDataAnnotation != null) {
        String reportDataCode = reportDataAnnotation.value();
        ReportQueryableEntry registerEntry = new ReportQueryableEntry();
        registerEntry.setReportCode(reportDataCode)
            .setBean(bean)
            .setMethod(method)
            .setHasParameter(method.getParameterCount() > 0);
        ReportQueryableEntry oldEntry = this.registry.put(reportDataCode, registerEntry);
        //如果map返回了非空对象，则说明此报表编码已经注册过了，只会在开发过程中出现，属于很严重的错误，此时直接阻止启动过程，解决了此问题才能继续下去
        if (oldEntry != null) {
          throw new BeanCreationException(
              "报表编码【" + reportDataCode + "】重复注册：" + method + "与"
                  + oldEntry.getMethod() + "重复");
        }
      }
    }, method -> MergedAnnotations.from(method).isPresent(ReportData.class));

    //只是把bean的内部方法扫一遍过一下，不对bean做其他处理
    return BeanPostProcessor.super.postProcessAfterInitialization(bean, beanName);
  }

}
