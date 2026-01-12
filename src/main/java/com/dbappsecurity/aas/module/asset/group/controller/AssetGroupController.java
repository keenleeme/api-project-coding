package com.dbappsecurity.aas.module.asset.group.controller;

import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.common.valid.CreateGroup;
import com.dbappsecurity.aas.common.valid.UpdateGroup;
import com.dbappsecurity.aas.module.asset.group.entity.AssetGroupBO;
import com.dbappsecurity.aas.module.asset.group.entity.AssetGroupDelDTO;
import com.dbappsecurity.aas.module.asset.group.entity.AssetGroupQuery;
import com.dbappsecurity.aas.module.asset.group.entity.AssetGroupVO;
import com.dbappsecurity.aas.module.asset.group.entity.UserAuthorizationAssetVO;
import java.util.ArrayList;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RestController;
import com.dbappsecurity.aas.module.asset.group.service.AssetGroupService;

/**
 * 资产分组表 前端控制器
 *
 * @author zhen.li
 * @createTime 2024/07/11 16:55:00
 */
@RestController
@RequestMapping("/api/assetGroup")
public class AssetGroupController {

  /**
   * 资产分组表 服务
   */
  private final AssetGroupService assetGroupService;

  public AssetGroupController(AssetGroupService assetGroupService) {
    this.assetGroupService = assetGroupService;
  }

  /**
   * 查询资产分组列表
   *
   * @param query 资产分组查询对象
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<Pages<AssetGroupVO>>
   *
   * @author zhen.li
   * @date 2024/7/11 19:32
   */
  @ApiLog("查询资产分组列表")
  @PostMapping("/query")
  public ApiResponse<Pages<AssetGroupVO>> getAssetGroupList(@RequestBody @Validated AssetGroupQuery query) {
    return ApiResponse.success(assetGroupService.getAssetGroupList(query));
  }

  /**
   * 新增资产分组
   *
   * @param assetGroupBO 资产分组业务类
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.asset.group.entity.AssetGroupVO>
   *
   * @author zhen.li
   * @date 2024/7/12 9:33
   */
  @ApiLog("新增资产分组")
  @PostMapping
  public ApiResponse<AssetGroupVO> insertAssetGroup(
      @RequestBody @Validated(CreateGroup.class) AssetGroupBO assetGroupBO) {
    return ApiResponse.success(assetGroupService.insertAssetGroup(assetGroupBO));
  }

  /**
   * 修改资产分组
   *
   * @param assetGroupBO 资产分组业务类
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.asset.group.entity.AssetGroupVO>
   *
   * @author zhen.li
   * @date 2024/7/12 14:32
   */
  @ApiLog("修改资产分组")
  @PutMapping
  public ApiResponse<AssetGroupVO> updateAssetGroup(
      @RequestBody @Validated(UpdateGroup.class) AssetGroupBO assetGroupBO) {
    return ApiResponse.success(assetGroupService.updateAssetGroup(assetGroupBO));
  }

  /**
   * 删除资产分组(支持批量删除)
   *
   * @param dto 资产分组ID
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList <
      * com.dbappsecurity.aas.module.asset.group.entity.AssetGroupVO>>
   *
   * @author zhen.li
   * @date 2024/7/12 14:33
   */
  @ApiLog("删除资产分组")
  @DeleteMapping()
  public ApiResponse<ArrayList<AssetGroupVO>> deleteAssetGroup(@RequestBody @Validated AssetGroupDelDTO dto) {
    return ApiResponse.success(assetGroupService.deleteAssetGroup(dto.getAssetGroupId()));
  }

  /**
   * 修改资产分组状态
   *
   * @param assetGroupBO 资产分组业务类
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<AssetGroupVO>>
   *
   * @author zhen.li
   * @date 2024/7/16 18:59
  */
  @ApiLog("修改资产分组状态")
  @PutMapping("/status")
  public ApiResponse<ArrayList<AssetGroupVO>> updateAssetGroupStatus(@RequestBody AssetGroupBO assetGroupBO) {
    return ApiResponse.success(assetGroupService.updateAssetGroupStatus(assetGroupBO));
  }

  /**
   * 查询当前用户授权的资产列表
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.asset.group.entity.UserAuthorizationAssetVO>
   *
   * @author zhen.li
   * @date 2024/7/16 9:08
   */
  @ApiLog("查询当前用户授权的资产列表")
  @GetMapping("/user/authorization/asset")
  public ApiResponse<UserAuthorizationAssetVO> getCurrentUserAuthorizationAssetList() {
    return ApiResponse.success(assetGroupService.getUserAuthorizationAsset());
  }

  /**
   * 查询当前用户是否有授权资产
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.lang.Boolean>
   *
   * @author zhen.li
   * @date 2024/7/16 10:17
   */
  @ApiLog("查询当前用户是否有授权资产")
  @GetMapping("/user/authorization/asset/check")
  public ApiResponse<UserAuthorizationAssetVO> checkCurrentUserHasAuthorizationAsset() {
    return ApiResponse.success(assetGroupService.checkCurrentUserHasAuthorizationAsset());
  }
}

