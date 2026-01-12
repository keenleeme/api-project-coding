package com.dbappsecurity.aas.i18n.serializer;

import cn.hutool.core.text.CharSequenceUtil;
import com.dbappsecurity.aas.i18n.I18N;
import com.dbappsecurity.aas.i18n.annotation.LocalizedToString;
import com.dbappsecurity.aas.utils.PropertyDescriptorUtil;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.ContextualSerializer;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;
import java.io.IOException;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;

/**
 * Jackson序列化工具 - 根据用户语言不同而取【字段实体类中】的不同的字段
 *
 * @author spike.wang
 * @ClassName LocalizedStringFieldSerializer.java
 * @createTime 2021/3/29 21:13:00
 */
@Slf4j
public class LocalizedToStringSerializer extends StdSerializer<Object> implements ContextualSerializer {

  private transient LocalizedToString localizedToString;

  public LocalizedToStringSerializer() {
    super(Object.class);
  }

  private LocalizedToStringSerializer(LocalizedToString localizedToString) {
    super(Object.class);
    this.localizedToString = localizedToString;
  }

  @Override
  public void serialize(Object obj, JsonGenerator gen, SerializerProvider serializers) throws IOException {
    if (obj == null) {
      gen.writeNull();
      return;
    }
    if (this.localizedToString == null) {
      gen.writeString(obj.toString());
      return;
    }

    //根据用户语言不同而选择不同的字段
    String fieldValue = readLocalizedFieldValue(obj, this.localizedToString.cnField(),
        this.localizedToString.enField());

    gen.writeString(fieldValue);
  }

  /**
   * 根据当前请求的语言，读取对象中不同字段的值
   *
   * @param object      被读取的对象
   * @param cnFieldName 中文字段名
   * @param enFieldName 英文字段名
   *
   * @return java.lang.String 根据请求语言的不同而读取到的不同的值
   *
   * @author spike.wang
   * @date 2021/3/30 21:36
   */
  String readLocalizedFieldValue(Object object, String cnFieldName, String enFieldName) {
    return I18N
        .localizedGetter(
            () -> this.readPropertyString(object, cnFieldName),
            () -> this.readPropertyString(object, enFieldName));
  }


  /**
   * 读取对象中的某个字段的属性（通过get方法读取）
   *
   * @param object    被读取的对象
   * @param fieldName 字段名
   *
   * @return java.lang.String 此字段的值（通过get方法读取）
   *
   * @author spike.wang
   * @date 2021/3/30 21:36
   */
  private String readPropertyString(Object object, String fieldName) {
    if (CharSequenceUtil.isEmpty(fieldName)) {
      return null;
    }
    String fieldString = null;
    if (CharSequenceUtil.isNotEmpty(fieldName)) {
      try {
        Object property = PropertyDescriptorUtil.readProperty(object, fieldName);
        fieldString = Objects.toString(property, "");

      } catch (Exception e) {
        log.warn("Jackson序列化多语言字段时无法获取字段值", e);
      }
    }

    return fieldString;
  }


  @Override
  public JsonSerializer<?> createContextual(SerializerProvider prov, BeanProperty property) {
    LocalizedToString annotation = property.getAnnotation(LocalizedToString.class);
    return new LocalizedToStringSerializer(annotation);
  }
}
