package com.dbappsecurity.aas.module.system.tcpdump.entity;

import java.io.Serial;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * tcpdump列表展示类
 *
 * @author zhen.li
 * @createTime 2025-09-18
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class TcpdumpListVo extends TcpdumpList {

  @Serial
  private static final long serialVersionUID = 1341239906849640185L;

}
