package com.dbappsecurity.aas.module.risk.behavior.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorConfirmedNumRecord;
import com.dbappsecurity.aas.module.risk.behavior.mapper.RiskBehaviorConfirmedNumRecordMapper;
import org.springframework.stereotype.Service;

/**
 * 行为风险已修复数量记录表 业务层
 *
 * @author stream.shen
 * @ClassName RiskBehaviorConfirmedNumRecordService.java
 * @createTime 2024/8/26 16:08:00
 */
@Service
public class RiskBehaviorConfirmedNumRecordService extends
    ServiceImpl<RiskBehaviorConfirmedNumRecordMapper, RiskBehaviorConfirmedNumRecord> {
}
