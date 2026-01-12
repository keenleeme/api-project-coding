package com.dbappsecurity.aas.module.asset.group.entity;

import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.json.CommaList;
import com.dbappsecurity.aas.module.resources.entity.enums.EnableStatusEnum;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import jakarta.validation.Valid;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 资产分组查询类
 *
 * @author zhen.li
 * @ClassName AssetGroupQuery.java
 * @createTime 2024/7/11 17:08:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class AssetGroupQuery implements Serializable {

  private static final long serialVersionUID = -3622695551164019398L;

  /**
   * 资产分组名称
   */
  private String assetGroupName;

  /**
   * 资产分组说明
   */
  private String assetGroupDesc;

  /**
   * 资产分组状态
   */
  private EnableStatusEnum assetGroupStatus;

  /**
   * 资产分组主键ID
   */
  @CommaList
  private String assetGroupId;

  /**
   * 分页条件
   */
  @Valid
  @JsonUnwrapped
  Pages<AssetGroupVO> pages;

}
