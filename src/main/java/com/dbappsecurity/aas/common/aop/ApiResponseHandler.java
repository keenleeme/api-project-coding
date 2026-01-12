package com.dbappsecurity.aas.common.aop;

import cn.hutool.core.text.CharSequenceUtil;
import com.dbappsecurity.aas.common.ApiResponse;
import org.aspectj.lang.ProceedingJoinPoint;

/**
 * <br>
 *  如果当前http请求操作成功(返回code=0)，则发送返回数据中的data到指定kafka主题中
 *
 * @author stream.shen
 * @ClassName ApiResponseHandler.java
 * @createTime 2023/2/13 15:58:00
 */
public class ApiResponseHandler extends Handler<ApiResponse<?>> {

  private static final String SUCCESS_CODE = "0";


  @Override
  public String topic() {
    throw new RuntimeException("");
  }

  @Override
  public boolean filter(ApiResponse<?> t, ProceedingJoinPoint point) {
    return CharSequenceUtil.equals(t.getCode(), SUCCESS_CODE);
  }
}
