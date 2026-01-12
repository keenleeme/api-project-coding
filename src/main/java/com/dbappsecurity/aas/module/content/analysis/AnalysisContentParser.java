package com.dbappsecurity.aas.module.content.analysis;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.dbappsecurity.aas.config.AppConfig;
import com.dbappsecurity.aas.module.content.analysis.AnalysisConfig.ParseConfig;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.Charset;
import java.util.List;
import java.util.Optional;
import java.util.SortedSet;
import lombok.extern.slf4j.Slf4j;
import org.apache.tika.config.TikaConfig;
import org.apache.tika.detect.AutoDetectReader;
import org.apache.tika.detect.CompositeDetector;
import org.apache.tika.detect.DefaultDetector;
import org.apache.tika.exception.TikaException;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.mime.MediaType;
import org.apache.tika.mime.MimeTypes;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.parser.Parser;
import org.apache.tika.parser.ocr.TesseractOCRConfig;
import org.apache.tika.parser.txt.TXTParser;
import org.apache.tika.sax.BodyContentHandler;
import org.apache.tika.sax.ToTextContentHandler;
import org.springframework.stereotype.Component;
import org.xml.sax.ContentHandler;
import org.xml.sax.SAXException;

/**
 * 文件分析解析者
 *
 * @author stream.shen
 * @ClassName AnalysisContentWorker.java
 * @createTime 2022/8/6 20:07:00
 */
@Slf4j
@Component
public class AnalysisContentParser {

  /**
   * 允许解析的文件大小上限
   */
  private final Long parseMaxFileSBytes;

  /**
   * 文件解析图像识别开启标识 true-开启 false-不开启
   */
  private final boolean parseEnableOcr;

  /**
   * 使用TXTParser解析器的类型标识
   */
  private static final SortedSet<MediaType> DEFAULT_TXT_PARSER_MEDIA_TYPE;

  /**
   * 默认文件类型解析器
   */
  private static final CompositeDetector DEFAULT_COMPOSITE_DETECTOR;

  /**
   * 默认关闭图像识别配置
   */
  private static final TikaConfig DISABLE_OCR_CONFIG;

  /**
   * 位置文件类型使用TxtParser解析器文件后缀名集合
   */
  private static final List<String> TXT_PLAIN_SUFFIX_LIST = CollectionUtil.newArrayList("bat", "cmd", "js", "rtf", "sh",
      "bash", "asp", "aspx", "css", "csv", "hpp", "hxx", "hh", "H", "h++", "hp", "HPP", "cpp", "cxx", "cc", "C", "c++",
      "CPP", "h", "c", "go", "groovy", "java", "properties", "log", "lua", "scala", "sql", "md", "text", "txt", "mkd",
      "markdown", "d");

  static {
    DEFAULT_TXT_PARSER_MEDIA_TYPE = MimeTypes.getDefaultMimeTypes().getMediaTypeRegistry()
        .getChildTypes(MediaType.TEXT_PLAIN);
    DEFAULT_TXT_PARSER_MEDIA_TYPE.add(MediaType.TEXT_PLAIN);
    DEFAULT_TXT_PARSER_MEDIA_TYPE.add(MediaType.TEXT_HTML);
    DEFAULT_COMPOSITE_DETECTOR = new DefaultDetector();
    try {
      DISABLE_OCR_CONFIG = new TikaConfig(
          AnalysisContentParser.class.getResourceAsStream("/analysis-config-without-image.xml"));
      log.info("文件内容提取-初始化disableOcrConfig正常，配置加载文件为/resources/analysis-config-without-image.xml");
    } catch (Exception e) {
      throw new RuntimeException("初始化disableOcrConfig异常：" + e.getMessage());
    }
    log.info("文件内容提取-初始化AnalysisContentParser静态变量完毕");
  }

  public AnalysisContentParser(AppConfig appConfig) {
    ParseConfig parseConfig = appConfig.getAnalysis().getParse();

    this.parseMaxFileSBytes = parseConfig.getMaxFileSize().toBytes();
    this.parseEnableOcr = parseConfig.getEnableOcr();

    log.info("文件内容提取-初始化AnalysisContentParser完毕：" + "允许解析的文件大小上限/parseMaxFileSBytes-{}；" + "文件解析图像识别开启标识/parseEnableOcr-{}；",
        this.parseMaxFileSBytes, this.parseEnableOcr);
  }

  public Metadata analysis(String srcFilePath, String targetFilePath) throws IOException, TikaException, SAXException {
    long start = System.currentTimeMillis();
    File srcFile = new File(srcFilePath);
    if (FileUtil.size(srcFile) > this.parseMaxFileSBytes) {
      throw new RuntimeException("文件大小超出设定值");
    }
    File targetFile = new File(targetFilePath);
    Metadata metaData = new Metadata();
    metaData.add("srcFilePath", srcFilePath);
    TikaConfig config = this.parseEnableOcr ? DISABLE_OCR_CONFIG : TikaConfig.getDefaultConfig();
    try (BufferedInputStream inputStream = new BufferedInputStream(
        new FileInputStream(srcFile)); FileOutputStream fileOutputStream = new FileOutputStream(targetFile)) {
      metaData = this.analysis(inputStream, fileOutputStream, metaData, config);
      long targetFileSizeBytes = FileUtil.size(targetFile);
      metaData.add("resultFileSizeBytes", Long.toString(targetFileSizeBytes));
      metaData.add("resultPath", targetFilePath);
      metaData.add("resultParsedTimeMills", String.valueOf(System.currentTimeMillis() - start));
    } catch (Exception e) {
      log.warn("文件内容提取-文件解析错误，删除已经产生的结果文件{}，源文件{}", targetFilePath, srcFilePath);
      if (log.isDebugEnabled()) {
        File tmpErrorFile = new File(srcFilePath + ".error");
        FileUtil.copy(srcFile, tmpErrorFile, true);
      }
      FileUtil.del(targetFilePath);
      throw e;
    }
    String charset = metaData.get("autoDetectCharset");
    if (!CharSequenceUtil.equalsIgnoreCase("utf8", charset)) {
      Charset charsetParsed = CharsetUtil.charset(charset);
      String context = FileUtil.readString(targetFilePath, charsetParsed);
      FileUtil.del(targetFilePath);
      FileUtil.writeString(context,new File(targetFilePath),"utf8");
    }

    return metaData;
  }

  public Metadata analysis(InputStream inputStream, OutputStream outputStream, Metadata metadata, TikaConfig config)
      throws TikaException, SAXException, IOException {
    Metadata localMetadata = Optional.ofNullable(metadata).orElseGet(Metadata::new);
    //预先检测文件类型
    MediaType mediaType = DEFAULT_COMPOSITE_DETECTOR.detect(inputStream, localMetadata);
    inputStream.reset();

    ContentHandler contentHandler;
    Parser parser;
    String kkk = StringPool.EMPTY;
    if (ObjectUtil.equal(MediaType.OCTET_STREAM, mediaType)) {
      String srcFilePath = metadata.get("srcFilePath");
      String suffix = CharSequenceUtil.subAfter(srcFilePath, StringPool.DOT, true);
      if (CollectionUtil.contains(TXT_PLAIN_SUFFIX_LIST, suffix)) {
        kkk = "txtParser";
      } else {
        kkk = "noParser";
      }
    } else if (DEFAULT_TXT_PARSER_MEDIA_TYPE.contains(mediaType)) {
      kkk = "txtParser";
    }

    switch (kkk) {
      case "noParser":
        throw new TikaException("未知文件类型，不可解析");
      case "txtParser":
        log.debug("文件内容提取-检测到的文件类型为：{}，属于text/plain家族类型，使用TXTParser解析器解析", mediaType);
        //text/plain家族文件指定文件编码格式(防止中文乱码)，并且使用TXTParser(防止解析异常)
        AutoDetectReader autoDetectReader = new AutoDetectReader(inputStream);
        Charset charset = autoDetectReader.getCharset();
        metadata.add("autoDetectCharset", charset.name());
        inputStream.reset();
        contentHandler = new ToTextContentHandler(outputStream, charset.name());
        parser = new TXTParser();
        break;
      default:
        log.debug("文件内容提取-检测到的文件类型为：{}，使用AutoDetectParser解析器解析", mediaType);
        contentHandler = new BodyContentHandler(new OutputStreamWriter(outputStream));
        parser = new AutoDetectParser(config);
    }

    ParseContext parseContext = new ParseContext();
    //设置OCR识别字体
    TesseractOCRConfig tesseractOcrConfig = new TesseractOCRConfig();
    tesseractOcrConfig.setLanguage("chi_sim");
    tesseractOcrConfig.setEnableImagePreprocessing(true);
    parseContext.set(TesseractOCRConfig.class, tesseractOcrConfig);

    parser.parse(inputStream, contentHandler, localMetadata, parseContext);

    return localMetadata;
  }

}
