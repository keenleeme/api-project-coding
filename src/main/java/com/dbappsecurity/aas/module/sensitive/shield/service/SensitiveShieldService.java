package com.dbappsecurity.aas.module.sensitive.shield.service;


import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.dbappsecurity.aas.common.context.RequestContext;
import com.dbappsecurity.aas.common.context.UserInfo;
import com.dbappsecurity.aas.event.EventPublisher;
import com.dbappsecurity.aas.i18n.I18N;
import com.dbappsecurity.aas.module.audit.log.entity.AlarmLog;
import com.dbappsecurity.aas.module.audit.log.entity.LogAlarmVO;
import com.dbappsecurity.aas.module.audit.log.entity.LogAuditVO;
import com.dbappsecurity.aas.module.resources.entity.enums.EnableStatusEnum;
import com.dbappsecurity.aas.module.sensitive.shield.entity.SensitiveShieldQuery;
import com.dbappsecurity.aas.module.sensitive.shield.entity.SensitiveShieldRefreshEvent;
import com.dbappsecurity.aas.module.sensitive.shield.entity.SensitiveShieldVO;
import com.dbappsecurity.aas.module.sensitive.shield.entity.SensitiveShieldBO;

import com.dbappsecurity.aas.module.sensitive.shield.entity.SensitiveShield;
import com.dbappsecurity.aas.module.sensitive.shield.mapper.SensitiveShieldMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.module.user.entity.UserUser;
import com.dbappsecurity.aas.module.user.mapper.UserUserMapper;
import com.google.common.collect.Maps;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Locale;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.concurrent.ConcurrentMap;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import java.util.stream.IntStream;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.BeanUtils;
import org.springframework.transaction.annotation.Transactional;
import com.baomidou.mybatisplus.core.conditions.Wrapper;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.common.Pages;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import cn.hutool.core.text.CharSequenceUtil;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;


/**
 * 敏感数据掩码表 服务类
 *
 * @author stream.shen
 * @createTime 2024/10/10 15:54:00
 */
@Slf4j
@Service
public class SensitiveShieldService extends ServiceImpl<SensitiveShieldMapper, SensitiveShield> {

  private final UserUserMapper userUserMapper;

  @Getter
  private ConcurrentMap<String, SensitiveShield> sensitiveShieldMap;

  public SensitiveShieldService(UserUserMapper userUserMapper) {
    this.userUserMapper = userUserMapper;
  }

  /**
   * 新增敏感数据掩码表
   *
   * @param sensitiveShield 新增敏感数据掩码表实体对象
   *
   * @return com.dbappsecurity.aas.module.sensitive.shield.entity.SensitiveShield
   *
   * @author stream.shen
   * @date 2024/10/10 15:54:00
   */
  public SensitiveShieldBO addSensitiveShield(SensitiveShieldBO sensitiveShield) {
    //适配国际化，中英文字段赋相同值
    sensitiveShield.setSensitiveShieldNameEn(sensitiveShield.getSensitiveShieldName());
    try {
      Pattern compile = Pattern.compile(sensitiveShield.getSensitiveShieldRegex());
      if (this.save(sensitiveShield)
          && EnableStatusEnum.ENABLE.equals(sensitiveShield.getSensitiveShieldStatus())) {
        sensitiveShield.setPattern(compile);
        this.sensitiveShieldMap.put(sensitiveShield.getSensitiveShieldId(), sensitiveShield);
      }
    } catch (PatternSyntaxException e) {
      log.error("数据脱敏管理：正则非法, ", e);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.SENSITIVE_SHIELD_PATTERN_VALIDITY);
    } catch (Exception e) {
      log.error("数据脱敏管理：新增失败, ", e);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.SENSITIVE_SHIELD_INSERT_FAILED);
    }

    return sensitiveShield;
  }

  /**
   * 修改敏感数据掩码表
   *
   * @param sensitiveShield 修改敏感数据掩码表实体对象
   *
   * @return com.dbappsecurity.aas.module.sensitive.shield.entity.SensitiveShield
   *
   * @author stream.shen
   * @date 2024/10/10 15:54:00
   */
  @Transactional(rollbackFor = Exception.class)
  public SensitiveShieldBO updateSensitiveShield(SensitiveShieldBO sensitiveShield) {
    //适配国际化，中英文字段赋相同值
    sensitiveShield.setSensitiveShieldNameEn(sensitiveShield.getSensitiveShieldName());

    try {
      Pattern compile = Pattern.compile(sensitiveShield.getSensitiveShieldRegex());
      if (this.updateById(sensitiveShield)) {
        // 编辑时可以禁用单个脱敏规则
        if (EnableStatusEnum.DISABLE.equals(sensitiveShield.getSensitiveShieldStatus())) {
          this.sensitiveShieldMap.remove(sensitiveShield.getSensitiveShieldId());
        } else {
          sensitiveShield.setPattern(compile);
          this.sensitiveShieldMap.put(sensitiveShield.getSensitiveShieldId(), sensitiveShield);
        }
      }
    } catch (PatternSyntaxException e) {
      log.error("数据脱敏管理：正则非法, ", e);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.SENSITIVE_SHIELD_PATTERN_VALIDITY);
    } catch (Exception e) {
      log.error("数据脱敏管理：修改失败, ", e);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.SENSITIVE_SHIELD_UPDATE_FAILED);
    }

    return sensitiveShield;
  }

  /**
   * 查询敏感数据掩码表列表
   *
   * @param sensitiveShield 敏感数据掩码表查询条件对象
   *
   * @return com.dbappsecurity.aas.common.Pages<com.dbappsecurity.aas.module.sensitive.shield.entity.SensitiveShieldVO>
   *
   * @author stream.shen
   * @date 2024/10/10 15:54:00
   */
  public Pages<SensitiveShieldVO> getSensitiveShieldPages(SensitiveShieldQuery sensitiveShield) {
    QueryWrapper<SensitiveShield> queryWrapper = new QueryWrapper<>();
    List<String> selectColumns = new ArrayList<>();
    selectColumns.add(SensitiveShield.SENSITIVE_SHIELD_ID);
    selectColumns.add(SensitiveShield.SENSITIVE_SHIELD_STATUS);
    selectColumns.add(SensitiveShield.SENSITIVE_SHIELD_LEN);
    selectColumns.add(SensitiveShield.SENSITIVE_SHIELD_LOCATE);
    selectColumns.add(SensitiveShield.SENSITIVE_SHIELD_REGEX);
    if (Locale.ENGLISH.getLanguage().equals(I18N.getLocale().getLanguage())) {
      selectColumns.add(SensitiveShield.SENSITIVE_SHIELD_NAME_EN + " AS " + SensitiveShield.SENSITIVE_SHIELD_NAME);
    } else {
      selectColumns.add(SensitiveShield.SENSITIVE_SHIELD_NAME);
    }
    queryWrapper.select(selectColumns);
    queryWrapper.eq(ObjectUtil.isNotNull(sensitiveShield.getSensitiveShieldStatus()),
        SensitiveShield.SENSITIVE_SHIELD_STATUS, sensitiveShield.getSensitiveShieldStatus());
    String sensitiveShieldName = sensitiveShield.getSensitiveShieldName();
    if (StrUtil.isNotEmpty(sensitiveShieldName)) {
      if (Locale.ENGLISH.getLanguage().equals(I18N.getLocale().getLanguage())) {
        queryWrapper.like(SensitiveShield.SENSITIVE_SHIELD_NAME_EN, sensitiveShieldName);
      } else {
        queryWrapper.like(SensitiveShield.SENSITIVE_SHIELD_NAME, sensitiveShieldName);
      }
    }

    Page<SensitiveShieldVO> page = this.baseMapper.selectPage(sensitiveShield.getPages().toMpPage(), queryWrapper);

    return Pages.fromMpPage(page);
  }

  /**
   * 删除敏感数据掩码表
   *
   * @param sensitiveShieldId 敏感数据掩码表ID，多个ID之间用逗号(,)间隔
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.sensitive.shield.entity.SensitiveShieldVO>
   *
   * @author stream.shen
   * @date 2024/10/10 15:54:00
   */
  public ArrayList<SensitiveShieldVO> delete(Collection<Long> sensitiveShieldId) {
    if (CollectionUtil.isEmpty(sensitiveShieldId)) {
      return new ArrayList<>(0);
    }
    Wrapper<SensitiveShield> wrapper = new LambdaQueryChainWrapper<>(this.baseMapper)
        .in(SensitiveShield::getSensitiveShieldId, sensitiveShieldId)
        .getWrapper();
    List<SensitiveShield> sensitiveShieldList = this.baseMapper.selectList(wrapper);
    ArrayList<SensitiveShieldVO> voList = sensitiveShieldList.stream()
        .map(o -> {
          SensitiveShieldVO vo = new SensitiveShieldVO();
          BeanUtils.copyProperties(o, vo);
          return vo;
        }).collect(Collectors.toCollection(ArrayList::new));
    this.baseMapper.delete(wrapper);
    EventPublisher.publishEventAsync(new SensitiveShieldRefreshEvent());
    return voList;
  }

  /**
   * 批量修改敏感数据掩码状态
   *
   * @param sensitiveShieldBO 敏感数据掩码 业务bean对象
   *
   * @return java.util.ArrayList<java.lang.String>
   *
   * @author stream.shen
   * @date 2024/10/10 17:05
   */
  public ArrayList<String> batchHandle(SensitiveShieldBO sensitiveShieldBO) {
    List<String> senitiveShieldIds = CharSequenceUtil.split(sensitiveShieldBO.getSensitiveShieldId(), StringPool.COMMA,
        0,
        true, true);
    if (CollectionUtil.isNotEmpty(senitiveShieldIds)) {
      new LambdaUpdateChainWrapper<>(this.getBaseMapper())
          .set(SensitiveShield::getSensitiveShieldStatus, sensitiveShieldBO.getSensitiveShieldStatus())
          .in(SensitiveShield::getSensitiveShieldId, senitiveShieldIds)
          .update();
      EventPublisher.publishEventAsync(new SensitiveShieldRefreshEvent());
      return CollectionUtil.newArrayList(senitiveShieldIds);
    } else {
      return CollectionUtil.newArrayList();
    }
  }

  private static final List<Pair<Pair<Function<LogAuditVO, String>, BiFunction<LogAuditVO, String, Object>>
      ,BiFunction<Collection<SensitiveShield>,String,String>>> AUDIT_DATA_MASK_FUNC_LIST = new ArrayList<>();
  private static final List<Pair<Pair<Function<LogAlarmVO, String>, BiFunction<LogAlarmVO, String, Object>>
      ,BiFunction<Collection<SensitiveShield>,String,String>>> ALARM_DATA_MASK_FUNC_LIST = new ArrayList<>();

  static {
    AUDIT_DATA_MASK_FUNC_LIST.add(Pair.of(Pair.of(LogAuditVO::getReqUrl, LogAuditVO::setReqUrl),SensitiveShieldService::doSensitiveMask));
    AUDIT_DATA_MASK_FUNC_LIST.add(Pair.of(Pair.of(LogAuditVO::getReqLine, LogAuditVO::setReqLine),SensitiveShieldService::doSensitiveMask));
    AUDIT_DATA_MASK_FUNC_LIST.add(Pair.of(Pair.of(LogAuditVO::getReqHeaderAll, LogAuditVO::setReqHeaderAll),SensitiveShieldService::doSensitiveMask));
    AUDIT_DATA_MASK_FUNC_LIST.add(Pair.of(Pair.of(LogAuditVO::getReqBody, LogAuditVO::setReqBody),SensitiveShieldService::doSensitiveMask));
    AUDIT_DATA_MASK_FUNC_LIST.add(Pair.of(Pair.of(LogAuditVO::getRspBody, LogAuditVO::setRspBody),SensitiveShieldService::doSensitiveMask));
    AUDIT_DATA_MASK_FUNC_LIST.add(Pair.of(Pair.of(LogAuditVO::getRspHeaderAll, LogAuditVO::setRspHeaderAll),SensitiveShieldService::doSensitiveMask));
    AUDIT_DATA_MASK_FUNC_LIST.add(Pair.of(Pair.of(LogAuditVO::getApiSampleDisplay, LogAuditVO::setApiSampleDisplay),SensitiveShieldService::doSensitiveMask4ApiSimpleDisplay));

    ALARM_DATA_MASK_FUNC_LIST.add(Pair.of(Pair.of(LogAlarmVO::getReqUrl, LogAlarmVO::setReqUrl),SensitiveShieldService::doSensitiveMask));
    ALARM_DATA_MASK_FUNC_LIST.add(Pair.of(Pair.of(LogAlarmVO::getReqLine, LogAlarmVO::setReqLine),SensitiveShieldService::doSensitiveMask));
    ALARM_DATA_MASK_FUNC_LIST.add(Pair.of(Pair.of(LogAlarmVO::getReqHeaderAll, LogAlarmVO::setReqHeaderAll),SensitiveShieldService::doSensitiveMask));
    ALARM_DATA_MASK_FUNC_LIST.add(Pair.of(Pair.of(LogAlarmVO::getReqBody, LogAlarmVO::setReqBody),SensitiveShieldService::doSensitiveMask));
    ALARM_DATA_MASK_FUNC_LIST.add(Pair.of(Pair.of(LogAlarmVO::getRspBody, LogAlarmVO::setRspBody),SensitiveShieldService::doSensitiveMask));
    ALARM_DATA_MASK_FUNC_LIST.add(Pair.of(Pair.of(LogAlarmVO::getRspHeaderAll, LogAlarmVO::setRspHeaderAll),SensitiveShieldService::doSensitiveMask));
    ALARM_DATA_MASK_FUNC_LIST.add(Pair.of(Pair.of(LogAlarmVO::getMatchText, LogAlarmVO::setMatchText),SensitiveShieldService::doSensitiveMask4MatchText));
    ALARM_DATA_MASK_FUNC_LIST.add(Pair.of(Pair.of(LogAlarmVO::getApiSampleDisplay, LogAlarmVO::setApiSampleDisplay),SensitiveShieldService::doSensitiveMask4ApiSimpleDisplay));
  }


  private boolean isIgnoreSensitiveMask() {
    //判断当前发起请求的账号是否需要脱敏
    Optional<RequestContext> requestContextOptional = RequestContext.get();
    UserInfo userInfo = requestContextOptional
        .map(RequestContext::getUserInfo)
        .orElse(null);

    if (userInfo != null) {
      UserUser userUser = this.userUserMapper.selectById(userInfo.getUserId());
      return userUser != null && (EnableStatusEnum.DISABLE.equals(userUser.getDesensitizationStatus()));
    }
    return false;
  }

  public void doMaskAuditLog(List<LogAuditVO> auditLogs) {
    this.doMaskLog(auditLogs, AUDIT_DATA_MASK_FUNC_LIST);
  }

  public void doMaskAlarmLog(List<LogAlarmVO> alarmLogs) {
    this.doMaskLog(alarmLogs, ALARM_DATA_MASK_FUNC_LIST);
  }

  public void doMaskAlarmLog(AlarmLog alarm){
    LogAlarmVO logAlarmVO = new LogAlarmVO();
    BeanUtil.copyProperties(alarm,logAlarmVO);
    this.doMaskLog(CollectionUtil.newArrayList(logAlarmVO), ALARM_DATA_MASK_FUNC_LIST);
    BeanUtil.copyProperties(logAlarmVO,alarm);
  }

  private <T> void doMaskLog(List<T> logs,
      List<Pair<Pair<Function<T, String>, BiFunction<T, String, Object>>,BiFunction<Collection<SensitiveShield>,String,String>>> funcList) {
    if (this.isIgnoreSensitiveMask()) {
      return;
    }
    //所有的敏感数据掩码规则按ID排序
    Collection<SensitiveShield> sensitiveShieldCollection =
        this.getSensitiveShieldMap()
            .values()
            .stream()
            .sorted(Comparator.comparingLong(value -> Long.parseLong(value.getSensitiveShieldId())))
            .collect(Collectors.toCollection(ArrayList::new));
    for (T t : logs) {
      for (Pair<Pair<Function<T, String>, BiFunction<T, String, Object>>,BiFunction<Collection<SensitiveShield>,String,String>> functionBiFunctionPair : funcList) {
        Function<T, String> getFunc = functionBiFunctionPair.getFirst().getFirst();
        BiFunction<T, String, ?> setFunc = functionBiFunctionPair.getFirst().getSecond();
        BiFunction<Collection<SensitiveShield>,String,String> maskFunc = functionBiFunctionPair.getSecond();
        setFunc.apply(t,maskFunc.apply(sensitiveShieldCollection,getFunc.apply(t)));
      }
    }
  }

  private static String doSensitiveMask(Collection<SensitiveShield> sensitiveShieldCollection, String text) {
    if(CharSequenceUtil.isBlank(text)){
      return text;
    }
    for (SensitiveShield sensitiveShield : sensitiveShieldCollection) {
      //敏感数据掩码执行开始时间
      long dealStartTime = System.currentTimeMillis();
      try {
        text = replaceSensitiveData(sensitiveShield, text);
      } catch (Exception e) {
        log.error("敏感数据掩码{}执行失败", sensitiveShield.getSensitiveShieldId(), e);
      }
      //敏感数据掩码执行结束时间
      long dealEndTime = System.currentTimeMillis();
      if (dealEndTime - dealStartTime > 10 && log.isInfoEnabled()) {
        //当执行时间超过了10ms，则把这条掩码规则打印出来
        log.info("敏感数据掩码单条规则执行了{}ms，掩码规则ID：{}，报文前100字：{}", (dealEndTime - dealStartTime),
            sensitiveShield.getSensitiveShieldId(),
            CharSequenceUtil.subPre(text, 100));
      }
    }
    return text;
  }

  private static String doSensitiveMask4MatchText(Collection<SensitiveShield> sensitiveShieldCollection, String text) {
    if (CharSequenceUtil.isBlank(text)) {
      return text;
    }
    //解析match_text字段
    JSONObject matchTextJSONObject;
    try {
      matchTextJSONObject = JSONObject.parseObject(text);
    } catch (Exception e) {
      log.warn("解析match_text-{}字段异常", text, e);
      return text;
    }
    for (Entry<String, Object> objectEntry : matchTextJSONObject.entrySet()) {
      String key = objectEntry.getKey();
      if ("logic_exp".equals(key)) {
        continue;
      }
      List<String> textList = new ArrayList<>(
          JSONArray.parseArray(matchTextJSONObject.get(key).toString(), String.class));
      if (CollectionUtil.isEmpty(textList)) {
        return text;
      }
      String[] regexTexts = textList.toArray(String[]::new);
      //高亮标识间隔字符串
      String highSplitStr = "|~HiGh~|";
      //高亮标识间隔字符串长度
      int highSplitStrLength = highSplitStr.length();
      //待解析的高亮数据
      // 2|~&~|  匹配成功: content-type: application/|~HiGh~|json|~HiGh~|
      for (int i = 0; i < regexTexts.length; i++) {
        //冒号后面正真的原始数据
        // content-type: application/|~HiGh~|json|~HiGh~|
        String subAfterColonText = CharSequenceUtil.subAfter(regexTexts[i], StringPool.COLON, false);
        if (CharSequenceUtil.isBlank(subAfterColonText)) {
          continue;
        }
        //高亮标识间隔符起始下标
        int startIndexOfHigh = CharSequenceUtil.indexOf(subAfterColonText, highSplitStr, 0, false) + highSplitStrLength;
        //高亮标识间隔符结束下标
        int endIndexOfHigh = CharSequenceUtil.indexOf(subAfterColonText, highSplitStr, startIndexOfHigh, false);
        //除去高亮标识间隔符的原始字符串  content-type: application/json
        String removeSplitSubAfterColonText = CharSequenceUtil.removeAll(subAfterColonText, highSplitStr);
        //除去高亮标识间隔符的原始字符串分割数组
        //[ , c, o, n, t, e, n, t, -, t, y, p, e, :,  , a, p, p, l, i, c, a, t, i, o, n, /, j, s, o, n]
        String[] removeSplitSubAfterColonTexts = IntStream.range(0, removeSplitSubAfterColonText.length())
            .mapToObj(k -> String.valueOf(removeSplitSubAfterColonText.charAt(k)))
            .toArray(String[]::new);
        //除去高亮标识间隔符的原始字符串高亮标记数组(0-非高亮 1-高亮)
        String[] highFlagRemoveSplitSubAfterColonTexts = new String[removeSplitSubAfterColonText.length()];
        Arrays.fill(highFlagRemoveSplitSubAfterColonTexts, "0");
        //对高亮字符对应数据元数打标
        //[0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 1]
        for (int l = startIndexOfHigh; l < endIndexOfHigh; ++l) {
          highFlagRemoveSplitSubAfterColonTexts[l - highSplitStrLength] = "1";
        }
        for (SensitiveShield sensitiveShield : sensitiveShieldCollection) {
          //敏感数据掩码执行开始时间
          long dealStartTime = System.currentTimeMillis();
          try {
            replaceSensitiveData4MatchText(sensitiveShield, removeSplitSubAfterColonText
                , removeSplitSubAfterColonTexts);
          } catch (Exception e) {
            log.error("敏感数据掩码{}执行失败", sensitiveShield.getSensitiveShieldId(), e);
          }
          //敏感数据掩码执行结束时间
          long dealEndTime = System.currentTimeMillis();
          if (dealEndTime - dealStartTime > 10 && log.isInfoEnabled()) {
            //当执行时间超过了10ms，则把这条掩码规则打印出来
            log.info("敏感数据掩码单条规则执行了{}ms，掩码规则ID：{}，报文前100字：{}", (dealEndTime - dealStartTime),
                sensitiveShield.getSensitiveShieldId(),
                CharSequenceUtil.subPre(text, 100));
          }
        }
        //冒号前面代码生成的数据
        // 2|~&~|  匹配成功
        String subBeforeColonText = CharSequenceUtil.subBefore(regexTexts[i], StringPool.COLON, false);
        StringBuilder finalTextBuilder = new StringBuilder();
        finalTextBuilder.append(subBeforeColonText).append(StringPool.COLON);
        String pre = "0";
        for (int j = 0; j < highFlagRemoveSplitSubAfterColonTexts.length; j++) {
          String flag = pre + highFlagRemoveSplitSubAfterColonTexts[j];
          switch (flag) {
            case "00", "11" -> finalTextBuilder.append(removeSplitSubAfterColonTexts[j]);
            case "01" -> finalTextBuilder.append(highSplitStr)
                .append(removeSplitSubAfterColonTexts[j]);
            case "10" -> finalTextBuilder.append(removeSplitSubAfterColonTexts[j])
                .append(highSplitStr);
          }
          if ("1".equals(highFlagRemoveSplitSubAfterColonTexts[j])
              && j + 1 >= highFlagRemoveSplitSubAfterColonTexts.length) {
            finalTextBuilder.append(highSplitStr);
          }
          pre = highFlagRemoveSplitSubAfterColonTexts[j];
        }
        regexTexts[i] = finalTextBuilder.toString();
      }
      matchTextJSONObject.put(key, regexTexts);
    }
    return matchTextJSONObject.toJSONString();
  }

  private static String doSensitiveMask4ApiSimpleDisplay(Collection<SensitiveShield> sensitiveShieldCollection, String text){
    if (CharSequenceUtil.isBlank(text)) {
      return text;
    }
    //解析api_simple_display
    JSONObject apiSimpleDisplayJSONObject;
    try {
      apiSimpleDisplayJSONObject = JSONObject.parseObject(text);
    } catch (Exception e) {
      log.warn("解析api_simple_display-{}字段异常", text, e);
      return text;
    }
    JSONArray requestFileArray = apiSimpleDisplayJSONObject.getJSONArray("requestFile");
    if(requestFileArray != null){
      for (Object o : requestFileArray) {
        JSONObject object = (JSONObject) o;
        JSONObject dataTag = object.getJSONObject("dataTag");
        if(dataTag != null){
          for (Entry<String, Object> dataTagEntry : dataTag.entrySet()) {
            JSONArray indexInfoArray =  ((JSONObject) dataTagEntry.getValue()).getJSONArray("indexInfo");
            if(indexInfoArray != null){
              for(int i =0; i < indexInfoArray.size();++i){
                indexInfoArray.set(i,doSensitiveMask(sensitiveShieldCollection,indexInfoArray.getString(i)));
              }
            }
          }
        }
      }
    }
    return apiSimpleDisplayJSONObject.toJSONString();
  }

  private static void replaceSensitiveData4MatchText(SensitiveShield sensitiveShield, String srcText, String[] srcTexts) {
    Matcher matcher = sensitiveShield.getPattern().matcher(srcText);
    //开始位置
    int shieldLocate = sensitiveShield.getSensitiveShieldLocate();
    //截取长度
    int shieldLen = sensitiveShield.getSensitiveShieldLen();

    while (matcher.find()) {
      //掩码匹配到的分组字符串
      String matchedString = matcher.group();
      //掩码匹配到的分组字符串的长度
      int matchedStringLength = matchedString.length();
      //掩码开始的索引（索引从0开始，用户的配置从1开始），从此位置开始（包含此位置）后面是*号，此索引是在当前匹配组中的索引，并非是整个完整字符串中的索引
      int maskStartIndexInGroup = Math.max(shieldLocate - 1, 0);
      if (maskStartIndexInGroup >= matchedStringLength) {
        continue;
      }
      //掩码长度：用户配置的掩码长度，但不能超过字符串的剩余长度
      int maskLength = Math.min(shieldLen, matchedStringLength - maskStartIndexInGroup);
      //掩码结束位置的索引，从此位置开始（包含此位置），后面是明文，此索引是在当前匹配组中的索引，并非是整个完整字符串中的索引
      int maskEndIndexInGroup = maskStartIndexInGroup + maskLength;
      //敏感数据匹配到的完整串的开始位置在整个原始字符串中的索引
      int groupStartIndex = matcher.start();
      //打*号开始的位置在整个原始字符串的索引
      int replaceStartIndexInRawText = groupStartIndex + maskStartIndexInGroup;
      //打*号结束的位置在整个原始字符串的索引
      int replaceEndIndexInRawText = groupStartIndex + maskEndIndexInGroup - 1;
      for (int i = replaceStartIndexInRawText; i <= replaceEndIndexInRawText; i++) {
        srcTexts[i] = StringPool.ASTERISK;
      }
    }
  }

  private static String replaceSensitiveData(SensitiveShield sensitiveShield, String text) {

    //开始位置
    int shieldLocate = sensitiveShield.getSensitiveShieldLocate();
    //截取长度
    int shieldLen = sensitiveShield.getSensitiveShieldLen();

    //用户配置的正则
    Pattern pattern = sensitiveShield.getPattern();
    if (pattern == null) {
      return text;
    }
    StringBuilder textReplaceBuilder = new StringBuilder(text);
    Matcher matcher = pattern.matcher(text);

    while (matcher.find()) {
      //掩码匹配到的分组字符串
      String matchedString = matcher.group();

      //掩码匹配到的分组字符串的长度
      int matchedStringLength = matchedString.length();

      //掩码开始的索引（索引从0开始，用户的配置从1开始），从此位置开始（包含此位置）后面是*号，此索引是在当前匹配组中的索引，并非是整个完整字符串中的索引
      int maskStartIndexInGroup = Math.max(shieldLocate - 1, 0);

      if (maskStartIndexInGroup >= matchedStringLength) {
        //用户配置的掩码开始位置比字符串总长度都长，放弃掩码节点标记
        continue;
      }

      //掩码长度：用户配置的掩码长度，但不能超过字符串的剩余长度
      int maskLength = Math.min(shieldLen, matchedStringLength - maskStartIndexInGroup);

      //掩码结束位置的索引，从此位置开始（包含此位置），后面是明文，此索引是在当前匹配组中的索引，并非是整个完整字符串中的索引
      int maskEndIndexInGroup = maskStartIndexInGroup + maskLength;

      //敏感数据匹配到的完整串的开始位置在整个原始字符串中的索引
      int groupStartIndex = matcher.start();

      //打*号开始的位置在整个原始字符串的索引
      int replaceStartIndexInRawText = groupStartIndex + maskStartIndexInGroup;

      //打*号结束的位置在整个原始字符串的索引
      int replaceEndIndexInRawText = groupStartIndex + maskEndIndexInGroup - 1;

      for (int i = replaceStartIndexInRawText; i <= replaceEndIndexInRawText; i++) {
        textReplaceBuilder.setCharAt(i, '*');
      }
    }

    return textReplaceBuilder.toString();
  }

  public void initSensitiveShieldMap() {
    ConcurrentMap<String, SensitiveShield> result = Maps.newConcurrentMap();
    List<SensitiveShield> sensitiveShieldList = this
        .list(new QueryWrapper<SensitiveShield>().eq(SensitiveShield.SENSITIVE_SHIELD_STATUS, "enable"));
    for (SensitiveShield sensitiveShield : sensitiveShieldList) {
      sensitiveShield.setPattern(Pattern.compile(sensitiveShield.getSensitiveShieldRegex()));
      result.put(sensitiveShield.getSensitiveShieldId(), sensitiveShield);
    }
    this.sensitiveShieldMap = result;
  }

  public ConcurrentMap<String, SensitiveShield> getSensitiveShieldMap() {
    if(this.sensitiveShieldMap == null){
      this.initSensitiveShield();
    }
    return this.sensitiveShieldMap;
  }

  @EventListener({ApplicationStartedEvent.class, SensitiveShieldRefreshEvent.class})
  public void initSensitiveShield() {
    this.initSensitiveShieldMap();
  }

  @EventListener(ApplicationStartedEvent.class)
  public void initSensitiveShieldPreMask(){
    this.getBaseMapper().initSensitiveShieldPreMask();
  }

}
