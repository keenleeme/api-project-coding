package com.dbappsecurity.aas.module.audit.log.entity.json;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.alibaba.fastjson.JSONObject;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditQuery.BehaviorQueryCondition;
import com.dbappsecurity.aas.module.audit.log.mapper.LogAlarmMapper;
import com.dbappsecurity.aas.module.policy.behavior.entity.config.PolicyBehaviorBodyClassEnum;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehavior;
import com.dbappsecurity.aas.module.risk.behavior.entity.config.RiskBehaviorBodyInfoConfig;
import com.dbappsecurity.aas.module.risk.behavior.mapper.RiskBehaviorMapper;
import com.fasterxml.jackson.databind.util.StdConverter;
import java.util.ArrayList;
import java.util.List;

import lombok.extern.slf4j.Slf4j;

/**
 * riskBehaviorId转换数据库查询条件转换器
 *
 * @author stream.shen
 * @ClassName riskBehaviorId2BehaviorQueryConverter.java
 * @createTime 2023/2/20 11:17:00
 */
@Slf4j
public class RiskBehaviorId2BehaviorQueryConverter extends StdConverter<String, BehaviorQueryCondition> {

  private static volatile RiskBehaviorId2BehaviorQueryConverter instance;

  private static RiskBehaviorMapper riskBehaviorMapper;

  private static LogAlarmMapper logAlarmMapper;

  public RiskBehaviorId2BehaviorQueryConverter() {
    if (riskBehaviorMapper == null) {
      riskBehaviorMapper = SpringUtil.getBean("riskBehaviorMapper", RiskBehaviorMapper.class);
    }
    if (logAlarmMapper == null) {
      logAlarmMapper = SpringUtil.getBean("logAlarmMapper", LogAlarmMapper.class);
    }
  }

  @Override
  public BehaviorQueryCondition convert(String s) {
    BehaviorQueryCondition queryCondition = new BehaviorQueryCondition();
    RiskBehavior riskBehavior = riskBehaviorMapper.selectById(s);
    if (ObjectUtil.isNotNull(riskBehavior)) {
      queryCondition.setPolicyId(riskBehavior.getPolicyBehaviorId());
      RiskBehaviorBodyInfoConfig bodyInfoConfig = JSONObject.parseObject(riskBehavior.getRiskBehaviorBodyInfo(),
          RiskBehaviorBodyInfoConfig.class);
      switch (riskBehavior.getRiskBehaviorBodyClass()) {
        case IP:
          queryCondition.setBodyClass(PolicyBehaviorBodyClassEnum.IP);
          queryCondition.setSip(bodyInfoConfig.getIp());
          break;
        case ACCOUNT:
          queryCondition.setBodyClass(PolicyBehaviorBodyClassEnum.ACCOUNT);
          queryCondition.setDport(bodyInfoConfig.getDport());
          queryCondition.setDip(bodyInfoConfig.getDip());
          queryCondition.setLoginUser(bodyInfoConfig.getAccountName());
          break;
        case DATA_TAG:
          queryCondition.setBodyClass(PolicyBehaviorBodyClassEnum.DATA_TAG);
          queryCondition.setDataTagNameList(bodyInfoConfig.getDataTagNameList());
          break;
        case API:
          queryCondition.setBodyClass(PolicyBehaviorBodyClassEnum.API);
          bodyInfoConfig.generateApiPathQueryCondition();
          queryCondition.setApiPathQueryCondition(bodyInfoConfig.getApiPathQueryCondition());
          break;
        default:
          log.warn("RiskBehaviorBodyClass数据异常，默认返回null");
          return null;
      }
    }
    return queryCondition;
  }

  public static RiskBehaviorId2BehaviorQueryConverter getInstance(){
    if (instance == null) {
      synchronized (RiskBehaviorId2BehaviorQueryConverter.class) {
        if (instance == null) {
          instance = new RiskBehaviorId2BehaviorQueryConverter();
        }
        return instance;
      }
    }
    return instance;
  }

}
