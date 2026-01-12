package com.dbappsecurity.aas.module.risk.behavior.entity;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.dbappsecurity.aas.module.dict.ip.entity.DictIp;
import com.dbappsecurity.aas.module.dict.ip.mapper.DictIpMapper;
import com.dbappsecurity.aas.module.resources.entity.enums.EnableStatusEnum;
import com.dbappsecurity.aas.module.risk.behavior.entity.IpDictQuery.IpBetween;
import com.fasterxml.jackson.databind.util.StdConverter;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.apache.commons.net.util.SubnetUtils;

/**
 * 网段ID转换查询条件转换器
 *
 * @author stream.shen
 * @ClassName IpDictId2QueryConverter.java
 * @createTime 2024/1/10 9:58:00
 */
public class IpDictId2QueryConverter extends StdConverter<String, IpDictQuery> {

  private static DictIpMapper dictIpMapper;

  public IpDictId2QueryConverter() {
    if(dictIpMapper == null){
      dictIpMapper = SpringUtil.getBean(DictIpMapper.class);
    }
  }

  @Override
  public IpDictQuery convert(String s) {
    if(CharSequenceUtil.isBlank(s)){
      return null;
    }

    if("-1".equals(s)){
      //查询互联网网段，即所有启用的网段的反面
      List<String> ipDictExpressionList = new LambdaQueryChainWrapper<>(dictIpMapper).eq(DictIp::getIpDictStatus, EnableStatusEnum.ENABLE)
          .list().stream().map(DictIp::getIpDictExpression).filter(CharSequenceUtil::isNotBlank).collect(Collectors.toList());
      return generateIpDictQuery(ipDictExpressionList,true);
    }else {
      List<String> ipDictExpressionList = new LambdaQueryChainWrapper<>(dictIpMapper)
          .eq(DictIp::getIpDictId,s)
          .list().stream().map(DictIp::getIpDictExpression).filter(CharSequenceUtil::isNotBlank).collect(Collectors.toList());
      return generateIpDictQuery(ipDictExpressionList,false);
    }
  }

  public static IpDictQuery generateIpDictQuery(List<String> ipDictExpressionList,boolean isReverse) {
    if (CollectionUtil.isEmpty(ipDictExpressionList)) {
      return null;
    }
    Set<String> ipEqSet = new HashSet<>();
    Set<IpBetween> ipBetweenSet = new HashSet<>();
    for (String ipDictExpression : ipDictExpressionList) {
      for (String string : CharSequenceUtil.split(ipDictExpression, StringPool.COMMA)) {
        if (CharSequenceUtil.contains(string, StringPool.DASH)) {
          //范围
          List<String> list = CharSequenceUtil.split(string, StringPool.DASH);
          ipBetweenSet.add(new IpBetween(list.get(0), list.get(1)));
        } else if (CharSequenceUtil.contains(string, StringPool.ASTERISK)) {
          //占位符*
          String startIp = CharSequenceUtil.replace(string, StringPool.ASTERISK, "0");
          String endIp = CharSequenceUtil.replace(string, StringPool.ASTERISK, "255");
          ipBetweenSet.add(new IpBetween(startIp, endIp));
        } else if (CharSequenceUtil.contains(string, StringPool.SLASH)) {
          //掩码
          SubnetUtils subnetUtils = new SubnetUtils(string);
          ipBetweenSet.add(new IpBetween(subnetUtils.getInfo().getLowAddress(), subnetUtils.getInfo().getHighAddress()));
        } else {
          //精确查询
          ipEqSet.add(string);
        }
      }
    }
    return new IpDictQuery(isReverse, ipEqSet, ipBetweenSet);
  }

}
