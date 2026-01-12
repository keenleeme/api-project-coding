package com.dbappsecurity.aas.module.device.intf;

import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.log.ApiLog;
import java.util.ArrayList;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * TODO 改成DLP的接口，并且对代码做优化，能用Java写的部分就用Java写，尽量少用shell
 *
 * @author jia.dong
 * @version 1.0.0
 * @ClassName NetworkManagerController.java
 * @Description 网口管理控制类
 * @createTime 2020/3/18 11:40:00
 */
@RestController
@RequestMapping("/api/netIntf")
public class NetworkInterfaceController {

  private final NetworkInterfaceService networkInterfaceService;

  public NetworkInterfaceController(NetworkInterfaceService networkInterfaceService) {
    this.networkInterfaceService = networkInterfaceService;
  }

  @PostMapping("/query")
  @ApiLog("网卡列表查询")
  public ApiResponse<Pages<NetworkInterface>> getNetworkInterfaceList(
      @RequestBody @Validated NetworkInterfaceQuery networkInterfaceQuery) {
    return ApiResponse.success(networkInterfaceService.getNetworkInterfaceList(networkInterfaceQuery));
  }

  @PutMapping
  @ApiLog("修改网卡信息")
  public ApiResponse<NetworkInterface> updateNetworkInterface(
      @RequestBody @Validated NetworkInterface networkInterface) {
    return ApiResponse.success(networkInterfaceService.updateNetworkInterface(networkInterface));
  }

  @PutMapping("/batchEdit")
  @ApiLog("批量修改网卡信息")
  public ApiResponse<ArrayList<NetworkInterface>> updateNetworkInterfaceBatch(
      @RequestBody @Validated NetworkInterfaceBatchEdit networkInterfaceBatchEdit) {
    return ApiResponse.success(networkInterfaceService.updateNetworkInterfaceBatch(networkInterfaceBatchEdit));
  }
}
