package com.dbappsecurity.aas.module.resources.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 应用哈希值与应用ID的展示类
 *
 * @author zhen.li
 * @createTime 2025/07/04 14:54:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class ResAppHashKeyRelationVO implements Serializable {

  @Serial
  private static final long serialVersionUID = -8305180765090856050L;

  /**
   * 应用ID
   */
  private Long appId;

  /**
   * 应用哈希值
   */
  private Long hashKey;

  /**
   * 是否包含子节点
   */
  @JsonIgnore
  private Boolean hasChild;

  /**
   * 拆分的应用名称
   */
  private List<ResAppHashKeyRelationChildVO> splitAppList;

}