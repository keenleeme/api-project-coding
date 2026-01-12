package com.dbappsecurity.aas.module.resources.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.JSONWriter.Feature;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.module.resources.entity.ResApiDataTagHitLog;
import com.dbappsecurity.aas.module.resources.mapper.ResApiDataTagHitLogMapper;
import com.google.common.hash.Hashing;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import net.agkn.hll.HLL;
import org.springframework.stereotype.Service;

/**
 * API资源数据标签命中记录 服务类
 *
 * @author zhen.li
 * @createTime 2022/12/15 14:00:00
 */
@Slf4j
@Service
public class ResApiDataTagHitLogService extends ServiceImpl<ResApiDataTagHitLogMapper, ResApiDataTagHitLog> {

  /**
   * 合并API去重数据锁
   */
  private static final ReentrantLock mergeApiDataTagHitLogLock = new ReentrantLock();

  /**
   * 计算API数据标签去重数据量
   * 1、判断API资源是否重复入库，如果是第一次入库，直接对命中详情中每个数据标签里内容去重统计即可；
   * 2、如果是重复入库，需要将本次命中详情和历史记录的命中详情进行比较去重，之后再统计去重数量。
   *
   * @param apiId               API资源ID
   * @param dataTagHitDetailMap 数据标签命中详情
   * @return 去重数据量
   */
  public Long calculatorNoRepeatDataVolume(String apiId, Map<String, List<String>> dataTagHitDetailMap) {
    // 如果API资源ID为空，说明是第一次采集入库
    if (StrUtil.isBlank(apiId)) {
      return this.calculator(dataTagHitDetailMap);
    }
    // 获取历史记录的命中详情
    ResApiDataTagHitLog resApiDataTagHitLog = new LambdaQueryChainWrapper<>(this.baseMapper).eq(ResApiDataTagHitLog::getApiId, apiId).one();
    // 若历史记录不为空，说明之前入库时已经存在命中详情
    if (null != resApiDataTagHitLog) {
      String historyDataTagHitDetail = resApiDataTagHitLog.getResApiDataTagHitDetail();
      // 数据标签命中详情历史记录
      JSONObject historyDataTagHitDetailObj = JSONObject.parseObject(historyDataTagHitDetail);
      // 当前数据标签命中详情与历史记录的命中详情进行比较去重, 得到汇总之后的记录
      // Map<String, List<String>> summaryMap = this.dataTagHitDetailCompareAndDistinct(dataTagHitDetailMap, historyDataTagHitDetailObj);
      this.dataTagHitDetailCompareAndDistinct(dataTagHitDetailMap, historyDataTagHitDetailObj);
      // 更新数据标签命中记录表数据
      resApiDataTagHitLog.setResApiDataTagHitDetail(JSONObject.toJSONString(historyDataTagHitDetailObj));
      this.baseMapper.updateById(resApiDataTagHitLog);
      return this.calculator(historyDataTagHitDetailObj);
    }
    // 若历史记录为空，可能是之前的数据确实不存在命中详情，当前记录存在，直接计算即可
    Long dataVolume = this.calculator(dataTagHitDetailMap);
    // 将命中详情和API资源关联关系保存入库
    this.saveResApiDataTagHitLog(apiId, dataTagHitDetailMap);
    return dataVolume;
  }


  private Long calculator(JSONObject jsonObject) {
    long noRepeatDataVolume = 0L;
    for (String key : jsonObject.keySet()) {
      byte[] hllBytes = jsonObject.getBytes(key);
      HLL hll = HLL.fromBytes(hllBytes);
      noRepeatDataVolume += hll.cardinality();
    }

    return noRepeatDataVolume;
  }

  /**
   * 根据API资源ID获取对应的去重数据统计对象，如果找不到则直接创建
   *
   * @param apiId API资源ID
   *
   * @return com.dbappsecurity.aas.module.resources.entity.ResApiDataTagHitLog 去重数据统计对象，可能为空
   *q
   * @author spike.wang
   * @date 2023/5/24 22:28
   */
  public ResApiDataTagHitLog getOrBuildByResApiId(String apiId) {
    ResApiDataTagHitLog hitLog = new LambdaQueryChainWrapper<>(this.baseMapper)
        .eq(ResApiDataTagHitLog::getApiId, apiId)
        .orderByDesc(ResApiDataTagHitLog::getResApiDataTagHitLogId)
        .last(" limit 1 ")
        .one();
    if (hitLog == null) {
      hitLog = new ResApiDataTagHitLog();
      hitLog.setApiId(Long.valueOf(apiId))
          .setResApiDataTagHitDetail("{}");
      this.save(hitLog);
    }

    return hitLog;
  }


  /**
   * 通过数据标签命中详情计算去重数据量
   *
   * @param dataTagHitDetails 数据标签命中详情
   * @return java.lang.Long
   * @author zhen.li
   * @date 2022/12/15 20:17
  */
  private Long calculator(Map<String, List<String>> dataTagHitDetails) {
    long noRepeatDataVolume = 0L;
    for (Map.Entry<String, List<String>> entry : dataTagHitDetails.entrySet()) {
      List<String> dataTagValues = entry.getValue();
      // 数据标签内容去重数
      long distinctCount = dataTagValues.stream().distinct().count();
      noRepeatDataVolume += distinctCount;
    }
    return noRepeatDataVolume;
  }

  /**
   * 数据标签命中详情比较去重
   *
   * @param dataTagHitDetailMap        当前记录数据标签命中map
   * @param historyDataTagHitDetailMap 历史记录数据标签命中map
   * @return java.util.Map<java.lang.String, java.util.List < java.lang.String>>
   * @author zhen.li
   * @date 2022/12/15 20:16
   */
  private void dataTagHitDetailCompareAndDistinct(Map<String, List<String>> dataTagHitDetailMap, JSONObject historyDataTagHitDetailMap) {
    for (Entry<String, List<String>> newDetailEntry : dataTagHitDetailMap.entrySet()) {
      String key = newDetailEntry.getKey();
      List<String> detailValues = newDetailEntry.getValue();

      Object mergingObj = historyDataTagHitDetailMap.get(key);
      HLL hll;
      if (mergingObj instanceof JSONArray) {
        JSONArray valueArray = (JSONArray) mergingObj;
        log.info("老数据转换");
        hll = new HLL(14, 5);
        for (Object o : valueArray) {
          long hash = Hashing.murmur3_128().hashString(o.toString(), StandardCharsets.UTF_8).asLong();
          hll.addRaw(hash);
        }
      } else if (mergingObj instanceof byte[] || mergingObj instanceof String) {
        byte[] bytes = historyDataTagHitDetailMap.getBytes(key);
        hll = HLL.fromBytes(bytes);
      } else {
        if (mergingObj != null) {
          log.info("mergingObj {}", mergingObj.getClass());
        }
        hll = new HLL(14, 5);
        log.info("构建HLL");
      }

      for (String detailValue : detailValues) {
        long hash = Hashing.murmur3_128().hashString(detailValue, StandardCharsets.UTF_8).asLong();
        hll.addRaw(hash);
      }

      historyDataTagHitDetailMap.put(key, hll.toBytes());

    }

    for (Entry<String, Object> entry : historyDataTagHitDetailMap.entrySet()) {
      Object mergingObj = entry.getValue();
      if (mergingObj instanceof JSONArray) {
        JSONArray valueArray = (JSONArray) mergingObj;
        log.info("老数据转换");
        HLL hll = new HLL(14, 5);
        for (Object o : valueArray) {
          long hash = Hashing.murmur3_128().hashString(o.toString(), StandardCharsets.UTF_8).asLong();
          hll.addRaw(hash);
        }
        entry.setValue(hll.toBytes());
      }
    }



 /*   Map<String, Object> resultMap = new HashMap<>();
    // 数据标签key去重汇总
    Set<String> summaryKeySet = new HashSet<>();
    summaryKeySet.addAll(dataTagHitDetailMap.keySet());
    summaryKeySet.addAll(historyDataTagHitDetailMap.keySet());
    for (String key : summaryKeySet) {
      // 如果历史记录不包含该数据标签key，直接返回当前记录
      if (!historyDataTagHitDetailMap.containsKey(key)) {
        resultMap.put(key, dataTagHitDetailMap.get(key));
        continue;
      }

      //如果当前记录不包含该数据标签key，直接返回历史记录
      if (!dataTagHitDetailMap.containsKey(key)) {
        resultMap.put(key, historyDataTagHitDetailMap.get(key));
        continue;
      }

      // 历史记录和当前记录都包含，比较去重
      // 当前数据标签命中详情中，该数据标签对应的值
      Set<String> dataTagValue = CollUtil.newHashSet(dataTagHitDetailMap.get(key));
      // l历史数据标签命中详情中，该数据标签对应的值
      Set<String> historyDataTagValue = CollUtil.newHashSet(historyDataTagHitDetailMap.get(key));
      // 数据值汇总
      Set<String> summaryValueSet = new HashSet<>();
      summaryValueSet.addAll(dataTagValue);
      summaryValueSet.addAll(historyDataTagValue);
      resultMap.put(key, CollUtil.newArrayList(summaryValueSet));
    }
    return resultMap;*/
  }

  /**
   * 保存API资源的数据标签命中详情记录
   *
   * @param apiId             API资源ID
   * @param dataTagHitDetails 数据标签命中详情
   *
   * @author zhen.li
   * @date 2022/12/15 20:33
   */
  public void saveResApiDataTagHitLog(String apiId, Map<String, List<String>> dataTagHitDetails) {
    if (dataTagHitDetails != null) {
      ResApiDataTagHitLog resApiDataTagHitLog = new ResApiDataTagHitLog();
      resApiDataTagHitLog.setApiId(Long.valueOf(apiId));
      resApiDataTagHitLog.setResApiDataTagHitDetail(this.getDistinctDataTagHitDetails(dataTagHitDetails));
      this.save(resApiDataTagHitLog);
    }
  }

  private String getDistinctDataTagHitDetails(Map<String, List<String>> dataTagHitDetails) {
    for (Entry<String, List<String>> entry : dataTagHitDetails.entrySet()) {
      List<String> collectList = entry.getValue().stream().distinct().collect(Collectors.toList());
      entry.setValue(collectList);
    }
    return JSONObject.toJSONString(dataTagHitDetails);
  }

  public List<ResApiDataTagHitLog> queryByResApiList(Collection<String> resApiIdList) {
    QueryWrapper<ResApiDataTagHitLog> queryWrapper = new QueryWrapper<>();
    queryWrapper.in(ResApiDataTagHitLog.API_ID, resApiIdList);

    return this.list(queryWrapper);
  }


  public void removeByResApiList(Collection<String> resApiIdList) {
    UpdateWrapper<ResApiDataTagHitLog> updateWrapper = new UpdateWrapper<>();
    updateWrapper.in(ResApiDataTagHitLog.API_ID, resApiIdList);

    this.remove(updateWrapper);
  }

  /**
   * 合并API去重数据统计详情
   *
   * @param toResApiId   合并到的API的ID
   * @param fromResApiId 被合并的API的ID列表
   *
   * @return long 合并之后，此API的去重数据量
   *
   * @author spike.wang
   * @date 2023/5/18 15:01
   */
  public long mergeApiDataTagHitDetails(String toResApiId, List<String> fromResApiId) {
    // 为防止多线程高并发场景下，批量删除数据时死锁问题，执行业务前先加锁，保证单线程执行合并业务
    mergeApiDataTagHitLogLock.lock();
    try {
      List<ResApiDataTagHitLog> toLogList = this.queryByResApiList(Collections.singletonList(toResApiId));
      ResApiDataTagHitLog toLog;
      if (!toLogList.isEmpty()) {
        //一般不可能有多条，只会有一条
        toLog = toLogList.get(0);
      } else {
        toLog = new ResApiDataTagHitLog().setApiId(Long.valueOf(toResApiId)).setResApiDataTagHitDetail("{}");
      }
      Map<String, HLL> toHLLMap = toLog.generateTagNameHLLMapping();

      for (List<String> batchResApiId : CollUtil.split(fromResApiId, 100)) {
        List<ResApiDataTagHitLog> resApiDataTagHitLogs = this.queryByResApiList(batchResApiId);
        for (ResApiDataTagHitLog apiDataTagHitLog : resApiDataTagHitLogs) {
          Map<String, HLL> stringHLLMap = apiDataTagHitLog.generateTagNameHLLMapping();
          for (Entry<String, HLL> fromEntry : stringHLLMap.entrySet()) {
            String tagName = fromEntry.getKey();
            HLL fromHLL = fromEntry.getValue();
            toHLLMap.compute(tagName, (k, v) -> {
              if (v == null) {
                v = fromHLL;
              } else {
                v.union(fromHLL);
              }

              return v;
            });
          }
          this.removeByResApiList(batchResApiId);
        }
      }

      JSONObject hitLogObj = new JSONObject(toHLLMap.size());
      long apiNoRepeatDataVolume = 0;
      for (Entry<String, HLL> hitLogEntry : toHLLMap.entrySet()) {
        String dataTag = hitLogEntry.getKey();
        HLL hll = hitLogEntry.getValue();
        apiNoRepeatDataVolume += hll.cardinality();

        byte[] hllBytes = hll.toBytes();
        hitLogObj.put(dataTag, hllBytes);
      }

      String hitLogDetail = hitLogObj.toJSONString(Feature.WriteByteArrayAsBase64);
      toLog.setResApiDataTagHitDetail(hitLogDetail);
      this.saveOrUpdate(toLog);
      return apiNoRepeatDataVolume;
    } finally {
      // 合并API去重数据统计详情后，释放锁资源
      mergeApiDataTagHitLogLock.unlock();
    }
  }

  /**
   * 把数据库中保存的去重数据详情反序列化成HLL的map对象
   *
   * @param resApiDataTagHitLog 需要解析的数据详情对象
   *
   * @return java.util.Map<java.lang.String, net.agkn.hll.HLL> 解析结果，map的key为数据标签，value为数据内容的HLL
   *
   * @author spike.wang
   * @date 2023/5/18 15:07
   */
  private Map<String, HLL> parseDataTagHLLJson(ResApiDataTagHitLog resApiDataTagHitLog) {
    if (resApiDataTagHitLog == null) {
      return new HashMap<>(0);
    }
    String toDetailJsonString = resApiDataTagHitLog.getResApiDataTagHitDetail();
    if (!JSON.isValidObject(toDetailJsonString)) {
      return new HashMap<>(0);
    }
    JSONObject detailObj = JSON.parseObject(toDetailJsonString);
    Map<String, HLL> dataTagDataHLLMapping = new HashMap<>(detailObj.size());
    for (String tagKey : detailObj.keySet()) {
      byte[] hllBytes = detailObj.getBytes(tagKey);
      HLL hll = HLL.fromBytes(hllBytes);
      dataTagDataHLLMapping.put(tagKey, hll);
    }

    return dataTagDataHLLMapping;
  }

}
