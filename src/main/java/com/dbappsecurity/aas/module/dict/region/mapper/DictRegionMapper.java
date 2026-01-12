package com.dbappsecurity.aas.module.dict.region.mapper;

import com.dbappsecurity.aas.module.dict.region.entity.DictRegion;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dbappsecurity.aas.module.dict.region.entity.DictSelectVO;
import java.util.ArrayList;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 地域名称字典表 Mapper 接口
 *
 * @author zhen.li
 * @createTime 2023/05/25 19:15:00
 */
@Mapper
public interface DictRegionMapper extends BaseMapper<DictRegion> {

  ArrayList<DictSelectVO> findDictRegionSelector(@Param("regionDictName") String regionDictName);

}
