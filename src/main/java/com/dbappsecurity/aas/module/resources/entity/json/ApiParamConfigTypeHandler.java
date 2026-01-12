package com.dbappsecurity.aas.module.resources.entity.json;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.dbappsecurity.aas.module.resources.entity.ApiParamConfig;
import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.TypeHandler;

/**
 * API参数位置配置类型转换器
 *
 * @author stream.shen
 * @ClassName ApiParamConfigTypeHandler.java
 * @createTime 2022/8/20 12:00:00
 */
@Slf4j
public class ApiParamConfigTypeHandler implements TypeHandler<List<ApiParamConfig>> {

  @Override
  public void setParameter(PreparedStatement ps, int i, List<ApiParamConfig> parameter, JdbcType jdbcType)
      throws SQLException {
    ps.setString(i, JSON.toJSONString(parameter));
  }

  @Override
  public List<ApiParamConfig> getResult(ResultSet rs, String columnName) throws SQLException {
    return this.getResult(rs.getString(columnName));
  }

  @Override
  public List<ApiParamConfig> getResult(ResultSet rs, int columnIndex) throws SQLException {
    return this.getResult(rs.getString(columnIndex));
  }

  @Override
  public List<ApiParamConfig> getResult(CallableStatement cs, int columnIndex) throws SQLException {
    return this.getResult(cs.getString(columnIndex));
  }

  private List<ApiParamConfig> getResult(String str) {
    try {
      return JSONArray.parseArray(str, ApiParamConfig.class);
    } catch (Exception e) {
      log.warn("apiParamConfig数据库存储格式为：{}，转换异常，返回空集合", str, e);
      return CollectionUtil.empty(List.class);
    }
  }
}
