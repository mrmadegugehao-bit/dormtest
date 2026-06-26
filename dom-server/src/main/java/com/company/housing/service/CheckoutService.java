package com.company.housing.service;

import com.company.housing.entity.common.PageResult;
import com.company.housing.entity.dto.ApproveCheckoutDTO;
import com.company.housing.entity.dto.CheckoutCreateDTO;
import com.company.housing.entity.dto.CheckoutQueryDTO;
import com.company.housing.entity.vo.CheckoutVO;

/**
 * 退寮管理服务接口
 *
 * @author Housing Team
 * @date 2026-06-06
 */
public interface CheckoutService {

    /**
     * 分页查询退寮申请列表
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    PageResult<CheckoutVO> listCheckouts(CheckoutQueryDTO queryDTO);

    /**
     * 查询退寮申请详情
     *
     * @param id 申请 ID
     * @return 退寮申请 VO
     */
    CheckoutVO getCheckoutById(String id);

    /**
     * 提交退寮申请
     *
     * @param createDTO 退寮申请参数
     * @return 创建的申请 VO
     */
    CheckoutVO createCheckout(CheckoutCreateDTO createDTO);

    /**
     * 审批通过退寮申请
     * <p>
     * 状态必须为 PENDING、reviewComment 必填。
     *
     * @param id        申请 ID
     * @param approveDTO 审批参数
     * @return 审批结果 VO
     */
    CheckoutVO approveCheckout(String id, ApproveCheckoutDTO approveDTO);

    /**
     * 完成退寮
     * <p>
     * 状态必须为 APPROVED、room.occupiedCount-1、dorm.occupiedCount-1、
     * occupiedCount 归零时 room.status 设为 EMPTY。
     *
     * @param id 申请 ID
     * @return 完成结果 VO
     */
    CheckoutVO completeCheckout(String id);
}
