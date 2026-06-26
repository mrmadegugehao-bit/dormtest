package com.company.housing.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC 設定
 * <p>
 * 静的リソースマッピング、インターセプター設定などを管理する
 *
 * @author Housing Team
 * @date 2026-06-06
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    /**
     * 静的リソースマッピング設定
     * <p>
     * エクスポートファイルなどの静的リソースをマッピング
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // エクスポートファイルの静的リソースマッピング
        registry.addResourceHandler("/static/**")
                .addResourceLocations("classpath:/static/");

        // ファイルアップロードディレクトリマッピング（必要に応じて有効化）
        // registry.addResourceHandler("/uploads/**")
        //         .addResourceLocations("file:./uploads/");
    }
}
