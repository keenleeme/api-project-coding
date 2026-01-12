package com.dbappsecurity.aas.module.res.app.service;

import cn.hutool.core.map.MapUtil;
import com.alibaba.fastjson.JSON;
import com.dbappsecurity.aas.module.res.app.entity.AppMergeTaskConfig;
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
 * 应用合并任务配置转换类
 *
 * @author stream.shen
 * @ClassName AppMergeConfigTypeHandler.java
 * @createTime 2025/12/5 11:18:00
 */
@Slf4j
@Component
public class AppMergeConfigTypeHandler implements TypeHandler<AppMergeTaskConfig> {

  @Override
  public void setParameter(PreparedStatement ps, int i, AppMergeTaskConfig parameter, JdbcType jdbcType)
      throws SQLException {
    ps.setString(i, JSON.toJSONString(parameter));
  }

  @Override
  public AppMergeTaskConfig getResult(ResultSet rs, String columnName) throws SQLException {
    return this.getResult(rs.getString(columnName));
  }

  @Override
  public AppMergeTaskConfig getResult(ResultSet rs, int columnIndex) throws SQLException {
    return this.getResult(rs.getString(columnIndex));
  }

  @Override
  public AppMergeTaskConfig getResult(CallableStatement cs, int columnIndex) throws SQLException {
    return getResult(cs.getString(columnIndex));
  }
  private AppMergeTaskConfig getResult(String str) {
    try {
      return JSON.parseObject(str, AppMergeTaskConfig.class);
    } catch (Exception e) {
      log.warn("appMergeTaskConfig数据库存储格式为：{}，转换异常，返回null对象", str, e);
      return null;
    }
  }

}
