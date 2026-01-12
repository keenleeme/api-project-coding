package com.dbappsecurity.aas.module.resources.entity.json;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.dbappsecurity.aas.module.report.query.mapper.ResAccountReportQueryMapper;
import com.dbappsecurity.aas.module.resources.entity.ResAccountVO;
import com.fasterxml.jackson.databind.util.StdConverter;
import java.util.ArrayList;
import java.util.List;

/**
 * 账号资源ID转换器
 *
 * @author zhen.li
 * @ClassName AccountIdsConverter.java
 * @createTime 2023/9/21 11:15:00
 */
public class AccountIdsConverter extends StdConverter<String, List<ResAccountVO>> {

  private static volatile AccountIdsConverter instance;
  private static ResAccountReportQueryMapper resAccountReportQueryMapper;

  public AccountIdsConverter() {
    if (resAccountReportQueryMapper == null) {
      resAccountReportQueryMapper = SpringUtil.getBean(ResAccountReportQueryMapper.class);
    }
  }

  @Override
  public List<ResAccountVO> convert(String accountId) {
    if (StrUtil.isBlank(accountId)) {
      return new ArrayList<>();
    }
    // 获取账号关联的信息
    List<ResAccountVO> resAccount = resAccountReportQueryMapper.findResAccountList(accountId);
    if (ObjectUtil.isNull(resAccount)) {
      return new ArrayList<>();
    }
    return resAccount;
  }

  public static AccountIdsConverter getInstance() {
    if (instance == null) {
      synchronized (AccountIdsConverter.class) {
        if (instance == null) {
          instance = new AccountIdsConverter();
        }
        return instance;
      }
    }
    return instance;
  }

}
