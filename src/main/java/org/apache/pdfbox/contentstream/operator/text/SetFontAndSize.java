package org.apache.pdfbox.contentstream.operator.text;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.io.IOException;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.contentstream.PDFStreamEngine;
import org.apache.pdfbox.contentstream.operator.MissingOperandException;
import org.apache.pdfbox.contentstream.operator.Operator;
import org.apache.pdfbox.contentstream.operator.OperatorName;
import org.apache.pdfbox.contentstream.operator.OperatorProcessor;
import org.apache.pdfbox.cos.COSBase;
import org.apache.pdfbox.cos.COSName;
import org.apache.pdfbox.cos.COSNumber;
import org.apache.pdfbox.pdmodel.font.PDFont;

/**
 * 魔改pdfbox的SetFontAndSize动作，加入字体缓存
 *
 * @author spike.wang
 * @ClassName SetFontAndSize.java
 * @createTime 2022/7/15 15:56:00
 */
@Slf4j
public class SetFontAndSize extends OperatorProcessor {

  private static final Cache<String, PDFont> FONT_CACHE = Caffeine.newBuilder().maximumSize(1000).build();

  public SetFontAndSize(PDFStreamEngine context) {
    super(context);
  }

  @Override
  public void process(Operator operator, List<COSBase> arguments) throws IOException {
    //以下代码抄自原来的SetFontAndSize
    if (arguments.size() < 2) {
      throw new MissingOperandException(operator, arguments);
    }

    COSBase base0 = arguments.get(0);
    COSBase base1 = arguments.get(1);
    if (!(base0 instanceof COSName)) {
      return;
    }
    if (!(base1 instanceof COSNumber)) {
      return;
    }
    COSName fontName = (COSName) base0;
    float fontSize = ((COSNumber) base1).floatValue();
    PDFStreamEngine context = getContext();
    context.getGraphicsState().getTextState().setFontSize(fontSize);
    //按字体名称取缓存
    PDFont font = FONT_CACHE.get(fontName.getName(), n -> {
      try {
        return context.getResources().getFont(fontName);
      } catch (IOException e) {
        log.warn("设置字体单元失败：{}", e.getLocalizedMessage());
        return null;
      }
    });
    context.getGraphicsState().getTextState().setFont(font);
  }

  @Override
  public String getName() {
    return OperatorName.SET_FONT_AND_SIZE;
  }
}
