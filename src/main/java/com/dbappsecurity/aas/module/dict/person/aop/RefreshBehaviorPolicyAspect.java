package com.dbappsecurity.aas.module.dict.person.aop;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.dbappsecurity.aas.module.dict.department.mapper.DictDepartmentMapper;
import com.dbappsecurity.aas.module.policy.behavior.entity.PolicyBehaviorVO;
import com.dbappsecurity.aas.module.policy.behavior.mapper.PolicyBehaviorMapper;
import java.util.ArrayList;
import java.util.List;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

/**
 * 刷新行为风险策略切面处理类
 *
 * @author zhen.li
 * @ClassName RefreshBehaviorPolicyAspect.java
 * @createTime 2023/6/1 11:14:00
 */
@Aspect
@Component
public class RefreshBehaviorPolicyAspect {

  private final PolicyBehaviorMapper policyBehaviorMapper;
  private final DictDepartmentMapper dictDepartmentMapper;

  public RefreshBehaviorPolicyAspect(PolicyBehaviorMapper policyBehaviorMapper,
      DictDepartmentMapper dictDepartmentMapper) {
    this.policyBehaviorMapper = policyBehaviorMapper;
    this.dictDepartmentMapper = dictDepartmentMapper;
  }

  @Pointcut(value = "@annotation(com.dbappsecurity.aas.module.dict.person.aop.RefreshBehaviorPolicy)")
  public void refresh() {
  }

  /**
   * 在人员进行增删改操作之后，可能相关的部门关联的账号信息也会变更。
   * 如果行为风险策略的行为主体为账号-指定部门，那么指定的部门对应的账号信息变更，accountIdList集合需要做同步变更
   *
   * @author zhen.li
   * @date 2023/6/1 11:26
  */
  @AfterReturning("refresh()")
  public void refreshBehaviorPolicy() {
    // 1、获取所有配置了行为主体为指定部门的行为风险策略
    List<PolicyBehaviorVO> policyBehaviors = policyBehaviorMapper.findPolicyBehaviorWithDepartmentSpecify();
    if (CollUtil.isEmpty(policyBehaviors)) {
      return;
    }

    // 2、提取部门ID集合，根据部门ID查询对应部门最新关联的账号内容信息，并刷新策略行为主体内账号配置
    policyBehaviors.forEach(vo -> {
      JSONObject pbbJson = JSONObject.parseObject(vo.getPolicyBehaviorBody());
      List<String> departmentIdList = JSONArray.parseArray(pbbJson.getString("departmentIds"), String.class);
      if (CollUtil.isEmpty(departmentIdList)) {
        return;
      }
      ArrayList<String> accountValueList = dictDepartmentMapper.findResAccountValueListByDictDepartmentIds(
          departmentIdList);
      pbbJson.put("accountValueList", accountValueList);
      vo.setPolicyBehaviorBody(pbbJson.toJSONString());
      policyBehaviorMapper.updateById(vo);
    });
  }

}
