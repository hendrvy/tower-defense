-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1:3307
-- Generation Time: Nov 23, 2025 at 12:25 PM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `tower_defense_db`
--

-- --------------------------------------------------------

--
-- Table structure for table `save_slots`
--

CREATE TABLE `save_slots` (
  `slot_id` int(11) NOT NULL,
  `level` int(11) DEFAULT NULL,
  `gold` int(11) DEFAULT NULL,
  `save_date` datetime DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `save_slots`
--

INSERT INTO `save_slots` (`slot_id`, `level`, `gold`, `save_date`) VALUES
(1, 3, 0, '2025-11-23 17:15:26');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `save_slots`
--
ALTER TABLE `save_slots`
  ADD PRIMARY KEY (`slot_id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
