package com.dbappsecurity.aas.module.resources.entity.json;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.text.StrPool;
import cn.hutool.extra.spring.SpringUtil;
import com.dbappsecurity.aas.module.resources.mapper.ResAccountMapper;
import com.fasterxml.jackson.databind.util.StdConverter;
import java.util.HashSet;
import java.util.Set;

/**
 * 账号-组织架构ID转换器
 *
 * @author zhen.li
 * @ClassName AccountDepartmentIdHandler.java
 * @createTime 2024/4/15 19:32:00
 */
public class AccountDepartmentIdHandler extends StdConverter<String, String> {

  private final ResAccountMapper resAccountMapper;

  public AccountDepartmentIdHandler() {
    resAccountMapper = SpringUtil.getBean(ResAccountMapper.class);
  }

  @Override
  public String convert(String value) {
    Set<String> departmentIdSet = new HashSet<>();
    for (String departmentId : value.split(StrPool.COMMA)) {
      departmentIdSet.add(departmentId);
      getChildDepartmentIdByParentId(departmentId, departmentIdSet);
    }
    return CollUtil.join(departmentIdSet, StrPool.COMMA);
  }

  private void getChildDepartmentIdByParentId(String parentId, Set<String> departmentIdSet) {
    // 根据组织架构ID查询下级的组织架构ID
    String childDepartmentId = resAccountMapper.findChildDepartmentIdByParentId(parentId);
    // 如果返回为空，则表示该组织架构ID下没有下级组织架构ID，直接返回该组织架构ID
    if (CharSequenceUtil.isBlank(childDepartmentId)) {
      CollUtil.addAll(departmentIdSet, parentId.split(StrPool.COMMA));
      return;
    }
    // 否则，递归调用该方法，直到找到最下级的组织架构ID
    for (String childId : childDepartmentId.split(StrPool.COMMA)) {
      departmentIdSet.add(childId);
      getChildDepartmentIdByParentId(childId, departmentIdSet);
    }
  }

}
