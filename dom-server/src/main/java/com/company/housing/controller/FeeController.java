package com.company.housing.controller;

import com.company.housing.entity.common.PageResult;
import com.company.housing.entity.common.Result;
import com.company.housing.entity.dto.CalculateDTO;
import com.company.housing.entity.dto.FeeQueryDTO;
import com.company.housing.entity.vo.FeeSummaryVO;
import com.company.housing.entity.vo.FeeVO;
import com.company.housing.service.FeeService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 寮费管理控制器
 * <p>
 * 负责寮费的查询、计算、统计摘要及导出操作。
 *
 * @author Housing Team
 * @date 2026-06-06
 */
@RestController
@RequestMapping("/api/fees")
@Validated
public class FeeController {

    private static final Logger log = LoggerFactory.getLogger(FeeController.class);

    private final FeeService feeService;

    public FeeController(FeeService feeService) {
        this.feeService = feeService;
    }

    /**
     * 分页查询寮费记录列表
     * <p>
     * GET /api/fees
     *
     * @param keyword       关键字（入住人姓名模糊搜索）
     * @param feeMonth      费用月份
     * @param dormId        寮 ID 筛选
     * @param paymentStatus 支付状态筛选
     * @param page          页码（默认1）
     * @param pageSize      每页数量（默认10）
     * @return 分页寮费记录列表
     */
    @GetMapping
    public Result<PageResult<FeeVO>> listFees(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String feeMonth,
            @RequestParam(required = false) String dormId,
            @RequestParam(required = false) String paymentStatus,
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize) {

        log.info("寮費リスト照会: keyword={}, feeMonth={}, dormId={}, paymentStatus={}, page={}, pageSize={}",
                keyword, feeMonth, dormId, paymentStatus, page, pageSize);

        FeeQueryDTO queryDTO = new FeeQueryDTO(keyword, feeMonth, dormId, paymentStatus, page, pageSize);
        PageResult<FeeVO> pageResult = feeService.listFees(queryDTO);
        return Result.success(pageResult);
    }

    /**
     * 获取寮费统计摘要
     * <p>
     * GET /api/fees/summary
     *
     * @return 统计摘要数据（总入住人数/空房间数/当月寮费/入住率/月度趋势/待审批数量）
     */
    @GetMapping("/summary")
    public Result<FeeSummaryVO> getFeeSummary() {
        log.info("寮費サマリー照会");
        FeeSummaryVO summary = feeService.getFeeSummary();
        return Result.success(summary);
    }

    /**
     * 计算费用
     * <p>
     * POST /api/fees/calculate
     *
     * @param calculateDTO 计算参数（含 yearMonth 和可选的 dormId）
     * @return 生成记录数
     */
    @PostMapping("/calculate")
    public Result<Integer> calculateFees(@Valid @RequestBody CalculateDTO calculateDTO) {
        log.info("寮費計算: yearMonth={}, dormId={}",
                calculateDTO.getYearMonth(), calculateDTO.getDormId());
        Integer count = feeService.calculateFees(calculateDTO);
        return Result.success("費用計算が完了しました（" + count + "件）", count);
    }

    /**
     * 导出寮费记录
     * <p>
     * GET /api/fees/export
     *
     * @param keyword       关键字
     * @param feeMonth      费用月份
     * @param dormId        寮 ID
     * @param paymentStatus 支付状态
     * @return 导出文件名
     */
    @GetMapping("/export")
    public Result<String> exportFees(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String feeMonth,
            @RequestParam(required = false) String dormId,
            @RequestParam(required = false) String paymentStatus) {

        log.info("寮費エクスポート: keyword={}, feeMonth={}, dormId={}, paymentStatus={}",
                keyword, feeMonth, dormId, paymentStatus);

        FeeQueryDTO queryDTO = new FeeQueryDTO(keyword, feeMonth, dormId, paymentStatus, null, null);
        String fileName = feeService.exportFees(queryDTO);
        return Result.success("エクスポート成功", fileName);
    }
}
