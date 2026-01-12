package com.dbappsecurity.aas.boot;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map.Entry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ResourceBanner;
import org.springframework.core.env.Environment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.MutablePropertySources;
import org.springframework.core.env.PropertyResolver;
import org.springframework.core.env.PropertySourcesPropertyResolver;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.DefaultResourceLoader;
import org.springframework.util.StreamUtils;

/**
 * Banner信息，带有audit版本号
 *
 * @author spike.wang
 * @ClassName VersionBanner.java
 * @createTime 2020/10/20 16:25:00
 */
@Slf4j
public class VersionBanner extends ResourceBanner {

  /**
   * banner文件名
   */
  private static final String BANNER_FILE_NAME = "banner-aas.txt";

  /**
   * Git信息存放的文件名
   */
  private static final String GIT_INFO_FILE_NAME = "git.json";


  public VersionBanner() {
    super(new DefaultResourceLoader(null).getResource(BANNER_FILE_NAME));
  }


  @Override
  public void printBanner(Environment environment, Class<?> sourceClass, PrintStream out) {
    try {
      String banner = readClassPathResource(BANNER_FILE_NAME);
      if (banner == null) {
        return;
      }

      for (PropertyResolver resolver : getPropertyResolvers(environment, sourceClass)) {
        banner = resolver.resolvePlaceholders(banner);
      }
      out.println(banner);
    } catch (Exception ex) {
      log.warn("Banner not printable", ex);
    }
  }

  @Override
  protected List<PropertyResolver> getPropertyResolvers(Environment environment, Class<?> sourceClass) {
    List<PropertyResolver> resolvers = super.getPropertyResolvers(environment, sourceClass);
    PropertyResolver gitInfoResolver = getGitInfoResolver();
    if (gitInfoResolver != null) {
      resolvers.add(gitInfoResolver);
    }

    return resolvers;
  }

  //@formatter:off 关闭格式化，避免下方注释中的输出样例被压缩
  /**
   * 输出程序版本信息。
   *
   * 输出样例：
   *
   * app.version:          4.0.65-SNAPSHOT
   * git.commit.id.full:   6241ef820a438a187f764ba003a05129e5b258c4
   * git.commit.id.abbrev: 6241ef8
   * git.branch:           feature/add_version_param
   * git.build.time:       2021-01-11 13:46:49
   *
   * @author spike.wang
   * @date 2021/1/11 13:42
   */
  //@formatter:on 打开格式化，继续格式下面的代码
  @SuppressWarnings("squid:S106")
  public void printVersion() {
    //存储接下来要打印的每行的键值对
    LinkedHashMap<String, String> versionInfoMap = new LinkedHashMap<>();

    //版本信息：程序版本号（即pom.xml中的version）的key
    String appVersionKey = "app.version: ";
    //版本信息输出时，共有两列，左边一列是key，右边一列是value，每一列都是左对齐的
    //所以这里在存储版本信息时，要计算一下key列的最长的行的长度，其他行根据这个长度自动补齐空格，达到对齐的效果
    //key列的最大长度
    int keyMaxLength = appVersionKey.length();

    //把程序版本号放入Map中，输出在第一行
    versionInfoMap.put(appVersionKey, this.getAppVersion());

    //获取打包时的Git信息（Git信息将来随时可以在pom.xml中调整，因此这里不封装实体类，直接拿原始的JSONObject）
    JSONObject gitInfo = this.getGitInfo();
    if (gitInfo != null) {
      //把获取到的Git信息挨个放入版本信息Map中
      for (Entry<String, Object> gitInfoEntry : gitInfo.entrySet()) {
        //Git信息中的key，自动拼接“: ”，用于格式化输出
        String infoKey = gitInfoEntry.getKey() + ": ";
        //把Git信息放入Map中，用于输出
        versionInfoMap.put(infoKey, String.valueOf(gitInfoEntry.getValue()));
        //判断当前行的key长度是否比已有的记录更长，如果有，则更新最大key长度记录
        keyMaxLength = Math.max(keyMaxLength, infoKey.length());
      }
    }

    //版本信息构建完毕，开始输出
    for (Entry<String, String> versionInfoEntry : versionInfoMap.entrySet()) {
      //版本信息Map中的原始key
      String key = versionInfoEntry.getKey();
      //根据原始key的长度、最长的行的key的长度，计算出当前行需要在后面拼接多少个空格，以达到对齐的效果
      int rightPaddingNum = keyMaxLength - key.length();
      if (rightPaddingNum > 0) {
        //拼接空格，达到对齐的效果
        key += " ".repeat(rightPaddingNum);
      }
      //输出当前行
      System.out.println(key + versionInfoEntry.getValue());
    }
  }


  /**
   * 获取Git信息属性解析器
   *
   * @return org.springframework.core.env.PropertyResolver 属性解析器，用于替换banner文本中的属性
   *
   * @author spike.wang
   * @date 2022/4/12 10:58
   */
  private PropertyResolver getGitInfoResolver() {
    JSONObject gitInfoObj = getGitInfo();
    if (gitInfoObj == null) {
      return null;
    }

    MutablePropertySources sources = new MutablePropertySources();
    sources.addFirst(new MapPropertySource("git", gitInfoObj));

    return new PropertySourcesPropertyResolver(sources);
  }


  /**
   * 读取打包时Git相关信息
   *
   * @return com.alibaba.fastjson.JSONObject 读取到的打包时的Git信息
   *
   * @author spike.wang
   * @date 2021/1/9 14:50
   */
  private JSONObject getGitInfo() {
    String gitInfoContent = readClassPathResource(GIT_INFO_FILE_NAME);
    if (gitInfoContent == null) {
      return null;
    }

    return JSON.parseObject(gitInfoContent);
  }

  /**
   * 获取程序版本号
   *
   * @return java.lang.String 当前程序版本号
   *
   * @author spike.wang
   * @date 2021/1/11 10:58
   */
  private String getAppVersion() {
    Package sourcePackage = this.getClass().getPackage();
    return (sourcePackage != null) ? sourcePackage.getImplementationVersion() : null;
  }

  /**
   * 读取ClassPath下的资源文件内容
   *
   * @param fileName ClassPath中的文件名
   *
   * @return java.lang.String 文件的内容
   *
   * @author spike.wang
   * @date 2020/10/20 19:26
   */
  private String readClassPathResource(String fileName) {
    ClassPathResource classPathResource = new ClassPathResource(fileName);
    //文件内容
    String fileContent;
    //获取classpath下的文件输入流
    try (InputStream inputStream = classPathResource.getInputStream()) {
      //把文件输入流的所有内容读入fileContent
      fileContent = StreamUtils.copyToString(inputStream, StandardCharsets.UTF_8);
    } catch (Exception e) {
      log.warn("读取文件{}失败", fileName, e);
      fileContent = null;
    }

    return fileContent;
  }


}
