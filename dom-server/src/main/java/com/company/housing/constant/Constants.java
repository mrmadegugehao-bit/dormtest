package com.company.housing.constant;

/**
 * システム定数クラス
 * <p>
 * ステータス、性別、支払い状態など、システム全体で使用する定数を定義する。
 * ハードコード禁止のため、すべての固定値はこのクラスから参照すること。
 *
 * @author Housing Team
 * @date 2026-06-06
 */
public final class Constants {

    private Constants() {
        // ユーティリティクラスのためインスタンス化禁止
    }

    // ==================== 申請ステータス ====================

    /** 申請中 / 承認待ち */
    public static final String STATUS_PENDING = "PENDING";

    /** 承認済み */
    public static final String STATUS_APPROVED = "APPROVED";

    /** 却下 */
    public static final String STATUS_REJECTED = "REJECTED";

    /** 完了（退寮完了など） */
    public static final String STATUS_COMPLETED = "COMPLETED";

    // ==================== 性別区分 ====================

    /** 男性 */
    public static final String GENDER_MALE = "MALE";

    /** 女性 */
    public static final String GENDER_FEMALE = "FEMALE";

    // ==================== 支払い状態 ====================

    /** 未払い */
    public static final String PAYMENT_UNPAID = "UNPAID";

    /** 支払済み */
    public static final String PAYMENT_PAID = "PAID";

    /** 支払い保留 */
    public static final String PAYMENT_PENDING = "PENDING";

    // ==================== 部屋ステータス ====================

    /** 空室 */
    public static final String ROOM_STATUS_EMPTY = "EMPTY";

    /** 使用中 */
    public static final String ROOM_STATUS_IN_USE = "IN_USE";

    /** メンテナンス中 */
    public static final String ROOM_STATUS_MAINTENANCE = "MAINTENANCE";

    /** 予約済み */
    public static final String ROOM_STATUS_RESERVED = "RESERVED";

    // ==================== 鍵ステータス ====================

    /** 在庫あり */
    public static final String KEY_STATUS_IN_STOCK = "IN_STOCK";

    /** 貸出中 */
    public static final String KEY_STATUS_LENT_OUT = "LENT_OUT";

    /** 紛失 */
    public static final String KEY_STATUS_LOST = "LOST";

    // ==================== 社員種別 ====================

    /** 日本社員 */
    public static final String APPLICANT_TYPE_JAPANESE = "JAPANESE";

    /** 中国出張社員 */
    public static final String APPLICANT_TYPE_CHINESE = "CHINESE";

    /** 技能実習生 */
    public static final String APPLICANT_TYPE_TRAINEE = "TRAINEE";

    // ==================== 役割（ロール） ====================

    /** システム管理者 */
    public static final String ROLE_ADMIN = "ADMIN";

    /** 寮管理者 */
    public static final String ROLE_MANAGER = "MANAGER";

    /** 財務担当 */
    public static final String ROLE_FINANCE = "FINANCE";

    /** 一般社員 */
    public static final String ROLE_USER = "USER";

    // ==================== デフォルト値 ====================

    /** デフォルトページ番号 */
    public static final Integer DEFAULT_PAGE = 1;

    /** デフォルトページサイズ */
    public static final Integer DEFAULT_PAGE_SIZE = 10;

    // ==================== Redis キャッシュキープレフィックス ====================

    /** プロジェクトプレフィックス */
    public static final String REDIS_PREFIX = "dorm:";

    /** ダッシュボードキャッシュキー */
    public static final String REDIS_DASHBOARD = REDIS_PREFIX + "dashboard:summary";
}
