package com.company.housing.entity.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 入寮申请创建 DTO
 *
 * @author Housing Team
 * @date 2026-06-06
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CheckinCreateDTO {

    /** 申请人姓名 */
    @NotBlank(message = "申請者名は必須です")
    private String applicantName;

    /** 申请人类型：JAPANESE / CHINA_ASSIGNMENT */
    @NotBlank(message = "申請者種別は必須です")
    private String applicantType;

    /** 性别：MALE / FEMALE */
    @NotBlank(message = "性別は必須です")
    private String gender;

    /** 首选寮 ID */
    @NotBlank(message = "希望寮は必須です")
    private String preferredDormId;

    /** 希望入住日期（yyyy-MM-dd） */
    @NotBlank(message = "希望入居日は必須です")
    private String preferredDate;

    /** 备注 */
    private String remarks;
}
