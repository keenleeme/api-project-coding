package com.dbappsecurity.aas.module.license.service.impl;

import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.dbapp.licence.licsdkjava.enums.ErrorCodeEnum;
import com.dbapp.licence.licsdkjava.exceptions.LicException;
import com.dbapp.licence.licsdkjava.helper.SignHandler;
import com.dbappsecurity.aas.exception.ParsingException;
import com.dbappsecurity.aas.module.license.License;
import com.dbappsecurity.aas.module.license.License.LicenseUnit;
import com.dbappsecurity.aas.module.license.entity.LicenseDecodeBO;
import com.dbappsecurity.aas.module.license.entity.LicenseDecodeBO.LicenseDecodeUnitBO;
import com.dbappsecurity.aas.module.license.service.ILicenseGetService;
import com.dbappsecurity.aas.utils.JacksonUtil;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;

/**
 * DAS-License读取服务
 *
 * @author spike.wang
 * @ClassName DASLicenseGetService.java
 * @createTime 2023/2/7 15:22:00
 */
@Slf4j
public class DASLicenseGetService implements ILicenseGetService {


  private final SignHandler signHandler;

  public DASLicenseGetService(SignHandler signHandler) {
    this.signHandler = signHandler;
  }


  /**
   * 获取许可内容
   *
   * @return com.dbappsecurity.aas.module.license.License 许可内容。返回不会为null
   *
   * @author spike.wang
   * @date 2022/9/20 19:41
   */
  @Override
  public License getLicenseCurrentNode() {
    //待填充并返回的许可信息，保证方法不会返回null
    License license = new License();

    //从SDK中读取并解析的许可原始信息，可能不存在
    Optional<LicenseDecodeBO> licenseDecodeBO;
    try {
      //从SDK中读取并解析许可的原始信息
      licenseDecodeBO = this.decodeLicense();
      //把许可中的过期时间修改为当天的结束时间，现在产品对许可过期只精确到天
      licenseDecodeBO.ifPresent(this::relocateLicenseDay);

    } catch (LicException e) {
      //除了LicException以外，不会有其他异常，其他异常已在下层方法处理
      //无许可的正常业务流程，无需warn日志，直接debug就够了
      log.debug("许可不可用：", e);
      licenseDecodeBO = Optional.empty();
      //此处的许可对象是个空壳许可对象，里面包含了许可的状态和错误信息，其他字段均为null
      //许可状态：不可用
      license.setLicenseAvailable(false);
      //从异常枚举中填充许可失效原因
      ErrorCodeEnum errorCodeEnum = e.getErrorCodeEnum();
      if (errorCodeEnum != null) {
        String message = errorCodeEnum.getMessage();
        license.setLicenseInvalidMessage(message);
      } else {
        license.setLicenseInvalidMessage("许可不可用");
      }
    }

    //从SDK中读取成功，开始把SDK中的许可信息填充到自己业务中的许可信息中，期间会做一些字段映射、字段二次处理
    licenseDecodeBO.ifPresent(decodeBO -> this.fillLicenseByDecodeBO(decodeBO, license));

    return license;
  }


  /**
   * 从SDK中读取并解析许可信息
   *
   * @return com.dbappsecurity.aas.module.license.entity.LicenseDecodeBO 从SDK中直接读取解析出来的许可信息
   *
   * @throws LicException 许可不可用
   * @author spike.wang
   * @date 2022/9/20 19:46
   */
  private Optional<LicenseDecodeBO> decodeLicense() throws LicException {

    //核心逻辑：调用SDK方法，进行读取并校验许可，如果许可不可用，则此处会抛出LicException。
    //SDK中的处理逻辑已经很全面了，如果此处还有异常，则说明是其他较为严重的异常，比如JNI相关的异常，此处说明许可功能整体已不可用，直接往外抛，中断整个流程
    String decodeData = this.signHandler.licenceCheckAndParse();

    if (CharSequenceUtil.isNotBlank(decodeData)) {
      try {
        //从SDK解码的字符串中，解析JSON生成许可对象，此对象中的字段是直接和许可中的字段做映射，没有和外界接口的字段做映射
        LicenseDecodeBO licenseDecodeBO = JacksonUtil.readJsonString(decodeData, LicenseDecodeBO.class);
        //JSON解析出来的对象不可能为null
        return Optional.of(licenseDecodeBO);
      } catch (ParsingException e) {
        //SDK没有报错，
        log.warn("许可校验通过，但内容无法解析", e);
      }
    }

    //无法从SDK返回的JSON中解析出对象实体，此时返回空，告诉上层，此处SDK里校验通过了，但我们的业务代码没法解析这段JSON。许可是好的，但我们读不出来
    return Optional.empty();
  }

  /**
   * 把许可中的【天】重定向到此天的结束时间
   *
   * @param licenseDecodeBO 从许可中解析出来的对象
   *
   * @author spike.wang
   * @date 2023/7/11 16:15
   */
  private void relocateLicenseDay(LicenseDecodeBO licenseDecodeBO) {
    //产品过保时间
    LocalDateTime productExpireTime = licenseDecodeBO.getProductExpireTime();
    if (productExpireTime != null) {
      //目前产品中的许可过期只精确到天，所以此处把许可中的过保时间设为那天的结束时间
      productExpireTime = LocalDateTimeUtil.endOfDay(productExpireTime);
      licenseDecodeBO.setProductExpireTime(productExpireTime);
    }

    //产品使用时间
    LocalDateTime productLiveTime = licenseDecodeBO.getProductLiveTime();
    if (productLiveTime != null) {
      //目前产品中的许可过期只精确到天，所以此处把许可中的使用到期时间设为那天的结束时间
      productLiveTime = LocalDateTimeUtil.endOfDay(productLiveTime);
      licenseDecodeBO.setProductLiveTime(productLiveTime);
    }

    List<LicenseDecodeUnitBO> unitLicenseList = licenseDecodeBO.getUnitLicenseList();
    if (unitLicenseList != null) {
      for (LicenseDecodeUnitBO licenseDecodeUnitBO : unitLicenseList) {
        LocalDateTime endTime = licenseDecodeUnitBO.getEndTime();
        if (endTime != null) {
          endTime = LocalDateTimeUtil.endOfDay(endTime);
          licenseDecodeUnitBO.setEndTime(endTime);
        }

        LocalDateTime startTime = licenseDecodeUnitBO.getStartTime();
        if (startTime != null) {
          startTime = LocalDateTimeUtil.beginOfDay(startTime);
          licenseDecodeUnitBO.setStartTime(startTime);
        }
      }
    }
  }

  /**
   * 把SDK解析出来的许可对象实体填充到业务许可对象中，做字段转换
   *
   * @param licenseDecodeBO 从SDK中解析出来的许可对象实体
   * @param license         业务许可对象
   * @author spike.wang
   * @date 2022/9/20 20:16
   */
  private void fillLicenseByDecodeBO(LicenseDecodeBO licenseDecodeBO, License license) {
    license
        //合同号
        .setLicenseContractNumber(licenseDecodeBO.getContractNumber())
        //客户名称
        .setLicenseCustomName(licenseDecodeBO.getCustomName())
        //行业
        .setLicenseIndustry(licenseDecodeBO.getIndustry())
        //许可类型
        .setLicenseType(licenseDecodeBO.getLicenseType())
        //首次激活时间
        .setFirstActiveDate(licenseDecodeBO.getFirstActiveDate())
        //使用时间
        .setProductLiveTime(licenseDecodeBO.getProductLiveTime())
        //过保时间
        .setProductExpireTime(licenseDecodeBO.getProductExpireTime())
        //产品名称
        // .setProductName(licenseDecodeBO.getProductName())
        .setProductName("API与应用系统安全审计系统")
        //产品型号
        // .setProductModel(licenseDecodeBO.getProductModel())
        .setProductModel("")
        //产品识别码
        .setProductSN(licenseDecodeBO.getProductSN())
        //SDK版本
        // .setLicenseSdkVersion(licenseDecodeBO.getSdkVersion())
        .setLicenseSdkVersion("")
        //机器码
        .setMachineCode(licenseDecodeBO.getMachineCode());

    //单元许可列表
    List<LicenseDecodeUnitBO> decodeUnitList = licenseDecodeBO.getUnitLicenseList();
    if (decodeUnitList != null) {
      List<LicenseUnit> unitList = decodeUnitList.stream()
          .map(decodeBO ->
              new LicenseUnit()
                  //单元许可ID
                  .setLicenseUnitId(decodeBO.getUnitId())
                  //单元许可数量
                  .setLicenseUnitCount(decodeBO.getCount())
                  //单元许可正文
                  .setLicenseUnitData(decodeBO.getData())
                  //单元许可名称
                  .setLicenseUnitName(decodeBO.getUnitName())
                  //归属产品ID
                  .setProductId(decodeBO.getProductId())
                  //单元许可开始时间
                  .setLicenseUnitStartTime(decodeBO.getStartTime())
                  //单元许可结束时间
                  .setLicenseUnitEndTime(decodeBO.getEndTime())
          )
          .toList();
      license.setUnitLicenseList(unitList);

    }
  }
}
