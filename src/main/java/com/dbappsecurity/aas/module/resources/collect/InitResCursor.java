package com.dbappsecurity.aas.module.resources.collect;

import cn.hutool.core.text.CharSequenceUtil;
import com.baomidou.mybatisplus.extension.conditions.query.QueryChainWrapper;
import com.dbappsecurity.aas.module.audit.log.entity.AuditLog;
import com.dbappsecurity.aas.module.audit.log.mapper.LogAuditMapper;
import com.dbappsecurity.aas.module.resources.ResStatisticsSystemConfig;
import com.dbappsecurity.aas.module.system.config.service.SystemConfigService;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * 初始化资源统计CK入库
 *
 * <br>
 * 该类用于解决系统升级时会将历史已经入库的审计数据再统计一边问题。
 *
 * @author stream.shen
 * @ClassName InitResCursor.java
 * @createTime 2024/11/26 10:29:00
 */
@Component
public class InitResCursor {

  private final SystemConfigService systemConfigService;

  private final LogAuditMapper logAuditMapper;

  public InitResCursor(SystemConfigService systemConfigService, LogAuditMapper logAuditMapper) {
    this.systemConfigService = systemConfigService;
    this.logAuditMapper = logAuditMapper;
  }

  @EventListener(ApplicationStartedEvent.class)
  public void init(){
    ResStatisticsSystemConfig config = this.systemConfigService.getConfigBean(ResStatisticsSystemConfig.class);
    AuditLog auditLog =  new QueryChainWrapper<>(this.logAuditMapper)
        .select("MIN("+ AuditLog.CREATE_TIME +") AS createTime")
        .gt(AuditLog.CREATE_TIME,"1970-01-01 08:00:00")
        .one();
    String dateTimeFormatterStr = "yyyy-MM-dd HH:mm:ss";

    LocalDateTime maxLocalDateTime = auditLog.getCreateTime();
    // 如果最早的创建时间不是1970-01-01 08:00:00，则减去1秒
    if(!"1970-01-01 08:00:00".equals(maxLocalDateTime.format(DateTimeFormatter.ofPattern(dateTimeFormatterStr)))){
      maxLocalDateTime = maxLocalDateTime.minus(1, ChronoUnit.SECONDS);
    }

    if(CharSequenceUtil.isBlank(config.getApiStatisticsCursor())){
      config.setApiStatisticsCursor(maxLocalDateTime.format(DateTimeFormatter.ofPattern(dateTimeFormatterStr)));
    }

    if(CharSequenceUtil.isBlank(config.getUrlStatisticsCursor())){
      config.setUrlStatisticsCursor(maxLocalDateTime.format(DateTimeFormatter.ofPattern(dateTimeFormatterStr)));
    }

    if(CharSequenceUtil.isBlank(config.getAppStatisticsCursor())){
      config.setAppStatisticsCursor(maxLocalDateTime.format(DateTimeFormatter.ofPattern(dateTimeFormatterStr)));
    }

    this.systemConfigService.updateByConfigBean(config);
  }

}