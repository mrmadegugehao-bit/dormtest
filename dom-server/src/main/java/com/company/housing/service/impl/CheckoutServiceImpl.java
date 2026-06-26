package com.company.housing.service.impl;

import com.company.housing.constant.Constants;
import com.company.housing.entity.CheckoutApplication;
import com.company.housing.entity.Dorm;
import com.company.housing.entity.Room;
import com.company.housing.entity.common.PageResult;
import com.company.housing.entity.dto.ApproveCheckoutDTO;
import com.company.housing.entity.dto.CheckoutCreateDTO;
import com.company.housing.entity.dto.CheckoutQueryDTO;
import com.company.housing.entity.vo.CheckoutVO;
import com.company.housing.exception.BusinessException;
import com.company.housing.mapper.CheckoutApplicationMapper;
import com.company.housing.mapper.DormMapper;
import com.company.housing.mapper.RoomMapper;
import com.company.housing.service.CheckoutService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 退寮管理服务实现
 *
 * @author Housing Team
 * @date 2026-06-06
 */
@Service
public class CheckoutServiceImpl implements CheckoutService {

    private static final Logger log = LoggerFactory.getLogger(CheckoutServiceImpl.class);

    /** 退寮申请 ID 前缀 */
    private static final String CHECKOUT_ID_PREFIX = "co";
    /** 日期格式化器 */
    private static final DateTimeFormatter DTF = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final CheckoutApplicationMapper checkoutMapper;
    private final RoomMapper roomMapper;
    private final DormMapper dormMapper;

    public CheckoutServiceImpl(CheckoutApplicationMapper checkoutMapper,
                               RoomMapper roomMapper,
                               DormMapper dormMapper) {
        this.checkoutMapper = checkoutMapper;
        this.roomMapper = roomMapper;
        this.dormMapper = dormMapper;
    }

    @Override
    public PageResult<CheckoutVO> listCheckouts(CheckoutQueryDTO queryDTO) {
        // 参数默认值处理
        Integer page = (queryDTO.getPage() != null && queryDTO.getPage() > 0)
                ? queryDTO.getPage() : Constants.DEFAULT_PAGE;
        Integer pageSize = (queryDTO.getPageSize() != null && queryDTO.getPageSize() > 0)
                ? queryDTO.getPageSize() : Constants.DEFAULT_PAGE_SIZE;
        Integer offset = (page - 1) * pageSize;

        // 查询数据
        List<CheckoutApplication> list = checkoutMapper.selectList(
                queryDTO.getKeyword(), queryDTO.getStatus(),
                queryDTO.getStartDate(), queryDTO.getEndDate(),
                offset, pageSize);

        // 查询总数
        Long total = checkoutMapper.count(
                queryDTO.getKeyword(), queryDTO.getStatus(),
                queryDTO.getStartDate(), queryDTO.getEndDate());

        // Entity → VO 转换
        List<CheckoutVO> voList = Collections.emptyList();
        if (list != null && !list.isEmpty()) {
            voList = list.stream().map(this::toVO).collect(Collectors.toList());
        }

        return new PageResult<>(voList, total, page, pageSize);
    }

    @Override
    public CheckoutVO getCheckoutById(String id) {
        CheckoutApplication checkout = checkoutMapper.selectById(id);
        if (checkout == null) {
            throw new BusinessException(404, "退寮申請が見つかりません: " + id);
        }
        return toVO(checkout);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CheckoutVO createCheckout(CheckoutCreateDTO createDTO) {
        // 校验房间存在
        Room room = roomMapper.selectById(createDTO.getRoomId());
        if (room == null) {
            throw new BusinessException(404, "指定された部屋が見つかりません: " + createDTO.getRoomId());
        }

        // 校验寮存在
        Dorm dorm = dormMapper.selectById(createDTO.getDormId());
        if (dorm == null) {
            throw new BusinessException(404, "指定された寮が見つかりません: " + createDTO.getDormId());
        }

        // 校验房间是否属于该寮
        if (!room.getDormId().equals(createDTO.getDormId())) {
            throw new BusinessException(400, "指定された部屋は指定された寮に属していません");
        }

        // 校验房间是否有人入住
        if (room.getOccupiedCount() <= 0) {
            throw new BusinessException(400, "この部屋には退寮可能な入居者がいません");
        }

        // 生成唯一 ID
        String id = CHECKOUT_ID_PREFIX + UUID.randomUUID().toString().substring(0, 8);
        LocalDateTime now = LocalDateTime.now();

        CheckoutApplication checkout = new CheckoutApplication();
        checkout.setId(id);
        checkout.setResidentName(createDTO.getResidentName());
        checkout.setRoomId(createDTO.getRoomId());
        checkout.setRoomName(room.getName());
        checkout.setDormId(createDTO.getDormId());
        checkout.setDormName(dorm.getName());
        checkout.setPlannedDate(createDTO.getPlannedDate());
        checkout.setReason(createDTO.getReason());
        checkout.setRemarks(createDTO.getRemarks());
        checkout.setStatus(Constants.STATUS_PENDING);
        checkout.setCreatedAt(now);
        checkout.setUpdatedAt(now);

        int rows = checkoutMapper.insert(checkout);
        if (rows <= 0) {
            throw new BusinessException(500, "退寮申請の登録に失敗しました");
        }

        log.info("退寮申請登録成功: id={}, residentName={}, room={}",
                id, createDTO.getResidentName(), room.getName());
        return toVO(checkout);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CheckoutVO approveCheckout(String id, ApproveCheckoutDTO approveDTO) {
        // 查询申请
        CheckoutApplication checkout = checkoutMapper.selectById(id);
        if (checkout == null) {
            throw new BusinessException(404, "退寮申請が見つかりません: " + id);
        }

        // 状态校验：必须为 PENDING
        if (!Constants.STATUS_PENDING.equals(checkout.getStatus())) {
            throw new BusinessException(400,
                    "承認可能な状態ではありません。現在の状態: " + checkout.getStatus());
        }

        // reviewComment 必填校验（DTO 层已有 @NotBlank，此处二次兜底）
        if (!StringUtils.hasText(approveDTO.getReviewComment())) {
            throw new BusinessException(400, "審査コメントは必須です");
        }

        // 更新申请状态为 APPROVED
        checkoutMapper.updateStatus(id, Constants.STATUS_APPROVED,
                approveDTO.getReviewComment());

        log.info("退寮申請承認: id={}, residentName={}", id, checkout.getResidentName());

        // 重新查询返回最新数据
        return toVO(checkoutMapper.selectById(id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CheckoutVO completeCheckout(String id) {
        // 查询申请
        CheckoutApplication checkout = checkoutMapper.selectById(id);
        if (checkout == null) {
            throw new BusinessException(404, "退寮申請が見つかりません: " + id);
        }

        // 状态校验：必须为 APPROVED
        if (!Constants.STATUS_APPROVED.equals(checkout.getStatus())) {
            throw new BusinessException(400,
                    "退寮完了可能な状態ではありません。現在の状態: " + checkout.getStatus());
        }

        // 更新房间入住人数 -1
        Room room = roomMapper.selectById(checkout.getRoomId());
        if (room != null) {
            int newOccupied = Math.max(room.getOccupiedCount() - 1, 0);
            room.setOccupiedCount(newOccupied);
            // 入住人数归零时将房态设为 EMPTY
            if (newOccupied <= 0) {
                room.setStatus(Constants.ROOM_STATUS_EMPTY);
            }
            room.setUpdatedAt(LocalDateTime.now());
            roomMapper.update(room);
        }

        // 更新寮入住人数 -1
        Dorm dorm = dormMapper.selectById(checkout.getDormId());
        if (dorm != null) {
            int newOccupied = Math.max(dorm.getOccupiedCount() - 1, 0);
            dorm.setOccupiedCount(newOccupied);
            dorm.setUpdatedAt(LocalDateTime.now());
            dormMapper.update(dorm);
        }

        // 更新申请状态为 COMPLETED
        checkoutMapper.updateStatus(id, Constants.STATUS_COMPLETED, null);

        log.info("退寮完了: id={}, residentName={}, room={}",
                id, checkout.getResidentName(), checkout.getRoomName());

        // 重新查询返回最新数据
        return toVO(checkoutMapper.selectById(id));
    }

    /**
     * Entity → VO 转换
     */
    private CheckoutVO toVO(CheckoutApplication entity) {
        CheckoutVO vo = new CheckoutVO();
        vo.setId(entity.getId());
        vo.setResidentName(entity.getResidentName());
        vo.setRoomId(entity.getRoomId());
        vo.setRoomName(entity.getRoomName());
        vo.setDormId(entity.getDormId());
        vo.setDormName(entity.getDormName());
        vo.setPlannedDate(entity.getPlannedDate());
        vo.setReason(entity.getReason());
        vo.setRemarks(entity.getRemarks());
        vo.setStatus(entity.getStatus());
        vo.setReviewComment(entity.getReviewComment());
        vo.setCreatedAt(entity.getCreatedAt() != null ? entity.getCreatedAt().format(DTF) : null);
        vo.setUpdatedAt(entity.getUpdatedAt() != null ? entity.getUpdatedAt().format(DTF) : null);
        return vo;
    }
}
