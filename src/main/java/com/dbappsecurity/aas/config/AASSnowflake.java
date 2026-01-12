package com.dbappsecurity.aas.config;

import cn.hutool.core.lang.Snowflake;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 改造后的雪花算法，此算法扩展自{@link cn.hutool.core.lang.Snowflake}。<br/>
 * <b>注意：此算法生成出来的ID无法保证单调递增，因为此算法不会因时钟回拨而拒绝生成ID。</b><br/>
 * 扩展点：
 * <ol>
 * <li>原来的雪花算法使用的workerId和datacenterId作为各个实例的区分，每个都是最大32，这里使用8位的节点实例ID作为实例的区分，最大255，超出则从0开始循环。
 *           保留2位的时钟回拨计数器用于处理时钟回拨的情况，如果时钟回拨，则此计数器+1，达到最大值3之后则从0开始循环。</li>
 * <li>原来的雪花算法在时钟回拨时会报错，因为可能生成重复的ID，这里在时钟回拨时不报错，让时钟回拨计数器递增（如果超出3则循环），尽量减少重复ID的生成
 *          （理论上，如果时钟回拨的很频繁且回拨的跨度长，依然会生成重复的ID。暂不考虑此情况，以可用性优先）。</li>
 * </ol>
 *
 * <p>
 * 生成出的ID结构如下：
 * <pre>
 *  0                    -  0000000000 0000000000 0000000000 0000000000 0                                                      -  00000000           -  00             -  000000000000
 * 【数字符号位（0为正）】 - 【从2010-11-04 01:42:54 GMT（推特的雪花算法开始时间）至今的毫秒数（41位，可用到2080-07-10 17:30:30 GMT）】 - 【当前机器的实例ID】 - 【时钟回拨计数器】 - 【同一个毫秒内的递增序列】
 * </pre>
 * </p>
 *
 * @author spike.wang
 * @version 1.0.0
 * @ClassName AASSnowflake.java
 * @createTime 2020/4/28 18:13:00
 */
@Slf4j
public class AASSnowflake extends Snowflake {

  /**
   * 推特规定的时间戳起点：2010-11-04 01:42:54 GMT
   */
  private static final long TWEPOCH = 1288834974657L;
  /**
   * 实例ID的位数
   */
  private static final long INSTANCE_ID_BITS = 8L;
  /**
   * 时钟回拨预留计数器位数
   */
  private static final long CLOCK_BACKWARDS_SEQUENCE_ID_BITS = 2L;
  /**
   * 最大的节点实例ID
   */
  private static final long MAX_INSTANCE_ID = ~(-1L << INSTANCE_ID_BITS);// 255
  /**
   * 时钟回拨预留计数器最大值
   */
  private static final long MAX_CLOCK_BACKWARDS_SEQUENCE = ~(-1L << CLOCK_BACKWARDS_SEQUENCE_ID_BITS);// 3
  /**
   * 序列位的长度
   */
  private static final long SEQUENCE_BITS = 12L;
  /**
   * 实例ID左移位数
   */
  private static final long INSTANCE_ID_SHIFT = SEQUENCE_BITS;// 12
  /**
   * 时钟回拨计数器的左移位数
   */
  private static final long CLOCK_BACKWARDS_SEQUENCE_ID_SHIFT = SEQUENCE_BITS + CLOCK_BACKWARDS_SEQUENCE_ID_BITS;// 14
  /**
   * 时间戳的左移位数
   */
  private static final long TIMESTAMP_LEFT_SHIFT =
      SEQUENCE_BITS + INSTANCE_ID_BITS + CLOCK_BACKWARDS_SEQUENCE_ID_BITS;// 38
  /**
   * 序列位的掩码
   */
  private static final long SEQUENCE_MASK = ~(-1L << SEQUENCE_BITS);// 4095

  /**
   * 节点实例ID
   */
  private long instanceId;

  /**
   * 时钟回拨预留计数器
   */
  private long clockBackwardsSequence = 0L;

  /**
   * 同一时间戳中的序列
   */
  private long sequence = 0L;

  /**
   * 上次生成ID时的时间戳
   */
  private long lastTimestamp = -1L;

  private Lock lock = new ReentrantLock();

  /**
   * 使用节点实例ID构建雪花算法
   *
   * @param instanceId 节点实例ID
   *
   * @author spike.wang
   * @date 2020/4/29 14:42
   */
  public AASSnowflake(int instanceId) {
    //AASSnowflake是Snowflake的子类，子类构造时必须调用父类的构造方法，
    //Snowflake没有无参构造，因此这里使用workerId 0 和datacenterId 0构造父类，但实际未使用
    super(0, 0);
    if (instanceId < 0) {
      //负数无法还原，且移位之后和正数可能会有重复
      throw new IllegalArgumentException("instanceId不能为负数，当前为" + instanceId);
    }
    //节点实例ID最大255，超过255后则从0开始
    this.instanceId = instanceId % (MAX_INSTANCE_ID + 1);
  }


  /**
   * 生成下一个ID
   *
   * @return long 根据算法生成出来的下一个ID
   *
   * @author spike.wang
   * @date 2020/4/28 21:16
   */
  @Override
  public long nextId() {
    lock.lock();
    try {
      //获取当前时间戳
      long currentTimestamp = getCurrentTime();
      if (currentTimestamp > lastTimestamp) {
        //当前时间戳比上次的时间戳新，则重置单个时间戳的递增序列
        sequence = 0L;
      } else if (currentTimestamp == lastTimestamp) {
        //上次生成ID时和现在生成的ID是同一毫秒，把单个时间戳内的序列位递增，序列范围0~4095，即同一毫秒内最多能生成4096个不同的ID
        long lastSequence = sequence;
        //序列只取12位bit，因此这里把递增后的序列与0xFFF进行与运算，如果发现运算结果比上次的序列小，则说明12bit已经循环了一圈了，此时休眠等待下个毫秒到来
        sequence = (sequence + 1) & SEQUENCE_MASK;
        if (sequence < lastSequence) {
          currentTimestamp = loopTilNextMillis(lastTimestamp);
          sequence = 0L;
        }
      } else {
        //当前时间戳比上次时间戳旧，说明时钟被回拨，此时走时钟回拨逻辑：时钟回拨计数器+1，重置sequence序列
        increaseClockBackwardsSequence();
      }

      //保存下来当前的时间戳
      lastTimestamp = currentTimestamp;

      //根据时间戳、节点实例ID、时钟回拨计数器、同一时间戳内序列，生成ID
      //ID的二进制每一位为：符号位（1位）、当前时间戳与雪花算法开始时间戳之差、节点实例ID、时钟回拨计数器、同一时间戳内递增序列。
      //详细结构查看类开头的注释
      return ((currentTimestamp - TWEPOCH) << TIMESTAMP_LEFT_SHIFT) | (instanceId << INSTANCE_ID_SHIFT) | (
          clockBackwardsSequence
              << CLOCK_BACKWARDS_SEQUENCE_ID_SHIFT) | sequence;
    } finally {
      lock.unlock();
    }
  }


  /**
   * 循环等待下一个毫秒
   *
   * @param lastTimestamp 上一个时间戳
   *
   * @return long 循环完成后的时间戳
   *
   * @author spike.wang
   * @date 2020/4/28 21:20
   */
  private long loopTilNextMillis(long lastTimestamp) {
    //新生成的时间戳
    long newTimestamp = getCurrentTime();
    //如果新生成的时间戳和上一个时间戳依然相同则循环（hutool的Snowflake这里写的<=，在时钟倒退的情况下可能会循环很久，这里改为=，这样即使时间倒退，也不会一直循环）
    while (newTimestamp == lastTimestamp) {
      //这里不使用休眠，而使用busy wait，是因为要等待的时间小于1ms，小于操作系统处理线程休眠的耗时。因此虽然这里可能循环几十万次，但时间开销比休眠要小
      newTimestamp = getCurrentTime();
    }
    //此时跳出了循环，说明当前时间戳已经发生改变。如果发现新生成的时间戳相对上一个时间戳发生了时间倒退，则处理时间倒退逻辑
    if (newTimestamp < lastTimestamp) {
      increaseClockBackwardsSequence();
    }
    return newTimestamp;
  }

  /**
   * 递增时钟回拨计数器，如果序列达到最大值，则从0开始循环。注意，此方法本身线程不安全，由上层调用保证线程安全
   *
   * @author spike.wang
   * @date 2020/4/29 9:08
   */
  private void increaseClockBackwardsSequence() {
    // 如果时钟回拨。就把时钟回拨计数器+1，如果序列大于了MAX_CLOCK_BACKWARDS_SEQUENCE，则从0开始
    clockBackwardsSequence = (clockBackwardsSequence + 1) % (MAX_CLOCK_BACKWARDS_SEQUENCE + 1);
    // 时钟回拨计数器+1后，把同毫秒的序列重置
    sequence = 0L;
    log.warn("发现时钟回拨，雪花算法已递增时钟回拨计数器，当前值{}", clockBackwardsSequence);
  }


  /**
   * 获取当前时间的时间戳
   *
   * @return long 当前时间的时间戳
   *
   * @author spike.wang
   * @date 2020/4/29 9:03
   */
  private long getCurrentTime() {
    return System.currentTimeMillis();
  }


  /**
   * 根据Snowflake的ID，获取审计节点的实例ID
   *
   * @param id snowflake算法生成的id
   *
   * @return 所属审计节点的实例ID
   */
  public long getInstanceId(long id) {
    return id >> INSTANCE_ID_SHIFT & ~(-1L << INSTANCE_ID_BITS);
  }

  /**
   * 根据Snowflake的ID，获取时钟回拨的计数器
   *
   * @param id snowflake算法生成的id
   *
   * @return 生成此ID时的时钟回拨的计数器
   */
  public long getClockBackwardsSequence(long id) {
    return id >> CLOCK_BACKWARDS_SEQUENCE_ID_SHIFT & ~(-1L << CLOCK_BACKWARDS_SEQUENCE_ID_BITS);
  }


  @Override
  public long getWorkerId(long id) {
    throw new UnsupportedOperationException("数审的Snowflake已不使用WorkerId");
  }

  @Override
  public long getDataCenterId(long id) {
    throw new UnsupportedOperationException("数审的Snowflake已不使用DataCenterId");
  }
}
