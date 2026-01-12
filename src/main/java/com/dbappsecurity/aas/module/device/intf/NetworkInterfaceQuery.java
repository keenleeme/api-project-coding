package com.dbappsecurity.aas.module.device.intf;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.json.LikeEscape;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import com.fasterxml.jackson.annotation.JsonValue;
import java.util.List;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.experimental.Accessors;

/**
 * @author jia.dong
 * @version 1.0.0
 * @ClassName NetWorkManagerQuery.java
 * @Description 网络管理查询参数
 * @createTime 2020/3/19 17:55:00
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
public class NetworkInterfaceQuery {

  /**
   * 网卡别名：只能单个条件，精确搜索，admin为管理口
   */
  private NetIntfAliasEnum netIntfAlias;

  /**
   * 网卡名称：前后模糊
   */
  @LikeEscape
  private String netIntfName;

  /**
   * 链路是否正常
   */
  private Boolean netLinkUp;

  /**
   * 网卡是否启用
   */
  private Boolean netIntfEnable;

  /**
   * 网卡类型： 枚举: fiber,cable 枚举备注: fiber光口，cable电口
   */
  private String netIntfType;

  /**
   * 网卡名称集合：精准查询
   */
  @JsonIgnore
  private List<String> netIntfNameList;

  /**
   * 分页信息
   */
  @Valid
  @JsonUnwrapped
  private Pages pages;

  /**
   * 网卡别名
   */
  @Getter
  @AllArgsConstructor
  public enum NetIntfAliasEnum {
    /**
     * 管理口
     */
    ADMIN("admin"),
    /**
     * 业务口
     */
    BIZ("biz");

    @EnumValue
    @JsonValue
    private final String value;

    @Override
    public String toString() {
      return this.value;
    }
  }

  /**
   * 类型：1-获取管理口信息、2-获取其余网口信息
   */
  //@Deprecated
  //private Integer type;

}
