package com.dbappsecurity.aas.module.asset.group.entity;

import com.dbappsecurity.aas.common.json.CommaList;
import jakarta.validation.constraints.NotBlank;
import java.io.Serial;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 资产分组删除传输类
 *
 * @author zhen.li
 * @ClassName AssetGroupDelDTO.java
 * @createTime 2025/2/17 20:06:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class AssetGroupDelDTO implements Serializable {

  @Serial
  private static final long serialVersionUID = 4574643363380598175L;

  /**
   * 资产分组ID
   */
  @CommaList
  @NotBlank(message = "资产分组ID不能为空")
  private String assetGroupId;

}
