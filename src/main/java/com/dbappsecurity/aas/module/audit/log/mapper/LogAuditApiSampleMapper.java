package com.dbappsecurity.aas.module.audit.log.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditApiSample;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditApiSampleVO;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditQuery;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * API审计日志样例 Mapper 接口
 *
 * @author system
 * @createTime 2024/12/19 10:00:00
 */
@DS("clickhouse")
@Mapper
public interface LogAuditApiSampleMapper extends BaseMapper<LogAuditApiSample> {

    /**
     * 批量插入API审计日志样例
     *
     * @param logList 日志列表
     * @return 插入条数
     */
    int batchInsert(@Param("list") List<LogAuditApiSample> logList);

    /**
     * 批量异步插入API审计日志样例
     *
     * @param logList 日志列表
     * @return 插入条数
     */
    int batchAsyncInsert(@Param("list") List<LogAuditApiSample> logList);

    /**
     * 根据API ID查询是否存在记录
     *
     * @param apiId API ID
     * @return 记录数量
     */
    int countByApiId(@Param("apiId") Long apiId);

    /**
     * 根据API ID查询API审计日志样例
     *
     * @param apiId API ID
     * @return API审计日志样例
     */
    LogAuditApiSampleVO getAuditLogApiSample(@Param("apiId") String apiId);

    /**
     * 根据API ID查询最新的API审计日志样例
     *
     * @param query	审计日志查询条件
     * @return com.dbappsecurity.aas.module.audit.log.entity.LogAuditApiSample
     * @author zhen.li
     * @date 2025/9/3 16:50
    */
    LogAuditApiSample getLatestAuditLogByApiId(@Param("query") LogAuditQuery query);

}