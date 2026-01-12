package com.dbappsecurity.aas.module.audit.log.entity;

import cn.hutool.core.text.CharSequenceUtil;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.dbappsecurity.aas.common.json.CommaList;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.springframework.data.util.Pair;

/**
 * 告警日志查询实体类
 *
 * @author stream.shen
 * @ClassName LogAuditQuery.java
 * @createTime 2022/4/28 9:43:00
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
public class LogAlarmQuery extends LogAuditQuery {

  /**
   * 告警日志Id(英文逗号隔开)
   */
  @CommaList
  private String alarmLogId;

  @JsonIgnore
  private Pair<Long,Long> alarmLogIdPair;

  /**
   * 告警等级：0-信息 1-低 2-中 3-高 (英文逗号隔开)
   */
  @CommaList
  private String alarmLevel;

  /**
   * 告警名称(英文逗号隔开)
   */
  @CommaList
  private String alarmName;

  /**
   * 应用域名
   */
  private String appDomain;

  /**
   * 策略分类
   */
  private String policyClass;

  /**
   * 规则ID集合(英文逗号隔开)
   */

  @CommaList
  private String ruleId;

  public void setAlarmLogId(String alarmLogId){
    Supplier<Stream<String>> streamSupplier = ()-> CharSequenceUtil.split(alarmLogId, StringPool.COMMA,0,true,true).stream()
        .filter(CharSequenceUtil::isNotBlank);
    this.alarmLogId = streamSupplier.get().collect(Collectors.joining(StringPool.COMMA));
    if(CharSequenceUtil.isNotBlank(this.alarmLogId)){
      Long max = streamSupplier.get().mapToLong(Long::parseLong).max().orElse(0L);
      Long min = streamSupplier.get().mapToLong(Long::parseLong).min().orElse(0L);
      this.alarmLogIdPair = Pair.of(min,max);
    }
  }

}
