package com.dbappsecurity.aas.i18n;

import java.util.Locale;
import java.util.function.Supplier;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.web.WebProperties;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.servlet.support.RequestContextUtils;

/**
 * 多语言（国际化）相关工具
 *
 * @author spike.wang
 * @ClassName I18N.java
 * @createTime 2021/3/10 16:04:00
 */
@Slf4j
@Component
public class I18N {

  /**
   * 多语言文件的统一资源管理
   */
  private static MessageSource messageSource;

  /**
   * 默认的语言区域
   */
  private static Locale defaultLocale;


  @SuppressWarnings({"squid:S1118", "squid:S3010"})
  public I18N(MessageSource messageSource, WebProperties webProperties) {
    I18N.messageSource = messageSource;
    I18N.defaultLocale = webProperties.getLocale();

  }

  /**
   * 根据messageKey和参数列表获取当前语言的message
   *
   * @param messageKey 单条国际化语言文件key
   * @param args       参数列表
   *
   * @return java.lang.String 格式化之后的本地语言消息
   *
   * @author spike.wang
   * @date 2021/3/10 16:40
   */
  public static String getMessage(String messageKey, Object... args) {
    if (messageSource == null) {
      return messageKey;
    }

    if (messageKey == null){
      return null;
    }
    Locale locale = getLocale();

    //从语言文件中获取信息，并传入参数进行自动构建
    return messageSource.getMessage(messageKey, args, locale);
  }


  /**
   * 获取当前请求的语言
   *
   * @return java.util.Locale 当前请求的语言
   *
   * @author spike.wang
   * @date 2021/3/29 21:46
   */
  public static Locale getLocale() {
    //识别出的语言区域
    Locale locale = defaultLocale;
    //从当前线程上下文中查找当前请求的语言区域
    RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
    if (requestAttributes instanceof ServletRequestAttributes) {
      //根据请求头的 Accept-Language 值来判断用户的语言区域
      ServletRequestAttributes servletRequestAttributes = (ServletRequestAttributes) requestAttributes;
      HttpServletRequest request = servletRequestAttributes.getRequest();
      locale = RequestContextUtils.getLocale(request);
    }

    return locale;
  }


  /**
   * 根据当前请求的语言不同而调用不同的方法。统一了语言判断方法，减少冗余代码。默认中文
   *
   * @param cnSupplier 中文语言环境下的Supplier
   * @param enSupplier 英文语言环境下的Supplier
   *
   * @return T 根据语言不同而选择的不同的Supplier的返回值
   *
   * @author spike.wang
   * @date 2021/3/30 9:41
   */
  public static <T> T localizedGetter(Supplier<T> cnSupplier, Supplier<T> enSupplier) {
    Locale locale = getLocale();
    if (Locale.ENGLISH.getLanguage().equals(locale.getLanguage())) {
      return enSupplier.get();
    }

    return cnSupplier.get();
  }


}
