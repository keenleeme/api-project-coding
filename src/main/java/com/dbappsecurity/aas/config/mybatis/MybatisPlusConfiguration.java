package com.dbappsecurity.aas.config.mybatis;

import cn.hutool.core.lang.Snowflake;
import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.baomidou.mybatisplus.core.incrementer.IdentifierGenerator;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import com.dbappsecurity.aas.interceptor.db.SQLCommentInterceptor;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Mapper;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Mybatis Plus相关配置
 *
 * @author spike.wang
 * @ClassName MybatisPlusConfiguration.java
 * @createTime 2022/4/22 14:42:00
 */
@Slf4j
@Configuration
@MapperScan(basePackages = "com.dbappsecurity.aas.module", annotationClass = Mapper.class)
public class MybatisPlusConfiguration {


  public MybatisPlusConfiguration(ObjectMapper objectMapper) {
    JacksonTypeHandler.setObjectMapper(objectMapper);
  }

  /**
   * MyBatis Plus的ID生成器。使用自己的雪花算法来生成，不使用MyBatis Plus自带的雪花算法ID生成器，因为此生成器无法处理时间倒退的情况且没法自定义节点ID
   *
   * @param snowflake 雪花算法生成器
   *
   * @return com.baomidou.mybatisplus.core.incrementer.IdentifierGenerator MyBatis Plus的ID生成器
   *
   * @author spike.wang
   * @date 2020/4/30 11:07
   */
  @Bean
  public IdentifierGenerator identifierGenerator(Snowflake snowflake) {
    return entity -> snowflake.nextId();
  }


  /**
   * 配置MyBatis Plus分页插件
   *
   * @return com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor MyBatis Plus 拦截器
   *
   * @author spike.wang
   * @date 2021/1/6 22:00
   */
  @Bean
  public MybatisPlusInterceptor mybatisPlusInterceptor() {
    MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
    //分页时的Count优化，利用JSqlParser来解析并优化Count语句
    PaginationInnerInterceptor paginationInnerInterceptor = new PaginationInnerInterceptor(DbType.POSTGRE_SQL);
    //每页极限大小，目前前端单页一般最大1000条，但如果要拉取全部则可能传个很大的数字，这里目前限制最大一万条，以控制内存占用，将来如果有需要再改
    paginationInnerInterceptor.setMaxLimit(100_000L);
    interceptor.addInnerInterceptor(paginationInnerInterceptor);

    SQLCommentInterceptor sqlCommentInterceptor = new SQLCommentInterceptor();
    interceptor.addInnerInterceptor(sqlCommentInterceptor);

    return interceptor;
  }


  /**
   * MyBatis保存对象时的字段自动填充相关逻辑
   *
   * @return com.baomidou.mybatisplus.core.handlers.MetaObjectHandler 公共字段注入器
   *
   * @author spike.wang
   * @date 2022/4/22 14:47
   */
  @Bean
  public MetaObjectHandler metaObjectHandler() {
    return new MybatisPlusObjHandler();
  }

}
