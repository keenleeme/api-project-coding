package com.dbappsecurity.aas.module.hengnao.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.CharsetUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.conditions.query.QueryChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.hengnao.entity.HengnaoApiCallCostTimeVO;
import com.dbappsecurity.aas.module.hengnao.entity.HengnaoApiCallCountVO;
import com.dbappsecurity.aas.module.hengnao.entity.HengnaoApiCallFailureRateTrendVO;
import com.dbappsecurity.aas.module.hengnao.entity.HengnaoApiCallLog;
import com.dbappsecurity.aas.module.hengnao.entity.HengnaoApiCallLogQuery;
import com.dbappsecurity.aas.module.hengnao.entity.HengnaoApiCallLogVO;
import com.dbappsecurity.aas.module.hengnao.mapper.HengnaoApiCallLogMapper;
import com.dbappsecurity.aas.module.resources.entity.ResApi;
import com.dbappsecurity.aas.module.resources.mapper.ResApiMapper;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import org.springframework.stereotype.Service;

/**
 * 恒脑API调用记录服务层
 *
 * @author zhen.li
 * @ClassName HengnaoApiCallLogService.java
 * @createTime 2024/8/6 19:16:00
 */
@Service
public class HengnaoApiCallLogService extends ServiceImpl<HengnaoApiCallLogMapper, HengnaoApiCallLog> {

  private final ResApiMapper resApiMapper;
  private final AppConfig appConfig;

  public HengnaoApiCallLogService(ResApiMapper resApiMapper, AppConfig appConfig) {
    this.resApiMapper = resApiMapper;
    this.appConfig = appConfig;
  }

  /**
   * 获取API资源最早的创建时间
   *
   * @return java.time.LocalDateTime
   *
   * @author zhen.li
   * @date 2024/7/19 16:11
   */
  public LocalDateTime getEarliestResApiCreateTime() {
    ResApi resApi = new QueryChainWrapper<>(this.resApiMapper)
        .orderByAsc(ResApi.CREATE_TIME)
        .last(" LIMIT 1").one();
    if (resApi == null) {
      return null;
    }
    return resApi.getCreateTime();
  }

  /**
   * 获取恒脑API调用记录列表
   *
   * @param query 恒脑API调用记录查询对象
   *
   * @return com.dbappsecurity.aas.common.Pages<HengnaoApiCallLogVO>
   *
   * @author zhen.li
   * @date 2024/8/6 20:08
   */
  public Pages<HengnaoApiCallLogVO> getHengnaoApiCallLogList(HengnaoApiCallLogQuery query) {
    Page<HengnaoApiCallLogVO> page = this.getBaseMapper()
        .findHengnaoApiCallLogList(query.getPage().toMpPage(), query);
    return Pages.fromMpPage(page);
  }

  /**
   * 获取恒脑API调用次数统计
   *
   * @param query 恒脑API调用记录查询对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.hengnao.entity.HengnaoApiCallCountVO>
   *
   * @author zhen.li
   * @date 2024/8/8 19:13
   */
  public ArrayList<HengnaoApiCallCountVO> getHengnaoApiCallCount(HengnaoApiCallLogQuery query) {
    return this.getBaseMapper().findHengnaoApiCallCount(query);
  }

  /**
   * 获取恒脑API调用耗时统计
   *
   * @param query 恒脑API调用记录查询对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.hengnao.entity.HengnaoApiCallCostTimeVO>
   *
   * @author zhen.li
   * @date 2024/8/8 19:13
   */
  public ArrayList<HengnaoApiCallCostTimeVO> getHengnaoApiCallCostTime(HengnaoApiCallLogQuery query) {
    // 只统计请求成功的耗时
    query.setHengnaoRspSuccessForStatistics(1);
    return this.getBaseMapper().findHengnaoApiCallCostTime(query);
  }

  /**
   * 获取恒脑API调用失败信息
   *
   * @param query 恒脑API调用记录查询对象
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.hengnao.entity.HengnaoApiCallCountVO>
   *
   * @author zhen.li
   * @date 2024/8/8 19:56
   */
  public ArrayList<HengnaoApiCallCountVO> getHengnaoApiCallFailureInfo(HengnaoApiCallLogQuery query) {
    // 只统计请求失败的异常信息
    query.setHengnaoRspSuccessForStatistics(0);
    return this.getBaseMapper().findHengnaoApiCallFailureInfo(query);
  }

  /**
   * 获取恒脑API调用失败率趋势
   *
   * @param query 恒脑API调用记录查询对象
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.hengnao.entity.HengnaoApiCallFailureRateTrendVO>
   *
   * @author zhen.li
   * @date 2024/8/9 15:24
   */
  public ArrayList<HengnaoApiCallFailureRateTrendVO> getHengnaoApiCallFailureRateTrend(HengnaoApiCallLogQuery query) {
    return this.getBaseMapper().findHengnaoApiCallFailureRateTrend(query);
  }

  /**
   * 获取恒脑API调用耗时趋势
   *
   * @param query 恒脑API调用记录查询对象
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.hengnao.entity.HengnaoApiCallCostTimeVO>
   *
   * @author zhen.li
   * @date 2024/8/9 15:40
   */
  public ArrayList<HengnaoApiCallCostTimeVO> getHengnaoApiCallCostTimeTrend(HengnaoApiCallLogQuery query) {
    // 只统计请求成功的耗时
    query.setHengnaoRspSuccessForStatistics(1);
    return this.getBaseMapper().findHengnaoApiCallCostTimeTrend(query);
  }

  /**
   * 下载恒脑API调用请求和响应报文
   *
   * @param hengnaoApiCallLogId 恒脑API调用日志ID
   *
   * @return com.alibaba.fastjson.JSONObject
   *
   * @author zhen.li
   * @date 2024/8/13 20:09
   */
  public JSONObject downloadHengnaoApiCallReqAndRspJson(String hengnaoApiCallLogId) {
    if (CharSequenceUtil.isBlank(hengnaoApiCallLogId)) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.INTERFACE_INPUT_PARAMETER_EXCEPTION,
          "恒脑API调用日志ID不能为空");
    }
    HengnaoApiCallLog hengnaoApiCallLog = this.getBaseMapper().selectById(hengnaoApiCallLogId);
    if (hengnaoApiCallLog == null) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.INTERFACE_INPUT_PARAMETER_EXCEPTION,
          "恒脑API调用日志不存在");
    }
    String exportResultPath;
    try {
      exportResultPath =
          appConfig.getJsonExportDir() + "恒脑接口调用记录" + DateUtil.format(new Date(), "_yyyyMMdd_HHmm_ss_SSS")
          + ".json";
      FileUtil.mkParentDirs(exportResultPath);
      JSONObject exportJson = new JSONObject();
      exportJson.put("req_body", JSONObject.parseObject(hengnaoApiCallLog.getReqBody()));
      exportJson.put("rsp_body", JSONObject.parseObject(hengnaoApiCallLog.getRspBody()));
      FileUtil.writeString(exportJson.toJSONString(), exportResultPath, CharsetUtil.CHARSET_UTF_8);
      JSONObject resultJson = new JSONObject();
      resultJson.put("downloadFilePath", exportResultPath);
      return resultJson;
    } catch (Exception e) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.OPERATION_NOT_EXECUTABLE,
          "导出恒脑API调用请求和响应JSON文件失败");
    }
  }

}
