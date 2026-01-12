package com.dbappsecurity.aas.module.hengnao.task;

import com.dbappsecurity.aas.module.hengnao.entity.HengnaoDbConfig;
import com.dbappsecurity.aas.module.hengnao.service.HengnaoService;
import io.netty.util.concurrent.DefaultThreadFactory;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import lombok.Getter;
import org.springframework.stereotype.Component;

/**
 * 信号量工具类
 *
 * @author zhen.li
 * @ClassName SemaphoreUtil.java
 * @createTime 2024/7/4 11:37:00
 */
@Getter
@Component
public class SemaphoreUtil {

  private final Semaphore semaphore;
  private final ThreadPoolExecutor threadPoolExecutor;

  public SemaphoreUtil(HengnaoService hengnaoService) {
    // 将API资源与脆弱性风险接口调用，保证风险入库流程不会因资源占用被阻塞
    // 最大连接数为数据库配置，默认值为5，只能数据库配置，配置时要保证 >= 2
    HengnaoDbConfig hengnaoDbConfig = hengnaoService.getHengnaoDbConfig();
    Integer maxConnectCount = hengnaoDbConfig.getMaxConnectCount();
    this.semaphore = new Semaphore(maxConnectCount);
    this.threadPoolExecutor = new ThreadPoolExecutor(maxConnectCount, maxConnectCount, 0, TimeUnit.SECONDS, new LinkedBlockingQueue<>(),
        new DefaultThreadFactory("hengnao-job-thread-pool"));
  }

}
