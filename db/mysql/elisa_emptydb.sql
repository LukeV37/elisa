-- MySQL dump 10.14  Distrib 5.5.64-MariaDB, for Linux (x86_64)
--
-- Host: localhost    Database: elisa_example
-- ------------------------------------------------------
-- Server version	5.5.64-MariaDB

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `d_attach4message`
--

DROP TABLE IF EXISTS `d_attach4message`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `d_attach4message` (
  `attach_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `message_id` int(10) unsigned DEFAULT NULL,
  `logbook_id` int(10) unsigned DEFAULT NULL,
  `filename` varchar(1024) DEFAULT NULL,
  `content` blob,
  PRIMARY KEY (`attach_id`),
  KEY `message_id` (`message_id`),
  KEY `logbook_id` (`logbook_id`)
) ENGINE=MyISAM AUTO_INCREMENT=15 DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `d_attach4message`
--

LOCK TABLES `d_attach4message` WRITE;
/*!40000 ALTER TABLE `d_attach4message` DISABLE KEYS */;
/*!40000 ALTER TABLE `d_attach4message` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `d_messages`
--

DROP TABLE IF EXISTS `d_messages`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `d_messages` (
  `logbook_id` bigint(20) DEFAULT NULL,
  `message_id` bigint(20) DEFAULT NULL,
  `date_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `mt` bigint(20) DEFAULT NULL,
  `author` varchar(500) DEFAULT NULL,
  `username` varchar(100) DEFAULT NULL,
  `subject` varchar(2056) DEFAULT NULL,
  `has_replies` bigint(20) DEFAULT NULL,
  `reply_to` bigint(20) DEFAULT NULL,
  `thread_head` bigint(20) DEFAULT NULL,
  `has_attachments` bigint(20) DEFAULT NULL,
  `status` varchar(50) DEFAULT NULL,
  `host_ip` varchar(50) DEFAULT NULL,
  `body` text,
  KEY `thread_head` (`thread_head`),
  KEY `reply_to` (`reply_to`),
  KEY `logbook_id` (`logbook_id`),
  KEY `mt` (`mt`)
) ENGINE=MyISAM DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `d_messages`
--

LOCK TABLES `d_messages` WRITE;
/*!40000 ALTER TABLE `d_messages` DISABLE KEYS */;
/*!40000 ALTER TABLE `d_messages` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `d_option4message`
--

DROP TABLE IF EXISTS `d_option4message`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `d_option4message` (
  `message_id` int(10) unsigned DEFAULT NULL,
  `logbook_id` int(10) unsigned DEFAULT NULL,
  `option_id` int(10) unsigned DEFAULT NULL,
  `option_value` varchar(2056) DEFAULT NULL,
  KEY `message_id` (`message_id`),
  KEY `logbook_id` (`logbook_id`),
  KEY `option_id` (`option_id`)
) ENGINE=MyISAM DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `d_option4message`
--

LOCK TABLES `d_option4message` WRITE;
/*!40000 ALTER TABLE `d_option4message` DISABLE KEYS */;
/*!40000 ALTER TABLE `d_option4message` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `d_sa4message`
--

DROP TABLE IF EXISTS `d_sa4message`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `d_sa4message` (
  `message_id` int(10) unsigned DEFAULT NULL,
  `logbook_id` int(10) unsigned DEFAULT NULL,
  `sa_id` int(10) unsigned DEFAULT NULL,
  KEY `message_id` (`message_id`),
  KEY `logbook_id` (`logbook_id`),
  KEY `sa_id` (`sa_id`)
) ENGINE=MyISAM DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `d_sa4message`
--

LOCK TABLES `d_sa4message` WRITE;
/*!40000 ALTER TABLE `d_sa4message` DISABLE KEYS */;
/*!40000 ALTER TABLE `d_sa4message` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `logbook`
--

DROP TABLE IF EXISTS `logbook`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `logbook` (
  `logbookname` varchar(50) NOT NULL,
  `logbookid` int(10) unsigned NOT NULL,
  `last_id` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`logbookid`),
  KEY `last_id` (`last_id`)
) ENGINE=MyISAM DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `logbook`
--

LOCK TABLES `logbook` WRITE;
/*!40000 ALTER TABLE `logbook` DISABLE KEYS */;
INSERT INTO `logbook` VALUES ('TEST',200,20),('TEST_A',300,2);
/*!40000 ALTER TABLE `logbook` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `logbook2mt`
--

DROP TABLE IF EXISTS `logbook2mt`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `logbook2mt` (
  `logbookid` int(10) unsigned DEFAULT NULL,
  `mt_id` int(10) unsigned DEFAULT NULL,
  KEY `logbookid` (`logbookid`),
  KEY `mt_id` (`mt_id`)
) ENGINE=MyISAM DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `logbook2mt`
--

LOCK TABLES `logbook2mt` WRITE;
/*!40000 ALTER TABLE `logbook2mt` DISABLE KEYS */;
/*!40000 ALTER TABLE `logbook2mt` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Temporary table structure for view `logbook2mt_view`
--

DROP TABLE IF EXISTS `logbook2mt_view`;
/*!50001 DROP VIEW IF EXISTS `logbook2mt_view`*/;
SET @saved_cs_client     = @@character_set_client;
SET character_set_client = utf8;
/*!50001 CREATE TABLE `logbook2mt_view` (
  `LOGBOOKID` tinyint NOT NULL,
  `MT_ID` tinyint NOT NULL,
  `LOGBOOKNAME` tinyint NOT NULL,
  `MT_NAME` tinyint NOT NULL
) ENGINE=MyISAM */;
SET character_set_client = @saved_cs_client;

--
-- Table structure for table `logbook2sa`
--

DROP TABLE IF EXISTS `logbook2sa`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `logbook2sa` (
  `logbookid` int(10) unsigned DEFAULT NULL,
  `sa_id` int(10) unsigned DEFAULT NULL,
  KEY `logbookid` (`logbookid`),
  KEY `sa_id` (`sa_id`)
) ENGINE=MyISAM DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `logbook2sa`
--

LOCK TABLES `logbook2sa` WRITE;
/*!40000 ALTER TABLE `logbook2sa` DISABLE KEYS */;
/*!40000 ALTER TABLE `logbook2sa` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Temporary table structure for view `logbook2sa_view`
--

DROP TABLE IF EXISTS `logbook2sa_view`;
/*!50001 DROP VIEW IF EXISTS `logbook2sa_view`*/;
SET @saved_cs_client     = @@character_set_client;
SET character_set_client = utf8;
/*!50001 CREATE TABLE `logbook2sa_view` (
  `LOGBOOKID` tinyint NOT NULL,
  `SA_ID` tinyint NOT NULL,
  `LOGBOOKNAME` tinyint NOT NULL,
  `SA_NAME` tinyint NOT NULL
) ENGINE=MyISAM */;
SET character_set_client = @saved_cs_client;

--
-- Table structure for table `message_type`
--

DROP TABLE IF EXISTS `message_type`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `message_type` (
  `id` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `mt_name` varchar(50) NOT NULL,
  `email` varchar(2056) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=MyISAM AUTO_INCREMENT=24 DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `message_type`
--

LOCK TABLES `message_type` WRITE;
/*!40000 ALTER TABLE `message_type` DISABLE KEYS */;
/*!40000 ALTER TABLE `message_type` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `mt2options`
--

DROP TABLE IF EXISTS `mt2options`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `mt2options` (
  `opt_id` bigint(6) DEFAULT NULL,
  `mt_id` bigint(6) DEFAULT NULL,
  KEY `opt_id` (`opt_id`),
  KEY `mt_id` (`mt_id`)
) ENGINE=MyISAM DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `mt2options`
--

LOCK TABLES `mt2options` WRITE;
/*!40000 ALTER TABLE `mt2options` DISABLE KEYS */;
/*!40000 ALTER TABLE `mt2options` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Temporary table structure for view `mt2options_view`
--

DROP TABLE IF EXISTS `mt2options_view`;
/*!50001 DROP VIEW IF EXISTS `mt2options_view`*/;
SET @saved_cs_client     = @@character_set_client;
SET character_set_client = utf8;
/*!50001 CREATE TABLE `mt2options_view` (
  `MT_ID` tinyint NOT NULL,
  `OPT_ID` tinyint NOT NULL,
  `MT_NAME` tinyint NOT NULL,
  `OPT_NAME` tinyint NOT NULL
) ENGINE=MyISAM */;
SET character_set_client = @saved_cs_client;

--
-- Table structure for table `mt2sa`
--

DROP TABLE IF EXISTS `mt2sa`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `mt2sa` (
  `sa_id` int(10) unsigned DEFAULT NULL,
  `mt_id` int(10) unsigned DEFAULT NULL,
  KEY `sa_id` (`sa_id`),
  KEY `mt_id` (`mt_id`)
) ENGINE=MyISAM DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `mt2sa`
--

LOCK TABLES `mt2sa` WRITE;
/*!40000 ALTER TABLE `mt2sa` DISABLE KEYS */;
/*!40000 ALTER TABLE `mt2sa` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Temporary table structure for view `mt2sa_view`
--

DROP TABLE IF EXISTS `mt2sa_view`;
/*!50001 DROP VIEW IF EXISTS `mt2sa_view`*/;
SET @saved_cs_client     = @@character_set_client;
SET character_set_client = utf8;
/*!50001 CREATE TABLE `mt2sa_view` (
  `MT_ID` tinyint NOT NULL,
  `SA_ID` tinyint NOT NULL,
  `MT_NAME` tinyint NOT NULL,
  `SA_NAME` tinyint NOT NULL
) ENGINE=MyISAM */;
SET character_set_client = @saved_cs_client;

--
-- Table structure for table `options`
--

DROP TABLE IF EXISTS `options`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `options` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `opt_name` varchar(50) DEFAULT NULL,
  `opt_level` varchar(10) DEFAULT NULL,
  `opt_type` varchar(20) DEFAULT NULL,
  `opt_values` varchar(2056) DEFAULT NULL,
  `option_parent_id` bigint(20) DEFAULT NULL,
  `opt_default_value` varchar(2056) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `option_parent_id` (`option_parent_id`)
) ENGINE=MyISAM AUTO_INCREMENT=12 DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `options`
--

LOCK TABLES `options` WRITE;
/*!40000 ALTER TABLE `options` DISABLE KEYS */;
/*!40000 ALTER TABLE `options` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `preset_option`
--

DROP TABLE IF EXISTS `preset_option`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `preset_option` (
  `option_id` bigint(22) NOT NULL,
  `preset_text` varchar(2056) DEFAULT NULL,
  `preset_subject` varchar(500) DEFAULT NULL,
  `preset_email` varchar(2056) DEFAULT NULL,
  `preset_suboption` varchar(2056) DEFAULT NULL,
  KEY `option_id` (`option_id`)
) ENGINE=MyISAM DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `preset_option`
--

LOCK TABLES `preset_option` WRITE;
/*!40000 ALTER TABLE `preset_option` DISABLE KEYS */;
/*!40000 ALTER TABLE `preset_option` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `preset_option2sa`
--

DROP TABLE IF EXISTS `preset_option2sa`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `preset_option2sa` (
  `sa_id` bigint(6) DEFAULT NULL,
  `opt_id` bigint(6) DEFAULT NULL,
  KEY `sa_id` (`sa_id`),
  KEY `opt_id` (`opt_id`)
) ENGINE=MyISAM DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `preset_option2sa`
--

LOCK TABLES `preset_option2sa` WRITE;
/*!40000 ALTER TABLE `preset_option2sa` DISABLE KEYS */;
/*!40000 ALTER TABLE `preset_option2sa` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Temporary table structure for view `preset_option2sa_view`
--

DROP TABLE IF EXISTS `preset_option2sa_view`;
/*!50001 DROP VIEW IF EXISTS `preset_option2sa_view`*/;
SET @saved_cs_client     = @@character_set_client;
SET character_set_client = utf8;
/*!50001 CREATE TABLE `preset_option2sa_view` (
  `OPT_ID` tinyint NOT NULL,
  `SA_ID` tinyint NOT NULL,
  `OPT_NAME` tinyint NOT NULL,
  `SA_NAME` tinyint NOT NULL
) ENGINE=MyISAM */;
SET character_set_client = @saved_cs_client;

--
-- Table structure for table `system_affected`
--

DROP TABLE IF EXISTS `system_affected`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `system_affected` (
  `id` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `sa_name` varchar(50) NOT NULL,
  `email` varchar(2056) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=MyISAM AUTO_INCREMENT=48 DEFAULT CHARSET=latin1;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `system_affected`
--

LOCK TABLES `system_affected` WRITE;
/*!40000 ALTER TABLE `system_affected` DISABLE KEYS */;
/*!40000 ALTER TABLE `system_affected` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Final view structure for view `logbook2mt_view`
--

/*!50001 DROP TABLE IF EXISTS `logbook2mt_view`*/;
/*!50001 DROP VIEW IF EXISTS `logbook2mt_view`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = latin1 */;
/*!50001 SET character_set_results     = latin1 */;
/*!50001 SET collation_connection      = latin1_swedish_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`elisa_config`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `logbook2mt_view` AS select `logbook2mt`.`logbookid` AS `LOGBOOKID`,`logbook2mt`.`mt_id` AS `MT_ID`,`logbook`.`logbookname` AS `LOGBOOKNAME`,`message_type`.`mt_name` AS `MT_NAME` from ((`logbook2mt` join `logbook`) join `message_type`) where ((`logbook2mt`.`logbookid` = `logbook`.`logbookid`) and (`logbook2mt`.`mt_id` = `message_type`.`id`)) */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;

--
-- Final view structure for view `logbook2sa_view`
--

/*!50001 DROP TABLE IF EXISTS `logbook2sa_view`*/;
/*!50001 DROP VIEW IF EXISTS `logbook2sa_view`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = latin1 */;
/*!50001 SET character_set_results     = latin1 */;
/*!50001 SET collation_connection      = latin1_swedish_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`elisa_config`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `logbook2sa_view` AS select `logbook2sa`.`logbookid` AS `LOGBOOKID`,`logbook2sa`.`sa_id` AS `SA_ID`,`logbook`.`logbookname` AS `LOGBOOKNAME`,`system_affected`.`sa_name` AS `SA_NAME` from ((`logbook2sa` join `logbook`) join `system_affected`) where ((`logbook2sa`.`logbookid` = `logbook`.`logbookid`) and (`logbook2sa`.`sa_id` = `system_affected`.`id`)) */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;

--
-- Final view structure for view `mt2options_view`
--

/*!50001 DROP TABLE IF EXISTS `mt2options_view`*/;
/*!50001 DROP VIEW IF EXISTS `mt2options_view`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = latin1 */;
/*!50001 SET character_set_results     = latin1 */;
/*!50001 SET collation_connection      = latin1_swedish_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`elisa_config`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `mt2options_view` AS select `mt2options`.`mt_id` AS `MT_ID`,`mt2options`.`opt_id` AS `OPT_ID`,`message_type`.`mt_name` AS `MT_NAME`,`options`.`opt_name` AS `OPT_NAME` from ((`mt2options` join `message_type`) join `options`) where ((`mt2options`.`mt_id` = `message_type`.`id`) and (`mt2options`.`opt_id` = `options`.`id`)) */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;

--
-- Final view structure for view `mt2sa_view`
--

/*!50001 DROP TABLE IF EXISTS `mt2sa_view`*/;
/*!50001 DROP VIEW IF EXISTS `mt2sa_view`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = latin1 */;
/*!50001 SET character_set_results     = latin1 */;
/*!50001 SET collation_connection      = latin1_swedish_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`elisa_config`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `mt2sa_view` AS select `mt2sa`.`mt_id` AS `MT_ID`,`mt2sa`.`sa_id` AS `SA_ID`,`message_type`.`mt_name` AS `MT_NAME`,`system_affected`.`sa_name` AS `SA_NAME` from ((`mt2sa` join `message_type`) join `system_affected`) where ((`mt2sa`.`mt_id` = `message_type`.`id`) and (`mt2sa`.`sa_id` = `system_affected`.`id`)) */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;

--
-- Final view structure for view `preset_option2sa_view`
--

/*!50001 DROP TABLE IF EXISTS `preset_option2sa_view`*/;
/*!50001 DROP VIEW IF EXISTS `preset_option2sa_view`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = latin1 */;
/*!50001 SET character_set_results     = latin1 */;
/*!50001 SET collation_connection      = latin1_swedish_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`elisa_config`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `preset_option2sa_view` AS select `preset_option2sa`.`opt_id` AS `OPT_ID`,`preset_option2sa`.`sa_id` AS `SA_ID`,`options`.`opt_name` AS `OPT_NAME`,`system_affected`.`sa_name` AS `SA_NAME` from ((`preset_option2sa` join `options`) join `system_affected`) where ((`preset_option2sa`.`opt_id` = `options`.`id`) and (`preset_option2sa`.`sa_id` = `system_affected`.`id`)) */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2019-10-08 17:31:30
