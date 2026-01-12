package com.dbappsecurity.aas.config;


import io.undertow.server.handlers.DisallowedMethodsHandler;
import io.undertow.util.Methods;
import org.springframework.boot.web.embedded.undertow.UndertowServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.context.annotation.Configuration;

/**
 * Undertow安全相关配置
 *
 * @author spike.wang
 * @ClassName UndertowSecurityCustomizer.java
 * @createTime 2023/5/5 14:03:00
 */
@Configuration
public class UndertowSecurityCustomizer implements WebServerFactoryCustomizer<UndertowServletWebServerFactory> {


  @Override
  public void customize(UndertowServletWebServerFactory factory) {
    factory.addDeploymentInfoCustomizers(deploymentInfo ->
        deploymentInfo.addInitialHandlerChainWrapper(
            //许多现场不允许出现HTTP TRACE，这里干脆屏蔽掉
            httpHandler -> new DisallowedMethodsHandler(httpHandler, Methods.TRACE)
        ));
  }

}
