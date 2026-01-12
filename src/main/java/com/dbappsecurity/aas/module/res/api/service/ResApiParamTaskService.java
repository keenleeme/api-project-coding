package com.dbappsecurity.aas.module.res.api.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.baomidou.mybatisplus.extension.conditions.update.UpdateChainWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.res.api.entity.ResApiParamTask;
import com.dbappsecurity.aas.module.res.api.mapper.ResApiParamTaskMapper;
import com.dbappsecurity.aas.module.resources.entity.ResApi;
import com.dbappsecurity.aas.module.resources.entity.enums.TaskStatusEnum;
import com.dbappsecurity.aas.module.resources.mapper.ResApiMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * API资源参数化任务Service接口
 *
 * @author stream.shen
 * @createTime 2025/9/22 9:56:00
 */
@Slf4j
@Service
public class ResApiParamTaskService extends ServiceImpl<ResApiParamTaskMapper,ResApiParamTask> {

  private final ResApiMapper resApiMapper;

  public ResApiParamTaskService(ResApiMapper resApiMapper) {
    this.resApiMapper = resApiMapper;
  }

  @Transactional
  public void saveResApiParamTask(ResApi resApi){
    String apiId = resApi.getApiId();

    ResApi oldResApi = this.resApiMapper.selectById(apiId);
    if(oldResApi == null){
      throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_ERROR,"1");
    }

    ResApiParamTask paramTask = new LambdaQueryChainWrapper<>(this.getBaseMapper())
        .eq(ResApiParamTask::getApiId,apiId)
        .notIn(ResApiParamTask::getApiParamStatus,TaskStatusEnum.EXECUTION_FAILED,TaskStatusEnum.EXECUTION_COMPLETED)
        .orderByDesc(ResApiParamTask::getApiParamTaskId)
        .last("LIMIT  1")
        .one();
    if(paramTask == null){

      ResApiParamTask resApiParamTask = new ResApiParamTask(oldResApi,oldResApi.getApiParamConfig(),resApi.getApiParamConfig());
      this.baseMapper.insert(resApiParamTask);
    }else {
      boolean updateFlag = new UpdateChainWrapper<>(this.getBaseMapper())
          .set(ResApiParamTask.NEW_API_PARAM_CONFIG, JSONObject.toJSONString(resApi.getApiParamConfig()))
          .eq(ResApiParamTask.API_ID,apiId)
          .eq(ResApiParamTask.API_PARAM_TASK_ID,paramTask.getApiParamTaskId())
          .eq(ResApiParamTask.API_PARAM_STATUS, TaskStatusEnum.TO_BE_EXECUTED)
          .update();
      if(!updateFlag){
        throw ServiceExceptionUtil.buildException(ExceptionEnum.RES_API_PARAM_TASK_ERROR);
      }
    }
  }

}