package com.dbappsecurity.aas.module.agent.entity;

import com.dbappsecurity.aas.common.json.CommaStr2List;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * Agent删除传输类
 *
 * @author zhen.li
 * @ClassName AgentDelDTO.java
 * @createTime 2025/2/17 20:15:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class AgentDelDTO implements Serializable {

  @Serial
  private static final long serialVersionUID = -461503814390979076L;

  /**
   * Agent主键ID
   */
  @CommaStr2List
  private List<Long> agentId;

}
