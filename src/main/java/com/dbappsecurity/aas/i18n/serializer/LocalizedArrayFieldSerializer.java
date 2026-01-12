package com.dbappsecurity.aas.i18n.serializer;

import cn.hutool.core.util.ObjectUtil;
import com.dbappsecurity.aas.i18n.annotation.LocalizedArrayField;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.ContextualSerializer;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collection;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.extern.slf4j.Slf4j;

/**
 * Jackson序列化工具 - 根据用户语言不同而取不同的字段
 *
 * @author spike.wang
 * @ClassName LocalizedStringFieldSerializer.java
 * @createTime 2021/3/29 21:13:00
 */
@Slf4j
public class LocalizedArrayFieldSerializer extends LocalizedToStringSerializer implements ContextualSerializer {

  private transient LocalizedArrayField localizedArrayField;

  public LocalizedArrayFieldSerializer() {
    super();
  }

  private LocalizedArrayFieldSerializer(LocalizedArrayField localizedArrayField) {
    this.localizedArrayField = localizedArrayField;
  }


  @Override
  public void serialize(Object collectionObj, JsonGenerator gen, SerializerProvider serializers) throws IOException {
    //列表拼接前缀
    String prefix = ObjectUtil.defaultIfNull(localizedArrayField.prefix(), "");
    //列表拼接分隔符
    String delimiter = ObjectUtil.defaultIfNull(localizedArrayField.delimiter(), "");
    //列表拼接后缀
    String suffix = ObjectUtil.defaultIfNull(localizedArrayField.suffix(), "");

    //列表的流
    Stream<?> objStream;
    if (collectionObj == null) {
      objStream = Stream.empty();
    } else if (collectionObj.getClass().isArray()) {
      //从集合中引出流
      Object[] objArray = (Object[]) collectionObj;
      objStream = Arrays.stream(objArray);
    } else if (collectionObj instanceof Collection<?>) {
      //从集合中引出流
      Collection<?> collection = (Collection<?>) collectionObj;
      objStream = collection.stream();
    } else {
      //未能识别类型，无法自动拼接
      log.warn("序列化LocalizedArrayField字段时，无法识别出集合类型。字段值：{}", collectionObj);
      objStream = Stream.empty();
    }
    String objResult = objStream.map(
        //把每个对象进行国际化取值
        obj -> this
            .readLocalizedFieldValue(obj, this.localizedArrayField.cnField(), this.localizedArrayField.enField()))
        //把每个对象取出来的字段值进行拼接
        .collect(Collectors.joining(delimiter, prefix, suffix));

    gen.writeString(objResult);
  }


  @Override
  public JsonSerializer<?> createContextual(SerializerProvider prov, BeanProperty property) {
    LocalizedArrayField annotation = property.getAnnotation(LocalizedArrayField.class);
    return new LocalizedArrayFieldSerializer(annotation);
  }
}
