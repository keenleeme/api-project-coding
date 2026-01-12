package com.dbappsecurity.aas.module.resources.task;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.QueryChainWrapper;
import com.dbappsecurity.aas.event.EventPublisher;
import com.dbappsecurity.aas.event.ResAppMergeAccountEndEvent;
import com.dbappsecurity.aas.event.ResAppMergeAccountStartEvent;
import com.dbappsecurity.aas.event.ResAppMergeCkSyncEvent;
import com.dbappsecurity.aas.event.ResAppMergeEndEvent;
import com.dbappsecurity.aas.module.resources.entity.ResApp;
import com.dbappsecurity.aas.module.resources.entity.ResAppMergeBO;
import com.dbappsecurity.aas.module.resources.merge.ResAppMergeApiMain;
import com.dbappsecurity.aas.module.resources.merge.url.ResAppMergeUrlMain;
import com.dbappsecurity.aas.module.resources.service.ResApiService;
import com.dbappsecurity.aas.module.resources.service.ResAppService;
import java.util.List;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 应用自动合并策略-根据相同域名合并
 *
 * @author stream.shen
 * @ClassName AppAutoMergePolicySameDomainName.java
 * @createTime 2023/8/29 19:20:00
 */
@Slf4j
@Component
public class AppAutoMergePolicySameDomainName implements IAppAutoMergePolicy {

  private final ResAppService resAppService;

  private final ResApiService resApiService;

  private final ResAppMergeUrlMain resAppMergeUrlMain;

  public AppAutoMergePolicySameDomainName(ResAppService resAppService, ResApiService resApiService,
      ResAppMergeUrlMain resAppMergeUrlMain) {
    this.resAppService = resAppService;
    this.resApiService = resApiService;
    this.resAppMergeUrlMain = resAppMergeUrlMain;
  }

  @Override
  public void exec() {
    log.info("应用自动合并定时任务-根据相同域名合并 开始");
    try {
      List<ResApp> resApps = new QueryChainWrapper<>(resAppService.getBaseMapper()).select(ResApp.APP_DOMAIN,
              "STRING_AGG(app_id::TEXT,',') AS " + ResApp.APP_ID, "COUNT(1) AS " + ResApp.APP_VISIT_NUM)
          .and(el->el.isNull(ResApp.URL_PREFIX).or().eq(ResApp.URL_PREFIX,""))
          .isNull(ResApp.SPLIT_SRC_APP_ID)
          .groupBy(ResApp.APP_DOMAIN).having("COUNT(1) > 1").orderByDesc("COUNT(1)").list();
      log.info("应用自动合并定时任务-根据相同域名合并-查询到需要合并的应用{}条，合并成{}条应用", resApps.stream().mapToLong(ResApp::getAppVisitNum).sum(),
          CollectionUtil.size(resApps));

      if (CollectionUtil.isNotEmpty(resApps)) {
        for (ResApp resApp : resApps) {
          long time = System.currentTimeMillis();
          try {
            Set<String> appIdSet = CollectionUtil.newHashSet(CharSequenceUtil.split(resApp.getAppId(), StringPool.COMMA, 0, true, true));
            ResApp resultApp = this.generateResAppName(appIdSet);
            this.mergeResApp(resultApp.getAppName(),resultApp.getAppNameUser(), resApp.getAppDomain(),appIdSet);
          } catch (Exception e) {
            log.error("应用自动合并定时任务-根据相同域名合并-执行合并任务异常：{}", e.getMessage(), e);
          }finally {
            time-=System.currentTimeMillis();
            log.info("应用自动合并定时任务-根据相同域名合并-合并应用{}执行耗时{}s",resApp.getAppDomain(),time/1000);
          }
        }
      }
    } catch (Exception e) {
      log.error("应用自动合并定时任务-根据相同域名合并-异常：{}", e.getMessage(), e);
    } finally {
      log.info("应用自动合并定时任务-根据相同域名合并 结束");
    }
  }

  private void mergeResApp(String appName,String appNameUser, String appDomain, Set<String> appIdSet) {
    //1.应用合并
    ResAppMergeBO resAppMergeBO = resAppService.mergeResApp(appName, appNameUser, appDomain, appIdSet);
    if (resAppMergeBO == null) {
      //应用不需要合并，跳过后续所有步骤
      return;
    }
    //2.API合并
    ResAppMergeApiMain apiMain = new ResAppMergeApiMain(resApiService);
    apiMain.merge(resAppMergeBO.getAppId(), resAppMergeBO.getAppIpPortSet(), CollectionUtil.newHashSet(appIdSet));
    //URL合并
    resAppMergeUrlMain.merge(resAppMergeBO.getAppId(), appIdSet);
    //3.账号合并
    try {
      //让这些应用的账号暂时不要新增
      EventPublisher.publishEvent(new ResAppMergeAccountStartEvent(appIdSet, resAppMergeBO.getAppId()));
      resAppService.mergeResAccount(resAppMergeBO.getAppId(), appIdSet);
    } finally {
      //让这些应用的账号可以新增
      EventPublisher.publishEvent(new ResAppMergeAccountEndEvent(appIdSet, resAppMergeBO.getAppId()));
    }
    //4.文件合并
    resAppService.mergeResFile(resAppMergeBO.getAppId(), appIdSet);
    //同送应用合并数据结束事件
    EventPublisher.publishEvent(new ResAppMergeEndEvent(resAppMergeBO.getAppIdSet().stream().toList(),resAppMergeBO.getAppId()));
    //推送用于CK数据同步的应用合并触发事件
    EventPublisher.publishEvent(new ResAppMergeCkSyncEvent(CollectionUtil.newArrayList(resAppMergeBO.getAppIdSet()), resAppMergeBO.getAppId()));
  }

  private ResApp generateResAppName(Set<String> appIdSet){
    ResApp resultApp = null;
    Long maxVisitNum = -1L;
    for (List<String> list : CollectionUtil.split(appIdSet, 1000)) {
      ResApp resApp = new LambdaQueryChainWrapper<>(resAppService.getBaseMapper())
          .select(ResApp::getAppName,ResApp::getAppNameUser,ResApp::getAppVisitNum)
          .in(ResApp::getAppId,list)
          .orderByDesc(ResApp::getAppVisitNum)
          .last("LIMIT 1")
          .one();

      if(resApp!=null){
        if(resApp.getAppVisitNum()>maxVisitNum){
          maxVisitNum= resApp.getAppVisitNum();
          resultApp = resApp;
        }
      }
    }

    return resultApp;
  }

}
