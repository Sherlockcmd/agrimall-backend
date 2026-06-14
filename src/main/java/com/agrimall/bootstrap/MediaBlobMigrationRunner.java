package com.agrimall.bootstrap;

import com.agrimall.service.MediaAssetService;
import com.agrimall.util.MediaUrlUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * 创建 media_asset 表、扩展 user/product_image 列，并将历史 {@code /uploads/...} 主图迁移为媒体库 URL。
 */
@Slf4j
@Component
@Order(2)
@RequiredArgsConstructor
public class MediaBlobMigrationRunner implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;
    private final MediaAssetService mediaAssetService;

    @Override
    public void run(String... args) {
        createMediaAssetTable();
        addUserAvatarAssetColumn();
        alterProductImageForBlob();
        seedPlaceholderAndRewriteLegacyUrls();
    }

    private void createMediaAssetTable() {
        try {
            jdbcTemplate.execute(
                    "CREATE TABLE IF NOT EXISTS media_asset ("
                            + "id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,"
                            + "image_data LONGBLOB NOT NULL,"
                            + "image_mime VARCHAR(64) NOT NULL,"
                            + "create_time DATETIME DEFAULT CURRENT_TIMESTAMP"
                            + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci");
        } catch (Exception e) {
            log.warn("创建 media_asset 表: {}", e.getMessage());
        }
    }

    private void addUserAvatarAssetColumn() {
        execAlterIgnoreDup(
                "ALTER TABLE `user` ADD COLUMN avatar_asset_id BIGINT NULL COMMENT '头像媒体id'");
    }

    private void alterProductImageForBlob() {
        execAlterIgnoreDup("ALTER TABLE product_image ADD COLUMN asset_id BIGINT NULL");
        try {
            jdbcTemplate.execute("ALTER TABLE product_image MODIFY COLUMN image_path VARCHAR(512) NULL");
        } catch (Exception e) {
            String m = e.getMessage() != null ? e.getMessage() : "";
            if (!m.contains("Duplicate") && !m.contains("duplicate")) {
                log.debug("product_image.image_path 可空性: {}", m);
            }
        }
    }

    private void execAlterIgnoreDup(String sql) {
        try {
            jdbcTemplate.execute(sql);
        } catch (Exception e) {
            String m = e.getMessage() != null ? e.getMessage() : "";
            if (m.contains("Duplicate column") || m.contains("duplicate column")) {
                log.debug("列已存在，跳过: {}", sql);
            } else {
                log.warn("执行 ALTER 时: {} — {}", sql, m);
            }
        }
    }

    private void seedPlaceholderAndRewriteLegacyUrls() {
        try {
            long assetId = mediaAssetService.ensureDemoPlaceholderAsset();
            if (assetId <= 0) {
                return;
            }
            String url = MediaUrlUtils.publicAssetUrl(assetId);
            int pu = jdbcTemplate.update(
                    "UPDATE product SET main_image = ? WHERE main_image LIKE '/uploads/%' OR main_image LIKE '%/uploads/%'",
                    url);
            int pic = jdbcTemplate.update(
                    "UPDATE product_image SET asset_id = ?, image_path = NULL WHERE image_path LIKE '/uploads/%' "
                            + "OR image_path LIKE '%/uploads/%'",
                    assetId);
            int oi = jdbcTemplate.update(
                    "UPDATE order_item SET product_image = ? WHERE product_image LIKE '/uploads/%' "
                            + "OR product_image LIKE '%/uploads/%'",
                    url);
            int us = jdbcTemplate.update(
                    "UPDATE `user` SET avatar = ?, avatar_asset_id = ? WHERE avatar LIKE '/uploads/%' "
                            + "OR avatar LIKE '%/uploads/%'",
                    url,
                    assetId);
            if (pu + pic + oi + us > 0) {
                log.info("已将 /uploads 图片引用迁移为媒体库 URL（占位 assetId={}）：product {} 行, product_image {} 行, order_item {} 行, user {} 行",
                            assetId, pu, pic, oi, us);
            }
        } catch (Exception e) {
            log.warn("媒体库占位 /uploads 迁移未完全执行（空库或仅首次启动可忽略）: {}", e.getMessage());
        }
    }
}
