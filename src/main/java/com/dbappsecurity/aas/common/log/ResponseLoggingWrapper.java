package com.dbappsecurity.aas.common.log;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.Charset;
import java.util.function.Consumer;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.util.WebUtils;

/**
 * 响应记录包装类。
 *
 * 既然请求体都已经使用了自己的包装类，这里也干脆包装了得了，让对外表现一致。
 *
 * @author spike.wang
 * @version 1.0.0
 * @ClassName ResponseLoggingWrapper.java
 * @Description
 * @createTime 2021-5-17
 */
@Slf4j
public class ResponseLoggingWrapper extends HttpServletResponseWrapper {


  private final HTTPLogStream copyStream;

  private TeeServletOutputStream teeServletOutputStream;

  private PrintWriter writer;

  /**
   * Constructs a response adaptor wrapping the given response.
   *
   * @param response     the {@link HttpServletResponse} to be wrapped.
   * @param logThreshold 日志记录最大长度
   *
   * @throws IllegalArgumentException if the response is null
   */
  public ResponseLoggingWrapper(HttpServletResponse response, int logThreshold) {
    super(response);

    this.copyStream = new HTTPLogStream(logThreshold);
  }


  @Override
  public ServletOutputStream getOutputStream() throws IOException {
    if (this.teeServletOutputStream == null) {
      ServletOutputStream servletOutputStream = super.getOutputStream();
      this.teeServletOutputStream = new TeeServletOutputStream(servletOutputStream, this.copyStream);
    }

    return this.teeServletOutputStream;
  }


  @Override
  public PrintWriter getWriter() throws IOException {
    if (this.writer == null) {
      String characterEncoding = getCharacterEncoding();
      if (characterEncoding == null) {
        characterEncoding = WebUtils.DEFAULT_CHARACTER_ENCODING;
      }
      this.writer = new PrintWriter(getOutputStream(), true, Charset.forName(characterEncoding));
    }
    return writer;
  }

  /**
   * 记录响应日志
   *
   * @param logCallback 日志记录器的回调，当响应流结束时，记录日志
   *
   * @author spike.wang
   * @date 2021/5/18 10:35
   */
  public void log(Consumer<String> logCallback) {
    try {
      //json返回报文中，响应流是不会close的，所以这里强行关闭
      this.copyStream.log(logCallback, true);
    } catch (Exception e) {
      log.warn("记录接口响应时发生异常", e);
    }
  }

}
