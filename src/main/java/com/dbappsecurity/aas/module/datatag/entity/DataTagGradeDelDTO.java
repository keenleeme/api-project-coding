package com.dbappsecurity.aas.module.datatag.entity;

import com.dbappsecurity.aas.common.json.CommaList;
import jakarta.validation.constraints.NotBlank;
import java.io.Serial;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 数据标签分级删除传输类
 *
 * @author zhen.li
 * @ClassName DataTagGradeDelDTO.java
 * @createTime 2025/2/18 10:59:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class DataTagGradeDelDTO implements Serializable {

  @Serial
  private static final long serialVersionUID = -5310342703024575345L;

  /**
   * 数据标签分级ID
   */
  @CommaList
  @NotBlank(message = "数据标签分级ID不能为空")
  private String dataTagGradeId;

}
