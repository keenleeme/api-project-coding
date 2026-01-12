package com.dbappsecurity.aas.module.dict.ip.entity;

import com.dbappsecurity.aas.common.json.CommaList;
import java.io.Serializable;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 测试IP字典是否包含IP业务对象
 *
 * @author stream.shen
 * @ClassName DictIpTestBO.java
 * @createTime 2022/5/10 15:19:00
 */
@Data
@Accessors(chain = true)
public class DictIpTestBO implements Serializable {


  /**
   * IP表达式
   */
  @NotBlank(message = "IP表达式必填")
  @CommaList
  private String ipDictExpression;

  /**
   * 待测试的内容（IP），多个IP用逗号隔开
   */
  @NotBlank(message = "待测试的内容(IP)必填")
  private String testIpContent;

  /**
   * 匹配上的IP，多个IP用逗号隔开
   */
  private String ipMatchResult;

}
