package com.dbappsecurity.aas.module.resources.collect.api;

import com.dbappsecurity.aas.module.resources.entity.ResApi;
import java.nio.charset.StandardCharsets;
import lombok.Getter;

/**
 * API Hash计算对象
 *
 * @author spike.wang
 * @ClassName ApiHashBuilder.java
 * @createTime 2025/10/29 1:48:00
 */
public class ApiHashBuilder {

  private static final byte[] SLASH_BYTES = "/".getBytes(StandardCharsets.UTF_8);

  private byte[] buffer;

  /**
   * 所有计算过的Hash
   */
  private long[] allHashes;

  /**
   * 当前记录到的allHashes数组索引
   */
  private int allHashIndex;

  @Getter
  private int position;

  public ApiHashBuilder() {
    this.buffer = new byte[4096];
    this.position = 0;
    // 目前一次API匹配只会产生1个不带参数的哈希值以及最多不会大于10个的带参数哈希值，这里预留20个基本够用，不够的话会随时扩容
    this.allHashes = new long[20];
  }


  public ApiHashBuilder putString(String string) {
    byte[] bytes = string.getBytes(StandardCharsets.UTF_8);

    return this.putBytes(bytes);
  }

  public ApiHashBuilder putSlash() {
    return this.putBytes(SLASH_BYTES);
  }

  public ApiHashBuilder putBytes(byte[] bytes) {
    if (this.position + bytes.length > this.buffer.length) {
      // 缓存更新之后会索引越界，需要扩容。绝大部分场景下不可能，这里只扩容需要的长度再加512就够了。一旦扩容永不缩容
      byte[] newBuffer = new byte[this.position + bytes.length + 512];
      System.arraycopy(this.buffer, 0, newBuffer, 0, this.buffer.length);
      this.buffer = newBuffer;
    }
    System.arraycopy(bytes, 0, this.buffer, this.position, bytes.length);
    this.position += bytes.length;

    return this;
  }

  public void restorePosition(int position) {
    this.position = position;
  }

  public long getHash() {
    long hash = ResApi.HASH_FUNCTION.hashBytes(this.buffer, 0, this.position);
    if (this.allHashIndex >= this.allHashes.length) {
      // 本次计算过的所有哈希已经超过了缓存数组长度，开始扩容。超过缓存长度的情况很少，每次只扩容5就够了。一次扩容，永远不会缩容
      long[] newAllHashes = new long[this.allHashes.length + 5];
      System.arraycopy(this.allHashes, 0, newAllHashes, 0, this.allHashes.length);
      this.allHashes = newAllHashes;
    }
    this.allHashes[this.allHashIndex] = hash;
    this.allHashIndex++;

    return hash;
  }


  public long[] getAllHashes() {
    long[] hashes = new long[this.allHashIndex];
    System.arraycopy(this.allHashes, 0, hashes, 0, this.allHashIndex);

    return hashes;
  }


  public void clear() {
    this.position = 0;
    this.allHashIndex = 0;
  }

  public void clearPosition() {
    this.position = 0;
  }

}
