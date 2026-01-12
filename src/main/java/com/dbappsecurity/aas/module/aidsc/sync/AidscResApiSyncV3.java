package com.dbappsecurity.aas.module.aidsc.sync;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.module.aidsc.AidscResDeliveryConditionQuery;
import com.dbappsecurity.aas.module.system.config.service.SystemConfigService;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * API资产上报
 *
 * @author stream.shen
 * @ClassName AidscResApiSyncV3.java
 * @createTime 2025/8/18 19:55:00
 */
@Component
@Slf4j
public class AidscResApiSyncV3 extends AidscResAbstractSyncV3<AidscResDeliveryConditionQuery> {


  public AidscResApiSyncV3(SystemConfigService systemConfigService, JdbcTemplate postgresJdbcTemplate,
      AppConfig appConfig) {
    super(systemConfigService, "app", postgresJdbcTemplate, appConfig.getAidsc().getResApiDelivery());
  }

  @Override
  public String getKafkaTopic(AidscResDeliveryConditionQuery aidscResDeliveryConditionQuery) {
    return aidscResDeliveryConditionQuery.getTopic();
  }

  @Override
  public void dataDeal(Map<String, Object> data, AidscResDeliveryConditionQuery aidscResDeliveryConditionQuery) {
    data.put("version", aidscResDeliveryConditionQuery.getVersion());
    Object appName = data.get("app_name");
    if(appName != null){
      data.put("app_name",this.quote((String) appName));
    }
    Object appDomain = data.get("app_domain");
    if(appDomain != null){
      data.put("app_domain",this.quote((String) appDomain));
    }
    Object apiPath = data.get("api_path");
    if(apiPath != null){
      data.put("api_path",this.quote((String) apiPath));
    }
    Object apiName = data.get("api_name");
    if(apiName != null){
      data.put("api_name",this.quote((String) apiName));
    }
  }

  @Override
  public List<SqlWithParams> generateFinalSql(AidscResDeliveryConditionQuery aidscResDeliveryConditionQuery,
      String sqlTemplate) {
    List<String> appIds = aidscResDeliveryConditionQuery.getAppIds();
    if (CollectionUtil.isEmpty(appIds)) {
      return CollectionUtil.newArrayList(new SqlWithParams(CharSequenceUtil.replace(sqlTemplate, "'#{where}'", ""),new Object[0]));
    } else {
      return CollectionUtil.split(appIds, 300).stream().map(el -> {
        String replacement = "WHERE t1.app_id IN (" + el.stream().map(el1->"?").collect(Collectors.joining(",")) + ")";
        return new SqlWithParams(CharSequenceUtil.replace(sqlTemplate, "'#{where}'", replacement),el.toArray());
      }).toList();
    }
  }
}
