package com.dbappsecurity.aas.module.resources.entity;

import com.alibaba.excel.annotation.ExcelProperty;
import com.dbappsecurity.aas.common.json.Object2JsonStrConverter;
import com.dbappsecurity.aas.module.resources.entity.enums.ResStatusEnum;
import com.dbappsecurity.aas.module.resources.service.ResStatusConverter;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import java.util.Map;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * API资源 返回给前端的视图对象
 *
 * @author stream.shen
 * @createTime 2022/06/29 21:04:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
public class ResApiVO extends ResApi {

  /**
   * 文件资源数量
   */
  private Long resFileCount;

  /**
   * API资源数量
   */
  private Long resAccountCount;

  /**
   * 应用资源ID
   */
  private String appId;

  /**
   * 应用状态
   */
  @ExcelProperty(converter = ResStatusConverter.class)
  private ResStatusEnum appStatus;

  /**
   * 应用名称
   */
  private String appName;

  /**
   * 应用域名
   */
  private String appDomain;

  /**
   * 应用Ip_port
   */
  private String appIpPort;

  /**
   * 应用层协议
   */
  private String protoApp;

  /**
   * API接口路径分段信息
   */
  @JsonSerialize(converter = Object2JsonStrConverter.class)
  private Map<String, String> apiPathSegments;

  /**
   * api部署域主键ID
   */
  private String apiDestDomainId;

  /**
   * api访问域主键ID
   */
  private String apiSrcDomainId;

  /**
   * 脆弱性风险策略描述(用于Excel导出)
   */
  private String apiPolicyFragilityDesc;

  /**
   * 是否为API 是、否
   */
  private String aiInterpretationIsApiStr;

}
