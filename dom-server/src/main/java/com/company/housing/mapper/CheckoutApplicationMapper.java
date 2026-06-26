package com.company.housing.mapper;

import com.company.housing.entity.CheckoutApplication;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 退寮申请持久层接口
 * <p>
 * 仅负责退寮申请表的 CRUD 操作，不包含任何业务逻辑。
 *
 * @author Housing Team
 * @date 2026-06-06
 */
public interface CheckoutApplicationMapper {

    /**
     * 分页查询退寮申请列表（支持关键字/状态/日期范围筛选）
     *
     * @param keyword   关键字（退寮人姓名模糊匹配）
     * @param status    申请状态精确匹配
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @param offset    偏移量
     * @param pageSize  每页数量
     * @return 退寮申请列表
     */
    List<CheckoutApplication> selectList(@Param("keyword") String keyword,
                                          @Param("status") String status,
                                          @Param("startDate") String startDate,
                                          @Param("endDate") String endDate,
                                          @Param("offset") Integer offset,
                                          @Param("pageSize") Integer pageSize);

    /**
     * 统计符合条件的退寮申请总数
     *
     * @param keyword   关键字
     * @param status    申请状态
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 总记录数
     */
    Long count(@Param("keyword") String keyword,
               @Param("status") String status,
               @Param("startDate") String startDate,
               @Param("endDate") String endDate);

    /**
     * 根据 ID 查询退寮申请详情
     *
     * @param id 申请 ID
     * @return 退寮申请实体
     */
    CheckoutApplication selectById(@Param("id") String id);

    /**
     * 新增退寮申请
     *
     * @param checkout 退寮申请实体
     * @return 影响行数
     */
    int insert(CheckoutApplication checkout);

    /**
     * 更新退寮申请状态
     *
     * @param id            申请 ID
     * @param status        新状态
     * @param reviewComment 审批意见
     * @return 影响行数
     */
    int updateStatus(@Param("id") String id,
                     @Param("status") String status,
                     @Param("reviewComment") String reviewComment);

    /**
     * 统计指定状态的退寮申请数量
     *
     * @param status 申请状态
     * @return 数量
     */
    Long countByStatus(@Param("status") String status);
}
