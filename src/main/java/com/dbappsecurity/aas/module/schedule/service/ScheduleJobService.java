package com.dbappsecurity.aas.module.schedule.service;


import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.schedule.core.ScheduledJobKeeperImpl;
import com.dbappsecurity.aas.module.schedule.entity.ScheduleJob;
import com.dbappsecurity.aas.module.schedule.entity.ScheduleJobBO;
import com.dbappsecurity.aas.module.schedule.entity.ScheduleJobQuery;
import com.dbappsecurity.aas.module.schedule.entity.ScheduleJobVO;
import com.dbappsecurity.aas.module.schedule.mapper.ScheduleJobMapper;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


/**
 * 定时任务表 服务类
 *
 * @author stream.shen
 * @createTime 2023/02/21 16:32:00
 */
@Service
public class ScheduleJobService extends ServiceImpl<ScheduleJobMapper, ScheduleJob> {

  private final ScheduledJobKeeperImpl scheduledJobKeeper;

  public ScheduleJobService(ScheduledJobKeeperImpl scheduledJobKeeper) {
    this.scheduledJobKeeper = scheduledJobKeeper;
  }

  /**
   * 新增定时任务表
   *
   * @param scheduleJob 新增定时任务表实体对象
   *
   * @return com.dbappsecurity.aas.module.schedule.entity.ScheduleJob
   *
   * @author stream.shen
   * @date 2023/02/21 16:32:00
   */
  public ScheduleJobBO addScheduleJob(ScheduleJobBO scheduleJob) {
    this.baseMapper.insert(scheduleJob);
    return scheduleJob;
  }

  /**
   * 修改定时任务表
   *
   * @param scheduleJob 修改定时任务表实体对象
   *
   * @return com.dbappsecurity.aas.module.schedule.entity.ScheduleJob
   *
   * @author stream.shen
   * @date 2023/02/21 16:32:00
   */
  @Transactional(rollbackFor = Exception.class)
  public ScheduleJobBO updateScheduleJob(ScheduleJobBO scheduleJob) {
    this.updateById(scheduleJob);
    return scheduleJob;
  }

  /**
   * 查询定时任务表列表
   *
   * @param scheduleJob 定时任务表查询条件对象
   *
   * @return com.dbappsecurity.aas.common.Pages<com.dbappsecurity.aas.module.schedule.entity.ScheduleJobVO>
   *
   * @author stream.shen
   * @date 2023/02/21 16:32:00
   */
  public Pages<ScheduleJobVO> getScheduleJobPages(ScheduleJobQuery scheduleJob) {
    Page<ScheduleJobVO> page = this.baseMapper.findScheduleJobPage(scheduleJob.getPages().toMpPage(), scheduleJob);
    return Pages.fromMpPage(page);
  }

  /**
   * 获取单个定时任务表
   *
   * @param scheduleJobId 定时任务表ID
   *
   * @return com.dbappsecurity.aas.module.schedule.entity.ScheduleJobVO
   *
   * @author stream.shen
   * @date 2023/02/21 16:32:00
   */
  public ScheduleJobVO getScheduleJob(Long scheduleJobId) {
    ScheduleJobVO scheduleJobVO = new ScheduleJobVO();
    ScheduleJob scheduleJob = this.getById(scheduleJobId);
    if (ObjectUtil.isNotNull(scheduleJob)) {
      BeanUtils.copyProperties(scheduleJob, scheduleJobVO);
    } else {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_ERROR, "1");
    }
    return scheduleJobVO;
  }

  /**
   * 删除定时任务表
   *
   * @param scheduleJobId 定时任务表ID，多个ID之间用逗号(,)间隔
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.schedule.entity.ScheduleJobVO>
   *
   * @author stream.shen
   * @date 2023/02/21 16:32:00
   */
  public ArrayList<ScheduleJobVO> delete(Collection<Long> scheduleJobId) {
    if (CollectionUtil.isEmpty(scheduleJobId)) {
      return new ArrayList<>(0);
    }
    Wrapper<ScheduleJob> wrapper = new LambdaQueryChainWrapper<>(this.baseMapper)
        .in(ScheduleJob::getScheduleJobId, scheduleJobId)
        .getWrapper();
    List<ScheduleJob> scheduleJobList = this.baseMapper.selectList(wrapper);
    ArrayList<ScheduleJobVO> voList = scheduleJobList.stream()
        .map(o -> {
          ScheduleJobVO vo = new ScheduleJobVO();
          BeanUtils.copyProperties(o, vo);
          return vo;
        }).collect(Collectors.toCollection(ArrayList::new));
    this.baseMapper.deleteByIds(scheduleJobList);
    this.baseMapper.delete(wrapper);
    return voList;
  }

  public boolean startScheduleJob(String key) {
    return scheduledJobKeeper.start(key,null);
  }

  public boolean stopScheduleJob(String key,Boolean mayInterruptRunning) {
    return scheduledJobKeeper.stop(key,mayInterruptRunning);
  }

  public boolean restartScheduleJob( String key,Boolean mayInterruptRunning) {
    return scheduledJobKeeper.restart(key,mayInterruptRunning,null);
  }

}
