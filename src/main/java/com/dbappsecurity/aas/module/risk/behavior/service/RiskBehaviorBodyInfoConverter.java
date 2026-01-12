package com.dbappsecurity.aas.module.risk.behavior.service;

import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.metadata.property.ExcelContentProperty;
import com.dbappsecurity.aas.module.risk.behavior.entity.config.RiskBehaviorBodyInfoViewConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 行为风险主体信息excel转换器
 *
 * @author stream.shen
 * @ClassName RiskBehaviorBodyInfoConverter.java
 * @createTime 2023/1/29 19:02:00
 */
@Slf4j
@Component
public class RiskBehaviorBodyInfoConverter extends RiskBehaviorBodyInfoHandler implements Converter<String> {

  @Override
  public WriteCellData<?> convertToExcelData(String value, ExcelContentProperty contentProperty,
      GlobalConfiguration globalConfiguration) {
    try {
      RiskBehaviorBodyInfoViewConfig viewConfig = super.convert2ViewConfig(value);

      StringBuilder stringBuilder = new StringBuilder();
      if (CharSequenceUtil.isNotBlank(viewConfig.getIp())) {
        stringBuilder.append("IP：");
        stringBuilder.append(viewConfig.getIp());
        stringBuilder.append(" \n");
        stringBuilder.append("网段：");
        stringBuilder.append(viewConfig.getIpDictName());
      }

      if (CharSequenceUtil.isNotBlank(viewConfig.getAccountId())) {
        stringBuilder.append("账号：");
        stringBuilder.append(viewConfig.getAccountName());
        stringBuilder.append(" \n");
        stringBuilder.append("部门：");
        stringBuilder.append(viewConfig.getDepartmentName());
      }

      if(CharSequenceUtil.isNotBlank(viewConfig.getDataTagName())){
        stringBuilder.append("数据：");
        stringBuilder.append(viewConfig.getDataTagName());
      }

      if(CharSequenceUtil.isAllNotBlank(viewConfig.getApiMethod(),viewConfig.getApiPath())){
        stringBuilder.append("API：");
        stringBuilder.append(viewConfig.getApiMethod());
        stringBuilder.append(" ");
        stringBuilder.append(viewConfig.getApiPath());
      }

      return new WriteCellData<>(stringBuilder.toString());
    }catch (Exception e){
      log.error("行为风险主体信息excel转换失败，默认返回原始数据，原始数据为{}",value,e);
      return new WriteCellData<>(value);
    }
  }
}
