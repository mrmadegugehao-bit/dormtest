package com.company.housing.mapper;

import com.company.housing.entity.Dorm;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 寮持久层接口
 * <p>
 * 仅负责寮表的 CRUD 操作，不包含任何业务逻辑。
 *
 * @author Housing Team
 * @date 2026-06-06
 */
public interface DormMapper {

    /**
     * 分页查询寮列表（支持关键字/性别/所在地筛选）
     *
     * @param keyword    关键字（名称/地址模糊匹配）
     * @param genderType 性别类型精确匹配
     * @param location   所在地（地址模糊匹配）
     * @param offset     偏移量
     * @param pageSize   每页数量
     * @return 寮列表
     */
    List<Dorm> selectList(@Param("keyword") String keyword,
                          @Param("genderType") String genderType,
                          @Param("location") String location,
                          @Param("offset") Integer offset,
                          @Param("pageSize") Integer pageSize);

    /**
     * 统计符合条件的寮总数
     *
     * @param keyword    关键字
     * @param genderType 性别类型
     * @param location   所在地
     * @return 总记录数
     */
    Long count(@Param("keyword") String keyword,
               @Param("genderType") String genderType,
               @Param("location") String location);

    /**
     * 根据 ID 查询寮详情
     *
     * @param id 寮 ID
     * @return 寮实体
     */
    Dorm selectById(@Param("id") String id);

    /**
     * 新增寮
     *
     * @param dorm 寮实体
     * @return 影响行数
     */
    int insert(Dorm dorm);

    /**
     * 更新寮信息
     *
     * @param dorm 寮实体
     * @return 影响行数
     */
    int update(Dorm dorm);

    /**
     * 删除寮
     *
     * @param id 寮 ID
     * @return 影响行数
     */
    int deleteById(@Param("id") String id);

    /**
     * 查询全部寮列表（不分页，用于费用计算等内部场景）
     *
     * @return 全部寮列表
     */
    List<Dorm> selectAll();
}
