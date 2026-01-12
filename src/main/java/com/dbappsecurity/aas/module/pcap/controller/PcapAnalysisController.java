package com.dbappsecurity.aas.module.pcap.controller;

import com.dbappsecurity.aas.common.ApiResponse;
import com.dbappsecurity.aas.common.Pages;
import com.dbappsecurity.aas.common.log.ApiLog;
import com.dbappsecurity.aas.module.pcap.entity.PcapAnalysisDTO;
import com.dbappsecurity.aas.module.pcap.entity.PcapAnalysisDeletedDTO;
import com.dbappsecurity.aas.module.pcap.entity.PcapAnalysisQuery;
import com.dbappsecurity.aas.module.pcap.entity.PcapAnalysisVO;
import com.dbappsecurity.aas.module.pcap.service.PcapAnalysisService;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;

/**
 * PCAP分析表 前端控制器
 *
 * @author claude
 * @createTime 2025/9/22 9:56:00
 */
@RestController
@RequestMapping("/api/pcap")
public class PcapAnalysisController {

    /**
     * PCAP分析表 服务
     */
    private final PcapAnalysisService pcapAnalysisService;

    public PcapAnalysisController(PcapAnalysisService pcapAnalysisService) {
        this.pcapAnalysisService = pcapAnalysisService;
    }

    /**
     * PCAP分析表 分页查询
     *
     * @param query 查询条件
     * @return 分页结果
     */
    @ApiLog("查询PCAP分析列表")
    @PostMapping("/query")
    public ApiResponse<Pages<PcapAnalysisVO>> findPcapAnalysisPage(@RequestBody PcapAnalysisQuery query) {
        return ApiResponse.success(pcapAnalysisService.findPcapAnalysisPage(query));
    }

    /**
     * 创建PCAP分析任务
     *
     * @param pcapAnalysisId PCAP分析ID
     * @return 任务启动结果
     */
    @ApiLog("创建PCAP分析任务")
    @GetMapping("/task/{pcapAnalysisId}")
    public ApiResponse<PcapAnalysisVO> createPcapAnalysisTask(@PathVariable Long pcapAnalysisId) {
        return ApiResponse.success(pcapAnalysisService.createPcapAnalysisTask(pcapAnalysisId));
    }

    /**
     * 创建PCAP分析
     *
     * @param pcapAnalysisDTO	PCAP分析表 业务bean对象
     * @return com.dbappsecurity.aas.common.ApiResponse<com.dbappsecurity.aas.module.pcap.entity.PcapAnalysisVO>
     * @throws
     * @author stream.shen
     * @date 2025/9/16 9:31
    */
    @ApiLog("创建PCAP分析")
    @PostMapping
    public ApiResponse<PcapAnalysisVO> createPcapAnalysis(@RequestBody PcapAnalysisDTO pcapAnalysisDTO){
      return ApiResponse.success(pcapAnalysisService.createPcapAnalysis(pcapAnalysisDTO));
    }

    /**
     * PCAP分析任务批量删除
     *
     * @param pcapAnalysisDeletedDTO	PCAP分析任务删除DTO
     * @return com.dbappsecurity.aas.common.ApiResponse<java.util.ArrayList<com.dbappsecurity.aas.module.pcap.entity.PcapAnalysisVO>>
     * @throws
     * @author stream.shen
     * @date 2025/9/18 18:53
    */
    @ApiLog("批量删除PCAP分析")
    @DeleteMapping("/batch")
    public ApiResponse<ArrayList<PcapAnalysisVO>> deletePcapAnalysisBatch(@RequestBody PcapAnalysisDeletedDTO pcapAnalysisDeletedDTO){
      return ApiResponse.success(pcapAnalysisService.deletePcapAnalysisBatch(pcapAnalysisDeletedDTO));
    }

}