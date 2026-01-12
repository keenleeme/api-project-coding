package com.dbappsecurity.aas.module.schedule.core;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.dbappsecurity.aas.module.schedule.entity.ScheduleJob;
import com.dbappsecurity.aas.module.schedule.service.ScheduleJobService;
import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import org.apache.commons.text.StringSubstitutor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.stereotype.Component;

/**
 * 定时任务公共父接口
 * <br>
 * {@link IScheduledJob#run()}方法必须抛出异常{@link ScheduledJobResultException}，提供信息给切面{@link ReturningAdviceJobAspect}，
 * 进行定时任务记录日志入库。
 *
 * @author stream.shen
 * @ClassName ScheduledJob.java
 * @createTime 2023/2/21 16:52:00
 */

public interface IScheduledJob extends Runnable {

  Logger log = LoggerFactory.getLogger(IScheduledJob .class);

  /**
   * 定时任务执行函数
   *
   * @return void
   *
   * @author stream.shen
   * @date 2023/3/6 13:30
   */
  void exec() throws InterruptedException;

  /**
   * 获取定时任务单例执行锁
   *
   * @param
   * @return java.util.concurrent.atomic.AtomicBoolean
   * @throws
   * @author stream.shen
   * @date 2023/4/24 10:57
  */
  AtomicBoolean getSingletonExecutionLock();

  /**
   * 对替换数据源做预处理
   *
   * @param data	替换数据源
   * @return void
   * @throws
   * @author stream.shen
   * @date 2023/6/15 10:30
   */
  void dataDeal(Map<String, Object> data);

  /**
   * 必须重写{@link IScheduledJob#run()}不然在
   * {@link
   * ReturningAdviceJobAspect#aroundAdvice2(ProceedingJoinPoint)}
   * 中获取不到子类的类名，写入到数据库t_schedule_job_log表中的schedule_job_id为-1，schedule_job_bean_name为iScheduledJob
   *
   * @return void
   *
   * @author stream.shen
   * @date 2023/3/7 20:55
   */
  @Override
  default void run() {
    if(!this.getSingletonExecutionLock().compareAndSet(true,false)){
      log.warn("当前定时任务{}正在运行，不可同时多个运行",getClassBeanName());
      throw new ScheduleJobMultipleRunsException(getScheduleJob());
    }
    try {
        this.exec();
    } catch (ScheduledJobResultException e) {
      throw e;
    } catch (Exception e) {
      throw new ScheduledJobResultException(0, e.getMessage() + "\n" +Arrays.toString(e.getStackTrace()), this.getScheduleJob());
    }finally {
      this.getSingletonExecutionLock().set(true);
    }
  }

  /**
   * 获取当前类的bean名称
   *
   * @return java.lang.String
   *
   * @author stream.shen
   * @date 2023/3/1 18:34
   */
  default String getClassBeanName() {
    Component component = AnnotationUtils.findAnnotation(this.getClass(), Component.class);
    if (ObjectUtil.isNotNull(component) && CharSequenceUtil.isNotBlank(component.value())) {
      return component.value();
    } else {
      return CharSequenceUtil.lowerFirst(this.getClass().getSimpleName());
    }
  }

  /**
   * 根据当前类bean名称获取对应定时任务实体对象
   *
   * @return com.dbappsecurity.aas.module.schedule.entity.ScheduleJob
   *
   * @author stream.shen
   * @date 2023/3/1 18:40
   */
  default ScheduleJob getScheduleJob() {
    ScheduleJobService scheduleJobService = SpringUtil.getBean("scheduleJobService", ScheduleJobService.class);
    return new LambdaQueryChainWrapper<>(scheduleJobService.getBaseMapper()).eq(
        ScheduleJob::getScheduleJobBeanName, getClassBeanName()).one();
  }

  /**
   * 处理数据查询到的数据，进行模板替换
   *
   * @param data 替换数据源
   * @param template 模板
   * @return com.alibaba.fastjson.JSONObject
   * @throws
   * @author stream.shen
   * @date 2023/6/15 10:29
  */
  default JSONObject dataProcessing(Map<String, Object> data, String template){
    String finalSendMessage = "";
    try {
      this.dataDeal(data);
      StringSubstitutor stringSubstitutor = new StringSubstitutor(data);
      finalSendMessage = stringSubstitutor.replace(template);
      log.debug("{}最终处理获得的数据为：{}",this.getScheduleJob().getScheduleJobName(), finalSendMessage);
      return JSONObject.parseObject(finalSendMessage);
    }catch (Exception e){
      log.error("{}处理数据异常默认返回null此条资源将忽略不进行同步：{}",this.getClassBeanName(), e.getMessage(), e);
      log.info("入参：data-{},\ntemplate-{};最终渲染数据为：{}", JSONObject.toJSONString(data), template, finalSendMessage);
      return null;
    }
  }

  /**
   * 对所有双引号做转义处理（使用双反斜杠做转义）
   * 为了能在HTML中较好的显示，会将</转义为<\/ JSON字符串中不能包含控制字符和未经转义的引号和反斜杠
   *
   * @param str
   * @return java.lang.String
   * @throws
   * @author stream.shen
   * @date 2023/7/25 11:32
  */
  default String quote(String str) {
    if (CharSequenceUtil.isNotBlank(str)) {
      return JSONUtil.quote(str, false);
    } else {
      return "";
    }
  }
}
