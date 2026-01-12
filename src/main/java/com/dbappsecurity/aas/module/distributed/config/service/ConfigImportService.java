package com.dbappsecurity.aas.module.distributed.config.service;

import cn.hutool.core.io.file.FileNameUtil;
import cn.hutool.core.io.file.PathUtil;
import cn.hutool.core.lang.Filter;
import cn.hutool.crypto.SmUtil;
import cn.hutool.crypto.symmetric.SM4;
import cn.hutool.extra.compress.CompressUtil;
import cn.hutool.extra.compress.extractor.Extractor;
import com.baomidou.dynamic.datasource.tx.LocalTxUtil;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.config.InitParam;
import com.dbappsecurity.aas.event.ConfigImportEvent;
import com.dbappsecurity.aas.event.EventPublisher;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.kafka.KafkaSender;
import com.dbappsecurity.aas.utils.FilePermissionUtil;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.PosixFilePermission;
import java.sql.Connection;
import java.util.Set;
import javax.sql.DataSource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.archivers.ArchiveEntry;
import org.apache.commons.compress.archivers.ArchiveStreamFactory;
import org.apache.kafka.clients.admin.KafkaAdminClient;
import org.apache.kafka.clients.admin.ListTopicsOptions;
import org.apache.kafka.clients.admin.ListTopicsResult;
import org.apache.kafka.common.KafkaFuture;
import org.springframework.core.io.FileSystemResource;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.stereotype.Service;

/**
 * 同步数据导入服务
 *
 * @author spike.wang
 * @ClassName ConfigImportService.java
 * @createTime 2023/9/4 16:55:00
 */
@Slf4j
@Service
public class ConfigImportService {


  private final DataSource dataSource;

  private final String cachePath;

  private final KafkaAdminClient kafkaAdminClient;

  private final KafkaSender kafkaSender;


  public ConfigImportService(DataSource dataSource,
      AppConfig appConfig, KafkaAdminClient kafkaAdminClient, KafkaSender kafkaSender) {
    this.dataSource = dataSource;
    this.cachePath = appConfig.getCachePath();
    this.kafkaAdminClient = kafkaAdminClient;
    this.kafkaSender = kafkaSender;
  }

  /**
   * 导入来自中心机的分布式配置
   *
   * @param dataFile 下发过来的文件路径
   *
   * @author spike.wang
   * @date 2023/9/15 11:14
   */
  public void importConfig(Path dataFile) throws IOException {
    //解密文件，解出来是个tar包
    Path archiveFile = this.decryptArchive(dataFile);
    //把service_cache中的文件解出来，用于导入数据。数据导入完成后，再解全部文件，用于实现其他配置文件的覆盖。
    //如果数据导入过程出现异常，数据库事务会回滚，也就不需要下一步的配置文件覆盖了
    Path rootPath = Path.of("/");
    Path cachePathPath = Path.of(this.cachePath);
    log.info("解压配置文件{}中的{}目录", archiveFile, cachePathPath);
    //解压/data/service_cache目录下的SQL相关文件。SQL导入成功后再覆盖其他文件，避免事务回滚无法回滚文件
    this.extractFile(archiveFile, archiveEntry -> PathUtil.isSub(cachePathPath, rootPath.resolve(archiveEntry.getName())));

    //数据文件解压之后所在路径：和包的去掉扩展名同名的目录
    Path dbDataPath = Path.of(this.cachePath, FileNameUtil.mainName(archiveFile.toFile()));
    try {
      log.info("配置同步处理数据目录{}的权限", dbDataPath);
      FilePermissionUtil.addPermissionsWithChildren(dbDataPath, PosixFilePermission.OTHERS_READ,PosixFilePermission.GROUP_READ);
      FilePermissionUtil.addPermissionsWithParents(dbDataPath, PosixFilePermission.OTHERS_EXECUTE,PosixFilePermission.GROUP_EXECUTE,
          PosixFilePermission.OTHERS_READ,PosixFilePermission.GROUP_READ);
      //导入数据，数据导入过程在事务中
      this.importSql(dbDataPath);
      //数据导入成功后，解包剩余的文件，完成配置文件覆盖
      log.info("配置文件{}全部解压", archiveFile);
      this.extractFile(archiveFile, archiveEntry -> {
        if (archiveEntry.isDirectory()) {
          //如果同步过来的是个目录，则在目录写入之前把磁盘上已有的目录删除，防止出现“中心机删除了此目录中的文件，但节点没删除”的情况
          Path archiveEntryPath = rootPath.resolve(archiveEntry.getName());
          PathUtil.del(archiveEntryPath);
        }

        return true;
      });
    } finally {
      //数据导入结束，删除解压出来的数据目录
      log.info("删除{}", dbDataPath);
      PathUtil.del(dbDataPath);
      log.info("删除{}", archiveFile);
      PathUtil.del(archiveFile);
    }
    //发布配置导入完成的事件，触发内部更新
    EventPublisher.publishEventAsync(new ConfigImportEvent(ConfigImportService.class));
    log.info("已派发配置导入事件通知");
    //给所有的conf.开头的kafka主题发送通知，触发后台更新
    this.triggerAllConfTopicUpdate();
    log.info("已触发配置更新主题通知");
  }

  /**
   * 解密配置包。加密文件名去掉后缀即为原始文件名。sm4密钥从当前节点配置中获取
   *
   * @param encryptPath 加密文件的路径
   *
   * @return java.nio.file.Path 解密之后的文件
   *
   * @throws IOException 解压过程中文件读取或写入失败
   * @author spike.wang
   * @date 2023/9/15 15:03
   */
  private Path decryptArchive(Path encryptPath) throws IOException {
    //加密文件的路径名称。如/data/webCache/123.tar.enc
    String encryptPathName = encryptPath.toString();
    //文件名去掉扩展名，得出压缩包的名称，如123.tar
    String archiveFileName = FileNameUtil.mainName(encryptPathName);
    //压缩包文件和加密文件同级，生成Path对象
    Path archivePath = encryptPath.resolveSibling(archiveFileName);
    //获取当前节点的配置信息，里面包含用来解密的sm4密钥
    InitParam initParam = InitParam.getInstance();
    byte[] sm4Key = initParam.getSm4Key();
    log.info("分布式配置文件{}正在解密至{}", encryptPathName, archivePath);

    //解密文件
    try (InputStream encryptInputStream = Files.newInputStream(encryptPath, StandardOpenOption.DELETE_ON_CLOSE,
        StandardOpenOption.READ);
        OutputStream archiveOutputStream = Files.newOutputStream(archivePath, StandardOpenOption.WRITE,
            StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
      SM4 sm4 = SmUtil.sm4(sm4Key);
      sm4.decrypt(encryptInputStream, archiveOutputStream, false);
    }

    return archivePath;
  }

  /**
   * 解压文件。允许传入文件过滤器，从而实现只解压其中一部分文件。解压在根目录下解压
   *
   * @param archivePath 压缩文件路径
   * @param filter      文件过滤器，用来控制解压其中一部分文件。可以为null
   *
   * @author spike.wang
   * @date 2023/9/15 15:19
   */
  private void extractFile(Path archivePath, Filter<ArchiveEntry> filter) {
    File rootFile = new File("/");

    try (Extractor extractor = CompressUtil.createExtractor(StandardCharsets.UTF_8, ArchiveStreamFactory.TAR,
        archivePath.toFile())) {
      extractor.extract(rootFile, filter);
    }
  }

  /**
   * 执行SQL，导入数据
   *
   * @param dbDataPath 解压出来的数据目录
   *
   * @author spike.wang
   * @date 2023/9/15 15:22
   */
  private void importSql(Path dbDataPath) {
    //在事务中完成导入操作，一次回滚全部回滚
    String transactionId = LocalTxUtil.startTransaction();
    try (Connection connection = this.dataSource.getConnection()) {
      //保存所有的delete和copy的SQL文件
      Path importSqlPath = dbDataPath.resolve(DistributedConfigSyncService.IMPORT_SQL_FILE_NAME);
      if (!Files.isRegularFile(importSqlPath)) {
        log.warn("分布式配置同步导入的数据中没有SQL文件，已跳过数据导入");
      }

      //执行SQL脚本
      log.info("正在导入SQL文件{}", importSqlPath);
      ScriptUtils.executeSqlScript(connection, new FileSystemResource(importSqlPath.toString()));
      LocalTxUtil.commit(transactionId);
      log.info("SQL文件{}导入完成", importSqlPath);
    } catch (Exception e) {
      try {
        LocalTxUtil.rollback(transactionId);
      } catch (Exception rollbackException) {
        log.warn("分布式配置导入事务回滚时出现异常", rollbackException);
      }
      log.warn("分布式配置导入数据时发生异常", e);
      throw ServiceExceptionUtil.buildException(ExceptionEnum.CONFIG_SYNC_FAILED, (Object) "数据导入失败");
    }
  }

  /**
   * 触发kafka中所有的配置主题更新。配置主题均以conf.开头。
   *
   * 触发为异步触发，因为数据已经导入完成了，文件也覆盖完成了，此时配置版本号已经变了。
   *
   * 即使此时topic触发失败，配置版本号也是已经变了的，也没法重新开始配置同步。
   *
   * @author spike.wang
   * @date 2023/9/15 15:26
   */
  private void triggerAllConfTopicUpdate() {
    //获取所有kafka主题
    ListTopicsResult listTopicsResult = this.kafkaAdminClient.listTopics(new ListTopicsOptions());
    KafkaFuture<Set<String>> futures = listTopicsResult.names();
    //注册回调，当kafka主题获取完成后，则进行筛选并更新
    futures.whenComplete((names, e) -> {
      if (e != null) {
        log.warn("配置同步无法获取kafka主题列表，后续通知将不会发送", e);
        return;
      }

      names.stream()
          //conf.开头的主题均为配置更新通知主题
          .filter(name -> name.startsWith("conf."))
          .forEach(name -> {
            //目前对kafka消息体没有要求，只要主题触发即可
            this.kafkaSender.sendMessage(name, "{}");
            log.info("配置同步已发送kafka主题{}", name);
          });
    });
  }

}
