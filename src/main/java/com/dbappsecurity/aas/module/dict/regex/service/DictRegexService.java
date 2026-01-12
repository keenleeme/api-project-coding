package com.dbappsecurity.aas.module.dict.regex.service;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.RuntimeUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.dict.regex.entity.RegexValidBO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 正则字典 服务类
 *
 * @author stream.shen
 * @createTime 2022/05/07 17:16:00
 */
@Slf4j
@Service
public class DictRegexService{

  /**
   * 正则表达式校验
   *
   * @return RegexValidBO
   *
   * @author stream.shen
   * @date 2022/5/9 12:02
   */
  public RegexValidBO regexValid(RegexValidBO regexValidBo) {
    final String regexPath = "/aas/backend/tools/regexMatch";

    if (FileUtil.isFile(regexPath)) {
      String result = RuntimeUtil.execForStr(regexPath, JSONUtil.toJsonStr(regexValidBo));
      log.info("命令行{}返回结果为{}", regexPath + JSONUtil.toJsonStr(regexValidBo), result);
      JSONObject jsonObject = JSONObject.parseObject(result);
      Object data = jsonObject.get("data");
      if (ObjectUtil.isNotNull(data)) {
        String regexMatchGroup = (String) ((JSONObject) data).get("regexMatchGroup");
        regexValidBo.setRegexMatchGroup(regexMatchGroup);
      }
    } else {
      log.error("{}文件不存在", regexPath);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.SYSTEM_EXCEPTION, "14");
    }

    return regexValidBo;
  }

}
