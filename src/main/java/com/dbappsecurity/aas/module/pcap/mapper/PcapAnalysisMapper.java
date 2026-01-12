package com.dbappsecurity.aas.module.pcap.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dbappsecurity.aas.module.pcap.entity.PcapAnalysis;
import com.dbappsecurity.aas.module.pcap.entity.PcapAnalysisQuery;
import com.dbappsecurity.aas.module.pcap.entity.PcapAnalysisVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * PCAP分析表 Mapper 接口
 *
 * @author claude
 * @createTime 2025/9/22 9:56:00
 */
@Mapper
public interface PcapAnalysisMapper extends BaseMapper<PcapAnalysis> {
    
    /**
     * PCAP分析表 分页查询
     *
     * @param page  分页对象
     * @param query 查询条件对象
     * @return 分页结果
     */
    Page<PcapAnalysisVO> findPcapAnalysisPage(@Param("page") Page page, @Param("query") PcapAnalysisQuery query);
}