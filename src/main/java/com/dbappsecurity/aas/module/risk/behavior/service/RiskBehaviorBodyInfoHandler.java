package com.dbappsecurity.aas.module.risk.behavior.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.dbappsecurity.aas.module.dict.ip.entity.DictIp;
import com.dbappsecurity.aas.module.dict.ip.service.DictIpService;
import com.dbappsecurity.aas.module.resources.entity.ResApi;
import com.dbappsecurity.aas.module.resources.mapper.ResApiMapper;
import com.dbappsecurity.aas.module.resources.service.ResAccountService;
import com.dbappsecurity.aas.module.risk.behavior.entity.config.RiskBehaviorBodyInfoConfig;
import com.dbappsecurity.aas.module.risk.behavior.entity.config.RiskBehaviorBodyInfoViewConfig;
import com.fasterxml.jackson.databind.util.StdConverter;
import java.util.List;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;


/**
 * 行为风险主体信息处理器
 * <br>
 * 用于根据原始主题信息丰富网段和部门信息。 如果主体信息为IP，则丰富对应的网段名称，查询不到默认显示互联网。 如果主体信息为账号，则丰富对应的部门名称，部门名称存在多级拼接。 实现StdConverter可用于json序列化注解。
 * 对外提供静态方法。
 *
 * @author stream.shen
 * @ClassName RiskBehaviorBodyInfoHandler.java
 * @createTime 2023/1/4 20:15:00
 */
@Slf4j
@Component
public class RiskBehaviorBodyInfoHandler extends StdConverter<String, String> {

  private static DictIpService dictIpService;

  private static ResAccountService resAccountService;

  private static ResApiMapper resApiMapper;

  @Override
  public String convert(String s) {
    return JSONUtil.toJsonStr(convert2ViewConfig(s));
  }

  public RiskBehaviorBodyInfoViewConfig convert2ViewConfig(String s) {
    try {
      RiskBehaviorBodyInfoConfig config = JSONObject.parseObject(s, RiskBehaviorBodyInfoConfig.class);
      RiskBehaviorBodyInfoViewConfig viewConfig = new RiskBehaviorBodyInfoViewConfig();
      viewConfig.setIpDictName("--");
      viewConfig.setDepartmentName("--");
      if (CharSequenceUtil.isNotBlank(config.getIp())) {
        List<DictIp> dictIpList = dictIpService.getDomainByDictIpReturnList(config.getIp());
        viewConfig.setIp(config.getIp());
        if(CollectionUtil.isNotEmpty(dictIpList)){
          viewConfig.setIpDictId(dictIpList.stream().map(DictIp::getIpDictId).collect(Collectors.joining(StringPool.COMMA)));
          viewConfig.setIpDictName(dictIpList.stream().map(DictIp::getIpDictName).collect(Collectors.joining(StringPool.COMMA)));
        }else {
          viewConfig.setIpDictId("--");
          viewConfig.setIpDictName("互联网");
        }
      }
      if (CharSequenceUtil.isAllNotBlank(config.getDip(), config.getAccountName()) && ObjectUtil.isNotNull(
          config.getDport())) {
        RiskBehaviorBodyInfoViewConfig dbViewConfig = resAccountService.getRiskBehaviorBodyInfoViewConfig(
            config);
        if (ObjectUtil.isNotNull(dbViewConfig)) {
          viewConfig.setAccountId(dbViewConfig.getAccountId());
          viewConfig.setAccountName(dbViewConfig.getAccountName());
          viewConfig.setDepartmentName(dbViewConfig.getDepartmentName());
        }else {
          viewConfig.setAccountId("--");
          viewConfig.setAccountName(config.getAccountName());
          viewConfig.setDepartmentName("--");
        }
      }
      if(CharSequenceUtil.isNotBlank(config.getDataTagNameList())){
        viewConfig.setDataTagName(CharSequenceUtil.replace(config.getDataTagNameList(),StringPool.COMMA,"、"));
      }
      if (CharSequenceUtil.isNotBlank(config.getApiId()) && CharSequenceUtil.isAllBlank(config.getApiMethod(),config.getApiPath())){
        ResApi resApi = this.resApiMapper.selectById(config.getApiId());
        if(resApi != null){
          viewConfig.setApiId(config.getApiId());
          viewConfig.setApiMethod(resApi.getApiMethod());
          viewConfig.setApiPath(resApi.getApiPath());
        }
      }else {
        viewConfig.setApiId(config.getApiId());
        viewConfig.setApiMethod(config.getApiMethod());
        viewConfig.setApiPath(config.getApiPath());
      }

      return viewConfig;
    } catch (Exception e) {
      log.error("构建行为风险主体信息视图类异常，原始数据为：{}", s, e);
      return new RiskBehaviorBodyInfoViewConfig();
    }
  }

  @EventListener(classes = ApplicationStartedEvent.class)
  public void init() {
    this.dictIpService = SpringUtil.getBean("dictIpService", DictIpService.class);
    this.resAccountService = SpringUtil.getBean("resAccountService", ResAccountService.class);
    this.resApiMapper = SpringUtil.getBean("resApiMapper", ResApiMapper.class);
  }

}
