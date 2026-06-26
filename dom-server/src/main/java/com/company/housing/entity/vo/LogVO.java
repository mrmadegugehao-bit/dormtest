package com.company.housing.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 操作日志 VO
 *
 * @author Housing Team
 * @date 2026-06-06
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LogVO {

    /** 日志 ID */
    private String id;

    /** 操作人 */
    private String operator;

    /** 操作动作 */
    private String action;

    /** 操作目标 */
    private String target;

    /** 操作结果 */
    private String result;

    /** 操作时间戳 */
    private String timestamp;

    /** 操作详情 */
    private String detail;
}
