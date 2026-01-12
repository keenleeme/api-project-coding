package com.dbappsecurity.aas.module.license.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.crypto.SmUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.dbappsecurity.aas.config.InitParam;
import com.dbappsecurity.aas.config.InitParam.NodeRole;
import com.dbappsecurity.aas.module.license.License;
import com.dbappsecurity.aas.module.license.License.LicenseUnit;
import com.dbappsecurity.aas.utils.JacksonUtil;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 许可相关服务抽象接口
 *
 * @author spike.wang
 * @ClassName ILicenseGetService.java
 * @createTime 2023/2/6 14:49:00
 */
public interface ILicenseGetService {

  /**
   * 分布式下的许可文件名
   */
  String DISTRIBUTED_LICENSE_FILE_NAME = "/data/.das_lic/distributed.dat";

  /**
   * 获取许可，如果有分布式许可则获取分布式许可
   *
   * @return com.dbappsecurity.aas.module.license.License 许可内容
   *
   * @author spike.wang
   * @date 2023/9/21 23:41
   */
  default License getIncludeDistributed() {
    InitParam initParam = InitParam.getInstance();
    NodeRole nodeRole = initParam.getNodeRole();
    License license = null;

    if (nodeRole == NodeRole.WORKER && FileUtil.isFile(DISTRIBUTED_LICENSE_FILE_NAME)) {
      try {
        String licenseEncrypted = FileUtil.readUtf8String(DISTRIBUTED_LICENSE_FILE_NAME);
        byte[] sm4Key = initParam.getSm4Key();
        String licenseContent = SmUtil.sm4(sm4Key).decryptStr(licenseEncrypted);
        license = JacksonUtil.readJsonString(licenseContent, License.class);
      } catch (Exception ignored) {
        //分布式许可文件解析失败，此时可能残留了上一个分布式集群的许可文件，且还未进行配置同步，新的许可尚未下发
        //在没有下发的情况下，依然使用设备上旧的许可
      }
    }
    if (license == null) {
      //1. 非分布式审计节点；
      //2. 虽然已经被纳入了分布式，但还未进行配置同步导致分布式许可文件不存在；
      //3. 虽然已经被纳入了分布式，但残留了上一个分布式集群的许可文件，且还未进行配置同步，导致新的许可尚未下发
      license = this.getLicenseCurrentNode();
    }
    this.fillLicenseControlFields(license);

    return license;
  }

  /**
   * 仅获取当前节点的许可内容
   *
   * @return com.dbappsecurity.aas.module.license.License 许可内容。返回不会为null
   *
   * @author spike.wang
   * @date 2022/9/20 19:41
   */
  License getLicenseCurrentNode();


  private void fillLicenseControlFields(License license) {
    if (Boolean.FALSE.equals(license.getLicenseAvailable())) {
      //底层读取逻辑已经判断出许可不可用，直接跳过后续的所有解析
      return;
    }

    //当前时间，用于判断许可是否过期
    LocalDateTime now = LocalDateTime.now();

    //判断许可是否过期，未过期判断标准：许可过期时间在当前时间之后，或者等于当前时间。如果未解析出许可，认为许可过期
    LocalDateTime productLiveTime = license.getProductLiveTime();
    if (productLiveTime != null && !productLiveTime.isBefore(now)) {
      license.setLicenseAvailable(true)
          .setLicenseInvalidMessage("");
    } else {
      license.setLicenseAvailable(false)
          .setLicenseInvalidMessage("许可已过期");
    }

    if (!Boolean.TRUE.equals(license.getLicenseAvailable())) {
      // 许可本身已过期，后续的分布式节点数量、智能体授权数量已无意义
      return;
    }
    //单元许可列表
    List<LicenseUnit> unitLicenseList = license.getUnitLicenseList();
    if (CollUtil.isEmpty(unitLicenseList)) {
      //没有单元许可
      return;
    }

    //许可中分布式设备允许的总数量（<=0则代表没有分布式功能）
    AtomicLong licenseDistributedTotalCount = new AtomicLong();
    //许可中的智能体授权总数（<=0则代表没有恒脑联动功能）
    AtomicLong licenseDasAiCount = new AtomicLong();
    //许可中的大模型流量审计数量（<=0则代表没有大模型流量审计功能）
    AtomicLong licenseLlmAuditCount = new AtomicLong();
    for (LicenseUnit licenseUnit : unitLicenseList) {
      //此单元许可的数量
      int licenseUnitCount = licenseUnit.getLicenseUnitCount();

      //准备解析单元许可中的内容，如分布式节点总数量等
      String unitData = licenseUnit.getLicenseUnitData();
      //单元许可的内容是JSON，且单元许可没有过期，则解析许可内容
      if (JSON.isValidObject(unitData) && licenseUnit.notExpired(now)) {
        JSONObject unitObject = JSON.parseObject(unitData);

        //解析分布式节点总数量并累加
        long distributedNodeCountValueInData = unitObject.getLongValue(LicenseUnit.DATA_NAME_DISTRIBUTED_TOTAL_COUNT, 0);
        //单元许可中，可能内容为{"distributedTotalCount": 2}，单元许可数量为3，此时认为允许有 2 * 3 = 6个节点
        licenseDistributedTotalCount.addAndGet(distributedNodeCountValueInData * licenseUnitCount);

        // 解析恒脑智能体许可并累加
        long dasAiNodeCountValueInData = unitObject.getLongValue(LicenseUnit.DATA_NAME_DAS_AI_NODE_COUNT, 0);
        //{"dasAiNodeCount": 1}，单元许可数量为3，认为有 1 * 3 = 3个智能体授权节点
        licenseDasAiCount.addAndGet(dasAiNodeCountValueInData * licenseUnitCount);

        // 解析大模型流量审计许可并累加
        long llmAuditCountValueInData = unitObject.getLongValue(LicenseUnit.DATA_NAME_LLM_AUDIT, 0);
        //{"llmAudit": 1}，单元许可数量为3，认为有 1 * 3 = 3个大模型流量审计授权。目前授权数量只要大于0则认为功能开启，更多的数量无实际意义
        licenseLlmAuditCount.addAndGet(llmAuditCountValueInData * licenseUnitCount);

        // 判断是否为恒脑一体机许可
        String appKey = unitObject.getString("appKey");
        String appSecret = unitObject.getString("appSecret");
        if (CharSequenceUtil.isAllNotBlank(appKey, appSecret)) {
          license.setLicenseModeIsAIGC(true);
        }
      }
    }

    license.setLicenseDistributedTotalCount(licenseDistributedTotalCount.get())
        .setLicenseDasAiCount(licenseDasAiCount.get());

    // 判断是否有恒脑许可，仅需要智能体授权数量大于0
    boolean hasHengnaoDasLicense = licenseDasAiCount.get() > 0;
    license.setHasHengnaoDasLicense(hasHengnaoDasLicense);

    //大模型流量审计授权大于0则认为有大模型流量审计授权
    license.setLicenseLlmAuditAvailable(licenseLlmAuditCount.get() > 0);
  }


}
