package com.company.housing.service.impl;

import com.company.housing.constant.Constants;
import com.company.housing.entity.CheckinApplication;
import com.company.housing.entity.Dorm;
import com.company.housing.entity.Room;
import com.company.housing.entity.common.PageResult;
import com.company.housing.entity.dto.ApproveDTO;
import com.company.housing.entity.dto.CheckinCreateDTO;
import com.company.housing.entity.dto.CheckinQueryDTO;
import com.company.housing.entity.dto.RejectDTO;
import com.company.housing.entity.vo.CheckinVO;
import com.company.housing.exception.BusinessException;
import com.company.housing.mapper.CheckinApplicationMapper;
import com.company.housing.mapper.DormMapper;
import com.company.housing.mapper.RoomMapper;
import com.company.housing.service.CheckinService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 入寮管理服务实现
 *
 * @author Housing Team
 * @date 2026-06-06
 */
@Service
public class CheckinServiceImpl implements CheckinService {

    private static final Logger log = LoggerFactory.getLogger(CheckinServiceImpl.class);

    /** 入寮申请 ID 前缀 */
    private static final String CHECKIN_ID_PREFIX = "ci";
    /** 日期格式化器 */
    private static final DateTimeFormatter DTF = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final CheckinApplicationMapper checkinMapper;
    private final DormMapper dormMapper;
    private final RoomMapper roomMapper;

    public CheckinServiceImpl(CheckinApplicationMapper checkinMapper,
                              DormMapper dormMapper,
                              RoomMapper roomMapper) {
        this.checkinMapper = checkinMapper;
        this.dormMapper = dormMapper;
        this.roomMapper = roomMapper;
    }

    @Override
    public PageResult<CheckinVO> listCheckins(CheckinQueryDTO queryDTO) {
        // 参数默认值处理
        Integer page = (queryDTO.getPage() != null && queryDTO.getPage() > 0)
                ? queryDTO.getPage() : Constants.DEFAULT_PAGE;
        Integer pageSize = (queryDTO.getPageSize() != null && queryDTO.getPageSize() > 0)
                ? queryDTO.getPageSize() : Constants.DEFAULT_PAGE_SIZE;
        Integer offset = (page - 1) * pageSize;

        // 查询数据
        List<CheckinApplication> list = checkinMapper.selectList(
                queryDTO.getKeyword(), queryDTO.getStatus(),
                queryDTO.getStartDate(), queryDTO.getEndDate(),
                offset, pageSize);

        // 查询总数
        Long total = checkinMapper.count(
                queryDTO.getKeyword(), queryDTO.getStatus(),
                queryDTO.getStartDate(), queryDTO.getEndDate());

        // Entity → VO 转换
        List<CheckinVO> voList = Collections.emptyList();
        if (list != null && !list.isEmpty()) {
            voList = list.stream().map(this::toVO).collect(Collectors.toList());
        }

        return new PageResult<>(voList, total, page, pageSize);
    }

    @Override
    public CheckinVO getCheckinById(String id) {
        CheckinApplication checkin = checkinMapper.selectById(id);
        if (checkin == null) {
            throw new BusinessException(404, "入寮申請が見つかりません: " + id);
        }
        return toVO(checkin);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CheckinVO createCheckin(CheckinCreateDTO createDTO) {
        // 校验寮是否存在
        Dorm dorm = dormMapper.selectById(createDTO.getPreferredDormId());
        if (dorm == null) {
            throw new BusinessException(404, "指定された寮が見つかりません: " + createDTO.getPreferredDormId());
        }

        // 校验性别一致性：申请者 gender 必须与寮 genderType 一致
        if (!Objects.equals(createDTO.getGender(), dorm.getGenderType())) {
            throw new BusinessException(400,
                    "申請者の性別（" + createDTO.getGender() + "）が寮の性別区分（"
                    + dorm.getGenderType() + "）と一致しません");
        }

        // 生成唯一 ID
        String id = CHECKIN_ID_PREFIX + UUID.randomUUID().toString().substring(0, 8);
        LocalDateTime now = LocalDateTime.now();

        CheckinApplication checkin = new CheckinApplication();
        checkin.setId(id);
        checkin.setApplicantName(createDTO.getApplicantName());
        checkin.setApplicantType(createDTO.getApplicantType());
        checkin.setGender(createDTO.getGender());
        checkin.setPreferredDormId(createDTO.getPreferredDormId());
        checkin.setPreferredDormName(dorm.getName());
        checkin.setPreferredDate(createDTO.getPreferredDate());
        checkin.setStatus(Constants.STATUS_PENDING);
        checkin.setRemarks(createDTO.getRemarks());
        checkin.setCreatedAt(now);
        checkin.setUpdatedAt(now);

        int rows = checkinMapper.insert(checkin);
        if (rows <= 0) {
            throw new BusinessException(500, "入寮申請の登録に失敗しました");
        }

        log.info("入寮申請登録成功: id={}, applicantName={}, preferredDorm={}",
                id, createDTO.getApplicantName(), dorm.getName());
        return toVO(checkin);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CheckinVO approveCheckin(String id, ApproveDTO approveDTO) {
        // 查询申请
        CheckinApplication checkin = checkinMapper.selectById(id);
        if (checkin == null) {
            throw new BusinessException(404, "入寮申請が見つかりません: " + id);
        }

        // 状态校验：必须为 PENDING
        if (!Constants.STATUS_PENDING.equals(checkin.getStatus())) {
            throw new BusinessException(400,
                    "承認可能な状態ではありません。現在の状態: " + checkin.getStatus());
        }

        // 校验分配的房间存在
        Room room = roomMapper.selectById(approveDTO.getAssignedRoomId());
        if (room == null) {
            throw new BusinessException(404,
                    "割り当て部屋が見つかりません: " + approveDTO.getAssignedRoomId());
        }

        // 校验房间所属寮与申请寮一致
        if (!Objects.equals(checkin.getPreferredDormId(), room.getDormId())) {
            throw new BusinessException(400,
                    "割り当て部屋が希望寮に属していません");
        }

        // 校验房间是否已满员
        if (room.getOccupiedCount() >= room.getCapacity()) {
            throw new BusinessException(400, "割り当て部屋はすでに満員です");
        }

        // 查询寮
        Dorm dorm = dormMapper.selectById(checkin.getPreferredDormId());

        // 更新申请状态为 APPROVED
        checkinMapper.updateStatus(id, Constants.STATUS_APPROVED,
                approveDTO.getReviewComment(),
                approveDTO.getAssignedRoomId(), room.getName());

        // 更新房间入住人数
        room.setOccupiedCount(room.getOccupiedCount() + 1);
        // 满员时将房态设为 IN_USE
        if (room.getOccupiedCount() >= room.getCapacity()) {
            room.setStatus(Constants.ROOM_STATUS_IN_USE);
        } else {
            room.setStatus(Constants.ROOM_STATUS_IN_USE);
        }
        room.setUpdatedAt(LocalDateTime.now());
        roomMapper.update(room);

        // 更新寮入住人数
        if (dorm != null) {
            dorm.setOccupiedCount(dorm.getOccupiedCount() + 1);
            dorm.setUpdatedAt(LocalDateTime.now());
            dormMapper.update(dorm);
        }

        log.info("入寮申請承認: id={}, roomId={}, roomName={}", id,
                approveDTO.getAssignedRoomId(), room.getName());

        // 重新查询返回最新数据
        return toVO(checkinMapper.selectById(id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CheckinVO rejectCheckin(String id, RejectDTO rejectDTO) {
        // 查询申请
        CheckinApplication checkin = checkinMapper.selectById(id);
        if (checkin == null) {
            throw new BusinessException(404, "入寮申請が見つかりません: " + id);
        }

        // 状态校验：必须为 PENDING
        if (!Constants.STATUS_PENDING.equals(checkin.getStatus())) {
            throw new BusinessException(400,
                    "却下可能な状態ではありません。現在の状態: " + checkin.getStatus());
        }

        // 更新申请状态为 REJECTED
        checkinMapper.updateStatus(id, Constants.STATUS_REJECTED,
                rejectDTO.getReviewComment(), null, null);

        log.info("入寮申請却下: id={}, reason={}", id, rejectDTO.getReviewComment());

        // 重新查询返回最新数据
        return toVO(checkinMapper.selectById(id));
    }

    /**
     * Entity → VO 转换
     */
    private CheckinVO toVO(CheckinApplication entity) {
        CheckinVO vo = new CheckinVO();
        vo.setId(entity.getId());
        vo.setApplicantName(entity.getApplicantName());
        vo.setApplicantType(entity.getApplicantType());
        vo.setGender(entity.getGender());
        vo.setPreferredDormId(entity.getPreferredDormId());
        vo.setPreferredDormName(entity.getPreferredDormName());
        vo.setPreferredDate(entity.getPreferredDate());
        vo.setStatus(entity.getStatus());
        vo.setAssignedRoomId(entity.getAssignedRoomId());
        vo.setAssignedRoomName(entity.getAssignedRoomName());
        vo.setRemarks(entity.getRemarks());
        vo.setReviewComment(entity.getReviewComment());
        vo.setCreatedAt(entity.getCreatedAt() != null ? entity.getCreatedAt().format(DTF) : null);
        vo.setUpdatedAt(entity.getUpdatedAt() != null ? entity.getUpdatedAt().format(DTF) : null);
        return vo;
    }
}
