package com.dbappsecurity.aas.module.dispatch.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.hash.MurmurHash;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.annotation.EnumValue;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.fasterxml.jackson.annotation.JsonValue;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;

/**
 * 脆弱性、行为、API划分 策略 检测规则处理器
 *
 * <br>
 * 用于下发到后台数据的处理
 *
 * @author stream.shen
 * @ClassName PolicyRuleHandler.java
 * @createTime 2022/12/20 19:17:00
 */
@Slf4j
public class PolicyCheckRuleConfigHandler {

  public static Result convert(String policyRuleConfig) {
    Result result = new Result();

    if (CharSequenceUtil.isBlank(policyRuleConfig)) {
      log.warn("策略对应的规则配置为空或null");
      return result;
    }

    try {
      PolicyRuleExpressionConfig policyRuleExpressionConfig = JSON.parseObject(policyRuleConfig,
          PolicyRuleExpressionConfig.class);
      //递归这里增加时间限制 防止死循环
      RecurData recurData = CompletableFuture.supplyAsync(() -> recur(policyRuleExpressionConfig, new RecurData()))
          .get(120,
              TimeUnit.SECONDS);
      return result.setRuleInfoList(recurData.getRuleInfoList()).setRuleExpression(recurData.getRuleExpression());
    } catch (JSONException e) {
      log.warn("策略对应的规则配置字符串转换为对象失败，原始字符串为：{}", policyRuleConfig, e);
      return result;
    } catch (CancellationException | ExecutionException | InterruptedException | TimeoutException e) {
      log.warn("策略对应的规则配置递归构造失败，原始字符串为：{}", policyRuleConfig, e);
      return result;
    } catch (Exception e) {
      log.warn("策略对应的规则配置转换失败", e);
      return result;
    }
  }

  /**
   * 递归解析规则对象为表达式
   *
   * @param obj       规则对象
   * @param recurData 上下文信息对象
   *
   * @return RecurData
   *
   * @author stream.shen
   * @date 2022/6/17 12:07
   */
  private static RecurData recur(PolicyRuleExpressionConfig obj, RecurData recurData) {
    if (ObjectUtil.isNull(obj)) {
      return recurData;
    }

    obj.setRuleId(MurmurHash.hash32(String.valueOf(JSONUtil.toJsonStr(obj))) + ":" + recurData.getRuleIndex());

    if (obj.getIsReverse().equals(1)) {
      recurData.appendLeft(StringPool.TILDA);
    }

    if (ObjectUtil.equal(obj.getItemType(), ItemTypeEnum.GROUP)) {
      recurData.appendLeft(StringPool.LEFT_BRACKET);
    } else {
      int index = recurData.getRuleIndex();
      recurData.appendLeft(String.valueOf(index));
      recurData.appendRight(index, obj.getRuleId());
      recurData.appendRuleInfo(index, obj.getRuleInfo());
      recurData.setRuleIndex(index + 1);
    }

    if (CollectionUtil.isNotEmpty(obj.getSubItemList())) {
      for (int i = 0; i < obj.getSubItemList().size(); i++) {
        if (i > 0) {
          recurData.appendLeft(obj.getOperate().getSymbol());
        }
        recur(obj.getSubItemList().get(i), recurData);
      }
    }

    if (ObjectUtil.equal(obj.getItemType(), ItemTypeEnum.GROUP)) {
      recurData.appendLeft(StringPool.RIGHT_BRACKET);
    }

    return recurData;
  }

  /**
   * 处理结果返回类
   */
  @Data
  @Accessors(chain = true)
  public static class Result {

    /**
     * 检测规则集合
     */
    private List<RuleInfo> ruleInfoList = CollectionUtil.empty(List.class);
    /**
     * 检测规则组合表达式·
     */
    private String ruleExpression = CharSequenceUtil.EMPTY;
  }

  /**
   * 策略规则关系类
   * <br>
   * 功能：
   * <ul>
   *   <li>用于将json格式的规则关联关系转换为逻辑表达式。</li>
   * </ul>
   *
   * <b>json格式 同 表达式 说明：</b>
   * <br>
   * <b>json格式：</b>
   * ```json
   * {
   *     "itemType": "group",
   *     "operate": "and",
   *     "isReverse": 1,
   *     "subItemList": [
   *         {
   *             "itemType": "rule",
   *             "isReverse": 0,
   *             "ruleId": "11",
   *             "ruleClass":"",
   *             "ruleConfig":{}
   *         },
   *         {
   *             "itemType": "group",
   *             "operate": "or",
   *             "isReverse": 1,
   *             "subItemList": [
   *                 {
   *                     "itemType": "rule",
   *                     "isReverse": 0,
   *                     "ruleId": "22",
   *                     "ruleClass":"",
   *                     "ruleConfig":{}
   *                 },
   *                 {
   *                     "itemType": "rule",
   *                     "isReverse": 0,
   *                     "ruleId": "33",
   *                     "ruleClass":"",
   *                     "ruleConfig":{}
   *                 }
   *             ]
   *         },
   *         {
   *             "itemType": "rule",
   *             "isReverse": 0,
   *             "ruleId": "44",
   *             "ruleClass":"",
   *             "ruleConfig":{}
   *         }
   *     ]
   * }
   * <br>
   * <b>表达式：</b>
   * ~(0&(1|2)&3)###0=11&1=22&2=33&3=44
   * <br>###分割左右两个子表达式，左边是规则之间关系的逻辑表达式，其中0，1，2是自动生成的序列用于标记规则(遵循前序遍历)。
   * 右边是映射自动生成的规则序列同实际数据库中规则ID的映射关系。
   *
   * @author stream.shen
   * @createTime 2022/6/17 11:46:00
   */
  @Data
  @EqualsAndHashCode(callSuper = true)
  public static class PolicyRuleExpressionConfig extends RuleInfo {

    /**
     * 元素类型
     * <ul>
     *   <li>{@link ItemTypeEnum#GROUP}:表明当前节点为规则组，包含子节点，
     *   即{@link PolicyRuleExpressionConfig#subItemList}应包含至少一个规则节点。</li>
     *   <li>{@link ItemTypeEnum#RULE}:表明当前节点为规则组，不包含子节点，即{@link PolicyRuleExpressionConfig#subItemList}不包含子节点，
     *   并且{@link  PolicyRuleExpressionConfig#ruleId}应该被赋值为对应的规则ID</li>
     * </ul>
     */
    private ItemTypeEnum itemType;
    /**
     * 是否取反(0不取反 1取反)
     */
    private Integer isReverse = 0;
    /**
     * 操作类型
     */
    private OperateEnum operate;
    /**
     * 子节点
     */
    private List<PolicyRuleExpressionConfig> subItemList;

    public RuleInfo getRuleInfo() {
      return new RuleInfo().setRuleId(this.getRuleId()).setRuleConfig(this.getRuleConfig())
          .setRuleClass(this.getRuleClass());
    }
  }

  /**
   * 规则配置信息类
   */
  @Data
  @Accessors(chain = true)
  public static class RuleInfo {

    /**
     * 检测规则主键ID 随机生成
     */
    private String ruleId;

    /**
     * 规则类型
     */
    private String ruleClass;

    /**
     * 检测规则详细配置
     */
    private JSONObject ruleConfig;
  }

  /**
   * 元素类型枚举
   * <br>
   * 规则组：group；规则：rule
   */
  @Getter
  @AllArgsConstructor
  public enum ItemTypeEnum {
    /**
     * 规则组
     */
    GROUP("group"),
    /**
     * 规则
     */
    RULE("rule");

    @EnumValue
    @JsonValue
    private final String value;

  }

  /**
   * 操作符枚举
   * <br>
   * 并且:and &；或者：or |
   */
  @Getter
  @AllArgsConstructor
  public enum OperateEnum {
    /**
     * 并且
     */
    AND("and", "&"),
    /**
     * 或者
     */
    OR("or", "|");

    @EnumValue
    @JsonValue
    private final String value;

    @Getter
    private final String symbol;

  }

  /**
   * 上下文信息类(用于递归过程中保存上下文信息)
   *
   * @author stream.shen
   * @createTime 2022/6/17 11:46:00
   */
  @Data
  public static class RecurData {

    /**
     * 左右子表达式分割符号
     */
    private static final String SPLIT_STR = "###";
    /**
     * 左子表达式
     * <br>
     * 用于存储规则逻辑表达式
     */
    private final StringBuilder leftExpression = new StringBuilder();
    /**
     * 右子表达式
     * <br>
     * 用于存储规则序列值和规则ID的映射关系
     */
    private final Map<Integer, String> rightExpression = new HashMap<>();

    /**
     * 用于存储规则序列值和规则配置对象的映射关系
     */
    private final Map<Integer, RuleInfo> ruleInfoMap = new HashMap<>();

    /**
     * 规则节点序列值
     * <br>
     * 只有规则节点才有对应的序列值
     */
    private int ruleIndex = 1;

    public void appendLeft(String str) {
      leftExpression.append(str);
    }

    public void appendRight(Integer key, String value) {
      rightExpression.put(key, value);
    }

    public void appendRuleInfo(Integer key, RuleInfo ruleInfo) {
      ruleInfoMap.put(key, ruleInfo);
    }

    public String getRuleExpression() {
      return leftExpression + SPLIT_STR + MapUtil.join(rightExpression, "&", "=", true);
    }

    public List<RuleInfo> getRuleInfoList() {
      return CollectionUtil.newArrayList(ruleInfoMap.values());
    }
  }

}
