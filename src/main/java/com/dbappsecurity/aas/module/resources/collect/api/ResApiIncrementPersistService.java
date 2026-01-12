package com.dbappsecurity.aas.module.resources.collect.api;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.dbappsecurity.aas.module.resources.entity.ResApi;
import com.dbappsecurity.aas.module.resources.entity.ResApiDataTagHitLog;
import com.dbappsecurity.aas.module.resources.service.ResApiDataTagHitLogService;
import com.dbappsecurity.aas.module.resources.service.ResApiService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

/**
 * API资源相关增量数据入库服务
 *
 * @author spike.wang
 * @ClassName ResApiIncrementPersistService.java
 * @createTime 2024/1/22 19:59:00
 */
@Slf4j
@Service
public class ResApiIncrementPersistService {

  private final ResApiService resApiService;

  private final ResApiDataTagHitLogService resApiDataTagHitLogService;

  public ResApiIncrementPersistService(ResApiService resApiService,
      ResApiDataTagHitLogService resApiDataTagHitLogService) {
    this.resApiService = resApiService;
    this.resApiDataTagHitLogService = resApiDataTagHitLogService;
  }

  /**
   * 入库API资源
   *
   * @param resApi 待入库的API资源
   *
   * @return boolean true - 入库成功，false - 入库失败，可能API已不存在或更新时间对不上
   *
   * @author spike.wang
   * @date 2024/3/13 0:13
   */
  @Transactional(rollbackFor = Exception.class)
  public boolean persistResApi(ResApi resApi) {
    LambdaUpdateWrapper<ResApi> updateWrapper = new LambdaUpdateWrapper<ResApi>()
        .eq(ResApi::getApiId, resApi.getApiId())
        .eq(ResApi::getUpdateTime, resApi.getUpdateTime());

    return this.resApiService.update(resApi, updateWrapper);
  }

  /**
   * 入库去重数据
   *
   * @param updateResApiEntity 去重数据实体
   * @param updateDataNumApi   用于更新去重数据量的API对象
   *
   * @return boolean true - 入库成功，false - 入库失败，可能数据更新时间对不上或不存在
   *
   * @author spike.wang
   * @date 2024/3/13 0:14
   */
  @Transactional(rollbackFor = Exception.class)
  public boolean persistDataTagHitLog(ResApiDataTagHitLog updateResApiEntity, ResApi updateDataNumApi) {
    if (updateResApiEntity == null) {
      return true;
    }

    LambdaUpdateWrapper<ResApi> resApiUpdateWrapper = new LambdaUpdateWrapper<ResApi>()
        .eq(ResApi::getApiId, updateDataNumApi.getApiId())
        .eq(ResApi::getUpdateTime, updateDataNumApi.getUpdateTime());
    boolean resApiUpdateSuccess = this.resApiService.update(updateDataNumApi, resApiUpdateWrapper);
    if (!resApiUpdateSuccess) {
      log.warn("API资源 {} 保存去重数据量 ResApi 入库失败，可能数据已被更新", updateDataNumApi.getApiId());
      TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();

      return false;
    }

    LambdaUpdateWrapper<ResApiDataTagHitLog> tagHitLogUpdateWrapper = new LambdaUpdateWrapper<ResApiDataTagHitLog>()
        .eq(ResApiDataTagHitLog::getResApiDataTagHitLogId, updateResApiEntity.getResApiDataTagHitLogId())
        .eq(ResApiDataTagHitLog::getUpdateTime, updateResApiEntity.getUpdateTime());
    boolean dataTagHitLogUpdateSuccess = this.resApiDataTagHitLogService.update(updateResApiEntity,
        tagHitLogUpdateWrapper);
    if (!dataTagHitLogUpdateSuccess) {
      log.warn("API资源 {} 去重数据详情保存失败，可能数据已被更新", updateResApiEntity.getResApiDataTagHitLogId());
      TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();

      return false;
    }

    return true;
  }

}
