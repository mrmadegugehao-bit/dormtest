package com.company.housing.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 操作日志实体 — 操作日志表
 *
 * @author Housing Team
 * @date 2026-06-06
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OperationLog {

    /** 日志唯一标识 */
    private String id;

    /** 操作人 */
    private String operator;

    /** 操作动作 */
    private String action;

    /** 操作目标 */
    private String target;

    /** 操作结果 */
    private String result;

    /** 操作时间戳（yyyy-MM-dd HH:mm:ss） */
    private String timestamp;

    /** 操作详情 */
    private String detail;

    /** 创建时间 */
    private LocalDateTime createdAt;
}
