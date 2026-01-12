package com.dbappsecurity.aas.module.risk.fragility.mapper;

import com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityHandleLog;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityHandleLogVO;

import java.util.ArrayList;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 脆弱性风险处理记录表 Mapper 接口
 *
 * @author zhen.li
 * @createTime 2022/12/08 14:07:00
 */
@Mapper
public interface RiskFragilityHandleLogMapper extends BaseMapper<RiskFragilityHandleLog> {

  /**
   * 获取脆弱性风险处理记录
   *
   * @param riskFragilityId 脆弱性风险ID
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.risk.fragility.entity.RiskFragilityHandleLogVO>
   * @author zhen.li
   * @date 2022/12/16 9:42
   */
  ArrayList<RiskFragilityHandleLogVO> findRiskFragilityHandleLogList(@Param("riskFragilityId") String riskFragilityId);

  /**
   * 构建所有合并后脆弱性风险对应的处置记录
   *
   * @param riskFragilityIds	API主键集合
   * @return void
   * @throws
   * @author stream.shen
   * @date 2023/8/26 14:55
  */
  List<RiskFragilityHandleLog> buildMergedRiskFragilitiesHandleLogs(@Param("riskFragilityIds") List<String> riskFragilityIds);
}
