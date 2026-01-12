package com.dbappsecurity.aas.module.resources.entity.json;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.TypeHandler;
import org.springframework.stereotype.Component;

/**
 * JSON格式字符串反序列化为List<String>对象
 *
 * @author stream.shen
 * @ClassName ListStrTypeHandler.java
 * @createTime 2024/11/7 21:33:00
 */
@Slf4j
@Component
public class ListStrTypeHandler implements TypeHandler<List<String>> {

  @Override
  public void setParameter(PreparedStatement ps, int i, List<String> parameter, JdbcType jdbcType) throws SQLException {
    ps.setString(i, JSON.toJSONString(parameter));
  }

  @Override
  public List<String> getResult(ResultSet rs, String columnName) throws SQLException {
    return this.getResult(rs.getString(columnName));
  }

  @Override
  public List<String> getResult(ResultSet rs, int columnIndex) throws SQLException {
    return this.getResult(rs.getString(columnIndex));
  }

  @Override
  public List<String> getResult(CallableStatement cs, int columnIndex) throws SQLException {
    return this.getResult(cs.getString(columnIndex));
  }

  private List<String> getResult(String str){
    try {
      return JSON.parseArray(str,String.class);
    }catch (Exception e){
      log.warn("JSON格式字符串{}反序列化为List<String>对象转换异常，返回空list",str,e);
      return CollectionUtil.empty(String.class);
    }
  }
}
