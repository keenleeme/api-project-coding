package com.dbappsecurity.aas.module.system.filterRule.annotation;

import cn.hutool.core.text.CharSequenceUtil;
import com.dbappsecurity.aas.module.audit.log.entity.enums.YesNoEnum;
import com.dbappsecurity.aas.module.system.filterRule.entity.FilterRuleBO;
import com.dbappsecurity.aas.module.system.filterRule.service.AsyncResourceFilterService;
import com.dbappsecurity.aas.module.system.filterRule.util.ThreadLocalUtil;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * 资产过滤切面处理
 *
 * @author zhen.li
 * @ClassName ResourceFilterAspect.java
 * @createTime 2023/3/23 16:03:00
 */
@Aspect
@Component
public class ResourceFilterAspect {

  private static final Logger log = LoggerFactory.getLogger(ResourceFilterAspect.class);

  /**
   * 用来存储需要执行资产过滤的规则ID
   */
  public static final List<Object> filterRuleIds = Collections.synchronizedList(new ArrayList<>());

  private final AsyncResourceFilterService asyncResourceFilterService;

  public ResourceFilterAspect(AsyncResourceFilterService asyncResourceFilterService) {
    this.asyncResourceFilterService = asyncResourceFilterService;
  }

  @Pointcut("@annotation(com.dbappsecurity.aas.module.system.filterRule.annotation.ResourceFilter)")
  public void pointcut() {
  }

  @Around("pointcut()")
  public Object filter(ProceedingJoinPoint pjp) throws Throwable {
    Object result;
    try {
      result = pjp.proceed();
      // 异步执行资产过滤功能
      // 从ThreadLocal中获取当前请求参数的过滤规则配置
      FilterRuleBO filterRuleConfig = (FilterRuleBO) ThreadLocalUtil.get("filterRuleConfig");
      // 判断是否需要执行资产过滤功能
      // 获取过滤规则状态
      Integer filterRuleStatus = filterRuleConfig.getFilterRuleStatus();
      if (YesNoEnum.NO.getValue().equals(filterRuleStatus)) {
        log.info("过滤规则为禁用状态，不需要执行资产过滤功能");
        return result;
      }
      // 获取清理历史脏数据标识
      Integer clearHistoryData = filterRuleConfig.getClearHistoryData();
      // 如果不清理历史脏数据，则不需要执行资产过滤任务
      if (YesNoEnum.NO.getValue().equals(clearHistoryData)) {
        log.info("用户选择不清理历史数据，则不需要执行资产过滤任务");
        return result;
      }
      String filterRuleId = filterRuleConfig.getFilterRuleId();
      List<String> filterRuleIdList = CharSequenceUtil.split(filterRuleId, ",");
      List<String> execFilterRuleIds = new ArrayList<>(filterRuleIdList);
      for (String ruleId : filterRuleIdList) {
        if (!filterRuleIds.contains(ruleId)) {
          log.debug("1分钟内未添加过该任务：{}", ruleId);
          filterRuleIds.add(ruleId);
        } else {
          execFilterRuleIds.remove(ruleId);
          log.info("1分钟内已添加过该任务：{}，不再重复添加", ruleId);
        }
      }
      log.debug("异步执行资产过滤任务");
      asyncResourceFilterService.asyncHandleResourceFilter(CharSequenceUtil.join(",", execFilterRuleIds));
    } catch (Throwable throwable) {
      log.error("新增/删除流量过滤规则异常：", throwable);
      throw throwable;
    } finally {
      // 接口执行完毕或者抛异常之后，要将当前线程存储的数据从ThreadLocal中删除，防止内存泄漏
      ThreadLocalUtil.remove();
    }
    return result;
  }
}
