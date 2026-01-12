package com.dbappsecurity.aas.module.schedule.entity;

import lombok.Data;
import lombok.ToString;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;


/**
 *
 * 定时任务日志记录表 业务bean对象
 *
 * @author stream.shen

 * @createTime 2023/02/21 16:32:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ScheduleJobLogBO extends ScheduleJobLog {

}
