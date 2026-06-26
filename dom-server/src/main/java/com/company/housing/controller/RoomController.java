package com.company.housing.controller;

import com.company.housing.entity.common.PageResult;
import com.company.housing.entity.common.Result;
import com.company.housing.entity.dto.RoomCreateDTO;
import com.company.housing.entity.dto.RoomQueryDTO;
import com.company.housing.entity.vo.RoomVO;
import com.company.housing.service.RoomService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 部屋管理控制器
 * <p>
 * 负责部屋的增删改查操作。
 *
 * @author Housing Team
 * @date 2026-06-06
 */
@RestController
@RequestMapping("/api/rooms")
@Validated
public class RoomController {

    private static final Logger log = LoggerFactory.getLogger(RoomController.class);

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    /**
     * 查询部屋列表
     * <p>
     * GET /api/rooms
     *
     * @param keyword   关键字（部屋名/寮名/备注模糊搜索）
     * @param dormId    所属寮 ID
     * @param capacity  定员筛选
     * @param status    房态筛选
     * @param page      页码（默认1）
     * @param pageSize  每页数量（默认10）
     * @return 分页部屋列表
     */
    @GetMapping
    public Result<PageResult<RoomVO>> listRooms(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String dormId,
            @RequestParam(required = false) Integer capacity,
            @RequestParam(required = false) String status,
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize) {

        log.info("部屋列表查询: keyword={}, dormId={}, capacity={}, status={}, page={}, pageSize={}",
                keyword, dormId, capacity, status, page, pageSize);

        RoomQueryDTO queryDTO = new RoomQueryDTO(keyword, dormId, capacity, status, page, pageSize);
        PageResult<RoomVO> pageResult = roomService.listRooms(queryDTO);
        return Result.success(pageResult);
    }

    /**
     * 查询部屋详情
     * <p>
     * GET /api/rooms/{id}
     *
     * @param id 部屋 ID
     * @return 部屋详情
     */
    @GetMapping("/{id}")
    public Result<RoomVO> getRoom(@PathVariable String id) {
        log.info("部屋详情查询: id={}", id);
        RoomVO roomVO = roomService.getRoomById(id);
        return Result.success(roomVO);
    }

    /**
     * 新增部屋
     * <p>
     * POST /api/rooms
     *
     * @param createDTO 部屋创建参数
     * @return 新增的部屋信息
     */
    @PostMapping
    public Result<RoomVO> createRoom(@Valid @RequestBody RoomCreateDTO createDTO) {
        log.info("部屋新增: name={}, dormId={}", createDTO.getName(), createDTO.getDormId());
        RoomVO roomVO = roomService.createRoom(createDTO);
        return Result.success("部屋を追加しました", roomVO);
    }

    /**
     * 修改部屋
     * <p>
     * PUT /api/rooms/{id}
     *
     * @param id        部屋 ID
     * @param createDTO 部屋修改参数（仅传入需更新的字段）
     * @return 修改后的部屋信息
     */
    @PutMapping("/{id}")
    public Result<RoomVO> updateRoom(@PathVariable String id,
                                     @Valid @RequestBody RoomCreateDTO createDTO) {
        log.info("部屋更新: id={}, name={}", id, createDTO.getName());
        RoomVO roomVO = roomService.updateRoom(id, createDTO);
        return Result.success("部屋情報を更新しました", roomVO);
    }

    /**
     * 删除部屋
     * <p>
     * DELETE /api/rooms/{id}
     *
     * @param id 部屋 ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteRoom(@PathVariable String id) {
        log.info("部屋削除: id={}", id);
        roomService.deleteRoom(id);
        return Result.success("部屋を削除しました", null);
    }
}
