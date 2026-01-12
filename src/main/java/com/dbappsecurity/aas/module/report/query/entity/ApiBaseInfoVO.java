package com.dbappsecurity.aas.module.report.query.entity;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.dbappsecurity.aas.module.resources.entity.ResApi;
import java.util.HashSet;
import java.util.Set;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * Api基础信息视图类
 *
 * @author stream.shen
 * @ClassName ApiBaseInfoVO.java
 * @createTime 2022/7/4 21:10:00
 */
@Data
@NoArgsConstructor
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
public class ApiBaseInfoVO extends BaseInfoVO {

  /**
   * api请求路径
   */
  private String apiUrl;

  /**
   * API请求方法
   */
  private String apiMethod;

  /**
   * API标签
   */
  private String apiTag;

  /**
   * 访问者IP数量
   */
  private Long apiAccessIpCount;

  /**
   * 告警数量
   */
  private Long apiAlarmCount;

  public ApiBaseInfoVO(ReportQueryDTO reportQueryDTO) {
    super(reportQueryDTO);
  }

  public ApiBaseInfoVO setResApiInfo(ResApi resApi) {
    this.apiUrl = resApi.getApiPath();
    this.apiMethod = resApi.getApiMethod();

    Set<String> dataTagNameSet = new HashSet<>();
    if(CharSequenceUtil.isNotBlank(resApi.getReqDataTagName())){
      dataTagNameSet.addAll(CharSequenceUtil.split(resApi.getReqDataTagName(), StringPool.COMMA,0,true,true));
    }
    if(CharSequenceUtil.isNotBlank(resApi.getRspDataTagName())){
      dataTagNameSet.addAll(CharSequenceUtil.split(resApi.getRspDataTagName(),StringPool.COMMA,0,true,true));
    }
    this.apiTag = CollectionUtil.join(dataTagNameSet,StringPool.COMMA);
    return this;
  }

}

