package com.dbappsecurity.aas.common.log;

import com.dbappsecurity.aas.utils.StreamUtils;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;
import lombok.extern.slf4j.Slf4j;

/**
 * 接口日志记录的输出流，把HTTP的请求或响应的流复制一部分到缓存中，并且有大小上限。此流是HTTP日志流，由web容器保证线程安全
 *
 * @author spike.wang
 * @version 1.0.0
 * @ClassName ControllerLogFilter.java
 * @createTime 2021-5-17
 */
@Slf4j
public class HTTPLogStream extends OutputStream {

  /**
   * 内部缓存流，缓存记录到的HTTP请求或响应流
   */
  private ByteArrayOutputStream bufferStream;

  /**
   * 开始输出日志时的回调，用于在流结束或达到上限时自动输出流信息
   */
  private Consumer<String> logCallback;

  /**
   * 流是否已经关闭
   */
  private boolean isClosed = false;

  /**
   * 记录到的数据缓存
   */
  private String dataCache;

  /**
   * 记录日志的最大长度
   */
  private int logThreshold;

  /**
   * 日志长度阈值是否已经达到了上限
   */
  private boolean thresholdExceeded = false;

  /**
   * Constructs an instance of this class which will trigger an event at the specified threshold.
   *
   * @param threshold The number of bytes at which to trigger an event.
   */
  HTTPLogStream(int threshold) {
    this.logThreshold = threshold;
    this.bufferStream = new ByteArrayOutputStream(threshold);
  }


  /**
   * Writes the specified byte to this output stream.
   *
   * @param b The byte to be written.
   */
  @Override
  public void write(final int b) {
    if (this.isClosed) {
      return;
    }
    int availableBufferSize = getAvailableBufferSize(1);
    if (availableBufferSize > 0) {
      this.bufferStream.write(b);
    } else {
      this.thresholdExceeded = true;
      this.close();
    }
  }


  /**
   * Writes <code>b.length</code> bytes from the specified byte array to this output stream.
   *
   * @param b The array of bytes to be written.
   */
  @Override
  public void write(final byte[] b) {
    this.write(b, 0, b.length);
  }


  /**
   * Writes <code>len</code> bytes from the specified byte array starting at offset <code>off</code> to this output
   * stream.
   *
   * @param b   The byte array from which the data will be written.
   * @param off The start offset in the byte array.
   * @param len The number of bytes to write.
   */
  @Override
  public void write(final byte[] b, final int off, final int len) {
    if (this.isClosed) {
      return;
    }
    int availableBufferSize = getAvailableBufferSize(len);
    if (availableBufferSize > 0) {
      this.bufferStream.write(b, off, availableBufferSize);
      if (len > availableBufferSize) {
        this.thresholdExceeded = true;
        this.close();
      }
    }
  }


  /**
   * @return int 当前缓存可用的大小，如果小于等于0则表示已经没有可用的缓存
   *
   * @author spike.wang
   * @date 2021/5/17 17:11
   */
  private int getAvailableBufferSize(int mallocSize) {
    if (this.thresholdExceeded) {
      return 0;
    }
    //当前缓存流剩余的空间
    int availableSize = logThreshold - this.bufferStream.size();

    return Math.min(mallocSize, availableSize);
  }


  /**
   * 关闭流，并输出或暂存缓存流的内容，以后不再记录日志
   *
   * @author spike.wang
   * @date 2021/5/17 18:45
   */
  @Override
  public void close() {
    if (this.isClosed) {
      //之前已经关闭过流了，不再二次关闭
      return;
    }
    //标识：已经关闭流
    this.isClosed = true;
    //把内存中的缓存流构建成字符串，准备输出或暂存
    String cachedString = this.bufferStream.toString(StandardCharsets.UTF_8);
    if (thresholdExceeded) {
      //缓存流中的数据的长度达到了缓存上限，则认为当前流是被截断的，输出三个点
      cachedString = cachedString + "...";
    }
    //如果当前已经设置了日志回调，则当场执行回调，否则就暂存记录到的日志，下次log方法执行时，会自动调用新传进来的日志回调
    if (this.logCallback != null) {
      this.logCallback.accept(cachedString);
    } else {
      this.dataCache = cachedString;
    }
    StreamUtils.closeQuietly(this.bufferStream);
  }

  /**
   * 打印记录到的缓存。如果当前流已经停止记录，或force参数为true，则直接调用logCallback进行打印，否则则等待流结束时自动打印
   *
   * @param logCallback 日志信息回调
   * @param force       是否不等待流结束，直接打印日志
   *
   * @author spike.wang
   * @date 2021/5/17 16:42
   */
  public void log(Consumer<String> logCallback, boolean force) {
    if (this.isClosed) {
      logCallback.accept(this.dataCache);
      this.dataCache = null;
      return;
    }
    //当前流还未关闭，暂存日志回调，等关闭时会自动调用
    this.logCallback = logCallback;
    if (force) {
      //强制打印，则直接把当前的缓存流结束掉，结束时会自动调用回调去打印日志
      this.close();
    }

  }


}
