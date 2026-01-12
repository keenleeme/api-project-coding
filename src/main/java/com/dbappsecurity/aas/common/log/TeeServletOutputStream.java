package com.dbappsecurity.aas.common.log;

import com.dbappsecurity.aas.utils.StreamUtils;
import java.io.IOException;
import java.io.OutputStream;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.WriteListener;

/**
 * 仿照commons-io中的TeeOutputStream，跟随正常的outputStream，在读取时把流内容复制一份（类似流量镜像）
 *
 *
 * @author spike.wang
 * @version 1.0.0
 * @ClassName TeeServletOutputStream.java
 * @Description
 * @createTime 2021-5-17
 */
public class TeeServletOutputStream extends ServletOutputStream {


  public static final int EOF = -1;

  private static final byte[] LN_BYTES = "\r\n".getBytes();


  private final ServletOutputStream delegateStream;


  private final OutputStream copyStream;

  public TeeServletOutputStream(ServletOutputStream delegateStream, OutputStream copyStream) {
    this.delegateStream = delegateStream;
    this.copyStream = copyStream;
  }


  @Override
  public void setWriteListener(WriteListener writeListener) {
    this.delegateStream.setWriteListener(writeListener);
  }

  @Override
  public void print(final String s) throws IOException {
    delegateStream.print(s);
    StreamUtils.write(this.copyStream, String.valueOf(s).getBytes());
  }

  @Override
  public void print(final boolean b) throws IOException {
    delegateStream.print(b);
    StreamUtils.write(this.copyStream, (b ? "true" : "false").getBytes());
  }

  @Override
  public void print(final char c) throws IOException {
    delegateStream.print(c);
    StreamUtils.write(this.copyStream, String.valueOf(c).getBytes());
  }

  @Override
  public void print(final int i) throws IOException {
    delegateStream.print(i);
    StreamUtils.write(this.copyStream, i);
  }

  @Override
  public void print(final long l) throws IOException {
    delegateStream.print(l);
    StreamUtils.write(this.copyStream, String.valueOf(l).getBytes());
  }

  @Override
  public void print(final float f) throws IOException {
    delegateStream.print(f);
    StreamUtils.write(this.copyStream, String.valueOf(f).getBytes());
  }

  @Override
  public void print(final double d) throws IOException {
    delegateStream.print(d);
    StreamUtils.write(this.copyStream, String.valueOf(d).getBytes());
  }

  @Override
  public void println() throws IOException {
    delegateStream.println();
    StreamUtils.write(this.copyStream, LN_BYTES);
  }

  @Override
  public void println(final String s) throws IOException {
    delegateStream.println(s);
    StreamUtils.write(this.copyStream, String.valueOf(s).getBytes());
    StreamUtils.write(this.copyStream, LN_BYTES);
  }

  @Override
  public void println(final boolean b) throws IOException {
    delegateStream.println(b);
    StreamUtils.write(this.copyStream, (b ? "true" : "false").getBytes());
    StreamUtils.write(this.copyStream, LN_BYTES);
  }

  @Override
  public void println(final char c) throws IOException {
    delegateStream.println(c);
    StreamUtils.write(this.copyStream, String.valueOf(c).getBytes());
    StreamUtils.write(this.copyStream, LN_BYTES);
  }

  @Override
  public void println(final int i) throws IOException {
    delegateStream.println(i);
    StreamUtils.write(this.copyStream, String.valueOf(i).getBytes());
    StreamUtils.write(this.copyStream, LN_BYTES);
  }

  @Override
  public void println(final long l) throws IOException {
    delegateStream.println(l);
    StreamUtils.write(this.copyStream, String.valueOf(l).getBytes());
    StreamUtils.write(this.copyStream, LN_BYTES);
  }

  @Override
  public void println(final float f) throws IOException {
    delegateStream.println(f);
    StreamUtils.write(this.copyStream, String.valueOf(f).getBytes());
    StreamUtils.write(this.copyStream, LN_BYTES);
  }

  @Override
  public void println(final double d) throws IOException {
    delegateStream.println(d);
    StreamUtils.write(this.copyStream, String.valueOf(d).getBytes());
    StreamUtils.write(this.copyStream, LN_BYTES);
  }

  @Override
  public boolean isReady() {
    return delegateStream.isReady();
  }


  @Override
  public void write(final int b) throws IOException {
    delegateStream.write(b);
    StreamUtils.write(this.copyStream, b);
  }

  @Override
  public void write(final byte[] b) throws IOException {
    delegateStream.write(b);
    StreamUtils.write(this.copyStream, b);
  }

  @Override
  public void write(final byte[] b, int off, int len) throws IOException {
    delegateStream.write(b, off, len);
    StreamUtils.write(this.copyStream, b, off, len);
  }



  @Override
  public void flush() throws IOException {
    this.delegateStream.flush();
    StreamUtils.flush(this.copyStream);
  }

  @Override
  public void close() throws IOException {
    super.close();
    this.delegateStream.close();
    StreamUtils.closeQuietly(this.copyStream);
  }




}
