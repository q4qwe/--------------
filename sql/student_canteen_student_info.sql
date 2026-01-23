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
-- Table structure for table `student_info`
--

DROP TABLE IF EXISTS `student_info`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `student_info` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '关联用户ID',
  `student_id` varchar(20) NOT NULL COMMENT '学号',
  `real_name` varchar(50) NOT NULL COMMENT '真实姓名',
  `college` varchar(100) DEFAULT NULL COMMENT '学院',
  `major` varchar(100) DEFAULT NULL COMMENT '专业',
  `grade` varchar(20) DEFAULT NULL COMMENT '年级',
  `class` varchar(50) DEFAULT NULL COMMENT '班级',
  `dormitory` varchar(100) DEFAULT NULL COMMENT '宿舍楼',
  `dorm_room` varchar(20) DEFAULT NULL COMMENT '宿舍号',
  `gender` enum('male','female','other') DEFAULT NULL COMMENT '性别',
  `birthday` date DEFAULT NULL COMMENT '生日',
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_id` (`user_id`),
  UNIQUE KEY `student_id` (`student_id`),
  CONSTRAINT `student_info_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='学生信息表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `student_info`
--

LOCK TABLES `student_info` WRITE;
/*!40000 ALTER TABLE `student_info` DISABLE KEYS */;
INSERT INTO `student_info` VALUES (1,1,'2023001','张三','计算机学院','软件工程','2023级','软件1班','1号宿舍楼','401','male','2005-01-15'),(2,2,'2023002','李四','电子信息学院','通信工程','2023级','通信2班','2号宿舍楼','302','male','2004-12-20'),(3,3,'2023003','王五','文学院','汉语言文学','2023级','文1班','3号宿舍楼','503','female','2005-03-10'),(4,4,'2023004','赵六','商学院','会计学','2023级','会计3班','4号宿舍楼','204','female','2005-05-25'),(5,5,'2023005','孙七','机械学院','机械设计','2023级','机械2班','5号宿舍楼','605','male','2004-11-08'),(6,6,'2022001','周八','医学院','临床医学','2022级','临床1班','6号宿舍楼','106','female','2003-09-12'),(7,7,'2022002','吴九','理学院','数学与应用数学','2022级','数学2班','7号宿舍楼','707','male','2003-08-18'),(8,8,'2022003','郑十','外国语学院','英语','2022级','英语3班','8号宿舍楼','808','female','2004-02-22'),(9,9,'2021001','钱十一','建筑学院','土木工程','2021级','土木1班','9号宿舍楼','909','male','2002-07-30'),(10,10,'2021002','冯十二','艺术学院','视觉传达','2021级','视传2班','10号宿舍楼','1010','female','2002-06-15');
/*!40000 ALTER TABLE `student_info` ENABLE KEYS */;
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
