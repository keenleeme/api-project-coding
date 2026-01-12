package com.dbappsecurity.aas.module.notification.controller;


import com.dbappsecurity.aas.module.notification.entity.NotificationGroupDelDTO;

import java.util.ArrayList;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.common.Pages;

import com.dbappsecurity.aas.module.notification.entity.NotificationGroupQuery;
import com.dbappsecurity.aas.module.notification.entity.NotificationGroupVO;
import com.dbappsecurity.aas.module.notification.entity.NotificationGroupBO;

import org.springframework.web.bind.annotation.RestController;
import com.dbappsecurity.aas.module.notification.service.NotificationGroupService;

import com.dbappsecurity.aas.common.valid.CreateGroup;
import com.dbappsecurity.aas.common.valid.UpdateGroup;
import com.dbappsecurity.aas.common.ApiResponse;



/**
 *
 *  通知分组配置 前端控制器
 *
 *
 * @author stream.shen

 * @createTime 2022/12/19 11:19:00
 */
@RestController
@RequestMapping("/api/notification/group")
public class NotificationGroupController {

  /**
   *  通知分组配置服务 对象
   */
  private final NotificationGroupService notificationGroupService;

  public NotificationGroupController(NotificationGroupService notificationGroupService) {
    this.notificationGroupService = notificationGroupService;
  }

  /**
   * 新增通知分组配置
   *
   * @param notificationGroup 新增通知分组配置实体对象
   * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.notification.entity.NotificationGroup>
   * @throws
   * @author stream.shen

   * @date 2022/12/19 11:19:00
  */
   @ApiLog("新增通知分组配置")
   @PostMapping
   public ApiResponse<NotificationGroupBO> addNotificationGroup(@RequestBody @Validated(CreateGroup.class) NotificationGroupBO notificationGroup){
     return ApiResponse.success(notificationGroupService.addNotificationGroup(notificationGroup));
   }

    /**
     * 修改通知分组配置
     *
     * @param notificationGroup 修改通知分组配置实体对象
     * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.notification.entity.NotificationGroup>
     * @throws
     * @author stream.shen

     * @date 2022/12/19 11:19:00
     */
    @ApiLog("修改通知分组配置")
    @PutMapping
    public ApiResponse<NotificationGroupBO> updateNotificationGroup(@RequestBody @Validated(UpdateGroup.class) NotificationGroupBO notificationGroup){
        return ApiResponse.success(notificationGroupService.updateNotificationGroup(notificationGroup));
    }

    /**
     * 查询通知分组配置列表
     *
     * @param notificationGroup 查询通知分组配置条件对象
     * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.common.Pages<com.dbappsecurity.aas.module.notification.entity.NotificationGroupVO>>
     * @throws
     * @author stream.shen

     * @date 2022/12/19 11:19:00
     */
    @ApiLog("查询通知分组配置列表")
    @PostMapping("/query")
    public ApiResponse<Pages<NotificationGroupVO>> getNotificationGroupPages(@RequestBody @Validated NotificationGroupQuery notificationGroup){
        return ApiResponse.success(notificationGroupService.getNotificationGroupPages(notificationGroup));
    }

    /**
     * 获取单个通知分组配置
     *
     * @param notificationGroupId 通知分组配置ID
     * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.notification.entity.NotificationGroupVO>
     * @author stream.shen

     * @date 2022/12/19 11:19:00
     */
    @ApiLog("获取单个通知分组配置")
    @GetMapping("/{notificationGroupId}")
    public ApiResponse<NotificationGroupVO> getNotificationGroup(@PathVariable Long notificationGroupId) {
        return ApiResponse.success(notificationGroupService.getNotificationGroup(notificationGroupId));
    }

    /**
     * 删除通知分组配置
     *
     * @param dto 通知分组配置ID，多个ID之间用逗号(,)间隔
     * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<com.dbappsecurity.aas.module.notification.entity.NotificationGroupVO>>
     * @author stream.shen

     * @date 2022/12/19 11:19:00
     */
    @ApiLog("删除通知分组配置")
    @DeleteMapping
    public ApiResponse<ArrayList<NotificationGroupVO>> delete(@RequestBody NotificationGroupDelDTO dto) {
        return ApiResponse.success(notificationGroupService.delete(dto.getNotificationGroupId()));
    }

}

