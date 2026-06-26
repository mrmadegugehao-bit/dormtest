package com.company.housing.mapper;

import com.company.housing.entity.FeeRecord;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 寮费记录持久层接口
 * <p>
 * 仅负责寮费记录表的 CRUD 操作，不包含任何业务逻辑。
 *
 * @author Housing Team
 * @date 2026-06-06
 */
public interface FeeRecordMapper {

    /**
     * 分页查询寮费记录列表（支持关键字/月份/寮ID/支付状态筛选）
     *
     * @param keyword       关键字（入住人姓名模糊匹配）
     * @param feeMonth      费用月份
     * @param dormId        寮 ID
     * @param paymentStatus 支付状态
     * @param offset        偏移量
     * @param pageSize      每页数量
     * @return 寮费记录列表
     */
    List<FeeRecord> selectList(@Param("keyword") String keyword,
                                @Param("feeMonth") String feeMonth,
                                @Param("dormId") String dormId,
                                @Param("paymentStatus") String paymentStatus,
                                @Param("offset") Integer offset,
                                @Param("pageSize") Integer pageSize);

    /**
     * 统计符合条件的寮费记录总数
     *
     * @param keyword       关键字
     * @param feeMonth      费用月份
     * @param dormId        寮 ID
     * @param paymentStatus 支付状态
     * @return 总记录数
     */
    Long count(@Param("keyword") String keyword,
               @Param("feeMonth") String feeMonth,
               @Param("dormId") String dormId,
               @Param("paymentStatus") String paymentStatus);

    /**
     * 根据 ID 查询寮费记录详情
     *
     * @param id 记录 ID
     * @return 寮费记录实体
     */
    FeeRecord selectById(@Param("id") String id);

    /**
     * 新增寮费记录
     *
     * @param feeRecord 寮费记录实体
     * @return 影响行数
     */
    int insert(FeeRecord feeRecord);

    /**
     * 批量新增寮费记录
     *
     * @param list 寮费记录列表
     * @return 影响行数
     */
    int batchInsert(@Param("list") List<FeeRecord> list);

    /**
     * 查询全部寮费记录（导出用）
     *
     * @param feeMonth      费用月份
     * @param dormId        寮 ID
     * @param paymentStatus 支付状态
     * @return 寮费记录列表
     */
    List<FeeRecord> selectAll(@Param("feeMonth") String feeMonth,
                               @Param("dormId") String dormId,
                               @Param("paymentStatus") String paymentStatus);

    /**
     * 统计寮费月度趋势（最近12个月）
     *
     * @return 月度趋势数据 [{month, totalAmount}]
     */
    List<java.util.Map<String, Object>> selectMonthlyTrend();

    /**
     * 按月份汇总寮费总额
     *
     * @param feeMonth 费用月份
     * @return 总额
     */
    Long sumAmountByMonth(@Param("feeMonth") String feeMonth);
}
