package com.dbappsecurity.aas.common.log;

import com.dbappsecurity.aas.utils.StreamUtils;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.function.Consumer;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import lombok.extern.slf4j.Slf4j;

/**
 * 请求体记录包装类。
 *
 * 这里不使用Spring MVC的ContentCachingRequestWrapper， 是因为 ContentCachingRequestWrapper 会把请求参数也放到请求体中输出出来， 而且
 * ContentCachingRequestWrapper 无法做到请求流读取完成后自动输出日志
 *
 * @author spike.wang
 * @version 1.0.0
 * @ClassName RequestLoggingWrapper.java
 * @Description
 * @createTime 2021-5-17
 */
@Slf4j
public class RequestLoggingWrapper extends HttpServletRequestWrapper {

  /**
   * 复制流，用于从请求体的流中复制信息进缓存，用于打印日志
   */
  private final HTTPLogStream copyStream;

  /**
   * 包装起来的inputStream，相当于Linux的tee命令，一边走原始的read，一边把读取到的信息自己复制一份用于日志记录
   */
  private TeeServletInputStream teeServletInputStream;

  /**
   * 包装起来的reader，和teeServletInputStream逻辑相同，只不过用于处理getReader的情况
   */
  private BufferedReader reader;

  /**
   * Constructs a request object wrapping the given request.
   *
   * @param request      the {@link HttpServletRequest} to be wrapped.
   * @param logThreshold 日志记录最大长度
   *
   * @throws IllegalArgumentException if the request is null
   */
  public RequestLoggingWrapper(HttpServletRequest request, int logThreshold) {
    super(request);

    this.copyStream = new HTTPLogStream(logThreshold);
  }


  @Override
  public ServletInputStream getInputStream() throws IOException {
    if (this.teeServletInputStream == null) {
      //获取原始的请求输入流，并包装起来，记录读取到的每一个请求字节，用于日志记录
      ServletInputStream servletInputStream = super.getInputStream();
      this.teeServletInputStream = new TeeServletInputStream(servletInputStream, this.copyStream);
    }

    return this.teeServletInputStream;
  }


  @Override
  public BufferedReader getReader() throws IOException {
    if (this.reader == null) {
      this.reader = new BufferedReader(new InputStreamReader(getInputStream(), getCharacterEncoding()));
    }
    return this.reader;
  }

  /**
   * 记录请求日志
   *
   * @param logCallback 日志回调，当请求流结束时，会自动调用回调去保存日志
   *
   * @author spike.wang
   * @date 2021/5/18 10:24
   */
  public void log(Consumer<String> logCallback) {
    //是否不等待请求流自动结束而直接强行记录日志
    boolean forceLog = false;
    try {
      //当前请求流可用的大小，以此来判断是否有请求体。当有请求体的时候，等待请求流读取完成后再记录日志，否则就不等待请求体读取完成，直接记录日志
      int available = this.getInputStream().available();
      if (available <= 0) {
        //请求流中无内容，直接记录日志
        forceLog = true;
      }
      this.copyStream.log(logCallback, forceLog);
    } catch (Exception e) {
      log.warn("记录接口请求时发生异常", e);
    }
  }

  /**
   * 强制刷新请求流的记录信息，输出到磁盘上
   *
   * @author spike.wang
   * @date 2022/4/29 22:19
   */
  void forceFlush() {
    StreamUtils.closeQuietly(this.copyStream);
  }

}
