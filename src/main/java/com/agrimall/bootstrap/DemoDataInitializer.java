package com.agrimall.bootstrap;

import com.agrimall.entity.Category;
import com.agrimall.entity.Comment;
import com.agrimall.entity.Notice;
import com.agrimall.entity.Product;
import com.agrimall.entity.User;
import com.agrimall.service.CategoryService;
import com.agrimall.service.CommentService;
import com.agrimall.service.NoticeService;
import com.agrimall.service.MediaAssetService;
import com.agrimall.service.ProductImageService;
import com.agrimall.service.ProductService;
import com.agrimall.service.UserService;
import com.agrimall.util.MediaUrlUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 首次空库时插入演示数据；管理员 admin/123456，普通用户 user1/123456。
 */
@Slf4j
@Component
@Order(Integer.MAX_VALUE)
@RequiredArgsConstructor
public class DemoDataInitializer implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;
    private final UserService userService;
    private final CategoryService categoryService;
    private final ProductService productService;
    private final CommentService commentService;
    private final NoticeService noticeService;
    private final ProductImageService productImageService;
    private final MediaAssetService mediaAssetService;

    /** name, icon */
    private static final String[][] CATEGORY_DEFS = {
            {"新鲜水果", "\uD83C\uDF4E"},
            {"蔬菜菌菇", "\uD83E\uDD6C"},
            {"粮油米面", "\uD83C\uDF3E"},
            {"禽畜肉蛋", "\uD83E\uDD5A"},
            {"农副加工", "\uD83C\uDF6F"}
    };

    private static final String[][] PRODUCT_TITLES = {
            {"赣南脐橙", "烟台红富士苹果", "新疆哈密瓜", "海南金煌芒果", "进口蓝莓礼盒"},
            {"有机西红柿", "罗马生菜", "杏鲍菇", "西兰花", "水果黄瓜"},
            {"五常稻花香大米", "冷榨花生油", "石磨小麦粉", "即食燕麦片", "东北紫糯米"},
            {"农家散养土鸡蛋", "黑猪肉馅", "走地老母鸡", "嫩鸭肉"},
            {"纯天然槐花蜜", "红薯宽粉", "自制辣椒酱", "手工头层腐竹", "农家腊肉"}
    };

    private static final String[] ORIGINS_POOL = {
            "江西赣州", "山东烟台", "新疆吐鲁番", "海南三亚", "黑龙江五常",
            "云南昆明", "四川成都", "河南新乡", "福建龙岩", "湖南湘西"
    };

    private static final String[][] COMMENT_SAMPLES = {
            {"很新鲜，包装也好，会回购！", "口感不错，推荐购买。", "物流快，品质满意。"},
            {"性价比高，家人都喜欢。", "第二次买了，依然很好。", "略有小瑕疵，总体还行。"},
            {"超出预期，五星好评！", "农产品味道正宗。", "希望保持品质。"}
    };

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void run(String... args) {
        ensureProductSalesColumn();
        if (productService.count() > 0) {
            log.info("检测到已有商品数据，跳过演示数据插入。");
            return;
        }

        log.info("开始写入演示数据（admin/user1、分类、商品多图、评论、公告）…");
        if (userService.count() == 0) {
            seedUsers();
        }
        User admin = userService.getOne(new LambdaQueryWrapper<User>().eq(User::getUsername, "admin"));
        User normal = userService.getOne(new LambdaQueryWrapper<User>().eq(User::getUsername, "testuser"));
        if (normal == null) {
            normal = userService.getOne(new LambdaQueryWrapper<User>().eq(User::getUsername, "user1"));
        }
        if (admin == null || normal == null) {
            log.warn("演示需要管理员与普通用户（testuser 或 user1），中止。");
            return;
        }
        long adminId = admin.getId();
        long user1Id = normal.getId();

        long demoAssetId = mediaAssetService.ensureDemoPlaceholderAsset();
        String demoImgUrl = MediaUrlUtils.publicAssetUrl(demoAssetId);
        List<Integer> categoryIds = categoryService.count() == 0 ? seedCategories() : listExistingCategoryIds();
        List<Long> productIds = seedProducts(categoryIds, demoImgUrl);
        seedComments(productIds, adminId, user1Id);
        seedNotices();
        log.info("演示数据写入完成。管理员 admin/123456 ，普通用户 testuser 或 user1 / 123456");
    }

    private void ensureProductSalesColumn() {
        try {
            jdbcTemplate.execute("ALTER TABLE product ADD COLUMN sales INT NOT NULL DEFAULT 0 COMMENT '销量'");
            log.info("已为 product 表增加 sales 字段。");
        } catch (Exception e) {
            String msg = e.getMessage() != null ? e.getMessage() : "";
            if (msg.contains("Duplicate column") || msg.contains("duplicate")) {
                log.debug("product.sales 已存在");
            } else {
                log.warn("尝试增加 product.sales 字段时出现异常（若已手动建表可忽略）: {}", msg);
            }
        }
    }

    private void seedUsers() {
        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword("123456");
        admin.setNickname("系统管理员");
        admin.setRole(1);
        admin.setStatus(1);
        admin.setPhone("13800000000");
        userService.createUser(admin);

        User u1 = new User();
        u1.setUsername("testuser");
        u1.setPassword("123456");
        u1.setNickname("测试用户一");
        u1.setRole(0);
        u1.setStatus(1);
        u1.setPhone("13900000001");
        userService.createUser(u1);
    }

    private List<Integer> seedCategories() {
        List<Integer> ids = new ArrayList<>();
        int sort = 1;
        for (String[] def : CATEGORY_DEFS) {
            Category c = new Category();
            c.setName(def[0]);
            c.setIcon(def[1]);
            c.setSort(sort++);
            c.setStatus(1);
            categoryService.save(c);
            ids.add(c.getId());
        }
        return ids;
    }

    private List<Integer> listExistingCategoryIds() {
        return categoryService.list().stream()
                .sorted(Comparator.comparing(Category::getSort, Comparator.nullsLast(Integer::compareTo))
                        .thenComparing(Category::getId))
                .map(Category::getId)
                .collect(Collectors.toList());
    }

    private List<Long> seedProducts(List<Integer> categoryIds, String demoImgUrl) {
        List<Long> all = new ArrayList<>();
        int originIdx = 0;
        for (int ci = 0; ci < categoryIds.size(); ci++) {
            Integer catId = categoryIds.get(ci);
            String[] titles = PRODUCT_TITLES[ci];
            for (int pi = 0; pi < titles.length; pi++) {
                Product p = new Product();
                p.setTitle(titles[pi]);
                p.setCategoryId(catId);
                BigDecimal price = BigDecimal.valueOf(9.9 + pi * 3.5 + ci * 2);
                p.setPrice(price);
                p.setOriginalPrice(price.add(BigDecimal.valueOf(5 + pi)));
                p.setStock(100 + pi * 20);
                p.setMainImage(demoImgUrl);
                p.setImages("[]");
                p.setDescription("<p>" + titles[pi] + "，产地直发，保证新鲜。适合家庭日常食用。</p>");
                p.setOrigin(ORIGINS_POOL[(originIdx++) % ORIGINS_POOL.length]);
                p.setUnit(pi % 2 == 0 ? "斤" : "份");
                p.setStatus(1);
                p.setSales(30 + ci * 15 + pi * 7);
                productService.save(p);
                productImageService.replaceProductImages(p.getId(), Arrays.asList(demoImgUrl, demoImgUrl, demoImgUrl));
                all.add(p.getId());
            }
        }
        return all;
    }

    private void seedComments(List<Long> productIds, long adminId, long user1Id) {
        int pIdx = 0;
        for (Long pid : productIds) {
            int n = 2 + (pIdx % 2);
            for (int i = 0; i < n; i++) {
                Comment c = new Comment();
                c.setProductId(pid);
                c.setUserId(i % 2 == 0 ? user1Id : adminId);
                c.setContent(COMMENT_SAMPLES[i % COMMENT_SAMPLES.length][pIdx % 3]);
                c.setRating(4 + (i + pIdx) % 2);
                commentService.save(c);
            }
            pIdx++;
        }
    }

    private void seedNotices() {
        Notice n1 = new Notice();
        n1.setTitle("新用户注册有礼 · 助农商城欢迎您的到来");
        n1.setContent("下单满减活动进行中，详见首页活动说明。");
        n1.setType(1);
        n1.setStatus(1);
        noticeService.save(n1);

        Notice n2 = new Notice();
        n2.setTitle("关于配送与售后");
        n2.setContent("生鲜类商品请当面验货；如有问题请联系在线客服。");
        n2.setType(0);
        n2.setStatus(1);
        noticeService.save(n2);
    }
}
