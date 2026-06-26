package com.company.housing.exception;

/**
 * 業務例外クラス
 * <p>
 * 業務ロジックで発生する例外を統一管理する。
 * GlobalExceptionHandler にて捕捉され、{@link com.company.housing.entity.common.Result} 形式で返却される。
 *
 * @author Housing Team
 * @date 2026-06-06
 */
public class BusinessException extends RuntimeException {

    /** エラーコード */
    private final Integer code;

    /**
     * コンストラクタ
     *
     * @param message エラーメッセージ
     */
    public BusinessException(String message) {
        super(message);
        this.code = 500;
    }

    /**
     * コンストラクタ（カスタムコード）
     *
     * @param code    エラーコード
     * @param message エラーメッセージ
     */
    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }

    public Integer getCode() {
        return code;
    }
}
