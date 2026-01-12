package com.dbappsecurity.aas.module.aidsc.datastatistics;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.module.aidsc.AidscConfigService;
import com.dbappsecurity.aas.module.audit.log.service.LogAuditService;
import com.dbappsecurity.aas.module.schedule.service.ScheduleJobService;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Aidsc文件资产数据预统计定时任务
 * 一次推送10分钟的文件资产数据
 *
 * @author zhen.li
 * @ClassName AidscResFilePreStatisticsJob.java
 * @createTime 2023/6/12 9:37:00
 */
@Slf4j
@Component
public class AidscResFilePreStatisticsJob extends AbstractDataStatisticsJob {

  private static final AtomicBoolean AIDSC_RES_FILE_PRE_STATISTICS_JOB_SINGLETON_EXECUTION_LOCK = new AtomicBoolean(true);

  public AidscResFilePreStatisticsJob(LogAuditService logAuditService, AidscConfigService aidscConfigService,
      ScheduleJobService scheduleJobService, AppConfig appConfig, JdbcTemplate clickhouseJdbcTemplate) {
    super(logAuditService, aidscConfigService, scheduleJobService, appConfig, clickhouseJdbcTemplate);
  }

  @Override
  public void run() {
    super.run();
  }

  /**
   * 获取定时任务单例执行锁
   *
   * @return java.util.concurrent.atomic.AtomicBoolean
   *
   * @author stream.shen
   * @date 2023/4/24 10:57
   */
  @Override
  public AtomicBoolean getSingletonExecutionLock() {
    return AIDSC_RES_FILE_PRE_STATISTICS_JOB_SINGLETON_EXECUTION_LOCK;
  }

  @Override
  public void dataDeal(Map<String, Object> data) {
    super.dataDeal(data);
    String dataInfos = (String) data.get("tag_infos");
    List<Map<String,Object>> tagInfosList = new LinkedList<>();
    Set<String> sipSet = new HashSet<>();
    Set<String> sportSet = new HashSet<>();
    Set<String> fileAssetsIdSet = new HashSet<>();
    Set<String> loginUserSet = new HashSet<>();
    data.put("tag_infos", tagInfosList);
    data.put("src_ip", sipSet);
    data.put("src_port", sportSet);
    data.put("src_user_name", loginUserSet);
    data.put("file_assets_id", fileAssetsIdSet);
    if("[]".equals(dataInfos) || CharSequenceUtil.isBlank(dataInfos)){
      return;
    }
    try {
      Set<String> tagSet = new HashSet<>();
      List<String> dataTagHitDetails = new ArrayList<>();
      List<String> tagInfoList = JSON.parseArray(dataInfos,String.class);
      tagInfoList.forEach(el->{
        List<String> strings = CharSequenceUtil.split(el,"|&~&|");
        sipSet.add(strings.get(0));
        sportSet.add(strings.get(1));
        fileAssetsIdSet.add(strings.get(2));
        if(CharSequenceUtil.isNotBlank(strings.get(3))){
          loginUserSet.add(strings.get(3));
        }
        String dataTagHitDetail = strings.get(4);
        if (StrUtil.isNotBlank(dataTagHitDetail) && !dataTagHitDetail.equals("{}")) {
          dataTagHitDetails.add(dataTagHitDetail);
          tagSet.addAll(JSONObject.parseObject(dataTagHitDetail).keySet());
        }
      });
      for (String tag : tagSet) {
        long visitCount = 0L, visitVolume = 0L;
        for (String dataTagHitDetail : dataTagHitDetails) {
          JSONObject dataTagJson = JSONObject.parseObject(dataTagHitDetail);
          if (dataTagJson.containsKey(tag)) {
            visitCount++;
            visitVolume += JSONObject.toJSONString(dataTagJson.get(tag)).getBytes().length;
          }
        }
        Map<String,Object> map = new HashMap<>();
        map.put("tag", tag);
        map.put("visitCount", visitCount);
        map.put("visitVolume", visitVolume);
        tagInfosList.add(map);
      }
      data.put("src_ip", JSONObject.toJSONString(sipSet));
      data.put("src_port", sportSet);
      data.put("file_assets_id", fileAssetsIdSet);
      data.put("src_user_name", JSONObject.toJSONString(loginUserSet));
      data.put("tag_infos", JSONObject.toJSONString(tagInfosList));
      data.put("file_assets_name",this.quote((String) data.get("file_assets_name")));
    }catch (Exception e){
      log.error("文件资源预统计汇总数据标签信息异常：{}", e.getMessage(),e);
    }
  }
}
