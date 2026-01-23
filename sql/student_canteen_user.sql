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
-- Table structure for table `user`
--

DROP TABLE IF EXISTS `user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) NOT NULL COMMENT '用户名（学号/商家编号/工号）',
  `password_hash` varchar(255) NOT NULL COMMENT '密码哈希（建议BCrypt加密）',
  `phone` varchar(20) NOT NULL COMMENT '手机号',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `user_type` tinyint NOT NULL COMMENT '用户类型（关联dict表user_type）',
  `avatar_url` varchar(255) DEFAULT NULL COMMENT '头像URL',
  `status` tinyint DEFAULT '1' COMMENT '状态: 0-禁用, 1-正常',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `username` (`username`),
  UNIQUE KEY `phone` (`phone`),
  KEY `idx_user_type` (`user_type`),
  KEY `idx_phone` (`phone`)
) ENGINE=InnoDB AUTO_INCREMENT=16 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户基础表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user`
--

LOCK TABLES `user` WRITE;
/*!40000 ALTER TABLE `user` DISABLE KEYS */;
INSERT INTO `user` VALUES (1,'2023001','$2a$10$8H9w4z7e8s7d6f5g4h3j2k1l0m9n8b7v6c5x4s3a2d1f8g7h6j5k4l3m2n1b8v7c6x5s4a3d2f1g7h8j9k0l','13800138001',NULL,1,'/avatar/student/2023001.jpg',1,'2026-01-11 12:49:11','2026-01-11 12:49:11'),(2,'2023002','$2a$10$8H9w4z7e8s7d6f5g4h3j2k1l0m9n8b7v6c5x4s3a2d1f8g7h6j5k4l3m2n1b8v7c6x5s4a3d2f1g7h8j9k0l','13800138002',NULL,1,'/avatar/student/2023002.jpg',1,'2026-01-11 12:49:11','2026-01-11 12:49:11'),(3,'2023003','$2a$10$8H9w4z7e8s7d6f5g4h3j2k1l0m9n8b7v6c5x4s3a2d1f8g7h6j5k4l3m2n1b8v7c6x5s4a3d2f1g7h8j9k0l','13800138003',NULL,1,'/avatar/student/2023003.jpg',1,'2026-01-11 12:49:11','2026-01-11 12:49:11'),(4,'2023004','$2a$10$8H9w4z7e8s7d6f5g4h3j2k1l0m9n8b7v6c5x4s3a2d1f8g7h6j5k4l3m2n1b8v7c6x5s4a3d2f1g7h8j9k0l','13800138004',NULL,1,'/avatar/student/2023004.jpg',1,'2026-01-11 12:49:11','2026-01-11 12:49:11'),(5,'2023005','$2a$10$8H9w4z7e8s7d6f5g4h3j2k1l0m9n8b7v6c5x4s3a2d1f8g7h6j5k4l3m2n1b8v7c6x5s4a3d2f1g7h8j9k0l','13800138005',NULL,1,'/avatar/student/2023005.jpg',1,'2026-01-11 12:49:11','2026-01-11 12:49:11'),(6,'shop001','$2a$10$8H9w4z7e8s7d6f5g4h3j2k1l0m9n8b7v6c5x4s3a2d1f8g7h6j5k4l3m2n1b8v7c6x5s4a3d2f1g7h8j9k0l','13900139001',NULL,2,'/avatar/merchant/shop001.jpg',1,'2026-01-11 12:49:11','2026-01-11 12:49:11'),(7,'shop002','$2a$10$8H9w4z7e8s7d6f5g4h3j2k1l0m9n8b7v6c5x4s3a2d1f8g7h6j5k4l3m2n1b8v7c6x5s4a3d2f1g7h8j9k0l','13900139002',NULL,2,'/avatar/merchant/shop002.jpg',1,'2026-01-11 12:49:11','2026-01-11 12:49:11'),(8,'shop003','$2a$10$8H9w4z7e8s7d6f5g4h3j2k1l0m9n8b7v6c5x4s3a2d1f8g7h6j5k4l3m2n1b8v7c6x5s4a3d2f1g7h8j9k0l','13900139003',NULL,2,'/avatar/merchant/shop003.jpg',1,'2026-01-11 12:49:11','2026-01-11 12:49:11'),(9,'shop004','$2a$10$8H9w4z7e8s7d6f5g4h3j2k1l0m9n8b7v6c5x4s3a2d1f8g7h6j5k4l3m2n1b8v7c6x5s4a3d2f1g7h8j9k0l','13900139004',NULL,2,'/avatar/merchant/shop004.jpg',1,'2026-01-11 12:49:11','2026-01-11 12:49:11'),(10,'shop005','$2a$10$8H9w4z7e8s7d6f5g4h3j2k1l0m9n8b7v6c5x4s3a2d1f8g7h6j5k4l3m2n1b8v7c6x5s4a3d2f1g7h8j9k0l','13900139005',NULL,2,'/avatar/merchant/shop005.jpg',1,'2026-01-11 12:49:11','2026-01-11 12:49:11'),(11,'admin001','admin1234','13700137001',NULL,3,'/avatar/admin/admin001.jpg',1,'2026-01-11 12:49:11','2026-01-11 12:49:11'),(12,'admin002','admin1234','13700137002',NULL,3,'/avatar/admin/admin002.jpg',1,'2026-01-11 12:49:11','2026-01-11 12:49:11'),(13,'admin003','admin1234','13700137003',NULL,3,'/avatar/admin/admin003.jpg',1,'2026-01-11 12:49:11','2026-01-11 12:49:11'),(14,'delivery001','$2a$10$8H9w4z7e8s7d6f5g4h3j2k1l0m9n8b7v6c5x4s3a2d1f8g7h6j5k4l3m2n1b8v7c6x5s4a3d2f1g7h8j9k0l','13600136001',NULL,4,'/avatar/delivery/delivery001.jpg',1,'2026-01-11 12:49:11','2026-01-11 12:49:11'),(15,'delivery002','$2a$10$8H9w4z7e8s7d6f5g4h3j2k1l0m9n8b7v6c5x4s3a2d1f8g7h6j5k4l3m2n1b8v7c6x5s4a3d2f1g7h8j9k0l','13600136002',NULL,4,'/avatar/delivery/delivery002.jpg',1,'2026-01-11 12:49:11','2026-01-11 12:49:11');
/*!40000 ALTER TABLE `user` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-01-12 14:11:33
