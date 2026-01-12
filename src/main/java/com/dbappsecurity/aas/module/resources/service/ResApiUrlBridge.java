package com.dbappsecurity.aas.module.resources.service;

import cn.hutool.extra.spring.SpringUtil;
import com.dbappsecurity.aas.module.resources.collect.api.ResApiIncrement;
import com.dbappsecurity.aas.module.resources.collect.api.ResApiIncrementCache;
import com.dbappsecurity.aas.module.resources.collect.url.ResUrlIncrement;
import com.dbappsecurity.aas.module.resources.collect.url.ResUrlIncrementPersistService;
import com.google.common.base.Suppliers;
import java.util.function.Supplier;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * API资源URL资源入库转换桥接，用于两边互转。此类的中的服务是手动懒加载，用于避免循环依赖
 *
 * @author spike.wang
 * @ClassName ResApiUrlBridge.java
 * @createTime 2024/3/11 11:46:00
 */
@Slf4j
@Service
public class ResApiUrlBridge {


  private final Supplier<ResApiIncrementCache> resApiIncrementCacheSupplier;


  private final Supplier<ResUrlIncrementPersistService> resUrlIncrementPersistServiceSupplier;


  public ResApiUrlBridge() {
    this.resApiIncrementCacheSupplier = Suppliers.memoize(() -> SpringUtil.getBean(ResApiIncrementCache.class));
    this.resUrlIncrementPersistServiceSupplier = Suppliers.memoize(
        () -> SpringUtil.getBean(ResUrlIncrementPersistService.class));
  }

  /**
   * 把API缓存入库到URL中
   *
   * @param resApiIncrement API缓存
   * @param urlId           对应的URL ID
   *
   * @return boolean true - 入库成功，false - 入库出现意外，可能需重试
   *
   * @author spike.wang
   * @date 2024/3/13 11:50
   */
  public boolean persistApiToUrl(ResApiIncrement resApiIncrement, Long urlId) {
    ResUrlIncrement resUrlIncrement = resApiIncrement.toResUrlIncrement(urlId);

    return this.resUrlIncrementPersistServiceSupplier.get().persistResUrlIncrement(resUrlIncrement);
  }

  /**
   * 把URL缓存入库到API中
   *
   * @param resUrlIncrement URL缓存
   * @param apiId           对应的API ID
   *
   * @return boolean true - 入库成功，false - 入库出现意外，可能需要重试
   *
   * @author spike.wang
   * @date 2024/3/13 11:50
   */
  public boolean persistUrlToApi(ResUrlIncrement resUrlIncrement, Long apiId) {
    ResApiIncrement resApiIncrement = resUrlIncrement.toResApiIncrement(apiId);

    return this.resApiIncrementCacheSupplier.get().persistResApiIncrement(resApiIncrement);
  }


}
