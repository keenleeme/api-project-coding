package com.dbappsecurity.aas.module.hengnao.service;

import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.dbappsecurity.aas.event.LicenseImportEvent;
import com.dbappsecurity.aas.module.distributed.config.entity.ConfigSyncItem;
import com.dbappsecurity.aas.module.distributed.config.entity.ConfigSyncItem.TableConfig;
import com.dbappsecurity.aas.module.distributed.config.service.ConfigSyncItemService;
import com.dbappsecurity.aas.module.hengnao.entity.HengnaoDbConfig;
import com.dbappsecurity.aas.module.license.License;
import com.dbappsecurity.aas.module.license.License.LicenseUnit;
import com.dbappsecurity.aas.module.license.service.ILicenseGetService;
import com.dbappsecurity.aas.module.resources.entity.enums.EnableStatusEnum;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

/**
 * 恒脑许可读取服务
 *
 * @author spike.wang
 * @ClassName HengnaoLicenseReadService.java
 * @createTime 2025/5/21 11:02:00
 */
@Slf4j
@Service
public class HengnaoLicenseReadService {

  private final HengnaoService hengnaoService;

  private final ILicenseGetService licenseGetService;

  private final ConfigSyncItemService configSyncItemService;

  public HengnaoLicenseReadService(HengnaoService hengnaoService, ILicenseGetService licenseGetService,
      ConfigSyncItemService configSyncItemService) {
    this.hengnaoService = hengnaoService;
    this.licenseGetService = licenseGetService;
    this.configSyncItemService = configSyncItemService;
  }


  /**
   * 从许可中更新恒脑配置，监听应用启动和许可导入事件
   *
   * @author spike.wang
   * @date 2025-5-29 14:00
   */
  @EventListener({ApplicationStartedEvent.class, LicenseImportEvent.class})
  public void updateHengnaoConfigFromLicense() {
    HengnaoDbConfig hengnaoDbConfig = this.hengnaoService.getHengnaoDbConfig();
    if (CharSequenceUtil.isAllNotBlank(hengnaoDbConfig.getAppKey(), hengnaoDbConfig.getAppSecret())) {
      // 恒脑配置中，只要appKey和appSecret均不为空，说明已存在恒脑配置，此时不再更新，防止覆盖现场配置
      return;
    }

    License license;
    try {
      license = this.licenseGetService.getLicenseCurrentNode();
    } catch (Exception e) {
      log.warn("许可未导入，不自动读取许可中的恒脑配置信息");
      return;
    }
    // 当前逻辑只是从单元许可中读取恒脑配置，不校验许可是否有效，所以哪怕许可过期、许可非法，依然解析恒脑配置

    List<LicenseUnit> unitLicenseList = license.getUnitLicenseList();
    if (unitLicenseList == null) {
      return;
    }
    for (LicenseUnit licenseUnit : unitLicenseList) {
      String licenseUnitData = licenseUnit.getLicenseUnitData();
      if (JSON.isValidObject(licenseUnitData)) {
        JSONObject licenseUnitDataObj = JSON.parseObject(licenseUnitData);
        String appKey = licenseUnitDataObj.getString("appKey");
        String appSecret = licenseUnitDataObj.getString("appSecret");
        if (CharSequenceUtil.isAllNotBlank(appKey, appSecret)) {
          appKey = appKey.trim();
          appSecret = appSecret.trim();
          hengnaoDbConfig.setAppKey(appKey)
              .setAppSecret(appSecret)
              .setHengnaoEnable(EnableStatusEnum.ENABLE.getValue())
              .setServerUrl("http://127.0.0.1:9092");
          //这里不做try-catch，因为恒脑一体机许可如果更新时保存密钥失败，影响较大，必须告诉外界
          this.hengnaoService.updateHengnaoDbConfig(hengnaoDbConfig, false);
          // 安全要求，打日志时不能输出私钥
          log.info("从单元许可{}中读取恒脑appKey和appSecret，appKey={}，已更新配置到数据库",
              licenseUnit.getLicenseUnitName(), appKey);
          
          // 更新配置同步项，排除恒脑相关配置的同步
          try {
            this.updateConfigSyncItemForHengnao();
          } catch (Exception e) {
            log.warn("恒脑许可导入之后配置同步项修改失败，已忽略", e);
          }

          // 更新之后不break，如果接下来还有其他单元许可有恒脑配置，则继续更新。实现效果：一个许可中有多个单元许可中包含恒脑配置，后面的会覆盖前面的
        }
      }
    }
  }

  /**
   * 更新配置同步项，在恒脑配置存在时排除恒脑相关配置的同步
   *
   * @author spike.wang
   * @date 2025-5-29 14:00
   */
  private void updateConfigSyncItemForHengnao() {
    ConfigSyncItem configSyncItem = this.configSyncItemService.findBySyncTypeAndName("table", "t_system_config");
    if (configSyncItem == null) {
      log.warn("未找到t_system_config表的配置同步项");
      return;
    }

    TableConfig tableConfig = configSyncItem.getTableConfig();

    String currentWhere = tableConfig.getWhere();
    String hengnaoExcludeCondition = " AND (system_config_key NOT IN ('hengnaoEnable', 'appKey', 'appSecret', 'serverUrl'))";

    // 检查是否已经包含恒脑排除条件，避免重复添加
    if (CharSequenceUtil.isNotBlank(currentWhere) && currentWhere.contains(hengnaoExcludeCondition)) {
      log.info("配置同步项已包含恒脑排除条件，跳过更新");
      return;
    }

    // 追加条件
    String newWhere = currentWhere + hengnaoExcludeCondition;
    tableConfig.setWhere(newWhere);

    // 保存更新后的配置
    configSyncItem.setSyncItemConfig(JSON.toJSONString(tableConfig));
    boolean success = this.configSyncItemService.updateById(configSyncItem);

    log.info("已更新配置同步项，排除恒脑相关配置的同步，结果{}", success);
  }


}
