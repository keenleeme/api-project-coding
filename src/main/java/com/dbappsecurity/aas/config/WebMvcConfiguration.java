package com.dbappsecurity.aas.config;

import com.dbappsecurity.aas.interceptor.RequestInfoInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * WebMVC配置
 *
 * @author spike.wang
 * @ClassName WebMvcConfiguration.java
 * @createTime 2022/11/30 23:07:00
 */
@Configuration
public class WebMvcConfiguration implements WebMvcConfigurer {


  @Override
  public void addInterceptors(InterceptorRegistry registry) {
    RequestInfoInterceptor requestInfoInterceptor = new RequestInfoInterceptor();
    InterceptorRegistration requestInfoRegistration = registry.addInterceptor(requestInfoInterceptor);
    requestInfoRegistration.addPathPatterns("/**");
  }
}
