package com.dbappsecurity.aas.module.resources.service;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.module.resources.entity.ResApiOriginData;
import com.dbappsecurity.aas.module.resources.mapper.ResApiOriginDataMapper;
import java.util.List;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * API资源原始数据表 Service
 *
 * @author spike.wang
 * @ClassName ResApiOriginDataService.java
 * @createTime 2023/5/25 14:43:00
 */
@Slf4j
@Service
public class ResApiOriginDataService extends ServiceImpl<ResApiOriginDataMapper, ResApiOriginData> {

  /**
   * 根据API资源ID获取AP资源原始数据
   *
   * @param apiId API资源ID
   *
   * @return com.dbappsecurity.aas.module.resources.entity.ResApiOriginData 获取到的API资源原始数据，可能为空
   *
   * @author spike.wang
   * @date 2023/5/25 15:38
   */
  public ResApiOriginData getOrBuildByResApiId(String apiId) {
    ResApiOriginData originData = new LambdaQueryChainWrapper<>(this.baseMapper)
        .eq(ResApiOriginData::getApiId, apiId)
        .orderByDesc(ResApiOriginData::getId)
        .last(" limit 1 ")
        .one();
    if (originData == null) {
      originData  = new ResApiOriginData();
      originData.setApiId(apiId)
          .setSip("")
          .setRspCode("");
      this.save(originData);
    }

    return originData;
  }

  /**
   * 合并多个API的sip和响应码等信息
   *
   * @param toApiId       合并到的API资源ID
   * @param fromApiIdList 被合并的API资源ID
   *
   * @author spike.wang
   * @date 2023/5/25 16:35
   */
  public void mergeApiOriginData(String toApiId, List<String> fromApiIdList) {
    ResApiOriginData toOriginData = this.getOrBuildByResApiId(toApiId);
    if (toOriginData == null) {
      toOriginData = new ResApiOriginData()
          .setApiId(toApiId)
          .setSip("")
          .setRspCode("");
    }

    Set<String> toSipSet = toOriginData.generateSipSet();
    Set<String> toRspCodeSet = toOriginData.generateRspCodeSet();

    for (List<String> fromApiIdSubList : CollUtil.split(fromApiIdList, 100)) {
      List<ResApiOriginData> fromList = this.getListByResApiIdList(fromApiIdSubList);
      for (ResApiOriginData resApiOriginData : fromList) {
        Set<String> fromSipSet = resApiOriginData.generateSipSet();
        toSipSet.addAll(fromSipSet);

        Set<String> fromRspCodeSet = resApiOriginData.generateRspCodeSet();
        toRspCodeSet.addAll(fromRspCodeSet);
      }
    }

    toOriginData.saveSipSet(toSipSet)
        .saveRspCodeSet(toRspCodeSet);

    this.saveOrUpdate(toOriginData);
  }


  private List<ResApiOriginData> getListByResApiIdList(List<String> apiIdList) {
    return new LambdaQueryChainWrapper<>(this.baseMapper)
        .in(ResApiOriginData::getApiId, apiIdList)
        .list();
  }

  /**
   * 根据API资源ID查询原始数据
   *
   * @param apiId	API资源ID
   * @return com.dbappsecurity.aas.module.resources.entity.ResApiOriginData
   * @author zhen.li
   * @date 2024/3/15 14:48
  */
  public ResApiOriginData getByResApiId(String apiId) {
    return new LambdaQueryChainWrapper<>(this.baseMapper)
        .eq(ResApiOriginData::getApiId, apiId).one();
  }

  /**
   * 根据API资源ID集合删除原始数据
   *
   * @param apiIdList	API资源ID集合
   * @author zhen.li
   * @date 2024/3/15 14:49
  */
  public void deleteByResApiIdList(List<String> apiIdList) {
    QueryWrapper<ResApiOriginData> wrapper = new QueryWrapper<>();
    wrapper.in(ResApiOriginData.API_ID, apiIdList);
    this.baseMapper.delete(wrapper);
  }

}
