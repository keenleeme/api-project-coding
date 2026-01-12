package com.dbappsecurity.aas.interceptor.db;

import cn.hutool.core.lang.Validator;
import cn.hutool.core.text.CharSequenceUtil;
import com.baomidou.mybatisplus.core.toolkit.PluginUtils;
import com.baomidou.mybatisplus.extension.plugins.inner.InnerInterceptor;
import com.clickhouse.jdbc.ConnectionImpl;
import com.dbappsecurity.aas.common.context.RequestContext;
import java.sql.Connection;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.executor.statement.StatementHandler;
import org.apache.ibatis.mapping.BoundSql;

/**
 * SQL注释拦截器，自动给Mybatis Plus执行的SQL加入注释
 *
 * @author spike.wang
 * @ClassName SQLCommentInterceptor.java
 * @createTime 2023/2/21 9:34:00
 */
@Slf4j
public class SQLCommentInterceptor implements InnerInterceptor {


  @Override
  public void beforePrepare(StatementHandler sh, Connection connection, Integer transactionTimeout) {
    Optional<String> requestIdOptional = RequestContext.get()
        .map(RequestContext::getRequestId);
    if (requestIdOptional.isEmpty()) {
      return;
    }

    String requestId = requestIdOptional.get();

    if (!Validator.isUUID(requestId)) {
      log.warn("requestId 非UUID格式，已不再用于处理SQL");
      return;
    }

    BoundSql boundSql = sh.getBoundSql();
    String sql = boundSql.getSql();
    //把requestID拼接到SQL注释中，用于后续排查
    StringBuilder newSqlBuilder = new StringBuilder("/** aas-service:requestId:")
        .append(requestId)
        .append(" */  ")
        .append(sql);

    try {
      if (connection.isWrapperFor(ConnectionImpl.class)) {
        //如果当前是CK查询，则把requestId也拼接进语句查询settings中，便于后期批量kill
        //排除对saveAuditAggLogs方法进行拼接，这在某些情况下会导致出现偶发异常：ParsingException：Cannot parse input：......不能正常解析拼接后的sql
        if(!CharSequenceUtil.containsAll(sql,"INSERT INTO")){
          if (sql.trim().endsWith(";")) {
            //SQL结尾如果为分号，则不能拼接Setting，否则会语法错误
            log.warn("ClickHouse查询语句结尾为分号，跳过Settings子句拼接。SQL为：{}", sql);
          } else {
            newSqlBuilder.append(" SETTINGS aas_request_id = '")
                .append(requestId)
                .append("' ");
          }
        }
      }
    } catch (Exception e) {
      log.warn("无法判断当前查询数据库的连接是否是ClickHouse连接，已跳过参数拼接", e);
    }

    String newSql = newSqlBuilder.toString();
    PluginUtils.mpBoundSql(boundSql).sql(newSql);
  }
}
