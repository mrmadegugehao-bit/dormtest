package com.company.housing.service.impl;

import com.company.housing.constant.Constants;
import com.company.housing.entity.OperationLog;
import com.company.housing.entity.Role;
import com.company.housing.entity.common.PageResult;
import com.company.housing.entity.dto.LogQueryDTO;
import com.company.housing.entity.dto.RoleUpdateDTO;
import com.company.housing.entity.vo.LogVO;
import com.company.housing.entity.vo.RoleVO;
import com.company.housing.exception.BusinessException;
import com.company.housing.mapper.OperationLogMapper;
import com.company.housing.mapper.RoleMapper;
import com.company.housing.service.SystemService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 系统设置服务实现
 *
 * @author Housing Team
 * @date 2026-06-06
 */
@Service
public class SystemServiceImpl implements SystemService {

    private static final Logger log = LoggerFactory.getLogger(SystemServiceImpl.class);

    /** 日志 ID 前缀 */
    private static final String LOG_ID_PREFIX = "lg";
    /** 日期格式化器 */
    private static final DateTimeFormatter DTF = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final RoleMapper roleMapper;
    private final OperationLogMapper operationLogMapper;

    public SystemServiceImpl(RoleMapper roleMapper,
                             OperationLogMapper operationLogMapper) {
        this.roleMapper = roleMapper;
        this.operationLogMapper = operationLogMapper;
    }

    @Override
    public List<RoleVO> listRoles() {
        List<Role> roles = roleMapper.selectAll();
        if (roles == null || roles.isEmpty()) {
            return Collections.emptyList();
        }
        return roles.stream().map(this::toRoleVO).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RoleVO updateRolePermissions(String id, RoleUpdateDTO dto) {
        // 校验角色存在
        Role role = roleMapper.selectById(id);
        if (role == null) {
            throw new BusinessException(404, "ロールが見つかりません: " + id);
        }

        // 将权限列表转为逗号分隔字符串存储
        String permissionsStr = String.join(",", dto.getPermissions());
        roleMapper.updatePermissions(id, permissionsStr);

        // 记录操作日志
        saveLog("SYSTEM", "UPDATE_ROLE_PERMISSIONS",
                "Role: " + role.getName(),
                "SUCCESS",
                "権限更新: " + permissionsStr);

        log.info("ロール権限更新: id={}, name={}, permissions={}", id, role.getName(), permissionsStr);

        // 重新查询返回最新数据
        Role updatedRole = roleMapper.selectById(id);
        return toRoleVO(updatedRole);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer importExcel(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(400, "アップロードファイルが空です");
        }

        // 校验文件类型
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null ||
                (!originalFilename.endsWith(".xlsx") && !originalFilename.endsWith(".xls"))) {
            throw new BusinessException(400, "Excelファイル（.xlsx/.xls）のみアップロード可能です");
        }

        // TODO: 实际 Excel 解析逻辑 — 可使用 Apache POI 解析 Excel 数据
        int importedCount = 0;

        // 记录操作日志
        saveLog("SYSTEM", "IMPORT_EXCEL",
                "File: " + originalFilename,
                "SUCCESS",
                "インポート件数: " + importedCount);

        log.info("Excelインポート完了: fileName={}, count={}", originalFilename, importedCount);

        return importedCount;
    }

    @Override
    public PageResult<LogVO> listLogs(LogQueryDTO queryDTO) {
        // 参数默认值处理
        Integer page = (queryDTO.getPage() != null && queryDTO.getPage() > 0)
                ? queryDTO.getPage() : Constants.DEFAULT_PAGE;
        Integer pageSize = (queryDTO.getPageSize() != null && queryDTO.getPageSize() > 0)
                ? queryDTO.getPageSize() : Constants.DEFAULT_PAGE_SIZE;
        Integer offset = (page - 1) * pageSize;

        // 查询数据
        List<OperationLog> list = operationLogMapper.selectList(
                queryDTO.getOperator(), queryDTO.getAction(),
                queryDTO.getStartDate(), queryDTO.getEndDate(),
                offset, pageSize);

        // 查询总数
        Long total = operationLogMapper.count(
                queryDTO.getOperator(), queryDTO.getAction(),
                queryDTO.getStartDate(), queryDTO.getEndDate());

        // Entity → VO 转换
        List<LogVO> voList = Collections.emptyList();
        if (list != null && !list.isEmpty()) {
            voList = list.stream().map(this::toLogVO).collect(Collectors.toList());
        }

        return new PageResult<>(voList, total, page, pageSize);
    }

    /**
     * Role Entity → Role VO 转换
     */
    private RoleVO toRoleVO(Role entity) {
        if (entity == null) {
            return null;
        }
        RoleVO vo = new RoleVO();
        vo.setId(entity.getId());
        vo.setName(entity.getName());
        vo.setDescription(entity.getDescription());
        // 将逗号分隔的权限字符串转为列表
        if (entity.getPermissions() != null && !entity.getPermissions().isEmpty()) {
            vo.setPermissions(Arrays.asList(entity.getPermissions().split(",")));
        } else {
            vo.setPermissions(Collections.emptyList());
        }
        return vo;
    }

    /**
     * OperationLog Entity → Log VO 转换
     */
    private LogVO toLogVO(OperationLog entity) {
        LogVO vo = new LogVO();
        vo.setId(entity.getId());
        vo.setOperator(entity.getOperator());
        vo.setAction(entity.getAction());
        vo.setTarget(entity.getTarget());
        vo.setResult(entity.getResult());
        vo.setTimestamp(entity.getTimestamp());
        vo.setDetail(entity.getDetail());
        return vo;
    }

    /**
     * 保存操作日志
     *
     * @param operator 操作人
     * @param action   操作动作
     * @param target   操作目标
     * @param result   操作结果
     * @param detail   操作详情
     */
    private void saveLog(String operator, String action, String target,
                         String result, String detail) {
        OperationLog logEntry = new OperationLog();
        logEntry.setId(LOG_ID_PREFIX + UUID.randomUUID().toString().substring(0, 8));
        logEntry.setOperator(operator);
        logEntry.setAction(action);
        logEntry.setTarget(target);
        logEntry.setResult(result);
        logEntry.setTimestamp(LocalDateTime.now().format(DTF));
        logEntry.setDetail(detail);
        logEntry.setCreatedAt(LocalDateTime.now());
        operationLogMapper.insert(logEntry);
    }
}
