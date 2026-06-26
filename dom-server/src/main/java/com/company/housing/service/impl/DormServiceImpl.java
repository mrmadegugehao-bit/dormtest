package com.company.housing.service.impl;

import com.company.housing.constant.Constants;
import com.company.housing.entity.Dorm;
import com.company.housing.entity.common.PageResult;
import com.company.housing.entity.dto.DormCreateDTO;
import com.company.housing.entity.dto.DormQueryDTO;
import com.company.housing.entity.vo.DormVO;
import com.company.housing.exception.BusinessException;
import com.company.housing.mapper.DormMapper;
import com.company.housing.service.DormService;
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
 * 寮管理服务实现
 *
 * @author Housing Team
 * @date 2026-06-06
 */
@Service
public class DormServiceImpl implements DormService {

    private static final Logger log = LoggerFactory.getLogger(DormServiceImpl.class);

    /** 寮 ID 前缀 */
    private static final String DORM_ID_PREFIX = "d";

    private final DormMapper dormMapper;

    public DormServiceImpl(DormMapper dormMapper) {
        this.dormMapper = dormMapper;
    }

    @Override
    public PageResult<DormVO> listDorms(DormQueryDTO queryDTO) {
        // 参数默认值处理
        Integer page = (queryDTO.getPage() != null && queryDTO.getPage() > 0)
                ? queryDTO.getPage() : Constants.DEFAULT_PAGE;
        Integer pageSize = (queryDTO.getPageSize() != null && queryDTO.getPageSize() > 0)
                ? queryDTO.getPageSize() : Constants.DEFAULT_PAGE_SIZE;
        Integer offset = (page - 1) * pageSize;

        // 查询数据
        List<Dorm> dormList = dormMapper.selectList(
                queryDTO.getKeyword(),
                queryDTO.getGenderType(),
                queryDTO.getLocation(),
                offset,
                pageSize
        );

        // 查询总数
        Long total = dormMapper.count(
                queryDTO.getKeyword(),
                queryDTO.getGenderType(),
                queryDTO.getLocation()
        );

        // Entity → VO 转换
        List<DormVO> voList = Collections.emptyList();
        if (dormList != null && !dormList.isEmpty()) {
            voList = dormList.stream()
                    .map(this::toVO)
                    .collect(Collectors.toList());
        }

        return new PageResult<>(voList, total, page, pageSize);
    }

    @Override
    public DormVO getDormById(String id) {
        Dorm dorm = dormMapper.selectById(id);
        if (dorm == null) {
            throw new BusinessException(404, "寮が見つかりません: " + id);
        }
        return toVO(dorm);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DormVO createDorm(DormCreateDTO createDTO) {
        // 生成唯一 ID
        String id = DORM_ID_PREFIX + UUID.randomUUID().toString().substring(0, 8);

        LocalDateTime now = LocalDateTime.now();

        Dorm dorm = new Dorm();
        dorm.setId(id);
        dorm.setName(createDTO.getName());
        dorm.setAddress(createDTO.getAddress());
        dorm.setGenderType(createDTO.getGenderType());
        dorm.setDormType(createDTO.getDormType());
        dorm.setRoomCount(createDTO.getRoomCount());
        dorm.setCapacity(createDTO.getCapacity());
        dorm.setOccupiedCount(0);   // 初始入住人数为 0
        dorm.setRemark(createDTO.getRemark());
        dorm.setCreatedAt(now);
        dorm.setUpdatedAt(now);

        int rows = dormMapper.insert(dorm);
        if (rows <= 0) {
            throw new BusinessException(500, "寮の追加に失敗しました");
        }

        log.info("寮追加成功: id={}, name={}", id, dorm.getName());
        return toVO(dorm);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DormVO updateDorm(String id, DormCreateDTO createDTO) {
        // 先检查寮是否存在
        Dorm existingDorm = dormMapper.selectById(id);
        if (existingDorm == null) {
            throw new BusinessException(404, "寮が見つかりません: " + id);
        }

        // 仅更新传入的非空字段
        if (StringUtils.hasText(createDTO.getName())) {
            existingDorm.setName(createDTO.getName());
        }
        if (StringUtils.hasText(createDTO.getAddress())) {
            existingDorm.setAddress(createDTO.getAddress());
        }
        if (StringUtils.hasText(createDTO.getGenderType())) {
            existingDorm.setGenderType(createDTO.getGenderType());
        }
        if (StringUtils.hasText(createDTO.getDormType())) {
            existingDorm.setDormType(createDTO.getDormType());
        }
        if (createDTO.getRoomCount() != null) {
            // 校验新的房间数不能小于已入住人数
            if (createDTO.getRoomCount() < existingDorm.getOccupiedCount()) {
                throw new BusinessException(400, "部屋数は入居者数より小さくできません");
            }
            existingDorm.setRoomCount(createDTO.getRoomCount());
        }
        if (createDTO.getCapacity() != null) {
            // 校验新的定员不能小于已入住人数
            if (createDTO.getCapacity() < existingDorm.getOccupiedCount()) {
                throw new BusinessException(400, "定員は入居者数より小さくできません");
            }
            existingDorm.setCapacity(createDTO.getCapacity());
        }
        if (createDTO.getRemark() != null) {
            existingDorm.setRemark(createDTO.getRemark());
        }
        existingDorm.setUpdatedAt(LocalDateTime.now());

        dormMapper.update(existingDorm);

        // 重新查询确保数据一致性
        Dorm updatedDorm = dormMapper.selectById(id);
        log.info("寮更新成功: id={}, name={}", id, updatedDorm.getName());
        return toVO(updatedDorm);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDorm(String id) {
        // 查询寮信息
        Dorm dorm = dormMapper.selectById(id);
        if (dorm == null) {
            throw new BusinessException(404, "寮が見つかりません: " + id);
        }

        // 删除前校验：有房间或已入住时禁止删除
        if (dorm.getRoomCount() != null && dorm.getRoomCount() > 0) {
            throw new BusinessException(400, "部屋が存在するため、削除できません。先に全室を削除してください");
        }
        if (dorm.getOccupiedCount() != null && dorm.getOccupiedCount() > 0) {
            throw new BusinessException(400, "入居者がいるため、削除できません");
        }

        dormMapper.deleteById(id);
        log.info("寮削除成功: id={}, name={}", id, dorm.getName());
    }

    // ==================== 私有方法 ====================

    /**
     * Entity → VO 转换
     */
    private DormVO toVO(Dorm dorm) {
        DormVO vo = new DormVO();
        vo.setId(dorm.getId());
        vo.setName(dorm.getName());
        vo.setAddress(dorm.getAddress());
        vo.setGenderType(dorm.getGenderType());
        vo.setDormType(dorm.getDormType());
        vo.setRoomCount(dorm.getRoomCount());
        vo.setCapacity(dorm.getCapacity());
        vo.setOccupiedCount(dorm.getOccupiedCount());
        vo.setRemark(dorm.getRemark());
        vo.setCreatedAt(dorm.getCreatedAt());
        vo.setUpdatedAt(dorm.getUpdatedAt());
        return vo;
    }
}
