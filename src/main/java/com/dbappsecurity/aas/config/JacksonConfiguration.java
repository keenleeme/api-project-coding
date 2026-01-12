package com.dbappsecurity.aas.config;

import com.dbappsecurity.aas.common.json.LocalDateDeserializer;
import com.dbappsecurity.aas.common.json.LocalDateSerializer;
import com.dbappsecurity.aas.common.json.LocalDateTimeDeserializer;
import com.dbappsecurity.aas.common.json.LocalDateTimeSerializer;
import com.fasterxml.jackson.core.JsonParser.Feature;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;

/**
 * Jackson相关配置
 *
 * @author spike.wang
 * @ClassName JacksonConfiguration.java
 * @createTime 2022/6/28 19:29:00
 */
@Slf4j
@Configuration
public class JacksonConfiguration implements Jackson2ObjectMapperBuilderCustomizer {


  @Override
  public void customize(Jackson2ObjectMapperBuilder builder) {
    //目前所有与时间相关的接口中，都以Unix时间戳来传输，所以把所有的LocalDateTime都使用Unix时间戳进行序列化和反序列化
    builder.serializerByType(LocalDateTime.class, new LocalDateTimeSerializer())
        .deserializerByType(LocalDateTime.class, new LocalDateTimeDeserializer())
        //LocalDate全部转为yyyy-MM-dd格式
        .serializerByType(LocalDate.class, new LocalDateSerializer())
        .deserializerByType(LocalDate.class, new LocalDateDeserializer())
        .findModulesViaServiceLoader(true)
        .featuresToEnable(Feature.INCLUDE_SOURCE_IN_LOCATION);
  }
}
