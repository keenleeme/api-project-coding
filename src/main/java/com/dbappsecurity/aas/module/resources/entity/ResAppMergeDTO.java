package com.dbappsecurity.aas.module.resources.entity;

import com.dbappsecurity.aas.common.json.CommaStr2List;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 应用手动合并前端传输类
 *
 * @author stream.shen
 * @ClassName ResAppMergeDto.java
 * @createTime 2023/8/18 16:46:00
 */
@Data
@Accessors(chain = true)
public class ResAppMergeDTO {

  /**
   * 应用合并后的名称
   */
  @NotBlank(message = "应用名称不能为空")
  private String appName;

  /**
   * 应用合并后的域名
   */
  @NotBlank(message = "应用域名不能为空")
  private String appDomain;

  @CommaStr2List
  @JsonProperty("appId")
  @NotEmpty(message = "应用主键不能为空")
  private List<String> toBeMergedAppIds;

}
