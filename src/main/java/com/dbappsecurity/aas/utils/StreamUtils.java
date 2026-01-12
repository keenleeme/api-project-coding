package com.dbappsecurity.aas.utils;

import java.io.Closeable;
import java.io.OutputStream;

/**
 * 流相关工具，可以在不抛任何异常的情况下写流和关流。
 *
 * 里面所有的方法都对应OutputStream的方法
 *
 * @author spike.wang
 * @version 1.0.0
 * @ClassName StreamUtils.java
 * @Description 流相关工具，可以在不抛任何异常的情况下写流和关流
 * @createTime 2020/11/1 22:39:00
 */
public class StreamUtils {

  private StreamUtils() {
  }


  /**
   * 关闭流，吞掉任何异常
   *
   * @param stream 待关闭的流
   *
   * @author spike.wang
   * @date 2021/5/18 13:55
   */
  public static void closeQuietly(Closeable stream) {
    if (stream == null) {
      return;
    }
    try {
      stream.close();
    } catch (Exception ignored) {
      //no op
    }
  }

  /**
   * 写入输出流，吞掉任何异常
   *
   * @param outputStream 待写入的输出流
   * @param data         待写入的数据
   *
   * @author spike.wang
   * @date 2021/5/18 13:56
   */
  public static void write(OutputStream outputStream, int data) {
    if (outputStream == null) {
      return;
    }
    try {
      outputStream.write(data);
    } catch (Exception ignored) {
      //no op
    }
  }

  /**
   * 把byte数组写入输出流，吞掉任何异常
   *
   * @param outputStream 待写入的输出流
   * @param data         数据byte数组
   *
   * @author spike.wang
   * @date 2021/5/18 13:56
   */
  public static void write(OutputStream outputStream, byte[] data) {
    if (outputStream == null) {
      return;
    }
    try {
      outputStream.write(data);
    } catch (Exception ignored) {
      //no op
    }
  }

  /**
   * 把byte数组的一部分写入输出流，吞掉任何异常
   *
   * @param outputStream 输出流
   * @param b            原始数据byte数组
   * @param off          从哪个位置开始写
   * @param len          写多长的数据
   *
   * @author spike.wang
   * @date 2021/5/18 13:58
   */
  public static void write(OutputStream outputStream, byte[] b, int off, int len) {
    if (outputStream == null) {
      return;
    }
    try {
      outputStream.write(b, off, len);
    } catch (Exception ignored) {
      //no op
    }
  }

  /**
   * 刷新输出流，并吞掉任何异常
   *
   * @param outputStream 待刷新的输出流
   *
   * @author spike.wang
   * @date 2021/5/18 13:58
   */
  public static void flush(OutputStream outputStream) {
    if (outputStream == null) {
      return;
    }
    try {
      outputStream.flush();
    } catch (Exception ignored) {
      //no op
    }
  }
}
