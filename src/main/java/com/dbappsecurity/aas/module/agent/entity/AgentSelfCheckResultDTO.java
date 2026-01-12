package com.dbappsecurity.aas.module.agent.entity;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonValue;
import java.util.concurrent.TimeUnit;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.experimental.Accessors;

/**
 * agent自检结果上报DTO
 *
 * @author stream.shen
 * @ClassName AgentSelfCheckResultDTO.java
 * @createTime 2023/11/1 11:46:00
 */
@Data
@Accessors(chain = true)
public class AgentSelfCheckResultDTO {

  /**
   * agent ID
   */
  @JsonIgnore
  private String agentId;

  /**
   * agent IP
   */
  private String agentIp;

  /**
   * agent自检结果
   */
  private String selfCheckResult;

  /**
   * agent自检状态
   */
  @JsonAlias("selfCheckState")
  private Integer selfCheckStateCode;

  /**
   * agent自检转执行状态
   */
  @JsonIgnore
  private SelfCheckStatueEnum selfCheckStatueEnum;

  /**
   * 自检任务开始时间(默认设置自检任务执行的最长时间为5分钟)
   */
  @JsonIgnore
  private volatile long selfCheckStartMillis;

  public AgentSelfCheckResultDTO() {
    this.selfCheckStatueEnum = SelfCheckStatueEnum.RUNNABLE;
  }

  public boolean isTimedOut(){
    return System.currentTimeMillis() - this.selfCheckStartMillis > TimeUnit.MINUTES.toMillis(5);
  }

  @Getter
  @AllArgsConstructor
  enum AgentSelfCheckStateEnum{
    /**
     * 自检成功
     */
    SUCCESS_STATUS("successStatus",0),
    /**
     * 自检超时
     */
    OVERTIME_STATUS("overtimeStatus",1),
    /**
     *失败
     */
    ERROR_STATUS("errorStatus",2);

    /**
     * 状态名称
     */
    @JsonValue
    @EnumValue
    private final String stateName;

    /**
     * 状态码
     */
    private final Integer stateCode;

  }

  public enum SelfCheckStatueEnum{
    /**
     * 可运行，只有可运行才能开始新的一次自检任务
     */
    RUNNABLE,
    /**
     * 任务执行中，任务正在解析，空闲状态时调用接口开始新的自检任务改为该状态
     */
    RUNNING,
    /**
     * 解析完毕，等待前端调用接口获取最新的解析任务，将状态由任务执行中 改为 解析完毕，直到前端调用接口获取解析结果后改为可运行状态，并清空变量
     */
    FINISH
  }

}
