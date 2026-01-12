package com.dbappsecurity.aas.module.distributed.config.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.crypto.SmUtil;
import cn.hutool.crypto.symmetric.SM4;
import cn.hutool.extra.compress.CompressUtil;
import cn.hutool.extra.compress.archiver.Archiver;
import com.dbappsecurity.aas.config.InitParam;
import com.dbappsecurity.aas.exception.ExceptionEnum;
import com.dbappsecurity.aas.exception.ServiceExceptionUtil;
import com.dbappsecurity.aas.module.distributed.config.entity.ConfigSyncItem;
import com.dbappsecurity.aas.module.distributed.config.entity.ConfigSyncItem.SyncItemType;
import com.dbappsecurity.aas.module.distributed.config.entity.ConfigSyncItem.TableConfig;
import com.dbappsecurity.aas.module.distributed.config.mapper.DataImpExpMapper;
import com.dbappsecurity.aas.module.license.License;
import com.dbappsecurity.aas.module.license.service.ILicenseGetService;
import com.dbappsecurity.aas.utils.FilePermissionUtil;
import com.dbappsecurity.aas.utils.JacksonUtil;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.PosixFilePermission;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.archivers.ArchiveStreamFactory;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.session.SqlSessionFactory;
import org.springframework.stereotype.Service;

/**
 * 分布式同步配置导出服务
 *
 * @author spike.wang
 * @ClassName ConfigExportService.java
 * @createTime 2023/8/31 16:14:00
 */
@Slf4j
@Service
public class ConfigExportService {

  private final SqlSessionFactory sqlSessionFactory;

  private final ConfigSyncItemService configSyncItemService;

  private final DataImpExpMapper dataImpExpMapper;

  private final ILicenseGetService licenseGetService;

  public ConfigExportService(SqlSessionFactory sqlSessionFactory, ConfigSyncItemService configSyncItemService,
      DataImpExpMapper dataImpExpMapper, ILicenseGetService licenseGetService) {
    this.sqlSessionFactory = sqlSessionFactory;
    this.configSyncItemService = configSyncItemService;
    this.dataImpExpMapper = dataImpExpMapper;
    this.licenseGetService = licenseGetService;
  }

  /**
   * 分布式导出配置
   *
   * @param tempDir 工作的临时目录
   *
   * @return java.nio.file.Path 导出的打包加密好的配置文件
   *
   * @author spike.wang
   * @date 2023/9/14 20:05
   */
  public Path exportConfig(Path tempDir) throws IOException {
    FilePermissionUtil.addPermissionsWithParents(tempDir, PosixFilePermission.OTHERS_WRITE,PosixFilePermission.GROUP_WRITE,
        PosixFilePermission.OTHERS_EXECUTE,PosixFilePermission.GROUP_EXECUTE);
    Set<Path> syncFiles = this.doExport(tempDir);
    Path archivePath = this.archiveSyncFiles(tempDir, syncFiles);

    return this.encryptFile(archivePath);
  }

  /**
   * 执行导出工作
   *
   * @param workingDir 工作的临时目录
   *
   * @return java.util.Set<java.nio.file.Path> 导出出来的配置文件包
   *
   * @throws IOException 导出时命令执行失败或者文件写入失败
   * @author spike.wang
   * @date 2023/9/15 9:33
   */
  private Set<Path> doExport(Path workingDir) throws IOException {
    //列出所有需要同步的项目，可能为表数据、文件、功能
    List<ConfigSyncItem> configSyncItems = this.configSyncItemService.listAvailable();
    //用来保存待同步的文件列表
    Set<Path> syncFiles = new HashSet<>(configSyncItems.size());
    for (ConfigSyncItem configSyncItem : configSyncItems) {
      //待同步项的类型
      SyncItemType syncItemType = configSyncItem.getSyncItemType();
      switch (syncItemType) {
        case TABLE:
          //待同步的是表，则开始导出表数据
          this.exportTable(configSyncItem, workingDir, syncFiles);
          break;

        case FILE:
          //待同步的是文件，直接把文件加入进去，此文件也可以是目录
          syncFiles.add(Path.of(configSyncItem.getSyncItemName()));
          break;

        case FEATURE:
          //当前只有许可属于功能同步，后续有其他了再考虑其他功能
          if ("license".equals(configSyncItem.getSyncItemName())) {
            this.exportLicense(syncFiles);
          }
          break;

        default:
          log.warn("分布式配置同步项{}的类型{}无法识别，暂不处理", configSyncItem.getSyncItemName(), syncItemType);
          break;
      }
    }

    return syncFiles;
  }

  /**
   * 导出表数据
   *
   * @param configSyncItem 当前正在同步的条目
   * @param workingDir     当前工作目录
   * @param syncFiles      待下发的文件列表，导出的数据文件路径将加入到此列表中
   *
   * @author spike.wang
   * @date 2023/9/15 9:44
   */
  private void exportTable(ConfigSyncItem configSyncItem, Path workingDir, Set<Path> syncFiles) throws IOException {
    //待导出的表名
    String tableName = configSyncItem.getSyncItemName();

    //表数据导出的文件。表名.dat
    Path tableDataPath = workingDir.resolve(tableName + ".dat");
    //加入到待同步的列表中
    syncFiles.add(tableDataPath);
    String exportFilePath = tableDataPath.toString();

    //从配置字段中解析出表导出配置，可能包含where条件、排除的字段等内容
    TableConfig tableConfig = configSyncItem.getTableConfig();

    //表中的字段名列表。用于明确数据导出时的字段顺序，避免不同机器的升级路径不一致，导致的字段顺序不一致
    List<String> columnNameList = this.dataImpExpMapper.listTableColumns(tableName);
    //表数据导出时的where语句，此where语句也用于表导入之前清理数据
    String where = null;
    if (tableConfig != null) {
      where = tableConfig.getWhere();

      //同步时排除一些字段，比如系统配置表的system_config_id字段，字段为递增生成，可能存在升级上来与全新安装的ID不一致，或者某环境有定制配置导致ID不一致
      String excludeFields = tableConfig.getExcludeFields();
      if (CharSequenceUtil.isNotBlank(excludeFields)) {
        List<String> excludeFieldList = CharSequenceUtil.split(excludeFields, ',', true, true);
        columnNameList = CollUtil.subtractToList(columnNameList, excludeFieldList);
      }
    }

    log.debug("开始导出表{}，字段列表{}，where语句{}", tableName, columnNameList, where);
    this.dataImpExpMapper.exportTable(tableName, columnNameList, where, exportFilePath);
    log.info("表{}已导出到{}", tableName, exportFilePath);

    Map<String, Object> mapperParamMap = new HashMap<>(4);
    mapperParamMap.put("tableName", tableName);
    mapperParamMap.put("columnNameList", columnNameList);
    mapperParamMap.put("where", where);
    mapperParamMap.put("filePath", exportFilePath);

    log.debug("开始生成表{}的数据清理语句", tableName);
    //生成delete语句，用于在审计节点上清理旧数据
    String deleteSql = this.generateSql(DataImpExpMapper.STATEMENT_ID_DELETE_OLD_DATA, mapperParamMap);
    log.debug("表{}的数据清理语句已生成", tableName);

    log.debug("开始生成表{}的导入数据", tableName);
    //生成COPY语句，用于在审计节点上导入数据。将来执行时，所有SQL在同一个事务中执行
    String importSql = this.generateSql(DataImpExpMapper.STATEMENT_ID_IMPORT_TABLE, mapperParamMap);
    log.debug("表{}的数据导入语句已生成", tableName);

    //把此表所有的SQL语句都拼接起来，用于写入文件
    StringBuilder allSqlBuilder = new StringBuilder();
    allSqlBuilder.append(deleteSql)
        .append("\n")
        .append(importSql)
        .append("\n");

    //全部表的数据清理和导入都在同一个SQL文件中，把此表的SQL语句写入到固定文件中
    Path dataImportSqlFile = workingDir.resolve(DistributedConfigSyncService.IMPORT_SQL_FILE_NAME);
    Files.writeString(dataImportSqlFile, allSqlBuilder, StandardOpenOption.APPEND, StandardOpenOption.CREATE);

    //统一的固定文件加入到待同步文件列表中。此列表是个Set，所以会自动去重
    syncFiles.add(dataImportSqlFile);
  }

  /**
   * 生成mapper中的SQL
   *
   * @param statementId    Mybatis的语句ID
   * @param mapperParamMap mapper接口中的参数，key为参数名，value为参数值
   *
   * @return java.lang.String 此Mapper组装出的SQL
   *
   * @author spike.wang
   * @date 2023/9/15 10:00
   */
  private String generateSql(String statementId, Map<String, Object> mapperParamMap) {
    MappedStatement mappedStatement = this.sqlSessionFactory.getConfiguration().getMappedStatement(statementId);
    BoundSql statementBoundSql = mappedStatement.getBoundSql(mapperParamMap);

    return statementBoundSql.getSql();
  }

  /**
   * 打包待同步的文件列表
   *
   * @param workingPath 当前工作目录
   * @param syncFiles   待同步的文件列表
   *
   * @return java.nio.file.Path 打包的配置文件包
   *
   * @author spike.wang
   * @date 2023/9/15 10:01
   */
  private Path archiveSyncFiles(Path workingPath, Set<Path> syncFiles) {
    Path archivedFile = workingPath.resolve(workingPath.getFileName().toString() + ".tar");
    Archiver archiver = CompressUtil.createArchiver(StandardCharsets.UTF_8, ArchiveStreamFactory.TAR,
        archivedFile.toFile());
    try (archiver) {
      for (Path syncFile : syncFiles) {
        //文件所在的目录绝对路径，用于在添加entry时设置路径
        String fileDir = syncFile.toAbsolutePath().getParent().toString();
        archiver.add(syncFile.toFile(), fileDir, null);
      }
    }

    return archivedFile;
  }

  /**
   * 加密配置文件。使用当前集群的通信密钥的一部分作为SM4密钥，去加密打包出来的文件
   *
   * @param archivePath 打包出来的文件
   *
   * @return java.nio.file.Path 加密之后的文件
   *
   * @author spike.wang
   * @date 2023/9/15 10:25
   */
  private Path encryptFile(Path archivePath) throws IOException {
    String archivePathFileName = archivePath.getFileName().toString();
    Path encryptPath = archivePath.resolveSibling(archivePathFileName + DistributedConfigSyncService.ENCRYPT_SUFFIX);

    InitParam initParam = InitParam.getInstance();
    if (initParam == null) {
      throw ServiceExceptionUtil.buildException(ExceptionEnum.CONFIG_SYNC_FAILED, (Object) "分布式节点配置读取失败");
    }
    byte[] sm4Key = initParam.getSm4Key();

    try (InputStream archiveInputStream = Files.newInputStream(archivePath, StandardOpenOption.READ);
        OutputStream encryptOutputStream = Files.newOutputStream(encryptPath, StandardOpenOption.CREATE,
            StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING)) {
      SM4 sm4 = SmUtil.sm4(sm4Key);
      sm4.encrypt(archiveInputStream, encryptOutputStream, false);
    }

    return encryptPath;
  }

  /**
   * 导出许可信息
   *
   * @param syncFiles 要同步的文件列表。许可导出后会把路径加入到此列表中
   *
   * @author spike.wang
   * @date 2023/9/21 23:47
   */
  public void exportLicense(Set<Path> syncFiles) {
    License license = this.licenseGetService.getLicenseCurrentNode();
    String licenseJson = JacksonUtil.writeJson(license);
    byte[] sm4Key = InitParam.getInstance().getSm4Key();
    String encryptLicense = SmUtil.sm4(sm4Key).encryptBase64(licenseJson);
    FileUtil.writeUtf8String(encryptLicense, ILicenseGetService.DISTRIBUTED_LICENSE_FILE_NAME);
    Path licensePath = Path.of(ILicenseGetService.DISTRIBUTED_LICENSE_FILE_NAME);
    log.info("分布式许可已导出至{}", licensePath);

    syncFiles.add(licensePath);
  }

}
