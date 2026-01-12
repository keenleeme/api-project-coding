package com.dbappsecurity.aas.module.log.delivery.task.service;


import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.event.EventPublisher;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.log.delivery.info.entity.LogDeliveryEvent;
import com.dbappsecurity.aas.module.log.delivery.info.entity.LogDeliveryInf;
import com.dbappsecurity.aas.module.log.delivery.info.mapper.LogDeliveryInfMapper;
import com.dbappsecurity.aas.module.log.delivery.task.entity.LogDeliveryTask;
import com.dbappsecurity.aas.module.log.delivery.task.entity.LogDeliveryTaskBO;
import com.dbappsecurity.aas.module.log.delivery.task.entity.LogDeliveryTaskQuery;
import com.dbappsecurity.aas.module.log.delivery.task.entity.LogDeliveryTaskVO;
import com.dbappsecurity.aas.module.log.delivery.task.mapper.LogDeliveryTaskMapper;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


/**
 * 日志外送任务 服务类
 *
 * @author stream.shen
 * @createTime 2022/05/26 20:13:00
 */
@Service
public class LogDeliveryTaskService extends ServiceImpl<LogDeliveryTaskMapper, LogDeliveryTask> {

  private final LogDeliveryInfMapper logDeliveryInfMapper;

  public LogDeliveryTaskService(LogDeliveryInfMapper logDeliveryInfMapper) {
    this.logDeliveryInfMapper = logDeliveryInfMapper;
  }

  /**
   * 新增日志外送任务
   *
   * @param logDeliveryTask 新增日志外送任务实体对象
   *
   * @return com.dbappsecurity.aas.module.log.delivery.task.entity.LogDeliveryTask
   *
   * @author stream.shen
   * @date 2022/5/27 10:27
   */
  public LogDeliveryTaskBO addLogDeliveryTask(LogDeliveryTaskBO logDeliveryTask) {
    //判断日志外送任务名称是否重复
    boolean isExist = new LambdaQueryChainWrapper<>(this.baseMapper).eq(LogDeliveryTask::getLogDeliveryTaskName,
            logDeliveryTask.getLogDeliveryTaskName()).exists();
    if(isExist){
      throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_DUPLICATION, "1");
    }
    this.baseMapper.insert(logDeliveryTask);
    EventPublisher.publishEvent(new LogDeliveryEvent(logDeliveryTask));
    return logDeliveryTask;
  }

  /**
   * 修改日志外送任务
   *
   * @param logDeliveryTask 修改日志外送任务实体对象
   *
   * @return com.dbappsecurity.aas.module.log.delivery.task.entity.LogDeliveryTask
   *
   * @author stream.shen
   * @date 2022/5/27 10:27
   */
  @Transactional(rollbackFor = Exception.class)
  public LogDeliveryTaskBO updateLogDeliveryTask(LogDeliveryTaskBO logDeliveryTask) {
    //判断日志外送任务名称是否重复
    boolean isExist = new LambdaQueryChainWrapper<>(this.baseMapper).eq(LogDeliveryTask::getLogDeliveryTaskName,
            logDeliveryTask.getLogDeliveryTaskName())
        .ne(LogDeliveryTask::getLogDeliveryTaskId, logDeliveryTask.getLogDeliveryTaskId()).exists();
    if(isExist){
      throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_DUPLICATION, "1");
    }
    this.updateById(logDeliveryTask);
    EventPublisher.publishEvent(new LogDeliveryEvent(logDeliveryTask));
    return logDeliveryTask;
  }

  /**
   * 查询日志外送任务列表
   *
   * @param logDeliveryTask 日志外送任务查询条件对象
   *
   * @return com.dbappsecurity.aas.common.Pages<com.dbappsecurity.aas.module.log.delivery.task.entity.LogDeliveryTaskVO>
   *
   * @author stream.shen
   * @date 2022/5/27 10:27
   */
  public Pages<LogDeliveryTaskVO> getLogDeliveryTaskPages(LogDeliveryTaskQuery logDeliveryTask) {
    Page<LogDeliveryTaskVO> page = this.baseMapper.findLogDeliveryTaskPage(logDeliveryTask.getPages().toMpPage(),
        logDeliveryTask);
    return Pages.fromMpPage(page);
  }

  /**
   * 获取单个日志外送任务
   *
   * @param logDeliveryTaskId 日志外送任务ID
   *
   * @return com.dbappsecurity.aas.module.log.delivery.task.entity.LogDeliveryTaskVO
   *
   * @author stream.shen
   * @date 2022/5/27 10:27
   */
  public LogDeliveryTaskVO getLogDeliveryTask(Long logDeliveryTaskId) {
    LogDeliveryTaskVO logDeliveryTaskVO = new LogDeliveryTaskVO();
    LogDeliveryTask logDeliveryTask = this.getById(logDeliveryTaskId);
    if (ObjectUtil.isNotNull(logDeliveryTask)) {
      BeanUtils.copyProperties(logDeliveryTask, logDeliveryTaskVO);
    } else {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_ERROR, "1");
    }
    LogDeliveryInf inf = logDeliveryInfMapper.selectById(logDeliveryTask.getLogDeliveryInfId());
    if (ObjectUtil.isNotNull(inf)) {
      logDeliveryTaskVO.setLogDeliveryInfName(inf.getLogDeliveryInfName());
    }
    return logDeliveryTaskVO;
  }

  /**
   * 删除日志外送任务
   *
   * @param logDeliveryTaskId 日志外送任务ID，多个ID之间用逗号(,)间隔
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.log.delivery.task.entity.LogDeliveryTaskVO>
   *
   * @author stream.shen
   * @date 2022/5/27 10:27
   */
  public ArrayList<LogDeliveryTaskVO> delete(Collection<Long> logDeliveryTaskId) {
    if (CollectionUtil.isEmpty(logDeliveryTaskId)) {
      return new ArrayList<>(0);
    }
    Wrapper<LogDeliveryTask> wrapper = new LambdaQueryChainWrapper<>(this.baseMapper).in(
        LogDeliveryTask::getLogDeliveryTaskId, logDeliveryTaskId).getWrapper();
    List<LogDeliveryTask> logDeliveryTaskList = this.baseMapper.selectList(wrapper);
    ArrayList<LogDeliveryTaskVO> voList = logDeliveryTaskList.stream().map(o -> {
      LogDeliveryTaskVO vo = new LogDeliveryTaskVO();
      BeanUtils.copyProperties(o, vo);
      return vo;
    }).collect(Collectors.toCollection(ArrayList::new));
    this.baseMapper.delete(wrapper);
    if (CollectionUtil.isNotEmpty(logDeliveryTaskList)) {
      EventPublisher.publishEvent(new LogDeliveryEvent(logDeliveryTaskList.get(0)));
    }
    return voList;
  }

}
