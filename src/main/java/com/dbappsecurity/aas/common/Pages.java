package com.dbappsecurity.aas.common;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.core.toolkit.ReflectionKit;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.plugins.pagination.PageDTO;
import com.baomidou.mybatisplus.extension.service.IService;
import com.dbappsecurity.aas.common.order.OrderByBuilder;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonValue;
import com.fasterxml.jackson.annotation.JsonView;
import java.io.Serializable;
import java.lang.StackWalker.Option;
import java.lang.StackWalker.StackFrame;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 分页对象及工具
 *
 * @author: DemonJun
 * @date: 2018年12月14日
 **/
@Data
@Accessors(chain = true)
@NoArgsConstructor
public class Pages<T extends Serializable> implements Serializable {

  /**
   * 总数
   */
  @JsonView(PageField.class)
  private Long totalCount;

  /**
   * 当前页码
   */
  @NotNull(message = "当前页码(currentPage)必填")
  @JsonView(PageField.class)
  private Long currentPage;

  /**
   * 页大小
   */
  @NotNull(message = "当前分页每页大小(pageSize)必填")
  @JsonView(PageField.class)
  private Long pageSize;

  /**
   * 排序字段
   */
  @JsonInclude(Include.NON_NULL)
  @JsonView(PageField.class)
  private List<String> orderBy;

  /**
   * 排序方式
   */
  @JsonInclude(Include.NON_NULL)
  @JsonView(PageField.class)
  private List<SortType> sort;


  /**
   * 本页数据
   */
  @JsonView(PageField.class)
  private List<T> data;

  /**
   * 分页模型封装的Model类（Mybatis Plus的Model），用于构建排序条件使用
   */
  @JsonIgnore
  private Class<T> modelClass;

  /**
   * 是否进行 count 查询
   */
  private Boolean searchCount = true;

  public interface PageField extends ApiResponse.CommonField {

  }

  /**
   * 构建空白分页
   *
   * @return com.dbappsecurity.utils.entity.Pages<T> 空白分页
   *
   * @author spike.wang
   * @date 2021/5/13 14:11
   */
  public static <T extends Serializable> Pages<T> emptyPage() {
    return new Pages<T>().setTotalCount(0L).setCurrentPage(0L).setPageSize(0L).setData(Collections.emptyList());
  }

  /**
   * 从MyBatis Plus的分页对象中构建当前分页对象
   *
   * @param mybatisPlusPage MyBatis Plus中的分页对象
   *
   * @return com.dbappsecurity.aas.common.Pages<T> 根据此分页对象构建出的分页对象
   *
   * @author spike.wang
   * @date 2022/4/15 14:59
   */
  public static <T extends Serializable> Pages<T> fromMpPage(Page<T> mybatisPlusPage) {
    return new Pages<T>().setTotalCount(mybatisPlusPage.getTotal()).setPageSize(mybatisPlusPage.getSize())
        .setCurrentPage(mybatisPlusPage.getCurrent()).setData(mybatisPlusPage.getRecords());
  }

  /**
   * 把当前分页对象转为MyBatis Plus的分页对象。如果带排序条件，则从当前线程栈帧中自动推断排序条件的表字段。
   *
   * @return com.baomidou.mybatisplus.extension.plugins.pagination.PageDTO<T> 转换出的MyBatis Plus分页对象
   *
   * @author spike.wang
   * @date 2022/4/15 14:59
   */
  public PageDTO<T> toMpPage() {
    return this.toMpPage(null);
  }


  /**
   * 把当前分页对象转为MyBatis Plus的分页对象
   *
   * @param modelClass 此分页模型数据中的模型类，如果为null，则在需要时根据当前线程栈帧中自动推断
   *
   * @return com.baomidou.mybatisplus.extension.plugins.pagination.PageDTO<T> 转换出的MyBatis Plus分页对象
   *
   * @author spike.wang
   * @date 2022/4/15 14:59
   */
  public PageDTO<T> toMpPage(Class<T> modelClass) {
    PageDTO<T> mpPage;
    if (this.getTotalCount() == null) {
      mpPage = new PageDTO<>(this.getCurrentPage(), this.getPageSize(), this.getSearchCount());
    } else {
      mpPage = new PageDTO<>(this.getCurrentPage(), this.getPageSize(), this.getTotalCount());
    }
    List<OrderItem> orderItems = this.buildOrderItem(modelClass);
    if (CollUtil.isNotEmpty(orderItems)) {
      mpPage.addOrder(orderItems);
    }
    return mpPage;
  }

  /**
   * 根据排序条件，构建Mybatis Plus的排序条目对象
   *
   * @return com.baomidou.mybatisplus.core.metadata.OrderItem 根据排序条件构建出的Mybatis Plus排序条件对象
   *
   * @author spike.wang
   * @date 2022/7/25 22:56
   */
  private List<OrderItem> buildOrderItem(Class<T> modelClass) {
    if (CollUtil.isEmpty(this.orderBy)) {
      return Collections.emptyList();
    }

    //最终要扫描的模型类
    Class<?> finalModelClass;
    if (modelClass != null) {
      finalModelClass = modelClass;
    } else if (this.modelClass != null) {
      finalModelClass = this.modelClass;
    } else {
      Optional<Class<?>> inferModelClassOptional = this.inferModelClass();
      finalModelClass = inferModelClassOptional.orElseThrow(() -> new UnsupportedOperationException(
          "当前分页条件中包含排序条件" + this.orderBy + "，但未手动设置modelClass，根据栈帧自动推断失败，请在代码中手动设置modelClass"));
    }
    List<OrderItem> orderItems = new ArrayList<>();
    for (int i = 0; i < this.orderBy.size(); i++) {
      String orderColumn = OrderByBuilder.getOrderColumn(finalModelClass, this.orderBy.get(i));
      boolean isAsc = this.sort.get(i) == null || SortType.ASC.equals(this.sort.get(i));
      orderItems.add(new OrderItem().setColumn(orderColumn).setAsc(isAsc));
    }

    return orderItems;
  }

  /**
   * 从当前线程的栈帧中推断模型类
   *
   * @return java.util.Optional<java.lang.Class < ?>> 从当前线程的栈帧中推断出的模型类结果
   *
   * @author spike.wang
   * @date 2022/7/25 22:55
   */
  private Optional<Class<?>> inferModelClass() {
    return StackWalker.getInstance(Option.RETAIN_CLASS_REFERENCE).walk(
        s -> s.map(StackFrame::getDeclaringClass).filter(IService.class::isAssignableFrom).findFirst()
            .map(clazz -> (Class<?>) ReflectionKit.getSuperClassGenericType(clazz, IService.class, 0)));
  }

  /**
   * 排序类型
   *
   * @author spike.wang
   * @createTime 2022/7/25 11:42:00
   */
  @Getter
  @AllArgsConstructor
  public enum SortType {

    /**
     * 升序排序
     */
    ASC("asc"),

    /**
     * 降序排序
     */
    DESC("desc");

    /**
     * 排序类型字符
     */
    @JsonValue
    private final String type;

  }

}
