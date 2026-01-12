package com.dbappsecurity.aas.module.dict.region.service;

import com.dbappsecurity.aas.module.dict.region.entity.DictRegion;
import com.dbappsecurity.aas.module.dict.region.entity.DictSelectVO;
import com.dbappsecurity.aas.module.dict.region.mapper.DictRegionMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.util.ArrayList;
import org.springframework.stereotype.Service;

/**
 * 地域名称字典表 服务类
 *
 * @author zhen.li
 * @createTime 2023/05/25 19:15:00
 */
@Service
public class DictRegionService extends ServiceImpl<DictRegionMapper, DictRegion> {

  /**
   * 地域字段名称下拉选择器
   *
   * @param regionDictName 地域名称
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.dict.region.entity.DictSelectVO>
   *
   * @author zhen.li
   * @date 2023/5/25 19:27
   */
  public ArrayList<DictSelectVO> getDictRegionSelector(String regionDictName) {
    return this.baseMapper.findDictRegionSelector(regionDictName);
  }

}
