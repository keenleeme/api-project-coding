package com.dbappsecurity.aas.module.res.app.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.module.res.app.entity.AppMergeTaskConfig;
import com.dbappsecurity.aas.module.res.app.entity.ResAppMergeTask;
import com.dbappsecurity.aas.module.res.app.mapper.ResAppMergeTaskMapper;
import com.dbappsecurity.aas.module.resources.entity.ResAppMergeDTO;
import com.dbappsecurity.aas.module.resources.entity.enums.TaskStatusEnum;
import java.time.LocalDateTime;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * APP资源合并任务Service接口
 *
 * @author stream.shen
 * @createTime 2025/9/22 9:56:00
 */
@Slf4j
@Service
public class ResAppMergeTaskService extends ServiceImpl<ResAppMergeTaskMapper, ResAppMergeTask> {

  public ResAppMergeTaskService() {
  }

  @Transactional
  public void saveResAppMergeTask(ResAppMergeDTO resAppMergeDTO){
    ResAppMergeTask resAppMergeTask = new ResAppMergeTask();

    AppMergeTaskConfig appMergeTaskConfig = new AppMergeTaskConfig();
    appMergeTaskConfig.setAppDomain(resAppMergeDTO.getAppDomain())
        .setAppName(resAppMergeDTO.getAppName())
        .setToBeMergedAppIds(resAppMergeDTO.getToBeMergedAppIds());

    resAppMergeTask
        .setAppMergeTaskConfig(appMergeTaskConfig)
        .setAppMergeStatus(TaskStatusEnum.TO_BE_EXECUTED)
        .setAppMergeRunStartTime(LocalDateTime.now())
        .setAppMergeSubmitTime(LocalDateTime.now());

    this.baseMapper.insert(resAppMergeTask);
  }

}