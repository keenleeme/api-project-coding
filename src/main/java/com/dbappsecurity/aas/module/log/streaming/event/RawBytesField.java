package com.dbappsecurity.aas.module.log.streaming.event;

import com.dbappsecurity.aas.utils.JacksonUtil;
import java.io.Serializable;
import java.util.Arrays;
import lombok.Data;

/**
 * JSON字段临时表示，包含原始的JSON byte[]和偏移量，用于表示大字段并避免字符串内部各种转义。
 * 反序列化：直接把原始byte[]拷贝进来，不再直接生成String，在将来序列化时也直接写byte[]，避免处理转义问题。
 * 如果字段中有大量的转义，则在序列化和反序列化时很慢。Jackson实测性能下降30%，fastjson2比Jackson再下降25%-50%。
 * 大部分情况下业务代码不需要读取请求体响应体字段，所以直接复制原始byte[]，序列化速度实测提升20%左右
 * 如果要等fastjson2的话，那就等 fastjson2的issue 3889看看是否有新的办法
 * 如果要等jackson的话，那就等 jackson-core的issue 914解决了之后直接把各种中间字段拷贝原始byte[] 如果还是不行，未来考虑转msgpack格式，不再使用JSON
 *
 * @author spike.wang
 * @ClassName RawBytesWithRange.java
 * @createTime 2025/12/2 20:20:00
 */
@Data
public class RawBytesField implements Serializable {

  public static final RawBytesField EMPTY = new RawBytesField(new byte[0], 0, 0);

  private byte[] bytes;

  private int start;

  private int end;

  public RawBytesField(byte[] bytes, int start, int end) {
    this.bytes = bytes;
    this.start = start;
    this.end = end;
  }

  public byte[] getRangeBytes() {
    return Arrays.copyOfRange(bytes, start, end);
  }


  public String getStringFromJsonRawBytes() {
    byte[] jsonRawBytes = this.getRangeBytes();
    byte[] jsonBytesWithQuote = new byte[jsonRawBytes.length + 2];
    jsonBytesWithQuote[0] = '"';
    System.arraycopy(jsonRawBytes, 0, jsonBytesWithQuote, 1, jsonRawBytes.length);
    jsonBytesWithQuote[jsonBytesWithQuote.length - 1] = '"';

    return JacksonUtil.readJsonBytes(jsonBytesWithQuote, String.class);
  }

}
