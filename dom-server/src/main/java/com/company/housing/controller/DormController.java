package com.company.housing.controller;

import com.company.housing.entity.common.PageResult;
import com.company.housing.entity.common.Result;
import com.company.housing.entity.dto.DormCreateDTO;
import com.company.housing.entity.dto.DormQueryDTO;
import com.company.housing.entity.vo.DormVO;
import com.company.housing.service.DormService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 寮管理控制器
 * <p>
 * 负责寮的增删改查操作。
 *
 * @author Housing Team
 * @date 2026-06-06
 */
@RestController
@RequestMapping("/api/dorms")
@Validated
public class DormController {

    private static final Logger log = LoggerFactory.getLogger(DormController.class);

    private final DormService dormService;

    public DormController(DormService dormService) {
        this.dormService = dormService;
    }

    /**
     * 查询寮列表
     * <p>
     * GET /api/dorms
     *
     * @param keyword    关键字（名称/地址模糊搜索）
     * @param genderType 性别类型
     * @param location   所在地
     * @param page       页码（默认1）
     * @param pageSize   每页数量（默认10）
     * @return 分页寮列表
     */
    @GetMapping
    public Result<PageResult<DormVO>> listDorms(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String genderType,
            @RequestParam(required = false) String location,
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize) {

        log.info("寮列表查询: keyword={}, genderType={}, location={}, page={}, pageSize={}",
                keyword, genderType, location, page, pageSize);

        DormQueryDTO queryDTO = new DormQueryDTO(keyword, genderType, location, page, pageSize);
        PageResult<DormVO> pageResult = dormService.listDorms(queryDTO);
        return Result.success(pageResult);
    }

    /**
     * 查询寮详情
     * <p>
     * GET /api/dorms/{id}
     *
     * @param id 寮 ID
     * @return 寮详情
     */
    @GetMapping("/{id}")
    public Result<DormVO> getDorm(@PathVariable String id) {
        log.info("寮详情查询: id={}", id);
        DormVO dormVO = dormService.getDormById(id);
        return Result.success(dormVO);
    }

    /**
     * 新增寮
     * <p>
     * POST /api/dorms
     *
     * @param createDTO 寮创建参数
     * @return 新增的寮信息
     */
    @PostMapping
    public Result<DormVO> createDorm(@Valid @RequestBody DormCreateDTO createDTO) {
        log.info("寮新增: name={}", createDTO.getName());
        DormVO dormVO = dormService.createDorm(createDTO);
        return Result.success("寮を追加しました", dormVO);
    }

    /**
     * 修改寮
     * <p>
     * PUT /api/dorms/{id}
     *
     * @param id        寮 ID
     * @param createDTO 寮修改参数（仅传入需更新的字段）
     * @return 修改后的寮信息
     */
    @PutMapping("/{id}")
    public Result<DormVO> updateDorm(@PathVariable String id,
                                     @Valid @RequestBody DormCreateDTO createDTO) {
        log.info("寮更新: id={}, name={}", id, createDTO.getName());
        DormVO dormVO = dormService.updateDorm(id, createDTO);
        return Result.success("寮情報を更新しました", dormVO);
    }

    /**
     * 删除寮
     * <p>
     * DELETE /api/dorms/{id}
     *
     * @param id 寮 ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteDorm(@PathVariable String id) {
        log.info("寮削除: id={}", id);
        dormService.deleteDorm(id);
        return Result.success("寮を削除しました", null);
    }
}
