package com.dbappsecurity.aas.module.risk.behavior.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityRepairedNumRecord;
import com.dbappsecurity.aas.module.risk.fragility.mapper.RiskFragilityRepairedNumRecordMapper;
import org.springframework.stereotype.Service;

/**
 * 脆弱性风险已修复数量记录表 业务层
 *
 * @author stream.shen
 * @ClassName RiskFragilityRepairedNumRecordService.java
 * @createTime 2024/8/26 14:51:00
 */
@Service
public class RiskFragilityRepairedNumRecordService extends
    ServiceImpl<RiskFragilityRepairedNumRecordMapper, RiskFragilityRepairedNumRecord> {

}
