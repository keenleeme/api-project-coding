package com.dbappsecurity.aas.boot;

import com.dbappsecurity.aas.module.resources.entity.enums.EnableStatusEnum;
import com.dbappsecurity.aas.module.risk.behavior.entity.config.RiskBehaviorSystemConfig;
import com.dbappsecurity.aas.module.risk.behavior.service.RiskBehaviorService;
import com.dbappsecurity.aas.module.system.config.service.SystemConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationListener;

/**
 * 行为风险映射IP和port关联关系初始化
 *
 * @author zhen.li
 * @ClassName RiskBehaviorIpPortRelationInit.java
 * @createTime 2023/12/27 16:35:00
 */
@Slf4j
public class RiskBehaviorIpPortRelationInit implements ApplicationListener<ApplicationReadyEvent> {

  @Override
  public void onApplicationEvent(ApplicationReadyEvent event) {
    ApplicationContext context = event.getApplicationContext();
    SystemConfigService systemConfigService = context.getBean(SystemConfigService.class);
    RiskBehaviorSystemConfig riskBehaviorSystemConfig = systemConfigService.getConfigBean(RiskBehaviorSystemConfig.class);
    // 判断行为风险映射IP和port关联关系初始化是否启用
    if (EnableStatusEnum.ENABLE.getValue().equals(riskBehaviorSystemConfig.getRiskBehaviorIpPortRelationInitEnable())) {
      long startMills = System.currentTimeMillis();
      // 将当前行为风险关联的ip和port关联关系数据初始化入库
      log.info("将行为风险关联的ip和port关联关系数据初始化入库");
      RiskBehaviorService riskBehaviorService = context.getBean(RiskBehaviorService.class);
      riskBehaviorService.riskBehaviorIpPortRelationInit();
      // 初始化完成之后，将行为风险关联的ip和port关联关系初始化功能停用
      log.info("初始化完成之后，将行为风险关联的ip和port关联关系初始化功能停用");
      riskBehaviorSystemConfig.setRiskBehaviorIpPortRelationInitEnable(EnableStatusEnum.DISABLE.getValue());
      systemConfigService.updateByConfigBean(riskBehaviorSystemConfig);
      log.info("行为风险关联的ip和port关联关系数据初始化耗时：{} ms", System.currentTimeMillis() - startMills);
    }
    // 判断行为风险ID和API资源ID关系表初始化是否启用
    if (EnableStatusEnum.ENABLE.getValue().equals(riskBehaviorSystemConfig.getRiskBehaviorResApiRelationInitEnable())) {
      long startMills = System.currentTimeMillis();
      // 将当前行为风险关联的行为风险ID和API资源ID关系表初始化入库
      log.info("将行为风险ID和API资源ID关系表初始化入库");
      RiskBehaviorService riskBehaviorService = context.getBean(RiskBehaviorService.class);
      riskBehaviorService.riskBehaviorResApiRelationInit();
      // 初始化完成之后，将行为风险ID和API资源ID关系表初始化功能停用
      log.info("初始化完成之后，将行为风险ID和API资源ID关系表初始化功能停用");
      riskBehaviorSystemConfig.setRiskBehaviorResApiRelationInitEnable(EnableStatusEnum.DISABLE.getValue());
      systemConfigService.updateByConfigBean(riskBehaviorSystemConfig);
      log.info("行为风险关联的行为风险ID和API资源ID数据初始化耗时：{} ms", System.currentTimeMillis() - startMills);
    }
  }
}
