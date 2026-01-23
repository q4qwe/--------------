-- MySQL dump 10.13  Distrib 8.0.30, for Win64 (x86_64)
--
-- Host: localhost    Database: student_canteen
-- ------------------------------------------------------
-- Server version	8.0.30

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `merchant_info`
--

DROP TABLE IF EXISTS `merchant_info`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `merchant_info` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '关联用户ID',
  `shop_name` varchar(100) NOT NULL COMMENT '店铺名称',
  `shop_logo` varchar(255) DEFAULT NULL COMMENT '店铺logo',
  `shop_address` varchar(255) NOT NULL COMMENT '店铺地址',
  `shop_intro` text COMMENT '店铺介绍',
  `contact_person` varchar(50) DEFAULT NULL COMMENT '联系人',
  `contact_phone` varchar(20) DEFAULT NULL COMMENT '联系电话',
  `business_hours` varchar(100) DEFAULT NULL COMMENT '营业时间',
  `shop_status` tinyint DEFAULT '1' COMMENT '店铺状态: 0-休息, 1-营业, 2-暂停',
  `average_rating` decimal(3,2) DEFAULT '0.00' COMMENT '平均评分',
  `month_sales` int DEFAULT '0' COMMENT '月销量',
  `delivery_fee` decimal(8,2) DEFAULT '0.00' COMMENT '配送费',
  `min_order_amount` decimal(8,2) DEFAULT '0.00' COMMENT '起送价',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_id` (`user_id`),
  CONSTRAINT `merchant_info_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='商家信息表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `merchant_info`
--

LOCK TABLES `merchant_info` WRITE;
/*!40000 ALTER TABLE `merchant_info` DISABLE KEYS */;
INSERT INTO `merchant_info` VALUES (1,6,'麦香园快餐','/logo/shop001.jpg','一食堂1楼01号','专注校园快餐，性价比高','王老板','13900139001','06:00-22:00',1,4.80,1200,0.00,15.00,'2026-01-11 12:49:11','2026-01-11 12:49:11'),(2,7,'重庆小面','/logo/shop002.jpg','一食堂2楼02号','正宗重庆小面，麻辣鲜香','李老板','13900139002','07:00-21:30',1,4.70,980,1.00,12.00,'2026-01-11 12:49:11','2026-01-11 12:49:11'),(3,8,'黄焖鸡米饭','/logo/shop003.jpg','二食堂1楼03号','秘制黄焖鸡，口味多样','张老板','13900139003','08:00-20:00',1,4.90,1500,0.00,20.00,'2026-01-11 12:49:11','2026-01-11 12:49:11'),(4,9,'鲜果切','/logo/shop004.jpg','二食堂2楼04号','新鲜水果现切，健康营养','刘老板','13900139004','09:00-21:00',1,4.60,850,2.00,18.00,'2026-01-11 12:49:11','2026-01-11 12:49:11'),(5,10,'东北饺子馆','/logo/shop005.jpg','三食堂1楼05号','手工饺子，皮薄馅大','赵老板','13900139005','10:00-22:00',1,4.80,1100,1.50,16.00,'2026-01-11 12:49:11','2026-01-11 12:49:11'),(6,11,'奶茶星球','/logo/shop006.jpg','三食堂2楼06号','网红奶茶，多种小料','孙老板','13900139006','09:00-23:00',1,4.50,2000,0.00,10.00,'2026-01-11 12:49:11','2026-01-11 12:49:11'),(7,12,'烤肉拌饭','/logo/shop007.jpg','四食堂1楼07号','烤肉拌饭，荤素搭配','周老板','13900139007','11:00-19:00',1,4.70,950,0.50,14.00,'2026-01-11 12:49:11','2026-01-11 12:49:11'),(8,13,'麻辣烫','/logo/shop008.jpg','四食堂2楼08号','骨汤麻辣烫，自选菜品','吴老板','13900139008','07:00-22:00',1,4.60,1300,1.00,15.00,'2026-01-11 12:49:11','2026-01-11 12:49:11'),(9,14,'早餐驿站','/logo/shop009.jpg','一食堂1楼09号','包子、豆浆、油条等早餐','郑老板','13900139009','05:30-10:00',1,4.90,800,0.00,8.00,'2026-01-11 12:49:11','2026-01-11 12:49:11'),(10,15,'麻辣香锅','/logo/shop010.jpg','二食堂1楼10号','自选麻辣香锅，口味可调','钱老板','13900139010','10:00-21:00',1,4.80,1000,2.00,25.00,'2026-01-11 12:49:11','2026-01-11 12:49:11');
/*!40000 ALTER TABLE `merchant_info` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-01-12 14:11:31
