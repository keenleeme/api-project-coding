package com.dbappsecurity.aas.common.json;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.loader.LazyFunLoader;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.dbappsecurity.aas.module.resources.mapper.ResApiMergeLogMapper;
import com.fasterxml.jackson.databind.util.StdConverter;
import java.util.HashSet;
import java.util.List;

/**
 * JSON反序列化逗号分隔的列表值转换器：规整列表格式，去掉多余的逗号、逗号前后的空格等字符，如果规整后没有元素，则置为null
 *
 * @author spike.wang
 * @ClassName CommaListConverter.java
 * @createTime 2022/5/6 14:52:00
 */
public class TraceApiMergedRecordConverter extends StdConverter<String, String> {

  private final LazyFunLoader<ResApiMergeLogMapper> resApiMergeLogMapperLazyFunLoader =
      LazyFunLoader.on(()->SpringUtil.getBean("resApiMergeLogMapper",ResApiMergeLogMapper.class));

  @Override
  public String convert(String value) {
    List<String> splitList = CharSequenceUtil.split(value, ',', true, true);

    if(CollectionUtil.isNotEmpty(splitList)){
      List<String> historyMergedApiIds = this.resApiMergeLogMapperLazyFunLoader.get().findMergedApiIdList(String.join(",", splitList));
      HashSet<String> allResAppIdSet = CollectionUtil.newHashSet(historyMergedApiIds);
      allResAppIdSet.addAll(splitList);
      return String.join(",", allResAppIdSet);
    }else {
      return CollUtil.isEmpty(splitList) ? null : String.join(",", splitList);
    }
  }
}
