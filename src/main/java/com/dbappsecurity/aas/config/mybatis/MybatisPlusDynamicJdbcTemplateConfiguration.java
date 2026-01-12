package com.dbappsecurity.aas.config.mybatis;

import com.baomidou.dynamic.datasource.DynamicRoutingDataSource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.simple.JdbcClient;

/**
 * 根据数据源生成对应的jdbcTemplate
 *
 * @author stream.shen
 * @ClassName MybaitsPlusDynamicJdbcTemplateConfiguration.java
 * @createTime 2023/3/4 17:03:00
 */
@Configuration
public class MybatisPlusDynamicJdbcTemplateConfiguration {

  @Bean("postgresJdbcTemplate")
  public JdbcTemplate postgresJdbcTemplate(DynamicRoutingDataSource dataSource) {
    return new JdbcTemplate(dataSource.getDataSources().get("postgres"));
  }

  @Bean("clickhouseJdbcTemplate")
  public JdbcTemplate clickhouseJdbcTemplate(DynamicRoutingDataSource dataSource) {
    return new JdbcTemplate(dataSource.getDataSources().get("clickhouse"));
  }

  @Bean("postgresqlJdbcClient")
  public JdbcClient postgresqlJdbcClient(@Qualifier("postgresJdbcTemplate") JdbcTemplate postgresJdbcTemplate) {
    return JdbcClient.create(postgresJdbcTemplate);
  }

  @Bean("clickhouseJdbcClient")
  public JdbcClient clickhouseJdbcClient(@Qualifier("clickhouseJdbcTemplate") JdbcTemplate clickhouseJdbcTemplate) {
    return JdbcClient.create(clickhouseJdbcTemplate);
  }
}
