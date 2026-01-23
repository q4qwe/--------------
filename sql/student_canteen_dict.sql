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
-- Table structure for table `dict`
--

DROP TABLE IF EXISTS `dict`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `dict` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '字典ID',
  `dict_type` varchar(50) NOT NULL COMMENT '字典类型（如user_type/order_status）',
  `dict_code` tinyint NOT NULL COMMENT '字典编码',
  `dict_name` varchar(50) NOT NULL COMMENT '字典名称',
  `sort_order` int DEFAULT '0' COMMENT '排序',
  `status` tinyint DEFAULT '1' COMMENT '状态: 0-禁用,1-启用',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=36 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='数据字典表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `dict`
--

LOCK TABLES `dict` WRITE;
/*!40000 ALTER TABLE `dict` DISABLE KEYS */;
INSERT INTO `dict` VALUES (1,'user_type',1,'student',0,1,'2026-01-11 12:24:50','2026-01-11 12:24:50'),(2,'user_type',2,'merchant',0,1,'2026-01-11 12:24:50','2026-01-11 12:24:50'),(3,'user_type',3,'admin',0,1,'2026-01-11 12:24:50','2026-01-11 12:24:50'),(4,'user_type',4,'delivery_person',0,1,'2026-01-11 12:24:50','2026-01-11 12:24:50'),(5,'order_status',1,'pending_payment',0,1,'2026-01-11 12:24:50','2026-01-11 12:24:50'),(6,'order_status',2,'paid',0,1,'2026-01-11 12:24:50','2026-01-11 12:24:50'),(7,'order_status',3,'merchant_accepted',0,1,'2026-01-11 12:24:50','2026-01-11 12:24:50'),(8,'order_status',4,'preparing',0,1,'2026-01-11 12:24:50','2026-01-11 12:24:50'),(9,'order_status',5,'delivering',0,1,'2026-01-11 12:24:50','2026-01-11 12:24:50'),(10,'order_status',6,'delivered',0,1,'2026-01-11 12:24:50','2026-01-11 12:24:50'),(11,'order_status',7,'completed',0,1,'2026-01-11 12:24:50','2026-01-11 12:24:50'),(12,'order_status',8,'cancelled',0,1,'2026-01-11 12:24:50','2026-01-11 12:24:50'),(13,'order_status',9,'refunded',0,1,'2026-01-11 12:24:50','2026-01-11 12:24:50'),(14,'payment_method',1,'alipay',0,1,'2026-01-11 12:24:50','2026-01-11 12:24:50'),(15,'payment_method',2,'wechat',0,1,'2026-01-11 12:24:50','2026-01-11 12:24:50'),(16,'payment_method',3,'balance',0,1,'2026-01-11 12:24:50','2026-01-11 12:24:50'),(17,'feedback_type',1,'complaint',0,1,'2026-01-11 12:24:50','2026-01-11 12:24:50'),(18,'feedback_type',2,'suggestion',0,1,'2026-01-11 12:24:50','2026-01-11 12:24:50'),(19,'feedback_type',3,'praise',0,1,'2026-01-11 12:24:50','2026-01-11 12:24:50'),(20,'ranking_type',1,'daily',0,1,'2026-01-11 12:24:50','2026-01-11 12:24:50'),(21,'ranking_type',2,'weekly',0,1,'2026-01-11 12:24:50','2026-01-11 12:24:50'),(22,'ranking_type',3,'monthly',0,1,'2026-01-11 12:24:50','2026-01-11 12:24:50'),(23,'ranking_type',4,'total',0,1,'2026-01-11 12:24:50','2026-01-11 12:24:50'),(24,'meal_type',1,'breakfast',0,1,'2026-01-11 12:49:11','2026-01-11 12:49:11'),(25,'meal_type',2,'lunch',0,1,'2026-01-11 12:49:11','2026-01-11 12:49:11'),(26,'meal_type',3,'dinner',0,1,'2026-01-11 12:49:11','2026-01-11 12:49:11'),(27,'meal_type',4,'snack',0,1,'2026-01-11 12:49:11','2026-01-11 12:49:11'),(28,'activity_type',1,'discount',0,1,'2026-01-11 12:49:11','2026-01-11 12:49:11'),(29,'activity_type',2,'promotion',0,1,'2026-01-11 12:49:11','2026-01-11 12:49:11'),(30,'activity_type',3,'event',0,1,'2026-01-11 12:49:11','2026-01-11 12:49:11'),(31,'activity_type',4,'contest',0,1,'2026-01-11 12:49:11','2026-01-11 12:49:11'),(32,'feedback_status',1,'pending',0,1,'2026-01-11 12:49:11','2026-01-11 12:49:11'),(33,'feedback_status',2,'processing',0,1,'2026-01-11 12:49:11','2026-01-11 12:49:11'),(34,'feedback_status',3,'resolved',0,1,'2026-01-11 12:49:11','2026-01-11 12:49:11'),(35,'feedback_status',4,'closed',0,1,'2026-01-11 12:49:11','2026-01-11 12:49:11');
/*!40000 ALTER TABLE `dict` ENABLE KEYS */;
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
