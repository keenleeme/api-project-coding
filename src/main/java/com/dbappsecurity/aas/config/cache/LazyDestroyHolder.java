package com.dbappsecurity.aas.config.cache;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;
import lombok.ToString;
import lombok.extern.slf4j.Slf4j;

/**
 * 延迟销毁的对象，调用销毁方法之后，当对象失去全部引用时会自动销毁
 * （从Netty的AbstractReferenceCounted改造而来）
 *
 * TODO 待把相关缓存改成使用Cleaner，不再使用此处的过期回调，让缓存管理器交给Spring默认配置，且让对应的缓存自己管理自己的清理
 * @author spike.wang
 * @version 1.0.0
 */
@Slf4j
@ToString(onlyExplicitlyIncluded = true)
public class LazyDestroyHolder<T> {


  /**
   * 引用已删除的标志：计数器的值设为-1
   */
  private static final long REF_DESTROYED = -1L;

  /**
   * 对象引用计数器，记录当前有多少处引用了此对象
   */
  private final AtomicLong refCounter;

  /**
   * 外界是否已经调用了销毁方法，如果调用了，则在此对象失去所有引用后执行清理方法
   */
  private final AtomicBoolean destroyCalled;

  /**
   * 被引用的对象
   */
  @ToString.Include
  private T refObj;

  /**
   * 对象销毁时的清理器，用于在对象标记为销毁并且失去引用后的清理工作
   */
  private Consumer<T> destroyCleaner;


  public LazyDestroyHolder(T refObj, Consumer<T> destroyCleaner) {
    this.refObj = refObj;
    this.destroyCleaner = destroyCleaner;
    this.refCounter = new AtomicLong(0L);
    this.destroyCalled = new AtomicBoolean(false);
  }


  /**
   * 获取引用对象。如果返回null则说明此对象已经被销毁，当前实例不应该再次使用。外界应再次尝试再次获取本对象。
   *
   * <br>
   *
   * <b>如果外界获取引用对象成功，则在使用完毕后必须调用{@link #release()}方法标记此对象已使用完毕。</b>
   *
   * @return T 被引用的对象。如果为null，则说明此对象已被销毁，不应该再次使用
   *
   * @author spike.wang
   * @date 2021/11/4 15:33
   */
  public T retain() {
    if (this.destroyCalled.get()) {
      //外界已经发了销毁指令，当前类直接认为失去引用
      return null;
    }
    //开始计算引用数量，如果计数器已有的值被标记为已释放（-1），则计数器不再增加，保持释放状态标记
    long refCount = refCounter.accumulateAndGet(1L, (prev, x) -> prev < 0 ? prev : prev + x);

    //引用数量当前是已销毁的标记，则认为不应该返回任何引用
    return refCount == REF_DESTROYED ? null : refObj;
  }


  /**
   * 释放当前引用对象。在使用{@link #retain()}方法获取对象并且使用完毕后，必须调用此方法把对象标记为使用完毕。
   *
   * @author spike.wang
   * @date 2021/11/4 15:43
   */
  public void release() {
    long refCount = this.refCounter.decrementAndGet();
    if (refCount == 0 && this.destroyCalled.get() && this.tryMarkDestroyed()) {
      callDestroyCleaner();
    }
  }


  /**
   * 把对象标记为销毁。当此对象失去所有引用后，会调用销毁清理器去做对象的最后的清理工作。
   *
   * 注意：当前方法调用后，不一定立即执行清理器，而是等对象失去所有引用后才执行清理器。
   *
   * @author spike.wang
   * @date 2021/11/4 15:45
   */
  public void destroy() {
    this.destroyCalled.set(true);
    if (this.tryMarkDestroyed()) {
      this.callDestroyCleaner();
    }
  }

  /**
   * 尝试把引用计数标记为已销毁。如果对象已失去引用，则标记成功，否则标记失败
   *
   * @return boolean true - 标记为已销毁成功。false - 标记已销毁失败
   *
   * @author spike.wang
   * @date 2021/11/4 15:58
   */
  private boolean tryMarkDestroyed() {
    return this.refCounter.compareAndSet(0L, REF_DESTROYED);
  }


  /**
   * 调用对象销毁的清理器，执行清理操作
   *
   * @author spike.wang
   * @date 2021/11/4 15:59
   */
  private void callDestroyCleaner() {
    if (this.destroyCleaner != null) {
      this.destroyCleaner.accept(this.refObj);
    }
    log.info("已清理资源：{}", this.refObj);
    this.refObj = null;
  }

}
