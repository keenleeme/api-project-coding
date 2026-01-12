package com.dbappsecurity.aas.module.dict.person.service;


import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.text.StrPool;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.enums.SourceEnum;
import com.dbappsecurity.aas.event.ConfigImportEvent;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.dict.department.entity.DictDepartment;
import com.dbappsecurity.aas.module.dict.department.entity.PersonDepartmentRelation;
import com.dbappsecurity.aas.module.dict.department.service.DictDepartmentService;
import com.dbappsecurity.aas.module.dict.department.service.PersonDepartmentRelationService;
import com.dbappsecurity.aas.module.dict.person.entity.DictPerson;
import com.dbappsecurity.aas.module.dict.person.entity.DictPersonBO;
import com.dbappsecurity.aas.module.dict.person.entity.DictPersonQuery;
import com.dbappsecurity.aas.module.dict.person.entity.DictPersonVO;
import com.dbappsecurity.aas.module.dict.person.mapper.DictPersonMapper;
import com.dbappsecurity.aas.module.resources.entity.ResAccount;
import com.dbappsecurity.aas.module.resources.entity.ResAccountPersonRelate;
import com.dbappsecurity.aas.module.resources.service.ResAccountPersonRelateService;
import com.dbappsecurity.aas.module.resources.service.ResAccountService;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


/**
 * 人员信息字典 服务类
 *
 * @author stream.shen
 * @createTime 2022/05/12 09:40:00
 */
@Slf4j
@Service
public class DictPersonService extends ServiceImpl<DictPersonMapper, DictPerson> {

  private final DictDepartmentService dictDepartmentService;

  private final PersonDepartmentRelationService personDepartmentRelationService;

  private final ResAccountService resAccountService;

  private final ResAccountPersonRelateService resAccountPersonRelateService;

  /**
   * 最后一次通过配置同步过来的最大更新时间。用于配置同步时查询增量数据。此时间信息不存盘，保证只要Java重启则必定全量刷新，以解决可能出现的不一致的问题。
   */
  private LocalDateTime lastMaxUpdateTimeFromSync;


  public DictPersonService(DictDepartmentService dictDepartmentService,
      PersonDepartmentRelationService personDepartmentRelationService, ResAccountService resAccountService,
      ResAccountPersonRelateService resAccountPersonRelateService) {
    this.dictDepartmentService = dictDepartmentService;
    this.personDepartmentRelationService = personDepartmentRelationService;
    this.resAccountService = resAccountService;
    this.resAccountPersonRelateService = resAccountPersonRelateService;
  }

  /**
   * 新增人员信息字典
   *
   * @param dictPerson 新增人员信息字典实体对象
   *
   * @return com.dbappsecurity.aas.module.dict.person.entity.DictPerson
   *
   * @author stream.shen
   * @date 2022/5/27 10:27
   */
  @Transactional(rollbackFor = Exception.class)
  public DictPersonBO addDictPerson(DictPersonBO dictPerson) {
    this.baseMapper.insert(dictPerson);
    dictPerson.setDepartmentId(
        this.savePersonDepartmentRelation(dictPerson.getDepartmentId(), dictPerson.getPersonId()));
    this.saveApiAccountRelation(dictPerson.getPersonAccount(), dictPerson.getPersonId());
    return dictPerson;
  }

  /**
   * 修改人员信息字典
   *
   * @param dictPerson 修改人员信息字典实体对象
   *
   * @return com.dbappsecurity.aas.module.dict.person.entity.DictPerson
   *
   * @author stream.shen
   * @date 2022/5/27 10:27
   */
  @Transactional(rollbackFor = Exception.class)
  public DictPersonBO updateDictPerson(DictPersonBO dictPerson) {
    DictPerson person = this.getBaseMapper().selectById(dictPerson.getPersonId());
    if (ObjectUtil.isNull(person)) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_ERROR, "1");
    } else if (!CharSequenceUtil.equals(SourceEnum.USER.getValue(), person.getPersonSource())) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.OPERATION_NOT_EXECUTABLE, "1", "当前人员为系统内置不可进行修改");
    }

    this.updateById(dictPerson);
    dictPerson.setDepartmentId(
        this.savePersonDepartmentRelation(dictPerson.getDepartmentId(), dictPerson.getPersonId()));
    this.saveApiAccountRelation(dictPerson.getPersonAccount(), dictPerson.getPersonId());
    return dictPerson;
  }

  /**
   * 查询人员信息字典列表
   *
   * @param dictPerson 人员信息字典查询条件对象
   *
   * @return com.dbappsecurity.aas.common.Pages<com.dbappsecurity.aas.module.dict.person.entity.DictPersonVO>
   *
   * @author stream.shen
   * @date 2022/5/27 10:27
   */
  public Pages<DictPersonVO> getDictPersonPages(DictPersonQuery dictPerson) {
    Page<DictPersonVO> page = this.baseMapper.findDictPersonPage(dictPerson.getPages().toMpPage(), dictPerson);
    return Pages.fromMpPage(page);
  }

  /**
   * 获取单个人员信息字典
   *
   * @param dictPersonId 人员信息字典ID
   *
   * @return com.dbappsecurity.aas.module.dict.person.entity.DictPersonVO
   *
   * @author stream.shen
   * @date 2022/5/27 10:27
   */
  public DictPersonVO getDictPerson(Long dictPersonId) {
    DictPersonVO dictPersonVO = new DictPersonVO();
    DictPerson dictPerson = this.getById(dictPersonId);
    if (ObjectUtil.isNotNull(dictPerson)) {
      BeanUtils.copyProperties(dictPerson, dictPersonVO);
      dictPersonVO.setDepartmentPath(dictPersonVO.getPersonId());
    } else {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.DATA_ERROR, "1");
    }
    return dictPersonVO;
  }

  /**
   * 删除人员信息字典
   *
   * <br>人员被规则绑定时不可删除
   * <br>人员同单位组织绑定时可以删除，需删除人员和单位组织的关联关系
   *
   * @param dictPersonId 人员信息字典ID，多个ID之间用逗号(,)间隔
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.dict.person.entity.DictPersonVO>
   *
   * @author stream.shen
   * @date 2022/5/27 10:27
   */
  @Transactional(rollbackFor = Exception.class)
  public ArrayList<DictPersonVO> delete(Collection<Long> dictPersonId) {
    if (CollectionUtil.isEmpty(dictPersonId)) {
      return new ArrayList<>(0);
    }

    //查询数据库中存在的数据
    List<DictPerson> dictPersonList = new LambdaQueryChainWrapper<>(this.getBaseMapper()).in(DictPerson::getPersonId,
        dictPersonId).eq(DictPerson::getPersonSource, SourceEnum.USER.getValue()).list();

    //处理返回数据
    ArrayList<DictPersonVO> voList = dictPersonList.stream().map(o -> {
      DictPersonVO vo = new DictPersonVO();
      BeanUtils.copyProperties(o, vo);
      String departmentIdStr = new LambdaQueryChainWrapper<>(personDepartmentRelationService.getBaseMapper()).eq(
              PersonDepartmentRelation::getPersonId, o.getPersonId()).list().stream()
          .map(PersonDepartmentRelation::getDepartmentId).collect(Collectors.joining(StrPool.COMMA));
      vo.setDepartmentId(departmentIdStr);
      return vo;
    }).collect(Collectors.toCollection(ArrayList::new));

    if (CollectionUtil.isNotEmpty(dictPersonList)) {
      List<String> ids = dictPersonList.stream().map(DictPerson::getPersonId).collect(Collectors.toList());
      //删除 人员 同 单位组织 的关联关系
      Wrapper<PersonDepartmentRelation> relationWrapper = new LambdaQueryChainWrapper<>(
          personDepartmentRelationService.getBaseMapper()).in(PersonDepartmentRelation::getPersonId, ids).getWrapper();
      personDepartmentRelationService.getBaseMapper().delete(relationWrapper);
      //删除 人员 同 账号资源  的关联关系
      Wrapper<ResAccountPersonRelate> relateWrapper = new LambdaQueryChainWrapper<>(
          resAccountPersonRelateService.getBaseMapper()).in(ResAccountPersonRelate::getPersonId, ids).getWrapper();
      resAccountPersonRelateService.getBaseMapper().delete(relateWrapper);
      //删除人员信息
      this.baseMapper.deleteByIds(dictPersonList);
    }

    return voList;
  }

  /**
   * 批量 增加 人员与部门组织的关联关系
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.dict.person.entity.DictPersonVO>
   *
   * @author stream.shen
   * @date 2022/5/12 16:50
   */
  @Transactional(rollbackFor = Exception.class)
  public DictPersonVO addBatchRelation(DictPersonBO dictPerson) {
    deleteBatchRelation(dictPerson);
    return operationBathRelation(dictPerson, (s1, s2) -> {
      List<PersonDepartmentRelation> relationList = s2.get().flatMap(department -> s1.get().map(
          person -> new PersonDepartmentRelation().setDepartmentId(department.getDepartmentId())
              .setPersonId(person.getPersonId()))).collect(Collectors.toList());
      personDepartmentRelationService.saveBatch(relationList);
    });
  }

  /**
   * 批量 删除 人员与部门组织的关联关系
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.dict.person.entity.DictPersonVO>
   *
   * @author stream.shen
   * @date 2022/5/12 16:50
   */
  @Transactional(rollbackFor = Exception.class)
  public DictPersonVO deleteBatchRelation(DictPersonBO dictPerson) {
    return operationBathRelation(dictPerson, (s1, s2) -> {
      Wrapper<PersonDepartmentRelation> relationWrapper = new LambdaQueryChainWrapper<>(
          personDepartmentRelationService.getBaseMapper()).in(PersonDepartmentRelation::getPersonId,
              s1.get().map(DictPerson::getPersonId).collect(Collectors.toList()))
          .in(PersonDepartmentRelation::getDepartmentId,
              s2.get().map(DictDepartment::getDepartmentId).collect(Collectors.toList())).getWrapper();
      personDepartmentRelationService.getBaseMapper().delete(relationWrapper);
    });
  }

  /**
   * 查询全部人员信息（不分页）
   *
   * @param departmentId           部门组织主键ID，查询此部门组织下的人员，多个部门组织用逗号隔开
   * @param includeChildDepartment 是否包含子部门的数据，true：把所有子部门的人员列表也一起查询出来，false：不查询子部门的人员列表，仅查询直接挂载到此部门的人员列表。默认false
   *
   * @return java.util.ArrayList<com.dbappsecurity.aas.module.dict.person.entity.DictPersonBO>
   *
   * @author stream.shen
   * @date 2022/5/16 17:08
   */
  public ArrayList<DictPersonBO> getAllPerson(Collection<Long> departmentId, boolean includeChildDepartment) {

    List<String> dictDepartmentIdList;
    if (includeChildDepartment) {
      dictDepartmentIdList = dictDepartmentService.getBaseMapper()
          .findUpDownList("down", departmentId.stream().map(String::valueOf).collect(Collectors.toList())).stream()
          .map(DictDepartment::getDepartmentId).collect(Collectors.toList());
    } else {
      dictDepartmentIdList = new LambdaQueryChainWrapper<>(dictDepartmentService.getBaseMapper()).in(
              CollectionUtil.isNotEmpty(departmentId), DictDepartment::getDepartmentId, departmentId).list().stream()
          .map(DictDepartment::getDepartmentId).collect(Collectors.toList());
    }

    if (CollectionUtil.isNotEmpty(dictDepartmentIdList)) {
      List<String> personIdList = new LambdaQueryChainWrapper<>(personDepartmentRelationService.getBaseMapper()).in(
              PersonDepartmentRelation::getDepartmentId, dictDepartmentIdList).list().stream()
          .map(PersonDepartmentRelation::getPersonId).collect(Collectors.toList());
      return this.baseMapper.findDictPersonPage(new Page(), new DictPersonQuery().setPersonIdList(personIdList))
          .getRecords().stream().map(el -> {
            DictPersonBO bo = new DictPersonBO();
            BeanUtils.copyProperties(el, bo);
            return bo;
          }).collect(Collectors.toCollection(ArrayList::new));
    } else {
      return new ArrayList<>(0);
    }
  }

  /**
   * 新增人员同单位组织关联关系关系 并 删除原先的关联关系
   * <br>
   * <ul>
   *   <li>1.1.验证修改的departmentId是否有效</li>
   *   <li>1.1.1如果有效则删除原关联关系，新增新的关联关系</li>
   *   <li>1.1.2.否则不进行处理</li>
   * </ul>
   *
   * @param sourceDepartmentIdStr 期望新绑定的单位组织主键ID字符串(英文逗号拼接)
   * @param personId              人员主键ID
   *
   * @return String 最终绑定的 单位 主键，用英文逗号分隔
   *
   * @author stream.shen
   * @date 2022/5/12 14:09
   */
  private String savePersonDepartmentRelation(String sourceDepartmentIdStr, String personId) {
    String effectiveDepartmentIdStr = "";
    List<String> departmentIdList = CharSequenceUtil.split(sourceDepartmentIdStr, StringPool.COMMA, 0, true, true);
    if (CollectionUtil.isNotEmpty(departmentIdList)) {
      //1.1.验证修改的departmentId是否有效
      List<DictDepartment> dictDepartmentList = new LambdaQueryChainWrapper<>(dictDepartmentService.getBaseMapper()).in(
          DictDepartment::getDepartmentId, departmentIdList).list();
      if (CollectionUtil.isNotEmpty(dictDepartmentList)) {
        //1.1.1如果有效则删除原关联关系，新增新的关联关系
        effectiveDepartmentIdStr = dictDepartmentList.stream().map(DictDepartment::getDepartmentId).map(String::valueOf)
            .collect(Collectors.joining(StringPool.COMMA));
        log.debug("当前请求最终有效的单位组织主键为{}", effectiveDepartmentIdStr);

        Wrapper<PersonDepartmentRelation> relationWrapper = new LambdaQueryChainWrapper<>(
            personDepartmentRelationService.getBaseMapper()).eq(PersonDepartmentRelation::getPersonId, personId)
            .getWrapper();
        personDepartmentRelationService.getBaseMapper().delete(relationWrapper);

        List<PersonDepartmentRelation> personDepartmentRelationList = dictDepartmentList.stream()
            .map(el -> new PersonDepartmentRelation().setDepartmentId(el.getDepartmentId()).setPersonId(personId))
            .collect(Collectors.toList());
        personDepartmentRelationService.saveBatch(personDepartmentRelationList);
      } else {
        //1.1.2.不存在有效部门主键ID，不进行处理
        log.debug("当前请求不存在有效的单位组织主键，不进行单位和人员之间的绑定；入参departmentId为{}", sourceDepartmentIdStr);
      }
    }
    return effectiveDepartmentIdStr;
  }

  /**
   * 新增人员同账号资源关联关系  并删除原先的关联关系
   *
   * @param sourceAccountValues 期望新绑定的资源账号值(英文逗号拼接)
   * @param personId            人员主键ID
   *
   * @return void
   *
   * @author stream.shen
   * @date 2022/8/26 11:04
   */
  private void saveApiAccountRelation(String sourceAccountValues, String personId) {
    //清空当前personId下的所有账号资源关联数据
    Wrapper<ResAccountPersonRelate> relationWrapper = new LambdaQueryChainWrapper<>(
        resAccountPersonRelateService.getBaseMapper()).eq(ResAccountPersonRelate::getPersonId, personId).getWrapper();
    resAccountPersonRelateService.getBaseMapper().delete(relationWrapper);

    //获取所有的账号资源id
    List<String> accountValues = CharSequenceUtil.split(sourceAccountValues, StringPool.COMMA, 0, true, true);
    if (CollectionUtil.isNotEmpty(accountValues)) {
      List<ResAccount> resAccountList = new LambdaQueryChainWrapper<>(resAccountService.getBaseMapper()).in(
          ResAccount::getAccountValue, accountValues).list();
      if (CollectionUtil.isNotEmpty(resAccountList)) {
        List<ResAccountPersonRelate> resAccountPersonRelates = resAccountList.parallelStream().map(el -> {
          ResAccountPersonRelate relate = new ResAccountPersonRelate();
          relate.setAccountId(el.getAccountId());
          relate.setPersonId(personId);
          return relate;
        }).collect(Collectors.toList());
        resAccountPersonRelateService.saveBatch(resAccountPersonRelates);
      } else {
        log.debug("当前请求不存在有效的API账号资源主键，不进行账号资源和人员之间的绑定；入参sourceAccountValues为{}", sourceAccountValues);
      }
    }
  }

  private DictPersonVO operationBathRelation(DictPersonBO dictPerson,
      BiConsumer<Supplier<Stream<DictPerson>>, Supplier<Stream<DictDepartment>>> biConsumer) {
    List<String> personIdList = CharSequenceUtil.split(dictPerson.getPersonId(), StringPool.COMMA, 0, true, true);
    List<String> departmentIdList = CharSequenceUtil.split(dictPerson.getDepartmentId(), StringPool.COMMA, 0, true,
        true);
    if (CollectionUtil.isEmpty(personIdList) || CollectionUtil.isEmpty(departmentIdList)) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.INTERFACE_INPUT_PARAMETER_EXCEPTION, "2",
          "部门组织ID(departmentId)和人员ID(personId)", "必须同时存在有效主键ID");
    }
    List<DictPerson> personList = new LambdaQueryChainWrapper<>(this.getBaseMapper()).in(DictPerson::getPersonId,
        personIdList).list();
    List<DictDepartment> departmentList = new LambdaQueryChainWrapper<>(dictDepartmentService.getBaseMapper()).in(
        DictDepartment::getDepartmentId, departmentIdList).list();
    Supplier<Stream<DictPerson>> personStreamSupplier = personList::stream;
    Supplier<Stream<DictDepartment>> departmentStreamSupplier = departmentList::stream;

    biConsumer.accept(personStreamSupplier, departmentStreamSupplier);

    String departmentId = departmentStreamSupplier.get().map(DictDepartment::getDepartmentId).map(String::valueOf)
        .collect(Collectors.joining(StringPool.COMMA));
    String departmentName = departmentStreamSupplier.get().map(DictDepartment::getDepartmentName)
        .collect(Collectors.joining(StringPool.COMMA));
    String personId = personStreamSupplier.get().map(DictPerson::getPersonId).map(String::valueOf)
        .collect(Collectors.joining(StringPool.COMMA));
    String personName = personStreamSupplier.get().map(DictPerson::getPersonName)
        .collect(Collectors.joining(StringPool.COMMA));
    return (DictPersonVO) new DictPersonVO().setDepartmentId(departmentId).setDepartmentName(departmentName)
        .setPersonId(personId).setPersonName(personName);
  }

  /**
   * 根据账号内容匹配人员信息数据
   *
   * @param accountValue 账号内容
   *
   * @return java.util.List<java.lang.String>
   *
   * @author zhen.li
   * @date 2022/9/6 16:00
   */
  public List<String> getDictPersonIds(String accountValue) {
    return this.list().stream().filter(v -> {
      String personAccount = v.getPersonAccount();
      return CollUtil.toList(personAccount.split(",")).contains(accountValue);
    }).map(DictPerson::getPersonId).collect(Collectors.toList());
  }


  @EventListener(ConfigImportEvent.class)
  public void refreshAccountRelationAfterSync() {
    log.info("配置同步刷新人员账号关系开始");
    //构建查询条件，查询出自从上次更新之后，这次同步期间更新的人员列表
    Wrapper<DictPerson> newDictPersonQueryWrapper = new LambdaQueryChainWrapper<>(this.getBaseMapper()).select(
            DictPerson::getPersonId, DictPerson::getPersonAccount)
        //如果内存中没有记录上次更新时间，则认为是Java启动之后的第一次同步，直接查全量
        //如果内存中有记录上次更新时间，则根据上次更新时间查询增量
        .gt(this.lastMaxUpdateTimeFromSync != null, DictPerson::getUpdateTime, this.lastMaxUpdateTimeFromSync)
        .getWrapper();
    //这次配置同步更新的人员列表
    List<DictPerson> newDictPersonList = this.list(newDictPersonQueryWrapper);
    //记录一下这次配置同步的更新时间，以供下次配置同步时查询增量列表
    this.lastMaxUpdateTimeFromSync = this.getBaseMapper().findMaxUpdateTime();

    if (CollectionUtil.isEmpty(newDictPersonList)) {
      log.info("不存在需要更新的人员账号信息");
      return;
    }

    for (List<DictPerson> personList : CollectionUtil.split(newDictPersonList, 1000)) {
      List<String> personIds = personList.stream().map(DictPerson::getPersonId).distinct().collect(Collectors.toList());
      //构造新的关联关系
      List<ResAccountPersonRelate> relates = this.resAccountPersonRelateService.getBaseMapper()
          .generateResAccountPerson(personIds);
      //清除t_res_account_person_relate表中涉及到的personId对应的所有数据
      this.resAccountPersonRelateService.remove(
          new LambdaUpdateChainWrapper<>(this.resAccountPersonRelateService.getBaseMapper()).in(
              ResAccountPersonRelate::getPersonId, personIds).getWrapper());
      if(CollectionUtil.isNotEmpty(relates)){
        //批量写入人员账号关联关系
        this.resAccountPersonRelateService.saveBatch(relates, 1000);
        log.info("批量写入账号人员关联关系：{}", relates);
      }
    }
    log.info("配置同步刷新人员账号关系结束");
  }

}
