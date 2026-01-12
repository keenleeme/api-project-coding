package com.dbappsecurity.aas.exception;


import com.dbappsecurity.aas.common.ApiResponse;
import java.io.Serializable;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author jundemon
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
public class ServiceException extends RuntimeException implements Serializable {


  private static final long serialVersionUID = 4499257612954466045L;
  private String code;
  private String message;


  private ServiceException(String code, String message) {
    this.code = code;
    this.message = message;
  }


  public static ServiceException buildDefaultException() {
    return new ServiceException(ApiResponse.SYSTEM_ERROR_CODE, ApiResponse.SYSTEM_ERROR);
  }

}