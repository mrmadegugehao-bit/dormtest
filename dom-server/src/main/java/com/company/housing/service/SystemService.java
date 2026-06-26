package com.company.housing.service;

import com.company.housing.entity.common.PageResult;
import com.company.housing.entity.dto.LogQueryDTO;
import com.company.housing.entity.dto.RoleUpdateDTO;
import com.company.housing.entity.vo.LogVO;
import com.company.housing.entity.vo.RoleVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 系统设置服务接口
 *
 * @author Housing Team
 * @date 2026-06-06
 */
public interface SystemService {

    /**
     * 查询全部角色列表
     *
     * @return 角色 VO 列表
     */
    List<RoleVO> listRoles();

    /**
     * 更新角色权限
     *
     * @param id      角色 ID
     * @param dto     权限更新参数
     * @return 更新后的角色 VO
     */
    RoleVO updateRolePermissions(String id, RoleUpdateDTO dto);

    /**
     * Excel 导入
     *
     * @param file 上传的 Excel 文件
     * @return 导入记录数
     */
    Integer importExcel(MultipartFile file);

    /**
     * 分页查询操作日志
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    PageResult<LogVO> listLogs(LogQueryDTO queryDTO);
}
