package com.dbappsecurity.aas.module.asset.group.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.text.StrPool;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.QueryChainWrapper;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.context.RequestContext;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.common.context.UserInfo;
import com.dbappsecurity.aas.module.asset.group.entity.AssetGroup;
import com.dbappsecurity.aas.module.asset.group.entity.AssetGroupBO;
import com.dbappsecurity.aas.module.asset.group.entity.AssetGroupQuery;
import com.dbappsecurity.aas.module.asset.group.entity.AssetGroupResAppRelation;
import com.dbappsecurity.aas.module.asset.group.entity.AssetGroupUserAuthorization;
import com.dbappsecurity.aas.module.asset.group.entity.AssetGroupVO;
import com.dbappsecurity.aas.module.asset.group.entity.UserAuthorizationAssetVO;
import com.dbappsecurity.aas.module.asset.group.entity.UserAuthorizationAssetVO.AssetInfo;
import com.dbappsecurity.aas.module.asset.group.entity.enums.AssetAuthorityTypeEnum;
import com.dbappsecurity.aas.module.asset.group.mapper.AssetGroupMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.module.asset.group.mapper.AssetGroupResAppRelationMapper;
import com.dbappsecurity.aas.module.asset.group.mapper.AssetGroupUserAuthorizationMapper;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditQuery.AppIdQueryCondition;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditQuery.AppIpPortQueryCondition;
import com.dbappsecurity.aas.module.resources.entity.ResApp;
import com.dbappsecurity.aas.module.resources.mapper.ResAppMapper;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 资产分组表 服务类
 *
 * @author zhen.li
 * @createTime 2024/07/11 16:55:00
 */
@Slf4j
@Service
public class AssetGroupService extends ServiceImpl<AssetGroupMapper, AssetGroup> {

  private final AssetGroupResAppRelationMapper assetGroupResAppRelationMapper;
  private final AssetGroupUserAuthorizationMapper assetGroupUserAuthorizationMapper;
  private final ResAppMapper resAppMapper;

  public AssetGroupService(AssetGroupResAppRelationMapper assetGroupResAppRelationMapper,
      AssetGroupUserAuthorizationMapper assetGroupUserAuthorizationMapper, ResAppMapper resAppMapper) {
    this.assetGroupResAppRelationMapper = assetGroupResAppRelationMapper;
    this.assetGroupUserAuthorizationMapper = assetGroupUserAuthorizationMapper;
    this.resAppMapper = resAppMapper;
  }

  /**
   * 查询资产分组列表
   *
   * @param query 资产分组查询条件
   *
   * @return com.dbappsecurity.aas.common.Pages<com.dbappsecurity.aas.module.asset.group.entity.AssetGroupVO>
   *
   * @author zhen.li
   * @date 2024/7/11 19:29
   */
  public Pages<AssetGroupVO> getAssetGroupList(AssetGroupQuery query) {
    Page<AssetGroupVO> page = this.baseMapper.findAssetGroupList(query.getPages().toMpPage(AssetGroupVO.class), query);
    return Pages.fromMpPage(page);
  }

  /**
   * 新增资产分组
   * <p>资产分组名称不允许重复，重复则提示当前名称已存在</p>
   * <p>1、保存一条资产分组</p>
   * <p>2、保存资产分组与应用的关联关系记录</p>
   *
   * @param assetGroupBO 资产分组业务类
   *
   * @return com.dbappsecurity.aas.module.asset.group.entity.AssetGroupVO
   *
   * @author zhen.li
   * @date 2024/7/11 20:21
   */
  @Transactional(rollbackFor = Exception.class)
  public AssetGroupVO insertAssetGroup(AssetGroupBO assetGroupBO) {
    //分布式调用 清除已经存在的同名资产组
    if(assetGroupBO.isDistributedCall()){
      AssetGroup assetGroup = new LambdaQueryChainWrapper<>(this.baseMapper)
          .select(AssetGroup::getAssetGroupId)
          .eq(AssetGroup::getAssetGroupName,assetGroupBO.getAssetGroupName())
          .one();
      if(ObjectUtil.isNotNull(assetGroup)){
        this.baseMapper.deleteById(assetGroup.getAssetGroupId());
        this.deleteAssetGroupResAppRelation(assetGroup.getAssetGroupId());
      }
    }

    // 判断资产分组名称是否已存在
    long count = new QueryChainWrapper<>(this.baseMapper).eq(AssetGroup.ASSET_GROUP_NAME,
        assetGroupBO.getAssetGroupName()).count();
    if (count > 0) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.OPERATION_NOT_EXECUTABLE, "1", "当前资产分组名称已存在,不可重复录入");
    }
    // 保存资产分组
    AssetGroup assetGroup = new AssetGroup();
    BeanUtils.copyProperties(assetGroupBO, assetGroup);
    this.baseMapper.insert(assetGroup);

    // 保存资产分组与应用的关联关系表
    saveAssetGroupResAppRelation(assetGroup.getAssetGroupId(), assetGroupBO.getAppId());
    return wrapperAssetGroupVo(assetGroup);
  }

  /**
   * 更新资产分组
   * <p>资产分组名称不允许重复，重复则提示当前名称已存在</p>
   * <p>1、更新资产分组</p>
   * <p>2、更新资产分组与应用的关联关系记录（先删除旧的关系，再创建新的关系）</p
   *
   * @param assetGroupBO 资产分组业务类
   *
   * @return com.dbappsecurity.aas.module.asset.group.entity.AssetGroupVO
   *
   * @author zhen.li
   * @date 2024/7/12 11:15
   */
  @Transactional(rollbackFor = Exception.class)
  public AssetGroupVO updateAssetGroup(AssetGroupBO assetGroupBO) {
    String assetGroupId = assetGroupBO.getAssetGroupId();
    //分布式调用 清除已经存在的同名资产组
    if(assetGroupBO.isDistributedCall()){
      AssetGroup assetGroup = new LambdaQueryChainWrapper<>(this.baseMapper)
          .select(AssetGroup::getAssetGroupId)
          .eq(AssetGroup::getAssetGroupName,assetGroupBO.getAssetGroupName())
          .one();
      if(ObjectUtil.isNotNull(assetGroup) &&
         !CharSequenceUtil.equals(assetGroup.getAssetGroupId(),assetGroupId)){
        this.baseMapper.deleteById(assetGroup.getAssetGroupId());
        this.deleteAssetGroupResAppRelation(assetGroup.getAssetGroupId());
        // 保存资产分组
        assetGroup = new AssetGroup();
        BeanUtils.copyProperties(assetGroupBO, assetGroup);
        this.baseMapper.insert(assetGroup);
        // 保存资产分组与应用的关联关系表
        saveAssetGroupResAppRelation(assetGroup.getAssetGroupId(), assetGroupBO.getAppId());
        return wrapperAssetGroupVo(assetGroup);
      }
    }

    // 查询资产分组并修改
    AssetGroup assetGroup = this.baseMapper.selectById(assetGroupId);
    if (assetGroup == null) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.OPERATION_NOT_EXECUTABLE, "1", "当前资产分组ID不存在");
    }
    // 判断资产分组名称是否已存在且不是当前资产分组
    long count = new QueryChainWrapper<>(this.baseMapper)
        .eq(AssetGroup.ASSET_GROUP_NAME, assetGroupBO.getAssetGroupName())
        .ne(AssetGroup.ASSET_GROUP_ID, assetGroupId).count();
    if (count > 0) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.OPERATION_NOT_EXECUTABLE, "1", "当前资产分组名称已存在,不可重复录入");
    }
    BeanUtils.copyProperties(assetGroupBO, assetGroup);
    this.updateById(assetGroup);

    // 删除资产分组与应用的关联关系表
    deleteAssetGroupResAppRelation(assetGroupId);

    // 保存资产分组与应用的关联关系表
    saveAssetGroupResAppRelation(assetGroupId, assetGroupBO.getAppId());
    return wrapperAssetGroupVo(assetGroup);
  }

  /**
   * 删除资产分组
   * <p>需要判断资产分组是否已绑定用户，若已绑定，则不可删除</p>
   *
   * @param assetGroupId 资产分组ID
   *
   * @author zhen.li
   * @date 2024/7/12 14:04
   */
  @Transactional(rollbackFor = Exception.class)
  public ArrayList<AssetGroupVO> deleteAssetGroup(String assetGroupId) {
    ArrayList<AssetGroupVO> assetGroupVOList = new ArrayList<>();
    List<String> assetGroupIdList = CharSequenceUtil.split(assetGroupId, StrPool.COMMA);
    for (String id : assetGroupIdList) {
      AssetGroup assetGroup = this.baseMapper.selectById(id);
      if (assetGroup != null) {
        // 先判断资产分组是否已绑定用户，若已绑定，则不可删除
        long userBoundCount = new QueryChainWrapper<>(this.assetGroupUserAuthorizationMapper).eq(
            AssetGroupUserAuthorization.ASSET_GROUP_ID, id).count();
        if (userBoundCount > 0) {
          throw ServiceExceptionUtil.buildException(ExceptionEnum.OPERATION_NOT_EXECUTABLE, "1",
              "该资产分组已绑定用户，不可删除");
        }
        // 封装展示类
        assetGroupVOList.add(wrapperAssetGroupVo(assetGroup));

        // 删除资产分组
        this.baseMapper.deleteById(id);

        // 删除资产分组与应用的关联关系表
        deleteAssetGroupResAppRelation(id);
      }
    }
    return assetGroupVOList;
  }

  /**
   * 更新资产分组状态
   *
   * @param assetGroupBO 资产分组业务类
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.asset.group.entity.AssetGroupVO>
   *
   * @author zhen.li
   * @date 2024/7/16 18:58
   */
  public ArrayList<AssetGroupVO> updateAssetGroupStatus(AssetGroupBO assetGroupBO) {
    ArrayList<AssetGroupVO> assetGroupVOList = new ArrayList<>();
    String assetGroupId = assetGroupBO.getAssetGroupId();
    if (CharSequenceUtil.isBlank(assetGroupId)) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.OPERATION_NOT_EXECUTABLE, "1", "资产分组ID不能为空");
    }
    for (String groupId : CharSequenceUtil.split(assetGroupId, StrPool.COMMA)) {
      AssetGroup assetGroup = this.baseMapper.selectById(groupId);
      if (assetGroup != null) {
        assetGroup.setAssetGroupStatus(assetGroupBO.getAssetGroupStatus());
        this.baseMapper.updateById(assetGroup);
        assetGroupVOList.add(wrapperAssetGroupVo(assetGroup));
      }
    }
    return assetGroupVOList;
  }

  /**
   * 保存资产分组与应用的关联关系表
   *
   * @param assetGroupId 资产分组ID
   * @param appIds       应用资源ID
   *
   * @author zhen.li
   * @date 2024/7/12 14:05
   */
  private void saveAssetGroupResAppRelation(String assetGroupId, String appIds) {
    // 保存新的关联关系
    List<String> appIdList = CharSequenceUtil.split(appIds, StrPool.COMMA);
    for (String appId : appIdList) {
      AssetGroupResAppRelation assetGroupResAppRelation = new AssetGroupResAppRelation()
          .setAssetGroupId(assetGroupId)
          .setAppId(appId);
      this.assetGroupResAppRelationMapper.insert(assetGroupResAppRelation);
    }
  }

  /**
   * 删除资产分组与应用的关联关系表
   *
   * @param assetGroupId 资产分组ID
   *
   * @author zhen.li
   * @date 2024/7/12 14:05
   */
  private void deleteAssetGroupResAppRelation(String assetGroupId) {
    // 删除关联关系
    this.assetGroupResAppRelationMapper.delete(
        new LambdaQueryWrapper<AssetGroupResAppRelation>()
            .eq(AssetGroupResAppRelation::getAssetGroupId, assetGroupId));
  }

  /***
   * 根据应用资源ID删除资产分组与应用的关联关系表
   *
   * @param appIdList	应用资源ID
   *
   * @author zhen.li
   * @date 2024/10/10 16:03
   */
  public void deleteAssetGroupResAppRelationByAppId(List<String> appIdList) {
    // 删除关联关系
    this.assetGroupResAppRelationMapper.delete(
        new LambdaQueryWrapper<AssetGroupResAppRelation>()
            .in(AssetGroupResAppRelation::getAppId, appIdList));
  }

  private AssetGroupVO wrapperAssetGroupVo(AssetGroup assetGroup) {
    AssetGroupVO assetGroupVO = new AssetGroupVO();
    BeanUtils.copyProperties(assetGroup, assetGroupVO);
    return assetGroupVO;
  }

  public List<AppIdQueryCondition> getAuthAppIdQueryConditionList(UserInfo userInfo){
    List<String> authAppIdList = this.getAuthAppIdListInCk(userInfo);
    if(CollectionUtil.contains(authAppIdList,"-1")){
      // 没有任何资产权限
      List<AppIdQueryCondition> appIdQueryConditions = new ArrayList<>();
      List<AppIpPortQueryCondition> appIpPortQueryConditionList = new ArrayList<>();
      appIpPortQueryConditionList.add(new AppIpPortQueryCondition().setDIp("-1").setDPort(0));
      appIdQueryConditions.add(new AppIdQueryCondition().setAppIds(CollectionUtil.newArrayList("-1")).setAppIpPorts(appIpPortQueryConditionList));
      return appIdQueryConditions;
    }
    if(CollectionUtil.isEmpty(authAppIdList)){
      return Collections.emptyList();
    }
    return this.resAppMapper.selectByIdsFromCK(authAppIdList).stream().map(ResApp::getAppIdQueryConditionFromCK).toList();
  }

  /**
   * 获取用户授权资产范围
   *
   * @param userInfo 用户信息
   *
   * @return java.util.List<java.lang.String>
   *
   * @author stream.shen
   * @date 2024/7/12 14:38
   */
  public List<String> getAuthAppIdList(UserInfo userInfo) {
    return this.getAuthAppList(userInfo
        ,()->this.baseMapper.getAssetAuthorityTypeByUserIdFromPg(userInfo.getUserId())
        ,()->this.baseMapper.getAuthAppIdList(userInfo.getUserId()));
  }

  public List<String> getAuthAppIdListInCk(UserInfo userInfo){
    return this.getAuthAppList(userInfo
        ,()->this.baseMapper.getAssetAuthorityTypeByUserIdFromCk(userInfo.getUserId())
        ,()->this.baseMapper.getAuthAppIdListInCk(userInfo.getUserId()));
  }

  /**
   * 获取用户授权资产范围
   *
   * @param userInfo 用户信息
   *
   * @return java.util.List<java.lang.String>
   *
   * @author stream.shen
   * @date 2024/7/12 14:38
   */
  public List<String> getAuthAppIpPortList(UserInfo userInfo) {
    return this.getAuthAppList(userInfo
        ,()->this.baseMapper.getAssetAuthorityTypeByUserIdFromCk(userInfo.getUserId())
        ,()->this.baseMapper.getAuthAppIpPortList(userInfo.getUserId()));
  }

  private List<String> getAuthAppList(UserInfo userInfo,Supplier<String> stringSupplier,Supplier<List<String>> listSupplier){
    if (ObjectUtil.isNull(userInfo)) {
      log.info("用户授权资产范围查询-用户为空，返回授权资产范围为空");
      return CollectionUtil.newArrayList("-1");
    }
    // 资产授权类型 all：全部资产 portion：部分资产 none：无资产
    String assetAuthorityType = stringSupplier.get();
    if("all".equals(assetAuthorityType)){
      log.info("用户授权资产范围查询-用户{}-{}返回授权资产范围为全部",userInfo.getUserId(),userInfo.getUsername());
      return Collections.emptyList();
    }else if("none".equals(assetAuthorityType)){
      log.info("用户授权资产范围查询-用户{}-{}返回授权资产范围为空",userInfo.getUserId(),userInfo.getUsername());
      return CollectionUtil.newArrayList("-1");
    }
    List<String> authAppIpPortList = listSupplier.get();
    if (CollectionUtil.isEmpty(authAppIpPortList)) {
      log.info("用户授权资产范围查询-用户{}-{}授权资产范围为空",
          userInfo.getUserId(), userInfo.getUsername());
      return CollectionUtil.newArrayList("-1");
    } else {
      log.info("用户授权资产范围查询-用户{}-{}授权资产范围为：{}",
          userInfo.getUserId(), userInfo.getUsername(), JSON.toJSONString(authAppIpPortList));
      return authAppIpPortList;
    }
  }


  /**
   * 查询当前用户授权的资产列表
   *
   * @return com.dbappsecurity.aas.module.asset.group.entity.UserAuthorizationAssetVO
   *
   * @author zhen.li
   * @date 2024/7/16 9:06
   */
  public UserAuthorizationAssetVO getUserAuthorizationAsset() {
    UserAuthorizationAssetVO userAuthorizationAssetVO = new UserAuthorizationAssetVO();
    RequestContext requestContext = RequestContext.getOrBuild();
    // 获取用户信息
    UserInfo userInfo = requestContext.getUserInfo();
    if (userInfo == null) {
      log.warn("从上下文中获取不到用户信息，返回的资产授权列表为空");
      userAuthorizationAssetVO.setAssetList(Collections.emptyList());
      return userAuthorizationAssetVO;
    }
    // 资产授权类型 all：全部资产 portion：部分资产 none：无资产
    String assetAuthorityType = this.baseMapper.getAssetAuthorityTypeByUserIdFromCk(userInfo.getUserId());
    userAuthorizationAssetVO.setUserId(userInfo.getUserId())
        .setUsername(userInfo.getUsername())
        .setAssetAuthorityType(assetAuthorityType);
    // 如果资产授权类型为无资产，则资产列表设置为空
    if (AssetAuthorityTypeEnum.NONE.getValue().equals(assetAuthorityType)) {
      userAuthorizationAssetVO.setAssetList(Collections.emptyList());
    }
    List<UserAuthorizationAssetVO.AssetInfo> assetInfos = new ArrayList<>();
    // 如果资产授权类型为全部资产，则查询全部资产列表
    if (AssetAuthorityTypeEnum.ALL.getValue().equals(assetAuthorityType)) {
      this.resAppMapper.selectList(new QueryWrapper<ResApp>().select(ResApp.APP_ID, ResApp.APP_NAME))
          .forEach(v -> {
            AssetInfo assetInfo = new AssetInfo()
                .setAppId(v.getAppId())
                .setAppName(v.getAppName());
            assetInfos.add(assetInfo);
          });
    }
    // 如果资产授权类型为部分资产，则根据用户授权的资产ID集合
    if (AssetAuthorityTypeEnum.PORTION.getValue().equals(assetAuthorityType)) {
      List<String> authAppIdList = this.baseMapper.getAuthAppIdList(userInfo.getUserId());
      if (CollUtil.isNotEmpty(authAppIdList)) {
        this.resAppMapper.selectList(new QueryWrapper<ResApp>().select(ResApp.APP_ID, ResApp.APP_NAME)
                .in(ResApp.APP_ID, authAppIdList))
            .forEach(v -> {
              AssetInfo assetInfo = new AssetInfo()
                  .setAppId(v.getAppId())
                  .setAppName(v.getAppName());
              assetInfos.add(assetInfo);
            });
      }
    }

    userAuthorizationAssetVO.setAssetList(assetInfos);
    return userAuthorizationAssetVO;
  }

  /**
   * 判断当前用户是否有授权资产
   *
   * @return java.lang.Boolean
   *
   * @author zhen.li
   * @date 2024/7/16 10:16
   */
  public UserAuthorizationAssetVO checkCurrentUserHasAuthorizationAsset() {
    UserAuthorizationAssetVO userAuthorizationAsset = this.getUserAuthorizationAsset();
    // 如果当前用户的授权类型为全部资产，则表示有授权资产（尽管可能资产集合为空）
    String assetAuthorityType = userAuthorizationAsset.getAssetAuthorityType();
    if (CharSequenceUtil.isNotBlank(assetAuthorityType) &&
        AssetAuthorityTypeEnum.ALL.getValue().equals(assetAuthorityType)) {
      return new UserAuthorizationAssetVO().setHasUserAuthorizationAsset(true);
    }
    boolean hasUserAuthorizationAsset = !userAuthorizationAsset.getAssetList().isEmpty();
    return new UserAuthorizationAssetVO().setHasUserAuthorizationAsset(hasUserAuthorizationAsset);
  }

}
