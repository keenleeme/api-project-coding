package com.dbappsecurity.aas.module.audit.log.entity.json;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.map.MapUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.TypeHandler;
import org.springframework.stereotype.Component;

/**
 * 将数据查询到的dataTagHitDetail集合聚合为一个map返回，求所有map的key的交集，将对应key的value进行去重合并
 *
 * @author stream.shen
 * @ClassName IntersectionDataTagHitDetailsTypeHandler.java
 * @createTime 2023/3/22 11:56:00
 */
@Slf4j
@Component
public class IntersectionDataTagHitDetailsTypeHandler implements TypeHandler<Map<String, List<String>>> {

  @Override
  public void setParameter(PreparedStatement preparedStatement, int i, Map<String, List<String>> stringListMap,
      JdbcType jdbcType) throws SQLException {
    preparedStatement.setString(i, JSON.toJSONString(stringListMap));
  }

  @Override
  public Map<String, List<String>> getResult(ResultSet resultSet, String s) throws SQLException {
    return this.getResult(resultSet.getString(s));
  }

  @Override
  public Map<String, List<String>> getResult(ResultSet resultSet, int i) throws SQLException {
    return this.getResult(resultSet.getString(i));
  }

  @Override
  public Map<String, List<String>> getResult(CallableStatement callableStatement, int i) throws SQLException {
    return getResult(callableStatement.getString(i));
  }

  private Map<String, List<String>> getResult(String str) {
    try {
      Map<String,List<String>> result =  JSON.parseObject(
          str,
          new TypeReference<Map<String, List<String>>>() {}
      );
      return result;
    } catch (Exception e) {
      log.warn("intersectionDataTagHitDetails数据库中查询到的数据为：{}，转换异常，返回空map", str, e);
      return MapUtil.empty();
    }
  }


  public static Map<String, List<String>> intersectionDataTagHitDetails(
      List<Map<String, List<String>>> intersectionDataTagHitDetails) {
    int size = CollectionUtil.size(intersectionDataTagHitDetails);
    if (size < 1) {
      return MapUtil.empty();
    }else if(size<2){
      return intersectionDataTagHitDetails.get(0);
    } else {
      //进行数据聚合
      List<List<String>> keyList = intersectionDataTagHitDetails.stream().map(Map::keySet)
          .map(CollectionUtil::newArrayList).collect(Collectors.toList());
      Collection<String> intersection = CollectionUtil.intersection(keyList.get(0), keyList.get(1));
      if (CollectionUtil.isEmpty(intersection)) {
        return MapUtil.empty();
      }
      for (List<String> coll : CollectionUtil.sub(keyList, 2, keyList.size())) {
        intersection = CollectionUtil.intersection(intersection, coll);
        if (CollectionUtil.isEmpty(intersection)) {
          return MapUtil.empty();
        }
      }
      Map<String, List<String>> result = new HashMap<>();
      for (Map<String, List<String>> hitDetail : intersectionDataTagHitDetails) {
        for (String s : intersection) {
          result.put(s, CollectionUtil.newArrayList(CollectionUtil.unionDistinct(result.get(s), hitDetail.get(s))));
        }
      }
      return result;
    }
  }

}
