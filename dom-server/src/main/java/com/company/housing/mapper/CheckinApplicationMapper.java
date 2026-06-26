package com.company.housing.mapper;

import com.company.housing.entity.CheckinApplication;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 入寮申请持久层接口
 * <p>
 * 仅负责入寮申请表的 CRUD 操作，不包含任何业务逻辑。
 *
 * @author Housing Team
 * @date 2026-06-06
 */
public interface CheckinApplicationMapper {

    /**
     * 分页查询入寮申请列表（支持关键字/状态/日期范围筛选）
     *
     * @param keyword   关键字（申请人姓名模糊匹配）
     * @param status    申请状态精确匹配
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @param offset    偏移量
     * @param pageSize  每页数量
     * @return 入寮申请列表
     */
    List<CheckinApplication> selectList(@Param("keyword") String keyword,
                                         @Param("status") String status,
                                         @Param("startDate") String startDate,
                                         @Param("endDate") String endDate,
                                         @Param("offset") Integer offset,
                                         @Param("pageSize") Integer pageSize);

    /**
     * 统计符合条件的入寮申请总数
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
     * 根据 ID 查询入寮申请详情
     *
     * @param id 申请 ID
     * @return 入寮申请实体
     */
    CheckinApplication selectById(@Param("id") String id);

    /**
     * 新增入寮申请
     *
     * @param checkin 入寮申请实体
     * @return 影响行数
     */
    int insert(CheckinApplication checkin);

    /**
     * 更新入寮申请状态
     *
     * @param id            申请 ID
     * @param status        新状态
     * @param reviewComment 审批意见
     * @param assignedRoomId 分配的房间 ID（可为 null）
     * @param assignedRoomName 分配的房间名称（可为 null）
     * @return 影响行数
     */
    int updateStatus(@Param("id") String id,
                     @Param("status") String status,
                     @Param("reviewComment") String reviewComment,
                     @Param("assignedRoomId") String assignedRoomId,
                     @Param("assignedRoomName") String assignedRoomName);

    /**
     * 统计指定状态的入寮申请数量
     *
     * @param status 申请状态
     * @return 数量
     */
    Long countByStatus(@Param("status") String status);
}
