package com.company.housing.mapper;

import com.company.housing.entity.OperationLog;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 操作日志持久层接口
 * <p>
 * 仅负责操作日志表的 CRUD 操作，不包含任何业务逻辑。
 *
 * @author Housing Team
 * @date 2026-06-06
 */
public interface OperationLogMapper {

    /**
     * 分页查询操作日志列表（支持操作人/动作/日期范围筛选）
     *
     * @param operator  操作人
     * @param action    操作动作
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @param offset    偏移量
     * @param pageSize  每页数量
     * @return 日志列表
     */
    List<OperationLog> selectList(@Param("operator") String operator,
                                   @Param("action") String action,
                                   @Param("startDate") String startDate,
                                   @Param("endDate") String endDate,
                                   @Param("offset") Integer offset,
                                   @Param("pageSize") Integer pageSize);

    /**
     * 统计符合条件的日志总数
     *
     * @param operator  操作人
     * @param action    操作动作
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 总记录数
     */
    Long count(@Param("operator") String operator,
               @Param("action") String action,
               @Param("startDate") String startDate,
               @Param("endDate") String endDate);

    /**
     * 新增操作日志
     *
     * @param log 日志实体
     * @return 影响行数
     */
    int insert(OperationLog log);
}
