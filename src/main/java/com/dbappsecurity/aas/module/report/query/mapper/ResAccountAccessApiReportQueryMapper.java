package com.dbappsecurity.aas.module.report.query.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dbappsecurity.aas.module.report.query.entity.ResAccountAccessApiQuery;
import com.dbappsecurity.aas.module.report.query.entity.ResAccountAccessApiVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 账号访问API次数分析报表Mapper
 *
 * @author zhen.li
 * @ClassName ResAccountAccessApiReportQueryMapper.java
 * @createTime 2023/9/21 10:33:00
 */
@DS("clickhouse")
@Mapper
public interface ResAccountAccessApiReportQueryMapper {

  Page<ResAccountAccessApiVO> findResAccountAccessApiNum(@Param("page") Page page, @Param("query")
      ResAccountAccessApiQuery query);

}
