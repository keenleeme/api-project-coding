package com.dbappsecurity.aas.module.aidsc.datastatistics;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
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
 * 策略四：每5分钟，单源IP访问单个接口次数统计
 *
 * @author stream.shen
 * @ClassName AidscPolicy3Job.java
 * @createTime 2023/3/4 15:00:00
 */
@Slf4j
@Component
public class AidscPolicy4Job extends AbstractDataStatisticsJob {

  private static final AtomicBoolean AIDSC_POLICY_4_JOB_SINGLETON_EXECUTION_LOCK = new AtomicBoolean(true);
  public AidscPolicy4Job(LogAuditService logAuditService,
      AidscConfigService aidscConfigService, ScheduleJobService scheduleJobService,
      AppConfig appConfig, JdbcTemplate clickhouseJdbcTemplate) {
    super(logAuditService, aidscConfigService, scheduleJobService, appConfig, clickhouseJdbcTemplate);
  }

  @Override
  public void run() {
    super.run();
  }

  @Override
  public AtomicBoolean getSingletonExecutionLock() {
    return AIDSC_POLICY_4_JOB_SINGLETON_EXECUTION_LOCK;
  }

  @Override
  public void dataDeal(Map<String, Object> data) {
    super.dataDeal(data);
    String dataInfos = (String) data.get("tag_infos");
    List<Map<String,Object>> tagInfosList = new LinkedList<>();
    Set<String> sportSet = new HashSet<>();
    Set<String> loginUserSet = new HashSet<>();
    data.put("tag_infos", tagInfosList);
    data.put("src_port", sportSet);
    data.put("src_user_name", JSONUtil.toJsonStr(loginUserSet));
    if("[]".equals(dataInfos) || CharSequenceUtil.isBlank(dataInfos)){
      return;
    }
    try {
      Set<String> tagSet = new HashSet<>();
      List<String> dataTagHitDetails = new ArrayList<>();
      List<String> tagInfoList = JSON.parseArray(dataInfos,String.class);
      tagInfoList.forEach(el->{
        List<String> strings = CharSequenceUtil.split(el,"|&~&|");
        String dataTagHitDetail = strings.get(2);
        if (StrUtil.isNotBlank(dataTagHitDetail) && !dataTagHitDetail.equals("{}")) {
          dataTagHitDetails.add(dataTagHitDetail);
          tagSet.addAll(JSONObject.parseObject(dataTagHitDetail).keySet());
        }
        sportSet.add(StrUtil.toString(strings.get(0)));
        String loginUser = StrUtil.toString(strings.get(1));
        if (StrUtil.isNotBlank(loginUser)) {
          loginUserSet.add(loginUser);
        }
      });
      for (String tag : tagSet) {
        Map<String,Object> map = new HashMap<>();
        map.put("tag", tag);
        long visitCount = 0L, visitVolume = 0L;
        for (String dataTagHitDetail : dataTagHitDetails) {
          JSONObject dataTagJson = JSONObject.parseObject(dataTagHitDetail);
          if (dataTagJson != null && dataTagJson.containsKey(tag)) {
            visitCount++;
            visitVolume += JSONObject.toJSONString(dataTagJson.get(tag)).getBytes().length;
          }
        }
        map.put("visitCount", visitCount);
        map.put("visitVolume", visitVolume);
        tagInfosList.add(map);
      }
      data.put("src_port", sportSet);
      data.put("src_user_name", JSONUtil.toJsonStr(loginUserSet));
      data.put("tag_infos", JSONUtil.toJsonStr(tagInfosList));
    }catch (Exception e){
      log.error("API资源预统计汇总数据标签信息异常：{}",e.getMessage(), e);
    }
  }
}
