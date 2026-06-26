package com.company.housing.service.impl;

import com.company.housing.constant.Constants;
import com.company.housing.entity.Dorm;
import com.company.housing.entity.Room;
import com.company.housing.entity.common.PageResult;
import com.company.housing.entity.dto.RoomCreateDTO;
import com.company.housing.entity.dto.RoomQueryDTO;
import com.company.housing.entity.vo.RoomVO;
import com.company.housing.exception.BusinessException;
import com.company.housing.mapper.DormMapper;
import com.company.housing.mapper.RoomMapper;
import com.company.housing.service.RoomService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 部屋管理服务实现
 *
 * @author Housing Team
 * @date 2026-06-06
 */
@Service
public class RoomServiceImpl implements RoomService {

    private static final Logger log = LoggerFactory.getLogger(RoomServiceImpl.class);

    /** 部屋 ID 前缀 */
    private static final String ROOM_ID_PREFIX = "r";

    private final RoomMapper roomMapper;
    private final DormMapper dormMapper;

    public RoomServiceImpl(RoomMapper roomMapper, DormMapper dormMapper) {
        this.roomMapper = roomMapper;
        this.dormMapper = dormMapper;
    }

    @Override
    public PageResult<RoomVO> listRooms(RoomQueryDTO queryDTO) {
        // 参数默认值处理
        Integer page = (queryDTO.getPage() != null && queryDTO.getPage() > 0)
                ? queryDTO.getPage() : Constants.DEFAULT_PAGE;
        Integer pageSize = (queryDTO.getPageSize() != null && queryDTO.getPageSize() > 0)
                ? queryDTO.getPageSize() : Constants.DEFAULT_PAGE_SIZE;
        Integer offset = (page - 1) * pageSize;

        // 查询数据
        List<Room> roomList = roomMapper.selectList(
                queryDTO.getKeyword(),
                queryDTO.getDormId(),
                queryDTO.getCapacity(),
                queryDTO.getStatus(),
                offset,
                pageSize
        );

        // 查询总数
        Long total = roomMapper.count(
                queryDTO.getKeyword(),
                queryDTO.getDormId(),
                queryDTO.getCapacity(),
                queryDTO.getStatus()
        );

        // Entity → VO 转换
        List<RoomVO> voList = Collections.emptyList();
        if (roomList != null && !roomList.isEmpty()) {
            voList = roomList.stream()
                    .map(this::toVO)
                    .collect(Collectors.toList());
        }

        return new PageResult<>(voList, total, page, pageSize);
    }

    @Override
    public RoomVO getRoomById(String id) {
        Room room = roomMapper.selectById(id);
        if (room == null) {
            throw new BusinessException(404, "部屋が見つかりません: " + id);
        }
        return toVO(room);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RoomVO createRoom(RoomCreateDTO createDTO) {
        // 1. 查找所属寮，自动填充 dormName
        Dorm dorm = dormMapper.selectById(createDTO.getDormId());
        if (dorm == null) {
            throw new BusinessException(404, "所属寮が見つかりません: " + createDTO.getDormId());
        }

        // 2. 生成唯一 ID
        String id = ROOM_ID_PREFIX + UUID.randomUUID().toString().substring(0, 8);
        LocalDateTime now = LocalDateTime.now();

        // 3. 构建部屋实体
        Room room = new Room();
        room.setId(id);
        room.setDormId(createDTO.getDormId());
        room.setDormName(dorm.getName());
        room.setName(createDTO.getName());
        room.setArea(createDTO.getArea());
        room.setCapacity(createDTO.getCapacity());
        room.setOccupiedCount(0);   // 初始入住人数为 0
        room.setStatus(Constants.ROOM_STATUS_EMPTY);   // 默认空室
        room.setType(createDTO.getType());
        room.setRemark(createDTO.getRemark());
        room.setCreatedAt(now);
        room.setUpdatedAt(now);

        // 4. 保存部屋
        int rows = roomMapper.insert(room);
        if (rows <= 0) {
            throw new BusinessException(500, "部屋の追加に失敗しました");
        }

        // 5. 更新对应寮的房间数和定员：roomCount +1, capacity 累加
        dorm.setRoomCount(dorm.getRoomCount() + 1);
        dorm.setCapacity(dorm.getCapacity() + room.getCapacity());
        dorm.setUpdatedAt(now);
        dormMapper.update(dorm);

        log.info("部屋追加成功: id={}, name={}, dormId={}", id, room.getName(), room.getDormId());
        return toVO(room);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RoomVO updateRoom(String id, RoomCreateDTO createDTO) {
        // 1. 查询现有部屋
        Room existingRoom = roomMapper.selectById(id);
        if (existingRoom == null) {
            throw new BusinessException(404, "部屋が見つかりません: " + id);
        }

        // 2. 记录旧寮ID（用于判断寮是否变更）
        String oldDormId = existingRoom.getDormId();
        Integer oldCapacity = existingRoom.getCapacity();

        // 3. 更新传入的非空字段
        if (StringUtils.hasText(createDTO.getDormId())) {
            existingRoom.setDormId(createDTO.getDormId());
        }
        if (StringUtils.hasText(createDTO.getName())) {
            existingRoom.setName(createDTO.getName());
        }
        if (createDTO.getArea() != null) {
            existingRoom.setArea(createDTO.getArea());
        }
        if (createDTO.getCapacity() != null) {
            existingRoom.setCapacity(createDTO.getCapacity());
        }
        if (createDTO.getType() != null) {
            existingRoom.setType(createDTO.getType());
        }
        if (createDTO.getRemark() != null) {
            existingRoom.setRemark(createDTO.getRemark());
        }

        // 4. dormId 变更时，同步寮名称
        if (StringUtils.hasText(createDTO.getDormId()) && !createDTO.getDormId().equals(oldDormId)) {
            Dorm newDorm = dormMapper.selectById(createDTO.getDormId());
            if (newDorm == null) {
                throw new BusinessException(404, "所属寮が見つかりません: " + createDTO.getDormId());
            }
            existingRoom.setDormName(newDorm.getName());

            // 旧寮 roomCount -1, capacity 减去旧定员
            Dorm oldDorm = dormMapper.selectById(oldDormId);
            if (oldDorm != null) {
                oldDorm.setRoomCount(Math.max(0, oldDorm.getRoomCount() - 1));
                oldDorm.setCapacity(Math.max(0, oldDorm.getCapacity() - oldCapacity));
                oldDorm.setUpdatedAt(LocalDateTime.now());
                dormMapper.update(oldDorm);
            }

            // 新寮 roomCount +1, capacity 累加新定员
            newDorm.setRoomCount(newDorm.getRoomCount() + 1);
            newDorm.setCapacity(newDorm.getCapacity() + existingRoom.getCapacity());
            newDorm.setUpdatedAt(LocalDateTime.now());
            dormMapper.update(newDorm);

            log.info("部屋の寮変更: roomId={}, {} → {}", id, oldDormId, createDTO.getDormId());
        }

        existingRoom.setUpdatedAt(LocalDateTime.now());
        roomMapper.update(existingRoom);

        // 5. 重新查询确保数据一致性
        Room updatedRoom = roomMapper.selectById(id);
        log.info("部屋更新成功: id={}, name={}", id, updatedRoom.getName());
        return toVO(updatedRoom);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRoom(String id) {
        // 1. 查询部屋信息
        Room room = roomMapper.selectById(id);
        if (room == null) {
            throw new BusinessException(404, "部屋が見つかりません: " + id);
        }

        // 2. 删除前校验：使用中（IN_USE）禁止删除
        if (Constants.ROOM_STATUS_IN_USE.equals(room.getStatus())) {
            throw new BusinessException(400, "使用中の部屋は削除できません。先に退寮処理を行ってください");
        }

        // 3. 执行删除
        roomMapper.deleteById(id);

        // 4. 更新对应寮的房间数和定员：roomCount -1, capacity 减去该部屋定员
        Dorm dorm = dormMapper.selectById(room.getDormId());
        if (dorm != null) {
            dorm.setRoomCount(Math.max(0, dorm.getRoomCount() - 1));
            dorm.setCapacity(Math.max(0, dorm.getCapacity() - room.getCapacity()));
            dorm.setUpdatedAt(LocalDateTime.now());
            dormMapper.update(dorm);
        }

        log.info("部屋削除成功: id={}, name={}, dormId={}", id, room.getName(), room.getDormId());
    }

    // ==================== 私有方法 ====================

    /**
     * Entity → VO 转换
     */
    private RoomVO toVO(Room room) {
        RoomVO vo = new RoomVO();
        vo.setId(room.getId());
        vo.setDormId(room.getDormId());
        vo.setDormName(room.getDormName());
        vo.setName(room.getName());
        vo.setArea(room.getArea());
        vo.setCapacity(room.getCapacity());
        vo.setOccupiedCount(room.getOccupiedCount());
        vo.setStatus(room.getStatus());
        vo.setType(room.getType());
        vo.setRemark(room.getRemark());
        vo.setCreatedAt(room.getCreatedAt());
        vo.setUpdatedAt(room.getUpdatedAt());
        return vo;
    }
}
