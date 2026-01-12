package com.dbappsecurity.aas.common;

import java.util.List;

/**
 * 用户授权资产查询业务接口
 *
 * @author stream.shen
 * @ClassName IUserAuthAssetQuery.java
 * @createTime 2024/7/12 14:04:00
 */
public interface IUserAuthAssetQuery {

   default List<String> getAuthAppIdList() {
    return new UserAuthAssetQuery().getAuthAppIdList();
  }

  default List<String> getAuthAppIpPortList() {
    return new UserAuthAssetQuery().getAuthAppIpPortList();
  }

}
