package com.company.housing.service;

import com.company.housing.entity.common.PageResult;
import com.company.housing.entity.dto.ApproveDTO;
import com.company.housing.entity.dto.CheckinCreateDTO;
import com.company.housing.entity.dto.CheckinQueryDTO;
import com.company.housing.entity.dto.RejectDTO;
import com.company.housing.entity.vo.CheckinVO;

/**
 * 入寮管理服务接口
 *
 * @author Housing Team
 * @date 2026-06-06
 */
public interface CheckinService {

    /**
     * 分页查询入寮申请列表
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    PageResult<CheckinVO> listCheckins(CheckinQueryDTO queryDTO);

    /**
     * 查询入寮申请详情
     *
     * @param id 申请 ID
     * @return 入寮申请 VO
     */
    CheckinVO getCheckinById(String id);

    /**
     * 提交入寮申请
     * <p>
     * 校验 preferredDormId 对应的寮 genderType 与申请者 gender 一致。
     *
     * @param createDTO 入寮申请参数
     * @return 创建的申请 VO
     */
    CheckinVO createCheckin(CheckinCreateDTO createDTO);

    /**
     * 审批通过入寮申请
     * <p>
     * 状态必须为 PENDING、分配房间、更新 room.occupiedCount+1、dorm.occupiedCount+1、
     * 满员时将 room.status 设为 IN_USE。
     *
     * @param id        申请 ID
     * @param approveDTO 审批参数
     * @return 审批结果 VO
     */
    CheckinVO approveCheckin(String id, ApproveDTO approveDTO);

    /**
     * 审批拒绝入寮申请
     * <p>
     * 状态必须为 PENDING、reviewComment 必填。
     *
     * @param id        申请 ID
     * @param rejectDTO 拒绝参数
     * @return 拒绝结果 VO
     */
    CheckinVO rejectCheckin(String id, RejectDTO rejectDTO);
}
