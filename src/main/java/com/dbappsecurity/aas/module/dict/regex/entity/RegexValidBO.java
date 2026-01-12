package com.dbappsecurity.aas.module.dict.regex.entity;

import java.io.Serializable;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 正则校验bean对象
 *
 * @author stream.shen
 * @ClassName RegexValidBO.java
 * @createTime 2022/5/9 11:57:00
 */
@Data
@Accessors(chain = true)
public class RegexValidBO implements Serializable {

  /**
   * 待测试的正则表达式
   */
  @NotBlank(message = "待测试的正则表达式(regexExpression)不能为空或null")
  private String regexExpression;

  /**
   * 测试的文本内容
   */
  @NotBlank(message = "测试的文本内容(testTextContent)不能为空或null")
  private String testTextContent;

  /**
   * 正则测试时匹配到的分组，在这范围内的字符由界面高亮显示， 如果此字段为空，则未匹配到任何字符串。格式：横杠前面的数字为高亮开始索引，横杠后面的数字为高亮结束索引，多组索引之间用逗号隔开
   */
  private String regexMatchGroup;
}
