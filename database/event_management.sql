-- phpMyAdmin SQL Dump
-- version 5.2.3
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1:3306
-- Generation Time: Dec 02, 2026 at 12:29 AM
-- Server version: 8.4.7
-- PHP Version: 8.3.28

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `event_management`
--

-- --------------------------------------------------------

--
-- Table structure for table `attendee`
--

DROP TABLE IF EXISTS `attendee`;
CREATE TABLE IF NOT EXISTS `attendee` (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `email` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `eventid` int NOT NULL,
  `priority` varchar(7) COLLATE utf8mb4_unicode_ci NOT NULL,
  `status` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'Registered',
  `checkedin` varchar(3) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'No',
  `rating` int NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `eventid` (`eventid`)
) ENGINE=MyISAM AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `attendee`
--

INSERT INTO `attendee` (`id`, `name`, `email`, `eventid`, `priority`, `status`, `checkedin`, `rating`) VALUES
(7, 'Juan', 'Juan@email.com', 2, 'VIP', 'Registered', 'Yes', 5),
(2, 'Romnick', 'Romnick@email.com', 7, 'Regular', 'Registered', 'Yes', 3),
(3, 'Noel', 'Noel@email.com', 7, 'Regular', 'Registered', 'No', 0);

-- --------------------------------------------------------

--
-- Table structure for table `evt`
--

DROP TABLE IF EXISTS `evt`;
CREATE TABLE IF NOT EXISTS `evt` (
  `eventId` int NOT NULL AUTO_INCREMENT,
  `Id` int NOT NULL DEFAULT '0',
  `Name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `date` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `Category` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `Attendees` int NOT NULL,
  `Waiting` int NOT NULL DEFAULT '0',
  `Capacity` int NOT NULL DEFAULT '0',
  `Email` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '',
  `Priority` varchar(7) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '',
  PRIMARY KEY (`eventId`)
) ENGINE=MyISAM AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `evt`
--

INSERT INTO `evt` (`eventId`, `Id`, `Name`, `date`, `Category`, `Attendees`, `Waiting`, `Capacity`, `Email`, `Priority`) VALUES
(2, 0, 'abc', '22-10-2026', 'test', 10, 0, 0, '', ''),
(7, 0, 'BBBB', '19-12-2026', 'EWANQ', 2, 0, 0, '', '');

-- --------------------------------------------------------

--
-- Table structure for table `login`
--

DROP TABLE IF EXISTS `login`;
CREATE TABLE IF NOT EXISTS `login` (
  `Id` int NOT NULL AUTO_INCREMENT,
  `Username` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `Password` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`Id`)
) ENGINE=MyISAM AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `login`
--

INSERT INTO `login` (`Id`, `Username`, `Password`) VALUES
(1, 'admin', 'admin123');
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
