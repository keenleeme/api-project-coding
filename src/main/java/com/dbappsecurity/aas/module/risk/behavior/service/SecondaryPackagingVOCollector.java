package com.dbappsecurity.aas.module.risk.behavior.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSONObject;
import com.dbappsecurity.aas.module.audit.log.entity.json.IntersectionDataTagHitDetailsTypeHandler;
import com.dbappsecurity.aas.module.risk.behavior.entity.SecondaryPackagingVO;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;

/**
 * 数据信息类型(二次封装)行为风险数据库查询实体类收集器，用于第三次对二次封装数据进行聚合
 *
 * @author stream.shen
 * @ClassName SecondaryPackagingVOCollector.java
 * @createTime 2023/3/23 16:25:00
 */
@Slf4j
public class SecondaryPackagingVOCollector implements
    Collector<SecondaryPackagingVO, ArrayList<SecondaryPackagingVO>, SecondaryPackagingVO> {

  /**
   * 最终需要保留的数据标签名称集合
   */
  private final Set<String> keySet;

  public SecondaryPackagingVOCollector(String keyList) {
    this.keySet = new HashSet<>(CharSequenceUtil.split(keyList, ","));
  }

  @Override
  public Supplier<ArrayList<SecondaryPackagingVO>> supplier() {
    return ArrayList::new;
  }

  @Override
  public BiConsumer<ArrayList<SecondaryPackagingVO>, SecondaryPackagingVO> accumulator() {
    return ArrayList::add;
  }

  @Override
  public BinaryOperator<ArrayList<SecondaryPackagingVO>> combiner() {
    return (left, right) -> {
      left.addAll(right);
      return left;
    };
  }

  @Override
  public Function<ArrayList<SecondaryPackagingVO>, SecondaryPackagingVO> finisher() {
    return vos -> {
      if (CollectionUtil.isNotEmpty(vos)) {
        Long visitSum = vos.stream().mapToLong(SecondaryPackagingVO::getApiVisitNum).sum();
        List<Map<String, List<String>>> allIntersectionDataTagHitDetailList = vos.stream()
            .map(SecondaryPackagingVO::getIntersectionDataTagHitDetails).collect(Collectors.toList());
        Map<String, List<String>> finalDataTagHitDetails = new HashMap<>();
        if (CollectionUtil.isNotEmpty(this.keySet)) {
          for (Map<String, List<String>> map : allIntersectionDataTagHitDetailList) {
            for (String s : keySet) {
              finalDataTagHitDetails.put(s,
                  new ArrayList<>(CollectionUtil.unionDistinct(CollectionUtil.defaultIfEmpty(map.get(s),new ArrayList<>()), finalDataTagHitDetails.get(s))));
            }
          }
        } else {
          finalDataTagHitDetails = IntersectionDataTagHitDetailsTypeHandler.intersectionDataTagHitDetails(
              allIntersectionDataTagHitDetailList);
        }
        SecondaryPackagingVO result = new SecondaryPackagingVO();
        BeanUtils.copyProperties(vos.get(0), result);
        return result.setApiVisitNum(visitSum).setIntersectionDataTagHitDetails(finalDataTagHitDetails);
      } else {
        return null;
      }
    };
  }


  @Override
  public Set<Characteristics> characteristics() {
    return Collections.unmodifiableSet(EnumSet.of(Characteristics.UNORDERED));
  }
}
