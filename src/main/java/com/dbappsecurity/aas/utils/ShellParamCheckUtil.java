package com.dbappsecurity.aas.utils;

import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import java.util.Arrays;
import java.util.List;

/**
 * @author jia.dong
 * @version 1.0.0
 * @ClassName ShellCheckUtil.java
 * @Description Shell参数校验工具类
 * @createTime 2020/4/30 9:20:00
 */
public class ShellParamCheckUtil {

  private ShellParamCheckUtil() {
  }

  private static List<String> checkList = Arrays
      .asList("|", "||", "&", "&&", ";", "$", ">", "<", "`", "\\", "!", "`", "(", ")", "{", "}", "[", "]", "\n", "\r");

  public static void checkParam(String paramName, String paramChineseName) {
    for (String check : checkList) {
      if (paramName.contains(check)) {
        throw ServiceExceptionUtil.buildException(ExceptionEnum.OPERATION_NOT_EXECUTABLE,"1", "参数" + paramChineseName + "含有非法字符");
      }
    }
  }
}
