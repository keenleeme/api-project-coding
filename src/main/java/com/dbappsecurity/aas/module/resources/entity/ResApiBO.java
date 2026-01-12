package com.dbappsecurity.aas.module.resources.entity;

import com.dbappsecurity.aas.common.IUserAuthAssetQuery;
import com.dbappsecurity.aas.common.json.CommaList;
import com.dbappsecurity.aas.module.resources.entity.enums.ApiClassEnum;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * API应用资源业务bean对象
 *
 * @author stream.shen
 * @ClassName ResApiBO.java
 * @createTime 2022/8/20 12:52:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
public class ResApiBO extends ResApi implements IUserAuthAssetQuery {

  /**
   * API ID
   */
  @CommaList
  private String apiId;

  /**
   * API名称
   */
  private String apiName;

  /**
   * API类型(英文逗号隔开)
   */
  private String apiType;

  /**
   * API分类
   */
  private ApiClassEnum apiClass;

}
