package com.dbappsecurity.aas.module.audit.log.entity.json;

import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.TypeHandler;
import org.springframework.stereotype.Component;

/**
 * String到Map<String,String>类型转换器
 * 用于ClickHouse数据库中将JSON字符串转换为Map对象
 *
 * @author zhen.li
 * @createTime 2025/9/2 11:16:00
 */
@Slf4j
@Component
public class StringToMapTypeHandler implements TypeHandler<Map<String, Object>> {

  @Override
  public void setParameter(PreparedStatement ps, int i, Map<String, Object> parameter, JdbcType jdbcType)
      throws SQLException {
    if (parameter == null || parameter.isEmpty()) {
      ps.setObject(i, new HashMap<>());
    } else {
      ps.setObject(i, parameter);
    }
  }

  @Override
  public Map<String, Object> getResult(ResultSet rs, String columnName) throws SQLException {
    return this.getResult(rs.getString(columnName));
  }

  @Override
  public Map<String, Object> getResult(ResultSet rs, int columnIndex) throws SQLException {
    return this.getResult(rs.getString(columnIndex));
  }

  @Override
  public Map<String, Object> getResult(CallableStatement cs, int columnIndex) throws SQLException {
    return this.getResult(cs.getString(columnIndex));
  }

  /**
   * 将字符串转换为Map<String,String>
   * 支持JSON格式和空字符串处理
   *
   * @param str 数据库中的字符串值
   * @return Map<String,String> 转换后的Map对象
   */
  private Map<String, Object> getResult(String str) {
    try {
      // 处理空值情况
      if (StrUtil.isBlank(str)) {
        return new HashMap<>();
      }
      
      // 处理空JSON对象
      if ("{}".equals(str.trim())) {
        return new HashMap<>();
      }
      
      // 解析JSON字符串为Map
      Map<String, Object> result = JSON.parseObject(str, Map.class);
      return result != null ? result : new HashMap<>();
      
    } catch (Exception e) {
      log.warn("StringToMapTypeHandler转换异常，原始数据：{}，错误信息：{}，返回空Map", str, e.getMessage(), e);
      return MapUtil.empty();
    }
  }
}