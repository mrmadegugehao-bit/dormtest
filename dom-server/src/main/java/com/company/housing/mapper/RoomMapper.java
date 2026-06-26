package com.company.housing.mapper;

import com.company.housing.entity.Room;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 部屋持久层接口
 * <p>
 * 仅负责部屋表的 CRUD 操作，不包含任何业务逻辑。
 *
 * @author Housing Team
 * @date 2026-06-06
 */
public interface RoomMapper {

    /**
     * 分页查询部屋列表（支持关键字/寮ID/定员/房态筛选）
     *
     * @param keyword   关键字（部屋名/寮名/备注模糊搜索）
     * @param dormId    所属寮 ID
     * @param capacity  定员筛选
     * @param status    房态筛选
     * @param offset    偏移量
     * @param pageSize  每页数量
     * @return 部屋列表
     */
    List<Room> selectList(@Param("keyword") String keyword,
                          @Param("dormId") String dormId,
                          @Param("capacity") Integer capacity,
                          @Param("status") String status,
                          @Param("offset") Integer offset,
                          @Param("pageSize") Integer pageSize);

    /**
     * 统计符合条件的部屋总数
     *
     * @param keyword  关键字
     * @param dormId   所属寮 ID
     * @param capacity 定员
     * @param status   房态
     * @return 总记录数
     */
    Long count(@Param("keyword") String keyword,
               @Param("dormId") String dormId,
               @Param("capacity") Integer capacity,
               @Param("status") String status);

    /**
     * 根据 ID 查询部屋详情
     *
     * @param id 部屋 ID
     * @return 部屋实体
     */
    Room selectById(@Param("id") String id);

    /**
     * 新增部屋
     *
     * @param room 部屋实体
     * @return 影响行数
     */
    int insert(Room room);

    /**
     * 更新部屋信息
     *
     * @param room 部屋实体
     * @return 影响行数
     */
    int update(Room room);

    /**
     * 删除部屋
     *
     * @param id 部屋 ID
     * @return 影响行数
     */
    int deleteById(@Param("id") String id);

    /**
     * 根据寮 ID 查询全部部屋列表（不分页，用于费用计算等内部场景）
     *
     * @param dormId 寮 ID
     * @return 部屋列表
     */
    List<Room> selectListByDormId(@Param("dormId") String dormId);

    /**
     * 根据房态统计部屋数量
     *
     * @param status 房态
     * @return 数量
     */
    Long countByStatus(@Param("status") String status);
}
