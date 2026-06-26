package com.company.housing.controller;

import com.company.housing.entity.common.PageResult;
import com.company.housing.entity.common.Result;
import com.company.housing.entity.dto.ApproveCheckoutDTO;
import com.company.housing.entity.dto.CheckoutCreateDTO;
import com.company.housing.entity.dto.CheckoutQueryDTO;
import com.company.housing.entity.vo.CheckoutVO;
import com.company.housing.service.CheckoutService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 退寮管理控制器
 * <p>
 * 负责退寮申请的增删改查及审批、完成操作。
 *
 * @author Housing Team
 * @date 2026-06-06
 */
@RestController
@RequestMapping("/api/checkouts")
@Validated
public class CheckoutController {

    private static final Logger log = LoggerFactory.getLogger(CheckoutController.class);

    private final CheckoutService checkoutService;

    public CheckoutController(CheckoutService checkoutService) {
        this.checkoutService = checkoutService;
    }

    /**
     * 分页查询退寮申请列表
     * <p>
     * GET /api/checkouts
     *
     * @param keyword   关键字（退寮人姓名模糊搜索）
     * @param status    申请状态筛选
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @param page      页码（默认1）
     * @param pageSize  每页数量（默认10）
     * @return 分页退寮申请列表
     */
    @GetMapping
    public Result<PageResult<CheckoutVO>> listCheckouts(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize) {

        log.info("退寮申請リスト照会: keyword={}, status={}, page={}, pageSize={}",
                keyword, status, page, pageSize);

        CheckoutQueryDTO queryDTO = new CheckoutQueryDTO(keyword, status, startDate, endDate, page, pageSize);
        PageResult<CheckoutVO> pageResult = checkoutService.listCheckouts(queryDTO);
        return Result.success(pageResult);
    }

    /**
     * 查询退寮申请详情
     * <p>
     * GET /api/checkouts/{id}
     *
     * @param id 申请 ID
     * @return 退寮申请详情
     */
    @GetMapping("/{id}")
    public Result<CheckoutVO> getCheckout(@PathVariable String id) {
        log.info("退寮申請詳細照会: id={}", id);
        CheckoutVO checkoutVO = checkoutService.getCheckoutById(id);
        return Result.success(checkoutVO);
    }

    /**
     * 提交退寮申请
     * <p>
     * POST /api/checkouts
     *
     * @param createDTO 退寮申请参数
     * @return 创建的申请信息
     */
    @PostMapping
    public Result<CheckoutVO> createCheckout(@Valid @RequestBody CheckoutCreateDTO createDTO) {
        log.info("退寮申請登録: residentName={}, roomId={}",
                createDTO.getResidentName(), createDTO.getRoomId());
        CheckoutVO checkoutVO = checkoutService.createCheckout(createDTO);
        return Result.success("退寮申請を登録しました", checkoutVO);
    }

    /**
     * 审批通过退寮申请
     * <p>
     * PUT /api/checkouts/{id}/approve
     *
     * @param id         申请 ID
     * @param approveDTO 审批参数（含审批意见）
     * @return 审批结果
     */
    @PutMapping("/{id}/approve")
    public Result<CheckoutVO> approveCheckout(@PathVariable String id,
                                               @Valid @RequestBody ApproveCheckoutDTO approveDTO) {
        log.info("退寮申請承認: id={}", id);
        CheckoutVO checkoutVO = checkoutService.approveCheckout(id, approveDTO);
        return Result.success("退寮申請を承認しました", checkoutVO);
    }

    /**
     * 完成退寮
     * <p>
     * PUT /api/checkouts/{id}/complete
     *
     * @param id 申请 ID
     * @return 完成结果
     */
    @PutMapping("/{id}/complete")
    public Result<CheckoutVO> completeCheckout(@PathVariable String id) {
        log.info("退寮完了: id={}", id);
        CheckoutVO checkoutVO = checkoutService.completeCheckout(id);
        return Result.success("退寮が完了しました", checkoutVO);
    }
}
