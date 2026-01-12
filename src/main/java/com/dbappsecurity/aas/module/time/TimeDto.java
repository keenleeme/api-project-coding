package com.dbappsecurity.aas.module.time;

import java.io.Serializable;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 系统时间传输对象
 *
 * @author stream.shen
 * @ClassName TimeBO.java
 * @createTime 2022/6/9 17:03:00
 */
@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@ToString(callSuper = true)
public class TimeDto implements Serializable {

  /**
   * 当前系统时间（Unix时间戳，毫秒）
   */
  @NotNull(message = "系统时间不能为空")
  private Long currentTime;

}
