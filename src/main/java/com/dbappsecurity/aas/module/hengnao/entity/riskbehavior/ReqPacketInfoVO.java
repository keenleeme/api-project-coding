package com.dbappsecurity.aas.module.hengnao.entity.riskbehavior;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serial;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 请求报文信息展示类
 *
 * @author zhen.li
 * @ClassName ReqPacketInfoVO.java
 * @createTime 2024/9/25 15:37:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class ReqPacketInfoVO implements Serializable {

  @Serial
  private static final long serialVersionUID = -5482887128394323192L;

  /**
   * 审计日志ID
   */
  @JsonProperty("req_id")
  private String auditId;

  /**
   * 请求行
   */
  @JsonProperty("req_Line")
  private String reqLine;

  /**
   * 请求头
   */
  @JsonProperty("req_header")
  private String reqHeaderAll;

  /**
   * 请求头
   */
  @JsonProperty("req_body")
  private String reqBody;

}
