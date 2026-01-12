package com.dbappsecurity.aas.module.resources.collect.api;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicIntegerArray;
import java.util.function.Supplier;
import java.util.stream.IntStream;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

/**
 * 简易对象池实现，为了API匹配过程中减少对象分配（不使用commons-pool2是因为borrow时会创建Instant对象）
 *
 * @author spike.wang
 * @ClassName ObjPool.java
 * @createTime 2025/10/28 19:53:00
 */
@Slf4j
public class ObjPool<T> {

  /**
   * 对象池
   */
  private final List<PooledObject<T>> objects;

  /**
   * 租借状态数组，数组长度等于对象池长度，数组中的每一位只有0和1两种状态，0代表未租借，1代表已租借
   */
  private final AtomicIntegerArray borrowStateArray;

  /**
   * 对象池大小
   */
  private final int poolSize;

  /**
   * 空闲的索引的指针，值为当前空闲的对象的索引
   */
  private final AtomicInteger freeIndex;

  /**
   * 最大尝试次数，避免死循环
   */
  @Setter
  private int maxTryTimes;


  public ObjPool(Supplier<T> objectSupplier, int poolSize) {
    this.objects = IntStream.range(0, poolSize)
        .mapToObj(i -> new PooledObject<>(objectSupplier.get(), i))
        .toList();
    this.borrowStateArray = new AtomicIntegerArray(poolSize);
    this.poolSize = poolSize;
    this.freeIndex = new AtomicInteger(0);
    // 取对象时，默认最大循环10圈，超过10圈则放弃。除非消费线程数量大于对象池大小，否则不可能所有的对象全都借出去。消费线程只会持有一个对象
    this.maxTryTimes = poolSize * 10;
  }


  /**
   * 租借对象。内部会持续查找空闲的对象，如果尝试次数超过上限，则返回null。此方法正常调用中不会在堆上分配任何对象，在高频调用场景下不会产生垃圾
   *
   * @return com.dbappsecurity.aas.module.resources.collect.api.ObjPool.PooledObject<T> 池化的对象
   *
   * @author spike.wang
   * @date 2025/10/28 23:24
   */
  public PooledObject<T> borrowObject() {
    for (int retryTimes = 0; retryTimes < this.maxTryTimes; retryTimes++) {
      // 获取当前空闲的索引，并给此索引加1
      // 乐观情况下期望此索引的值直接命中空闲的对象，加1之后的对象不一定是空闲，但本次循环之后当前索引值一定不是空闲
      int i = this.freeIndex.getAndIncrement();
      // freeIndex是累加的，所以可能大于对象池长度，此处取模修正，让其指回对象池的索引
      i = i % this.poolSize;
      if (this.borrowStateArray.compareAndSet(i, 0, 1)) {
        // 更新成功，确实是空闲的对象。此时freeIndex也已经指向了下一个对象的索引
        return this.objects.get(i);
      }
      // 不是空闲的对象，说明有其他线程抢占了此对象，由于freeIndex已经加1指向了下一个位置，所以直接进入下一次循环
    }

    log.warn("对象池{}重试次数超过{}次，已放弃", this.objects.getFirst().get().getClass(), this.maxTryTimes);
    return null;
  }


  /**
   * 归还对象
   *
   * @param pooledObject 池化的对象
   *
   * @author spike.wang
   * @date 2025/10/28 23:27
   */
  public void returnObject(PooledObject<T> pooledObject) {
    int index = pooledObject.getIndex();
    // 此位置标记为没有借出
    this.borrowStateArray.set(index, 0);
    // 直接把空闲指针指向当前空闲对象的索引
    this.freeIndex.set(index);
  }


  public static class PooledObject<U> {

    private final U object;

    @Getter
    private final int index;


    public PooledObject(U object, int index) {
      this.object = object;
      this.index = index;
    }


    public U get() {
      return this.object;
    }

  }


}
