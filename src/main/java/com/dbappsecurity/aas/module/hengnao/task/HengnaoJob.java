package com.dbappsecurity.aas.module.hengnao.task;

import com.dbappsecurity.aas.module.hengnao.entity.HengnaoApiDescEnum;
import com.dbappsecurity.aas.module.hengnao.entity.HengnaoCallLogResult;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 调用恒脑API接口方法
 *
 * @author zhen.li
 * @ClassName CallHengnaoApi.java
 * @createTime 2024/4/1 14:54:00
 */
public interface HengnaoJob extends Runnable {

  /**
   * 恒脑API接口路径
   */
  String hengnaoApiPath();

  /**
   * 恒脑API接口描述
   */
  HengnaoApiDescEnum hengnaoApiDesc();

  /**
   * 准备请求参数
   */
  List<String> prepareRequest(LocalDateTime startTime, LocalDateTime endTime, Long maxResId);

  /**
   * 调用恒脑API接口
   *
   * @param request 请求参数
   *
   * @return 响应结果
   */
  HengnaoCallLogResult callHengnaoApi(String request);

  /**
   * 处理响应结果
   *
   * @param request      请求参数
   * @param response     恒脑API响应结果
   * @param apiCallLogId API调用记录ID
   */
  void processResponse(String request, String response, String apiCallLogId);

  /**
   * 保存API调用记录
   *
   * @param request      请求参数
   * @param response     响应结果
   * @param requestTime  请求开始时间
   * @param responseTime 响应结束时间
   */
  String saveApiCallLog(String request, String response, LocalDateTime requestTime, LocalDateTime responseTime);

}
