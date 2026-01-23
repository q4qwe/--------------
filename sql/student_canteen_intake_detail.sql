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
-- Table structure for table `intake_detail`
--

DROP TABLE IF EXISTS `intake_detail`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `intake_detail` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `intake_record_id` bigint NOT NULL COMMENT '摄入记录ID',
  `product_id` bigint NOT NULL COMMENT '商品ID',
  `product_name` varchar(100) NOT NULL COMMENT '商品名称',
  `quantity` int NOT NULL COMMENT '数量',
  `calories` int NOT NULL COMMENT '卡路里',
  `protein` decimal(8,2) DEFAULT NULL COMMENT '蛋白质',
  `fat` decimal(8,2) DEFAULT NULL COMMENT '脂肪',
  `carbs` decimal(8,2) DEFAULT NULL COMMENT '碳水化合物',
  `order_item_id` bigint DEFAULT NULL COMMENT '关联订单商品',
  PRIMARY KEY (`id`),
  KEY `intake_record_id` (`intake_record_id`),
  KEY `product_id` (`product_id`),
  CONSTRAINT `intake_detail_ibfk_1` FOREIGN KEY (`intake_record_id`) REFERENCES `student_intake_record` (`id`) ON DELETE CASCADE,
  CONSTRAINT `intake_detail_ibfk_2` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='摄入详情表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `intake_detail`
--

LOCK TABLES `intake_detail` WRITE;
/*!40000 ALTER TABLE `intake_detail` DISABLE KEYS */;
/*!40000 ALTER TABLE `intake_detail` ENABLE KEYS */;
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
