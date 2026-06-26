/*
 Navicat Premium Data Transfer

 Source Server         : 127.0.0.1
 Source Server Type    : MySQL
 Source Server Version : 80019
 Source Host           : localhost:3306
 Source Schema         : server_login

 Target Server Type    : MySQL
 Target Server Version : 80019
 File Encoding         : 65001

 Date: 28/06/2020 01:43:54
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for login_account_privileges
-- ----------------------------
DROP TABLE IF EXISTS `login_account_privileges`;
CREATE TABLE `login_account_privileges`  (
  `id` int(0) NOT NULL,
  `account_id` int(0) NOT NULL,
  `day_duration` int(0) NOT NULL,
  `status` int(0) NOT NULL,
  `start_date` timestamp(0) NOT NULL,
  `end_date` timestamp(0) NOT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

SET FOREIGN_KEY_CHECKS = 1;
