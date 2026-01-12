package com.dbappsecurity.aas.module.datatag.entity;

import com.dbappsecurity.aas.common.json.CommaList;
import jakarta.validation.constraints.NotBlank;
import java.io.Serial;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 数据标签删除传输类
 *
 * @author zhen.li
 * @ClassName DataTagDelDTO.java
 * @createTime 2025/2/17 16:00:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class DataTagDelDTO implements Serializable {

  @Serial
  private static final long serialVersionUID = -9198501838052076450L;

  /**
   * 数据标签ID
   */
  @CommaList
  @NotBlank(message = "数据标签ID不能为空")
  private String dataTagId;

}
