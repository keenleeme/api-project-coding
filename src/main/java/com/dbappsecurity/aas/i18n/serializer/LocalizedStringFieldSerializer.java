package com.dbappsecurity.aas.i18n.serializer;

import cn.hutool.core.text.CharSequenceUtil;
import com.dbappsecurity.aas.i18n.annotation.LocalizedStringField;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import java.io.IOException;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;

/**
 * Jackson序列化工具 - 根据用户语言不同而取当前类中不同的字段
 *
 * @author spike.wang
 * @ClassName LocalizedStringFieldSerializer.java
 * @createTime 2021/3/29 21:13:00
 */
@Slf4j
public class LocalizedStringFieldSerializer extends LocalizedToStringSerializer {

  private transient LocalizedStringField localizedStringField;

  public LocalizedStringFieldSerializer() {
  }

  private LocalizedStringFieldSerializer(LocalizedStringField localizedStringField) {
    this.localizedStringField = localizedStringField;
  }

  @Override
  public void serialize(Object value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
    //根据用户语言不同而选择不同的字段
    Object target = gen.getOutputContext().getCurrentValue();
    String localedValue = this.readLocalizedFieldValue(target, localizedStringField.cnField(), localizedStringField.enField());
    if (CharSequenceUtil.isEmpty(localedValue)) {
      localedValue = Objects.toString(value, "");
    }

    gen.writeString(localedValue);
  }


  @Override
  public JsonSerializer<?> createContextual(SerializerProvider prov, BeanProperty property) {
    LocalizedStringField annotation = property.getAnnotation(LocalizedStringField.class);
    return new LocalizedStringFieldSerializer(annotation);
  }
}
