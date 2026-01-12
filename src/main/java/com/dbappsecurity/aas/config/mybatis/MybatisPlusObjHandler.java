package com.dbappsecurity.aas.config.mybatis;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import java.time.LocalDateTime;
import java.util.function.Supplier;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.reflection.MetaObject;

/**
 * MyBatis Plus保存对象时各种字段自动填充处理
 *
 * @author spike.wang
 * @ClassName MybatisPlusObjHandler.java
 * @createTime 2022/4/22 14:48:00
 */
@Slf4j
public class MybatisPlusObjHandler implements MetaObjectHandler {


  /**
   * 通用字段：创建时间
   */
  private static final String CREATE_TIME = "createTime";

  /**
   * 通用字段：修改时间
   */
  private static final String UPDATE_TIME = "updateTime";



  @Override
  public void insertFill(MetaObject metaObject) {

    LocalDateTime now = LocalDateTime.now();
    try {
      if (this.getFieldValByName(CREATE_TIME, metaObject) == null) {
        this.strictInsertFill(metaObject, CREATE_TIME, LocalDateTime.class, now);
      }
    } catch (Exception e) {
      log.warn("mybatis set create time error. ", e);
    }
    try {
      if (this.getFieldValByName(UPDATE_TIME, metaObject) == null) {
        this.strictInsertFill(metaObject, UPDATE_TIME, LocalDateTime.class, now);
      }
    } catch (Exception e) {
      log.warn("mybatis set update time error.", e);
    }
  }

  @Override
  public void updateFill(MetaObject metaObject) {
    try {
      this.strictUpdateFill(metaObject, UPDATE_TIME, LocalDateTime.class, LocalDateTime.now());
    } catch (Exception e) {
      log.warn("mybatis set update time error.", e);
    }
  }


  @Override
  public MetaObjectHandler strictFillStrategy(MetaObject metaObject, String fieldName, Supplier<?> fieldVal) {
    //覆盖默认的填充策略，即使对象中已有值，依然填充，解决update_time有值时无法自动更新的问题
    try {
      Object obj = fieldVal.get();
      if (obj != null) {
        metaObject.setValue(fieldName, obj);
      }
    } catch (Exception e) {
      log.warn("mybatis 更新自动填充字段失败", e);
    }

    return this;
  }
}
