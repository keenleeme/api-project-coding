package com.dbappsecurity.aas.module.notification.send.sms;

import cn.hutool.core.text.CharSequenceUtil;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.dbappsecurity.aas.module.notification.entity.NotificationLog;
import com.dbappsecurity.aas.module.notification.send.sms.SmsChannel.SmsNotificationContent;
import com.dbappsecurity.aas.module.notification.entity.config.SmsConfig;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import lombok.extern.slf4j.Slf4j;

/**
 * 数据库发送短信
 *
 * @author stream.shen
 * @ClassName DataBaseSendSms.java
 * @createTime 2022/7/14 17:32:00
 */
@Slf4j
public class DataBaseSendSms {

  private static final String MYSQL = "mysql";
  private static final String POSTGRES_SQL = "postgresql";
  private static final String SQL_SERVER = "sqlserver";
  private static final String ORACLE = "oracle";

  public static String executeSql(NotificationLog notificationLog, SmsConfig smsConfig)
      throws SQLException, ClassNotFoundException {
    if (CharSequenceUtil.isBlank(smsConfig.getDbSmsSql())) {
      throw new IllegalArgumentException("短信发送的SQL模板为空");
    }
    if (CharSequenceUtil.isBlank(notificationLog.getMessageReceiver())) {
      throw new IllegalArgumentException("短信发送的接收人为空");
    }
    //校验数据库连接地址，禁止连接本地数据库
    if(CharSequenceUtil.equals(smsConfig.getDbSmsHost(),"localhost")){
      throw new IllegalArgumentException("短信发送的目标数据库连接地址不能为localhost");
    }
    if(CharSequenceUtil.startWith(smsConfig.getDbSmsHost(),"127")){
      throw new IllegalArgumentException("短信发送的目标数据库连接地址不能以127开头");
    }

    String dataBaseConnectionUrl;
    switch (smsConfig.getDbSmsDbType().trim().toLowerCase()) {
      case MYSQL:
        dataBaseConnectionUrl = getMysqlUrl(smsConfig);
        break;
      case POSTGRES_SQL:
        dataBaseConnectionUrl = getPostgresSqlUrl(smsConfig);
        break;
      case SQL_SERVER:
        dataBaseConnectionUrl = getSqlServerUrl(smsConfig);
        break;
      case ORACLE:
        dataBaseConnectionUrl = getOracleUrl(smsConfig);
        break;
      default:
        throw new IllegalArgumentException("数据库类型非法：" + smsConfig.getDbSmsDbType());
    }

    //可以使用 ${phone} 和 ${content} 两个参数，分别表示手机号码和短信内容。 例：insert into MSG(count,phonenum,content,prionity)values(1,${phone},${content},1)
    String sqlStatement = CharSequenceUtil.replace(smsConfig.getDbSmsSql(), "${phone}", "?");
    sqlStatement = CharSequenceUtil.replace(sqlStatement, "${content}", "?");
    try (Connection connection = DriverManager.getConnection(dataBaseConnectionUrl, smsConfig.getDbSmsUsername(), smsConfig.getDbSmsPassword());
        PreparedStatement pst = connection.prepareStatement(sqlStatement)){
      int phoneIndex = smsConfig.getDbSmsSql().indexOf("${phone}");
      int contentIndex = smsConfig.getDbSmsSql().indexOf("${content}");
      //短信内容
      String smsContent = SmsNotificationContent.getThis(notificationLog.getNotificationContent()).getSmsContent();
      for (String s : CharSequenceUtil.split(notificationLog.getMessageReceiver(), StringPool.COMMA, 0, true, true)) {
        if (phoneIndex == -1 && contentIndex == -1) {
          //不存在参数
          log.info("当前sql不存在替换参数");
        } else if (phoneIndex == -1) {
          //仅存在短信
          pst.setString(1, smsContent);
        } else if (contentIndex == -1) {
          //仅存在手机号
          pst.setString(1, s);
        } else if (phoneIndex < contentIndex) {
          //手机号码在前
          pst.setString(1, s);
          pst.setString(2, smsContent);
        } else {
          //手机号码在后
          pst.setString(1, smsContent);
          pst.setString(2, s);
        }
        pst.execute();
      }
    } catch (Exception e) {
      log.warn("执行sql过程中出现错误，继续向上抛出异常", e);
      throw e;
    }
    return "sql执行成功";
  }

  /**
   * 获取mysql链接URL
   *
   * @param smsConfig 短信配置对象
   *
   * @return java.lang.String
   *
   * @author stream.shen
   * @date 2022/7/14 18:52
   */
  private static String getMysqlUrl(SmsConfig smsConfig) throws ClassNotFoundException {
    Class.forName("com.mysql.jdbc.Driver");
    StringBuilder mysqlUrl = new StringBuilder();
    mysqlUrl.append("jdbc:mysql://").append(smsConfig.getDbSmsHost()).append(":").append(smsConfig.getDbSmsPort())
        .append("/").append(smsConfig.getDbSmsDbName()).append("?useSSL=false");
    if (CharSequenceUtil.isNotBlank(smsConfig.getMessageEncode())) {
      mysqlUrl.append("&characterEncoding=").append(smsConfig.getMessageEncode());
    }
    return mysqlUrl.toString();
  }

  /**
   * 获取oracle链接URL
   *
   * @param smsConfig 短信配置对象
   *
   * @return java.lang.String
   *
   * @author stream.shen
   * @date 2022/7/14 18:53
   */
  private static String getOracleUrl(SmsConfig smsConfig) throws ClassNotFoundException {
    Class.forName("oracle.jdbc.driver.OracleDriver");
    StringBuilder oracleUrl = new StringBuilder();
    oracleUrl.append("jdbc:oracle:thin:@").append(smsConfig.getDbSmsHost()).append(":").append(smsConfig.getDbSmsPort())
        .append(":").append(smsConfig.getDbSmsDbName());
    return oracleUrl.toString();
  }

  /**
   * 获取sqlserver链接URL
   *
   * @param smsConfig 短信配置对象
   *
   * @return java.lang.String
   *
   * @author stream.shen
   * @date 2022/7/14 18:53
   */
  private static String getSqlServerUrl(SmsConfig smsConfig) throws ClassNotFoundException {
    Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
    StringBuilder sqlServerUrl = new StringBuilder();
    sqlServerUrl.append("jdbc:sqlserver://").append(smsConfig.getDbSmsHost()).append(":")
        .append(smsConfig.getDbSmsPort()).append(";;databasename=").append(smsConfig.getDbSmsDbName());
    return sqlServerUrl.toString();
  }

  /**
   * 获取postgresql链接URL
   *
   * @param smsConfig 短信配置对象
   *
   * @return java.lang.String
   *
   * @author stream.shen
   * @date 2022/7/14 18:53
   */
  private static String getPostgresSqlUrl(SmsConfig smsConfig) throws ClassNotFoundException {
    Class.forName("org.postgresql.Driver");
    StringBuilder postgresUrl = new StringBuilder();
    postgresUrl.append("jdbc:postgresql://").append(smsConfig.getDbSmsHost()).append(":")
        .append(smsConfig.getDbSmsPort()).append("/").append(smsConfig.getDbSmsDbName())
        .append("?stringtype=unspecified&sslmode=disable");
    return postgresUrl.toString();
  }
}
