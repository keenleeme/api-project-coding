package com.dbappsecurity.aas.module.datatag.mapper;

import com.dbappsecurity.aas.module.datatag.entity.DataTagClassificationTemplate;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 *
 * 数据标签分类分级模板 Mapper 接口
 *
 *
 * @author zhen.li

 * @createTime 2022/12/22 15:17:00
 */
@Mapper
public interface DataTagClassificationTemplateMapper extends BaseMapper<DataTagClassificationTemplate> {

  void updateClassificationTemplateStatus(@Param("dataTagClassificationTemplateId") String dataTagClassificationTemplateId);

}
