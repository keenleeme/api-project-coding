package com.dbappsecurity.aas.module.audit.log.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dbappsecurity.aas.module.audit.log.entity.AuditAggLog;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditQuery;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 审计日志数据聚合 Mapper 接口
 *
 * @author zhen.li
 * @ClassName LogAuditAggMapper.java
 * @createTime 2023/10/10 11:34:00
 */
@Mapper
@DS("clickhouse")
public interface LogAuditAggMapper extends BaseMapper<AuditAggLog> {

  int saveAuditAggLogs(@Param("auditAggLog") AuditAggLog auditAggLog);

  int deleteBatchAuditAggLogs(@Param("apiIdList") List<String> apiIdList);

  int updateBatchAuditAggLogsByApi(@Param("targetApiId") String targetApiId, @Param("apiPath") String apiPath,
      @Param("apiIdList") List<String> apiIdList);

  int updateBatchAuditAggLogsByApp(@Param("targetAppId") String targetAppId,
      @Param("appIdList") List<String> appIdList);

  int saveAuditAggLogByConditions(@Param("query") LogAuditQuery query, @Param("apiId") String apiId,
      @Param("appId") String appId, @Param("apiPath") String apiPath);

}
