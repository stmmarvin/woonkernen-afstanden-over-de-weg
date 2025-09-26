-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1:3306
-- Generation Time: Sep 26, 2025 at 02:35 PM
-- Server version: 9.1.0
-- PHP Version: 8.3.14

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `your_schema`
--

-- --------------------------------------------------------

--
-- Table structure for table `afstanden_woonkernen`
--

DROP TABLE IF EXISTS `afstanden_woonkernen`;
CREATE TABLE IF NOT EXISTS `afstanden_woonkernen` (
  `id` int UNSIGNED NOT NULL AUTO_INCREMENT,
  `Van_Postcode` varchar(10) NOT NULL,
  `Naar_Postcode` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `Afstand_Km` double UNSIGNED NOT NULL,
  PRIMARY KEY (`id`),
  KEY `Naar_Woonkern` (`Naar_Postcode`)
) ENGINE=MyISAM AUTO_INCREMENT=480097 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
