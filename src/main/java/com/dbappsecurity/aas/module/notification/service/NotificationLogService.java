package com.dbappsecurity.aas.module.notification.service;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.dbappsecurity.aas.module.notification.entity.NotificationLog;
import com.dbappsecurity.aas.module.notification.entity.NotificationStatusEnum;
import com.dbappsecurity.aas.module.notification.mapper.NotificationLogMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 通知发送日志 服务类
 *
 * @author spike.wang
 * @createTime 2022/07/11 20:22:00
 */
@Slf4j
@Service
public class NotificationLogService extends ServiceImpl<NotificationLogMapper, NotificationLog> {


  /**
   * 获取每一种发送渠道的队列中的第一条日志
   *
   * @return java.util.List<com.dbappsecurity.aas.module.notification.entity.NotificationLog> 每种发送渠道的队列中第一条日志
   *
   * @author spike.wang
   * @date 2022/7/12 23:05
   */
  public List<NotificationLog> getQueuingLogPerChannel() {
    return this.baseMapper.getQueuingLogPerChannel();
  }

  /**
   * 把所有的发送中的日志状态重置成排队中的日志，用于在启动时重置掉上次意外停止时的日志状态
   *
   * @author spike.wang
   * @date 2022/7/13 13:58
   */
  public void resetAllSendingLog() {
    UpdateWrapper<NotificationLog> updateWrapper = new UpdateWrapper<>();
    updateWrapper.set(NotificationLog.NOTIFICATION_SEND_STATUS, NotificationStatusEnum.QUEUING)
        .eq(NotificationLog.NOTIFICATION_SEND_STATUS, NotificationStatusEnum.SENDING);

    int updateRows = this.baseMapper.update(null, updateWrapper);
    if (updateRows > 0) {
      log.info("已把{}条通知日志的状态从发送中修正为排队中", updateRows);
    }
  }

  /**
   * 把所有长时间没发送的无效日志全部重置为失败状态
   * <br>
   * 将所有七天前未发送成功或发送失败日志全部忽略，这些数据被认定为失去时效性
   *
   * @return void
   * @throws
   * @author stream.shen
   * @date 2024/4/3 16:04
  */
  public void ignoreInvalidLog(){
    UpdateWrapper<NotificationLog> updateWrapper = new UpdateWrapper<>();
    updateWrapper.set(NotificationLog.NOTIFICATION_SEND_STATUS,NotificationStatusEnum.FAILED)
        .set(NotificationLog.NOTIFICATION_SEND_RESULT,"长时间未发送，忽略该日志")
        .set(NotificationLog.NOTIFICATION_RESPONSE_DETAIL,"长时间未发送，忽略该日志")
        .notIn(NotificationLog.NOTIFICATION_SEND_STATUS,new ArrayList<>(){{
          add(NotificationStatusEnum.SUCCESS);
          add(NotificationStatusEnum.FAILED);
        }})
        .le(NotificationLog.NOTIFICATION_CREATE_TIME, LocalDateTime.now().minusDays(7));

    int updateRows = this.baseMapper.update(null,updateWrapper);
    if (updateRows > 0) {
      log.info("已忽略{}条过期的通知日志", updateRows);
    }
  }

  /**
   * 把通知日志的旧状态更新为新状态
   *
   * @param notificationLog 待修改的通知日志对象
   * @param newStatus       要更新成的新状态
   *
   * @return boolean true - 更新成功，false - 更新失败，可能已被其他线程更新
   *
   * @author spike.wang
   * @date 2022/7/13 14:36
   */
  public boolean compareAndSetStatus(NotificationLog notificationLog, NotificationStatusEnum newStatus) {
    NotificationStatusEnum oldStatus = notificationLog.getNotificationSendStatus();
    UpdateWrapper<NotificationLog> updateWrapper = new UpdateWrapper<>();
    updateWrapper.set(NotificationLog.NOTIFICATION_SEND_STATUS, newStatus)
        .eq(NotificationLog.NOTIFICATION_LOG_ID, notificationLog.getNotificationLogId())
        .eq(NotificationLog.NOTIFICATION_SEND_STATUS, oldStatus);

    return this.update(updateWrapper);
  }


}
