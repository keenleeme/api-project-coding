package com.dbappsecurity.aas.module.risk.behavior.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditQuery.AppIpPortQueryCondition;
import com.dbappsecurity.aas.module.resources.entity.ResAccount;
import com.dbappsecurity.aas.module.resources.entity.ResApp;
import com.dbappsecurity.aas.module.resources.service.ResAccountService;
import com.dbappsecurity.aas.module.resources.service.ResAppService;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorAccountIdQueryCondition;
import com.fasterxml.jackson.databind.util.StdConverter;
import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * 行为风险主体账号信息转换器
 *
 * @author stream.shen
 * @ClassName RiskBehaviorBodyAccountIdConverter.java
 * @createTime 2023/2/7 14:51:00
 */
@Component
public class RiskBehaviorBodyAccountIdHandler extends StdConverter<String, List<RiskBehaviorAccountIdQueryCondition>> {

  private static ResAccountService resAccountService;

  private static ResAppService resAppService;

  @Override
  public List<RiskBehaviorAccountIdQueryCondition> convert(String s) {
    List<String> accountIdList = CharSequenceUtil.split(s, StringPool.COMMA, 0, true, true);
    if (CollectionUtil.isEmpty(accountIdList)) {
      return CollectionUtil.empty(List.class);
    }
    List<RiskBehaviorAccountIdQueryCondition> conditionList = new ArrayList<>();
    for (String s1 : accountIdList) {
      ResAccount account = resAccountService.getById(s1);
      RiskBehaviorAccountIdQueryCondition condition = new RiskBehaviorAccountIdQueryCondition();
      if (null == account) {
        condition.setAccountName("-1");
        condition.setAppIpPort(List.of(new AppIpPortQueryCondition("-1", -1)));
        conditionList.add(condition);
        continue;
      }
      ResApp app = resAppService.getById(account.getAppId());
      condition.setAccountName(account.getAccountValue());
      if (ObjectUtil.isNotNull(app)) {
        condition.setAppIpPort(app.getAppIpPortQueryCondition());
      } else {
        condition.setAppIpPort(List.of(new AppIpPortQueryCondition("-1", -1)));
      }
      conditionList.add(condition);
    }
    return conditionList;
  }

  @EventListener(classes = ApplicationStartedEvent.class)
  public void init() {
    this.resAccountService = SpringUtil.getBean("resAccountService", ResAccountService.class);
    this.resAppService = SpringUtil.getBean("resAppService", ResAppService.class);
  }

}
