package com.dbappsecurity.aas.module.resources.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dbappsecurity.aas.module.resources.entity.ResAppFileRelate;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 *
 * 应用和文件的关联关系 Mapper 接口
 *
 *
 * @author stream.shen

 * @createTime 2022/06/29 21:04:00
 */
@Mapper
public interface ResAppFileRelateMapper extends BaseMapper<ResAppFileRelate> {

   void insertOrUpdate(@Param("appFileRelates") List<ResAppFileRelate> appFileRelates);

}
