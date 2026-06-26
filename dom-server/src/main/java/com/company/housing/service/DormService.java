package com.company.housing.service;

import com.company.housing.entity.common.PageResult;
import com.company.housing.entity.dto.DormCreateDTO;
import com.company.housing.entity.dto.DormQueryDTO;
import com.company.housing.entity.vo.DormVO;

/**
 * 寮管理服务接口
 *
 * @author Housing Team
 * @date 2026-06-06
 */
public interface DormService {

    /**
     * 分页查询寮列表
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    PageResult<DormVO> listDorms(DormQueryDTO queryDTO);

    /**
     * 查询寮详情
     *
     * @param id 寮 ID
     * @return 寮信息
     */
    DormVO getDormById(String id);

    /**
     * 新增寮
     *
     * @param createDTO 寮创建参数
     * @return 新增的寮信息
     */
    DormVO createDorm(DormCreateDTO createDTO);

    /**
     * 修改寮信息
     *
     * @param id        寮 ID
     * @param createDTO 寮修改参数
     * @return 修改后的寮信息
     */
    DormVO updateDorm(String id, DormCreateDTO createDTO);

    /**
     * 删除寮
     * <p>
     * 删除前校验：若 roomCount > 0 或 occupiedCount > 0，则抛出业务异常。
     *
     * @param id 寮 ID
     */
    void deleteDorm(String id);
}
