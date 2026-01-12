package com.dbappsecurity.aas.module.notification.service;


import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.event.ConfigImportEvent;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.notification.entity.NotificationGroup;
import com.dbappsecurity.aas.module.notification.entity.NotificationGroupBO;
import com.dbappsecurity.aas.module.notification.entity.NotificationGroupQuery;
import com.dbappsecurity.aas.module.notification.entity.NotificationGroupVO;
import com.dbappsecurity.aas.module.notification.entity.config.DingtalkNotificationConfig;
import com.dbappsecurity.aas.module.notification.entity.config.MailNotificationConfig;
import com.dbappsecurity.aas.module.notification.entity.config.NotificationRuleConfig;
import com.dbappsecurity.aas.module.notification.entity.config.PolicyNotificationGroupConfig;
import com.dbappsecurity.aas.module.notification.entity.config.SmsNotificationConfig;
import com.dbappsecurity.aas.module.notification.entity.enums.NotificationChannelEnum;
import com.dbappsecurity.aas.module.notification.mapper.NotificationGroupMapper;
import com.dbappsecurity.aas.module.policy.behavior.entity.PolicyBehavior;
import com.dbappsecurity.aas.module.policy.behavior.entity.PolicyNotificationGroupRelation;
import com.dbappsecurity.aas.module.policy.behavior.service.PolicyBehaviorService;
import com.dbappsecurity.aas.module.policy.behavior.service.PolicyNotificationGroupRelationService;
import com.dbappsecurity.aas.module.risk.fragility.entity.PolicyFragility;
import com.dbappsecurity.aas.module.risk.fragility.entity.enums.PolicyClassEnum;
import com.dbappsecurity.aas.module.risk.fragility.service.PolicyFragilityService;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


/**
 * 通知分组配置 服务类
 *
 * @author stream.shen
 * @createTime 2022/12/19 11:19:00
 */
@Slf4j
@Service
public class NotificationGroupService extends ServiceImpl<NotificationGroupMapper, NotificationGroup> {

  public static final String NOTIFICATION_RULE_CONFIG_CACHE_VALUE = "notification_rule_config_cache_value";

  private final PolicyNotificationGroupRelationService policyNotificationGroupRelationService;

  private final PolicyFragilityService policyFragilityService;

  private final PolicyBehaviorService policyBehaviorService;

  public NotificationGroupService(PolicyNotificationGroupRelationService policyNotificationGroupRelationService,
      PolicyFragilityService policyFragilityService, PolicyBehaviorService policyBehaviorService) {
    this.policyNotificationGroupRelationService = policyNotificationGroupRelationService;
    this.policyFragilityService = policyFragilityService;
    this.policyBehaviorService = policyBehaviorService;
  }

  /**
   * 新增通知分组配置
   *
   * @param notificationGroup 新增通知分组配置实体对象
   *
   * @return com.dbappsecurity.aas.module.notification.entity.NotificationGroup
   *
   * @author stream.shen
   * @date 2022/12/19 11:19:00
   */
  @CacheEvict(value = NOTIFICATION_RULE_CONFIG_CACHE_VALUE, allEntries = true)
  public NotificationGroupBO addNotificationGroup(NotificationGroupBO notificationGroup) {
    this.baseMapper.insert(notificationGroup);
    return notificationGroup;
  }

  /**
   * 修改通知分组配置
   *
   * @param notificationGroup 修改通知分组配置实体对象
   *
   * @return com.dbappsecurity.aas.module.notification.entity.NotificationGroup
   *
   * @author stream.shen
   * @date 2022/12/19 11:19:00
   */
  @CacheEvict(value = NOTIFICATION_RULE_CONFIG_CACHE_VALUE, allEntries = true)
  @Transactional(rollbackFor = Exception.class)
  public NotificationGroupBO updateNotificationGroup(NotificationGroupBO notificationGroup) {
    this.updateById(notificationGroup);
    return notificationGroup;
  }

  /**
   * 查询通知分组配置列表
   *
   * @param notificationGroup 查询条件对象
   *
   * @return com.dbappsecurity.aas.common.Pages<com.dbappsecurity.aas.module.notification.entity.NotificationGroupVO>
   *
   * @author stream.shen
   * @date 2022/12/19 11:19:00
   */
  public Pages<NotificationGroupVO> getNotificationGroupPages(NotificationGroupQuery notificationGroup) {
    Page<NotificationGroupVO> page = this.baseMapper.findNotificationGroupPage(notificationGroup.getPages().toMpPage(),
        notificationGroup);
    return Pages.fromMpPage(page);
  }

  /**
   * 获取单个通知分组配置
   *
   * @param notificationGroupId 通知分组配置ID
   *
   * @return com.dbappsecurity.aas.module.notification.entity.NotificationGroupVO
   *
   * @author stream.shen
   * @date 2022/12/19 11:19:00
   */
  public NotificationGroupVO getNotificationGroup(Long notificationGroupId) {
    NotificationGroupVO notificationGroupVO = new NotificationGroupVO();
    NotificationGroup notificationGroup = this.getById(notificationGroupId);
    if (ObjectUtil.isNotNull(notificationGroup)) {
      BeanUtils.copyProperties(notificationGroup, notificationGroupVO);
    } else {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_ERROR, "1");
    }
    return notificationGroupVO;
  }

  /**
   * 删除通知分组配置
   *
   * @param notificationGroupId 通知分组配置ID，多个ID之间用逗号(,)间隔
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.notification.entity.NotificationGroupVO>
   *
   * @author stream.shen
   * @date 2022/12/19 11:19:00
   */
  @CacheEvict(value = NOTIFICATION_RULE_CONFIG_CACHE_VALUE, allEntries = true)
  public ArrayList<NotificationGroupVO> delete(Collection<Long> notificationGroupId) {
    if (CollectionUtil.isEmpty(notificationGroupId)) {
      return new ArrayList<>(0);
    }
    //判断所选通知配置分组是否同脆弱性风险策略和行为风险策略存在关联关系。
    List<PolicyNotificationGroupRelation> relationList = new LambdaQueryChainWrapper<>(
        this.policyNotificationGroupRelationService.getBaseMapper())
        .in(PolicyNotificationGroupRelation::getNotificationGroupId, notificationGroupId)
        .list();
    if (CollectionUtil.isNotEmpty(relationList)) {
      log.warn("所选通知分组配置已经关联了脆弱性风险策略或行为风险策略，当前删除操作不可执行");
      if (log.isDebugEnabled()) {
        String relationsStr = relationList.stream()
            .map(
                el -> String.format("notificationGroupId(%s)-policyId(%s)-policyClass(%s)", el.getNotificationGroupId(),
                    el.getPolicyId(), el.getPolicyClass().getDesc()))
            .collect(Collectors.joining(","));
        log.debug("查询到的关联关系为：{}", relationsStr);
      }
      throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_CANNOT_BE_DELETED, "5");
    }

    Wrapper<NotificationGroup> wrapper = new LambdaQueryChainWrapper<>(this.baseMapper).in(
        NotificationGroup::getNotificationGroupId, notificationGroupId).getWrapper();
    List<NotificationGroup> notificationGroupList = this.baseMapper.selectList(wrapper);
    ArrayList<NotificationGroupVO> voList = notificationGroupList.stream().map(o -> {
      NotificationGroupVO vo = new NotificationGroupVO();
      BeanUtils.copyProperties(o, vo);
      return vo;
    }).collect(Collectors.toCollection(ArrayList::new));
    this.baseMapper.delete(wrapper);
    return voList;
  }

  @Cacheable(value = NOTIFICATION_RULE_CONFIG_CACHE_VALUE)
  public NotificationRuleConfig getNotificationRuleConfigByPolicy(String policyId, PolicyClassEnum policyClass) {
    return this.generateByPolicy(policyId, policyClass);
  }

  /**
   * 分布式配置导入后，清空配置缓存
   *
   * @author spike.wang
   * @date 2023/9/20 10:17
   */
  @EventListener(ConfigImportEvent.class)
  @CacheEvict(value = NotificationGroupService.NOTIFICATION_RULE_CONFIG_CACHE_VALUE, allEntries = true)
  public void clearCache() {
    log.info("通知配置缓存已清空");
  }

  /**
   * 获取脆弱性策略 或 行为策略 对应的通知配置。
   *
   * @param policyId    策略主键ID
   * @param policyClass 策略类型
   *
   * @return com.dbappsecurity.aas.module.rule.action.entity.NotificationRule
   *
   * @author stream.shen
   * @date 2022/12/20 14:00
   */
  private NotificationRuleConfig generateByPolicy(String policyId, PolicyClassEnum policyClass) {
    NotificationRuleConfig notificationRuleConfig = new NotificationRuleConfig();
    try {
      String policyNotificationJsonStr = "{}";
      switch (policyClass) {
        case FRAGILITY:
          PolicyFragility policyFragility = policyFragilityService.getById(policyId);
          if (ObjectUtil.isNotNull(policyFragility)) {
            policyNotificationJsonStr = policyFragility.getPolicyFragilityNotification();
          }
          break;
        case BEHAVIOR:
          PolicyBehavior policyBehavior = policyBehaviorService.getById(policyId);
          if (ObjectUtil.isNotNull(policyBehavior)) {
            policyNotificationJsonStr = policyBehavior.getPolicyBehaviorNotification();
          }
          break;
        default:
      }
      PolicyNotificationGroupConfig policyNotificationGroupConfig = JSONObject.parseObject(policyNotificationJsonStr,
          PolicyNotificationGroupConfig.class);
      List<String> dingtalkNotificationGroupIdList = policyNotificationGroupConfig.getDingtalkNotificationGroupIdList();
      convert(notificationRuleConfig, dingtalkNotificationGroupIdList, NotificationChannelEnum.DINGTALK);
      List<String> mailNotificationGroupIdList = policyNotificationGroupConfig.getMailNotificationGroupIdList();
      convert(notificationRuleConfig, mailNotificationGroupIdList, NotificationChannelEnum.MAIL);
      List<String> smsNotificationGroupIdList = policyNotificationGroupConfig.getSmsNotificationGroupIdList();
      convert(notificationRuleConfig, smsNotificationGroupIdList, NotificationChannelEnum.SMS);
    } catch (Exception e) {
      log.error("获取脆弱性策略 或 行为策略 对应的通知配置异常，策略ID为{}，策略类型为{}，默认返回空数据", policyId, policyClass, e);
      return new NotificationRuleConfig();
    }

    return notificationRuleConfig;
  }

  /**
   * 转换函数
   *
   * @param notificationRuleConfig  下发给后端的通知规则对象
   * @param notificationGroupIdList 通知分组主键ID集合
   * @param channelEnum             通知发送枚举
   *
   * @return void
   *
   * @author stream.shen
   * @date 2023/1/3 17:42
   */
  private void convert(NotificationRuleConfig notificationRuleConfig, List<String> notificationGroupIdList,
      NotificationChannelEnum channelEnum) {
    List<DingtalkNotificationConfig> dingtalkNotificationConfigList;
    List<MailNotificationConfig> mailNotificationConfigList;
    List<SmsNotificationConfig> smsNotificationConfigList;
    if (CollectionUtil.isNotEmpty(notificationGroupIdList)) {
      List<NotificationGroup> notificationGroupList = new LambdaQueryChainWrapper<>(
          this.getBaseMapper()).eq(NotificationGroup::getNotificationGroupChannel, channelEnum)
          .in(NotificationGroup::getNotificationGroupId, notificationGroupIdList).list();
      switch (channelEnum) {
        case DINGTALK:
          dingtalkNotificationConfigList = notificationGroupList.stream().map(el -> {
            try {
              return JSONObject.parseObject(el.getNotificationGroupConfig(), DingtalkNotificationConfig.class);
            } catch (Exception e) {
              log.error("将数据库json格式字符串转换为DingtalkNotificationConfig对象异常，默认返回null，将被过滤，原始数据库字符串为：{}",
                  el.getNotificationGroupConfig(), e);
              return null;
            }
          }).filter(ObjectUtil::isNotNull).collect(Collectors.toList());
          notificationRuleConfig.setDingtalkNotificationConfig(dingtalkNotificationConfigList);
          break;
        case MAIL:
          mailNotificationConfigList = notificationGroupList.stream().map(el -> {
            try {
              return JSONObject.parseObject(el.getNotificationGroupConfig(), MailNotificationConfig.class);
            } catch (Exception e) {
              log.error("将数据库json格式字符串转换为MailNotificationConfig对象异常，默认返回null，将被过滤，原始数据库字符串为：{}",
                  el.getNotificationGroupConfig(), e);
              return null;
            }
          }).filter(ObjectUtil::isNotNull).collect(Collectors.toList());
          notificationRuleConfig.setMailNotificationConfig(mailNotificationConfigList);
          break;
        case SMS:
          smsNotificationConfigList = notificationGroupList.stream().map(el -> {
            try {
              return JSONObject.parseObject(el.getNotificationGroupConfig(), SmsNotificationConfig.class);
            } catch (Exception e) {
              log.error("将数据库json格式字符串转换为SmsNotificationConfig对象异常，默认返回null，将被过滤，原始数据库字符串为：{}",
                  el.getNotificationGroupConfig(), e);
              return null;
            }
          }).filter(ObjectUtil::isNotNull).collect(Collectors.toList());
          notificationRuleConfig.setSmsNotificationConfig(smsNotificationConfigList);
          break;
      }
    }
  }

}
