package com.company.housing.util;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Redis 操作ユーティリティ
 * <p>
 * RedisTemplate をラップし、キャッシュ操作を簡略化する。
 * キー命名規則: dorm:{module}:{business}（例: dorm:room:list）
 * <p>
 * ❌ 禁止: Service 層で直接 RedisTemplate を使用すること
 * ✅ 必須: 必ず本ユーティリティ経由で Redis 操作を行うこと
 *
 * @author Housing Team
 * @date 2026-06-06
 */
@Component
public class RedisUtil {

    private final RedisTemplate<String, Object> redisTemplate;

    public RedisUtil(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    // ==================== 基本操作 ====================

    /**
     * キャッシュを保存する（デフォルト有効期限付き）
     *
     * @param key   キー
     * @param value 値
     */
    public void set(String key, Object value) {
        redisTemplate.opsForValue().set(key, value, 30, TimeUnit.MINUTES);
    }

    /**
     * キャッシュを保存する（有効期限指定）
     *
     * @param key     キー
     * @param value   値
     * @param timeout 有効期限
     * @param unit    時間単位
     */
    public void set(String key, Object value, long timeout, TimeUnit unit) {
        redisTemplate.opsForValue().set(key, value, timeout, unit);
    }

    /**
     * キャッシュを取得する
     *
     * @param key キー
     * @return キャッシュ値（存在しない場合は null）
     */
    public Object get(String key) {
        return redisTemplate.opsForValue().get(key);
    }

    /**
     * キャッシュを削除する
     *
     * @param key キー
     * @return 削除成功なら true
     */
    public Boolean delete(String key) {
        return redisTemplate.delete(key);
    }

    /**
     * キーの存在を確認する
     *
     * @param key キー
     * @return 存在する場合は true
     */
    public Boolean hasKey(String key) {
        return redisTemplate.hasKey(key);
    }

    /**
     * キーの有効期限を設定する
     *
     * @param key     キー
     * @param timeout 有効期限
     * @param unit    時間単位
     * @return 設定成功なら true
     */
    public Boolean expire(String key, long timeout, TimeUnit unit) {
        return redisTemplate.expire(key, timeout, unit);
    }

    // ==================== パターン削除 ====================

    /**
     * パターンに一致するキーをすべて削除する
     * <p>
     * 例: deleteByPattern("dorm:dashboard:*") でダッシュボードキャッシュを一括クリア
     *
     * @param pattern キーパターン（ワイルドカード * 使用可）
     */
    public void deleteByPattern(String pattern) {
        Set<String> keys = redisTemplate.keys(pattern);
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
    }

    // ==================== Hash 操作 ====================

    /**
     * Hash のフィールドに値を設定する
     */
    public void hSet(String key, String field, Object value) {
        redisTemplate.opsForHash().put(key, field, value);
    }

    /**
     * Hash のフィールドの値を取得する
     */
    public Object hGet(String key, String field) {
        return redisTemplate.opsForHash().get(key, field);
    }

    /**
     * Hash の全エントリを取得する
     */
    public Map<Object, Object> hGetAll(String key) {
        return redisTemplate.opsForHash().entries(key);
    }

    // ==================== List 操作 ====================

    /**
     * List に要素を追加する（右側）
     */
    public Long lPush(String key, Object value) {
        return redisTemplate.opsForList().rightPush(key, value);
    }

    /**
     * List の全要素を取得する
     */
    public List<Object> lGetAll(String key) {
        return redisTemplate.opsForList().range(key, 0, -1);
    }
}
