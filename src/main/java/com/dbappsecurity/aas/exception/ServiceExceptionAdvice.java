package com.dbappsecurity.aas.exception;


import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.i18n.I18N;
import java.nio.file.FileStore;
import java.nio.file.Files;
import java.nio.file.Paths;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 接口异常处理器
 *
 * @description:
 * @author: DemonJun
 * @date: 2018年09月26日
 **/
@RestControllerAdvice
@Slf4j
public class ServiceExceptionAdvice {

  @ExceptionHandler(Exception.class)
  @ResponseStatus(HttpStatus.OK)
  public ApiResponse serviceExceptionHandler(Exception e) {
    ApiResponse apiResponse;

    if (e instanceof ServiceException) {
      ServiceException serviceException = (ServiceException) e;
      log.warn("{}", ErrorMessage.getErrorMessage(e));

      apiResponse = new ApiResponse()
          .setCode(serviceException.getCode())
          .setMessage(serviceException.getMessage());
    } else {
      log.warn("web api unknown exception", e);
      apiResponse = UnknownExceptionMessageBuilder.buildErrorMessage(e);
    }

    String desc = apiResponse.getMessage();
    String message;
    if (checkIfDiskIsFull("/data")) {
      message = I18N.localizedGetter(() -> "(数据目录已满，无法执行操作)",
          () -> "(The data directory is full and cannot to perform the operation)");
      desc += message;
    } else if (checkIfDiskIsFull("/")) {
      message = I18N
          .localizedGetter(() -> "(系统磁盘已满，无法执行操作)", () -> "(The system disk is full and cannot perform the operation)");
      desc += message;
    }
    apiResponse.setMessage(desc);
    return apiResponse;
  }

  /***
   * 查看某个路径下的磁盘空间是否已满
   *
   * @param filePath 检查路径
   * @return boolean
   * @author qiang.chen
   * @date 2021/6/2 10:30
   */
  private boolean checkIfDiskIsFull(String filePath) {
    //禅道bug 2489，有可能磁盘空间不足，此处判断一下磁盘空间，给出错误提示
    try {
      //获取到/data的FileStore，取出总共空间和可用空间，如果可用空间除以总空间的百分比为0%，则认为磁盘空间已满

      FileStore store = Files.getFileStore(Paths.get(filePath));
      long totalSpace = store.getTotalSpace();
      long usableSpace = store.getUsableSpace();

      return (usableSpace * 100 / totalSpace) <= 0;
    } catch (Exception e) {
      //出现异常时直接忽略此检测，因此存在检测不准的情况，但比误报要强
      return false;
    }
  }
}
