package com.company.housing.controller;

import com.company.housing.entity.common.PageResult;
import com.company.housing.entity.common.Result;
import com.company.housing.entity.dto.ApproveDTO;
import com.company.housing.entity.dto.CheckinCreateDTO;
import com.company.housing.entity.dto.CheckinQueryDTO;
import com.company.housing.entity.dto.RejectDTO;
import com.company.housing.entity.vo.CheckinVO;
import com.company.housing.service.CheckinService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 入寮管理控制器
 * <p>
 * 负责入寮申请的增删改查及审批操作。
 *
 * @author Housing Team
 * @date 2026-06-06
 */
@RestController
@RequestMapping("/api/checkins")
@Validated
public class CheckinController {

    private static final Logger log = LoggerFactory.getLogger(CheckinController.class);

    private final CheckinService checkinService;

    public CheckinController(CheckinService checkinService) {
        this.checkinService = checkinService;
    }

    /**
     * 分页查询入寮申请列表
     * <p>
     * GET /api/checkins
     *
     * @param keyword   关键字（申请人姓名模糊搜索）
     * @param status    申请状态筛选
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @param page      页码（默认1）
     * @param pageSize  每页数量（默认10）
     * @return 分页入寮申请列表
     */
    @GetMapping
    public Result<PageResult<CheckinVO>> listCheckins(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize) {

        log.info("入寮申請リスト照会: keyword={}, status={}, page={}, pageSize={}",
                keyword, status, page, pageSize);

        CheckinQueryDTO queryDTO = new CheckinQueryDTO(keyword, status, startDate, endDate, page, pageSize);
        PageResult<CheckinVO> pageResult = checkinService.listCheckins(queryDTO);
        return Result.success(pageResult);
    }

    /**
     * 查询入寮申请详情
     * <p>
     * GET /api/checkins/{id}
     *
     * @param id 申请 ID
     * @return 入寮申请详情
     */
    @GetMapping("/{id}")
    public Result<CheckinVO> getCheckin(@PathVariable String id) {
        log.info("入寮申請詳細照会: id={}", id);
        CheckinVO checkinVO = checkinService.getCheckinById(id);
        return Result.success(checkinVO);
    }

    /**
     * 提交入寮申请
     * <p>
     * POST /api/checkins
     *
     * @param createDTO 入寮申请参数
     * @return 创建的申请信息
     */
    @PostMapping
    public Result<CheckinVO> createCheckin(@Valid @RequestBody CheckinCreateDTO createDTO) {
        log.info("入寮申請登録: applicantName={}, preferredDormId={}",
                createDTO.getApplicantName(), createDTO.getPreferredDormId());
        CheckinVO checkinVO = checkinService.createCheckin(createDTO);
        return Result.success("入寮申請を登録しました", checkinVO);
    }

    /**
     * 审批通过入寮申请
     * <p>
     * PUT /api/checkins/{id}/approve
     *
     * @param id         申请 ID
     * @param approveDTO 审批参数（含分配房间ID和审批意见）
     * @return 审批结果
     */
    @PutMapping("/{id}/approve")
    public Result<CheckinVO> approveCheckin(@PathVariable String id,
                                             @Valid @RequestBody ApproveDTO approveDTO) {
        log.info("入寮申請承認: id={}, assignedRoomId={}", id, approveDTO.getAssignedRoomId());
        CheckinVO checkinVO = checkinService.approveCheckin(id, approveDTO);
        return Result.success("入寮申請を承認しました", checkinVO);
    }

    /**
     * 审批拒绝入寮申请
     * <p>
     * PUT /api/checkins/{id}/reject
     *
     * @param id        申请 ID
     * @param rejectDTO 拒绝参数（含拒绝理由）
     * @return 拒绝结果
     */
    @PutMapping("/{id}/reject")
    public Result<CheckinVO> rejectCheckin(@PathVariable String id,
                                            @Valid @RequestBody RejectDTO rejectDTO) {
        log.info("入寮申請却下: id={}, reason={}", id, rejectDTO.getReviewComment());
        CheckinVO checkinVO = checkinService.rejectCheckin(id, rejectDTO);
        return Result.success("入寮申請を却下しました", checkinVO);
    }
}
