package com.company.housing.service;

import com.company.housing.entity.common.PageResult;
import com.company.housing.entity.dto.RoomCreateDTO;
import com.company.housing.entity.dto.RoomQueryDTO;
import com.company.housing.entity.vo.RoomVO;

/**
 * 部屋管理服务接口
 *
 * @author Housing Team
 * @date 2026-06-06
 */
public interface RoomService {

    /**
     * 分页查询部屋列表
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    PageResult<RoomVO> listRooms(RoomQueryDTO queryDTO);

    /**
     * 查询部屋详情
     *
     * @param id 部屋 ID
     * @return 部屋信息
     */
    RoomVO getRoomById(String id);

    /**
     * 新增部屋
     * <p>
     * 自动根据 dormId 查找寮名称填充 dormName，
     * 同时更新对应寮的 roomCount +1、capacity 累加。
     *
     * @param createDTO 部屋创建参数
     * @return 新增的部屋信息
     */
    RoomVO createRoom(RoomCreateDTO createDTO);

    /**
     * 修改部屋信息
     * <p>
     * dormId 变更时自动同步寮名称。
     *
     * @param id        部屋 ID
     * @param createDTO 部屋修改参数
     * @return 修改后的部屋信息
     */
    RoomVO updateRoom(String id, RoomCreateDTO createDTO);

    /**
     * 删除部屋
     * <p>
     * 删除前校验：若 status = IN_USE，则抛出业务异常禁止删除。
     * 删除后自动将对应寮的 roomCount -1、capacity 减去该部屋的定员。
     *
     * @param id 部屋 ID
     */
    void deleteRoom(String id);
}
