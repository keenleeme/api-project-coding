package com.dbappsecurity.aas.module.audit.log.entity.json;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.clickhouse.data.ClickHouseColumn;
import com.clickhouse.jdbc.types.Array;
import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.TypeHandler;
import org.springframework.stereotype.Component;

/**
 * String到List<String>类型转换器
 *
 * @author zhen.li
 * @ClassName StringToListTypeHandler.java
 * @createTime 2025/9/2 11:16:00
 */
@Slf4j
@Component
public class StringToListTypeHandler implements TypeHandler<List<String>> {

  @Override
  public void setParameter(PreparedStatement ps, int i, List<String> parameter, JdbcType jdbcType) throws SQLException {
    ClickHouseColumn clickHouseColumn = ClickHouseColumn.of("", "Array(String)");
    if (CollUtil.isEmpty(parameter)) {
      ps.setArray(i, new Array(clickHouseColumn, new Object[0]));
    } else {
      ps.setArray(i, new Array(clickHouseColumn, new Object[]{parameter}));
    }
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

  /**
   * 将字符串转换为List<String>
   * 支持JSON格式和空字符串处理
   *
   * @param str 数据库中的字符串值
   * @return List<String> 转换后的Map对象
   */
  private List<String> getResult(String str) {
    try {
      // 处理空值情况
      if (StrUtil.isBlank(str)) {
        return new ArrayList<>();
      }

      // 处理空JSON对象
      if ("[]".equals(str.trim())) {
        return new ArrayList<>();
      }

      // 解析JSON字符串为Map
      List<String> result = JSON.parseArray(str, String.class);
      return result != null ? result : new ArrayList<>();

    } catch (Exception e) {
      log.warn("StringToMapTypeHandler转换异常，原始数据：{}，错误信息：{}，返回空Map", str, e.getMessage(), e);
      return new ArrayList<>();
    }
  }

}
