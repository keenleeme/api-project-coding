package com.dbappsecurity.aas.module.system.tcpdump.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dbappsecurity.aas.module.system.tcpdump.entity.TcpdumpList;
import com.dbappsecurity.aas.module.system.tcpdump.entity.TcpdumpListQuery;
import com.dbappsecurity.aas.module.system.tcpdump.entity.TcpdumpListVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 * Mapper 接口
 * </p>
 *
 * @author jia.dong
 * @since 2019-09-18
 */
@Mapper
public interface TcpdumpListMapper extends BaseMapper<TcpdumpList> {

  Page<TcpdumpListVo> selectTcpdumpList(@Param("page") Page page, @Param("query") TcpdumpListQuery query);

}
