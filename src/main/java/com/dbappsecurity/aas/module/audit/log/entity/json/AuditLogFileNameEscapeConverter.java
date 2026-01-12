package com.dbappsecurity.aas.module.audit.log.entity.json;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.databind.util.StdConverter;

/**
 * 审计日志文件名称转义转换器
 *
 * @author zhen.li
 * @ClassName AuditLogFileNameEscapeConverter.java
 * @createTime 2023/12/8 9:55:00
 */
public class AuditLogFileNameEscapeConverter extends StdConverter<String, String> {

  @Override
  public String convert(String fileName) {
    if (StrUtil.isNotBlank(fileName)) {
      return CharSequenceUtil.replace(fileName, "'", "");
    }
    return null;
  }
}
