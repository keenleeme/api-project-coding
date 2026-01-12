package com.dbappsecurity.aas.module.report.query.entity;

import java.io.Serializable;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 账号访问API次数关联数据查询类
 *
 * @author zhen.li
 * @ClassName ResAccountAccessApiRelatedInfoQuery.java
 * @createTime 2023/9/21 10:36:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class ResAccountAccessApiRelatedInfoQuery implements Serializable {

  private static final long serialVersionUID = 8979315606979210507L;

  /**
   * API资源ID
   */
  @NotBlank(message = "API资源ID不能为空")
  private String apiId;

}
