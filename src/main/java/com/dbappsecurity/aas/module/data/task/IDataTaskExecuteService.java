package com.dbappsecurity.aas.module.data.task;

import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceException;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.data.entity.DataPartition;
import com.dbappsecurity.aas.module.data.entity.DataTask;
import com.dbappsecurity.aas.module.data.entity.DataTaskTypeEnum;

/**
 * 数据维护任务执行器
 *
 * @author spike.wang
 * @ClassName IDataTaskExecuteService.java
 * @createTime 2022/7/29 9:48:00
 */
public interface IDataTaskExecuteService {

  /**
   * 获取支持的任务类型
   *
   * @return com.dbappsecurity.aas.module.data.entity.DataTaskTypeEnum 支持的任务类型
   *
   * @author spike.wang
   * @date 2022/7/29 9:52
   */
  DataTaskTypeEnum getSupportTaskType();

  /**
   * 检查数据分区是否可以执行任务操作
   *
   * @param dataPartition 待检查的数据分区
   *
   * @throws ServiceException 此数据分区无法执行此操作
   * @author spike.wang
   * @date 2022/8/4 20:33
   */
  void checkDataPartitionCanExecute(DataPartition dataPartition);

  /**
   * 锁定数据
   *
   * @param dataTask 待执行的数据任务
   *
   * @return boolean true - 数据锁定成功，false - 数据锁定失败
   *
   * @author spike.wang
   * @date 2022/7/31 18:32
   */
  boolean lockData(DataTask dataTask);

  /**
   * 执行数据维护任务
   *
   * @param dataTask 待执行的数据维护任务
   *
   * @author spike.wang
   * @date 2022/7/29 9:52
   */
  void execute(DataTask dataTask);

  /**
   * 解锁数据
   *
   * @param dataTask 待解锁的数据任务
   *
   * @author spike.wang
   * @date 2022/7/31 18:40
   */
  void unlockData(DataTask dataTask);

  /**
   * 执行成功之后的回调
   *
   * @param dataTask 正在执行的数据维护任务
   *
   * @author spike.wang
   * @date 2022/7/31 19:07
   */
  void onSuccess(DataTask dataTask);

  /**
   * 执行失败后的回调
   *
   * @param dataTask 正在执行的数据维护任务
   *
   * @author spike.wang
   * @date 2022/7/31 19:07
   */
  void onFailed(DataTask dataTask);

  /**
   * 抛出异常，标记数据维护任务执行失败
   *
   * @param reason 失败原因
   *
   * @author spike.wang
   * @date 2022/7/31 18:20
   */
  default ServiceException failed(String reason) {
    return ServiceExceptionUtil.buildException(ExceptionEnum.DATA_MANAGE_TASK_EXECUTE_FAILED, (Object) reason);
  }
}
