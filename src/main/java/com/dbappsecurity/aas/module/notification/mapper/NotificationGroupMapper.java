package com.dbappsecurity.aas.module.notification.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dbappsecurity.aas.module.notification.entity.NotificationGroup;
import com.dbappsecurity.aas.module.notification.entity.NotificationGroupQuery;
import com.dbappsecurity.aas.module.notification.entity.NotificationGroupVO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 *
 *  通知分组配置Mapper 接口
 *
 *
 * @author stream.shen

 * @createTime 2022/12/19 11:19:00
 */
@Mapper
public interface NotificationGroupMapper extends BaseMapper<NotificationGroup> {

  /**
   *  通知分组配置分页查询
   *
   * @param page 分页对象
   * @param query 通知分组配置查询条件对象
   * @return
   * @throws
   * @author stream.shen

   * @date 2022/12/19 11:19:00
  */
    Page<NotificationGroupVO> findNotificationGroupPage(@Param("page") Page page, @Param("query") NotificationGroupQuery query);

}
