CREATE DATABASE  IF NOT EXISTS `comp4410_music_db` /*!40100 DEFAULT CHARACTER SET utf8mb3 */ /*!80016 DEFAULT ENCRYPTION='N' */;
USE `comp4410_music_db`;
-- MySQL dump 10.13  Distrib 8.0.46, for Win64 (x86_64)
--
-- Host: localhost    Database: comp4410_music_db
-- ------------------------------------------------------
-- Server version	8.0.46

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
-- Database user account
-- 
CREATE USER IF NOT EXISTS 'app'@'localhost' IDENTIFIED BY 'app';
GRANT SELECT, INSERT, UPDATE, DELETE ON comp4410_music_db.* TO 'app'@'localhost';

-- 
-- Table structure for table `active_login`
-- 

DROP TABLE IF EXISTS `active_login`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS active_login (
  login_id   INT UNSIGNED NOT NULL AUTO_INCREMENT,
  user_id    INT UNSIGNED NOT NULL,
  login_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (login_id),
  KEY Active_Login_User_idx (user_id),
  CONSTRAINT Active_Login_Member FOREIGN KEY (user_id)
    REFERENCES member (user_id) ON DELETE CASCADE
) ENGINE=InnoDB;

--
-- Table structure for table `administrator`
--

DROP TABLE IF EXISTS `administrator`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `administrator` (
  `user_id` int unsigned NOT NULL,
  PRIMARY KEY (`user_id`),
  CONSTRAINT `Admin_User` FOREIGN KEY (`user_id`) REFERENCES `user` (`user_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `administrator`
--

LOCK TABLES `administrator` WRITE;
/*!40000 ALTER TABLE `administrator` DISABLE KEYS */;
INSERT INTO `administrator` VALUES (1),(8),(18);
/*!40000 ALTER TABLE `administrator` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `album`
--

DROP TABLE IF EXISTS `album`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `album` (
  `album_id` int unsigned NOT NULL AUTO_INCREMENT,
  `title` varchar(45) NOT NULL,
  `release` date NOT NULL,
  `genre` varchar(45) DEFAULT NULL,
  `label` varchar(45) NOT NULL,
  PRIMARY KEY (`album_id`)
) ENGINE=InnoDB AUTO_INCREMENT=26 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `album`
--

LOCK TABLES `album` WRITE;
/*!40000 ALTER TABLE `album` DISABLE KEYS */;
INSERT INTO `album` VALUES (1,'1989','2014-10-27','Pop','Big Machine Records'),(2,'Divide','2017-03-03','Pop','Asylum Records'),(3,'24K Magic','2016-11-18','R&B','Atlantic Records'),(4,'21','2011-01-24','Soul Pop','XL Recordings'),(5,'After Hours','2020-03-20','R&B','XO Records'),(6,'When We All Fall Asleep','2019-03-29','Electropop','Darkroom'),(7,'Hollywoods Bleeding','2019-09-06','Hip Hop','Republic Records'),(8,'DAMN.','2017-04-14','Hip Hop','Top Dawg Entertainment'),(9,'Jolene','1974-02-04','Country','RCA Records'),(10,'Goodbye Yellow Brick Road','1973-10-05','Rock','MCA Records'),(11,'Abbey Road','1969-09-26','Rock','Apple Records'),(12,'A Night at the Opera','1975-11-21','Rock','EMI Records'),(13,'Nevermind','1991-09-24','Grunge','DGC Records'),(14,'Rumours','1977-02-04','Rock','Warner Records'),(15,'A Rush of Blood to the Head','2002-08-26','Alternative Rock','Parlophone'),(16,'Night Visions','2012-09-04','Alternative Rock','Interscope Records'),(17,'Songs About Jane','2002-06-25','Pop Rock','Octone Records'),(18,'American Idiot','2004-09-21','Punk Rock','Reprise Records'),(19,'Hybrid Theory','2000-10-24','Nu Metal','Warner Records'),(20,'The Colour and the Shape','1997-05-20','Alternative Rock','Capitol Records'),(21,'The Rise and Fall of Ziggy Stardust','1972-06-16','Glam Rock','RCA Records'),(22,'Lemonade','2016-04-23','R&B','Parkwood Entertainment'),(23,'Fine Line','2019-12-13','Pop Rock','Columbia Records'),(24,'Plastic Hearts','2020-11-27','Rock','RCA Records'),(25,'Love Angel Music Baby','2004-11-23','Dance Pop','Interscope Records');
/*!40000 ALTER TABLE `album` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `artist`
--

DROP TABLE IF EXISTS `artist`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `artist` (
  `artist_id` int unsigned NOT NULL AUTO_INCREMENT,
  `state` varchar(45) DEFAULT NULL,
  `country` varchar(45) NOT NULL,
  PRIMARY KEY (`artist_id`)
) ENGINE=InnoDB AUTO_INCREMENT=41 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `artist`
--

LOCK TABLES `artist` WRITE;
/*!40000 ALTER TABLE `artist` DISABLE KEYS */;
INSERT INTO `artist` VALUES (1,'Pennsylvania','United States'),(2,'West Yorkshire','United Kingdom'),(3,'Hawaii','United States'),(4,'London','United Kingdom'),(5,'Ontario','Canada'),(6,'California','United States'),(7,'New York','United States'),(8,'California','United States'),(9,'Tennessee','United States'),(10,'Middlesex','United Kingdom'),(11,'Merseyside','United Kingdom'),(12,'London','United Kingdom'),(13,'Washington','United States'),(14,'London','United Kingdom'),(15,'London','United Kingdom'),(16,'Nevada','United States'),(17,'California','United States'),(18,'California','United States'),(19,'California','United States'),(20,'Washington','United States'),(21,'Zanzibar','Tanzania'),(22,'Merseyside','United Kingdom'),(23,'Merseyside','United Kingdom'),(24,'Merseyside','United Kingdom'),(25,'Merseyside','United Kingdom'),(26,'London','United Kingdom'),(27,'Northumberland','United Kingdom'),(28,'Texas','United States'),(29,'Worcestershire','United Kingdom'),(30,'Tennessee','United States'),(31,'Merseyside','United Kingdom'),(32,'Merseyside','United Kingdom'),(33,'California','United States'),(34,'Mississippi','United States'),(35,'Washington','United States'),(36,'Northamptonshire','United Kingdom'),(37,'Arizona','United States'),(38,'Surrey','United Kingdom'),(39,'London','United Kingdom'),(40,'Tennessee','United States');
/*!40000 ALTER TABLE `artist` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `artist_has_song`
--

DROP TABLE IF EXISTS `artist_has_song`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `artist_has_song` (
  `artist_id` int unsigned NOT NULL,
  `song_id` int unsigned NOT NULL,
  PRIMARY KEY (`artist_id`,`song_id`),
  KEY `Has_Song_idx` (`song_id`),
  CONSTRAINT `Artist` FOREIGN KEY (`artist_id`) REFERENCES `artist` (`artist_id`) ON DELETE CASCADE,
  CONSTRAINT `Has_Song` FOREIGN KEY (`song_id`) REFERENCES `song` (`song_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `artist_has_song`
--

LOCK TABLES `artist_has_song` WRITE;
/*!40000 ALTER TABLE `artist_has_song` DISABLE KEYS */;
INSERT INTO `artist_has_song` VALUES (1,1),(1,2),(1,3),(1,4),(1,5),(1,6),(2,7),(2,8),(2,9),(2,10),(2,11),(2,12),(3,13),(3,14),(3,15),(3,16),(3,17),(3,18),(4,19),(4,20),(4,21),(4,22),(4,23),(4,24),(5,25),(5,26),(5,27),(5,28),(5,29),(5,30),(6,31),(6,32),(6,33),(6,34),(6,35),(6,36),(7,37),(7,38),(7,39),(7,40),(7,41),(7,42),(8,43),(8,44),(8,45),(8,46),(8,47),(8,48),(9,49),(9,50),(9,51),(9,52),(9,53),(9,54),(10,55),(10,56),(10,57),(10,58),(10,59),(10,60),(11,61),(11,62),(11,63),(11,64),(11,65),(11,66),(12,67),(12,68),(12,69),(12,70),(12,71),(12,72),(13,73),(13,74),(13,75),(13,76),(13,77),(13,78),(14,79),(14,80),(14,81),(14,82),(14,83),(14,84),(15,85),(15,86),(15,87),(15,88),(15,89),(15,90),(16,91),(16,92),(16,93),(16,94),(16,95),(16,96),(17,97),(17,98),(17,99),(17,100),(17,101),(17,102),(18,103),(18,104),(18,105),(18,106),(18,107),(18,108),(19,109),(19,110),(19,111),(19,112),(19,113),(19,114),(20,115),(20,116),(20,117),(20,118),(20,119),(20,120),(21,121),(21,122),(21,123),(21,124),(21,125),(21,126),(22,127),(22,128),(22,129),(22,130),(22,131),(22,132),(23,133),(23,134),(23,135),(23,136),(23,137),(23,138),(24,139),(24,140),(24,141),(24,142),(24,143),(24,144),(25,145),(25,146),(25,147),(25,148),(25,149),(25,150);
/*!40000 ALTER TABLE `artist_has_song` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `award`
--

DROP TABLE IF EXISTS `award`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `award` (
  `award_id` int unsigned NOT NULL AUTO_INCREMENT,
  `song_id` int unsigned NOT NULL,
  `name` varchar(60) DEFAULT NULL,
  `year` smallint unsigned NOT NULL,
  PRIMARY KEY (`award_id`),
  KEY `Song_ID_idx` (`song_id`),
  CONSTRAINT `Awarded_Song` FOREIGN KEY (`song_id`) REFERENCES `song` (`song_id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=61 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `award`
--

LOCK TABLES `award` WRITE;
/*!40000 ALTER TABLE `award` DISABLE KEYS */;
INSERT INTO `award` VALUES (31,2,'MTV Video Music Award - Best Pop Video',2015),(32,2,'BMI Pop Award',2016),(33,5,'Peoples Choice Award - Favorite Song',2015),(34,10,'iHeartRadio Music Award - Song of the Year',2018),(35,16,'Grammy Award - Song of the Year',2018),(36,16,'Grammy Award - Best R&B Song',2018),(37,16,'Grammy Award - Best R&B Performance',2018),(38,19,'Grammy Award - Record of the Year',2012),(39,19,'Grammy Award - Song of the Year',2012),(40,19,'Grammy Award - Best Short Form Music Video',2012),(41,29,'Billboard Music Award - Top Hot 100 Song',2021),(42,29,'Billboard Music Award - Top Radio Song',2021),(43,31,'Grammy Award - Record of the Year',2020),(44,31,'Grammy Award - Song of the Year',2020),(45,31,'MTV Video Music Award - Best Editing',2019),(46,42,'Billboard Music Award - Top Rap Song',2020),(47,49,'Grammy Hall of Fame',2014),(48,54,'Grammy Hall of Fame',2007),(49,61,'Grammy Hall of Fame',2019),(50,62,'Grammy Hall of Fame',1999),(51,73,'Grammy Hall of Fame',2017),(52,73,'MTV Video Music Award - Best Alternative Video',1992),(53,80,'Grammy Hall of Fame',2018),(54,89,'Grammy Award - Record of the Year',2004),(55,91,'Grammy Award - Best Rock Performance',2014),(56,98,'Grammy Award - Best Pop Performance by a Duo or Group',2006),(57,106,'Grammy Award - Record of the Year',2006),(58,113,'Grammy Award - Best Hard Rock Performance',2002),(59,128,'MTV Video Music Award - Best Female Video',2016),(60,134,'Grammy Award - Best Pop Solo Performance',2021);
/*!40000 ALTER TABLE `award` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `group`
--

DROP TABLE IF EXISTS `group`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `group` (
  `artist_id` int unsigned NOT NULL,
  `name` varchar(45) NOT NULL,
  PRIMARY KEY (`artist_id`),
  UNIQUE KEY `name_UNIQUE` (`name`),
  CONSTRAINT `Group_Artist` FOREIGN KEY (`artist_id`) REFERENCES `artist` (`artist_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `group`
--

LOCK TABLES `group` WRITE;
/*!40000 ALTER TABLE `group` DISABLE KEYS */;
INSERT INTO `group` VALUES (15,'Coldplay'),(14,'Fleetwood Mac'),(20,'Foo Fighters'),(18,'Green Day'),(16,'Imagine Dragons'),(19,'Linkin Park'),(17,'Maroon 5'),(13,'Nirvana'),(12,'Queen'),(11,'The Beatles');
/*!40000 ALTER TABLE `group` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `group_has_artist`
--

DROP TABLE IF EXISTS `group_has_artist`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `group_has_artist` (
  `group` varchar(45) NOT NULL,
  `artist` varchar(45) NOT NULL,
  PRIMARY KEY (`group`,`artist`),
  KEY `Artist_idx` (`artist`),
  CONSTRAINT `Group` FOREIGN KEY (`group`) REFERENCES `group` (`name`) ON DELETE CASCADE,
  CONSTRAINT `Has_Artist` FOREIGN KEY (`artist`) REFERENCES `solo_artist` (`name`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `group_has_artist`
--

LOCK TABLES `group_has_artist` WRITE;
/*!40000 ALTER TABLE `group_has_artist` DISABLE KEYS */;
INSERT INTO `group_has_artist` VALUES ('Queen','Freddie Mercury'),('The Beatles','George Harrison'),('The Beatles','John Lennon'),('The Beatles','Paul McCartney'),('The Beatles','Ringo Starr'),('Fleetwood Mac','Stevie Nicks');
/*!40000 ALTER TABLE `group_has_artist` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `member`
--

DROP TABLE IF EXISTS `member`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `member` (
  `user_id` int unsigned NOT NULL,
  `plan` varchar(45) NOT NULL,
  PRIMARY KEY (`user_id`),
  KEY `Member_User_idx` (`plan`),
  CONSTRAINT `Subscription` FOREIGN KEY (`plan`) REFERENCES `subscription` (`name`) ON DELETE CASCADE,
  CONSTRAINT `User` FOREIGN KEY (`user_id`) REFERENCES `user` (`user_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `member`
--

LOCK TABLES `member` WRITE;
/*!40000 ALTER TABLE `member` DISABLE KEYS */;
INSERT INTO `member` VALUES (2,'Single'),(3,'Single'),(5,'Single'),(6,'Single'),(9,'Single'),(11,'Single'),(12,'Single'),(14,'Single'),(16,'Single'),(17,'Single'),(21,'Single'),(4,'Triple'),(7,'Triple'),(10,'Triple'),(13,'Triple'),(15,'Triple'),(19,'Triple'),(20,'Triple');
/*!40000 ALTER TABLE `member` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `playlist`
--

DROP TABLE IF EXISTS `playlist`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `playlist` (
  `playlist_id` int unsigned NOT NULL AUTO_INCREMENT,
  `user_id` int unsigned NOT NULL,
  `name` varchar(45) NOT NULL,
  `created` datetime NOT NULL,
  PRIMARY KEY (`playlist_id`),
  KEY `Playlist_User_ID` (`user_id`),
  CONSTRAINT `Playlist_User_ID` FOREIGN KEY (`user_id`) REFERENCES `member` (`user_id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=41 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `playlist`
--

LOCK TABLES `playlist` WRITE;
/*!40000 ALTER TABLE `playlist` DISABLE KEYS */;
INSERT INTO `playlist` VALUES (1,20,'Playlist_a12013aa','2026-07-07 13:00:33'),(2,3,'Playlist_a12d9acb','2024-12-26 13:00:33'),(3,9,'Playlist_a13b0901','2026-07-08 13:00:33'),(4,14,'Playlist_a14daeaf','2025-05-10 13:00:33'),(5,17,'Playlist_a157ed08','2025-06-21 13:00:33'),(6,3,'Playlist_a168f081','2026-02-22 13:00:33'),(7,12,'Playlist_a1781df3','2025-12-09 13:00:33'),(8,17,'Playlist_a18d885a','2025-12-02 13:00:33'),(9,2,'Playlist_a1e2e81d','2025-05-30 13:00:34'),(10,12,'Playlist_a1ff73b2','2025-11-30 13:00:34'),(11,17,'Playlist_a20efbba','2026-02-02 13:00:34'),(12,14,'Playlist_a2193410','2024-11-22 13:00:34'),(13,2,'Playlist_a2288c5c','2026-07-18 13:00:34'),(14,16,'Playlist_a237b140','2026-09-17 13:00:34'),(15,6,'Playlist_a241dd8e','2025-01-14 13:00:35'),(16,19,'Playlist_a24c12e6','2025-09-13 13:00:35'),(17,7,'Playlist_a25b6862','2025-05-12 13:00:35'),(18,20,'Playlist_a26aa27a','2026-05-17 13:00:35'),(19,21,'Playlist_a279ec7e','2025-04-02 13:00:35'),(20,4,'Playlist_a284180b','2026-08-01 13:00:35'),(21,13,'Playlist_a28e7608','2024-11-14 13:00:35'),(22,5,'Playlist_a29d77fc','2025-03-13 13:00:35'),(23,14,'Playlist_a2ae6cbd','2025-04-17 13:00:35'),(24,20,'Playlist_a2bd9147','2026-03-02 13:00:35'),(25,19,'Playlist_a2c7dece','2025-12-15 13:00:35'),(26,12,'Playlist_a2d1f331','2026-01-21 13:00:35'),(27,11,'Playlist_a2e14f6e','2026-01-16 13:00:36'),(28,13,'Playlist_a2f06d17','2025-08-04 13:00:36'),(29,10,'Playlist_a2ffcab0','2026-03-29 13:00:36'),(30,5,'Playlist_a309f634','2026-09-03 13:00:36'),(31,20,'Playlist_a3141fea','2026-10-02 13:00:36'),(32,12,'Playlist_a32353ae','2026-01-29 13:00:36'),(33,10,'Playlist_a335612e','2025-02-18 13:00:36'),(34,3,'Playlist_a3489f1f','2025-03-30 13:00:36'),(35,17,'Playlist_a35b445d','2025-10-16 13:00:36'),(36,7,'Playlist_a36570e1','2025-03-30 13:00:36'),(37,5,'Playlist_a374cb91','2025-11-20 13:00:37'),(38,19,'Playlist_a37ef7de','2025-01-23 13:00:37'),(39,19,'Playlist_a3891ef1','2025-08-15 13:00:37'),(40,11,'Playlist_a39850e4','2025-08-11 13:00:37');
/*!40000 ALTER TABLE `playlist` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `playlist_contains`
--

DROP TABLE IF EXISTS `playlist_contains`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `playlist_contains` (
  `playlist_id` int unsigned NOT NULL,
  `song_id` int unsigned NOT NULL,
  PRIMARY KEY (`playlist_id`,`song_id`),
  KEY `Song_ID_idx` (`song_id`),
  CONSTRAINT `Playlist_ID` FOREIGN KEY (`playlist_id`) REFERENCES `playlist` (`playlist_id`) ON DELETE CASCADE,
  CONSTRAINT `Song_ID` FOREIGN KEY (`song_id`) REFERENCES `song` (`song_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `playlist_contains`
--

LOCK TABLES `playlist_contains` WRITE;
/*!40000 ALTER TABLE `playlist_contains` DISABLE KEYS */;
INSERT INTO `playlist_contains` VALUES (19,2),(33,2),(13,3),(28,3),(26,4),(35,4),(17,5),(13,6),(22,6),(28,6),(2,8),(12,8),(2,9),(18,9),(20,9),(27,9),(10,10),(2,11),(7,12),(13,12),(35,13),(40,13),(24,14),(26,14),(40,14),(6,16),(7,16),(26,16),(25,17),(21,18),(2,19),(30,19),(31,19),(32,19),(4,20),(27,20),(30,21),(13,22),(17,22),(14,23),(32,23),(7,24),(11,24),(30,24),(22,25),(15,26),(31,26),(36,26),(40,26),(2,27),(9,27),(15,27),(22,27),(35,27),(19,29),(35,29),(14,30),(20,30),(30,30),(34,30),(11,31),(25,31),(35,31),(25,32),(28,32),(39,32),(33,35),(36,35),(11,36),(34,37),(21,38),(13,39),(18,39),(20,39),(12,40),(10,41),(18,41),(23,43),(1,44),(35,44),(7,45),(28,45),(14,46),(1,47),(23,47),(22,48),(13,49),(8,50),(19,50),(13,51),(20,51),(11,52),(16,53),(7,54),(31,54),(16,55),(20,55),(27,55),(8,56),(14,56),(16,56),(20,57),(23,57),(38,57),(12,58),(28,58),(5,60),(37,60),(14,61),(15,61),(16,62),(20,62),(24,62),(39,62),(31,63),(39,63),(6,66),(10,66),(25,66),(28,66),(32,66),(38,66),(4,68),(7,68),(13,68),(14,68),(20,68),(32,68),(40,68),(15,69),(21,69),(1,72),(6,72),(32,72),(13,73),(18,73),(30,74),(12,76),(28,76),(40,77),(32,78),(37,78),(16,79),(17,79),(6,80),(31,80),(6,81),(15,81),(32,81),(40,81),(7,82),(10,83),(20,83),(39,83),(1,84),(2,85),(9,85),(24,85),(16,87),(17,88),(10,90),(18,90),(16,93),(21,93),(21,95),(20,96),(10,97),(11,97),(20,97),(21,97),(37,97),(18,98),(11,99),(14,99),(33,99),(11,100),(19,100),(26,100),(39,100),(18,101),(39,101),(15,103),(13,104),(29,104),(30,104),(7,105),(15,105),(28,105),(21,106),(17,107),(18,108),(19,108),(26,108),(4,109),(24,109),(25,109),(26,109),(40,109),(9,110),(15,110),(35,110),(3,112),(35,112),(19,113),(29,113),(39,114),(33,115),(25,116),(40,116),(5,117),(7,118),(8,118),(21,118),(35,119),(40,119),(3,120),(20,120),(32,121),(29,122),(25,123),(29,124),(2,125),(9,125),(10,125),(19,125),(29,125),(34,125),(23,126),(25,126),(33,126),(36,126),(11,127),(38,127),(19,128),(36,128),(39,129),(40,129),(8,130),(20,130),(38,130),(7,131),(14,131),(17,131),(31,131),(39,131),(13,132),(29,134),(18,135),(24,135),(20,137),(2,139),(23,140),(12,141),(36,141),(30,142),(3,143),(25,144),(30,145),(23,146),(30,146),(34,146),(34,147),(10,148),(4,149),(9,149),(16,150),(21,150);
/*!40000 ALTER TABLE `playlist_contains` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `solo_artist`
--

DROP TABLE IF EXISTS `solo_artist`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `solo_artist` (
  `artist_id` int unsigned NOT NULL,
  `name` varchar(45) NOT NULL,
  PRIMARY KEY (`artist_id`),
  UNIQUE KEY `name_UNIQUE` (`name`),
  CONSTRAINT `Solo_Artist` FOREIGN KEY (`artist_id`) REFERENCES `artist` (`artist_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `solo_artist`
--

LOCK TABLES `solo_artist` WRITE;
/*!40000 ALTER TABLE `solo_artist` DISABLE KEYS */;
INSERT INTO `solo_artist` VALUES (4,'Adele'),(28,'Beyoncé'),(6,'Billie Eilish'),(3,'Bruno Mars'),(35,'Chris Cornell'),(26,'David Bowie'),(9,'Dolly Parton'),(2,'Ed Sheeran'),(10,'Elton John'),(21,'Freddie Mercury'),(24,'George Harrison'),(33,'Gwen Stefani'),(29,'Harry Styles'),(34,'Hayley Williams'),(22,'John Lennon'),(40,'Justin Timberlake'),(8,'Kendrick Lamar'),(31,'Liam Gallagher'),(30,'Miley Cyrus'),(32,'Noel Gallagher'),(23,'Paul McCartney'),(38,'Peter Gabriel'),(39,'Phil Collins'),(7,'Post Malone'),(25,'Ringo Starr'),(37,'Stevie Nicks'),(27,'Sting'),(1,'Taylor Swift'),(5,'The Weeknd'),(36,'Thom Yorke');
/*!40000 ALTER TABLE `solo_artist` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `song`
--

DROP TABLE IF EXISTS `song`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `song` (
  `song_id` int unsigned NOT NULL AUTO_INCREMENT,
  `title` varchar(45) NOT NULL,
  `release` date NOT NULL,
  `genre` varchar(45) DEFAULT NULL,
  `duration` time NOT NULL,
  `url` varchar(90) DEFAULT NULL,
  `streams` int unsigned NOT NULL DEFAULT '0',
  `album_id` int unsigned NOT NULL,
  PRIMARY KEY (`song_id`),
  KEY `Album_ID_idx` (`album_id`),
  CONSTRAINT `Album_ID` FOREIGN KEY (`album_id`) REFERENCES `album` (`album_id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=151 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `song`
--

LOCK TABLES `song` WRITE;
/*!40000 ALTER TABLE `song` DISABLE KEYS */;
INSERT INTO `song` VALUES (1,'Welcome to New York','2014-10-27','Pop','00:03:32','https://www.youtube.com/results?search_query=Taylor+Swift+Welcome+to+New+York',0,1),(2,'Blank Space','2014-10-27','Pop','00:03:51','https://www.youtube.com/results?search_query=Taylor+Swift+Blank+Space',0,1),(3,'Style','2014-10-27','Pop','00:03:51','https://www.youtube.com/results?search_query=Taylor+Swift+Style',0,1),(4,'Out of the Woods','2014-10-27','Pop','00:03:55','https://www.youtube.com/results?search_query=Taylor+Swift+Out+of+the+Woods',0,1),(5,'Shake It Off','2014-10-27','Pop','00:03:39','https://www.youtube.com/results?search_query=Taylor+Swift+Shake+It+Off',0,1),(6,'Wildest Dreams','2014-10-27','Pop','00:03:40','https://www.youtube.com/results?search_query=Taylor+Swift+Wildest+Dreams',0,1),(7,'Eraser','2017-03-03','Pop','00:03:47','https://www.youtube.com/results?search_query=Ed+Sheeran+Eraser',0,2),(8,'Castle on the Hill','2017-03-03','Pop Rock','00:04:21','https://www.youtube.com/results?search_query=Ed+Sheeran+Castle+on+the+Hill',0,2),(9,'Dive','2017-03-03','Pop','00:03:58','https://www.youtube.com/results?search_query=Ed+Sheeran+Dive',0,2),(10,'Shape of You','2017-03-03','Pop','00:03:53','https://www.youtube.com/results?search_query=Ed+Sheeran+Shape+of+You',0,2),(11,'Perfect','2017-03-03','Pop','00:04:23','https://www.youtube.com/results?search_query=Ed+Sheeran+Perfect',0,2),(12,'Galway Girl','2017-03-03','Folk Pop','00:02:50','https://www.youtube.com/results?search_query=Ed+Sheeran+Galway+Girl',0,2),(13,'24K Magic','2016-11-18','Funk','00:03:46','https://www.youtube.com/results?search_query=Bruno+Mars+24K+Magic',0,3),(14,'Chunky','2016-11-18','R&B','00:03:06','https://www.youtube.com/results?search_query=Bruno+Mars+Chunky',0,3),(15,'Perm','2016-11-18','Funk','00:03:30','https://www.youtube.com/results?search_query=Bruno+Mars+Perm',0,3),(16,'Thats What I Like','2016-11-18','R&B','00:03:26','https://www.youtube.com/results?search_query=Bruno+Mars+Thats+What+I+Like',0,3),(17,'Versace on the Floor','2016-11-18','R&B','00:04:21','https://www.youtube.com/results?search_query=Bruno+Mars+Versace+on+the+Floor',0,3),(18,'Finesse','2016-11-18','New Jack Swing','00:03:10','https://www.youtube.com/results?search_query=Bruno+Mars+Finesse',0,3),(19,'Rolling in the Deep','2011-01-24','Soul','00:03:48','https://www.youtube.com/results?search_query=Adele+Rolling+in+the+Deep',0,4),(20,'Rumour Has It','2011-01-24','Pop','00:03:43','https://www.youtube.com/results?search_query=Adele+Rumour+Has+It',0,4),(21,'Turning Tables','2011-01-24','Soul','00:04:10','https://www.youtube.com/results?search_query=Adele+Turning+Tables',0,4),(22,'Dont You Remember','2011-01-24','Soul','00:04:03','https://www.youtube.com/results?search_query=Adele+Dont+You+Remember',0,4),(23,'Set Fire to the Rain','2011-01-24','Pop','00:04:02','https://www.youtube.com/results?search_query=Adele+Set+Fire+to+the+Rain',0,4),(24,'Someone Like You','2011-01-24','Soul','00:04:45','https://www.youtube.com/results?search_query=Adele+Someone+Like+You',0,4),(25,'Alone Again','2020-03-20','R&B','00:04:10','https://www.youtube.com/results?search_query=The+Weeknd+Alone+Again',0,5),(26,'Too Late','2020-03-20','R&B','00:03:59','https://www.youtube.com/results?search_query=The+Weeknd+Too+Late',0,5),(27,'Hardest to Love','2020-03-20','R&B','00:03:31','https://www.youtube.com/results?search_query=The+Weeknd+Hardest+to+Love',0,5),(28,'Scared to Live','2020-03-20','Pop','00:03:11','https://www.youtube.com/results?search_query=The+Weeknd+Scared+to+Live',0,5),(29,'Blinding Lights','2020-03-20','Synth Pop','00:03:20','https://www.youtube.com/results?search_query=The+Weeknd+Blinding+Lights',0,5),(30,'In Your Eyes','2020-03-20','Synth Pop','00:03:57','https://www.youtube.com/results?search_query=The+Weeknd+In+Your+Eyes',0,5),(31,'Bad Guy','2019-03-29','Electropop','00:03:14','https://www.youtube.com/results?search_query=Billie+Eilish+Bad+Guy',0,6),(32,'Xanny','2019-03-29','Electropop','00:04:03','https://www.youtube.com/results?search_query=Billie+Eilish+Xanny',0,6),(33,'You Should See Me in a Crown','2019-03-29','Electropop','00:03:00','https://www.youtube.com/results?search_query=Billie+Eilish+You+Should+See+Me+in+a+Crown',0,6),(34,'All the Good Girls Go to Hell','2019-03-29','Electropop','00:02:48','https://www.youtube.com/results?search_query=Billie+Eilish+All+the+Good+Girls+Go+to+Hell',0,6),(35,'Wish You Were Gay','2019-03-29','Pop','00:03:41','https://www.youtube.com/results?search_query=Billie+Eilish+Wish+You+Were+Gay',0,6),(36,'When the Partys Over','2019-03-29','Pop','00:03:16','https://www.youtube.com/results?search_query=Billie+Eilish+When+the+Partys+Over',0,6),(37,'Hollywoods Bleeding','2019-09-06','Hip Hop','00:02:36','https://www.youtube.com/results?search_query=Post+Malone+Hollywoods+Bleeding',0,7),(38,'Saint Tropez','2019-09-06','Hip Hop','00:02:30','https://www.youtube.com/results?search_query=Post+Malone+Saint+Tropez',0,7),(39,'Circles','2019-09-06','Pop Rock','00:03:35','https://www.youtube.com/results?search_query=Post+Malone+Circles',0,7),(40,'Die for Me','2019-09-06','Hip Hop','00:04:05','https://www.youtube.com/results?search_query=Post+Malone+Die+for+Me',0,7),(41,'Allergic','2019-09-06','Pop Rock','00:02:36','https://www.youtube.com/results?search_query=Post+Malone+Allergic',0,7),(42,'Sunflower','2019-09-06','Pop','00:02:38','https://www.youtube.com/results?search_query=Post+Malone+Sunflower',0,7),(43,'Blood','2017-04-14','Hip Hop','00:01:58','https://www.youtube.com/results?search_query=Kendrick+Lamar+BLOOD',0,8),(44,'DNA','2017-04-14','Hip Hop','00:03:05','https://www.youtube.com/results?search_query=Kendrick+Lamar+DNA',0,8),(45,'Yah','2017-04-14','Hip Hop','00:02:40','https://www.youtube.com/results?search_query=Kendrick+Lamar+YAH',0,8),(46,'Element','2017-04-14','Hip Hop','00:03:28','https://www.youtube.com/results?search_query=Kendrick+Lamar+ELEMENT',0,8),(47,'Feel','2017-04-14','Hip Hop','00:03:34','https://www.youtube.com/results?search_query=Kendrick+Lamar+FEEL',0,8),(48,'Loyalty','2017-04-14','Hip Hop','00:03:47','https://www.youtube.com/results?search_query=Kendrick+Lamar+LOYALTY',0,8),(49,'Jolene','1974-02-04','Country','00:02:42','https://www.youtube.com/results?search_query=Dolly+Parton+Jolene',0,9),(50,'When Someone Wants to Leave','1974-02-04','Country','00:02:04','https://www.youtube.com/results?search_query=Dolly+Parton+When+Someone+Wants+to+Leave',0,9),(51,'River of Happiness','1974-02-04','Country','00:02:18','https://www.youtube.com/results?search_query=Dolly+Parton+River+of+Happiness',0,9),(52,'Early Morning Breeze','1974-02-04','Country','00:02:48','https://www.youtube.com/results?search_query=Dolly+Parton+Early+Morning+Breeze',0,9),(53,'Highlight of the Night','1974-02-04','Country','00:03:12','https://www.youtube.com/results?search_query=Dolly+Parton+Highlight+of+the+Night',0,9),(54,'I Will Always Love You','1974-02-04','Country','00:02:55','https://www.youtube.com/results?search_query=Dolly+Parton+I+Will+Always+Love+You',0,9),(55,'Funeral for a Friend Love Lies Bleeding','1973-10-05','Rock','00:11:08','https://www.youtube.com/results?search_query=Elton+John+Funeral+for+a+Friend',0,10),(56,'Candle in the Wind','1973-10-05','Rock','00:03:50','https://www.youtube.com/results?search_query=Elton+John+Candle+in+the+Wind',0,10),(57,'Bennie and the Jets','1973-10-05','Glam Rock','00:05:23','https://www.youtube.com/results?search_query=Elton+John+Bennie+and+the+Jets',0,10),(58,'Goodbye Yellow Brick Road','1973-10-05','Pop Rock','00:03:14','https://www.youtube.com/results?search_query=Elton+John+Goodbye+Yellow+Brick+Road',0,10),(59,'This Song Has No Title','1973-10-05','Rock','00:02:23','https://www.youtube.com/results?search_query=Elton+John+This+Song+Has+No+Title',0,10),(60,'Grey Seal','1973-10-05','Rock','00:04:00','https://www.youtube.com/results?search_query=Elton+John+Grey+Seal',0,10),(61,'Come Together','1969-09-26','Rock','00:04:20','https://www.youtube.com/results?search_query=The+Beatles+Come+Together',0,11),(62,'Something','1969-09-26','Rock','00:03:03','https://www.youtube.com/results?search_query=The+Beatles+Something',0,11),(63,'Maxwells Silver Hammer','1969-09-26','Pop Rock','00:03:27','https://www.youtube.com/results?search_query=The+Beatles+Maxwells+Silver+Hammer',0,11),(64,'Oh Darling','1969-09-26','Rock','00:03:27','https://www.youtube.com/results?search_query=The+Beatles+Oh+Darling',0,11),(65,'Octopuss Garden','1969-09-26','Rock','00:02:51','https://www.youtube.com/results?search_query=The+Beatles+Octopuss+Garden',0,11),(66,'I Want You Shes So Heavy','1969-09-26','Rock','00:07:47','https://www.youtube.com/results?search_query=The+Beatles+I+Want+You',0,11),(67,'Death on Two Legs','1975-11-21','Hard Rock','00:03:43','https://www.youtube.com/results?search_query=Queen+Death+on+Two+Legs',0,12),(68,'Lazing on a Sunday Afternoon','1975-11-21','Rock','00:01:07','https://www.youtube.com/results?search_query=Queen+Lazing+on+a+Sunday+Afternoon',0,12),(69,'Im in Love with My Car','1975-11-21','Rock','00:03:05','https://www.youtube.com/results?search_query=Queen+Im+in+Love+with+My+Car',0,12),(70,'Youre My Best Friend','1975-11-21','Pop Rock','00:02:52','https://www.youtube.com/results?search_query=Queen+Youre+My+Best+Friend',0,12),(71,'39','1975-11-21','Folk Rock','00:03:30','https://www.youtube.com/results?search_query=Queen+39',0,12),(72,'Love of My Life','1975-11-21','Rock','00:03:39','https://www.youtube.com/results?search_query=Queen+Love+of+My+Life',0,12),(73,'Smells Like Teen Spirit','1991-09-24','Grunge','00:05:01','https://www.youtube.com/results?search_query=Nirvana+Smells+Like+Teen+Spirit',0,13),(74,'In Bloom','1991-09-24','Grunge','00:04:15','https://www.youtube.com/results?search_query=Nirvana+In+Bloom',0,13),(75,'Come as You Are','1991-09-24','Grunge','00:03:39','https://www.youtube.com/results?search_query=Nirvana+Come+as+You+Are',0,13),(76,'Breed','1991-09-24','Grunge','00:03:03','https://www.youtube.com/results?search_query=Nirvana+Breed',0,13),(77,'Lithium','1991-09-24','Grunge','00:04:17','https://www.youtube.com/results?search_query=Nirvana+Lithium',0,13),(78,'Polly','1991-09-24','Grunge','00:02:57','https://www.youtube.com/results?search_query=Nirvana+Polly',0,13),(79,'Second Hand News','1977-02-04','Rock','00:02:43','https://www.youtube.com/results?search_query=Fleetwood+Mac+Second+Hand+News',0,14),(80,'Dreams','1977-02-04','Soft Rock','00:04:17','https://www.youtube.com/results?search_query=Fleetwood+Mac+Dreams',0,14),(81,'Never Going Back Again','1977-02-04','Folk Rock','00:02:14','https://www.youtube.com/results?search_query=Fleetwood+Mac+Never+Going+Back+Again',0,14),(82,'Dont Stop','1977-02-04','Rock','00:03:11','https://www.youtube.com/results?search_query=Fleetwood+Mac+Dont+Stop',0,14),(83,'Go Your Own Way','1977-02-04','Rock','00:03:43','https://www.youtube.com/results?search_query=Fleetwood+Mac+Go+Your+Own+Way',0,14),(84,'Songbird','1977-02-04','Soft Rock','00:03:20','https://www.youtube.com/results?search_query=Fleetwood+Mac+Songbird',0,14),(85,'Politik','2002-08-26','Alternative Rock','00:05:18','https://www.youtube.com/results?search_query=Coldplay+Politik',0,15),(86,'In My Place','2002-08-26','Alternative Rock','00:03:48','https://www.youtube.com/results?search_query=Coldplay+In+My+Place',0,15),(87,'God Put a Smile Upon Your Face','2002-08-26','Alternative Rock','00:04:57','https://www.youtube.com/results?search_query=Coldplay+God+Put+a+Smile+Upon+Your+Face',0,15),(88,'The Scientist','2002-08-26','Alternative Rock','00:05:09','https://www.youtube.com/results?search_query=Coldplay+The+Scientist',0,15),(89,'Clocks','2002-08-26','Alternative Rock','00:05:07','https://www.youtube.com/results?search_query=Coldplay+Clocks',0,15),(90,'Daylight','2002-08-26','Alternative Rock','00:05:27','https://www.youtube.com/results?search_query=Coldplay+Daylight',0,15),(91,'Radioactive','2012-09-04','Alternative Rock','00:03:06','https://www.youtube.com/results?search_query=Imagine+Dragons+Radioactive',0,16),(92,'Tiptoe','2012-09-04','Alternative Rock','00:03:14','https://www.youtube.com/results?search_query=Imagine+Dragons+Tiptoe',0,16),(93,'Its Time','2012-09-04','Indie Rock','00:04:00','https://www.youtube.com/results?search_query=Imagine+Dragons+Its+Time',0,16),(94,'Demons','2012-09-04','Alternative Rock','00:02:57','https://www.youtube.com/results?search_query=Imagine+Dragons+Demons',0,16),(95,'On Top of the World','2012-09-04','Indie Pop','00:03:12','https://www.youtube.com/results?search_query=Imagine+Dragons+On+Top+of+the+World',0,16),(96,'Amsterdam','2012-09-04','Alternative Rock','00:04:01','https://www.youtube.com/results?search_query=Imagine+Dragons+Amsterdam',0,16),(97,'Harder to Breathe','2002-06-25','Pop Rock','00:02:53','https://www.youtube.com/results?search_query=Maroon+5+Harder+to+Breathe',0,17),(98,'This Love','2002-06-25','Pop Rock','00:03:26','https://www.youtube.com/results?search_query=Maroon+5+This+Love',0,17),(99,'Shiver','2002-06-25','Pop Rock','00:03:00','https://www.youtube.com/results?search_query=Maroon+5+Shiver',0,17),(100,'She Will Be Loved','2002-06-25','Pop Rock','00:04:17','https://www.youtube.com/results?search_query=Maroon+5+She+Will+Be+Loved',0,17),(101,'Tangled','2002-06-25','Pop Rock','00:03:18','https://www.youtube.com/results?search_query=Maroon+5+Tangled',0,17),(102,'The Sun','2002-06-25','Pop Rock','00:04:11','https://www.youtube.com/results?search_query=Maroon+5+The+Sun',0,17),(103,'American Idiot','2004-09-21','Punk Rock','00:02:54','https://www.youtube.com/results?search_query=Green+Day+American+Idiot',0,18),(104,'Jesus of Suburbia','2004-09-21','Punk Rock','00:09:08','https://www.youtube.com/results?search_query=Green+Day+Jesus+of+Suburbia',0,18),(105,'Holiday','2004-09-21','Punk Rock','00:03:52','https://www.youtube.com/results?search_query=Green+Day+Holiday',0,18),(106,'Boulevard of Broken Dreams','2004-09-21','Alternative Rock','00:04:20','https://www.youtube.com/results?search_query=Green+Day+Boulevard+of+Broken+Dreams',0,18),(107,'Are We the Waiting','2004-09-21','Punk Rock','00:02:42','https://www.youtube.com/results?search_query=Green+Day+Are+We+the+Waiting',0,18),(108,'St Jimmy','2004-09-21','Punk Rock','00:02:55','https://www.youtube.com/results?search_query=Green+Day+St+Jimmy',0,18),(109,'Papercut','2000-10-24','Nu Metal','00:03:05','https://www.youtube.com/results?search_query=Linkin+Park+Papercut',0,19),(110,'One Step Closer','2000-10-24','Nu Metal','00:02:36','https://www.youtube.com/results?search_query=Linkin+Park+One+Step+Closer',0,19),(111,'With You','2000-10-24','Nu Metal','00:03:23','https://www.youtube.com/results?search_query=Linkin+Park+With+You',0,19),(112,'Points of Authority','2000-10-24','Nu Metal','00:03:20','https://www.youtube.com/results?search_query=Linkin+Park+Points+of+Authority',0,19),(113,'Crawling','2000-10-24','Nu Metal','00:03:29','https://www.youtube.com/results?search_query=Linkin+Park+Crawling',0,19),(114,'Runaway','2000-10-24','Nu Metal','00:03:03','https://www.youtube.com/results?search_query=Linkin+Park+Runaway',0,19),(115,'Doll','1997-05-20','Alternative Rock','00:01:23','https://www.youtube.com/results?search_query=Foo+Fighters+Doll',0,20),(116,'Monkey Wrench','1997-05-20','Alternative Rock','00:03:51','https://www.youtube.com/results?search_query=Foo+Fighters+Monkey+Wrench',0,20),(117,'Hey Johnny Park','1997-05-20','Alternative Rock','00:04:08','https://www.youtube.com/results?search_query=Foo+Fighters+Hey+Johnny+Park',0,20),(118,'My Poor Brain','1997-05-20','Alternative Rock','00:03:33','https://www.youtube.com/results?search_query=Foo+Fighters+My+Poor+Brain',0,20),(119,'Wind Up','1997-05-20','Alternative Rock','00:02:32','https://www.youtube.com/results?search_query=Foo+Fighters+Wind+Up',0,20),(120,'Up in Arms','1997-05-20','Alternative Rock','00:02:15','https://www.youtube.com/results?search_query=Foo+Fighters+Up+in+Arms',0,20),(121,'Five Years','1972-06-16','Glam Rock','00:04:42','https://www.youtube.com/results?search_query=David+Bowie+Five+Years',0,21),(122,'Soul Love','1972-06-16','Glam Rock','00:03:33','https://www.youtube.com/results?search_query=David+Bowie+Soul+Love',0,21),(123,'Moonage Daydream','1972-06-16','Glam Rock','00:04:40','https://www.youtube.com/results?search_query=David+Bowie+Moonage+Daydream',0,21),(124,'Starman','1972-06-16','Glam Rock','00:04:16','https://www.youtube.com/results?search_query=David+Bowie+Starman',0,21),(125,'It Aint Easy','1972-06-16','Glam Rock','00:02:58','https://www.youtube.com/results?search_query=David+Bowie+It+Aint+Easy',0,21),(126,'Lady Stardust','1972-06-16','Glam Rock','00:03:20','https://www.youtube.com/results?search_query=David+Bowie+Lady+Stardust',0,21),(127,'Pray You Catch Me','2016-04-23','R&B','00:03:16','https://www.youtube.com/results?search_query=Beyonce+Pray+You+Catch+Me',0,22),(128,'Hold Up','2016-04-23','R&B','00:03:41','https://www.youtube.com/results?search_query=Beyonce+Hold+Up',0,22),(129,'Dont Hurt Yourself','2016-04-23','Rock','00:03:53','https://www.youtube.com/results?search_query=Beyonce+Dont+Hurt+Yourself',0,22),(130,'Sorry','2016-04-23','R&B','00:03:52','https://www.youtube.com/results?search_query=Beyonce+Sorry',0,22),(131,'6 Inch','2016-04-23','R&B','00:04:20','https://www.youtube.com/results?search_query=Beyonce+6+Inch',0,22),(132,'Daddy Lessons','2016-04-23','Country Pop','00:04:48','https://www.youtube.com/results?search_query=Beyonce+Daddy+Lessons',0,22),(133,'Golden','2019-12-13','Pop Rock','00:03:28','https://www.youtube.com/results?search_query=Harry+Styles+Golden',0,23),(134,'Watermelon Sugar','2019-12-13','Pop Rock','00:02:54','https://www.youtube.com/results?search_query=Harry+Styles+Watermelon+Sugar',0,23),(135,'Adore You','2019-12-13','Pop','00:03:27','https://www.youtube.com/results?search_query=Harry+Styles+Adore+You',0,23),(136,'Lights Up','2019-12-13','Pop','00:02:52','https://www.youtube.com/results?search_query=Harry+Styles+Lights+Up',0,23),(137,'Cherry','2019-12-13','Indie Pop','00:04:19','https://www.youtube.com/results?search_query=Harry+Styles+Cherry',0,23),(138,'Falling','2019-12-13','Pop','00:04:00','https://www.youtube.com/results?search_query=Harry+Styles+Falling',0,23),(139,'WTF Do I Know','2020-11-27','Rock','00:02:22','https://www.youtube.com/results?search_query=Miley+Cyrus+WTF+Do+I+Know',0,24),(140,'Plastic Hearts','2020-11-27','Rock','00:03:25','https://www.youtube.com/results?search_query=Miley+Cyrus+Plastic+Hearts',0,24),(141,'Angels Like You','2020-11-27','Pop Rock','00:03:16','https://www.youtube.com/results?search_query=Miley+Cyrus+Angels+Like+You',0,24),(142,'Prisoner','2020-11-27','Pop Rock','00:02:49','https://www.youtube.com/results?search_query=Miley+Cyrus+Prisoner',0,24),(143,'Gimme What I Want','2020-11-27','Rock','00:02:53','https://www.youtube.com/results?search_query=Miley+Cyrus+Gimme+What+I+Want',0,24),(144,'Midnight Sky','2020-11-27','Pop Rock','00:03:43','https://www.youtube.com/results?search_query=Miley+Cyrus+Midnight+Sky',0,24),(145,'What You Waiting For','2004-11-23','Dance Pop','00:03:41','https://www.youtube.com/results?search_query=Gwen+Stefani+What+You+Waiting+For',0,25),(146,'Rich Girl','2004-11-23','Dance Pop','00:03:56','https://www.youtube.com/results?search_query=Gwen+Stefani+Rich+Girl',0,25),(147,'Hollaback Girl','2004-11-23','Dance Pop','00:03:20','https://www.youtube.com/results?search_query=Gwen+Stefani+Hollaback+Girl',0,25),(148,'Cool','2004-11-23','Pop','00:03:09','https://www.youtube.com/results?search_query=Gwen+Stefani+Cool',0,25),(149,'Bubble Pop Electric','2004-11-23','Electropop','00:03:42','https://www.youtube.com/results?search_query=Gwen+Stefani+Bubble+Pop+Electric',0,25),(150,'Luxurious','2004-11-23','R&B','00:04:24','https://www.youtube.com/results?search_query=Gwen+Stefani+Luxurious',0,25);
/*!40000 ALTER TABLE `song` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `song_written_by`
--

DROP TABLE IF EXISTS `song_written_by`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `song_written_by` (
  `song_id` int unsigned NOT NULL,
  `writer_id` int unsigned NOT NULL,
  PRIMARY KEY (`song_id`,`writer_id`),
  KEY `Written_By_ID_idx` (`writer_id`),
  CONSTRAINT `Song_Written_ID` FOREIGN KEY (`song_id`) REFERENCES `song` (`song_id`) ON DELETE CASCADE,
  CONSTRAINT `Written_By_ID` FOREIGN KEY (`writer_id`) REFERENCES `writer` (`writer_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `song_written_by`
--

LOCK TABLES `song_written_by` WRITE;
/*!40000 ALTER TABLE `song_written_by` DISABLE KEYS */;
INSERT INTO `song_written_by` VALUES (1,1),(2,1),(3,1),(4,1),(5,1),(6,1),(2,2),(3,2),(5,2),(2,3),(3,3),(5,3),(7,4),(8,4),(9,4),(10,4),(11,4),(12,4),(133,4),(134,4),(135,4),(136,4),(137,4),(138,4),(7,5),(11,5),(12,5),(133,5),(134,5),(135,5),(136,5),(137,5),(138,5),(9,6),(10,6),(13,7),(14,7),(15,7),(16,7),(17,7),(18,7),(13,8),(14,8),(15,8),(16,8),(17,8),(18,8),(13,9),(16,9),(17,9),(19,10),(20,10),(21,10),(22,10),(23,10),(24,10),(19,11),(20,11),(23,11),(21,12),(24,12),(1,13),(19,13),(25,14),(26,14),(27,14),(28,14),(29,14),(30,14),(25,16),(26,16),(27,16),(28,16),(29,16),(30,16),(31,17),(32,17),(33,17),(34,17),(35,17),(36,17),(127,17),(128,17),(129,17),(130,17),(131,17),(132,17),(139,17),(140,17),(141,17),(142,17),(143,17),(144,17),(31,18),(32,18),(33,18),(34,18),(35,18),(36,18),(127,18),(128,18),(129,18),(130,18),(131,18),(132,18),(139,18),(140,18),(141,18),(142,18),(143,18),(144,18),(37,19),(38,19),(39,19),(40,19),(41,19),(42,19),(37,20),(38,20),(39,20),(40,20),(41,20),(42,20),(37,21),(43,22),(44,22),(45,22),(46,22),(47,22),(48,22),(43,23),(44,23),(45,23),(46,23),(47,23),(48,23),(49,24),(50,24),(51,24),(52,24),(53,24),(54,24),(56,24),(51,25),(55,25),(55,26),(57,27),(58,27),(59,27),(60,27),(61,27),(62,27),(57,28),(58,28),(59,28),(60,28),(61,28),(62,28),(63,29),(64,29),(65,29),(66,29),(63,30),(64,30),(65,30),(66,30),(67,31),(68,31),(69,31),(70,31),(71,31),(72,31),(107,31),(108,31),(109,31),(110,31),(111,31),(112,31),(113,31),(114,31),(67,32),(68,32),(69,32),(70,32),(71,32),(72,32),(107,32),(108,32),(109,32),(110,32),(111,32),(112,32),(113,32),(114,32),(73,35),(74,35),(75,35),(76,35),(77,35),(78,35),(115,35),(116,35),(117,35),(118,35),(119,35),(120,35),(121,35),(122,35),(123,35),(124,35),(125,35),(126,35),(79,36),(80,36),(81,36),(82,36),(83,36),(84,36),(115,36),(116,36),(117,36),(118,36),(119,36),(120,36),(121,36),(122,36),(123,36),(124,36),(125,36),(126,36),(79,37),(80,37),(81,37),(82,37),(83,37),(84,37),(85,39),(86,39),(87,39),(88,39),(89,39),(90,39),(145,39),(146,39),(147,39),(148,39),(149,39),(150,39),(85,40),(86,40),(87,40),(88,40),(89,40),(90,40),(145,40),(146,40),(147,40),(148,40),(149,40),(150,40),(85,41),(86,41),(87,41),(88,41),(89,41),(90,41),(85,42),(86,42),(87,42),(88,42),(89,42),(90,42),(91,43),(92,43),(93,43),(94,43),(95,43),(96,43),(91,44),(92,44),(93,44),(94,44),(95,44),(96,44),(91,45),(97,47),(98,47),(99,47),(100,47),(101,47),(102,47),(103,47),(104,47),(105,47),(106,47),(97,48),(98,48),(100,48),(101,48),(102,48),(103,48),(104,48),(105,48),(106,48),(99,49);
/*!40000 ALTER TABLE `song_written_by` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `stream`
--

DROP TABLE IF EXISTS `stream`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `stream` (
  `stream_id` int unsigned NOT NULL AUTO_INCREMENT,
  `user_id` int unsigned NOT NULL,
  `song_id` int unsigned NOT NULL,
  `time` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`stream_id`),
  KEY `Stream_User_idx` (`user_id`),
  KEY `Stream_Song_idx` (`song_id`),
  CONSTRAINT `Stream_Song` FOREIGN KEY (`song_id`) REFERENCES `song` (`song_id`) ON DELETE CASCADE,
  CONSTRAINT `Stream_User` FOREIGN KEY (`user_id`) REFERENCES `member` (`user_id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=307 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `stream`
--

LOCK TABLES `stream` WRITE;
/*!40000 ALTER TABLE `stream` DISABLE KEYS */;
INSERT INTO `stream` VALUES (1,21,129,'2025-06-13 04:24:32'),(2,20,115,'2024-11-19 20:28:42'),(4,15,5,'2026-10-09 04:25:58'),(5,15,107,'2025-08-26 09:41:03'),(7,21,148,'2026-11-02 00:31:21'),(8,2,10,'2025-06-10 06:09:09'),(9,7,86,'2026-10-23 09:40:11'),(10,5,6,'2026-01-13 07:02:05'),(11,19,81,'2025-01-16 23:52:44'),(12,19,20,'2026-11-04 09:38:08'),(13,13,2,'2025-04-27 10:43:20'),(14,5,18,'2025-01-14 10:43:21'),(15,4,53,'2025-07-25 04:11:46'),(16,16,103,'2025-03-08 06:42:14'),(17,17,67,'2026-07-30 02:37:52'),(18,21,51,'2026-04-21 07:50:15'),(19,14,146,'2026-10-31 07:23:12'),(20,2,28,'2026-06-23 07:21:13'),(21,12,31,'2025-09-26 07:44:05'),(22,13,105,'2026-03-19 06:30:23'),(23,7,80,'2026-04-09 02:01:12'),(24,21,104,'2025-12-20 13:48:49'),(25,16,1,'2026-06-09 03:11:10'),(26,21,74,'2025-11-25 07:25:56'),(27,5,39,'2026-05-23 01:52:44'),(28,3,27,'2026-01-12 15:17:03'),(29,10,60,'2026-03-27 16:31:05'),(30,6,44,'2026-02-09 15:29:55'),(31,7,81,'2026-07-16 09:43:18'),(32,13,77,'2026-04-16 03:31:31'),(33,3,36,'2026-09-16 22:57:42'),(34,21,2,'2025-02-22 03:18:50'),(35,16,31,'2026-07-10 07:04:41'),(36,13,54,'2025-01-03 12:13:16'),(37,7,58,'2026-09-23 08:56:29'),(38,13,144,'2025-02-13 15:26:34'),(39,17,93,'2026-03-10 00:05:26'),(40,12,75,'2024-11-07 03:30:35'),(41,12,81,'2025-03-15 16:49:04'),(42,6,123,'2025-06-08 11:47:11'),(43,2,26,'2026-07-02 14:24:51'),(44,14,95,'2025-06-16 19:03:08'),(45,14,34,'2025-04-15 14:44:45'),(46,11,85,'2025-10-26 12:04:29'),(47,16,38,'2024-11-18 08:22:40'),(48,9,103,'2025-08-07 09:52:52'),(49,19,8,'2026-04-21 07:21:22'),(50,12,51,'2025-03-12 11:11:24'),(51,19,118,'2025-07-14 09:26:20'),(52,9,119,'2026-08-09 02:00:56'),(53,2,64,'2025-01-05 15:06:26'),(54,4,76,'2024-12-27 17:31:08'),(55,19,3,'2025-12-14 01:14:31'),(56,15,134,'2025-07-23 07:38:31'),(57,3,57,'2026-02-12 00:05:10'),(58,2,41,'2025-05-04 23:00:05'),(59,10,61,'2026-04-21 00:33:09'),(60,10,148,'2026-02-11 13:13:40'),(61,5,24,'2025-02-26 20:05:28'),(62,7,10,'2025-08-16 17:52:06'),(63,16,100,'2024-12-01 19:21:19'),(64,5,120,'2025-10-11 11:05:37'),(65,20,34,'2025-07-22 11:01:01'),(66,3,66,'2026-08-16 23:48:45'),(67,4,2,'2026-02-24 12:15:07'),(68,6,27,'2025-04-10 21:25:31'),(69,12,8,'2026-02-08 15:23:45'),(70,2,22,'2026-04-01 23:11:56'),(71,3,44,'2025-04-08 17:55:14'),(72,5,49,'2024-12-09 00:34:18'),(73,6,26,'2024-12-19 19:11:57'),(74,17,123,'2026-04-03 23:07:37'),(75,3,30,'2026-06-12 15:24:26'),(76,10,99,'2024-12-12 23:01:14'),(77,7,45,'2026-01-19 13:09:20'),(78,4,129,'2026-08-23 19:37:39'),(79,20,134,'2026-04-06 06:30:07'),(80,19,31,'2025-09-15 17:50:54'),(81,12,61,'2025-08-30 22:17:55'),(82,17,139,'2025-03-04 00:08:14'),(83,2,93,'2024-12-03 09:40:37'),(84,9,83,'2026-05-20 05:46:05'),(85,5,91,'2025-10-17 10:57:50'),(86,13,59,'2025-05-11 19:04:20'),(87,4,125,'2026-06-27 00:49:11'),(88,13,75,'2026-04-15 06:42:46'),(89,3,56,'2025-12-14 03:07:11'),(90,14,84,'2026-07-26 17:04:38'),(91,14,86,'2026-10-19 01:41:35'),(92,4,132,'2026-09-02 10:58:36'),(93,20,134,'2026-03-23 18:08:12'),(94,16,117,'2026-01-13 07:28:24'),(95,14,57,'2026-11-04 09:21:26'),(96,19,44,'2026-08-11 01:10:02'),(97,12,8,'2026-02-11 02:51:04'),(98,2,31,'2026-10-13 01:02:18'),(99,6,32,'2025-08-05 08:52:22'),(100,6,19,'2026-07-29 05:24:15'),(101,21,29,'2025-01-04 13:42:12'),(102,19,146,'2025-07-24 04:43:42'),(103,19,30,'2025-09-12 15:43:03'),(104,12,65,'2025-12-01 07:28:09'),(105,9,46,'2025-08-16 12:56:04'),(106,2,145,'2026-05-13 01:55:10'),(107,20,27,'2025-04-15 21:27:45'),(108,13,31,'2025-06-19 05:38:00'),(109,20,109,'2026-07-19 20:43:31'),(110,3,120,'2026-06-12 05:49:40'),(111,13,85,'2024-12-16 18:01:01'),(112,13,114,'2024-11-29 03:23:32'),(113,20,55,'2025-02-27 16:49:02'),(114,15,143,'2026-04-18 19:18:45'),(115,16,94,'2026-07-13 02:38:37'),(116,9,26,'2026-07-11 15:35:50'),(117,15,137,'2025-11-25 03:21:05'),(118,19,126,'2025-12-13 01:23:45'),(119,6,80,'2026-10-08 08:12:42'),(120,5,21,'2025-01-01 22:42:58'),(121,21,102,'2025-09-23 14:22:19'),(122,5,83,'2025-05-05 02:53:51'),(123,13,22,'2026-10-15 06:49:17'),(124,10,41,'2024-12-04 22:41:29'),(125,10,129,'2025-01-30 15:21:36'),(126,2,104,'2025-09-20 18:03:18'),(127,4,37,'2026-08-06 16:25:04'),(128,14,98,'2025-06-08 09:57:26'),(129,12,107,'2024-11-10 02:20:15'),(130,20,70,'2026-02-23 16:17:14'),(131,19,46,'2026-10-07 23:50:34'),(132,20,92,'2025-07-23 18:33:10'),(133,21,106,'2026-03-10 08:12:50'),(134,6,25,'2025-01-31 15:07:37'),(135,3,26,'2025-11-25 18:40:16'),(136,4,15,'2024-12-22 15:53:21'),(137,2,5,'2024-11-17 16:17:32'),(138,21,140,'2026-03-19 01:33:09'),(139,14,3,'2025-05-03 23:51:48'),(140,5,27,'2025-06-30 15:03:10'),(141,3,82,'2025-09-15 01:18:03'),(142,12,36,'2026-03-09 02:12:19'),(143,14,28,'2024-11-15 00:30:21'),(144,12,78,'2024-12-29 20:19:24'),(145,17,123,'2026-03-25 18:33:23'),(146,21,132,'2025-09-09 15:27:03'),(147,11,18,'2025-03-06 09:59:25'),(148,11,131,'2026-09-25 09:57:07'),(149,3,101,'2024-12-28 12:35:51'),(150,9,74,'2025-09-18 21:54:45'),(151,15,30,'2026-08-23 03:27:49'),(152,20,115,'2025-03-05 22:09:43'),(153,12,19,'2024-12-08 13:59:45'),(154,19,26,'2025-05-17 08:27:33'),(155,17,44,'2026-11-01 08:14:37'),(156,3,83,'2025-10-01 13:07:25'),(157,13,96,'2025-09-03 09:05:07'),(158,4,72,'2026-10-04 17:44:45'),(159,9,134,'2025-08-27 09:20:56'),(160,9,79,'2026-01-04 12:59:06'),(161,9,142,'2026-04-29 01:33:01'),(162,19,1,'2025-10-19 06:28:29'),(163,9,72,'2025-04-28 01:39:16'),(164,16,17,'2025-05-06 12:43:53'),(165,20,131,'2026-01-28 09:03:59'),(166,10,56,'2025-11-20 16:44:38'),(167,11,139,'2025-02-14 03:17:16'),(168,20,25,'2024-12-19 19:23:06'),(169,17,141,'2025-04-18 12:55:25'),(170,7,130,'2025-09-10 15:17:51'),(171,12,43,'2026-08-15 03:08:25'),(172,13,41,'2026-01-12 19:00:03'),(173,4,3,'2026-01-21 05:06:53'),(174,21,12,'2025-09-30 14:43:31'),(175,2,117,'2026-06-22 04:18:51'),(176,16,35,'2026-09-27 20:19:12'),(177,2,61,'2026-07-29 09:45:08'),(178,4,149,'2026-02-12 06:33:07'),(179,5,4,'2025-12-20 06:07:20'),(180,16,2,'2026-06-30 12:07:52'),(181,3,6,'2026-08-09 17:14:48'),(182,7,121,'2025-03-13 21:31:35'),(183,11,114,'2025-09-07 17:52:49'),(184,17,131,'2026-08-15 13:19:45'),(185,17,66,'2026-05-04 19:20:27'),(186,10,123,'2026-07-27 02:31:21'),(187,19,100,'2026-05-29 16:55:10'),(188,20,32,'2025-06-17 04:00:58'),(189,20,98,'2025-11-16 05:04:45'),(190,14,85,'2026-10-14 05:27:06'),(191,4,125,'2026-04-12 01:13:00'),(192,3,43,'2025-03-04 14:50:34'),(193,21,52,'2026-06-28 15:35:13'),(194,3,139,'2025-09-06 20:40:38'),(195,7,38,'2025-07-22 03:49:59'),(196,2,7,'2025-02-12 07:00:01'),(197,13,61,'2025-07-18 12:25:01'),(198,12,89,'2025-08-04 20:00:42'),(199,3,54,'2025-10-31 22:54:36'),(200,10,82,'2025-11-08 13:27:19'),(201,20,142,'2024-12-30 11:05:43'),(202,12,63,'2025-11-11 01:29:12'),(203,7,135,'2026-02-17 10:03:36'),(204,12,99,'2026-05-06 06:29:53'),(205,16,88,'2026-02-18 14:21:42'),(206,11,52,'2025-07-28 21:09:47'),(207,17,124,'2026-06-01 06:45:53'),(208,11,130,'2024-11-15 07:21:46'),(209,11,42,'2026-11-01 14:21:17'),(210,4,110,'2025-05-04 17:30:34'),(211,2,63,'2026-11-03 18:20:07'),(212,16,102,'2025-03-19 11:50:52'),(213,20,136,'2026-07-21 21:38:29'),(214,13,33,'2025-09-03 06:35:14'),(215,10,131,'2025-01-18 22:16:32'),(216,20,23,'2025-01-08 09:38:28'),(217,21,99,'2025-07-11 04:19:15'),(218,16,91,'2026-07-25 21:01:23'),(219,11,122,'2026-02-20 17:54:50'),(220,17,149,'2026-01-31 22:34:01'),(221,4,106,'2025-03-21 00:12:13'),(222,17,80,'2025-04-10 18:18:17'),(223,11,109,'2025-03-31 01:13:13'),(224,17,83,'2025-05-13 18:01:01'),(225,14,72,'2025-09-23 10:19:14'),(226,16,80,'2025-07-23 07:15:55'),(227,5,126,'2026-02-21 21:21:10'),(228,16,106,'2025-07-04 18:10:06'),(229,12,110,'2024-11-20 11:41:50'),(230,20,77,'2026-06-23 14:23:58'),(231,12,41,'2026-04-10 22:08:30'),(232,16,105,'2025-04-02 05:38:03'),(233,20,142,'2024-11-06 18:22:03'),(234,5,128,'2026-05-20 22:09:44'),(235,6,11,'2025-11-29 20:28:28'),(236,11,100,'2026-10-21 16:38:28'),(237,20,82,'2024-11-26 13:28:14'),(238,12,76,'2026-10-09 19:53:50'),(239,7,98,'2025-07-13 04:21:56'),(240,16,111,'2025-09-24 23:54:10'),(241,21,99,'2025-06-07 22:43:05'),(242,12,94,'2026-02-03 15:33:11'),(243,6,52,'2024-11-12 01:57:05'),(244,2,1,'2026-10-29 17:37:16'),(245,21,117,'2024-12-17 01:51:13'),(246,21,82,'2026-09-02 23:48:42'),(247,20,129,'2025-12-11 20:52:09'),(248,5,28,'2025-09-02 03:56:56'),(249,12,52,'2025-03-23 00:55:59'),(250,20,142,'2024-12-08 00:29:28'),(251,9,111,'2025-12-25 15:25:07'),(252,14,68,'2025-07-21 17:01:41'),(253,10,10,'2024-11-27 08:08:38'),(254,21,116,'2026-09-22 00:55:22'),(255,9,16,'2025-07-29 22:29:01'),(256,12,75,'2026-09-19 17:22:52'),(257,5,19,'2024-12-26 03:14:39'),(258,21,99,'2025-08-12 09:07:04'),(259,20,81,'2026-08-07 00:53:50'),(260,16,33,'2026-06-04 05:14:43'),(261,7,12,'2025-11-10 02:53:36'),(262,7,7,'2025-06-05 03:11:08'),(263,7,107,'2026-01-26 07:28:50'),(264,20,119,'2025-03-31 14:38:56'),(265,14,73,'2026-01-05 10:06:19'),(266,11,81,'2025-07-07 11:07:34'),(267,2,37,'2024-12-27 15:43:18'),(268,14,140,'2026-06-01 21:55:53'),(269,4,41,'2026-10-11 12:31:35'),(270,2,36,'2025-01-25 03:02:04'),(271,19,131,'2026-07-28 03:08:25'),(272,15,123,'2024-12-26 03:55:56'),(273,19,31,'2025-07-31 16:23:15'),(274,6,9,'2026-01-13 01:01:23'),(275,17,32,'2026-02-28 07:09:36'),(276,14,48,'2026-01-26 16:06:02'),(277,4,110,'2025-07-04 01:20:30'),(278,11,38,'2026-09-03 06:21:47'),(279,17,50,'2025-04-17 15:44:19'),(280,4,140,'2025-06-26 04:19:33'),(281,17,147,'2025-12-09 11:26:58'),(282,17,47,'2025-03-19 14:11:49'),(283,21,60,'2024-11-30 22:39:52'),(284,21,115,'2026-09-09 02:17:51'),(285,7,111,'2026-06-23 04:38:05'),(286,19,117,'2025-07-27 23:05:15'),(287,11,46,'2024-12-31 13:53:41'),(288,11,28,'2025-10-05 08:48:45'),(289,16,55,'2026-01-08 01:01:47'),(290,19,66,'2026-03-18 07:36:56'),(291,3,62,'2026-05-25 11:02:36'),(292,14,138,'2026-03-13 19:44:52'),(293,13,1,'2025-04-02 00:58:58'),(294,2,61,'2024-11-19 10:44:46'),(295,19,55,'2025-03-05 18:45:44'),(296,16,29,'2026-05-06 12:09:29'),(297,5,92,'2025-12-16 02:14:09'),(298,20,4,'2025-06-05 15:12:51'),(299,10,16,'2025-07-09 14:39:25'),(300,9,130,'2025-04-05 11:05:34'),(301,10,85,'2025-11-28 07:43:30'),(302,21,26,'2026-10-24 01:22:37'),(303,10,18,'2025-07-14 23:27:14'),(304,9,127,'2025-01-27 12:01:34'),(305,2,119,'2026-08-14 05:00:32'),(306,2,90,'2026-07-20 17:27:04');
/*!40000 ALTER TABLE `stream` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `subscription`
--

DROP TABLE IF EXISTS `subscription`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `subscription` (
  `name` varchar(45) NOT NULL,
  `logins` tinyint(1) unsigned zerofill NOT NULL,
  PRIMARY KEY (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `subscription`
--

LOCK TABLES `subscription` WRITE;
/*!40000 ALTER TABLE `subscription` DISABLE KEYS */;
INSERT INTO `subscription` VALUES ('Single',1),('Triple',3);
/*!40000 ALTER TABLE `subscription` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user`
--

DROP TABLE IF EXISTS `user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user` (
  `user_id` int unsigned NOT NULL AUTO_INCREMENT,
  `email` varchar(45) NOT NULL,
  `name` varchar(45) NOT NULL,
  `address` varchar(45) NOT NULL,
  `phone#` bigint DEFAULT NULL,
  `username` varchar(45) NOT NULL,
  `password` varchar(45) NOT NULL,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=22 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user`
--

LOCK TABLES `user` WRITE;
/*!40000 ALTER TABLE `user` DISABLE KEYS */;
INSERT INTO `user` VALUES (1,'admin@example.com','admin','12 Falcon Lane',1234567890,'admin','admin'),(2,'james.miller@example.com','James Miller','124 Oak Street',3045550101,'jmiller','jmiller'),(3,'sarah.johnson@example.com','Sarah Johnson','52 Pine Avenue',3045550102,'sjohnson','sjohnson'),(4,'michael.brown@example.com','Michael Brown','831 Maple Road',3045550103,'mbrown','mbrown'),(5,'emily.davis@example.com','Emily Davis','19 Cedar Lane',3045550104,'edavis','edavis'),(6,'robert.wilson@example.com','Robert Wilson','442 Birch Drive',3045550105,'rwilson','rwilson'),(7,'olivia.moore@example.com','Olivia Moore','76 Elm Street',3045550106,'omoore','omoore'),(8,'william.taylor@example.com','William Taylor','203 Walnut Avenue',3045550107,'wtaylor','wtaylor'),(9,'ava.anderson@example.com','Ava Anderson','915 Cherry Road',3045550108,'aanderson','aanderson'),(10,'david.thomas@example.com','David Thomas','38 Spruce Lane',3045550109,'dthomas','dthomas'),(11,'sophia.jackson@example.com','Sophia Jackson','601 Willow Drive',3045550110,'sjackson','sjackson'),(12,'daniel.white@example.com','Daniel White','87 Aspen Street',3045550111,'dwhite','dwhite'),(13,'isabella.harris@example.com','Isabella Harris','321 Poplar Avenue',3045550112,'iharris','iharris'),(14,'matthew.martin@example.com','Matthew Martin','44 Magnolia Road',3045550113,'mmartin','mmartin'),(15,'mia.thompson@example.com','Mia Thompson','712 Cypress Lane',3045550114,'mthompson','mthompson'),(16,'joseph.garcia@example.com','Joseph Garcia','156 Redwood Drive',3045550115,'jgarcia','jgarcia'),(17,'charlotte.martinez@example.com','Charlotte Martinez','29 Dogwood Street',3045550116,'cmartinez','cmartinez'),(18,'andrew.robinson@example.com','Andrew Robinson','843 Sycamore Avenue',3045550117,'arobinson','arobinson'),(19,'amelia.clark@example.com','Amelia Clark','67 Chestnut Road',3045550118,'aclark','aclark'),(20,'christopher.lewis@example.com','Christopher Lewis','502 Ash Lane',3045550119,'clewis','clewis'),(21,'harper.walker@example.com','Harper Walker','118 Holly Drive',3045550120,'hwalker','hwalker');
/*!40000 ALTER TABLE `user` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `writer`
--

DROP TABLE IF EXISTS `writer`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `writer` (
  `writer_id` int unsigned NOT NULL AUTO_INCREMENT,
  `name` varchar(45) NOT NULL,
  PRIMARY KEY (`writer_id`)
) ENGINE=InnoDB AUTO_INCREMENT=51 DEFAULT CHARSET=utf8mb3;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `writer`
--

LOCK TABLES `writer` WRITE;
/*!40000 ALTER TABLE `writer` DISABLE KEYS */;
INSERT INTO `writer` VALUES (1,'Taylor Swift'),(2,'Max Martin'),(3,'Shellback'),(4,'Ed Sheeran'),(5,'Johnny McDaid'),(6,'Steve Mac'),(7,'Bruno Mars'),(8,'Philip Lawrence'),(9,'Christopher Brody Brown'),(10,'Adele'),(11,'Paul Epworth'),(12,'Dan Wilson'),(13,'Ryan Tedder'),(14,'The Weeknd'),(15,'Max Martin'),(16,'Oscar Holter'),(17,'Billie Eilish'),(18,'Finneas OConnell'),(19,'Post Malone'),(20,'Louis Bell'),(21,'Billy Walsh'),(22,'Kendrick Lamar'),(23,'Mike Will Made It'),(24,'Dolly Parton'),(25,'Elton John'),(26,'Bernie Taupin'),(27,'John Lennon'),(28,'Paul McCartney'),(29,'George Harrison'),(30,'Ringo Starr'),(31,'Freddie Mercury'),(32,'Brian May'),(33,'Roger Taylor'),(34,'John Deacon'),(35,'Kurt Cobain'),(36,'Stevie Nicks'),(37,'Lindsey Buckingham'),(38,'Christine McVie'),(39,'Chris Martin'),(40,'Jonny Buckland'),(41,'Guy Berryman'),(42,'Will Champion'),(43,'Dan Reynolds'),(44,'Wayne Sermon'),(45,'Ben McKee'),(46,'Daniel Platzman'),(47,'Adam Levine'),(48,'Jesse Carmichael'),(49,'James Valentine'),(50,'Mickey Madden');
/*!40000 ALTER TABLE `writer` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- 
-- Trigger to handle multiple user logins
-- 

DROP TRIGGER IF EXISTS member_login_limit;
DELIMITER $$
CREATE TRIGGER member_login_limit
BEFORE INSERT ON active_login
FOR EACH ROW
BEGIN
  DECLARE max_logins INT;
  DECLARE current_logins INT;

  SELECT s.logins INTO max_logins
  FROM member m
  JOIN subscription s ON s.name = m.plan
  WHERE m.user_id = NEW.user_id
  FOR UPDATE;

  IF max_logins IS NULL THEN
    SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT = 'Only members can have an active login.';
  END IF;

  -- Sessions older than 12 hours count as "expired"
  -- can't lock a member out forever if their app crashes
  SELECT COUNT(*) INTO current_logins
  FROM active_login
  WHERE user_id = NEW.user_id
    AND login_time > NOW() - INTERVAL 12 HOUR;

  IF current_logins >= max_logins THEN
    SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT = 'Login limit reached. Log out of another session first.';
  END IF;
END$$
DELIMITER ;
