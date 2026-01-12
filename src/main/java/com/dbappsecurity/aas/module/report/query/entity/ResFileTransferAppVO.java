package com.dbappsecurity.aas.module.report.query.entity;

import com.dbappsecurity.aas.module.resources.entity.enums.ResStatusEnum;
import com.dbappsecurity.aas.module.resources.entity.json.ResStatusEnumDescConverter;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 文件传输应用列表展示类
 *
 * @author zhen.li
 * @ClassName ResFileTransferAppVO.java
 * @createTime 2023/4/12 15:35:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class ResFileTransferAppVO implements Serializable {

  private static final long serialVersionUID = -7279463189746465371L;

  /**
   * 文件名称
   */
  private String fileName;

  /**
   * 应用名称
   */
  private String appName;

  /**
   * 应用状态
   */
  @JsonSerialize(converter = ResStatusEnumDescConverter.class)
  private ResStatusEnum appStatus;

  /**
   * 文件数量
   */
  private Long fileNum;

}
