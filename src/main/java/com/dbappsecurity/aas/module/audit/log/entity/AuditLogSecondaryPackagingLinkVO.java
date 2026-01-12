package com.dbappsecurity.aas.module.audit.log.entity;

import cn.hutool.core.map.MapUtil;
import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 数据信息类型(二次封装)行为风险数据库查询实体类
 *
 * @author stream.shen
 * @ClassName AuditLogSecondaryPackagingLinkVO.java
 * @createTime 2023/3/22 9:46:00
 */
@Data
@Accessors(chain = true)
public class AuditLogSecondaryPackagingLinkVO implements Serializable {

  /**
   * 目的IP(应用IP)
   */
  private String dip;

  /**
   * 目的端口(应用端口)
   */
  private Integer dport;

  /**
   * 应用域名
   */
  private String reqDomain;

  /**
   * 源IP(访问IP)
   */
  private String sip;

  /**
   * 源端口
   */
  private Integer sport;

  /**
   * 账号
   */
  private String loginUser;

  /**
   * 主体信息 ${sip}-${loginUser}
   */
  private String bodyInfo;

  /**
   * API请求方式
   */
  private String httpMethod;

  /**
   * API路径分片
   */
  private Map<String, String> apiPathSegments;

  /**
   * 聚合(交集)后的数据标签命中详细信息
   */
  private Map<String, List<String>> intersectionDataTagHitDetails;

  /**
   * api访问数量
   */
  private Long apiVisitNum;


  public String getApiPath() {
    if (MapUtil.isEmpty(apiPathSegments)) {
      return "/";
    } else {
      return "/" + apiPathSegments.keySet().stream().map(Integer::valueOf).sorted()
          .map(el -> Optional.ofNullable(this.apiPathSegments.get(String.valueOf(el))).orElse("")).collect(Collectors.joining("/"));
    }
  }

}
