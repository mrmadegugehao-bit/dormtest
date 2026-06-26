package com.company.housing.mapper;

import com.company.housing.entity.User;
import org.apache.ibatis.annotations.Param;

/**
 * 用户持久层接口
 * <p>
 * 仅负责用户表的 CRUD 操作，不包含任何业务逻辑。
 *
 * @author Housing Team
 * @date 2026-06-06
 */
public interface UserMapper {

    /**
     * 根据用户名查询用户
     *
     * @param username 用户名
     * @return 用户实体（不存在返回 null）
     */
    User selectByUsername(@Param("username") String username);

    /**
     * 根据用户 ID 查询
     *
     * @param id 用户 ID
     * @return 用户实体
     */
    User selectById(@Param("id") String id);

    /**
     * 新增用户
     *
     * @param user 用户实体
     * @return 影响行数
     */
    int insert(User user);
}
