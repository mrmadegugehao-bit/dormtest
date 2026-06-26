package com.company.housing.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * JWT トークン生成・検証ユーティリティ
 * <p>
 * ログイン認証時のトークン発行、およびリクエストごとのトークン検証を行う。
 * 秘密鍵は application.yml の jwt.secret から注入される。
 *
 * @author Housing Team
 * @date 2026-06-06
 */
@Component
public class JwtUtil {

    /** JWT 署名用秘密鍵（application.yml から注入） */
    @Value("${jwt.secret}")
    private String secret;

    /** トークン有効期限（ミリ秒） */
    @Value("${jwt.expiration}")
    private Long expiration;

    /**
     * 秘密鍵を HMAC-SHA キーに変換
     */
    private SecretKey getSigningKey() {
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * JWT トークンを生成する
     *
     * @param userId   ユーザーID
     * @param username ユーザー名
     * @param role     ロール
     * @return JWT トークン文字列
     */
    public String generateToken(String userId, String username, String role) {
        Map<String, Object> claims = new HashMap<>(4);
        claims.put("userId", userId);
        claims.put("username", username);
        claims.put("role", role);

        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration);

        return Jwts.builder()
                .id(UUID.randomUUID().toString())
                .claims(claims)
                .subject(username)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(getSigningKey())
                .compact();
    }

    /**
     * JWT トークンから Claims を取得する
     *
     * @param token JWT トークン
     * @return Claims オブジェクト
     * @throws JwtException トークンが無効な場合
     */
    public Claims getClaimsFromToken(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * トークンからユーザーID を取得する
     *
     * @param token JWT トークン
     * @return ユーザーID
     */
    public String getUserIdFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        return claims.get("userId", String.class);
    }

    /**
     * トークンからユーザー名を取得する
     *
     * @param token JWT トークン
     * @return ユーザー名
     */
    public String getUsernameFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        return claims.getSubject();
    }

    /**
     * トークンからロールを取得する
     *
     * @param token JWT トークン
     * @return ロール
     */
    public String getRoleFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        return claims.get("role", String.class);
    }

    /**
     * トークンの有効性を検証する
     *
     * @param token JWT トークン
     * @return 有効な場合は true
     */
    public boolean validateToken(String token) {
        try {
            getClaimsFromToken(token);
            return true;
        } catch (ExpiredJwtException e) {
            // トークン期限切れ
            return false;
        } catch (JwtException e) {
            // トークン不正
            return false;
        }
    }

    /**
     * トークンが期限切れかどうかを判定する
     *
     * @param token JWT トークン
     * @return 期限切れの場合は true
     */
    public boolean isTokenExpired(String token) {
        try {
            Claims claims = getClaimsFromToken(token);
            return claims.getExpiration().before(new Date());
        } catch (ExpiredJwtException e) {
            return true;
        }
    }
}
