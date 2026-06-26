package com.company.housing.entity.common;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * 統一レスポンスラッパー
 * <p>
 * 全 API の返却形式を統一する：
 * <pre>{@code
 * {
 *   "code": 200,
 *   "message": "success",
 *   "data": { ... }
 * }
 * }</pre>
 *
 * @param <T> データの型
 * @author Housing Team
 * @date 2026-06-06
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Result<T> {

    /** ステータスコード */
    private Integer code;

    /** レスポンスメッセージ */
    private String message;

    /** レスポンスデータ */
    private T data;

    // ==================== コンストラクタ ====================

    private Result() {
    }

    private Result(Integer code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    // ==================== 静的ファクトリメソッド ====================

    /**
     * 成功レスポンス（データあり）
     *
     * @param data レスポンスデータ
     * @param <T>  データ型
     * @return Result インスタンス
     */
    public static <T> Result<T> success(T data) {
        return new Result<>(200, "success", data);
    }

    /**
     * 成功レスポンス（カスタムメッセージ）
     *
     * @param message メッセージ
     * @param data    レスポンスデータ
     * @param <T>     データ型
     * @return Result インスタンス
     */
    public static <T> Result<T> success(String message, T data) {
        return new Result<>(200, message, data);
    }

    /**
     * 成功レスポンス（データなし）
     *
     * @param <T> データ型
     * @return Result インスタンス
     */
    public static <T> Result<T> success() {
        return new Result<>(200, "success", null);
    }

    /**
     * エラーレスポンス
     *
     * @param message エラーメッセージ
     * @param <T>     データ型
     * @return Result インスタンス
     */
    public static <T> Result<T> error(String message) {
        return new Result<>(500, message, null);
    }

    /**
     * エラーレスポンス（カスタムコード）
     *
     * @param code    エラーコード
     * @param message エラーメッセージ
     * @param <T>     データ型
     * @return Result インスタンス
     */
    public static <T> Result<T> error(Integer code, String message) {
        return new Result<>(code, message, null);
    }

    // ==================== Getter / Setter ====================

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }
}
