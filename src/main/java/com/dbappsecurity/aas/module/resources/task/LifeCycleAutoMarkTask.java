package com.dbappsecurity.aas.module.resources.task;

import com.dbappsecurity.aas.module.resources.entity.ResAccountLifeCycleConfig;
import com.dbappsecurity.aas.module.resources.entity.ResApiLifeCycleConfig;
import com.dbappsecurity.aas.module.resources.entity.ResAppLifeCycleConfig;
import com.dbappsecurity.aas.module.resources.merge.ResAppMergeExecutionStatusLocker;
import com.dbappsecurity.aas.module.resources.merge.ResAppMergeExecutionStatusLocker.ExecutionStatusEnum;
import com.dbappsecurity.aas.module.resources.service.ResAccountService;
import com.dbappsecurity.aas.module.resources.service.ResApiService;
import com.dbappsecurity.aas.module.resources.service.ResAppService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * 生命周期自动打标定时任务
 *
 * @author zhen.li
 * @ClassName LifeCycleAutoMarkTask.java
 * @createTime 2022/11/22 16:03:00
 */
@Slf4j
@Component
public class LifeCycleAutoMarkTask {

  private final ResAppService resAppService;
  private final ResApiService resApiService;
  private final ResAccountService resAccountService;
  private final ResAppMergeExecutionStatusLocker statusLocker;

  public LifeCycleAutoMarkTask(ResAppService resAppService, ResApiService resApiService,
      ResAccountService resAccountService, ResAppMergeExecutionStatusLocker statusLocker) {
    this.resAppService = resAppService;
    this.resApiService = resApiService;
    this.resAccountService = resAccountService;
    this.statusLocker = statusLocker;
  }

  /**
   * 应用、API、账号生命周期自动打标任务 每天凌晨3点执行一次 将活跃数据和疑似下线数据打上标签 新发现：当前时间 - 发现时间 < 设置的生命周期 活跃：不满足新发现 且 当前时间 - 最近活跃时间 < 设置的生命周期
   * 疑似下线：不满足活跃 且 当前时间 - 最近活跃时间 > 设置的生命周期 复活：当处于疑似下线状态时，当前时间 - 最近活跃时间 < 设置的生命周期
   *
   * @author zhen.li
   * @date 2022/11/22 16:04
   */
  public synchronized void lifeCycleAutoMark() {
    log.info("应用、API、账号生命周期自动打标任务执行开始");

    statusLocker.setLock(ExecutionStatusEnum.ALL_RESOURCE_LIFE_CYCLE);
    try {
      this.lifeCycleAutoMarkAll();
    }catch (Exception e){
      log.warn("资源生命周期自动打标失败", e);
    }finally {
      statusLocker.releaseLock(ExecutionStatusEnum.ALL_RESOURCE_LIFE_CYCLE);
    }

    log.info("应用、API、账号生命周期自动打标任务执行结束");
  }

  public synchronized void lifeCycleAutoMarkAll(){
    ResAppLifeCycleConfig appLifeCycleConfig = resAppService.getResAppLifeCycleConfig();
    Integer appLifeCycleMarkPeriod = appLifeCycleConfig.getAppLifeCycleMarkPeriod();
    this.markResApp(appLifeCycleMarkPeriod);

    ResApiLifeCycleConfig apiLifeCycleConfig = resApiService.getResApiLifeCycleConfig();
    Integer apiLifeCycleMarkPeriod = apiLifeCycleConfig.getApiLifeCycleMarkPeriod();
    this.markResApi(apiLifeCycleMarkPeriod);

    ResAccountLifeCycleConfig resAccountLifeCycleConfig = resAccountService.getAccountLifeCycleConfig();
    Integer accountLifeCycleMarkPeriod = resAccountLifeCycleConfig.getAccountLifeCycleMarkPeriod();
    this.markResAccount(accountLifeCycleMarkPeriod);
  }

  @EventListener(ResAppLifeCycleConfig.class)
  public synchronized void markResApp() {
    log.info("应用生命周期打标开始");
    // 应用生命周期自动打标
    // 应用打标周期
    ResAppLifeCycleConfig appLifeCycleConfig = resAppService.getResAppLifeCycleConfig();
    Integer appLifeCycleMarkPeriod = appLifeCycleConfig.getAppLifeCycleMarkPeriod();

    statusLocker.setLock(ExecutionStatusEnum.APP_LIFE_CYCLE);
    try {
      //立即发布合并开始事件，让内存中的API资源开始入库，防止内存中的数据覆盖了数据库中的数据
      this.markResApp(appLifeCycleMarkPeriod);
      log.info("应用生命周期打标结束");
    } catch (Exception e) {
      log.warn("应用生命周期自动打标失败", e);
    } finally {
      //发布合并结束事件
      statusLocker.releaseLock(ExecutionStatusEnum.APP_LIFE_CYCLE);
    }
  }

  private void markResApp(Integer appLifeCycleMarkPeriod){
    // 将复活应用打上复活标签
    resAppService.markResAppAsRelive(appLifeCycleMarkPeriod);
    // 将活跃应用打上活跃标签
    resAppService.markResAppAsActive(appLifeCycleMarkPeriod);
    // 将疑似下线应用打上疑似下线标签
    resAppService.markResAppAsOffline(appLifeCycleMarkPeriod);
  }

  @EventListener(ResApiLifeCycleConfig.class)
  public synchronized void markResApi() {
    log.info("API生命周期打标开始");
    // API生命周期自动打标
    // API打标周期
    ResApiLifeCycleConfig apiLifeCycleConfig = resApiService.getResApiLifeCycleConfig();
    Integer apiLifeCycleMarkPeriod = apiLifeCycleConfig.getApiLifeCycleMarkPeriod();

    statusLocker.setLock(ExecutionStatusEnum.API_LIFE_CYCLE);
    try {
      this.markResApi(apiLifeCycleMarkPeriod);
      log.info("API生命周期打标结束");
    } catch (Exception e) {
      log.warn("API生命周期自动打标失败", e);
    } finally {
      statusLocker.releaseLock(ExecutionStatusEnum.API_LIFE_CYCLE);
    }
  }

  private void markResApi( Integer apiLifeCycleMarkPeriod){
    // 将复活API打上复活标签
    resApiService.markResApiAsRelive(apiLifeCycleMarkPeriod);
    // 将活跃API打上活跃标签
    resApiService.markResApiAsActive(apiLifeCycleMarkPeriod);
    // 将疑似下线API打上疑似下线标签
    resApiService.markResApiAsOffline(apiLifeCycleMarkPeriod);
  }

  @EventListener(ResAccountLifeCycleConfig.class)
  public synchronized void markResAccount() {
    log.info("账号生命周期打标开始");
    // 账号生命周期自动打标
    // 账号打标周期
    ResAccountLifeCycleConfig resAccountLifeCycleConfig = resAccountService.getAccountLifeCycleConfig();
    Integer accountLifeCycleMarkPeriod = resAccountLifeCycleConfig.getAccountLifeCycleMarkPeriod();

    statusLocker.setLock(ExecutionStatusEnum.ACCOUNT_LIFE_CYCLE);
    try {
      this.markResAccount(accountLifeCycleMarkPeriod);
      log.info("账号生命周期打标结束");
    } catch (Exception e) {
      log.warn("账号生命周期自动打标失败", e);
    }finally {
      statusLocker.releaseLock(ExecutionStatusEnum.ACCOUNT_LIFE_CYCLE);
    }
  }

  private void markResAccount(Integer accountLifeCycleMarkPeriod){
    // 将复活账号打上复活标签
    resAccountService.markResAccountAsRelive(accountLifeCycleMarkPeriod);
    // 将活跃账号打上活跃标签
    resAccountService.markResAccountAsActive(accountLifeCycleMarkPeriod);
    // 将疑似下线账号打上疑似下线标签
    resAccountService.markResAccountAsOffline(accountLifeCycleMarkPeriod);
  }

}
