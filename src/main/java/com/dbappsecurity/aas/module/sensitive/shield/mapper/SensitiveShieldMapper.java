package com.dbappsecurity.aas.module.sensitive.shield.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dbappsecurity.aas.module.sensitive.shield.entity.SensitiveShield;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.springframework.data.jdbc.repository.query.Query;

/**
 * 敏感数据掩码表 Mapper 接口
 *
 * @author stream.shen
 * @createTime 2024/10/10 15:54:00
 */
@Mapper
public interface SensitiveShieldMapper extends BaseMapper<SensitiveShield> {

  @Select("""
        DO $$
        DECLARE initDataFlag TEXT;
        BEGIN
        SELECT system_config_value INTO initDataFlag FROM t_system_config WHERE system_config_group = 'sensitiveShield' AND system_config_key = 'initDataFlag';
        IF initDataFlag = '0' THEN
        INSERT INTO t_sensitive_shield (sensitive_shield_id, sensitive_shield_regex, sensitive_shield_locate, sensitive_shield_len, sensitive_shield_name, sensitive_shield_name_en, sensitive_shield_status) VALUES
        (1000000000000000001, '[345689]\\d{3}([- ]?\\d{4}){2}[- ]?\\d{3,4}([- ]?\\d{1,3})?', 4, 9, '银行卡号', 'Bank Card Number', 'disable'),
        (1000000000000000002, '[1-9]\\d{5}(18|19|20)\\d{2}(0[1-9]|1[0-2])([0-2][1-9]|10|20|30|31)\\d{3}[0-9X]', 4, 9, '身份证号', 'Identity Number', 'disable'),
        (1000000000000000003, '(\\+86[- ])?1(3[0-9]|4[57]|5[0-35-9]|6[25-7]|7[01378]|8[0-9]|9[1589])(-)?\\d{4}(-)?\\d{4}', 4, 4, '手机号码', 'Phone Number', 'disable'),
        (1000000000000000004, '(\\b)((0\\d{2,3}-\\d{7,8})|(\\(0\\d{2,3}\\)\\d{7,8})|(\\(0\\d{2,3}\\)-\\d{7,8}))(\\b)', 4, 4, '固定电话', 'Landline phone number', 'disable'),
        (1000000000000000005, '(赵|钱|孙|李|周|吴|郑|王|冯|陈|褚|卫|蒋|沈|韩|杨|朱|秦|尤|许|何|吕|施|张|孔|曹|严|华|金|魏|陶|姜|戚|谢|邹|喻|柏|水|窦|章|云|苏|潘|葛|奚|范|彭|郎|鲁|韦|昌|马|苗|凤|花|方|俞|任|袁|柳|酆|鲍|史|唐|费|廉|岑|薛|雷|贺|倪|汤|滕|殷|罗|毕|郝|邬|安|常|乐|于|时|傅|皮|卞|齐|康|伍|余|元|卜|顾|孟|平|黄|和|穆|萧|尹|姚|邵|湛|汪|祁|毛|禹|狄|米|贝|明|臧|计|伏|成|戴|谈|宋|茅|庞|熊|纪|舒|屈|项|祝|董|梁|杜|阮|蓝|闵|席|季|麻|强|贾|路|娄|危|江|童|颜|郭|梅|盛|林|刁|钟|徐|邱|骆|高|夏|蔡|田|樊|胡|凌|霍|虞|万|支|柯|昝|管|卢|莫|经|房|裘|缪|干|解|应|宗|丁|宣|贲|邓|郁|单|杭|洪|包|诸|左|石|崔|吉|钮|龚|程|嵇|邢|滑|裴|陆|荣|翁|荀|羊|於|惠|甄|麴|家|封|芮|羿|储|靳|汲|邴|糜|松|井|段|富|巫|乌|焦|巴|弓|牧|隗|山|谷|车|侯|宓|蓬|全|郗|班|仰|秋|仲|伊|宫|宁|仇|栾|暴|甘|钭|厉|戎|祖|武|符|刘|景|詹|束|龙|叶|幸|司|韶|郜|黎|蓟|薄|印|宿|白|怀|蒲|邰|从|鄂|索|咸|籍|赖|卓|蔺|屠|蒙|池|乔|阴|欎|胥|能|苍|双|闻|莘|党|翟|谭|贡|劳|逄|姬|申|扶|堵|冉|宰|郦|雍|舄|璩|桑|桂|濮|牛|寿|通|边|扈|燕|冀|郏|浦|尚|农|温|别|庄|晏|柴|瞿|阎|充|慕|连|茹|习|宦|艾|鱼|容|向|古|易|慎|戈|廖|庾|终|暨|居|衡|步|都|耿|满|弘|匡|国|文|寇|广|禄|阙|东|殴|殳|沃|利|蔚|越|夔|隆|师|巩|厍|聂|晁|勾|敖|融|冷|訾|辛|阚|那|简|饶|空|曾|毋|沙|乜|养|鞠|须|丰|巢|关|蒯|相|查|後|荆|红|游|竺|权|逯|盖|益|桓|公|仉|督|晋|楚|闫|法|汝|鄢|涂|钦|归|海|岳|帅|缑|亢|况|后|有|琴|商|牟|佘|佴|伯|赏|墨|哈|谯|笪|年|爱|阳|佟|言|福|百|姓|楼|万俟|司马|上官|欧阳|夏侯|诸葛|闻人|东方|赫连|皇甫|尉迟|公羊|澹台|公冶|宗政|濮阳|淳于|单于|太叔|申屠|公孙|仲孙|轩辕|令狐|钟离|宇文|长孙|慕容|鲜于|闾丘|司徒|司空|亓官|司寇|子车|颛孙|端木|巫马|公西|漆雕|乐正|壤驷|公良|拓跋|夹谷|宰父|谷梁|段干|百里|东郭|南门|呼延|羊舌|微生|梁丘|左丘|东门|西门|南宫|第五)[一-龥]{1,6}', 2, 2, '姓名', 'Name', 'disable'),
        (1000000000000000006, '(京|津|沪|渝|冀|豫|云|辽|黑|湘|皖|鲁|新|苏|浙|赣|鄂|桂|甘|晋|蒙|陕|吉|闽|贵|粤|青|藏|川|宁|琼|使|领)\\s*[A-Z]\\s*[A-HJ-NP-Z0-9]{4,5}([A-HJ-NP-Z0-9]|挂|学|警|港|澳)\\s*', 1, 4, '车牌号', 'License plate number', 'disable')
        ON CONFLICT DO NOTHING;
        UPDATE t_system_config SET system_config_value = '1' WHERE system_config_group = 'sensitiveShield' AND system_config_key = 'initDataFlag';
        END IF;
        END
            $$;
      """)
  @Query
  void initSensitiveShieldPreMask();

}
