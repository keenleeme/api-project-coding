package com.dbappsecurity.aas.generate;

import cn.hutool.core.util.RuntimeUtil;
import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.generator.FastAutoGenerator;
import com.baomidou.mybatisplus.generator.IFill;
import com.baomidou.mybatisplus.generator.config.TemplateType;
import com.baomidou.mybatisplus.generator.config.rules.NamingStrategy;
import com.baomidou.mybatisplus.generator.fill.Column;
import java.io.File;
import lombok.extern.slf4j.Slf4j;

/**
 * MyBatis Plus 代码生成器。
 *
 * 使用说明：人工修改URL、MODULE_NAME、TABLE_NAMES，然后执行main方法，即可在对应的包下生成代码
 *
 * @author DemonJun
 * @version 1.0.0
 * @ClassName MybatisGenerate.java
 * @Description
 * @createTime 2019-07-15 14:49:00
 */
@Slf4j
public class MybatisGenerate {

  /**
   * 数据库地址（需修改）
   */
  private final static String URL = "jdbc:postgresql://127.0.0.1/aas";
  /**
   * 模块名（需修改）
   */
  private final static String MODULE_NAME = "test";
  /**
   * 表名（需修改）
   */
  private final static String[] TABLE_NAMES = new String[]{"t_?"};


  public static void main(String[] args) {
    generator().execute();
  }

  //@formatter:off















  //@formatter:on

  private final static String AUTHOR = RuntimeUtil.execForStr("git", "config", "--get", "user.name");
  private final static String PROJECT_PATH = new File("").getAbsolutePath();
  private final static String CLASS_PATH = "/src/main/java";
  private final static String RESOURCE_PATH = "/src/main/resources";
  private final static String MYBATIS_MAPPER_PATH = "/mybatis/mapper/";
  private final static String DRIVER_NAME = "org.mariadb.jdbc.Driver";
  private final static DbType DB_TYPE = DbType.POSTGRE_SQL;
  private final static String USER_NAME = "postgres";
  private final static String PASSWORD = "Dbapp@2013";
  private final static String PARENT_PACKAGE = "com.dbappsecurity.aas.module";
  private final static String TABLE_PREFIX = "t_";
  private final static String COMMENT_DATE_FORMAT = "yyyy/MM/dd HH:mm:00";
  private final static String SERVICE_IMPL_NAME = "service";
  private final static String SERVICE_IMPL_FORMAT = "%sService";
  private final static IFill[] AUTO_FILL_COLUMNS =
      {new Column("create_time", FieldFill.INSERT),
          new Column("update_time", FieldFill.INSERT_UPDATE)};
  private final static String CONTROLLER_TEMPLATE = "/controller.java";
  private final static String SERVICE_TEMPLATE = "/serviceImpl.java";
  private final static String ENTITY_TEMPLATE = "/entity.java";
  private final static String MAPPER_TEMPLATE = "/mapper.java";


  private static FastAutoGenerator generator() {
    return FastAutoGenerator.create(URL, USER_NAME, PASSWORD)
        .globalConfig(builder ->
            builder.outputDir(PROJECT_PATH + CLASS_PATH)
                .author(AUTHOR)
                .disableOpenDir()
                .fileOverride()
                .commentDate(COMMENT_DATE_FORMAT))
        .packageConfig(builder -> builder.parent(PARENT_PACKAGE)
            .moduleName(MODULE_NAME)
            .serviceImpl(SERVICE_IMPL_NAME))
        .strategyConfig(builder ->
            builder.addInclude(TABLE_NAMES)
                .addTablePrefix(TABLE_PREFIX)
                .controllerBuilder().enableRestStyle()
                .entityBuilder()
                .addTableFills(AUTO_FILL_COLUMNS)
                .enableChainModel()
                .enableLombok()
                .enableActiveRecord()
                .enableColumnConstant()
                .enableTableFieldAnnotation()
                .enableRemoveIsPrefix()
                .columnNaming(NamingStrategy.underline_to_camel)
                .naming(NamingStrategy.underline_to_camel)
                .idType(IdType.ASSIGN_ID)
                .serviceBuilder()
                .formatServiceImplFileName(SERVICE_IMPL_FORMAT))
        .templateConfig(builder -> builder.disable(TemplateType.XML, TemplateType.SERVICE)
            .controller(CONTROLLER_TEMPLATE)
            .serviceImpl(SERVICE_TEMPLATE)
            .mapper(MAPPER_TEMPLATE)
            .entity(ENTITY_TEMPLATE));

  }



}
