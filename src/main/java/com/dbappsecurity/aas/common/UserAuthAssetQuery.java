package com.dbappsecurity.aas.common;

import cn.hutool.core.lang.loader.LazyFunLoader;
import cn.hutool.extra.spring.SpringUtil;
import com.dbappsecurity.aas.common.context.RequestContext;
import com.dbappsecurity.aas.common.context.UserInfo;
import com.dbappsecurity.aas.module.asset.group.service.AssetGroupService;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditQuery.AppIdQueryCondition;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;

/**
 * 用户授权资产查询业务类
 *
 * @author stream.shen
 * @ClassName UserAuthAssetQuery.java
 * @createTime 2024/7/12 10:04:00
 */
@Slf4j
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class UserAuthAssetQuery {

  private Boolean isIgnoreAuth = false;

  private final LazyFunLoader<List<String>> authAppIdListLoader = LazyFunLoader.on(this::buildAuthAppIdListLoader);

  private final LazyFunLoader<List<String>> authAppIdListInCkLoader = LazyFunLoader.on(this::buildAuthAppIdListInCkLoader);

  private final LazyFunLoader<List<String>> authAppIpPortLoader = LazyFunLoader.on(this::buildAuthAppIpPortListLoader);

  private final LazyFunLoader<List<AppIdQueryCondition>> authAppIdQueryConditionListLoader = LazyFunLoader.on(this::buildAuthAppIdQueryConditionListLoader);

  private final LazyFunLoader<AssetGroupService> assetGroupServiceLazyFunLoader = LazyFunLoader.on(()->SpringUtil.getBean("assetGroupService", AssetGroupService.class));

  private UserInfo getUserInfo(){
    Optional<RequestContext> requestContextOptional = RequestContext.get();
    return requestContextOptional
        .map(RequestContext::getUserInfo)
        .orElse(null);
  }

  private List<String> buildAuthAppIdListLoader() {
    return assetGroupServiceLazyFunLoader.get().getAuthAppIdList(this.getUserInfo());
  }

  private List<String> buildAuthAppIdListInCkLoader() {
    return assetGroupServiceLazyFunLoader.get().getAuthAppIdListInCk(this.getUserInfo());
  }

  private List<String> buildAuthAppIpPortListLoader() {
    return assetGroupServiceLazyFunLoader.get().getAuthAppIpPortList(this.getUserInfo());
  }

  private List<AppIdQueryCondition> buildAuthAppIdQueryConditionListLoader(){
    return assetGroupServiceLazyFunLoader.get().getAuthAppIdQueryConditionList(this.getUserInfo());
  }

  public List<String> getAuthAppIdList() {
    if(this.isIgnoreAuth){
      return Collections.emptyList();
    }else {
      return this.authAppIdListLoader.get();
    }
  }

  public List<String> getAuthAppIdListInCk() {
    if(this.isIgnoreAuth){
      return Collections.emptyList();
    }else {
      return this.authAppIdListInCkLoader.get();
    }
  }

  public List<String> getAuthAppIpPortList() {
    if(this.isIgnoreAuth){
      return Collections.emptyList();
    }else {
      return this.authAppIpPortLoader.get();
    }
  }

  public List<AppIdQueryCondition> getAuthAppIdQueryConditionList(){
    if(this.isIgnoreAuth){
      return Collections.emptyList();
    }else {
      return this.authAppIdQueryConditionListLoader.get();
    }
  }

  public void setIgnoreAuth(Boolean ignoreAuth) {
    this.isIgnoreAuth = ignoreAuth;
  }
}