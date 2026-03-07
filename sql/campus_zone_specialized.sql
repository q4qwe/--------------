-- 校园专区数据库更新脚本
-- 按照用户需求重新设计：考研、新手、地区、食堂新门店等类型

-- 1. 更新表结构（确保字段正确）
ALTER TABLE `campus_zone` ADD COLUMN IF NOT EXISTS `category` varchar(50) DEFAULT NULL COMMENT '专区类型' AFTER `merchant_ids`;

-- 2. 清空现有数据
TRUNCATE TABLE `campus_zone`;

-- 3. 添加校园专区数据（按照用户需求）
INSERT INTO `campus_zone` (`zone_name`, `cover_image`, `description`, `merchant_ids`, `category`, `sort_order`, `status`) VALUES

-- 3.1 考研专区
('考研专区', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=campus%20graduate%20exam%20study%20area&image_size=landscape_16_9', '为考研学子提供安静的学习环境和营养餐饮，助力考研成功', '[1, 3, 5]', 'exam', 1, 1),

-- 3.2 新手专区
('新生专区', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=new%20student%20orientation%20campus%20guide&image_size=landscape_16_9', '帮助新生快速适应校园生活，了解校园食堂和餐饮服务', '[2, 4, 6]', 'newcomer', 2, 1),

-- 3.3 地区特色专区
('地区特色美食', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=regional%20specialty%20food%20campus%20canteen&image_size=landscape_16_9', '汇集各地特色美食，让你在校园品尝到家乡味道', '[3, 5, 7]', 'regional', 3, 1),

-- 3.4 食堂新门店
('新门店推荐', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=new%20campus%20canteen%20store%20opening&image_size=landscape_16_9', '校园食堂新开业的门店推荐，品尝新鲜美食', '[4, 6, 8]', 'new_store', 4, 1),

-- 3.5 健康饮食专区
('健康饮食', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=healthy%20diet%20campus%20food&image_size=landscape_16_9', '提供营养均衡的健康餐饮选择，关爱学生健康', '[5, 7, 9]', 'healthy', 5, 1),

-- 3.6 深夜食堂
('深夜食堂', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=night%20snack%20campus%20canteen&image_size=landscape_16_9', '为熬夜学习的同学提供夜间餐饮服务', '[6, 8, 10]', 'night', 6, 1),

-- 3.7 节日特供
('节日特供', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=festival%20special%20food%20campus%20canteen&image_size=landscape_16_9', '节日特色餐饮，感受校园节日氛围', '[7, 9, 11]', 'festival', 7, 1),

-- 3.8 校企合作
('校企合作', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=university%20enterprise%20cooperation%20campus&image_size=landscape_16_9', '校企合作项目的特色餐饮和服务', '[8, 10, 12]', 'cooperation', 8, 1),

-- 3.9 运动营养
('运动营养', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=sports%20nutrition%20campus%20food&image_size=landscape_16_9', '运动后补充能量的健康餐饮选择', '[9, 11, 13]', 'sports', 9, 1),

-- 3.10 学术交流
('学术交流', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=academic%20exchange%20campus%20area&image_size=landscape_16_9', '为学术交流提供优雅的环境和餐饮服务', '[10, 12, 14]', 'academic', 10, 1);

-- 4. 查询插入结果
SELECT COUNT(*) AS '总数据条数' FROM campus_zone;
SELECT category, COUNT(*) AS '类型数据条数' FROM campus_zone GROUP BY category ORDER BY category;
SELECT * FROM campus_zone ORDER BY sort_order ASC;
