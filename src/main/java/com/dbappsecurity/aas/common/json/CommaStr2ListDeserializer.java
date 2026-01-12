package com.dbappsecurity.aas.common.json;

import cn.hutool.core.text.CharSequenceUtil;
import com.dbappsecurity.aas.utils.JacksonUtil;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.deser.ContextualDeserializer;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * 将英文逗号分割拼接的字符串反序列化为集合对象
 *
 * @author spike.wang
 * @ClassName CommaStr2ListDeserializer.java
 * @createTime 2023/10/18 11:09:00
 */
public class CommaStr2ListDeserializer extends JsonDeserializer<List<?>> implements ContextualDeserializer {

  private final BeanProperty beanProperty;

  /**
   * 无参构造，用于 Jackson 初始化 ContextualDeserializer 时调用
   */
  public CommaStr2ListDeserializer() {
    this.beanProperty = null;
  }

  /**
   * 全参构造，用于实例化 JsonDeserializer 时调用
   *
   * @param beanProperty 当前处理的Bean的属性，此JsonDeserializer只会处理这一个类的这个字段
   */
  public CommaStr2ListDeserializer(BeanProperty beanProperty) {
    this.beanProperty = beanProperty;
  }


  @Override
  public JsonDeserializer<?> createContextual(DeserializationContext ctxt, BeanProperty property) {
    return new CommaStr2ListDeserializer(property);
  }

  @Override
  public List<?> deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
    //接收到的原始的逗号字符串，如：111,222
    String rawText = p.getText();
    //按逗号拆分成列表
    List<String> splitText = CharSequenceUtil.split(rawText, ',', true, true);

    if (this.beanProperty == null) {
      //意外情况，只返回拆分之后的列表，一般不可能
      return splitText;
    }

    //当前字段的类型，当前注解只用到List字段
    JavaType beanType = this.beanProperty.getType();
    //用到此注解的一定是List，所以可以获取List中的泛型的实际类型
    JavaType contentType = beanType.getContentType();
    //根据实际类型找到对应的 JsonDeserializer
    JsonDeserializer<Object> contextualValueDeserializer = ctxt.findContextualValueDeserializer(contentType,
        this.beanProperty);
    //最终结果列表，用于接收内容
    List<Object> resultList = new ArrayList<>(splitText.size());
    //mapper用于对拆分出来的每个字符串进行序列化，再交给上面的 contextualValueDeserializer 进行字符串反序列化
    ObjectMapper mapper = JacksonUtil.getMapper();
    for (String splitValue : splitText) {
      //把拆分出来的字符串序列化成JSON字符串，用于下一步的JSON解析。这里主要为了处理各种特殊字符，大部分情况下相当于前后加个双引号。如：111就变成了"111"
      String fixedStringValue = mapper.writeValueAsString(splitValue);
      //根据生成的单个的JSON字符串，生成 JsonParser，进行解析
      try (JsonParser parser = p.getCodec().getFactory().createParser(fixedStringValue)) {
        //contextualValueDeserializer 解析时，需要先根据当前读到的token再进行下一步解析。
        //但这里的 JsonParser 是临时创建的，还未进行读取，因此这里需要读取一下，让指针走一个字符，用来在parser内部生成“当前token”
        parser.nextToken();
        //对拆分出来的字符串进行实际的反序列化。
        //例如原始Bean中的字符类型是List<Integer>这里就会反序列化出Integer。原始Bean中的字符类型是List<Enum>这里就会反序列化出Enum
        Object o = contextualValueDeserializer.deserialize(parser, ctxt);
        //暂存反序列化结果，用于返回
        resultList.add(o);
      }
    }

    return resultList;
  }
}
