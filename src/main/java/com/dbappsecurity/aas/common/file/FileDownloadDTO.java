package com.dbappsecurity.aas.common.file;

import java.io.Serializable;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 文件下载接口通用出参
 *
 * @author spike.wang
 * @ClassName FileDownloadDTO.java
 * @createTime 2022/9/20 17:14:00
 */
@Data
@Accessors(chain = true)
public class FileDownloadDTO implements Serializable {

  /**
   * 下载路径。文件在磁盘上的绝对路径，前端在下载完成后根据业务实际需要删除
   */
  private String downloadFilePath;


}
