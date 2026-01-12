package com.dbappsecurity.aas.module.log.delivery.main.client;

import com.cloudbees.syslog.SyslogMessage;
import com.cloudbees.syslog.sender.AbstractSyslogMessageSender;
import com.cloudbees.syslog.sender.TcpSyslogMessageSender;
import jakarta.annotation.Nonnull;
import java.io.IOException;
import java.time.Duration;
import javax.net.ssl.SSLContext;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.pool2.PooledObject;
import org.apache.commons.pool2.PooledObjectFactory;
import org.apache.commons.pool2.impl.DefaultPooledObject;
import org.apache.commons.pool2.impl.GenericObjectPool;

/**
 * 池化的TCP协议的syslog发送器
 *
 * @author spike.wang
 * @ClassName PooledTCPSyslogSender.java
 * @createTime 2022/3/3 22:32:00
 */
@Slf4j
public class PooledTcpSyslogSender extends AbstractSyslogMessageSender implements
    PooledObjectFactory<TcpSyslogMessageSender> {

  /**
   * syslog服务端地址
   */
  private String syslogServerHostname;

  /**
   * syslog服务端端口
   */
  private int syslogServerPort;

  /**
   * SSLContext，用于构建SSL连接
   */
  private final SSLContext sslContext;

  /**
   * TCP连接池
   */
  private final GenericObjectPool<TcpSyslogMessageSender> connectionPool;


  public PooledTcpSyslogSender(int poolSize, SSLContext sslContext){
    this.connectionPool = this.initConnectionPool(poolSize);
    this.sslContext = sslContext;
  }

  /**
   * 初始化连接池
   *
   * @param poolSize 连接池大小
   *
   * @return org.apache.commons.pool2.impl.GenericObjectPool<com.cloudbees.syslog.sender.TcpSyslogMessageSender>
   * 初始化出来的连接池
   *
   * @author spike.wang
   * @date 2022/3/4 14:38
   */
  private GenericObjectPool<TcpSyslogMessageSender> initConnectionPool(int poolSize) {
    GenericObjectPool<TcpSyslogMessageSender> objectPool = new GenericObjectPool<>(this);
    objectPool.setMaxTotal(poolSize);
    //永不超限，创建多少条连接，后面就使用多少条
    objectPool.setMaxIdle(poolSize);
    objectPool.setBlockWhenExhausted(true);
    objectPool.setMaxWait(Duration.ofSeconds(10L));

    return objectPool;
  }


  @Override
  public void sendMessage(@Nonnull SyslogMessage message) throws IOException {
    TcpSyslogMessageSender tcpSyslogMessageSender;
    try {
      //从连接池里获取对象
      tcpSyslogMessageSender = this.connectionPool.borrowObject();
    } catch (Exception e) {
      throw new IOException("TcpSyslog 无法从连接池中获取连接");
    }

    try {
      //发送数据
      tcpSyslogMessageSender.sendMessage(message);
    } finally {
      //把连接归还给连接池
      this.connectionPool.returnObject(tcpSyslogMessageSender);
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
  public void close() {
    this.connectionPool.close();
  }

  @Override
  public PooledObject<TcpSyslogMessageSender> makeObject() {
    TcpSyslogMessageSender tcpSyslogMessageSender = this.makeSender();

    return new DefaultPooledObject<>(tcpSyslogMessageSender);
  }

  /**
   * 根据syslog客户端配置参数，构建syslog客户端对象
   *
   * @return com.cloudbees.syslog.sender.TcpSyslogMessageSender 构建出来的syslog客户端对象
   *
   * @author spike.wang
   * @date 2022/3/4 15:14
   */
  private TcpSyslogMessageSender makeSender() {
    TcpSyslogMessageSender tcpSyslogMessageSender = new TcpSyslogMessageSender();
    tcpSyslogMessageSender.setSyslogServerHostname(this.syslogServerHostname);
    tcpSyslogMessageSender.setSyslogServerPort(this.syslogServerPort);
    tcpSyslogMessageSender.setMaxRetryCount(0);
    tcpSyslogMessageSender.setDefaultSeverity(this.getDefaultSeverity());
    tcpSyslogMessageSender.setDefaultAppName(this.getDefaultAppName());
    tcpSyslogMessageSender.setDefaultFacility(this.getDefaultFacility());
    tcpSyslogMessageSender.setDefaultMessageHostname(this.getDefaultMessageHostname());
    tcpSyslogMessageSender.setMessageFormat(this.getMessageFormat());
    if(this.sslContext != null){
      tcpSyslogMessageSender.setSsl(true);
      tcpSyslogMessageSender.setSSLContext(this.sslContext);
    }
    return tcpSyslogMessageSender;
  }


  @Override
  public void destroyObject(PooledObject<TcpSyslogMessageSender> p) {
    TcpSyslogMessageSender tcpSyslogMessageSender = p.getObject();
    try {
      tcpSyslogMessageSender.close();
    } catch (Exception e) {
      log.warn("TCP syslog客户端关闭失败，已忽略", e);
    }
  }

  @Override
  public boolean validateObject(PooledObject<TcpSyslogMessageSender> p) {
    //上层无法验证，只能当场发送
    return true;
  }

  @Override
  public void activateObject(PooledObject<TcpSyslogMessageSender> p) {
    //从连接池中借出连接时无需处理
  }

  @Override
  public void passivateObject(PooledObject<TcpSyslogMessageSender> p) {
    //向连接池归还连接时无需处理
  }
}
