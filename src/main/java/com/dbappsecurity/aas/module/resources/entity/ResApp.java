package com.dbappsecurity.aas.module.resources.entity;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.dbappsecurity.aas.common.order.OrderByField;
import com.dbappsecurity.aas.common.valid.UpdateGroup;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditQuery.AppIdQueryCondition;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditQuery.AppIpPortQueryCondition;
import com.dbappsecurity.aas.module.audit.log.entity.enums.YesNoEnum;
import com.dbappsecurity.aas.module.resources.entity.enums.LlmTypeEnum;
import com.dbappsecurity.aas.module.resources.entity.enums.ResLifeCycleEnum;
import com.dbappsecurity.aas.module.resources.entity.enums.ResStatusEnum;
import com.dbappsecurity.aas.module.resources.mapper.ResAppMergeRecordLogMapper;
import com.dbappsecurity.aas.module.resources.service.ResLifeCycleConverter;
import com.dbappsecurity.aas.module.resources.service.ResStatusConverter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;

/**
 * 应用资源
 *
 * @author spike.wang
 * @createTime 2022/06/29 19:57:00
 */
@Slf4j
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("t_res_app")
public class ResApp extends Model<ResApp> {

  @Serial
  private static final long serialVersionUID = 1L;

  /**
   * 判断是否是默认应用名称的正则
   */
  private static final Pattern DEFAULT_APP_NAME_PATTERN = Pattern.compile("^(http_(.*)_(.*))$");

  /**
   * 应用ID
   */
  @NotBlank(message = "应用ID(appId)必填", groups = {UpdateGroup.class})
  @TableId(value = "app_id", type = IdType.ASSIGN_ID)
  private String appId;

  /**
   * 应用名称(自动识别)
   */
  @TableField(value = "app_name", updateStrategy = FieldStrategy.NOT_EMPTY)
  private String appName;

  /**
   * 应用名称(用户设置)
   */
  @TableField(value = "app_name_user", updateStrategy = FieldStrategy.NOT_EMPTY)
  private String appNameUser;

  /**
   * 应用IP Port集合
   */
  @TableField(value = "app_ip_port")
  private String appIpPort;

  /**
   * 应用层协议
   */
  @TableField(value = "proto_app", updateStrategy = FieldStrategy.NOT_EMPTY)
  private String protoApp;

  /**
   * 应用主类别
   */
  @TableField(value = "app_main_class", updateStrategy = FieldStrategy.NOT_EMPTY)
  private String appMainClass;

  /**
   * 应用子类别
   */
  @TableField(value = "app_sub_class", updateStrategy = FieldStrategy.NOT_EMPTY)
  private String appSubClass;

  /**
   * 发现时间
   */
  @OrderByField
  @TableField(value = "discover_time",updateStrategy = FieldStrategy.NEVER)
  private LocalDateTime discoverTime;

  /**
   * 最近活跃时间
   */
  @OrderByField
  @TableField(value = "last_active_time",updateStrategy = FieldStrategy.NOT_NULL)
  private LocalDateTime lastActiveTime;

  /**
   * 最近复活时间
   */
  @TableField(value = "last_relive_time",updateStrategy = FieldStrategy.NOT_NULL)
  private LocalDateTime lastReliveTime;

  /**
   * 请求数据标签，多个以逗号分隔
   */
  @TableField(value = "req_data_tag_name", updateStrategy = FieldStrategy.NOT_NULL)
  private String reqDataTagName;

  /**
   * 返回数据标签，多个以逗号分隔
   */
  @TableField(value = "rsp_data_tag_name", updateStrategy = FieldStrategy.NOT_NULL)
  private String rspDataTagName;

  /**
   * 应用状态 不重要/unimportant、确认/confirmed、关键/pivotal、/未标识/unidentified
   */
  @ExcelProperty(converter = ResStatusConverter.class)
  @TableField(value = "app_status", updateStrategy = FieldStrategy.DEFAULT)
  private ResStatusEnum appStatus;

  /**
   * 生命周期：新发现/new、活跃/active、复活/relive、疑似下线/offline
   */
  @ExcelProperty(converter = ResLifeCycleConverter.class)
  @TableField(value = "app_life_cycle", updateStrategy = FieldStrategy.DEFAULT)
  private ResLifeCycleEnum appLifeCycle;

  /**
   * app域名
   */
  @TableField(value = "app_domain")
  private String appDomain;

  /**
   * app访问量
   */
  @OrderByField
  @TableField(value = "app_visit_num")
  private Long appVisitNum;

  /**
   * app部署域
   */
  @TableField(value = "app_dest_domain")
  private String appDestDomain;

  /**
   * app访问域
   */
  @TableField(value = "app_src_domain")
  private String appSrcDomain;

  /**
   * 是否出境(0-未出境 1-出境)
   */
  @TableField("is_depart_frontier")
  private Integer isDepartFrontier;

  /**
   * 是否出域(0-未出域 1-出域)
   */
  @TableField("is_depart_security_domain")
  private Integer isDepartSecurityDomain;

  /**
   * 是否扫描类资产(0-否 1-是)
   */
  @TableField("is_scanning_assets")
  private Integer isScanningAssets;

  /**
   * url前缀
   */
  @TableField("url_prefix")
  private String urlPrefix;

  /**
   * 拆分来源的父应用ID（父应用ID），代表此应用是从哪个父应用拆出来的
   */
  @TableField("split_src_app_id")
  private String splitSrcAppId;

  /**
   * 是否开启大模型审计：0-关闭 1-开启
   */
  @TableField("llm_audit_enable")
  private YesNoEnum llmAuditEnable;

  /**
   * 大模型类型：Ollama OpenAI Dify
   */
  @TableField("llm_type")
  private LlmTypeEnum llmType;

  /**
   * 创建时间
   */
  @JsonIgnore
  @TableField(value = "create_time", fill = FieldFill.INSERT)
  private LocalDateTime createTime;

  /**
   * 修改时间
   */
  @JsonIgnore
  @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
  private LocalDateTime updateTime;

  /**
   * 是否被删除：0未被删除，1已被删除
   */
  @JsonIgnore
  @TableField("deleted")
  private Integer deleted;


  public static final String APP_ID = "app_id";

  public static final String APP_NAME = "app_name";

  public static final String APP_IP_PORT = "app_ip_port";

  public static final String PROTO_APP = "proto_app";

  public static final String APP_MAIN_CLASS = "app_main_class";

  public static final String APP_SUB_CLASS = "app_sub_class";

  public static final String DISCOVER_TIME = "discover_time";

  public static final String LAST_ACTIVE_TIME = "last_active_time";

  public static final String REQ_DATA_TAG_NAME = "req_data_tag_name";

  public static final String RSP_DATA_TAG_NAME = "rsp_data_tag_name";

  public static final String APP_STATUS = "app_status";

  public static final String APP_LIFE_CYCLE = "app_life_cycle";

  public static final String APP_DOMAIN = "app_domain";

  public static final String APP_VISIT_NUM = "app_visit_num";

  public static final String APP_DEST_DOMAIN = "app_dest_domain";

  public static final String APP_SRC_DOMAIN = "app_src_domain";

  public static final String IS_DEPART_FRONTIER = "is_depart_frontier";

  public static final String IS_DEPART_SECURITY_DOMAIN = "is_depart_security_domain";

  public static final String URL_PREFIX = "url_prefix";

  public static final String SPLIT_SRC_APP_ID = "split_src_app_id";

  public static final String LLM_AUDIT_ENABLE = "llm_audit_enable";

  public static final String LLM_TYPE = "llm_type";

  public static final String CREATE_TIME = "create_time";

  public static final String UPDATE_TIME = "update_time";

  public static final String DELETED = "deleted";

  @Override
  public Serializable pkVal() {
    return this.appId;
  }

  @JsonIgnore
  public List<AppIpPortQueryCondition> getAppIpPortQueryCondition(){
    return getAppIpPortQueryCondition(this.appIpPort);
  }

  @JsonIgnore
  public AppIdQueryCondition getAppIdQueryCondition(){
    return getAppIdQueryCondition(this.appId,this.appIpPort);
  }

  @JsonIgnore
  public AppIdQueryCondition getAppIdQueryConditionFromCK(){
    return getAppIdQueryConditionFromCK(this.appId,this.appIpPort);
  }

  public static AppIdQueryCondition getAppIdQueryCondition(String appId,String appIpPort){
    //从t_res_app_merge_log查询出appId历史上所有被合并进来的应用
    ResAppMergeRecordLogMapper resAppMergeRecordLogMapper = SpringUtil.getBean(ResAppMergeRecordLogMapper.class);
    List<String> appIds = resAppMergeRecordLogMapper.findMergeAppIds(appId);
    appIds.add(appId);
    return new AppIdQueryCondition()
        .setAppIds(appIds)
        .setAppIpPorts(getAppIpPortQueryCondition(appIpPort));
  }

  public static AppIdQueryCondition getAppIdQueryConditionFromCK(String appId,String appIpPort){
    //从t_res_app_merge_log查询出appId历史上所有被合并进来的应用
    ResAppMergeRecordLogMapper resAppMergeRecordLogMapper = SpringUtil.getBean(ResAppMergeRecordLogMapper.class);
    List<String> appIds = resAppMergeRecordLogMapper.findMergeAppIdsFromCK(appId);
    appIds.add(appId);
    return new AppIdQueryCondition()
        .setAppIds(appIds)
        .setAppIpPorts(getAppIpPortQueryConditionFromCK(appIpPort));
  }



  public static List<AppIpPortQueryCondition> getAppIpPortQueryCondition(String appIpPort){
    List<AppIpPortQueryCondition> appIdQueryConditionList = new ArrayList<>();
    if(CharSequenceUtil.isNotBlank(appIpPort)){
      String ipPorts = appIpPort.replaceAll("\"", "");
      ipPorts = CharSequenceUtil.removePrefix(ipPorts,"{");
      ipPorts = CharSequenceUtil.removeSuffix(ipPorts,"}");
      List<String> ipPortsList = CharSequenceUtil.split(ipPorts, StringPool.COMMA,0,true,true);
      for (String ipPort : ipPortsList) {
        List<String> ipPortSplit = CharSequenceUtil.split(ipPort,"_");
        appIdQueryConditionList.add(new AppIpPortQueryCondition(ipPortSplit.get(0),Integer.valueOf(ipPortSplit.get(1))));
      }
    }
    return appIdQueryConditionList;
  }

  public static List<AppIpPortQueryCondition> getAppIpPortQueryConditionFromCK(String appIpPort){
    List<AppIpPortQueryCondition> appIdQueryConditionList = new ArrayList<>();
    if(CharSequenceUtil.isNotBlank(appIpPort)){
      try {
        List<String> appIpPorts = JSONArray.parseArray(appIpPort,String.class);
        for (String ipPort : appIpPorts) {
          List<String> ipPortsList = CharSequenceUtil.split(ipPort, StringPool.UNDERSCORE,0,true,true);
          appIdQueryConditionList.add(new AppIpPortQueryCondition(ipPortsList.get(0),Integer.valueOf(ipPortsList.get(1))));
        }
      }catch (Exception e){
        log.warn("解析{}为List<AppIpPortQueryCondition>，返回空集合",appIpPort,e);
        return Collections.emptyList();
      }
    }
    return appIdQueryConditionList;
  }

  public String getAppIpPortCommandStr(){
    return CharSequenceUtil.replace(CharSequenceUtil.removeSuffix(CharSequenceUtil.removePrefix(this.appIpPort,"{"),"}"),"\"","");
  }

  public List<ResAppIpPortRelation> generateResAppIpPortRelation(Snowflake snowflake){
    return ResApp.getAppIpPortQueryCondition(this.appIpPort).stream().map(el->{
      ResAppIpPortRelation resAppIpPortRelation = new ResAppIpPortRelation();
      resAppIpPortRelation.setAppIpPortRelationId(snowflake!=null?snowflake.nextIdStr():null)
          .setAppId(this.appId)
          .setAppPort(el.getDPort())
          .setAppIp(el.getDIp());
      return resAppIpPortRelation;
    }).toList();
  }

  /**
   * 应用名称是否为默认名称，只要符合默认名称格式即认为是默认名称
   *
   * @return boolean true - 应用名称是默认名称，false - 应用名称不是默认名称
   * @author spike.wang
   * @date 2024/3/18 16:22
   */
  public boolean appNameIsDefault() {
    return this.appName != null && DEFAULT_APP_NAME_PATTERN.matcher(this.appName).matches();
  }
}
