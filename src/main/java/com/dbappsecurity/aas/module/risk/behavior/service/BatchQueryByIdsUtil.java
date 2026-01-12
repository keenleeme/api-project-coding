package com.dbappsecurity.aas.module.risk.behavior.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.google.common.collect.Iterables;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;

/**
 * 用于实现数据库分批查询并聚合为一个集合
 *
 * @author stream.shen
 * @ClassName IdsQueryUtils.java
 * @createTime 2023/5/8 19:49:00
 */
@Slf4j
@Accessors(chain = true)
public class BatchQueryByIdsUtil<T, V> {

  /**
   * 集合划分大小
   */
  @Setter
  private int size = 3000;

  /**
   * 主键迭代器
   */
  @Setter
  private Supplier<List<T>> idIterableSupplier = ArrayList::new;

  /**
   * 是否开启并行流
   */
  @Setter
  private boolean parallel = false;

  /**
   * 扁平化处理
   */
  @Setter
  private Function<List<T>, Stream<V>> flatMap = ts -> new ArrayList<V>(0).stream();

  /**
   * 处理
   */
  @Setter
  private Function<V, V> map = Function.identity();

  /**
   * 过滤
   */
  @Setter
  private Predicate<V> filter = ObjectUtil::isNotNull;

  /**
   * 排序
   */
  @Setter
  private Comparator<V> sorted = (o1, o2) -> 0;

  private boolean isGroupBy = false;

  private Function<V, String> groupByClassifier;

  private Collector<V, List<V>, V> groupByDownstream;

  public Iterator<V> build() {
    Iterable<T> ids = this.idIterableSupplier.get();
    if (CollectionUtil.isEmpty(ids)) {
      return Collections.emptyIterator();
    }
    Iterable<List<T>> idPartitions = Iterables.partition(ids, this.size);
    Stream<List<T>> idsStream = StreamSupport.stream(idPartitions.spliterator(), this.parallel);
    if (this.isGroupBy) {
      Map<String, V> vMap = idsStream.flatMap(this.flatMap)
          .collect(Collectors.groupingBy(this.groupByClassifier, HashMap::new, this.groupByDownstream));
      Stream<V> vStream = this.parallel ? vMap.values().parallelStream() : vMap.values().stream();
      return vStream.map(this.map).filter(ObjectUtil::isNotNull).filter(this.filter).sorted(this.sorted).iterator();
    } else {
      return idsStream.flatMap(this.flatMap).map(this.map).filter(ObjectUtil::isNotNull)
          .filter(this.filter).sorted(this.sorted).iterator();
    }
  }

  public BatchQueryByIdsUtil<T,V> setGroupBy(Function<V, String> groupByClassifier, Collector<V, List<V>, V> groupByDownstream) {
    this.groupByClassifier = groupByClassifier;
    this.groupByDownstream = groupByDownstream;
    return this.setGroupBy();
  }

  public BatchQueryByIdsUtil<T,V> setGroupByClassifier(Function<V, String> groupByClassifier) {
    this.groupByClassifier = groupByClassifier;
    return this.setGroupBy();
  }

  public BatchQueryByIdsUtil<T,V> setGroupByDownstream(Collector<V, List<V>, V> groupByDownstream) {
    this.groupByDownstream = groupByDownstream;
    return this.setGroupBy();
  }

  public BatchQueryByIdsUtil<T,V> setGroupBy() {
    isGroupBy = this.groupByClassifier != null && this.groupByDownstream != null;
    return this;
  }
}
