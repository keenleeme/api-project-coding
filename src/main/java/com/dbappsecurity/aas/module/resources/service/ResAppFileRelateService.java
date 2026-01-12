package com.dbappsecurity.aas.module.resources.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.module.resources.entity.ResAppFileRelate;
import com.dbappsecurity.aas.module.resources.mapper.ResAppFileRelateMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 应用与文件资源关系服务
 *
 * @author spike.wang
 * @ClassName ResAppFileRelateService.java
 * @createTime 2022/6/30 16:55:00
 */
@Slf4j
@Service
public class ResAppFileRelateService extends ServiceImpl<ResAppFileRelateMapper, ResAppFileRelate> {

  /**
   * 通过应用ID和文件资源ID查找关联关系对象
   *
   * @param appId     应用ID
   * @param fileResId 文件资源ID
   *
   * @return com.dbappsecurity.aas.module.resources.entity.ResAppFileRelate 已存在的关系对象，如果不存在则返回null
   *
   * @author spike.wang
   * @date 2022/6/30 19:26
   */
  public ResAppFileRelate getByAppIdFileResId(String appId, String fileResId) {
    QueryWrapper<ResAppFileRelate> queryWrapper = new QueryWrapper<>();
    queryWrapper.eq(ResAppFileRelate.APP_ID, appId)
        .eq(ResAppFileRelate.FILE_RES_ID, fileResId);

    return this.getOne(queryWrapper, false);
  }
}
