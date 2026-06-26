package com.company.housing.controller;

import com.company.housing.entity.common.PageResult;
import com.company.housing.entity.common.Result;
import com.company.housing.entity.dto.LogQueryDTO;
import com.company.housing.entity.dto.RoleUpdateDTO;
import com.company.housing.entity.vo.LogVO;
import com.company.housing.entity.vo.RoleVO;
import com.company.housing.service.SystemService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 系统设置控制器
 * <p>
 * 负责角色管理、Excel 导入及操作日志查询。
 *
 * @author Housing Team
 * @date 2026-06-06
 */
@RestController
@RequestMapping("/api/system")
@Validated
public class SystemController {

    private static final Logger log = LoggerFactory.getLogger(SystemController.class);

    private final SystemService systemService;

    public SystemController(SystemService systemService) {
        this.systemService = systemService;
    }

    /**
     * 查询全部角色列表
     * <p>
     * GET /api/system/roles
     *
     * @return 角色列表
     */
    @GetMapping("/roles")
    public Result<List<RoleVO>> listRoles() {
        log.info("ロール一覧照会");
        List<RoleVO> roles = systemService.listRoles();
        return Result.success(roles);
    }

    /**
     * 更新角色权限
     * <p>
     * PUT /api/system/roles/{id}
     *
     * @param id  角色 ID
     * @param dto 权限更新参数
     * @return 更新后的角色信息
     */
    @PutMapping("/roles/{id}")
    public Result<RoleVO> updateRolePermissions(@PathVariable String id,
                                                 @Valid @RequestBody RoleUpdateDTO dto) {
        log.info("ロール権限更新: id={}, permissions={}", id, dto.getPermissions());
        RoleVO roleVO = systemService.updateRolePermissions(id, dto);
        return Result.success("ロール権限を更新しました", roleVO);
    }

    /**
     * Excel 导入
     * <p>
     * POST /api/system/excel/import
     *
     * @param file 上传的 Excel 文件
     * @return 导入记录数
     */
    @PostMapping("/excel/import")
    public Result<Integer> importExcel(@RequestParam("file") MultipartFile file) {
        log.info("Excelインポート: fileName={}, size={}",
                file.getOriginalFilename(), file.getSize());
        Integer count = systemService.importExcel(file);
        return Result.success("インポートが完了しました（" + count + "件）", count);
    }

    /**
     * 分页查询操作日志
     * <p>
     * GET /api/system/logs
     *
     * @param operator  操作人筛选
     * @param action    操作动作筛选
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @param page      页码（默认1）
     * @param pageSize  每页数量（默认10）
     * @return 分页操作日志列表
     */
    @GetMapping("/logs")
    public Result<PageResult<LogVO>> listLogs(
            @RequestParam(required = false) String operator,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize) {

        log.info("操作ログ照会: operator={}, action={}, page={}, pageSize={}",
                operator, action, page, pageSize);

        LogQueryDTO queryDTO = new LogQueryDTO(operator, action, startDate, endDate, page, pageSize);
        PageResult<LogVO> pageResult = systemService.listLogs(queryDTO);
        return Result.success(pageResult);
    }
}
