package com.dbappsecurity.aas.module.resources.entity.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 应用服务类型枚举
 *
 * @author stream.shen
 * @ClassName AppClassEnum.java
 * @createTime 2022/6/30 11:14:00
 */
@Getter
@AllArgsConstructor
public enum AppClassEnum {

  /**
   * 应用类
   */
  APP("应用类","WEB服务器,邮件服务器,FTP服务器,数据库服务器,应用服务器");


  ///**
  // * WEB服务器
  // */
  //WEB_SERVER("WEB服务器", "http,https"),
  ///**
  // * DNS服务器
  // */
  //DNS_SERVER("DNS服务器", "dns"),
  ///**
  // * 邮件服务器
  // */
  //MAIL_SERVER("邮件服务器", "smtp,smtps,pop3,pop3s,imap,imaps"),
  ///**
  // * FTP服务器
  // */
  //FTP_SERVER("FTP服务器", "ftp"),
  ///**
  // * 应用服务器
  // */
  //APP_SERVER("应用服务器", "tftp,smb,telnet,rdp,ldap,krb5,ssh,tls,ikev2"),
  ///**
  // * 数据库服务器
  // */
  //DATABASE_SERVER("数据库服务器", "mysql,mssql,oracle,postgresql,redis,mongodb");

  private final String value;
  private final String subClassValue;

}
