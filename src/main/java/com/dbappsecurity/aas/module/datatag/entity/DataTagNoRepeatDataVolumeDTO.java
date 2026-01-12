package com.dbappsecurity.aas.module.datatag.entity;

import com.dbappsecurity.aas.common.json.CommaList;
import com.dbappsecurity.aas.common.valid.CreateGroup;
import com.dbappsecurity.aas.common.valid.UpdateGroup;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.springframework.validation.annotation.Validated;

import java.io.Serializable;

/**
 * 通过接口查询API审计存储的数据去重条数接口的入参
 *
 * @author dylan.zhang1
 * @ClassName DataTagNoRepeatDataVolumeDTO.java
 * @createTime 2025/11/21 10:24:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class DataTagNoRepeatDataVolumeDTO implements Serializable {

  @NotBlank(message = "数据标签名称不能为空")
  @CommaList
  private String dataTagName;
}
