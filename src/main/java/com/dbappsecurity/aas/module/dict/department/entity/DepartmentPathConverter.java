package com.dbappsecurity.aas.module.dict.department.entity;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.dbappsecurity.aas.module.dict.department.mapper.DictDepartmentMapper;
import com.fasterxml.jackson.databind.util.StdConverter;
import java.util.List;

/**
 * 用于渲染单位的上级路径
 *
 * @author stream.shen
 * @ClassName DepatmentPathConverter.java
 * @createTime 2022/5/12 18:59:00
 */
public class DepartmentPathConverter extends StdConverter<String, String> {

  private final DictDepartmentMapper dictDepartmentMapper = SpringUtil.getBean("dictDepartmentMapper",DictDepartmentMapper.class);

  /**
   * @param value 英文逗号分隔的单位组织主键ID字符串
   *
   * @return java.lang.String
   *
   * @author stream.shen
   * @date 2022/5/12 20:44
   */
  @Override
  public String convert(String value) {
    List<String> departIdList = CharSequenceUtil.split(value, StringPool.COMMA, 0, true, true);
    //获取所有的上级单位组织
    if (CollectionUtil.isNotEmpty(departIdList)) {
      return dictDepartmentMapper.getUpPath(departIdList);
    } else {
      return null;
    }
  }
}
