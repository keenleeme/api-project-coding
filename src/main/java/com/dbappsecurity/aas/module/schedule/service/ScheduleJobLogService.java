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
import com.dbappsecurity.aas.module.schedule.entity.ScheduleJobLog;
import com.dbappsecurity.aas.module.schedule.entity.ScheduleJobLogBO;
import com.dbappsecurity.aas.module.schedule.entity.ScheduleJobLogQuery;
import com.dbappsecurity.aas.module.schedule.entity.ScheduleJobLogVO;
import com.dbappsecurity.aas.module.schedule.mapper.ScheduleJobLogMapper;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


/**
 *
 * 定时任务日志记录表 服务类
 *
 *
 * @author stream.shen

 * @createTime 2023/02/21 16:32:00
 */
@Service
public class ScheduleJobLogService extends ServiceImpl<ScheduleJobLogMapper, ScheduleJobLog> {

    /**
     * 新增定时任务日志记录表
     *
     * @param scheduleJobLog 新增定时任务日志记录表实体对象
     * @return com.dbappsecurity.aas.module.schedule.entity.ScheduleJobLog
     * @throws
     * @author stream.shen

     * @date 2023/02/21 16:32:00
     */
    public ScheduleJobLogBO addScheduleJobLog(ScheduleJobLogBO scheduleJobLog){
      this.baseMapper.insert(scheduleJobLog);
      return scheduleJobLog;
    }

    /**
     * 修改定时任务日志记录表
     *
     * @param scheduleJobLog 修改定时任务日志记录表实体对象
     * @return com.dbappsecurity.aas.module.schedule.entity.ScheduleJobLog
     * @throws
     * @author stream.shen

     * @date 2023/02/21 16:32:00
     */
    @Transactional(rollbackFor = Exception.class)
    public ScheduleJobLogBO updateScheduleJobLog(ScheduleJobLogBO scheduleJobLog){
      this.updateById(scheduleJobLog);
      return scheduleJobLog;
    }

    /**
     * 查询定时任务日志记录表列表
     *
     * @param scheduleJobLog 定时任务日志记录表查询条件对象
     * @return com.dbappsecurity.aas.common.Pages<com.dbappsecurity.aas.module.schedule.entity.ScheduleJobLogVO>
     * @throws
     * @author stream.shen

     * @date 2023/02/21 16:32:00
     */
    public Pages<ScheduleJobLogVO> getScheduleJobLogPages(ScheduleJobLogQuery scheduleJobLog){
      Page<ScheduleJobLogVO> page = this.baseMapper.findScheduleJobLogPage(scheduleJobLog.getPages().toMpPage(), scheduleJobLog);
      return Pages.fromMpPage(page);
    }

    /**
     * 获取单个定时任务日志记录表
     *
     * @param scheduleJobLogId 定时任务日志记录表ID
     * @return com.dbappsecurity.aas.module.schedule.entity.ScheduleJobLogVO
     * @author stream.shen

     * @date 2023/02/21 16:32:00
     */
    public ScheduleJobLogVO getScheduleJobLog(Long scheduleJobLogId) {
        ScheduleJobLogVO scheduleJobLogVO = new ScheduleJobLogVO();
        ScheduleJobLog scheduleJobLog = this.getById(scheduleJobLogId);
        if (ObjectUtil.isNotNull(scheduleJobLog)) {
          BeanUtils.copyProperties(scheduleJobLog, scheduleJobLogVO);
        }else {
          throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_ERROR,"1");
        }
      return scheduleJobLogVO;
    }

    /**
     * 删除定时任务日志记录表
     *
     * @param scheduleJobLogId 定时任务日志记录表ID，多个ID之间用逗号(,)间隔
     * @return java.util.ArrayList<com.dbappsecurity.aas.module.schedule.entity.ScheduleJobLogVO>
     * @author stream.shen

     * @date 2023/02/21 16:32:00
     */
    public ArrayList<ScheduleJobLogVO> delete(Collection<Long> scheduleJobLogId) {
      if (CollectionUtil.isEmpty(scheduleJobLogId)) {
        return new ArrayList<>(0);
      }
      Wrapper<ScheduleJobLog> wrapper = new LambdaQueryChainWrapper<>(this.baseMapper)
        .in(ScheduleJobLog::getScheduleJobLogId, scheduleJobLogId)
        .getWrapper();
      List<ScheduleJobLog> scheduleJobLogList = this.baseMapper.selectList(wrapper);
      ArrayList<ScheduleJobLogVO> voList = scheduleJobLogList.stream()
                .map(o->{
                    ScheduleJobLogVO vo = new ScheduleJobLogVO();
                    BeanUtils.copyProperties(o, vo);
                    return vo;
                }).collect(Collectors.toCollection(ArrayList::new));
      this.baseMapper.deleteByIds(scheduleJobLogList);
      this.baseMapper.delete(wrapper);
      return voList;
    }

}
