package com.dbappsecurity.aas.common.file;

import java.io.Serializable;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 文件上传接口通用入参
 *
 * @author spike.wang
 * @ClassName FileUploadDTO.java
 * @createTime 2022/9/20 17:19:00
 */
@Data
@Accessors(chain = true)
public class FileUploadDTO implements Serializable {

  /**
   * 文件上传路径。文件在磁盘上的绝对路径，Java处理完成后应根据业务需要自动删除
   */
  private String uploadFilePath;

}
