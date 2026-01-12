package com.dbappsecurity.aas.module.hengnao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dbappsecurity.aas.module.hengnao.entity.HengnaoApiCallCostTimeVO;
import com.dbappsecurity.aas.module.hengnao.entity.HengnaoApiCallCountVO;
import com.dbappsecurity.aas.module.hengnao.entity.HengnaoApiCallFailureRateTrendVO;
import com.dbappsecurity.aas.module.hengnao.entity.HengnaoApiCallLog;
import com.dbappsecurity.aas.module.hengnao.entity.HengnaoApiCallLogQuery;
import com.dbappsecurity.aas.module.hengnao.entity.HengnaoApiCallLogVO;
import java.util.ArrayList;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 恒脑接口调用记录表 Mapper 接口
 *
 * @author zhen.li
 * @createTime 2024/04/02 14:15:00
 */
@Mapper
public interface HengnaoApiCallLogMapper extends BaseMapper<HengnaoApiCallLog> {

  /**
   * 获取恒脑API调用记录列表
   *
   * @param page  分页查询条件
   * @param query 恒脑API调用记录查询对象
   *
   * @return com.baomidou.mybatisplus.extension.plugins.pagination.Page<com.dbappsecurity.aas.module.hengnao.entity.HengnaoApiCallLogVO>
   *
   * @author zhen.li
   * @date 2024/8/8 19:54
   */
  Page<HengnaoApiCallLogVO> findHengnaoApiCallLogList(@Param("page") Page<HengnaoApiCallLogVO> page,
      @Param("query") HengnaoApiCallLogQuery query);

  /**
   * 获取获取恒脑API调用次数统计
   *
   * @param query 恒脑API调用记录查询对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.hengnao.entity.HengnaoApiCallCountVO>
   *
   * @author zhen.li
   * @date 2024/8/8 19:54
   */
  ArrayList<HengnaoApiCallCountVO> findHengnaoApiCallCount(@Param("query") HengnaoApiCallLogQuery query);

  /**
   * 获取恒脑API调用记录的耗时情况
   *
   * @param query 恒脑API调用记录查询对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.hengnao.entity.HengnaoApiCallCostTimeVO>
   *
   * @author zhen.li
   * @date 2024/8/8 19:54
   */
  ArrayList<HengnaoApiCallCostTimeVO> findHengnaoApiCallCostTime(@Param("query") HengnaoApiCallLogQuery query);

  /**
   * 获取恒脑API调用失败信息
   *
   * @param query 恒脑API调用记录查询对象
   *
   * @return java.util.List<com.dbappsecurity.aas.module.hengnao.entity.HengnaoApiCallCountVO>
   *
   * @author zhen.li
   * @date 2024/8/8 19:53
   */
  ArrayList<HengnaoApiCallCountVO> findHengnaoApiCallFailureInfo(@Param("query") HengnaoApiCallLogQuery query);

  /**
   * 获取恒脑API调用失败率趋势
   *
   * @param query 恒脑API调用记录查询对象
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.hengnao.entity.HengnaoApiCallFailureRateTrendVO>
   *
   * @author zhen.li
   * @date 2024/8/9 15:21
   */
  ArrayList<HengnaoApiCallFailureRateTrendVO> findHengnaoApiCallFailureRateTrend(
      @Param("query") HengnaoApiCallLogQuery query);

  /**
   * 获取恒脑API调用耗时趋势
   *
   * @param query 恒脑API调用记录查询对象
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.hengnao.entity.HengnaoApiCallCostTimeVO>
   *
   * @author zhen.li
   * @date 2024/8/9 15:39
   */
  ArrayList<HengnaoApiCallCostTimeVO> findHengnaoApiCallCostTimeTrend(@Param("query") HengnaoApiCallLogQuery query);

}
