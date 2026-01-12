package com.dbappsecurity.aas.module.terminate.query.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.text.StrPool;
import com.dbappsecurity.aas.common.context.RequestContext;
import com.dbappsecurity.aas.module.terminate.query.entity.TerminateQueryBO;
import com.dbappsecurity.aas.module.terminate.query.entity.TerminateQueryVO;
import com.dbappsecurity.aas.module.terminate.query.mapper.TerminateQueryMapper;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * 查询性能提升 终止查询服务
 *
 * @author zhen.li
 * @ClassName TerminateQueryService.java
 * @createTime 2023/8/9 16:04:00
 */
@Service
public class TerminateQueryService {

  private static final Logger log = LoggerFactory.getLogger(TerminateQueryService.class);

  private final TerminateQueryMapper terminateQueryMapper;

  public TerminateQueryService(TerminateQueryMapper terminateQueryMapper) {
    this.terminateQueryMapper = terminateQueryMapper;
  }

  /**
   * 根据请求ID终止SQL查询，支持多个‘,’拼接（目前前端是传单个请求ID）
   * <br>1、执行CK命令，kill query where Settings ['aas_request_id'] in ('\'1111\''); <br/>
   * <br>2、执行PG命令，按SQL语句 like '%aas-service:requestId:2222%' 先查询进程ID，再通过关闭进程来杀掉对应的查询<br/>
   * <br>3、根据传入的请求ID，从RequestContext中获取对应的列表，将对应的线程直接interrupt（中断）掉<br/>
   *
   * @param terminateQueryBO 终止查询业务类
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList < TerminateQueryVO>>
   *
   * @author zhen.li
   * @date 2023/8/9 16:07
   */
  public ArrayList<TerminateQueryVO> terminateQuery(TerminateQueryBO terminateQueryBO) {
    ArrayList<TerminateQueryVO> terminateQueryList = new ArrayList<>();
    // 获取请求ID
    String boRequestId = terminateQueryBO.getRequestId();
    // 将请求ID根据‘,’转成数组
    List<String> requestIdList = CollUtil.toList(boRequestId.split(StrPool.COMMA));

    for (String requestId : requestIdList) {
      // 判断请求ID是否为UUID格式，如果非UUID格式，说明请求ID非正常请求，直接停止业务处理
      if (!requestId.matches("^(\\w{8}(-\\w{4}){3}-\\w{12}?)$")) {
        continue;
      }
      TerminateQueryVO terminateQueryVO = new TerminateQueryVO();
      terminateQueryVO.setRequestId(requestId).setResultMsg(requestId + "-终止查询成功");
      log.info("terminateQuery-终止查询的请求ID为：{}", requestId);
      try {
        // 1、执行CK命令，kill query where Settings ['aas_request_id'] in ('\'1111\'');
        try {
          String ckSql = "kill query where Settings ['aas_request_id'] in ('\\'" + requestId + "\\'');";
          log.info("terminateQuery-执行CK的SQL脚本: {}，杀掉正在执行的CK SQL语句", ckSql);
          terminateQueryMapper.killCkQuery(requestId);
        } catch (Exception e) {
          log.error("terminateQuery-根据传入的请求ID：{}，杀掉正在执行的CK SQL语句失败", requestId, e);
          terminateQueryVO.setResultMsg(requestId + "-杀掉正在执行的CK SQL语句失败");
        }

        // 2、执行PG命令，按SQL语句 like '%aas-service:requestId:2222%' 来杀掉对应的查询
        // 先根据请求ID查询正在执行的SQL
        // select pid, datname AS db, state, query from pg_stat_activity where state <> 'idle' and query like '%aas-service:requestId:2222%';
        try {
          String queryPgPidSql =
              "select pid, datname AS db, state, query from pg_stat_activity where state <> 'idle' and query like '%aas-service:requestId:"
                  + requestId + "%' and query not like '%pg_stat_activity%';";
          log.info("terminateQuery-执行PG的SQL脚本：{}, 查询正在执行PG SQL的进程", queryPgPidSql);
          List<Map<String, Object>> queryForList = terminateQueryMapper.findPgPidQuery(requestId);
          if (CollUtil.isNotEmpty(queryForList)) {
            for (Map<String, Object> map : queryForList) {
              // 从返回结果中得到SQL进程ID
              Integer pid = MapUtil.getInt(map, "pid");
              // 执行PG SQL脚本杀死正在执行的select查询的进程，SELECT pg_cancel_backend(PID); 对update、delete及DML不生效
              String pgSql = "SELECT pg_cancel_backend(" + pid + ");";
              log.info("terminateQuery-执行PG的SQL脚本: {}，杀死正在执行select查询的进程：{}", pgSql, pid);
              boolean cancelResult = terminateQueryMapper.cancelPgQuery(pid);
              log.info("取消PG 进程：{} 执行结果：{}", pid, cancelResult);
            }
          } else {
            log.info("terminateQuery-没有正在执行PG SQL的进程");
          }
        } catch (Exception e) {
          log.error("terminateQuery-根据传入的请求ID：{}，杀掉正在执行的PG SQL语句失败", requestId, e);
          terminateQueryVO.setResultMsg(requestId + "-杀掉正在执行的PG SQL语句失败");
        }

        // 3、根据传入的请求ID，从RequestContext中获取对应的列表，将对应的线程直接interrupt（中断）掉
        try {
          Optional<RequestContext> requestContext = RequestContext.getByRequestId(requestId);
          if (requestContext.isEmpty()) {
            log.warn("terminateQuery-从RequestContext中获取对应的列表为空，不支持终止该请求的查询操作");
            terminateQueryVO.setResultMsg(requestId + "-从RequestContext中获取对应的列表为空，不支持终止该请求的查询操作");
            continue;
          }
          // 从RequestContext获取线程信息
          Thread requestThread = requestContext.get().getRequestThread();
          // 将线程中断
          requestThread.interrupt();
          log.info("terminateQuery-将请求ID对应的线程中断");
        } catch (Exception e) {
          log.error("terminateQuery-根据传入的请求ID：{}，中断对应的线程失败", requestId);
          terminateQueryVO.setResultMsg(requestId + "-中断对应的线程失败");
        }
      } finally {
        terminateQueryList.add(terminateQueryVO);
      }
    }
    return terminateQueryList;
  }
}
