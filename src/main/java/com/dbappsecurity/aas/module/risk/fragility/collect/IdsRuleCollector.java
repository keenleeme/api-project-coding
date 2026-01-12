package com.dbappsecurity.aas.module.risk.fragility.collect;

import com.dbappsecurity.aas.module.risk.fragility.service.PolicyIdsRuleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * @Classname :  IdsRuleCollector
 * @Description : 服务启动时解析ids规则文件
 * @Date :2023/7/3 14:25
 * @Created by   : lion.li
 */
@Component
@Slf4j
public class IdsRuleCollector {

  private final PolicyIdsRuleService policyIdsRuleService;

  public IdsRuleCollector(PolicyIdsRuleService policyIdsRuleService) {
    this.policyIdsRuleService = policyIdsRuleService;
  }
  @EventListener(ApplicationStartedEvent.class)
  public void initIdsRule(){
    try {
      if (policyIdsRuleService.checkIdsRuleFile()){
        policyIdsRuleService.loadIdsRule();
      }
    } catch (Exception e) {
      log.error("加载ids规则文件失败: "+e);
    }
  }

}
