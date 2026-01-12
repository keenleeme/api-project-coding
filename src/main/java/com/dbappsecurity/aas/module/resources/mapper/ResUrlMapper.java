package com.dbappsecurity.aas.module.resources.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dbappsecurity.aas.module.resources.entity.ResUrl;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dbappsecurity.aas.module.resources.entity.ResUrlContentTypeSelectVO;
import com.dbappsecurity.aas.module.resources.entity.ResUrlDestDomainSelectVO;
import com.dbappsecurity.aas.module.resources.entity.ResUrlQuery;
import com.dbappsecurity.aas.module.resources.entity.ResUrlSrcDomainSelectVO;
import com.dbappsecurity.aas.module.resources.entity.ResUrlVO;
import com.dbappsecurity.aas.module.system.filterRule.entity.FilterBodyInfoBO;
import com.dbappsecurity.aas.module.system.filterRule.entity.ResourceFilterQuery;
import java.util.ArrayList;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.session.ResultHandler;

/**
 * URL资源 Mapper 接口
 *
 * @author spike.wang
 * @createTime 2024/01/15 17:16:00
 */
@Mapper
public interface ResUrlMapper extends BaseMapper<ResUrl> {

  /**
   * 查询URL资源分页数据
   *
   * @param page 分页数据
   * @param query	URL资源查询条件
   * @return com.baomidou.mybatisplus.extension.plugins.pagination.Page<com.dbappsecurity.aas.module.resources.entity.ResUrlVO>
   * @author zhen.li
   * @date 2024/1/19 11:37
  */
  Page<ResUrlVO> findResUrlPage(@Param("page") Page<ResUrlVO> page, @Param("query") ResUrlQuery query);

  /**
   * 查询URL资源返回类型选择器
   *
   * @param query	URL资源查询条件
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.ResUrlContentTypeSelectVO>
   * @author zhen.li
   * @date 2024/1/19 16:04
  */
  ArrayList<ResUrlContentTypeSelectVO> findResUrlContentTypeSelect(@Param("query") ResUrlQuery query);

  /**
   * 查询URL资源部署域选择器
   *
   * @param query	URL资源查询条件
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.ResUrlDestDomainSelectVO>
   * @author zhen.li
   * @date 2024/1/19 16:05
  */
  ArrayList<ResUrlDestDomainSelectVO> findResUrlDestDomainSelect(@Param("query") ResUrlQuery query);

  /**
   * 查询URL资源访问域选择器
   *
   * @param query	URL资源查询条件
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.resources.entity.ResUrlSrcDomainSelectVO>
   * @author zhen.li
   * @date 2024/1/19 16:05
  */
  ArrayList<ResUrlSrcDomainSelectVO> findResUrlSrcDomainSelect(@Param("query") ResUrlQuery query);

  /**
   * 流式查询URL列表，查出按更新时间最近的几条
   *
   * @param count         要查询最近的几条
   * @param resultHandler 流式结果处理器
   *
   * @author spike.wang
   * @date 2024/3/13 13:39
   */
  void listUrlStreamingByCount(@Param("count") int count, ResultHandler<ResUrl> resultHandler);

  List<FilterBodyInfoBO> findResUrlFilterBodyInfo(@Param("query") ResourceFilterQuery query);

  long findResUrlFilterBodyInfoCount();

  /**
   * 根据URL路径、HTTP方法、应用ID，获取已存在的URL ID。如果找不到则为null
   *
   * @param urlPath        URL路径
   * @param httpMethod HTTP方法
   * @param appId      应用ID
   *
   * @return java.lang.Long URL ID，如果找不到则为null
   *
   * @author spike.wang
   * @date 2024/5/21 17:54
   */
  Long getIdByUrlInfo(@Param("urlPath") String urlPath, @Param("httpMethod") String httpMethod, @Param("appId") String appId);

  /**
   * 插入URL资源(忽略冲突)
   *
   * @param resUrl URL资源
   * @return int
   *
   * @author zhen.li
   * @date 2025/12/25 9:35
  */
  int insertIgnoreOnConflict(@Param("resUrl") ResUrl resUrl);

  /**
   * 获取ai解读业务数据标签下拉框集合
   *
   * @return java.util.ArrayList<java.lang.String>
   *
   * @author zhen.li
   * @date 2024/5/13 10:40
   */
  ArrayList<String> aiInInterpretationBusinessDataSelect(@Param("query") ResUrlQuery query);

  /**
   * 获取ai解读业务类型下拉框集合
   *
   * @return java.util.ArrayList<java.lang.String>
   *
   * @author zhen.li
   * @date 2024/5/13 10:40
   */
  ArrayList<String> aiInterpretationBusinessTypeSelect(@Param("query") ResUrlQuery query);

}
