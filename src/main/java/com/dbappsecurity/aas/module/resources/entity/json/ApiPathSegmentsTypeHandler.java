package com.dbappsecurity.aas.module.resources.entity.json;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.map.MapUtil;
import com.alibaba.fastjson.JSON;
import com.dbappsecurity.aas.module.resources.entity.ApiParamConfig;
import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.TypeHandler;
import org.springframework.stereotype.Component;

/**
 * API接口路径分段信息转换器
 *
 * @author stream.shen
 * @ClassName Json2MapStrStrTypeHandler.java
 * @createTime 2022/8/20 9:10:00
 */
@Slf4j
@Component
public class ApiPathSegmentsTypeHandler implements TypeHandler<Map<String, String>> {

  @Override
  public void setParameter(PreparedStatement ps, int i, Map<String, String> parameter, JdbcType jdbcType)
      throws SQLException {
    ps.setString(i, JSON.toJSONString(parameter));
  }

  @Override
  public Map<String, String> getResult(ResultSet rs, String columnName) throws SQLException {
    return this.getResult(rs.getString(columnName));
  }

  @Override
  public Map<String, String> getResult(ResultSet rs, int columnIndex) throws SQLException {
    return this.getResult(rs.getString(columnIndex));
  }

  @Override
  public Map<String, String> getResult(CallableStatement cs, int columnIndex) throws SQLException {
    return getResult(cs.getString(columnIndex));
  }

  private Map<String, String> getResult(String str) {
    try {
      return JSON.parseObject(str, HashMap.class);
    } catch (Exception e) {
      log.warn("apiPathSegments数据库存储格式为：{}，转换异常，返回空map", str, e);
      return MapUtil.empty();
    }
  }

  /**
   * 将t_res_api表中的api_path_segments和api_param_config字段结合进行化简
   *
   * @param apiPathSegments API路径分片信息
   * @param apiParamConfig  API参数配置
   *
   * @return java.util.Map<java.lang.String, java.lang.String>
   *
   * @author stream.shen
   * @date 2022/8/20 17:34
   */
  public Map<String, String> dealApiPathSegmentsWithApiParamConfigReturnMap(Map<String, String> apiPathSegments,
      List<ApiParamConfig> apiParamConfig) {
    Map<String, String> map = MapUtil.map(apiPathSegments, (k, v) -> v);
    CollectionUtil.forEach(apiParamConfig, (value, index) -> map.remove(String.valueOf(value.getApiParamIndex())));
    return map;
  }

  /**
   * 将t_res_api表中的api_path_segments和api_param_config字段结合进行化简
   *
   * @param apiPathSegments API路径分片信息
   * @param apiParamConfig  API参数配置
   *
   * @return java.lang.String
   *
   * @author stream.shen
   * @date 2022/8/20 15:22
   */
  public String dealApiPathSegmentsWithApiParamConfigReturnJsonStr(Map<String, String> apiPathSegments,
      List<ApiParamConfig> apiParamConfig) {
    return JSON.toJSONString(dealApiPathSegmentsWithApiParamConfigReturnMap(apiPathSegments, apiParamConfig));
  }
}
