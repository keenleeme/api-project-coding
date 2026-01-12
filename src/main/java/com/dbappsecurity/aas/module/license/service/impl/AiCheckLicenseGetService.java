package com.dbappsecurity.aas.module.license.service.impl;

import cn.hutool.core.net.URLDecoder;
import cn.hutool.crypto.Mode;
import cn.hutool.crypto.Padding;
import cn.hutool.crypto.SecureUtil;
import cn.hutool.crypto.asymmetric.KeyType;
import cn.hutool.crypto.asymmetric.RSA;
import cn.hutool.crypto.digest.DigestUtil;
import cn.hutool.crypto.digest.HmacAlgorithm;
import cn.hutool.crypto.symmetric.AES;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.hutool.setting.Setting;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.license.License;
import com.dbappsecurity.aas.module.license.service.ILicenseGetService;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Base64;
import lombok.extern.slf4j.Slf4j;

/**
 * AiCheck许可获取服务
 *
 * @author spike.wang
 * @ClassName AiCheckLicenseGetService.java
 * @createTime 2023/2/7 15:27:00
 */
@Slf4j
public class AiCheckLicenseGetService implements ILicenseGetService {

  /**
   * AiCheck信息配置文件路径
   */
  @SuppressWarnings("java:S1075") //只考虑Linux环境下的路径
  public static final String AI_CHECK_CONF_PATH = "/aas/srv/extra_config/aicheck.conf";

  /**
   * AiCheck配置文件内容
   */
  private final Setting aiCheckSetting;

  public AiCheckLicenseGetService() {
    aiCheckSetting = new Setting(AI_CHECK_CONF_PATH, StandardCharsets.UTF_8, false);
    log.info("AiCheck许可配置文件{}已读入", AI_CHECK_CONF_PATH);
  }


  @Override
  public License getLicenseCurrentNode() {
    //请求AiCheck，获取内容。如果有异常，则这里会抛出ServiceException
    String aiCheckResponse = this.callAiCheckLicense();

    //AiCheck返回的响应报文
    JSONObject bodyObj;
    try {
      bodyObj = JSONUtil.parseObj(aiCheckResponse);
    } catch (Exception e) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.LICENSE_FAILED, e, "AiCheck的许可内容无法解析");
    }

    //AiCheck返回的响应码，即响应体中的code字段
    String code = bodyObj.getStr("code");
    //许可内容数据。如果code不是200，则此处包含报错内容
    String data = bodyObj.getStr("data");
    if (!"200".equals(code)) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.LICENSE_FAILED, "AiCheck许可获取失败：" + data);
    }

    //解密AiCheck许可内容，解密结果是个JSON字符串
    String licenseJson = this.decryptAiCheckLicenseData(data);
    log.debug("AiCheck许可解密结果：{}", licenseJson);

    //根据AiCheck许可解密后的报文，构建许可对象
    return this.buildAiCheckLicense(licenseJson);
  }

  /**
   * 调用AiCheck的接口，获取许可数据
   *
   * @return java.lang.String AiCheck的许可接口返回报文
   *
   * @author spike.wang
   * @date 2023/2/8 20:25
   */
  private String callAiCheckLicense() {
    String licenseUrl = aiCheckSetting.get("licenseUrl");
    String appId = aiCheckSetting.get("appId");
    String appKey = aiCheckSetting.get("appKey");
    String aesVi = aiCheckSetting.get("AesVi");
    String aesKey = aiCheckSetting.get("AesKey");

    long timestamp = System.currentTimeMillis();

    String plainText = appId + ":" + timestamp;
    String signOrigin = DigestUtil.hmac(HmacAlgorithm.HmacSHA256, appKey.getBytes(StandardCharsets.UTF_8))
        .digestHex(plainText);
    AES aes = new AES(Mode.CBC, Padding.PKCS5Padding, aesKey.getBytes(StandardCharsets.UTF_8),
        aesVi.getBytes(StandardCharsets.UTF_8));

    String sign = aes.encryptBase64(signOrigin);

    log.debug("准备请求AiCheck获取License，URL：{}，appId：{}，timestamp：{}，sign：{}", licenseUrl, appId, timestamp, sign);

    try (HttpResponse response = HttpRequest.get(licenseUrl)
        .header("appId", appId)
        .header("timestamp", String.valueOf(timestamp))
        .header("sign", sign)
        .execute()) {
      String body = response.body();
      log.debug("AiCheck获取License返回结果：{}", body);

      return body;
    } catch (Exception e) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.LICENSE_FAILED, e, "从AiCheck拉取许可信息失败");
    }
  }

  /**
   * 解密AiCheck许可内容
   *
   * @param aiCheckData AiCheck许可的密文
   *
   * @return java.lang.String AiCheck许可的明文
   *
   * @author spike.wang
   * @date 2023/2/8 20:25
   */
  private String decryptAiCheckLicenseData(String aiCheckData) {
    String aesVi = aiCheckSetting.get("AesVi");
    String aesKey = aiCheckSetting.get("AesKey");
    String privateKey = aiCheckSetting.get("privatekey");

    try {
      byte[] rawDataBase64Decode = Base64.getDecoder().decode(aiCheckData);
      RSA rsa = SecureUtil.rsa(privateKey, null);
      byte[] rsaDecrypt = rsa.decrypt(rawDataBase64Decode, KeyType.PrivateKey);
      byte[] decryptUrlDecode = URLDecoder.decode(rsaDecrypt);
      byte[] dataBase64Decode = Base64.getDecoder().decode(decryptUrlDecode);

      AES aes = new AES(Mode.CBC, Padding.PKCS5Padding, aesKey.getBytes(StandardCharsets.UTF_8),
          aesVi.getBytes(StandardCharsets.UTF_8));

      return aes.decryptStr(dataBase64Decode, StandardCharsets.UTF_8);
    } catch (Exception e) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.LICENSE_FAILED, e, "AiCheck许可内容解密失败");
    }
  }

  /**
   * 根据AiCheck的许可报文构建许可对象
   *
   * @param licenseJson AiCheck许可报文
   *
   * @return com.dbappsecurity.aas.module.license.License 许可对象
   *
   * @author spike.wang
   * @date 2023/2/9 16:19
   */
  private License buildAiCheckLicense(String licenseJson) {
    //AiCheck许可内容反序列化
    JSONObject licenseObj;
    try {
      licenseObj = JSONUtil.parseObj(licenseJson);
    } catch (Exception e) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.LICENSE_FAILED, e, "AiCheck许可无法读取");
    }

    License license = new License();
    //判断重点标识：API是否被授权
    Boolean apiAuth = licenseObj.getBool("apiAuth", false);
    license.setLicenseAvailable(apiAuth);

    if (!Boolean.TRUE.equals(apiAuth)) {
      //API未被授权，直接组装到这一层即可，后续字段不再组装
      return license;
    }

    Integer licenseType = licenseObj.getInt("licenseType");
    license.setLicenseType(licenseType);

    LocalDateTime productExpireTime = licenseObj.getLocalDateTime("productExpireTime", null);
    license.setProductExpireTime(productExpireTime);

    LocalDateTime productLiveTime = licenseObj.getLocalDateTime("productLiveTime", null);
    license.setProductLiveTime(productLiveTime);

    //AiCheck的许可内容没有客户信息，这里给出默认值，用作前端许可存在判断以及信息展示。将来如果AiCheck许可信息包含了customName字段，则可以直接读取到
    String customName = licenseObj.getStr("customName", "AiCheck");
    license.setLicenseCustomName(customName);

    return license;
  }

}
