package com.company.housing.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

/**
 * クロスドメイン設定
 * <p>
 * Vue フロントエンド (localhost:3000) からのリクエストを許可する
 *
 * @author Housing Team
 * @date 2026-06-06
 */
@Configuration
public class CorsConfig {

    /**
     * CORS フィルター設定
     */
    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration config = new CorsConfiguration();

        // 許可するオリジン（フロントエンドの開発サーバー）
        config.addAllowedOriginPattern("http://localhost:3000");
        config.addAllowedOriginPattern("http://localhost:5173");

        // クッキー・認証情報を許可
        config.setAllowCredentials(true);

        // 許可する HTTP メソッド
        config.addAllowedMethod(CorsConfiguration.ALL);

        // 許可するリクエストヘッダー
        config.addAllowedHeader(CorsConfiguration.ALL);

        // プリフライトリクエストのキャッシュ時間（秒）
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        // 全パスに適用
        source.registerCorsConfiguration("/**", config);

        return new CorsFilter(source);
    }
}
