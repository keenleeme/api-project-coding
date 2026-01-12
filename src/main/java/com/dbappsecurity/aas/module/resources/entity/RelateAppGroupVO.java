package com.dbappsecurity.aas.module.resources.entity;

import lombok.Data;

/**
 * 资产关联应用分布视图类
 * @author stream.shen
 * @ClassName RelationAppDistributionVO.java
 * @createTime 2024/8/22 17:45:00
 */
@Data
public class RelateAppGroupVO {

  private String appId;

  private String appName;

  private Integer count;

}
