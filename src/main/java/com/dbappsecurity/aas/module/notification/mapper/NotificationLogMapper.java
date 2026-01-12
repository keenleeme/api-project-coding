package com.dbappsecurity.aas.module.notification.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dbappsecurity.aas.module.notification.entity.NotificationLog;
import com.dbappsecurity.aas.module.notification.entity.NotificationStatusEnum;
import java.util.List;
import java.util.Set;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 通知发送日志 Mapper 接口
 *
 * @author spike.wang
 * @createTime 2022/07/11 20:22:00
 */
@Mapper
public interface NotificationLogMapper extends BaseMapper<NotificationLog> {

  /**
   * 获取每一种发送渠道的队列中的第一条日志
   *
   * @return java.util.List<com.dbappsecurity.aas.module.notification.entity.NotificationLog> 每种发送渠道的队列中第一条日志
   *
   * @author spike.wang
   * @date 2022/7/12 23:05
   */
  List<NotificationLog> getQueuingLogPerChannel();


  /**
   * 删除过期的通知日志
   *
   * @param statusList 要删除的日志的状态
   * @param keepCount  要保留的日志条数
   *
   * @return long 删除的条数
   *
   * @author spike.wang
   * @date 2022/7/14 17:02
   */
  long removeExpiredLog(@Param("statusList") Set<NotificationStatusEnum> statusList,
      @Param("keepCount") long keepCount);

}
