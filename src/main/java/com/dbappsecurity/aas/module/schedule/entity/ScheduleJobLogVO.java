package com.dbappsecurity.aas.module.schedule.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 *
 * 定时任务日志记录表 返回给前端的视图对象
 *
 * @author stream.shen

 * @createTime 2023/02/21 16:32:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class ScheduleJobLogVO extends ScheduleJobLog {

}
