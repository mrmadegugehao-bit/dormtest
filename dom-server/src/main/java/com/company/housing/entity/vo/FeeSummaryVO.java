package com.company.housing.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 寮费统计摘要 VO — 仪表盘/统计图表用
 *
 * @author Housing Team
 * @date 2026-06-06
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FeeSummaryVO {

    /** 当前在住总人数 */
    private Integer totalResidents;

    /** 空房间数 */
    private Integer emptyRooms;

    /** 当月寮费合计 */
    private Integer monthlyFeeTotal;

    /** 各寮入住率列表 */
    private List<DormOccupancyRate> dormOccupancyRates;

    /** 月度寮费趋势列表 */
    private List<MonthlyFeeTrend> monthlyFeeTrend;

    /** 待审批入寮申请数 */
    private Integer pendingCheckins;

    /** 待审批退寮申请数 */
    private Integer pendingCheckouts;

    /**
     * 寮入住率子结构
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DormOccupancyRate {

        /** 寮名称 */
        private String dormName;

        /** 定员 */
        private Integer capacity;

        /** 已入住人数 */
        private Integer occupiedCount;

        /** 入住率（百分比，如 87.5） */
        private Double occupancyRate;
    }

    /**
     * 月度寮费趋势子结构
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MonthlyFeeTrend {

        /** 月份（yyyy-MM） */
        private String month;

        /** 当月寮费合计 */
        private Integer totalAmount;
    }
}
