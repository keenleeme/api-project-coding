package com.dbappsecurity.aas.module.search.condition.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.text.StrPool;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.dbappsecurity.aas.module.search.condition.entity.SearchCondition;
import com.dbappsecurity.aas.module.search.condition.mapper.SearchConditionMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 视图查询 服务类
 *
 * @author zhen.li
 * @createTime 2024/03/04 19:27:00
 */
@Slf4j
@Service
public class SearchConditionService extends ServiceImpl<SearchConditionMapper, SearchCondition> {

  private static final String DEPARTMENT_ID = "departmentId";
  private static final String API_ID = "apiId";
  private static final String APP_ID = "appId";

  /**
   * 应用资源合并后，处理查询视图
   *
   * @param srcResAppId     合并后的应用资源ID
   * @param targetResAppIds 需要被合并掉的应用资源ID集合
   *
   * @author zhen.li
   * @date 2024/3/5 19:20
   */
  public void handleSearchConditionAfterAppMerge(String srcResAppId, List<String> targetResAppIds) {
    try {
      this.handleSearchConditionByFieldsForMerged(srcResAppId, targetResAppIds, APP_ID);
    } catch (Exception e) {
      log.error("应用资源合并后，处理查询视图异常", e);
    }
  }

  /**
   * API资源合并后，处理查询视图
   *
   * @param srcResApiId     合并后的API资源ID
   * @param targetResApiIds 需要被合并掉的API资源ID集合
   *
   * @author zhen.li
   * @date 2024/3/5 19:21
   */
  public void handleSearchConditionAfterApiMerge(String srcResApiId, List<String> targetResApiIds) {
    try {
      this.handleSearchConditionByFieldsForMerged(srcResApiId, targetResApiIds, API_ID);
    } catch (Exception e) {
      log.error("API资源合并后，处理查询视图异常", e);
    }
  }

  /**
   * 资源合并后，根据属性字段处理查询视图
   *
   * @param srcFieldId     资源属性ID
   * @param targetFieldIds 需要被合并的资源ID集合
   * @param fieldName      属性字段
   *
   * @author zhen.li
   * @date 2024/3/5 19:21
   */
  private void handleSearchConditionByFieldsForMerged(String srcFieldId, Collection<String> targetFieldIds,
      String fieldName) {
    for (String fieldId : targetFieldIds) {
      List<SearchCondition> searchConditionList = this.baseMapper.findSearchConditionByFields(fieldName,
          fieldId);
      if (CollUtil.isNotEmpty(searchConditionList)) {
        for (SearchCondition searchCondition : searchConditionList) {
          JSONObject searchConditionJson = this.parseObject(searchCondition.getSearchConditon());
          String fieldValue = searchConditionJson.getString(fieldName);
          Set<String> fieldIdSet = CollUtil.newHashSet(CharSequenceUtil.split(fieldValue, StrPool.COMMA));
          fieldIdSet.add(srcFieldId);
          if (!srcFieldId.equals(fieldId)) {
            fieldIdSet.remove(fieldId);
          }
          String fieldValue2 = CollUtil.join(fieldIdSet, StrPool.COMMA);
          searchConditionJson.put(fieldName, fieldValue2);
          searchCondition.setSearchConditon(this.toJSONString(searchConditionJson));
          baseMapper.updateById(searchCondition);
        }
      }
    }
  }

  /**
   * 执行资产过滤清理应用资源后，处理查询视图
   *
   * @param resAppIds 应用资源ID
   *
   * @author zhen.li
   * @date 2024/3/5 19:23
   */
  public void handleSearchConditionAfterAppDeleted(List<String> resAppIds) {
    try {
      this.handleSearchConditionByFieldsForDeleted(resAppIds, APP_ID);
    } catch (Exception e) {
      log.error("执行资产过滤清理应用资源后，处理查询视图异常", e);
    }
  }

  /**
   * 执行资产过滤清理API资源后，处理查询视图
   *
   * @param resApiIds API资源ID
   *
   * @author zhen.li
   * @date 2024/3/5 19:24
   */
  public void handleSearchConditionAfterApiDeleted(List<String> resApiIds) {
    try {
      this.handleSearchConditionByFieldsForDeleted(resApiIds, API_ID);
    } catch (Exception e) {
      log.error("执行资产过滤清理API资源后，处理查询视图异常", e);
    }
  }

  /**
   * 组织架构删除后，账号资源页面配置了组织架构ID的查询视图需要处理
   *
   * @param dictDepartmentIds 组织架构ID集合
   *
   * @author zhen.li
   * @date 2024/3/4 19:39
   */
  public void handleSearchConditionAfterDepartmentDeleted(Collection<String> dictDepartmentIds) {
    try {
      this.handleSearchConditionByFieldsForDeleted(dictDepartmentIds, DEPARTMENT_ID);
    } catch (Exception e) {
      log.error("组织架构删除后，处理查询视图异常", e);
    }
  }

  /**
   * 资源删除后，处理查询视图
   *
   * @param fieldIds  资源属性ID集合
   * @param fieldName 资源属性字段
   *
   * @author zhen.li
   * @date 2024/3/5 19:24
   */
  private void handleSearchConditionByFieldsForDeleted(Collection<String> fieldIds, String fieldName) {
    for (String fieldId : fieldIds) {
      List<SearchCondition> searchConditionList = this.baseMapper.findSearchConditionByFields(fieldName,
          fieldId);
      if (CollUtil.isNotEmpty(searchConditionList)) {
        for (SearchCondition searchCondition : searchConditionList) {
          JSONObject searchConditionJson = this.parseObject(searchCondition.getSearchConditon());
          String fieldValue = searchConditionJson.getString(fieldName);
          List<String> fieldIdList = CharSequenceUtil.split(fieldValue, StrPool.COMMA);
          String fieldValue2 = "";
          if (fieldIdList.size() != 1) {
            fieldIdList.remove(fieldId);
            fieldValue2 = CollUtil.join(fieldIdList, StrPool.COMMA);
          }
          searchConditionJson.put(fieldName, fieldValue2);
          searchCondition.setSearchConditon(this.toJSONString(searchConditionJson));
          baseMapper.updateById(searchCondition);
        }
      }
    }
  }

  private JSONObject parseObject(String str) {
    String replace = str.replace("\\", "");
    String jsonStr = replace.substring(1, replace.length() - 1);
    return JSON.parseObject(jsonStr);
  }

  private String toJSONString(JSONObject jsonObject) {
    return "\"" + jsonObject.toJSONString().replace("\"", "\\\"") + "\"";
  }

}
