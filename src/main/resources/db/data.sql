-- 随应用启动执行（spring.sql.init.mode: always），仅用户与分类使用 INSERT IGNORE，可重复执行且不覆盖业务数据。
-- 商品不再在此插入：避免每次重启把已在后台删除的固定 ID 演示商品重新 INSERT IGNORE 进库。
-- 空库时的演示商品、评论、公告由 DemoDataInitializer 在「无商品数据」时一次性写入。
-- 默认密码均为 123456（BCrypt）

INSERT IGNORE INTO `user` (`id`, `username`, `password`, `nickname`, `role`, `status`, `phone`, `email`)
VALUES
 (1, 'admin', '$2b$10$Z5s4dPScVtgnBKNoiPgpmeAKOac3hLHkOd0x02GPxmLmn5DhnOalu', '管理员', 1, 1, '13800000000', 'admin@farm.local'),
 (2, 'testuser', '$2b$10$Z5s4dPScVtgnBKNoiPgpmeAKOac3hLHkOd0x02GPxmLmn5DhnOalu', '测试用户', 0, 1, '13900000002', 'user@farm.local');

INSERT IGNORE INTO `category` (`id`, `name`, `icon`, `sort`, `status`, `create_time`)
VALUES
 (1, '新鲜果蔬', '🥬', 1, 1, NOW()),
 (2, '粮油副食', '🌾', 2, 1, NOW()),
 (3, '肉禽蛋品', '🥚', 3, 1, NOW()),
 (4, '特产干货', '🍄', 4, 1, NOW()),
 (5, '茶饮冲调', '🍵', 5, 1, NOW());
