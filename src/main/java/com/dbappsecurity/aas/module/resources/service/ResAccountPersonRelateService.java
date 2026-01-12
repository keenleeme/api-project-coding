package com.dbappsecurity.aas.module.resources.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Snowflake;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.module.resources.entity.ResAccountPersonRelate;
import com.dbappsecurity.aas.module.resources.mapper.ResAccountPersonRelateMapper;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * 账号与人员信息关系 服务类
 *
 * @author zhen.li
 * @createTime 2022/08/25 15:45:00
 */
@Service
public class ResAccountPersonRelateService extends ServiceImpl<ResAccountPersonRelateMapper, ResAccountPersonRelate> {

  private final Snowflake snowflake;

  public ResAccountPersonRelateService(Snowflake snowflake) {
    this.snowflake = snowflake;
  }

  /**
   * 根据人员信息ID和账号资源ID查询绑定关系
   *
   * @param accountId 账号资源ID
   * @param personId  人员信息ID
   *
   * @return com.dbappsecurity.aas.module.resources.entity.ResAccountPersonRelate
   *
   * @author zhen.li
   * @date 2022/9/6 16:15
   */
  public ResAccountPersonRelate getByAccountIdAndPersonId(String accountId, String personId) {
    return new LambdaQueryChainWrapper<>(this.baseMapper)
        .eq(ResAccountPersonRelate::getAccountId, accountId)
        .eq(ResAccountPersonRelate::getPersonId, personId)
        .one();
  }

  /**
   * 分批保存账号与人员信息关系，忽略冲突，用于大量入库，无需关心关系是否已存在
   *
   * @param accountIds 账号ID列表
   *
   * @return int 实际入库的总条数
   *
   * @author spike.wang
   * @date 2024/3/22 22:11
   */
  public int batchSaveAccountPersonRelateIgnoreConflict(List<Long> accountIds) {
    int totalInsertRecords = 0;
    for (List<Long> batchAccountIdList : CollUtil.split(accountIds, 1000)) {
      List<ResAccountPersonRelate> resAccountPersonRelates = this.baseMapper.generateResAccountPersonByAccountIds(
          batchAccountIdList);
      if (CollUtil.isNotEmpty(resAccountPersonRelates)) {
        for (ResAccountPersonRelate resAccountPersonRelate : resAccountPersonRelates) {
          resAccountPersonRelate.setId(snowflake.nextIdStr());
        }
        totalInsertRecords += this.baseMapper.insertResAccountPersonIgnoreConflict(resAccountPersonRelates);
      }
    }

    return totalInsertRecords;
  }
}
