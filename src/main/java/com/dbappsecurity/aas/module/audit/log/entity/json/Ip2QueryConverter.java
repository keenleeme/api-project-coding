package com.dbappsecurity.aas.module.audit.log.entity.json;

import cn.hutool.core.text.CharSequenceUtil;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.dbappsecurity.aas.module.risk.behavior.entity.IpDictId2QueryConverter;
import com.dbappsecurity.aas.module.risk.behavior.entity.IpDictQuery;
import com.fasterxml.jackson.databind.util.StdConverter;

/**
 * IP转换查询条件转换器
 * 允许使用通配符*和网段范围、子网掩码格式，支持联想
 *
 * @author stream.shen
 * @ClassName Ip2QueryConverter.java
 * @createTime 2024/10/21 13:42:00
 */
public class Ip2QueryConverter  extends StdConverter<String, IpDictQuery>  {

  @Override
  public IpDictQuery convert(String string) {
    if(CharSequenceUtil.isBlank(string)){
      return null;
    }
    return IpDictId2QueryConverter.generateIpDictQuery(
        CharSequenceUtil.split(string, StringPool.COMMA,0,true,true),false);
  }
}
