package com.dbappsecurity.aas.module.dict.regex.controller;


import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.module.dict.regex.entity.RegexValidBO;
import com.dbappsecurity.aas.module.dict.regex.service.DictRegexService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 正则字典 前端控制器
 *
 * @author stream.shen
 * @createTime 2022/05/07 17:16:00
 */
@RestController
@RequestMapping("/api/dict/regex")
public class DictRegexController {

  private final DictRegexService dictRegexService;

  public DictRegexController(DictRegexService dictRegexService) {
    this.dictRegexService = dictRegexService;
  }

  /**
   * 正则表达式校验
   *
   * @return com.dbappsecurity.aas.common.ApiResponse<RegexValidBO>
   *
   * @author stream.shen
   * @date 2022/5/9 12:01
   */
  @ApiLog("正则表达式校验")
  @PostMapping("/test")
  public ApiResponse<RegexValidBO> regexValid(@RequestBody @Validated RegexValidBO regexValidBo) {
    return ApiResponse.success(dictRegexService.regexValid(regexValidBo));
  }

}

