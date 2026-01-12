package com.dbappsecurity.aas.common.query;

import cn.hutool.core.annotation.AnnotationUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ReflectUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import java.beans.PropertyDescriptor;
import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.util.ReflectionUtils;

/**
 * QueryWrapper构建器
 *
 * @author spike.wang
 * @ClassName QueryWrapperBuilder.java
 * @createTime 2022/7/26 11:03:00
 */
@Slf4j
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class QueryWrapperBuilder {

  /**
   * 根据查询条件对象，构建QueryWrapper
   *
   * @param queryDTO 查询条件对象
   *
   * @return com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<T> 构建出的QueryWrapper
   *
   * @author spike.wang
   * @date 2022/7/26 17:11
   */
  public static <T> QueryWrapper<T> buildQueryWrapper(Object queryDTO) {
    QueryWrapper<T> queryWrapper = new QueryWrapper<>();
    if (queryDTO == null) {
      return queryWrapper;
    }

    ReflectionUtils.doWithFields(queryDTO.getClass(),
        field -> buildOperate(queryWrapper, field, queryDTO),
        field -> AnnotationUtils.findAnnotation(field, QueryInside.class) != null);

    return queryWrapper;
  }

  /**
   * 根据条件字段拼接查询操作
   *
   * @param queryWrapper 正在拼接的QueryWrapper
   * @param field        处理的查询条件字段
   * @param queryDTO     查询条件对象
   *
   * @author spike.wang
   * @date 2022/7/26 17:12
   */
  private static <T> void buildOperate(QueryWrapper<T> queryWrapper, Field field, Object queryDTO) {
    Class<?> queryDTOClass = queryDTO.getClass();
    String fieldName = field.getName();
    PropertyDescriptor propertyDescriptor = BeanUtils.getPropertyDescriptor(queryDTOClass, fieldName);
    if (propertyDescriptor == null) {
      return;
    }
    Method readMethod = propertyDescriptor.getReadMethod();
    Object queryValue = ReflectUtil.invoke(queryDTO, readMethod);
    if (queryValue == null) {
      return;
    }

    Annotation[] annotations = AnnotationUtil.getAnnotations(field, false);
    for (Annotation annotation : annotations) {
      Class<? extends Annotation> annotationType = annotation.annotationType();
      if (QueryEq.class.isAssignableFrom(annotationType)) {
        queryEq(queryWrapper, (QueryEq) annotation, queryValue);
      } else if (QueryIn.class.isAssignableFrom(annotationType)) {
        queryIn(queryWrapper, (QueryIn) annotation, queryValue);
      } else if (QueryLike.class.isAssignableFrom(annotationType)) {
        queryLike(queryWrapper, (QueryLike) annotation, queryValue);
      } else if (QueryGe.class.isAssignableFrom(annotationType)) {
        queryGe(queryWrapper, (QueryGe) annotation, queryValue);
      } else if (QueryLe.class.isAssignableFrom(annotationType)) {
        queryLe(queryWrapper, (QueryLe) annotation, queryValue);
      }
    }
  }

  /**
   * 查询条件：等于
   *
   * @param queryWrapper 正在拼接的QueryWrapper
   * @param queryEq      QueryEq注解对象
   * @param value        条件值
   *
   * @author spike.wang
   * @date 2022/7/26 17:13
   */
  private static <T> void queryEq(QueryWrapper<T> queryWrapper, QueryEq queryEq, Object value) {
    queryWrapper.eq(value != null, queryEq.value(), value);
  }

  /**
   * 查询条件：IN
   *
   * @param queryWrapper 正在拼接的QueryWrapper
   * @param queryIn      QueryIn注解对象
   * @param value        条件值
   *
   * @author spike.wang
   * @date 2022/7/26 17:14
   */
  private static <T> void queryIn(QueryWrapper<T> queryWrapper, QueryIn queryIn, Object value) {
    if (value == null) {
      return;
    }

    if (value instanceof Collection) {
      Collection<?> collection = (Collection<?>) value;
      if (!collection.isEmpty()) {
        queryWrapper.in(queryIn.value(), collection);
      }
    } else if (value instanceof CharSequence) {
      CharSequence charSequence = (CharSequence) value;
      if (CharSequenceUtil.isNotEmpty(charSequence)) {
        List<String> splitCollection = CharSequenceUtil.split(charSequence, ',', true, true);
        queryWrapper.in(queryIn.value(), splitCollection);
      }
    }
  }

  /**
   * 查询条件：LIKE
   *
   * @param queryWrapper 正在拼接的QueryWrapper
   * @param queryLike    QueryLike注解对象
   * @param value        条件值
   *
   * @author spike.wang
   * @date 2022/7/26 17:16
   */
  private static <T> void queryLike(QueryWrapper<T> queryWrapper, QueryLike queryLike, Object value) {
    String valueString = Objects.toString(value);
    if (CharSequenceUtil.isEmpty(valueString)) {
      return;
    }
    StringBuilder likeValueBuilder = new StringBuilder();
    if (queryLike.leftFuzzy()) {
      likeValueBuilder.append('%');
    }
    likeValueBuilder.append(valueString);
    if (queryLike.rightFuzzy()) {
      likeValueBuilder.append('%');
    }
    queryWrapper.like(queryLike.value(), likeValueBuilder.toString());
  }

  /**
   * 查询条件：大于等于
   *
   * @param queryWrapper 正在拼接的QueryWrapper
   * @param queryGe      QueryGe注解对象
   * @param value        条件值
   *
   * @author spike.wang
   * @date 2022/7/26 17:16
   */
  private static <T> void queryGe(QueryWrapper<T> queryWrapper, QueryGe queryGe, Object value) {
    queryWrapper.ge(value != null, queryGe.value(), value);
  }

  /**
   * 查询条件：小于等于
   *
   * @param queryWrapper 正在拼接的QueryWrapper
   * @param queryLe      QueryLe注解对象
   * @param value        条件值
   *
   * @author spike.wang
   * @date 2022/7/26 17:17
   */
  private static <T> void queryLe(QueryWrapper<T> queryWrapper, QueryLe queryLe, Object value) {
    queryWrapper.le(value != null, queryLe.value(), value);
  }
}
