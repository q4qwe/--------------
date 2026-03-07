package com.canteen.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 数据初始化工具类
 */
@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) throws Exception {
        // 初始化校园专区数据
        initCampusZoneData();
    }

    /**
     * 初始化校园专区数据
     */
    private void initCampusZoneData() {
        try {
            // 检查是否已有数据
            Integer count = null;
            try {
                count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM campus_zone", Integer.class);
            } catch (Exception e) {
                System.out.println("校园专区表不存在，创建表结构");
                // 创建表结构
                createCampusZoneTable();
                count = 0;
            }
            
            if (count != null && count > 0) {
                System.out.println("校园专区数据已存在，跳过初始化");
                return;
            }

            // 检查是否有category字段，如果没有则添加
            try {
                jdbcTemplate.queryForObject("SELECT category FROM campus_zone LIMIT 1", String.class);
            } catch (Exception e) {
                System.out.println("添加category字段到campus_zone表");
                try {
                    // 移除IF NOT EXISTS，兼容MySQL 5.7
                    jdbcTemplate.execute("ALTER TABLE campus_zone ADD COLUMN category varchar(50) DEFAULT NULL COMMENT '专区类型' AFTER merchant_ids");
                } catch (Exception ex) {
                    System.out.println("添加category字段失败（可能已存在）: " + ex.getMessage());
                }
            }

            // 准备插入数据 - 按照用户需求：考研、新手、地区特色等
            List<Object[]> batchArgs = new ArrayList<>();

            // 1. 考研专区
            batchArgs.add(new Object[]{
                "考研专区",
                "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=campus%20graduate%20exam%20study%20area&image_size=landscape_16_9",
                "为考研学子提供安静的学习环境和营养餐饮，助力考研成功",
                "[1, 3, 5]",
                "exam",
                1,
                1
            });

            // 2. 新手专区
            batchArgs.add(new Object[]{
                "新生专区",
                "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=new%20student%20orientation%20campus%20guide&image_size=landscape_16_9",
                "帮助新生快速适应校园生活，了解校园食堂和餐饮服务",
                "[2, 4, 6]",
                "newcomer",
                2,
                1
            });

            // 3. 地区特色专区
            batchArgs.add(new Object[]{
                "地区特色美食",
                "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=regional%20specialty%20food%20campus%20canteen&image_size=landscape_16_9",
                "汇集各地特色美食，让你在校园品尝到家乡味道",
                "[3, 5, 7]",
                "regional",
                3,
                1
            });

            // 4. 食堂新门店
            batchArgs.add(new Object[]{
                "新门店推荐",
                "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=new%20campus%20canteen%20store%20opening&image_size=landscape_16_9",
                "校园食堂新开业的门店推荐，品尝新鲜美食",
                "[4, 6, 8]",
                "new_store",
                4,
                1
            });

            // 5. 健康饮食专区
            batchArgs.add(new Object[]{
                "健康饮食",
                "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=healthy%20diet%20campus%20food&image_size=landscape_16_9",
                "提供营养均衡的健康餐饮选择，关爱学生健康",
                "[5, 7, 9]",
                "healthy",
                5,
                1
            });

            // 6. 深夜食堂
            batchArgs.add(new Object[]{
                "深夜食堂",
                "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=night%20snack%20campus%20canteen&image_size=landscape_16_9",
                "为熬夜学习的同学提供夜间餐饮服务",
                "[6, 8, 10]",
                "night",
                6,
                1
            });

            // 7. 节日特供
            batchArgs.add(new Object[]{
                "节日特供",
                "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=festival%20special%20food%20campus%20canteen&image_size=landscape_16_9",
                "节日特色餐饮，感受校园节日氛围",
                "[7, 9, 11]",
                "festival",
                7,
                1
            });

            // 8. 校企合作
            batchArgs.add(new Object[]{
                "校企合作",
                "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=university%20enterprise%20cooperation%20campus&image_size=landscape_16_9",
                "校企合作项目的特色餐饮和服务",
                "[8, 10, 12]",
                "cooperation",
                8,
                1
            });

            // 9. 运动营养
            batchArgs.add(new Object[]{
                "运动营养",
                "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=sports%20nutrition%20campus%20food&image_size=landscape_16_9",
                "运动后补充能量的健康餐饮选择",
                "[9, 11, 13]",
                "sports",
                9,
                1
            });

            // 10. 学术交流
            batchArgs.add(new Object[]{
                "学术交流",
                "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=academic%20exchange%20campus%20area&image_size=landscape_16_9",
                "为学术交流提供优雅的环境和餐饮服务",
                "[10, 12, 14]",
                "academic",
                10,
                1
            });

            // 批量插入数据
            String sql = "INSERT INTO campus_zone (zone_name, cover_image, description, merchant_ids, category, sort_order, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
            int[] result = jdbcTemplate.batchUpdate(sql, batchArgs);
            
            System.out.println("校园专区数据初始化完成，插入了 " + result.length + " 条数据");
            System.out.println("专区类型：考研、新手、地区特色、新门店、健康饮食、深夜食堂、节日特供、校企合作、运动营养、学术交流");
        } catch (Exception e) {
            System.out.println("数据初始化过程中出现错误：" + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 创建校园专区表结构
     */
    private void createCampusZoneTable() {
        String createTableSql = "CREATE TABLE IF NOT EXISTS campus_zone (" +
            "id bigint NOT NULL AUTO_INCREMENT COMMENT '专区ID'," +
            "zone_name varchar(100) NOT NULL COMMENT '专区名称'," +
            "cover_image varchar(255) DEFAULT NULL COMMENT '专区封面'," +
            "description text COMMENT '专区描述'," +
            "merchant_ids text COMMENT '关联商家ID（JSON数组）'," +
            "category varchar(50) DEFAULT NULL COMMENT '专区类型'," +
            "sort_order int DEFAULT '0' COMMENT '排序'," +
            "status tinyint DEFAULT '1' COMMENT '0-隐藏,1-显示'," +
            "created_at datetime DEFAULT CURRENT_TIMESTAMP," +
            "updated_at datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP," +
            "PRIMARY KEY (id)" +
            ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='校园专区表';";
        
        jdbcTemplate.execute(createTableSql);
        System.out.println("校园专区表创建成功");
    }
}
