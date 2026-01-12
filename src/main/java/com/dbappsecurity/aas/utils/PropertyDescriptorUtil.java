package com.dbappsecurity.aas.utils;

import cn.hutool.core.bean.BeanUtil;
import java.beans.PropertyDescriptor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * bean属性描述符相关工具
 *
 * @author spike.wang
 * @ClassName PropertyDescriptorUtil.java
 * @createTime 2021/3/30 15:30:00
 */
public class PropertyDescriptorUtil {

  private PropertyDescriptorUtil() {
  }


  /**
   * 读取bean中的属性（通过PropertyDescriptor调用getXxx方法去读）
   *
   * @param bean         被读取的bean
   * @param propertyName 属性名称
   *
   * @return java.lang.Object 读取到的属性值
   *
   * @author spike.wang
   * @date 2021/3/30 15:37
   */
  public static Object readProperty(Object bean, String propertyName)
      throws InvocationTargetException, IllegalAccessException {
    PropertyDescriptor propertyDescriptor = BeanUtil.getPropertyDescriptor(bean.getClass(), propertyName);
    if (propertyDescriptor != null) {
      Method readMethod = propertyDescriptor.getReadMethod();
      if (readMethod != null) {
        return readMethod.invoke(bean);
      }
    }

    return null;
  }


}
