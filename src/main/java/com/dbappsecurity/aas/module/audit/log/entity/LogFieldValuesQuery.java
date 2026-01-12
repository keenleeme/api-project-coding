package com.dbappsecurity.aas.module.audit.log.entity;

import cn.hutool.core.text.CharSequenceUtil;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.util.StdConverter;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 审计日志和告警日志字段值去重查询实体类
 *
 * @author stream.shen
 * @ClassName LogAuditFiledValuesQuery.java
 * @createTime 2022/11/15 20:08:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
public class LogFieldValuesQuery extends LogAlarmQuery {

  /**
   * 数据库字段名称
   */
  @NotEmpty(message = "数据库字段名称不能为空",groups = {LogFieldValuesGroup.class})
  @Pattern(regexp = "^(sip|dip|login_user|req_domain)$", message = "数据库字段名称指定错误",groups = {LogFieldValuesGroup.class})
  @JsonDeserialize(converter = DbFiledNameConverter.class)
  private String dbFieldName;

  public static class DbFiledNameConverter extends StdConverter<String, String> {
    @Override
    public String convert(String s) {
      String realFiledName;
      switch (s) {
        default:
          realFiledName = CharSequenceUtil.toUnderlineCase(s);
      }
      return realFiledName;
    }
  }

  public interface LogFieldValuesGroup{}

}
