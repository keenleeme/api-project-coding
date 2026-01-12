package com.dbappsecurity.aas.module.risk.behavior.entity;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.map.MapUtil;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 二次封装视图类
 *
 * @author stream.shen
 * @ClassName SecondaryPackagingVO.java
 * @createTime 2023/4/12 15:17:00
 */
@Data
@Accessors(chain = true)
public class SecondaryPackagingVO implements Serializable {

  /**
   * 访问链路key
   */
  @JsonIgnore
  private String secondaryPackingKey;

  /**
   * 访问ip(来源ip)
   */
  private String sip;

  /**
   * API请求方式
   */
  private String apiMethod;

  /**
   * API路径
   */
  private String apiUrl;

  /**
   * 应用域名
   */
  private String appDomain;

  /**
   *
   */
  private String dip;

  /**
   * 应用端口
   */
  private Integer dport;

  /**
   * 账号信息
   */
  private String loginUser;

  /**
   * API访问数量
   */
  private Long apiVisitNum;

  /**
   * 聚合(交集)后的数据标签命中详细信息
   */
  @JsonIgnore
  private Map<String, List<String>> intersectionDataTagHitDetails;

  public List<DataTagHitDetailsInfo> getDataTagHitDetailsInfoList() {
    if (MapUtil.isEmpty(this.intersectionDataTagHitDetails)) {
      return CollectionUtil.empty(List.class);
    } else {
      return this.intersectionDataTagHitDetails.entrySet().stream().map(
          el -> new DataTagHitDetailsInfo().setDataTagName(el.getKey())
              .setDataTagDistinctValueNum(CollectionUtil.size(el.getValue()))
              .setDataTagValueList(CollectionUtil.sub(el.getValue(), 0, 100))).collect(Collectors.toList());
    }
  }

  @Data
  @Accessors(chain = true)
  public static class DataTagHitDetailsInfo implements Serializable {

    /**
     * 数据标签名称
     */
    private String dataTagName;
    /**
     * 对应数据标签值的去重数据量
     */
    private Integer dataTagDistinctValueNum;
    /**
     * 对应数据标签值的示例集合(最大限制100个值)
     */
    private List<String> dataTagValueList;
  }

}
