package com.dbappsecurity.aas.module.risk.behavior.entity.config;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditQuery.ApiPathQueryCondition;
import com.dbappsecurity.aas.module.audit.log.entity.json.ApiIds2PathSegmentsConverter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.List;
import lombok.Data;

/**
 * 行为风险主体信息格式类
 *
 * @author stream.shen
 * @ClassName RiskBehaviorBodyInfoConfig.java
 * @createTime 2022/12/29 14:51:00
 */
@Data
public class RiskBehaviorBodyInfoConfig {

  /**
   * api请求方式
   */
  private String apiMethod;

  /**
   * api路径
   */
  private String apiPath;

  /**
   * IP
   */
  private String ip;
  /**
   * 账号资源主键名称
   */
  private String accountName;

  /**
   * 应用Ip
   */
  private String dip;
  /**
   * 应用端口
   */
  private Integer dport;
  /**
   * 数据标签(英文逗号隔开)
   */
  private String dataTagNameList;
  /**
   * API主键ID
   */
  private String apiId;

  /**
   * API路径sql查询条件，用于行为风险详情页面查询API维度数据
   */
  @JsonIgnore
  private ApiPathQueryCondition apiPathQueryCondition;

  public void generateApiPathQueryCondition(){
    if(CharSequenceUtil.isBlank(this.apiId)){
      return;
    }
    List<ApiPathQueryCondition> apiPathQueryConditionList =  ApiIds2PathSegmentsConverter
        .getInstance()
        .convert(apiId);
    this.apiPathQueryCondition = CollectionUtil.getFirst(apiPathQueryConditionList);
  }

}
