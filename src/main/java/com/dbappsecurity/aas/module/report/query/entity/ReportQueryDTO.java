package com.dbappsecurity.aas.module.report.query.entity;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.text.StrPool;
import cn.hutool.extra.spring.SpringUtil;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.dbappsecurity.aas.common.UserAuthAssetQuery;
import com.dbappsecurity.aas.common.json.CommaList;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceException;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditQuery.ApiPathQueryCondition;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditQuery.AppIdQueryCondition;
import com.dbappsecurity.aas.module.audit.log.entity.json.ApiIds2PathSegmentsConverter;
import com.dbappsecurity.aas.module.audit.log.entity.json.AppIds2QueryConditionV2Converter;
import com.dbappsecurity.aas.module.resources.entity.ResApi;
import com.dbappsecurity.aas.module.resources.entity.ResFile;
import com.dbappsecurity.aas.module.resources.mapper.ResApiMapper;
import com.dbappsecurity.aas.module.resources.mapper.ResApiMergeLogMapper;
import com.dbappsecurity.aas.module.resources.mapper.ResAppMergeRecordLogMapper;
import com.dbappsecurity.aas.module.resources.mapper.ResFileMapper;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 报表数据查询条件
 *
 * @author spike.wang
 * @ClassName ReportQueryDTO.java
 * @createTime 2022/6/21 10:35:00
 */
@Data
@Accessors(chain = true)
public class ReportQueryDTO extends UserAuthAssetQuery {

  /**
   * 开始时间戳（Unix时间戳毫秒，闭区间），如果不传则认为不限制开始时间
   */
  private Long startTime;

  /**
   * 结束时间戳（Unix时间戳毫秒，闭区间），如果不传则认为不限制结束时间
   */
  private Long endTime;

  /**
   * 报表数据编码列表
   */
  private Set<String> reportDataCode;

  /**
   * 源IP
   */
  @CommaList
  private String sip;

  /**
   * 应用主键Id，英文逗号隔开
   */
  private String appId;

  /**
   * 应用查询条件
   */
  @JsonIgnore
  private List<AppIdQueryCondition> appIdQueryConditionList;

  /**
   * 文件资源ID(英文逗号隔开)
   */
  @CommaList
  private String fileResId;

  /**
   * API资源ID(英文逗号隔开)
   */
  private String apiId;

  /**
   * 账号资源ID
   */
  @CommaList
  private String accountId;

  /**
   * API主键(英文逗号隔开) 将转换为数据库查询用的API路径分片条件
   */
  @JsonIgnore
  private List<ApiPathQueryCondition> apiPathQueryConditionList;

  /**
   * 文件资源MD5(英文逗号隔开)
   */
  @JsonIgnore
  private String fileMd5s;

  /**
   * 验证参数是否正确
   *
   * @throws ServiceException 参数验证未通过
   * @author spike.wang
   * @date 2022/6/22 11:08
   */
  public void validParams() {
    if (this.endTime != null && this.startTime != null && this.startTime > this.endTime) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.TIME_RANGE_ILLEGAL, "1", String.valueOf(this.startTime),
          String.valueOf(this.endTime));
    }
  }

  /**
   * 当前的查询时间范围是不是全是过去的时间
   *
   * @return boolean true - 当前的查询时间范围全是过去的时间，false - 当前的查询时间范围不是过去的时间
   *
   * @author spike.wang
   * @date 2022/6/22 10:04
   */
  public boolean isPast() {
    //endTime为空，意思是不限制结束时间。认为查询条件不是过去的时间，会包含未来的时间
    return this.endTime != null && this.endTime < System.currentTimeMillis();
  }

  /**
   * 获取起始微妙时间戳
   *
   * @return java.lang.Long 微妙级别的时间戳
   *
   * @author stream.shen
   * @date 2022/6/29 9:17
   */
  public Long getStartTimeMicros() {
    if (this.startTime != null) {
      return this.startTime * 1000L;
    } else {
      return null;
    }
  }

  /**
   * 获取结束微妙时间戳
   *
   * @return java.lang.Long 微妙级别的时间戳
   *
   * @author stream.shen
   * @date 2022/6/29 9:17
   */
  public Long getEndTimeMicros() {
    if (this.endTime == null) {
      this.endTime = System.currentTimeMillis();
    }
    return this.endTime * 1000L + 999;
  }

  /**
   * 获取起始妙时间戳
   *
   * @return java.lang.Long 微妙级别的时间戳
   *
   * @author stream.shen
   * @date 2022/6/29 9:17
   */
  public Long getStartTimeSeconds() {
    if (this.startTime != null) {
      return this.startTime / 1000L;
    } else {
      return null;
    }
  }

  /**
   * 获取结束微妙时间戳
   *
   * @return java.lang.Long 微妙级别的时间戳
   *
   * @author stream.shen
   * @date 2022/6/29 9:17
   */
  public Long getEndTimeSeconds() {
    if (this.endTime == null) {
      this.endTime = System.currentTimeMillis();
    }
    return this.endTime / 1000L;
  }

  /**
   * 获取起始妙时间戳
   *
   * @return java.lang.Long 秒级别的时间戳
   *
   * @author stream.shen
   * @date 2022/6/30 13:47
   */
  public Long getStartTimeSecond() {
    if (this.startTime != null) {
      return this.startTime / 1000L;
    } else {
      return null;
    }
  }

  /**
   * 获取结束妙时间戳
   *
   * @return java.lang.Long 秒级别的时间戳
   *
   * @author stream.shen
   * @date 2022/6/30 13:48
   */
  public Long getEndTimeSecond() {
    if (this.endTime == null) {
      this.endTime = System.currentTimeMillis();
    }
    return this.endTime / 1000L;
  }

  /**
   * 返回时间差(秒级别)
   *
   * @return java.lang.Long 秒级别时间差
   *
   * @author stream.shen
   * @date 2022/6/30 13:53
   */
  public Long getTimeDifferenceSecond() {
    if (this.startTime != null && this.endTime != null) {
      return (endTime - startTime) / 1000L;
    } else {
      return 0L;
    }
  }

  /**
   * 返回开始时间日期格式
   *
   * @return java.time.LocalDateTime
   *
   * @author zhen.li
   * @date 2023/3/14 10:06
  */
  public LocalDateTime getStartLocalDateTime() {
    if (this.startTime != null) {
      return LocalDateTime.ofInstant(Instant.ofEpochMilli(this.startTime), ZoneId.systemDefault());
    }
    return null;
  }

  /**
   * 返回结束时间日期格式
   *
   * @return java.time.LocalDateTime
   *
   * @author zhen.li
   * @date 2023/3/14 10:06
  */
  public LocalDateTime getEndLocalDateTime() {
    if (this.endTime != null) {
      return LocalDateTime.ofInstant(Instant.ofEpochMilli(this.endTime), ZoneId.systemDefault());
    }
    return null;
  }

  /**
   * 设置 文件主键ID 和 对应的文件md5
   *
   * @param fileResId 文件主键ID
   *
   * @return void
   *
   * @author stream.shen
   * @date 2022/9/28 11:26
   */
  public void setFileResId(String fileResId) {
    this.fileResId = fileResId;
    if (CharSequenceUtil.isNotBlank(fileResId)) {
      ResFileMapper resFileMapper = SpringUtil.getBean("resFileMapper", ResFileMapper.class);
      this.fileMd5s = new LambdaQueryChainWrapper<>(resFileMapper).select(ResFile::getFileChecksum)
          .in(ResFile::getFileResId, CharSequenceUtil.split(fileResId, StrPool.COMMA)).list().stream()
          .map(ResFile::getFileChecksum).collect(Collectors.joining(StrPool.COMMA));
    }
  }

  public ReportQueryDTO setApiId(String apiId){
    ResApiMapper resApiMapper = SpringUtil.getBean("resApiMapper",ResApiMapper.class);
    ResApiMergeLogMapper resApiMergeLogMapper = SpringUtil.getBean("resApiMergeLogMapper", ResApiMergeLogMapper.class);
    List<String> apiIdList = CharSequenceUtil.split(apiId,",",0,true,true);
    if(CollectionUtil.isNotEmpty(apiIdList)){
      List<String> authAppIdList = CharSequenceUtil.split(this.getAppId(),StringPool.COMMA,0,true,true);
      List<String> finalApiIdList = new LambdaQueryChainWrapper<>(resApiMapper)
          .select(ResApi::getApiId)
          .in(CollectionUtil.isNotEmpty(authAppIdList),ResApi::getAppId,authAppIdList)
          .in(ResApi::getApiId,apiIdList)
          .list().stream().map(ResApi::getApiId).toList();
      if(CollectionUtil.isEmpty(finalApiIdList)){
        this.apiId = "-1";
      }else{
        List<String> historyMergedApiIds = resApiMergeLogMapper.findMergedApiIdList(String.join(",", finalApiIdList));
        HashSet<String> allResAppIdSet = CollectionUtil.newHashSet(historyMergedApiIds);
        allResAppIdSet.addAll(finalApiIdList);
        this.apiId = CollectionUtil.join(allResAppIdSet,StringPool.COMMA);
      }
    }else {
      this.apiId = StringPool.EMPTY;
    }
    this.apiPathQueryConditionList = ApiIds2PathSegmentsConverter.getInstance().convert(this.apiId);
    return this;
  }

  public ReportQueryDTO setAppId(String appId){
    Collection<String> authAppIdList = this.getAuthAppIdList();
    if(CharSequenceUtil.isBlank(appId)){
      this.appId = CollectionUtil.join(authAppIdList, StringPool.COMMA);
    }

    if (CollectionUtil.isEmpty(authAppIdList)) {
      List<String> appIdList = CharSequenceUtil.split(appId,StringPool.COMMA,0,true,true);
      ResAppMergeRecordLogMapper resAppMergeRecordLogMapper = SpringUtil.getBean("resAppMergeRecordLogMapper", ResAppMergeRecordLogMapper.class);
      List<String> historyMergedAppIds = resAppMergeRecordLogMapper.findMergeAppIds(String.join(",", appIdList));
      HashSet<String> allResAppIdSet = CollectionUtil.newHashSet(historyMergedAppIds);
      allResAppIdSet.addAll(appIdList);
      this.appId = CollectionUtil.join(allResAppIdSet,StringPool.COMMA);
      this.apiPathQueryConditionList = ApiIds2PathSegmentsConverter.getInstance().convert(this.appId);
      return this;
    }

    if(CollectionUtil.contains(authAppIdList,"-1")){
      this.appId = "-1";
    }
    Collection<String> appIdList = CharSequenceUtil.split(appId,StringPool.COMMA,0,true,true);
    Collection<String> finalAppIdList = CollectionUtil.intersection(appIdList,authAppIdList);

    if(CollectionUtil.isEmpty(finalAppIdList)){
      this.appId = "-1";
    }else {
      ResAppMergeRecordLogMapper resAppMergeRecordLogMapper = SpringUtil.getBean("resAppMergeRecordLogMapper", ResAppMergeRecordLogMapper.class);
      List<String> historyMergedAppIds = resAppMergeRecordLogMapper.findMergeAppIds(String.join(",", finalAppIdList));
      HashSet<String> allResAppIdSet = CollectionUtil.newHashSet(historyMergedAppIds);
      allResAppIdSet.addAll(finalAppIdList);
      this.appId = CollectionUtil.join(allResAppIdSet,StringPool.COMMA);
    }
    this.appIdQueryConditionList = AppIds2QueryConditionV2Converter.getInstance().convert(this.appId);
    return this;
  }
}
