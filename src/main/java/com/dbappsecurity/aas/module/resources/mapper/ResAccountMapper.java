package com.dbappsecurity.aas.module.resources.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dbappsecurity.aas.module.aidsc.IgnoreAccount;
import com.dbappsecurity.aas.module.resources.entity.RelateAppGroupVO;
import com.dbappsecurity.aas.module.resources.entity.ResAccount;
import com.dbappsecurity.aas.module.resources.entity.ResAccountQuery;
import com.dbappsecurity.aas.module.resources.entity.ResAccountVO;
import com.dbappsecurity.aas.module.resources.entity.chart.ReportChart;
import com.dbappsecurity.aas.module.risk.behavior.entity.config.RiskBehaviorBodyInfoConfig;
import com.dbappsecurity.aas.module.risk.behavior.entity.config.RiskBehaviorBodyInfoViewConfig;
import java.util.ArrayList;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.session.ResultHandler;

/**
 * 账号资源 Mapper 接口
 *
 * @author zhen.li
 * @createTime 2022/08/25 15:45:00
 */
@Mapper
public interface ResAccountMapper extends BaseMapper<ResAccount> {

  /**
   * 账号资源信息 分页查询
   *
   * @param page  分页对象
   * @param query 分页查询条件对象
   *
   * @return com.baomidou.mybatisplus.extension.plugins.pagination.Page<ResAccountVO>
   *
   * @author zhen.li
   * @date 2022/8/29 11:14
   */
  Page<ResAccountVO> findResAccountPages(@Param("page") Page<ResAccountVO> page, @Param("query") ResAccountQuery query);

  /**
   * 账号资源信息 导出查询
   *
   * @param page  分页对象
   * @param query 分页查询条件对象
   *
   * @return com.baomidou.mybatisplus.extension.plugins.pagination.Page<ResAccountVO>
   *
   * @author zhen.li
   * @date 2022/8/29 11:14
   */
  Page<ResAccountVO> exportResAccountPages(@Param("page") Page<ResAccountVO> page, @Param("query") ResAccountQuery query);

  /**
   * 账号资源信息 分页查询
   *
   * @param page  分页对象
   * @param query 分页查询条件对象
   *              
   * @return com.baomidou.mybatisplus.extension.plugins.pagination.Page<com.dbappsecurity.aas.module.resources.entity.ResAccountVO>
   * @throws
   * @author stream.shen
   * @date 2023/5/8 16:17
  */
  Page<ResAccountVO> findResAccountSimplePages(@Param("page") Page<ResAccountVO> page, @Param("query") ResAccountQuery query);

  int updateResAccount(ResAccount resAccount);

  /**
   * 将复活账号打上复活标签
   *
   * @param accountLifeCycleMarkPeriod 账号生命周期打标周期
   *
   * @author zhen.li
   * @date 2023/1/9 11:29
   */
  void markResAccountAsRelive(@Param("accountLifeCycleMarkPeriod") Integer accountLifeCycleMarkPeriod);

  /**
   * 将活跃应用打上活跃标签
   *
   * @param accountLifeCycleMarkPeriod 账号生命周期打标周期
   *
   * @author zhen.li
   * @date 2022/12/20 16:10
   */
  void markResAccountAsActive(@Param("accountLifeCycleMarkPeriod") Integer accountLifeCycleMarkPeriod);

  /**
   * 将疑似下线账号打上疑似下线标签
   *
   * @param accountLifeCycleMarkPeriod 账号生命周期打标周期
   *
   * @author zhen.li
   * @date 2022/11/22 17:19
   */
  void markResAccountAsOffline(@Param("accountLifeCycleMarkPeriod") Integer accountLifeCycleMarkPeriod);

  /**
   * 统计账号组织架构TOP10
   *
   * @param query 查询条件对象
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.chart.ReportChart>
   *
   * @author zhen.li
   * @date 2022/11/23 16:15
   */
  ArrayList<ReportChart> findResAccountDepartmentTop10(@Param("query") ResAccountQuery query);

  /**
   * 统计应用账号统计TOP10
   *
   * @param query 查询条件对象
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.chart.ReportChart>
   *
   * @author zhen.li
   * @date 2022/11/23 16:26
   */
  ArrayList<ReportChart> findResAccountAppTop10(@Param("query") ResAccountQuery query);

  /**
   * 获取详细账号主体信息
   *
   * @return com.dbappsecurity.aas.module.risk.behavior.entity.config.RiskBehaviorBodyInfoViewConfig
   *
   * @author stream.shen
   * @date 2023/1/31 17:02
   */
  RiskBehaviorBodyInfoViewConfig getRiskBehaviorBodyInfoViewConfig(@Param("config") RiskBehaviorBodyInfoConfig config);

  /**
   * 获取对应的账号资源信息
   *
   * @param ignoreAccountList
   * @return java.util.List<com.dbappsecurity.aas.module.aidsc.AidscIgnoreRuleBO.IgnoreAccount>
   * @throws
   * @author stream.shen
   * @date 2023/3/14 11:25
  */
  List<IgnoreAccount> getResAccountList(@Param("ignoreAccountList") List<IgnoreAccount> ignoreAccountList);

  /**
   * 流式查询账号资源的账号ID和应用ID信息，根据更新时间倒序查询最近的几条
   *
   * @param count         要查询多少条
   * @param resultHandler 流式处理结果集处理器
   *
   * @author spike.wang
   * @date 2024/3/15 14:07
   */
  void listAccountIdAppIdStreamingByCount(@Param("count") int count, ResultHandler<ResAccount> resultHandler);

  /**
   * 根据父级组织架构ID查询子级组织架构ID
   *
   * @param departmentParentId 父级组织架构ID
   * @return java.lang.String
   *
   * @author zhen.li
   * @date 2024/4/15 19:37
  */
  String findChildDepartmentIdByParentId(@Param("departmentParentId") String departmentParentId);

  /**
   * 获取账号资源关联应用分组筛选
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.RelateAppGroupVO>
   * @throws
   * @author stream.shen
   * @date 2024/8/22 18:17
   */
  ArrayList<RelateAppGroupVO> resAccountRelateAppGroup(@Param("query") ResAccountQuery resAccount);
}
