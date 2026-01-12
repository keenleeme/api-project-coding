package com.dbappsecurity.aas.common.jni;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 策略匹配本地方法
 *
 * @author zhen.li
 * @ClassName PolicyMatchNativeService.java
 * @createTime 2023/3/20 16:56:00
 */
public class PolicyMatchNativeService {

  private static final Logger log = LoggerFactory.getLogger(PolicyMatchNativeService.class);

  static {
    log.info(">>> >>> >>> 加载策略匹配动态链接库开始 <<< <<< <<<");
    System.load("/aas/backend/pub_lib/libeng_minaud.so");
    log.info(">>> >>> >>> 加载策略匹配动态链接库成功 <<< <<< <<<");
  }

  /**
   * 黑白名单资源过滤
   *
   * @param filterRuleList 过滤规则集合
   * @param filterBodyInfo 过滤主体信息
   *
   * @return java.lang.String
   *
   * @author zhen.li
   * @date 2023/3/20 17:14
   */
  public static native String blackWhiteResourceFilter(String filterRuleList, String filterBodyInfo);

}
