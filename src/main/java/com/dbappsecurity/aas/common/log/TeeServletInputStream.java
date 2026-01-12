package com.dbappsecurity.aas.common.log;

import com.dbappsecurity.aas.utils.StreamUtils;
import java.io.IOException;
import java.io.OutputStream;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletInputStream;

/**
 * 仿照commons-io中的TeeInputStream，跟随正常的inputStream，在读取时把流内容复制一份（类似流量镜像）
 *
 * @author spike.wang
 * @version 1.0.0
 * @ClassName TeeServletInputStream.java
 * @Description
 * @createTime 2021-5-17
 */
public class TeeServletInputStream extends ServletInputStream {


  public static final int EOF = -1;


  private final ServletInputStream rawStream;


  private final OutputStream copyStream;

  public TeeServletInputStream(ServletInputStream rawStream, OutputStream copyStream) {
    this.rawStream = rawStream;
    this.copyStream = copyStream;
  }


  @Override
  public boolean isFinished() {
    return this.rawStream.isFinished();
  }

  @Override
  public boolean isReady() {
    return this.rawStream.isReady();
  }

  @Override
  public void setReadListener(ReadListener readListener) {
    this.rawStream.setReadListener(readListener);
  }

  @Override
  public int read() throws IOException {
    final int ch = this.rawStream.read();
    if (ch != EOF) {
      StreamUtils.write(this.copyStream, ch);
    } else {
      StreamUtils.closeQuietly(this.copyStream);
    }
    return ch;
  }


  @Override
  public int read(byte[] b, int off, int len) throws IOException {
    final int n = this.rawStream.read(b, off, len);
    if (n != EOF) {
      StreamUtils.write(this.copyStream, b, off, n);
    }
    checkAllRead();
    return n;
  }


  @Override
  public int read(byte[] b) throws IOException {
    final int n = this.rawStream.read(b);
    if (n != EOF) {
      StreamUtils.write(this.copyStream, b, 0, n);
    }
    checkAllRead();
    return n;
  }


  @Override
  public int readLine(byte[] b, int off, int len) throws IOException {
    int count = this.rawStream.readLine(b, off, len);
    StreamUtils.write(this.copyStream, b, off, count);
    checkAllRead();
    return count;
  }

  @Override
  public void close() throws IOException {
    super.close();
    StreamUtils.closeQuietly(this.copyStream);
  }


  @Override
  public long skip(long n) throws IOException {
    return this.rawStream.skip(n);
  }


  @Override
  public int available() throws IOException {
    return this.rawStream.available();
  }


  @Override
  public synchronized void mark(int readlimit) {
    this.rawStream.mark(readlimit);
  }


  @Override
  public synchronized void reset() throws IOException {
    this.rawStream.reset();
  }


  @Override
  public boolean markSupported() {
    return this.rawStream.markSupported();
  }

  /**
   * 判断是否已经把原始流读取完毕，如果已经读取完毕，则直接关闭复制流
   *
   * @author spike.wang
   * @date 2022/4/29 22:37
   */
  private void checkAllRead() {
    try {
      if (this.rawStream.available() <= 0) {
        StreamUtils.closeQuietly(this.copyStream);
      }
    } catch (Exception ignored) {
    }
  }

}
