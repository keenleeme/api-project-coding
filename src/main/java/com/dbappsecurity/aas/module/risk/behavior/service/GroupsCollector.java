package com.dbappsecurity.aas.module.risk.behavior.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collector;

/**
 * @author stream.shen
 * @ClassName GroupsCollector.java
 * @createTime 2023/4/23 9:28:00
 */
public class GroupsCollector<T> implements Collector<T, List<T>,T> {

  private final Function<List<T>, T> finisher;

  public GroupsCollector(Function<List<T>, T> finisher) {
    this.finisher = finisher;
  }

  @Override
  public Supplier<List<T>> supplier() {
    return ArrayList::new;
  }

  @Override
  public BiConsumer<List<T>, T> accumulator() {
    return List::add;
  }

  @Override
  public BinaryOperator<List<T>> combiner() {
    return (left, right) -> {
      left.addAll(right);
      return left;
    };
  }

  @Override
  public Function<List<T>, T> finisher() {
    return this.finisher;
  }

  @Override
  public Set<Characteristics> characteristics() {
    return Collections.unmodifiableSet(EnumSet.of(Characteristics.UNORDERED));
  }
}
