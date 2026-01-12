package com.dbappsecurity.aas.common.json;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.loader.LazyFunLoader;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.dbappsecurity.aas.module.resources.mapper.ResAppMergeRecordLogMapper;
import com.fasterxml.jackson.databind.util.StdConverter;
import java.util.HashSet;
import java.util.List;

/**
 * 追溯APP合并历史出现所有APP主键ID转换器
 *
 * @author spike.wang
 * @ClassName TraceAppMergedRecordConverter.java
 * @createTime 2022/5/6 14:52:00
 */
public class TraceAppMergedRecordConverter extends StdConverter<String, String> {

  private final LazyFunLoader<ResAppMergeRecordLogMapper> resAppMergeRecordLogMapperLazyFunLoader =
      LazyFunLoader.on(() -> SpringUtil.getBean("resAppMergeRecordLogMapper",ResAppMergeRecordLogMapper.class));

  @Override
  public String convert(String value) {
    List<String> splitList = CharSequenceUtil.split(value, ',', true, true);

    if(CollectionUtil.isNotEmpty(splitList)){
      List<String> historyMergedAppIds = this.resAppMergeRecordLogMapperLazyFunLoader.get().findMergeAppIds(String.join(",", splitList));
      HashSet<String> allResAppIdSet = CollectionUtil.newHashSet(historyMergedAppIds);
      allResAppIdSet.addAll(splitList);
      return String.join(",", allResAppIdSet);
    }else {
      return CollUtil.isEmpty(splitList) ? null : String.join(",", splitList);
    }
  }
}
