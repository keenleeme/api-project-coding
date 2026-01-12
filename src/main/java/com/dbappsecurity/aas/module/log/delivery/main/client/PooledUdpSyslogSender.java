package com.dbappsecurity.aas.module.log.delivery.main.client;

import com.cloudbees.syslog.SyslogMessage;
import com.cloudbees.syslog.sender.AbstractSyslogMessageSender;
import com.cloudbees.syslog.sender.TcpSyslogMessageSender;
import com.cloudbees.syslog.sender.UdpSyslogMessageSender;
import jakarta.annotation.Nonnull;
import java.io.IOException;
import java.time.Duration;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.pool2.PooledObject;
import org.apache.commons.pool2.PooledObjectFactory;
import org.apache.commons.pool2.impl.DefaultPooledObject;
import org.apache.commons.pool2.impl.GenericObjectPool;

/**
 * 池化的UDP协议的syslog发送器
 *
 * @author stream.shen
 * @ClassName PooledUdpSyslogSender.java
 * @createTime 2025/9/11 19:16:00
 */
@Slf4j
public class PooledUdpSyslogSender extends AbstractSyslogMessageSender implements PooledObjectFactory<UdpSyslogMessageSender> {

  /**
   * syslog服务端地址
   */
  private String syslogServerHostname;

  /**
   * syslog服务端端口
   */
  private int syslogServerPort;

  /**
   * UDP连接池
   */
  private final GenericObjectPool<UdpSyslogMessageSender> connectionPool;

  public PooledUdpSyslogSender(int poolSize){
    this.connectionPool = this.initConnectionPool(poolSize);
  }

  /**
   * 初始化连接池
   *
   * @param poolSize	连接池大小
   * @return org.apache.commons.pool2.impl.GenericObjectPool<com.cloudbees.syslog.sender.UdpSyslogMessageSender> 初始化出来的连接池
   * @throws
   * @author stream.shen
   * @date 2025/9/11 19:18
  */
  private GenericObjectPool<UdpSyslogMessageSender> initConnectionPool(int poolSize) {
    GenericObjectPool<UdpSyslogMessageSender> objectPool = new GenericObjectPool<>(this);
    objectPool.setMaxTotal(poolSize);
    //永不超限，创建多少条连接，后面就使用多少条
    objectPool.setMaxIdle(poolSize);
    objectPool.setBlockWhenExhausted(true);
    objectPool.setMaxWait(Duration.ofSeconds(10L));

    return objectPool;
  }

  @Override
  public void sendMessage(@Nonnull SyslogMessage message) throws IOException {
    UdpSyslogMessageSender udpSyslogMessageSender;
    try {
      //从连接池里获取对象
      udpSyslogMessageSender = this.connectionPool.borrowObject();
    } catch (Exception e) {
      throw new IOException("UdpSyslog 无法从连接池中获取连接");
    }

    try {
      //发送数据
      udpSyslogMessageSender.sendMessage(message);
    } finally {
      //把连接归还给连接池
      this.connectionPool.returnObject(udpSyslogMessageSender);
    }
  }

  @Override
  public void setSyslogServerHostname(String syslogServerHostname) {
    this.syslogServerHostname = syslogServerHostname;
  }

  @Override
  public void setSyslogServerPort(int syslogServerPort) {
    this.syslogServerPort = syslogServerPort;
  }

  @Override
  public void close() throws IOException {
    this.connectionPool.close();
  }

  @Override
  public void activateObject(PooledObject<UdpSyslogMessageSender> pooledObject) {
    //从连接池中借出连接时无需处理
  }

  @Override
  public void destroyObject(PooledObject<UdpSyslogMessageSender> p) {
    UdpSyslogMessageSender udpSyslogMessageSender = p.getObject();
    try {
      udpSyslogMessageSender.close();
    } catch (Exception e) {
      log.warn("UDP syslog客户端关闭失败，已忽略", e);
    }
  }

  @Override
  public PooledObject<UdpSyslogMessageSender> makeObject() {
    UdpSyslogMessageSender udpSyslogMessageSender = this.makeSender();

    return new DefaultPooledObject<>(udpSyslogMessageSender);
  }

  /**
   * 根据syslog客户端配置参数，构建syslog客户端对象
   *
   * @return com.cloudbees.syslog.sender.TcpSyslogMessageSender 构建出来的syslog客户端对象
   *
   * @author spike.wang
   * @date 2022/3/4 15:14
   */
  private UdpSyslogMessageSender makeSender() {
    UdpSyslogMessageSender udpSyslogMessageSender = new UdpSyslogMessageSender();
    udpSyslogMessageSender.setSyslogServerHostname(this.syslogServerHostname);
    udpSyslogMessageSender.setSyslogServerPort(this.syslogServerPort);
    udpSyslogMessageSender.setDefaultSeverity(this.getDefaultSeverity());
    udpSyslogMessageSender.setDefaultAppName(this.getDefaultAppName());
    udpSyslogMessageSender.setDefaultFacility(this.getDefaultFacility());
    udpSyslogMessageSender.setDefaultMessageHostname(this.getDefaultMessageHostname());
    udpSyslogMessageSender.setMessageFormat(this.getMessageFormat());
    return udpSyslogMessageSender;
  }

  @Override
  public void passivateObject(PooledObject<UdpSyslogMessageSender> pooledObject) {
    //向连接池归还连接时无需处理
  }

  @Override
  public boolean validateObject(PooledObject<UdpSyslogMessageSender> pooledObject) {
    //上层无法验证，只能当场发送
    return true;
  }
}
