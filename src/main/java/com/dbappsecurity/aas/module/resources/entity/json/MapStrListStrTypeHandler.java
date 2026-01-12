package com.dbappsecurity.aas.module.resources.entity.json;

import cn.hutool.core.map.MapUtil;
import com.alibaba.fastjson.JSON;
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
 * JSON格式字符串反序列化为Map<String,List<String>>对象
 *
 * @author stream.shen
 * @ClassName MapStrListStrTypeHandler.java
 * @createTime 2024/11/7 21:36:00
 */
@Slf4j
@Component
public class MapStrListStrTypeHandler implements TypeHandler<Map<String, List<String>>> {

  @Override
  public void setParameter(PreparedStatement ps, int i, Map<String, List<String>> parameter, JdbcType jdbcType)
      throws SQLException {
    ps.setString(i, JSON.toJSONString(parameter));
  }

  @Override
  public Map<String, List<String>> getResult(ResultSet rs, String columnName) throws SQLException {
    return this.getResult(rs.getString(columnName));
  }

  @Override
  public Map<String, List<String>> getResult(ResultSet rs, int columnIndex) throws SQLException {
    return this.getResult(rs.getString(columnIndex));
  }

  @Override
  public Map<String, List<String>> getResult(CallableStatement cs, int columnIndex) throws SQLException {
    return this.getResult(cs.getString(columnIndex));
  }

  private Map<String,List<String>> getResult(String str){
    try {
      return JSON.parseObject(str, HashMap.class);
    }catch (Exception e){
      log.warn("JSON格式字符串{}反序列化为Map<String,List<String>>对象转换异常，返回空map",str,e);
      return MapUtil.empty();
    }
  }
}
