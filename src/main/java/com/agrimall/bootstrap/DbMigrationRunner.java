package com.agrimall.bootstrap;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * 升级旧版 orders（含 product_id 行字段）到「主表 + order_item」，并统一收货人字段命名。
 */
@Slf4j
@Component
@Order(0)
@RequiredArgsConstructor
public class DbMigrationRunner implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) {
        if (!tableExists("orders")) {
            return;
        }
        try {
            renameAddressPhoneColumns();
            addOrderColumnsIfMissing();
            migrateLegacyOrderLines();
        } catch (Exception e) {
            log.error("数据库结构迁移失败，请检查 MySQL 权限与表结构: {}", e.getMessage());
            throw e;
        }
    }

    private boolean tableExists(String name) {
        Integer n = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = ?",
                Integer.class,
                name);
        return n != null && n > 0;
    }

    private boolean columnExists(String table, String column) {
        Integer n = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() "
                        + "AND table_name = ? AND column_name = ?",
                Integer.class,
                table,
                column);
        return n != null && n > 0;
    }

    private void execIgnoreDuplicate(String ddl) {
        try {
            jdbcTemplate.execute(ddl);
        } catch (Exception e) {
            String m = e.getMessage() != null ? e.getMessage() : "";
            if (m.contains("Duplicate") || m.contains("exists")) {
                log.debug("跳过已存在对象: {}", ddl);
            } else {
                throw e;
            }
        }
    }

    private void renameAddressPhoneColumns() {
        if (columnExists("orders", "address") && !columnExists("orders", "receiver_address")) {
            jdbcTemplate.execute("ALTER TABLE orders CHANGE COLUMN address receiver_address VARCHAR(512)");
            log.info("orders.address 已重命名为 receiver_address");
        }
        if (columnExists("orders", "phone") && !columnExists("orders", "receiver_phone")) {
            jdbcTemplate.execute("ALTER TABLE orders CHANGE COLUMN phone receiver_phone VARCHAR(32)");
            log.info("orders.phone 已重命名为 receiver_phone");
        }
    }

    private void addOrderColumnsIfMissing() {
        if (!columnExists("orders", "receiver_address")) {
            execIgnoreDuplicate("ALTER TABLE orders ADD COLUMN receiver_address VARCHAR(512) NULL");
        }
        if (!columnExists("orders", "receiver_phone")) {
            execIgnoreDuplicate("ALTER TABLE orders ADD COLUMN receiver_phone VARCHAR(32) NULL");
        }
        if (!columnExists("orders", "receiver_name")) {
            execIgnoreDuplicate("ALTER TABLE orders ADD COLUMN receiver_name VARCHAR(64) NULL");
        }
        if (!columnExists("orders", "tracking_no")) {
            execIgnoreDuplicate("ALTER TABLE orders ADD COLUMN tracking_no VARCHAR(128) NULL");
        }
        if (!columnExists("orders", "remark")) {
            execIgnoreDuplicate("ALTER TABLE orders ADD COLUMN remark VARCHAR(500) NULL");
        }
        if (!columnExists("orders", "update_time")) {
            execIgnoreDuplicate("ALTER TABLE orders ADD COLUMN update_time DATETIME NULL");
        }
    }

    private void migrateLegacyOrderLines() {
        if (!columnExists("orders", "product_id")) {
            return;
        }
        if (!tableExists("order_item")) {
            log.warn("order_item 表不存在，跳过订单行迁移");
            return;
        }
        int inserted = jdbcTemplate.update(
                "INSERT INTO order_item (order_id, product_id, product_name, product_image, price, quantity) "
                        + "SELECT o.id, o.product_id, IFNULL(p.title, CONCAT('商品#', o.product_id)), p.main_image, "
                        + "IFNULL(IF(o.quantity IS NULL OR o.quantity <= 0, o.total_amount, o.total_amount / o.quantity), "
                        + "o.total_amount), IFNULL(o.quantity, 1) "
                        + "FROM orders o "
                        + "LEFT JOIN product p ON p.id = o.product_id "
                        + "WHERE o.product_id IS NOT NULL "
                        + "AND NOT EXISTS (SELECT 1 FROM order_item oi WHERE oi.order_id = o.id)");
        log.info("已从旧版 orders 回填 order_item 行数: {}", inserted);

        jdbcTemplate.execute("ALTER TABLE orders DROP COLUMN product_id");
        jdbcTemplate.execute("ALTER TABLE orders DROP COLUMN quantity");
        log.info("已移除 orders.product_id / quantity，改为使用 order_item");
    }
}
