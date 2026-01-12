package com.dbappsecurity.aas.module.system.config.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ReflectUtil;
import cn.hutool.crypto.SmUtil;
import cn.hutool.crypto.symmetric.SM4;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.config.UserConfigDataConfig;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.exception.ServiceException;
import com.dbappsecurity.aas.module.system.config.annotation.SystemConfigField;
import com.dbappsecurity.aas.module.system.config.entity.SystemConfig;
import com.dbappsecurity.aas.module.system.config.mapper.SystemConfigMapper;
import java.beans.PropertyDescriptor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Base64;
import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

/**
 * 系统配置 服务类
 *
 * @author spike.wang
 * @createTime 2022/06/07 13:57:00
 */
@Slf4j
@Service
public class SystemConfigService extends ServiceImpl<SystemConfigMapper, SystemConfig> {


  /**
   * 系统配置bean缓存名称
   */
  public static final String CACHE_NAME_SYSTEM_CONFIG_BEAN = "CACHE-NAME-SYSTEM-CONFIG-BEAN";

  /**
   * 用户配置数据处理配置
   */
  private final UserConfigDataConfig userConfigDataConfig;

  public SystemConfigService(AppConfig appConfig) {
    this.userConfigDataConfig = appConfig.getUserConfigData();
  }


  /**
   * 根据配置组和配置key获取配置项
   *
   * @param configGroup 配置组
   * @param configKey   配置key
   *
   * @return com.dbappsecurity.aas.module.test.entity.SystemConfig 配置项
   *
   * @throws ServiceException 配置项不存在
   * @author spike.wang
   * @date 2022/6/7 15:21
   */
  public SystemConfig getConfig(String configGroup, String configKey) {
    QueryWrapper<SystemConfig> queryWrapper = new QueryWrapper<>();
    queryWrapper.eq(SystemConfig.SYSTEM_CONFIG_GROUP, configGroup)
        .eq(SystemConfig.SYSTEM_CONFIG_KEY, configKey);

    SystemConfig systemConfig = this.getOne(queryWrapper, false);
    if (systemConfig == null) {
      //系统配置表没有新增的逻辑，都是内置的，如果不存在此条目，则说明内置数据初始化失败
      log.warn("配置组：{}，配置key：{}不存在", configGroup, configKey);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.CONFIG_NOT_EXISTS);
    }

    return systemConfig;
  }


  /**
   * 根据配置组和配置key获取配置值
   *
   * @param configGroup 配置组
   * @param configKey   配置key
   *
   * @return java.lang.String 配置值，根据业务不同，可能会有空值
   *
   * @author spike.wang
   * @date 2022/6/7 15:21
   */
  public String getConfigValue(String configGroup, String configKey) {
    return this.getConfig(configGroup, configKey).getSystemConfigValue();
  }

  /**
   * 根据配置组和配置key获取配置的默认值
   *
   * @param configGroup 配置组
   * @param configKey   配置key
   *
   * @return java.lang.String 配置默认值，根据业务不同，可能会有空值
   *
   * @author spike.wang
   * @date 2022/7/21 16:24
   */
  public String getConfigDefaultValue(String configGroup, String configKey) {
    return this.getConfig(configGroup, configKey).getSystemConfigDefaultValue();
  }


  /**
   * 列出此配置组中的全部配置条目
   *
   * @param configGroup 配置组
   *
   * @return java.util.List<com.dbappsecurity.aas.module.test.entity.SystemConfig> 此配置组中的全部配置条目
   *
   * @author spike.wang
   * @date 2022/6/7 15:26
   */
  public List<SystemConfig> listGroup(String configGroup) {
    QueryWrapper<SystemConfig> queryWrapper = new QueryWrapper<>();
    queryWrapper.eq(SystemConfig.SYSTEM_CONFIG_GROUP, configGroup);

    List<SystemConfig> systemConfigList = this.list(queryWrapper);
    if (CollUtil.isEmpty(systemConfigList)) {
      //系统配置表没有新增的逻辑，都是内置的，如果不存在此条目，则说明内置数据初始化失败
      log.warn("配置组：{}不存在", configGroup);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.CONFIG_NOT_EXISTS);
    }

    return systemConfigList;
  }

  /**
   * 更新配置值
   *
   * @param configGroup 配置组
   * @param configKey   配置key
   * @param configValue 配置值
   *
   * @return com.dbappsecurity.aas.module.test.entity.SystemConfig 更新后的系统配置项
   *
   * @throws ServiceException 配置项不存在
   * @author spike.wang
   * @date 2022/6/7 15:53
   */
  public SystemConfig updateConfig(String configGroup, String configKey, String configValue) {
    SystemConfig systemConfig = this.getConfig(configGroup, configKey);
    systemConfig.setSystemConfigValue(configValue);
    log.info("正在把配置组 {} 中配置key {} 的配置值修改为{}", configGroup, configKey, configValue);
    this.updateById(systemConfig);

    return systemConfig;
  }

  /**
   * 获取系统配置并自动封装到bean中
   *
   * @param beanClass 系统配置涉及类的class，字段中必须有@SystemConfigField注解
   *
   * @return T 封装后的bean实例
   *
   * @author spike.wang
   * @date 2022/6/8 13:52
   */
  public <T> T getConfigBean(Class<T> beanClass) {
    //把class实例化成bean实例，这里也可以改为外界直接传入实例
    T bean = BeanUtils.instantiateClass(beanClass);

    return this.refreshConfigBean(bean);
  }

  /**
   * 获取系统配置并刷新到bean中
   *
   * @param bean 系统配置涉及类的实例，字段中必须有@SystemConfigField注解
   *
   * @return T 填充后的bean实例
   *
   * @author spike.wang
   * @date 2024/1/24 10:45
   */
  public <T> T refreshConfigBean(T bean) {
    this.scanBeanSystemConfigFields(bean.getClass(), (propertyDescriptor, systemConfigField) -> {
      String configGroup = systemConfigField.group();
      String configKey = systemConfigField.key();
      boolean queryDefaultValue = systemConfigField.queryDefaultValue();
      String configValue;
      if (queryDefaultValue) {
        configValue = this.getConfigDefaultValue(configGroup, configKey);
      } else {
        configValue = this.getConfigValue(configGroup, configKey);
      }
      if (systemConfigField.encrypt() && CharSequenceUtil.isNotEmpty(configValue)) {
        //加密的配置项，读取时自动解密成明文
        configValue = this.decryptValue(configValue);
      }
      Method writeMethod = propertyDescriptor.getWriteMethod();
      if (writeMethod != null) {
        ReflectUtil.invoke(bean, writeMethod, configValue);
      }
    });

    return bean;
  }

  /**
   * 根据系统配置的bean更新系统配置表
   *
   * @param bean 系统配置封装的bean
   *
   * @return 入库后的系统配置封装的bean（无变化）
   *
   * @author spike.wang
   * @date 2022/6/8 14:24
   */
  @Transactional(rollbackFor = Exception.class)
  public <T> T updateByConfigBean(T bean) {
    Class<?> beanClass = bean.getClass();

    this.scanBeanSystemConfigFields(beanClass, (propertyDescriptor, systemConfigField) -> {
      boolean readonly = systemConfigField.readonly();
      boolean queryDefaultValue = systemConfigField.queryDefaultValue();
      if (readonly || queryDefaultValue) {
        //只读的系统配置不做更新，取配置默认值的系统配置也不做更新
        return;
      }
      Method readMethod = propertyDescriptor.getReadMethod();
      if (readMethod != null) {
        Object readValueObj = ReflectUtil.invoke(bean, readMethod);
        boolean ignoreNull = systemConfigField.ignoreNullUpdate();
        if (readValueObj == null && ignoreNull) {
          //如果此配置项标注了忽略null值，则当字段值为null时就不再更新数据
          return;
        }
        String configValue = Objects.toString(readValueObj, null);
        if (systemConfigField.encrypt() && CharSequenceUtil.isNotEmpty(configValue)) {
          //加密的配置项，入库时自动加密成密文
          configValue = this.encryptValue(configValue);
        }
        String configGroup = systemConfigField.group();
        String configKey = systemConfigField.key();
        this.updateConfig(configGroup, configKey, configValue);
      }
    });

    return bean;
  }

  /**
   * 重置系统配置的bean对应的系统配置数据
   *
   * @param beanClass 系统配置涉及类的class，字段中必须有@SystemConfigField注解
   *
   * @return T 重置后的bean实例
   *
   * @author spike.wang
   * @date 2022/7/24 23:07
   */
  @Transactional(rollbackFor = Exception.class)
  public <T> T resetConfigBean(Class<T> beanClass) {
    this.scanBeanSystemConfigFields(beanClass, ((propertyDescriptor, systemConfigField) -> {
      boolean readonly = systemConfigField.readonly();
      boolean queryDefaultValue = systemConfigField.queryDefaultValue();
      if (readonly || queryDefaultValue) {
        //只读的系统配置不做重置，取配置默认值的系统配置也不做重置
        return;
      }

      String group = systemConfigField.group();
      String key = systemConfigField.key();
      this.restoreConfig(group, key);
    }));

    return this.getConfigBean(beanClass);
  }


  /**
   * 扫描并处理系统配置bean中的字段
   *
   * @param beanClass        实例的class
   * @param propertyConsumer 字段属性消费者，消费者两个入参分别为：被@SystemConfigField修饰的字段的描述符，@SystemConfigField注解实例
   *
   * @author spike.wang
   * @date 2022/6/8 14:29
   */
  private <T> void scanBeanSystemConfigFields(Class<T> beanClass,
      BiConsumer<PropertyDescriptor, SystemConfigField> propertyConsumer) {
    //class中的全部字段列表
    Field[] fields = ReflectUtil.getFields(beanClass);
    //是否扫到了被@SystemConfigField修饰的字段
    boolean hasConfigField = false;

    for (Field field : fields) {
      SystemConfigField systemConfigField = AnnotationUtils.findAnnotation(field, SystemConfigField.class);
      if (systemConfigField != null) {
        hasConfigField = true;
        String fieldName = field.getName();
        PropertyDescriptor propertyDescriptor = BeanUtils.getPropertyDescriptor(beanClass, fieldName);
        if (propertyDescriptor != null) {
          propertyConsumer.accept(propertyDescriptor, systemConfigField);
        }
      }
    }

    if (!hasConfigField) {
      throw new IllegalArgumentException("系统配置自动封装的class【" + beanClass.getName() + "】中没有被@SystemConfigField注解修饰的字段");
    }
  }

  /**
   * 重置还原配置组
   *
   * @param configGroup 配置组
   *
   * @return void
   *
   * @author ning.liu
   * @date 2022/7/13 12:15
   */
  @Transactional(rollbackFor = Exception.class)
  public void restoreConfig(String configGroup) {
    Assert.hasText(configGroup, "配置组不能为空！");
    baseMapper.restoreConfig(configGroup);
  }

  /**
   * 重置还原配置项
   *
   * @param configGroup 配置组
   * @param configKey   配置key
   *
   * @return void
   *
   * @author ning.liu
   * @date 2022/7/13 12:14
   */
  @Transactional(rollbackFor = Exception.class)
  public void restoreConfig(String configGroup, String configKey) {
    Assert.hasText(configGroup, "配置组不能为空！");
    Assert.hasText(configKey, "配置key不能为空！");
    baseMapper.restoreConfig(configGroup, configKey);
  }

  /**
   * 加密配置数据
   *
   * @param plainText 配置值明文
   *
   * @return java.lang.String 加密后的配置值密文
   *
   * @author spike.wang
   * @date 2022/8/9 14:33
   */
  public String encryptValue(String plainText) {
    String smKey = this.userConfigDataConfig.getSmKey();
    byte[] keyBytes = Base64.getDecoder().decode(smKey);
    SM4 sm4 = SmUtil.sm4(keyBytes);

    return sm4.encryptBase64(plainText);
  }

  /**
   * 解密配置数据
   *
   * @param ciphertext 配置值密文
   *
   * @return java.lang.String 解密后的配置值明文
   *
   * @author spike.wang
   * @date 2022/8/9 14:34
   */
  public String decryptValue(String ciphertext) {
    String smKey = this.userConfigDataConfig.getSmKey();
    byte[] keyBytes = Base64.getDecoder().decode(smKey);
    SM4 sm4 = SmUtil.sm4(keyBytes);

    //配置值明文
    String plainText;
    //对配置进行解密，解密失败时直接把密文当做明文。实现的效果：如果现场要人工运维，则直接往数据库中写明文配置，代码也能读取成功
    try {
      plainText = sm4.decryptStr(ciphertext);
    } catch (Exception e) {
      if (log.isDebugEnabled()) {
        log.debug("系统配置值解密失败，直接使用数据库中的值作为配置明文", e);
      } else {
        //不把配置值原文打出来，因为此配置项一定是敏感信息，日志中要尽量减少敏感信息的打印
        //不把配置项名称打出来，因为这里为了一个很少才会出现的日志而加一个入参不值得
        log.info("系统配置值解密失败，直接使用数据库中的值作为配置明文");
      }
      plainText = ciphertext;
    }

    return plainText;
  }

  /**
   * 应用定义每次修改成功后，appDefinitionSteps的值增1
   *
   * @return int 修改结果
   * @throws
   * @author dylan.zhang1
   * @date 2025/7/11 14:41
   */
  @Transactional(rollbackFor = Exception.class)
  public int incrementAppDefinitionSteps() {
    return baseMapper.incrementAppDefinitionSteps();
  }

}
