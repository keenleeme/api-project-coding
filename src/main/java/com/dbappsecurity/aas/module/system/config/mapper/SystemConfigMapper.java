package com.dbappsecurity.aas.module.system.config.mapper;

import com.dbappsecurity.aas.module.system.config.entity.SystemConfig;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 *
 * 系统配置 Mapper 接口
 *
 *
 * @author spike.wang

 * @createTime 2022/06/07 13:57:00
 */
@Mapper
public interface SystemConfigMapper extends BaseMapper<SystemConfig> {

  /**
   * 还原配置组
   *
   * @param configGroup	配置组
   * @return void
   * @throws
   * @author ning.liu
   * @date 2022/7/13 12:17
  */
  @Select("update t_system_config set system_config_value = system_config_default_value where system_config_group = #{configGroup}")
  void restoreConfig(@Param("configGroup") String configGroup);

  /**
   * 重置配置项
   * 
   * @param configGroup	配置组
 * @param configKey	配置项
   * @return void
   * @throws 
   * @author ning.liu
   * @date 2022/7/13 12:17 
  */
  @Select("update t_system_config set system_config_value = system_config_default_value where system_config_group = #{configGroup} and system_config_key = #{configKey} ")
  void restoreConfig(@Param("configGroup") String configGroup,@Param("configKey") String configKey);

  /**
   * 应用定义每次修改成功后，appDefinitionSteps的值增1
   *
   * @return int 修改结果
   * @throws
   * @author dylan.zhang1
   * @date 2025/7/11 14:41
  */
  @Update({
          "UPDATE public.t_system_config SET",
          "system_config_value = (CAST(system_config_value AS INTEGER) + 1)::TEXT",
          "WHERE system_config_group = 'appDefinition'",
          "AND system_config_key = 'appDefinitionSteps'"
  })
  int incrementAppDefinitionSteps();


}
