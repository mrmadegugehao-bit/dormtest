package com.company.housing.service.impl;

import com.company.housing.constant.Constants;
import com.company.housing.entity.Dorm;
import com.company.housing.entity.FeeRecord;
import com.company.housing.entity.Room;
import com.company.housing.entity.common.PageResult;
import com.company.housing.entity.dto.CalculateDTO;
import com.company.housing.entity.dto.FeeQueryDTO;
import com.company.housing.entity.vo.FeeSummaryVO;
import com.company.housing.entity.vo.FeeVO;
import com.company.housing.exception.BusinessException;
import com.company.housing.mapper.CheckinApplicationMapper;
import com.company.housing.mapper.CheckoutApplicationMapper;
import com.company.housing.mapper.DormMapper;
import com.company.housing.mapper.FeeRecordMapper;
import com.company.housing.mapper.RoomMapper;
import com.company.housing.service.FeeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 寮费管理服务实现
 *
 * @author Housing Team
 * @date 2026-06-06
 */
@Service
public class FeeServiceImpl implements FeeService {

    private static final Logger log = LoggerFactory.getLogger(FeeServiceImpl.class);

    /** 寮费记录 ID 前缀 */
    private static final String FEE_ID_PREFIX = "fe";
    /** 默认寮费金额（日元） */
    private static final Integer DEFAULT_FEE_AMOUNT = 30000;
    /** 日期格式化器 */
    private static final DateTimeFormatter DTF = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final FeeRecordMapper feeRecordMapper;
    private final RoomMapper roomMapper;
    private final DormMapper dormMapper;
    private final CheckinApplicationMapper checkinMapper;
    private final CheckoutApplicationMapper checkoutMapper;

    public FeeServiceImpl(FeeRecordMapper feeRecordMapper,
                          RoomMapper roomMapper,
                          DormMapper dormMapper,
                          CheckinApplicationMapper checkinMapper,
                          CheckoutApplicationMapper checkoutMapper) {
        this.feeRecordMapper = feeRecordMapper;
        this.roomMapper = roomMapper;
        this.dormMapper = dormMapper;
        this.checkinMapper = checkinMapper;
        this.checkoutMapper = checkoutMapper;
    }

    @Override
    public PageResult<FeeVO> listFees(FeeQueryDTO queryDTO) {
        // 参数默认值处理
        Integer page = (queryDTO.getPage() != null && queryDTO.getPage() > 0)
                ? queryDTO.getPage() : Constants.DEFAULT_PAGE;
        Integer pageSize = (queryDTO.getPageSize() != null && queryDTO.getPageSize() > 0)
                ? queryDTO.getPageSize() : Constants.DEFAULT_PAGE_SIZE;
        Integer offset = (page - 1) * pageSize;

        // 查询数据
        List<FeeRecord> list = feeRecordMapper.selectList(
                queryDTO.getKeyword(), queryDTO.getFeeMonth(),
                queryDTO.getDormId(), queryDTO.getPaymentStatus(),
                offset, pageSize);

        // 查询总数
        Long total = feeRecordMapper.count(
                queryDTO.getKeyword(), queryDTO.getFeeMonth(),
                queryDTO.getDormId(), queryDTO.getPaymentStatus());

        // Entity → VO 转换
        List<FeeVO> voList = Collections.emptyList();
        if (list != null && !list.isEmpty()) {
            voList = list.stream().map(this::toVO).collect(Collectors.toList());
        }

        return new PageResult<>(voList, total, page, pageSize);
    }

    @Override
    public FeeSummaryVO getFeeSummary() {
        FeeSummaryVO summary = new FeeSummaryVO();

        // 1. 统计当前在住总人数：汇总所有寮的 occupiedCount
        List<Dorm> allDorms = dormMapper.selectAll();
        int totalResidents = 0;
        int emptyRooms = 0;

        // 2. 统计各寮入住率
        List<FeeSummaryVO.DormOccupancyRate> rates = new ArrayList<>(16);
        if (allDorms != null) {
            for (Dorm dorm : allDorms) {
                totalResidents += dorm.getOccupiedCount();

                FeeSummaryVO.DormOccupancyRate rate = new FeeSummaryVO.DormOccupancyRate();
                rate.setDormName(dorm.getName());
                rate.setCapacity(dorm.getCapacity());
                rate.setOccupiedCount(dorm.getOccupiedCount());
                // 计算入住率百分比
                double occupancyRate = dorm.getCapacity() > 0
                        ? (double) dorm.getOccupiedCount() / dorm.getCapacity() * 100.0
                        : 0.0;
                rate.setOccupancyRate(Math.round(occupancyRate * 10.0) / 10.0); // 保留1位小数
                rates.add(rate);
            }
        }

        // 3. 统计空房间数
        Long emptyRoomCount = roomMapper.countByStatus(Constants.ROOM_STATUS_EMPTY);
        emptyRooms = emptyRoomCount != null ? emptyRoomCount.intValue() : 0;

        // 4. 当月寮费合计
        String currentMonth = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
        Long monthTotal = feeRecordMapper.sumAmountByMonth(currentMonth);
        int monthlyFeeTotal = monthTotal != null ? monthTotal.intValue() : 0;

        // 5. 月度寮费趋势（最近12个月）
        List<Map<String, Object>> trendData = feeRecordMapper.selectMonthlyTrend();
        List<FeeSummaryVO.MonthlyFeeTrend> trends = new ArrayList<>(16);
        if (!CollectionUtils.isEmpty(trendData)) {
            for (Map<String, Object> data : trendData) {
                FeeSummaryVO.MonthlyFeeTrend trend = new FeeSummaryVO.MonthlyFeeTrend();
                trend.setMonth((String) data.get("month"));
                Object totalAmount = data.get("totalAmount");
                trend.setTotalAmount(totalAmount != null ? ((Number) totalAmount).intValue() : 0);
                trends.add(trend);
            }
        }

        // 6. 待审批入寮申请数
        Long pendingCheckins = checkinMapper.countByStatus(Constants.STATUS_PENDING);
        // 7. 待审批退寮申请数
        Long pendingCheckouts = checkoutMapper.countByStatus(Constants.STATUS_PENDING);

        summary.setTotalResidents(totalResidents);
        summary.setEmptyRooms(emptyRooms);
        summary.setMonthlyFeeTotal(monthlyFeeTotal);
        summary.setDormOccupancyRates(rates);
        summary.setMonthlyFeeTrend(trends);
        summary.setPendingCheckins(pendingCheckins != null ? pendingCheckins.intValue() : 0);
        summary.setPendingCheckouts(pendingCheckouts != null ? pendingCheckouts.intValue() : 0);

        return summary;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer calculateFees(CalculateDTO calculateDTO) {
        String yearMonth = calculateDTO.getYearMonth();

        // 查询需要计算费用的寮
        List<Dorm> dorms = new ArrayList<>(16);
        if (calculateDTO.getDormId() != null && !calculateDTO.getDormId().isEmpty()) {
            Dorm dorm = dormMapper.selectById(calculateDTO.getDormId());
            if (dorm == null) {
                throw new BusinessException(404,
                        "指定された寮が見つかりません: " + calculateDTO.getDormId());
            }
            dorms.add(dorm);
        } else {
            List<Dorm> allDorms = dormMapper.selectAll();
            if (allDorms != null) {
                dorms.addAll(allDorms);
            }
        }

        if (dorms.isEmpty()) {
            return 0;
        }

        // 生成费用记录
        String generatedAt = LocalDateTime.now().format(DTF);
        LocalDateTime now = LocalDateTime.now();
        List<FeeRecord> records = new ArrayList<>(32);

        for (Dorm dorm : dorms) {
            // 查询该寮下所有有入住者的房间
            List<Room> rooms = roomMapper.selectListByDormId(dorm.getId());
            if (rooms == null) {
                continue;
            }

            for (Room room : rooms) {
                // 跳过空房间
                if (room.getOccupiedCount() <= 0) {
                    continue;
                }

                // 为每个入住人生成费用记录（简化处理：一间房一条记录）
                FeeRecord record = new FeeRecord();
                record.setId(FEE_ID_PREFIX + UUID.randomUUID().toString().substring(0, 8));
                record.setResidentName(room.getName() + " 入居者"); // 实际业务需关联入寮申请表获取具体姓名
                record.setDormName(dorm.getName());
                record.setRoomName(room.getName());
                record.setFeeMonth(yearMonth);
                record.setAmount(DEFAULT_FEE_AMOUNT * room.getOccupiedCount());
                record.setPaymentStatus(Constants.PAYMENT_UNPAID);
                record.setBillingRule("月額固定 " + DEFAULT_FEE_AMOUNT + "円 × " + room.getOccupiedCount() + "名");
                record.setGeneratedAt(generatedAt);
                record.setUpdatedAt(now);

                records.add(record);
            }
        }

        if (records.isEmpty()) {
            log.info("費用計算対象なし: yearMonth={}", yearMonth);
            return 0;
        }

        // 批量插入
        int rows = feeRecordMapper.batchInsert(records);
        log.info("費用計算完了: yearMonth={}, 生成件数={}", yearMonth, rows);

        return rows;
    }

    @Override
    public String exportFees(FeeQueryDTO queryDTO) {
        // 查询全部符合条件的记录
        List<FeeRecord> list = feeRecordMapper.selectAll(
                queryDTO.getKeyword(), queryDTO.getFeeMonth(),
                queryDTO.getDormId(), queryDTO.getPaymentStatus());

        // 生成导出文件名（含时间戳）
        String fileName = "寮費明細_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".csv";

        // TODO: 实际导出逻辑 — 可使用 Apache POI / EasyExcel 生成 Excel 文件
        // 当前返回文件名作为导出标识
        int recordCount = (list != null) ? list.size() : 0;
        log.info("寮費エクスポート: fileName={}, recordCount={}", fileName, recordCount);

        return fileName;
    }

    /**
     * Entity → VO 转换
     */
    private FeeVO toVO(FeeRecord entity) {
        FeeVO vo = new FeeVO();
        vo.setId(entity.getId());
        vo.setResidentName(entity.getResidentName());
        vo.setDormName(entity.getDormName());
        vo.setRoomName(entity.getRoomName());
        vo.setFeeMonth(entity.getFeeMonth());
        vo.setAmount(entity.getAmount());
        vo.setPaymentStatus(entity.getPaymentStatus());
        vo.setBillingRule(entity.getBillingRule());
        vo.setGeneratedAt(entity.getGeneratedAt());
        vo.setUpdatedAt(entity.getUpdatedAt() != null ? entity.getUpdatedAt().format(DTF) : null);
        return vo;
    }
}
