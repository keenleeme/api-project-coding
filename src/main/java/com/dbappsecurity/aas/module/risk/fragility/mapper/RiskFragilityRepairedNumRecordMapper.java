package com.dbappsecurity.aas.module.risk.fragility.mapper;

import com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityRepairedNumRecord;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.session.ResultHandler;

/**
 * 脆弱性风险已修复数量记录表 Mapper 接口
 *
 * @author zhen.li
 * @createTime 2023/03/29 16:36:00
 */
@Mapper
public interface RiskFragilityRepairedNumRecordMapper extends BaseMapper<RiskFragilityRepairedNumRecord> {

  List<RiskFragilityRepairedNumRecord> findRepairedRecordByStatisticsDate(@Param("statisticsDate") LocalDateTime localDateTime);

  /**
   * 流式查询脆弱性风险已修复数量记录表
   *
   * @param appIds
   * @param resultHandler
   * @return void
   * @throws
   * @author stream.shen
   * @date 2024/8/26 17:31
  */
  void listRiskFragilityRepairedNumRecordStreamingByAppIds(@Param("appIds")Collection<String> appIds, ResultHandler<RiskFragilityRepairedNumRecord> resultHandler);

}
