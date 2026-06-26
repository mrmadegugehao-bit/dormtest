package com.company.housing.service;

import com.company.housing.entity.common.PageResult;
import com.company.housing.entity.dto.CalculateDTO;
import com.company.housing.entity.dto.FeeQueryDTO;
import com.company.housing.entity.vo.FeeSummaryVO;
import com.company.housing.entity.vo.FeeVO;

/**
 * 寮费管理服务接口
 *
 * @author Housing Team
 * @date 2026-06-06
 */
public interface FeeService {

    /**
     * 分页查询寮费记录列表
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    PageResult<FeeVO> listFees(FeeQueryDTO queryDTO);

    /**
     * 获取寮费统计摘要
     * <p>
     * 聚合查询返回 FeeSummaryVO（总入住人数/空房间数/当月寮费/入住率/月度趋势/待审批数量）。
     *
     * @return 统计摘要 VO
     */
    FeeSummaryVO getFeeSummary();

    /**
     * 计算费用
     * <p>
     * 传入 yearMonth，统计当期入住生成费用记录。
     *
     * @param calculateDTO 计算参数
     * @return 生成记录数
     */
    Integer calculateFees(CalculateDTO calculateDTO);

    /**
     * 导出寮费记录
     * <p>
     * 返回导出文件的文件名。
     *
     * @param queryDTO 查询条件（无需分页）
     * @return 导出文件名
     */
    String exportFees(FeeQueryDTO queryDTO);
}
