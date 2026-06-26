package com.company.housing.mapper;

import com.company.housing.entity.Role;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 角色持久层接口
 * <p>
 * 仅负责角色表的 CRUD 操作，不包含任何业务逻辑。
 *
 * @author Housing Team
 * @date 2026-06-06
 */
public interface RoleMapper {

    /**
     * 查询全部角色列表
     *
     * @return 角色列表
     */
    List<Role> selectAll();

    /**
     * 根据 ID 查询角色
     *
     * @param id 角色 ID
     * @return 角色实体
     */
    Role selectById(@Param("id") String id);

    /**
     * 更新角色权限
     *
     * @param id          角色 ID
     * @param permissions 权限字符串（逗号分隔）
     * @return 影响行数
     */
    int updatePermissions(@Param("id") String id,
                           @Param("permissions") String permissions);
}
