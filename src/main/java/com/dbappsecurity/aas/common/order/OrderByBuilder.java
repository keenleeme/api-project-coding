package com.dbappsecurity.aas.common.order;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ReflectUtil;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.lang.reflect.Field;
import java.util.Arrays;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.AnnotationUtils;

/**
 * 从接口条件中拼接OrderBy语句
 *
 * @author spike.wang
 * @ClassName OrderByBuilder.java
 * @createTime 2022/7/25 14:54:00
 */
@Slf4j
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class OrderByBuilder {


  /**
   * 根据排序条件名获取排序SQL（列名或SQL语句等）
   *
   * @param modelClass  此表对应的实体模型类
   * @param orderByName 排序条件名
   *
   * @return java.lang.String 对应的SQL列名或SQL语句
   *
   * @author spike.wang
   * @date 2022/7/25 16:37
   */
  public static <T> String getOrderColumn(Class<T> modelClass, String orderByName) {
    Field[] fields = ReflectUtil.getFields(modelClass);

    return Arrays.stream(fields)
        .filter(field -> fieldOrderNameMatches(field, orderByName))
        .map(OrderByBuilder::getFieldOrderSql)
        .filter(CharSequenceUtil::isNotEmpty)
        .findAny()
        .orElseThrow(
            () -> ServiceExceptionUtil.buildException(ExceptionEnum.ORDER_BY_NOT_EXISTS, (Object) orderByName));
  }

  /**
   * 判断类中的字段名和条件是否匹配
   *
   * @param field       类中的字段
   * @param orderByName 外界传入的排序条件
   *
   * @return boolean true - 此字段匹配，false - 此字段不匹配
   *
   * @author spike.wang
   * @date 2022/7/25 16:38
   */
  private static boolean fieldOrderNameMatches(Field field, String orderByName) {
    OrderByField orderByField = AnnotationUtils.findAnnotation(field, OrderByField.class);
    if (orderByField == null) {
      return false;
    }

    //此字段对外暴露的排序字段名
    String fieldOrderByName = orderByField.name();
    if (CharSequenceUtil.isEmpty(fieldOrderByName)) {
      fieldOrderByName = getFieldJsonName(field);
    }

    return CharSequenceUtil.equals(orderByName, fieldOrderByName);
  }

  /**
   * 获取类中的字段对应的json字段名，前端会根据json字段名来进行排序
   *
   * @param field 类中的字段
   *
   * @return java.lang.String 此字段对应的json字段名
   *
   * @author spike.wang
   * @date 2022/7/25 16:39
   */
  private static String getFieldJsonName(Field field) {
    String jsonPropertyName = null;
    JsonProperty jsonProperty = AnnotationUtils.findAnnotation(field, JsonProperty.class);
    if (jsonProperty != null) {
      //先做最简单的，从@JsonProperty注解中获取json字段名，将来有需要了再把Jackson的生成json字段名的那一套逻辑完整搬过来
      jsonPropertyName = jsonProperty.value();
    }

    if (CharSequenceUtil.isEmpty(jsonPropertyName)) {
      //没法从注解中获取到json字段名，直接把Field名称当做json属性名
      jsonPropertyName = field.getName();
    }

    return jsonPropertyName;
  }

  /**
   * 获取某个字段对应的排序SQL（列名或SQL语句等）
   *
   * @param field 待处理的字段
   *
   * @return java.lang.String 此字段对应的排序SQL
   *
   * @author spike.wang
   * @date 2022/7/25 16:41
   */
  private static String getFieldOrderSql(Field field) {
    String orderSql = null;

    OrderByField orderByField = AnnotationUtils.findAnnotation(field, OrderByField.class);
    if (orderByField != null) {
      //自定义的排序语句优先
      orderSql = orderByField.orderSql();
    }

    if (CharSequenceUtil.isEmpty(orderSql)) {
      //一个字段对应的列名，要么在TableField中，要么在TableId中
      TableField tableField = AnnotationUtils.findAnnotation(field, TableField.class);
      if (tableField != null) {
        orderSql = tableField.value();
      } else {
        TableId tableId = AnnotationUtils.findAnnotation(field, TableId.class);
        if (tableId != null) {
          orderSql = tableId.value();
        }
      }
    }

    return orderSql;
  }

}
