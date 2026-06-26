package com.company.housing;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 会社寮管理システム - メイン起動クラス
 *
 * @author Housing Team
 * @date 2026-06-06
 */
@SpringBootApplication
@MapperScan("com.company.housing.mapper")
public class HousingApplication {

    public static void main(String[] args) {
        SpringApplication.run(HousingApplication.class, args);
        System.out.println("========================================");
        System.out.println("  会社寮管理システム 起動完了");
        System.out.println("  http://localhost:8080");
        System.out.println("========================================");
    }
}
