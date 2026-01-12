package com.dbappsecurity.aas.module.risk.behavior.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorHandleLog;
import com.dbappsecurity.aas.module.risk.behavior.entity.RiskBehaviorHandleLogVO;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 *
 * 行为风险处置记录表 Mapper 接口
 *
 *
 * @author stream.shen

 * @createTime 2022/12/22 13:11:00
 */
@Mapper
public interface RiskBehaviorHandleLogMapper extends BaseMapper<RiskBehaviorHandleLog> {

 List<RiskBehaviorHandleLogVO> findRiskFragilityHandleLogList(@Param("riskBehaviorId") Long riskBehaviorId);

}
