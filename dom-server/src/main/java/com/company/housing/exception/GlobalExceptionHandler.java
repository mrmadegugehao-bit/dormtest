package com.company.housing.exception;

import com.company.housing.entity.common.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.StringJoiner;

/**
 * グローバル例外ハンドラー
 * <p>
 * 全 Controller から送出される例外を一元捕捉し、
 * 統一フォーマット {@link Result} でクライアントに返却する。
 *
 * @author Housing Team
 * @date 2026-06-06
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // ==================== 業務例外 ====================

    /**
     * 業務例外処理
     * <p>
     * サービス層から送出された {@link BusinessException} を捕捉
     */
    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(HttpStatus.OK)
    public Result<Void> handleBusinessException(BusinessException e) {
        log.warn("業務例外発生: code={}, message={}", e.getCode(), e.getMessage());
        return Result.error(e.getCode(), e.getMessage());
    }

    // ==================== パラメータバリデーション ====================

    /**
     * @Valid バリデーションエラー処理
     * <p>
     * DTO のバリデーションアノテーションによる検証失敗を捕捉
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleValidationException(MethodArgumentNotValidException e) {
        StringJoiner errors = new StringJoiner("; ");
        for (FieldError fieldError : e.getBindingResult().getFieldErrors()) {
            errors.add(fieldError.getField() + ": " + fieldError.getDefaultMessage());
        }
        log.warn("パラメータバリデーションエラー: {}", errors);
        return Result.error(400, errors.toString());
    }

    /**
     * バインドエラー処理（フォームパラメータ）
     */
    @ExceptionHandler(BindException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleBindException(BindException e) {
        StringJoiner errors = new StringJoiner("; ");
        for (FieldError fieldError : e.getBindingResult().getFieldErrors()) {
            errors.add(fieldError.getField() + ": " + fieldError.getDefaultMessage());
        }
        log.warn("バインドエラー: {}", errors);
        return Result.error(400, errors.toString());
    }

    /**
     * 必須リクエストパラメータ不足
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleMissingParameter(MissingServletRequestParameterException e) {
        log.warn("必須パラメータ不足: {}", e.getParameterName());
        return Result.error(400, "必須パラメータが不足しています: " + e.getParameterName());
    }

    /**
     * パラメータ型不一致
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleTypeMismatch(MethodArgumentTypeMismatchException e) {
        log.warn("パラメータ型不一致: name={}, value={}", e.getName(), e.getValue());
        return Result.error(400, "パラメータ '" + e.getName() + "' の型が正しくありません");
    }

    /**
     * リクエストボディ解析エラー
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleMessageNotReadable(HttpMessageNotReadableException e) {
        log.warn("リクエストボディ解析エラー: {}", e.getMessage());
        return Result.error(400, "リクエストボディの形式が正しくありません");
    }

    // ==================== データベース例外 ====================

    /**
     * データベース操作例外
     */
    @ExceptionHandler(DataAccessException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<Void> handleDataAccessException(DataAccessException e) {
        log.error("データベースエラー: {}", e.getMessage(), e);
        return Result.error(500, "データベース操作中にエラーが発生しました");
    }

    // ==================== その他例外 ====================

    /**
     * 上記以外の全ての例外を捕捉
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<Void> handleException(Exception e) {
        log.error("予期せぬエラー: {}", e.getMessage(), e);
        return Result.error(500, "サーバー内部エラーが発生しました。管理者に連絡してください。");
    }
}
