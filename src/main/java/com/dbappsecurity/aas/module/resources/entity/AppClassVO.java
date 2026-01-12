package com.dbappsecurity.aas.module.resources.entity;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.text.StrPool;
import com.dbappsecurity.aas.module.resources.entity.enums.AppClassEnum;
import java.io.Serializable;
import java.text.Collator;
import java.util.List;
import java.util.Locale;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 应用类别视图类
 *
 * @author stream.shen
 * @ClassName AppClassVO.java
 * @createTime 2022/6/30 11:10:00
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class AppClassVO implements Serializable {

  /**
   * 应用类别
   */
  private String appClassName;

  /**
   * 应用子类别列表
   */
  private List<String> appSubClasses;

  public AppClassVO(AppClassEnum appClassEnum) {
    if (appClassEnum != null) {
      appClassName = appClassEnum.getValue();
      Collator collator = Collator.getInstance(Locale.ENGLISH);
      appSubClasses = CharSequenceUtil.split(appClassEnum.getSubClassValue(), StrPool.COMMA);
      appSubClasses.sort(collator::compare);
    }
  }
}
