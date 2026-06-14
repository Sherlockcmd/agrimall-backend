package com.agrimall.bootstrap;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.DatabasePopulatorUtils;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;

/**
 * 解决「库中已有 product 表但无 title 等字段」导致 CREATE TABLE IF NOT EXISTS 不升级结构的问题。
 */
@Slf4j
@Component
@Order(1)
@RequiredArgsConstructor
public class SchemaCompatibilityRunner implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;
    private final DataSource dataSource;

    @Override
    public void run(String... args) {
        if (!productTableExists()) {
            return;
        }
        if (hasColumn("product", "title")) {
            return;
        }
        log.warn("检测到 product 表与当前实体不一致（缺少 title 列）。将删除 comment、product 并重建（仅影响这两张表的数据）。");
        ResourceDatabasePopulator populator = new ResourceDatabasePopulator();
        populator.addScript(new ClassPathResource("db/recreate-product-comment.sql"));
        populator.setSqlScriptEncoding("UTF-8");
        DatabasePopulatorUtils.execute(populator, dataSource);
    }

    private boolean productTableExists() {
        Integer n = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = 'product'",
                Integer.class);
        return n != null && n > 0;
    }

    private boolean hasColumn(String table, String column) {
        Integer n = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() "
                        + "AND table_name = ? AND column_name = ?",
                Integer.class,
                table,
                column);
        return n != null && n > 0;
    }
}
