/*
 Navicat Premium Data Transfer

 Source Server         : 93.84.84.246
 Source Server Type    : MySQL
 Source Server Version : 80021
 Source Host           : 93.84.84.246:3309
 Source Schema         : cataclysm.game

 Target Server Type    : MySQL
 Target Server Version : 80021
 File Encoding         : 65001

 Date: 14/09/2020 01:07:32
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for abyss_rank
-- ----------------------------
DROP TABLE IF EXISTS `abyss_rank`;
CREATE TABLE `abyss_rank`  (
  `player_id` int NOT NULL,
  `daily_ap` int NOT NULL,
  `weekly_ap` int NOT NULL,
  `ap` int NOT NULL,
  `rank` int NOT NULL DEFAULT 1,
  `top_ranking` int NOT NULL,
  `daily_kill` int NOT NULL,
  `weekly_kill` int NOT NULL,
  `all_kill` int NOT NULL DEFAULT 0,
  `max_rank` int NOT NULL DEFAULT 1,
  `last_kill` int NOT NULL,
  `last_ap` int NOT NULL,
  `last_update` decimal(20, 0) NOT NULL,
  `rank_pos` int NOT NULL DEFAULT 0,
  `old_rank_pos` int NOT NULL DEFAULT 0,
  `rank_ap` int NOT NULL DEFAULT 0,
  `daily_gp` int NOT NULL DEFAULT 0,
  `weekly_gp` int NOT NULL DEFAULT 0,
  `gp` int NOT NULL DEFAULT 0,
  `last_gp` int NOT NULL DEFAULT 0,
  PRIMARY KEY (`player_id`) USING BTREE,
  CONSTRAINT `abyss_rank_ibfk_1` FOREIGN KEY (`player_id`) REFERENCES `players` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for account_event_cooldowns
-- ----------------------------
DROP TABLE IF EXISTS `account_event_cooldowns`;
CREATE TABLE `account_event_cooldowns`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `account_id` int NOT NULL,
  `event_id` int NOT NULL,
  `reuse_time` bigint NOT NULL,
  `enter_сount` int NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for account_passports
-- ----------------------------
DROP TABLE IF EXISTS `account_passports`;
CREATE TABLE `account_passports`  (
  `account_id` int NOT NULL,
  `passportid` int NOT NULL,
  `rewarded` int NOT NULL,
  `arrive_date` timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`account_id`, `passportid`, `arrive_date`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for account_stamps
-- ----------------------------
DROP TABLE IF EXISTS `account_stamps`;
CREATE TABLE `account_stamps`  (
  `account_id` int NOT NULL,
  `stamps` tinyint NOT NULL DEFAULT 0,
  `last_stamp` timestamp(0) NULL DEFAULT NULL,
  PRIMARY KEY (`account_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for account_vars
-- ----------------------------
DROP TABLE IF EXISTS `account_vars`;
CREATE TABLE `account_vars`  (
  `account_id` int NOT NULL,
  `param` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `value` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `time` varchar(200) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  PRIMARY KEY (`account_id`, `param`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for achievements
-- ----------------------------
DROP TABLE IF EXISTS `achievements`;
CREATE TABLE `achievements`  (
  `id` int NOT NULL,
  `name_ru` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `name_en` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `desc_ru` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `desc_en` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `achievement_max_var` int NOT NULL,
  `points` int NOT NULL,
  `category` tinyint NOT NULL,
  `class` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `fraction` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `deleted` tinyint(1) NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for achievements_categories
-- ----------------------------
DROP TABLE IF EXISTS `achievements_categories`;
CREATE TABLE `achievements_categories`  (
  `category_id` int NOT NULL,
  `name_ru` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `name_en` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `status` int NOT NULL DEFAULT 0,
  PRIMARY KEY (`category_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for announcements
-- ----------------------------
DROP TABLE IF EXISTS `announcements`;
CREATE TABLE `announcements`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `announce` text CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `faction` enum('ALL','ASMODIANS','ELYOS') CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL DEFAULT 'ALL',
  `type` enum('SHOUT','ORANGE','YELLOW','WHITE','SYSTEM') CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL DEFAULT 'SYSTEM',
  `delay` int NOT NULL DEFAULT 1800,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for blocks
-- ----------------------------
DROP TABLE IF EXISTS `blocks`;
CREATE TABLE `blocks`  (
  `player` int NOT NULL,
  `blocked_player` int NOT NULL,
  `reason` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL DEFAULT '',
  PRIMARY KEY (`player`, `blocked_player`) USING BTREE,
  INDEX `blocked_player`(`blocked_player`) USING BTREE,
  CONSTRAINT `blocks_ibfk_1` FOREIGN KEY (`player`) REFERENCES `players` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `blocks_ibfk_2` FOREIGN KEY (`blocked_player`) REFERENCES `players` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for bookmark
-- ----------------------------
DROP TABLE IF EXISTS `bookmark`;
CREATE TABLE `bookmark`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `char_id` int NOT NULL,
  `x` float NOT NULL,
  `y` float NOT NULL,
  `z` float NOT NULL,
  `world_id` int NOT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for brodcasting_events
-- ----------------------------
DROP TABLE IF EXISTS `brodcasting_events`;
CREATE TABLE `brodcasting_events`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `type` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `content` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL,
  `created_at` timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for broker
-- ----------------------------
DROP TABLE IF EXISTS `broker`;
CREATE TABLE `broker`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `item_pointer` int NOT NULL DEFAULT 0,
  `item_id` int NOT NULL,
  `item_count` bigint NOT NULL,
  `item_creator` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `seller` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `price` bigint NOT NULL DEFAULT 0,
  `broker_race` enum('ELYOS','ASMODIAN') CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `expire_time` timestamp(0) NOT NULL DEFAULT '2010-01-01 02:00:00',
  `settle_time` timestamp(0) NOT NULL DEFAULT '2010-01-01 02:00:00',
  `seller_id` int NOT NULL,
  `is_sold` tinyint(1) NOT NULL,
  `is_settled` tinyint(1) NOT NULL,
  `splitting_available` tinyint NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `seller_id`(`seller_id`) USING BTREE,
  CONSTRAINT `broker_ibfk_1` FOREIGN KEY (`seller_id`) REFERENCES `players` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for challenge_tasks
-- ----------------------------
DROP TABLE IF EXISTS `challenge_tasks`;
CREATE TABLE `challenge_tasks`  (
  `task_id` int NOT NULL,
  `quest_id` int NOT NULL,
  `owner_id` int NOT NULL,
  `owner_type` enum('LEGION','TOWN') CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `complete_count` int UNSIGNED NOT NULL DEFAULT 0,
  `complete_time` timestamp(0) NULL DEFAULT NULL,
  PRIMARY KEY (`task_id`, `quest_id`, `owner_id`, `owner_type`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for commands_access
-- ----------------------------
DROP TABLE IF EXISTS `commands_access`;
CREATE TABLE `commands_access`  (
  `player_id` int NOT NULL,
  `command` varchar(40) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  PRIMARY KEY (`player_id`, `command`) USING BTREE,
  CONSTRAINT `commands_access_ibfk_1` FOREIGN KEY (`player_id`) REFERENCES `players` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for craft_cooldowns
-- ----------------------------
DROP TABLE IF EXISTS `craft_cooldowns`;
CREATE TABLE `craft_cooldowns`  (
  `player_id` int NOT NULL,
  `delay_id` int UNSIGNED NOT NULL,
  `reuse_time` bigint UNSIGNED NOT NULL,
  PRIMARY KEY (`player_id`, `delay_id`) USING BTREE,
  CONSTRAINT `craft_cooldowns_ibfk_1` FOREIGN KEY (`player_id`) REFERENCES `players` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for event_names
-- ----------------------------
DROP TABLE IF EXISTS `event_names`;
CREATE TABLE `event_names`  (
  `event_id` int NOT NULL,
  `event_name` varchar(400) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  PRIMARY KEY (`event_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for event_portal_cooldowns
-- ----------------------------
DROP TABLE IF EXISTS `event_portal_cooldowns`;
CREATE TABLE `event_portal_cooldowns`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `player_id` int NOT NULL,
  `event_id` int NOT NULL,
  `reuse_time` bigint NOT NULL,
  `enter_сount` int NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for event_rank
-- ----------------------------
DROP TABLE IF EXISTS `event_rank`;
CREATE TABLE `event_rank`  (
  `player_id` int NOT NULL,
  `event_id` int NOT NULL,
  `wins` int NOT NULL,
  `loss` int NOT NULL,
  PRIMARY KEY (`player_id`, `event_id`) USING BTREE,
  INDEX `event_rank_ibfk_2`(`event_id`) USING BTREE,
  CONSTRAINT `event_rank_ibfk_1` FOREIGN KEY (`player_id`) REFERENCES `players` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for friends
-- ----------------------------
DROP TABLE IF EXISTS `friends`;
CREATE TABLE `friends`  (
  `player` int NOT NULL,
  `friend` int NOT NULL,
  `memo` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL DEFAULT '',
  PRIMARY KEY (`player`, `friend`) USING BTREE,
  INDEX `friend`(`friend`) USING BTREE,
  CONSTRAINT `friends_ibfk_1` FOREIGN KEY (`player`) REFERENCES `players` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `friends_ibfk_2` FOREIGN KEY (`friend`) REFERENCES `players` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for game_items
-- ----------------------------
DROP TABLE IF EXISTS `game_items`;
CREATE TABLE `game_items`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `item_id` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `name` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `desc` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `max_stack_count` int NULL DEFAULT NULL,
  `title_ru` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `title_en` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for house_bids
-- ----------------------------
DROP TABLE IF EXISTS `house_bids`;
CREATE TABLE `house_bids`  (
  `player_id` int NOT NULL,
  `house_id` int NOT NULL,
  `bid` bigint NOT NULL,
  `bid_time` timestamp(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`player_id`, `house_id`, `bid`) USING BTREE,
  INDEX `house_id_ibfk_1`(`house_id`) USING BTREE,
  CONSTRAINT `house_id_ibfk_1` FOREIGN KEY (`house_id`) REFERENCES `houses` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for house_object_cooldowns
-- ----------------------------
DROP TABLE IF EXISTS `house_object_cooldowns`;
CREATE TABLE `house_object_cooldowns`  (
  `player_id` int NOT NULL,
  `object_id` int NOT NULL,
  `reuse_time` bigint NOT NULL,
  PRIMARY KEY (`player_id`, `object_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for house_scripts
-- ----------------------------
DROP TABLE IF EXISTS `house_scripts`;
CREATE TABLE `house_scripts`  (
  `house_id` int NOT NULL,
  `index` tinyint NOT NULL,
  `script` mediumtext CHARACTER SET utf8 COLLATE utf8_general_ci NULL,
  PRIMARY KEY (`house_id`, `index`) USING BTREE,
  CONSTRAINT `houses_id_ibfk_1` FOREIGN KEY (`house_id`) REFERENCES `houses` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci KEY_BLOCK_SIZE = 16 ROW_FORMAT = COMPRESSED;

-- ----------------------------
-- Table structure for houses
-- ----------------------------
DROP TABLE IF EXISTS `houses`;
CREATE TABLE `houses`  (
  `id` int NOT NULL,
  `player_id` int NOT NULL DEFAULT 0,
  `building_id` int NOT NULL,
  `address` int NOT NULL,
  `acquire_time` timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  `settings` int NOT NULL DEFAULT 0,
  `status` enum('ACTIVE','SELL_WAIT','INACTIVE','NOSALE') CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL DEFAULT 'ACTIVE',
  `fee_paid` tinyint(1) NOT NULL DEFAULT 1,
  `next_pay` timestamp(0) NULL DEFAULT NULL,
  `sell_started` timestamp(0) NULL DEFAULT NULL,
  `sign_notice` binary(130) NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `address`(`address`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for ingameshop
-- ----------------------------
DROP TABLE IF EXISTS `ingameshop`;
CREATE TABLE `ingameshop`  (
  `object_id` int NOT NULL AUTO_INCREMENT,
  `item_id` int NOT NULL,
  `item_count` bigint NOT NULL DEFAULT 0,
  `item_price` bigint NOT NULL DEFAULT 0,
  `item_price_fp` bigint NOT NULL,
  `item_limit` int NOT NULL DEFAULT -1,
  `category` tinyint(1) NOT NULL DEFAULT 0,
  `sub_category` tinyint(1) NOT NULL DEFAULT 0,
  `list` int NOT NULL DEFAULT 0,
  `sales_ranking` int NOT NULL DEFAULT 0,
  `item_type` tinyint(1) NOT NULL DEFAULT 0,
  `gift` tinyint(1) NOT NULL DEFAULT 0,
  `title_ru` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `title_en` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  PRIMARY KEY (`object_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for ingameshop_categories
-- ----------------------------
DROP TABLE IF EXISTS `ingameshop_categories`;
CREATE TABLE `ingameshop_categories`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `category_id` int NOT NULL,
  `sub_category_id` int NOT NULL,
  `currency` int NOT NULL DEFAULT 0,
  `name_ru` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `name_en` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `list_position` int NOT NULL DEFAULT 0,
  PRIMARY KEY (`category_id`, `sub_category_id`) USING BTREE,
  UNIQUE INDEX `ic_id_unique`(`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for ingameshop_log
-- ----------------------------
DROP TABLE IF EXISTS `ingameshop_log`;
CREATE TABLE `ingameshop_log`  (
  `transaction_id` int NOT NULL AUTO_INCREMENT,
  `transaction_type` enum('BUY','GIFT') CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `transaction_date` timestamp(0) NULL DEFAULT NULL,
  `payer_name` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `payer_account_name` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `receiver_name` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `receiver_account_name` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `item_id` int NOT NULL,
  `item_count` bigint NOT NULL DEFAULT 0,
  `item_price` bigint NOT NULL DEFAULT 0,
  `item_price_fp` bigint NOT NULL,
  `item_currency` int NOT NULL DEFAULT 0,
  PRIMARY KEY (`transaction_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for ingameshop_requests
-- ----------------------------
DROP TABLE IF EXISTS `ingameshop_requests`;
CREATE TABLE `ingameshop_requests`  (
  `request_id` int NOT NULL AUTO_INCREMENT,
  `item_id` int NOT NULL,
  `item_count` bigint NOT NULL,
  `item_tempering` int NOT NULL DEFAULT 0,
  `item_enchant` int NOT NULL DEFAULT 0,
  `buyer_character_name` varchar(20) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `receiver_character_name` varchar(20) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `delivered` tinyint(1) NOT NULL DEFAULT 0,
  `delivered_at` timestamp(0) NULL DEFAULT NULL,
  PRIMARY KEY (`request_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for inventory
-- ----------------------------
DROP TABLE IF EXISTS `inventory`;
CREATE TABLE `inventory`  (
  `item_unique_id` int NOT NULL,
  `item_id` int NOT NULL,
  `item_count` bigint NOT NULL DEFAULT 0,
  `item_color` int NOT NULL DEFAULT 0,
  `color_expires` int NOT NULL DEFAULT 0,
  `item_creator` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `expire_time` int NOT NULL DEFAULT 0,
  `activation_count` int NOT NULL DEFAULT 0,
  `item_owner` int NOT NULL,
  `is_equiped` tinyint(1) NOT NULL DEFAULT 0,
  `is_soul_bound` tinyint(1) NOT NULL DEFAULT 0,
  `slot` bigint NOT NULL DEFAULT 0,
  `item_location` tinyint(1) NULL DEFAULT 0,
  `enchant` tinyint(1) NULL DEFAULT 0,
  `enchant_bonus` tinyint(1) NOT NULL DEFAULT 0,
  `item_skin` int NOT NULL DEFAULT 0,
  `fusioned_item` int NOT NULL DEFAULT 0,
  `optional_socket` int NOT NULL DEFAULT 0,
  `optional_fusion_socket` int NOT NULL DEFAULT 0,
  `charge` mediumint NOT NULL DEFAULT 0,
  `rnd_bonus` smallint NULL DEFAULT NULL,
  `rnd_count` smallint NOT NULL DEFAULT 0,
  `tempering` smallint NOT NULL DEFAULT 0,
  `pack_count` smallint NOT NULL DEFAULT 0,
  `is_amplified` tinyint NOT NULL DEFAULT 0,
  `buff_skill` int NOT NULL DEFAULT 0,
  PRIMARY KEY (`item_unique_id`) USING BTREE,
  INDEX `item_location`(`item_location`) USING BTREE,
  INDEX `index3`(`item_owner`, `item_location`, `is_equiped`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for item_cooldowns
-- ----------------------------
DROP TABLE IF EXISTS `item_cooldowns`;
CREATE TABLE `item_cooldowns`  (
  `player_id` int NOT NULL,
  `delay_id` int NOT NULL,
  `use_delay` int UNSIGNED NOT NULL,
  `reuse_time` bigint NOT NULL,
  PRIMARY KEY (`player_id`, `delay_id`) USING BTREE,
  CONSTRAINT `item_cooldowns_ibfk_1` FOREIGN KEY (`player_id`) REFERENCES `players` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for item_stones
-- ----------------------------
DROP TABLE IF EXISTS `item_stones`;
CREATE TABLE `item_stones`  (
  `item_unique_id` int NOT NULL,
  `item_id` int NOT NULL,
  `slot` int NOT NULL,
  `category` int NOT NULL DEFAULT 0,
  `polishNumber` int NOT NULL DEFAULT 0,
  `polishCharge` int NOT NULL DEFAULT 0,
  `proc_count` int NOT NULL DEFAULT 0,
  PRIMARY KEY (`item_unique_id`, `slot`, `category`) USING BTREE,
  CONSTRAINT `item_stones_ibfk_1` FOREIGN KEY (`item_unique_id`) REFERENCES `inventory` (`item_unique_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for ladder_rank
-- ----------------------------
DROP TABLE IF EXISTS `ladder_rank`;
CREATE TABLE `ladder_rank`  (
  `player_id` int NOT NULL,
  `points` int NOT NULL,
  `wins` int NOT NULL,
  `loss` int NOT NULL,
  `rank` int NOT NULL DEFAULT 1,
  `last_update` decimal(20, 0) NOT NULL,
  `rank_pos` int NOT NULL DEFAULT 0,
  `old_rank_pos` int NOT NULL DEFAULT 0,
  PRIMARY KEY (`player_id`) USING BTREE,
  CONSTRAINT `ladder_rank_ibfk_1` FOREIGN KEY (`player_id`) REFERENCES `players` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for legion_announcement_list
-- ----------------------------
DROP TABLE IF EXISTS `legion_announcement_list`;
CREATE TABLE `legion_announcement_list`  (
  `legion_id` int NOT NULL,
  `announcement` varchar(256) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `date` timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0),
  INDEX `legion_id`(`legion_id`) USING BTREE,
  CONSTRAINT `legion_announcement_list_ibfk_1` FOREIGN KEY (`legion_id`) REFERENCES `legions` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for legion_emblems
-- ----------------------------
DROP TABLE IF EXISTS `legion_emblems`;
CREATE TABLE `legion_emblems`  (
  `legion_id` int NOT NULL,
  `emblem_id` int NOT NULL DEFAULT 0,
  `color_r` int NOT NULL DEFAULT 0,
  `color_g` int NOT NULL DEFAULT 0,
  `color_b` int NOT NULL DEFAULT 0,
  `emblem_type` enum('DEFAULT','CUSTOM') CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL DEFAULT 'DEFAULT',
  `emblem_data` longblob NULL,
  PRIMARY KEY (`legion_id`) USING BTREE,
  CONSTRAINT `legion_emblems_ibfk_1` FOREIGN KEY (`legion_id`) REFERENCES `legions` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for legion_history
-- ----------------------------
DROP TABLE IF EXISTS `legion_history`;
CREATE TABLE `legion_history`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `legion_id` int NOT NULL,
  `date` timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0),
  `history_type` enum('CREATE','JOIN','KICK','APPOINTED','EMBLEM_REGISTER','EMBLEM_MODIFIED','ITEM_DEPOSIT','ITEM_WITHDRAW','KINAH_DEPOSIT','KINAH_WITHDRAW','LEVEL_UP') CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `name` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `tab_id` smallint NOT NULL DEFAULT 0,
  `description` varchar(30) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL DEFAULT '',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `legion_id`(`legion_id`) USING BTREE,
  CONSTRAINT `legion_history_ibfk_1` FOREIGN KEY (`legion_id`) REFERENCES `legions` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for legion_members
-- ----------------------------
DROP TABLE IF EXISTS `legion_members`;
CREATE TABLE `legion_members`  (
  `legion_id` int NOT NULL,
  `player_id` int NOT NULL,
  `nickname` varchar(10) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL DEFAULT '',
  `rank` enum('BRIGADE_GENERAL','CENTURION','LEGIONARY','DEPUTY','VOLUNTEER') CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL DEFAULT 'VOLUNTEER',
  `selfintro` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '',
  `challenge_score` int NOT NULL DEFAULT 0,
  PRIMARY KEY (`player_id`) USING BTREE,
  INDEX `player_id`(`player_id`) USING BTREE,
  INDEX `legion_id`(`legion_id`) USING BTREE,
  CONSTRAINT `legion_members_ibfk_1` FOREIGN KEY (`player_id`) REFERENCES `players` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `legion_members_ibfk_2` FOREIGN KEY (`legion_id`) REFERENCES `legions` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for legion_wars
-- ----------------------------
DROP TABLE IF EXISTS `legion_wars`;
CREATE TABLE `legion_wars`  (
  `legion_id1` int NOT NULL,
  `legion_id2` int NOT NULL,
  PRIMARY KEY (`legion_id1`, `legion_id2`) USING BTREE,
  INDEX `legion_wars_ibfk_2`(`legion_id2`) USING BTREE,
  CONSTRAINT `legion_wars_ibfk_1` FOREIGN KEY (`legion_id1`) REFERENCES `legions` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `legion_wars_ibfk_2` FOREIGN KEY (`legion_id2`) REFERENCES `legions` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for legion_wars_history
-- ----------------------------
DROP TABLE IF EXISTS `legion_wars_history`;
CREATE TABLE `legion_wars_history`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `legion_id1` int NOT NULL,
  `legion_id2` int NOT NULL,
  `action` enum('STARTED_WAR','FINISHED_WAR') CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `action_date` timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `legion_id1`(`legion_id1`) USING BTREE,
  INDEX `legion_id2`(`legion_id2`) USING BTREE,
  CONSTRAINT `legion_wars_history_ibfk_1` FOREIGN KEY (`legion_id1`) REFERENCES `legions` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `legion_wars_history_ibfk_2` FOREIGN KEY (`legion_id2`) REFERENCES `legions` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for legion_wars_requests
-- ----------------------------
DROP TABLE IF EXISTS `legion_wars_requests`;
CREATE TABLE `legion_wars_requests`  (
  `requester_legion_id` int NOT NULL,
  `responser_legion_id` int NOT NULL,
  PRIMARY KEY (`requester_legion_id`, `responser_legion_id`) USING BTREE,
  INDEX `responser_legion_id`(`responser_legion_id`) USING BTREE,
  CONSTRAINT `legion_wars_requests_ibfk_1` FOREIGN KEY (`requester_legion_id`) REFERENCES `legions` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `legion_wars_requests_ibfk_2` FOREIGN KEY (`responser_legion_id`) REFERENCES `legions` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for legions
-- ----------------------------
DROP TABLE IF EXISTS `legions`;
CREATE TABLE `legions`  (
  `id` int NOT NULL,
  `name` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `level` int NOT NULL DEFAULT 1,
  `contribution_points` bigint NOT NULL DEFAULT 0,
  `deputy_permission` int NOT NULL DEFAULT 7692,
  `centurion_permission` int NOT NULL DEFAULT 7176,
  `legionary_permission` int NOT NULL DEFAULT 6144,
  `volunteer_permission` int NOT NULL DEFAULT 2048,
  `disband_time` int NOT NULL DEFAULT 0,
  `rank_cp` int NOT NULL DEFAULT 0,
  `rank_pos` int NOT NULL DEFAULT 0,
  `old_rank_pos` int NOT NULL DEFAULT 0,
  `siege_glory_points` int NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `name_unique`(`name`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for mail
-- ----------------------------
DROP TABLE IF EXISTS `mail`;
CREATE TABLE `mail`  (
  `mail_unique_id` int NOT NULL,
  `mail_recipient_id` int NOT NULL,
  `sender_name` varchar(20) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `mail_title` varchar(20) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `mail_message` varchar(1000) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `unread` tinyint NOT NULL DEFAULT 1,
  `attached_item_id` int NOT NULL,
  `attached_kinah_count` bigint NOT NULL,
  `express` tinyint NOT NULL DEFAULT 0,
  `recieved_time` timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`mail_unique_id`) USING BTREE,
  INDEX `mail_recipient_id`(`mail_recipient_id`) USING BTREE,
  CONSTRAINT `FK_mail` FOREIGN KEY (`mail_recipient_id`) REFERENCES `players` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for old_names
-- ----------------------------
DROP TABLE IF EXISTS `old_names`;
CREATE TABLE `old_names`  (
  `id` int UNSIGNED NOT NULL AUTO_INCREMENT,
  `player_id` int NOT NULL,
  `old_name` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `new_name` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `player_id`(`player_id`) USING BTREE,
  CONSTRAINT `old_names_ibfk_1` FOREIGN KEY (`player_id`) REFERENCES `players` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for player_achievement_data
-- ----------------------------
DROP TABLE IF EXISTS `player_achievement_data`;
CREATE TABLE `player_achievement_data`  (
  `player_id` int NOT NULL,
  `score` int NOT NULL,
  `access` tinyint UNSIGNED NOT NULL DEFAULT 1,
  PRIMARY KEY (`player_id`) USING BTREE,
  CONSTRAINT `player_achievement_data_ibfk_1` FOREIGN KEY (`player_id`) REFERENCES `players` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for player_achievements
-- ----------------------------
DROP TABLE IF EXISTS `player_achievements`;
CREATE TABLE `player_achievements`  (
  `player_id` int NOT NULL,
  `achievement_id` int UNSIGNED NOT NULL DEFAULT 0,
  `status` varchar(10) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL DEFAULT 'NONE',
  `achievement_vars` int UNSIGNED NOT NULL DEFAULT 0,
  `flags` int UNSIGNED NOT NULL DEFAULT 0,
  `reward` smallint NULL DEFAULT NULL,
  `complete_time` timestamp(0) NULL DEFAULT NULL,
  `vk_post` int NOT NULL DEFAULT 0,
  `vk_post_status` enum('NO_ACTION','COMPLETED','PENDING','CANCELED') CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT 'NO_ACTION',
  `vk_post_time` timestamp(0) NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`player_id`, `achievement_id`) USING BTREE,
  CONSTRAINT `player_achievements_ibfk_1` FOREIGN KEY (`player_id`) REFERENCES `players` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for player_appearance
-- ----------------------------
DROP TABLE IF EXISTS `player_appearance`;
CREATE TABLE `player_appearance`  (
  `player_id` int NOT NULL,
  `face` int NOT NULL,
  `hair` int NOT NULL,
  `deco` int NOT NULL,
  `tattoo` int NOT NULL,
  `face_contour` int NOT NULL,
  `expression` int NOT NULL,
  `jaw_line` int NOT NULL,
  `skin_rgb` int NOT NULL,
  `hair_rgb` int NOT NULL,
  `lip_rgb` int NOT NULL,
  `eye_rgb` int NOT NULL,
  `face_shape` int NOT NULL,
  `forehead` int NOT NULL,
  `eye_height` int NOT NULL,
  `eye_space` int NOT NULL,
  `eye_width` int NOT NULL,
  `eye_size` int NOT NULL,
  `eye_shape` int NOT NULL,
  `eye_angle` int NOT NULL,
  `brow_height` int NOT NULL,
  `brow_angle` int NOT NULL,
  `brow_shape` int NOT NULL,
  `nose` int NOT NULL,
  `nose_bridge` int NOT NULL,
  `nose_width` int NOT NULL,
  `nose_tip` int NOT NULL,
  `cheek` int NOT NULL,
  `lip_height` int NOT NULL,
  `mouth_size` int NOT NULL,
  `lip_size` int NOT NULL,
  `smile` int NOT NULL,
  `lip_shape` int NOT NULL,
  `jaw_height` int NOT NULL,
  `chin_jut` int NOT NULL,
  `ear_shape` int NOT NULL,
  `head_size` int NOT NULL,
  `neck` int NOT NULL,
  `neck_length` int NOT NULL,
  `shoulders` int NOT NULL,
  `shoulder_size` int NOT NULL,
  `torso` int NOT NULL,
  `chest` int NOT NULL,
  `waist` int NOT NULL,
  `hips` int NOT NULL,
  `arm_thickness` int NOT NULL,
  `arm_length` int NOT NULL,
  `hand_size` int NOT NULL,
  `leg_thickness` int NOT NULL,
  `leg_length` int NOT NULL,
  `foot_size` int NOT NULL,
  `facial_rate` int NOT NULL,
  `voice` int NOT NULL,
  `height` float NOT NULL,
  PRIMARY KEY (`player_id`) USING BTREE,
  CONSTRAINT `player_id_fk` FOREIGN KEY (`player_id`) REFERENCES `players` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for player_bind_point
-- ----------------------------
DROP TABLE IF EXISTS `player_bind_point`;
CREATE TABLE `player_bind_point`  (
  `player_id` int NOT NULL,
  `map_id` int NOT NULL,
  `x` float NOT NULL,
  `y` float NOT NULL,
  `z` float NOT NULL,
  `heading` int NOT NULL,
  PRIMARY KEY (`player_id`) USING BTREE,
  CONSTRAINT `player_bind_point_ibfk_1` FOREIGN KEY (`player_id`) REFERENCES `players` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for player_cooldowns
-- ----------------------------
DROP TABLE IF EXISTS `player_cooldowns`;
CREATE TABLE `player_cooldowns`  (
  `player_id` int NOT NULL,
  `cooldown_id` int NOT NULL,
  `reuse_delay` bigint NOT NULL,
  PRIMARY KEY (`player_id`, `cooldown_id`) USING BTREE,
  CONSTRAINT `player_cooldowns_ibfk_1` FOREIGN KEY (`player_id`) REFERENCES `players` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for player_deleting
-- ----------------------------
DROP TABLE IF EXISTS `player_deleting`;
CREATE TABLE `player_deleting`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `player_id` int NOT NULL,
  `status` int NOT NULL DEFAULT 0,
  `start_time` timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  `end_time` timestamp(0) NOT NULL DEFAULT '0000-00-00 00:00:00',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 30 CHARACTER SET = utf8 COLLATE = utf8_unicode_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for player_effects
-- ----------------------------
DROP TABLE IF EXISTS `player_effects`;
CREATE TABLE `player_effects`  (
  `player_id` int NOT NULL,
  `skill_id` int NOT NULL,
  `skill_lvl` tinyint NOT NULL,
  `current_time` int NOT NULL,
  `end_time` bigint NOT NULL,
  `no_remove_type` int NOT NULL DEFAULT 0,
  PRIMARY KEY (`player_id`, `skill_id`) USING BTREE,
  CONSTRAINT `player_effects_ibfk_1` FOREIGN KEY (`player_id`) REFERENCES `players` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for player_emotions
-- ----------------------------
DROP TABLE IF EXISTS `player_emotions`;
CREATE TABLE `player_emotions`  (
  `player_id` int NOT NULL,
  `emotion` int NOT NULL,
  `remaining` int NOT NULL DEFAULT 0,
  PRIMARY KEY (`player_id`, `emotion`) USING BTREE,
  CONSTRAINT `player_emotions_ibfk_1` FOREIGN KEY (`player_id`) REFERENCES `players` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for player_equipment_sets
-- ----------------------------
DROP TABLE IF EXISTS `player_equipment_sets`;
CREATE TABLE `player_equipment_sets`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `player_id` int NOT NULL,
  `name` varchar(255) CHARACTER SET utf8 COLLATE utf8_unicode_ci NOT NULL,
  `value` varchar(500) CHARACTER SET utf8 COLLATE utf8_unicode_ci NOT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8 COLLATE = utf8_unicode_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for player_equipment_setting
-- ----------------------------
DROP TABLE IF EXISTS `player_equipment_setting`;
CREATE TABLE `player_equipment_setting`  (
  `player_id` int NOT NULL,
  `slot` int NOT NULL,
  `display` tinyint NOT NULL DEFAULT 0,
  `m_hand` int NOT NULL DEFAULT 0,
  `s_hand` int NOT NULL DEFAULT 0,
  `helmet` int NOT NULL DEFAULT 0,
  `torso` int NOT NULL DEFAULT 0,
  `glove` int NOT NULL DEFAULT 0,
  `boots` int NOT NULL DEFAULT 0,
  `earrings_left` int NOT NULL DEFAULT 0,
  `earrings_right` int NOT NULL DEFAULT 0,
  `ring_left` int NOT NULL DEFAULT 0,
  `ring_right` int NOT NULL DEFAULT 0,
  `necklace` int NOT NULL DEFAULT 0,
  `shoulder` int NOT NULL DEFAULT 0,
  `pants` int NOT NULL DEFAULT 0,
  `powershard_left` int NOT NULL DEFAULT 0,
  `powershard_right` int NOT NULL DEFAULT 0,
  `wings` int NOT NULL DEFAULT 0,
  `waist` int NOT NULL DEFAULT 0,
  `m_off_hand` int NOT NULL DEFAULT 0,
  `s_off_hand` int NOT NULL DEFAULT 0,
  `plume` int NOT NULL DEFAULT 0,
  `bracelet` int NOT NULL DEFAULT 0,
  `name` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  PRIMARY KEY (`player_id`, `slot`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = COMPACT;

-- ----------------------------
-- Table structure for player_event_rating
-- ----------------------------
DROP TABLE IF EXISTS `player_event_rating`;
CREATE TABLE `player_event_rating`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `player_id` int NOT NULL,
  `blodu_rating` int NOT NULL,
  `battleground_solo_rating` int NOT NULL,
  `battleground_group_rating` int NOT NULL,
  `battleground_alliance_rating` int NOT NULL,
  `rvr_rating` int NOT NULL,
  `ffa_rating` int NOT NULL,
  `mix_fight_rating` int NOT NULL,
  `healing_rating` int NOT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 72 CHARACTER SET = utf8 COLLATE = utf8_unicode_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for player_life_stats
-- ----------------------------
DROP TABLE IF EXISTS `player_life_stats`;
CREATE TABLE `player_life_stats`  (
  `player_id` int NOT NULL,
  `hp` int NOT NULL DEFAULT 1,
  `mp` int NOT NULL DEFAULT 1,
  `fp` int NOT NULL DEFAULT 1,
  PRIMARY KEY (`player_id`) USING BTREE,
  CONSTRAINT `FK_player_life_stats` FOREIGN KEY (`player_id`) REFERENCES `players` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for player_macrosses
-- ----------------------------
DROP TABLE IF EXISTS `player_macrosses`;
CREATE TABLE `player_macrosses`  (
  `player_id` int NOT NULL,
  `order` int NOT NULL,
  `macro` text CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  UNIQUE INDEX `main`(`player_id`, `order`) USING BTREE,
  CONSTRAINT `player_macrosses_ibfk_1` FOREIGN KEY (`player_id`) REFERENCES `players` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for player_motions
-- ----------------------------
DROP TABLE IF EXISTS `player_motions`;
CREATE TABLE `player_motions`  (
  `player_id` int NOT NULL,
  `motion_id` int NOT NULL,
  `time` int NOT NULL DEFAULT 0,
  `active` tinyint(1) NOT NULL DEFAULT 0,
  PRIMARY KEY (`player_id`, `motion_id`) USING BTREE,
  CONSTRAINT `motions_player_id_fk` FOREIGN KEY (`player_id`) REFERENCES `players` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for player_npc_factions
-- ----------------------------
DROP TABLE IF EXISTS `player_npc_factions`;
CREATE TABLE `player_npc_factions`  (
  `player_id` int NOT NULL,
  `faction_id` int NOT NULL,
  `active` tinyint(1) NOT NULL,
  `time` int NOT NULL,
  `state` enum('NOTING','START','COMPLETE') CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL DEFAULT 'NOTING',
  `quest_id` int NOT NULL DEFAULT 0,
  PRIMARY KEY (`player_id`, `faction_id`) USING BTREE,
  CONSTRAINT `player_npc_factions_ibfk_1` FOREIGN KEY (`player_id`) REFERENCES `players` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for player_passkey
-- ----------------------------
DROP TABLE IF EXISTS `player_passkey`;
CREATE TABLE `player_passkey`  (
  `account_id` int NOT NULL,
  `passkey` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL DEFAULT '',
  PRIMARY KEY (`account_id`, `passkey`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for player_pets
-- ----------------------------
DROP TABLE IF EXISTS `player_pets`;
CREATE TABLE `player_pets`  (
  `player_id` int NOT NULL,
  `pet_id` int NOT NULL,
  `decoration` int NOT NULL,
  `name` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `hungry_level` tinyint NOT NULL DEFAULT 0,
  `feed_progress` int NOT NULL DEFAULT 0,
  `reuse_time` bigint NOT NULL DEFAULT 0,
  `birthday` timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0),
  `mood_started` bigint NOT NULL DEFAULT 0,
  `counter` int NOT NULL DEFAULT 0,
  `mood_cd_started` bigint NOT NULL DEFAULT 0,
  `gift_cd_started` bigint NOT NULL DEFAULT 0,
  `dopings` varchar(80) CHARACTER SET ascii COLLATE ascii_general_ci NULL DEFAULT NULL,
  `despawn_time` timestamp(0) NULL DEFAULT NULL,
  `expire_time` int NOT NULL DEFAULT 0,
  PRIMARY KEY (`player_id`, `pet_id`) USING BTREE,
  CONSTRAINT `FK_player_pets` FOREIGN KEY (`player_id`) REFERENCES `players` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for player_prefixes
-- ----------------------------
DROP TABLE IF EXISTS `player_prefixes`;
CREATE TABLE `player_prefixes`  (
  `player_id` int NOT NULL,
  `prefix` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  PRIMARY KEY (`player_id`) USING BTREE,
  CONSTRAINT `player_prefixes_ibfk_1` FOREIGN KEY (`player_id`) REFERENCES `players` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for player_punishments
-- ----------------------------
DROP TABLE IF EXISTS `player_punishments`;
CREATE TABLE `player_punishments`  (
  `player_id` int NOT NULL,
  `punishment_type` enum('PRISON','GATHER','CHARBAN') CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `start_time` int UNSIGNED NULL DEFAULT 0,
  `duration` int UNSIGNED NULL DEFAULT 0,
  `reason` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL,
  PRIMARY KEY (`player_id`, `punishment_type`) USING BTREE,
  CONSTRAINT `player_punishments_ibfk_1` FOREIGN KEY (`player_id`) REFERENCES `players` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for player_quests
-- ----------------------------
DROP TABLE IF EXISTS `player_quests`;
CREATE TABLE `player_quests`  (
  `player_id` int NOT NULL,
  `quest_id` int UNSIGNED NOT NULL DEFAULT 0,
  `status` varchar(10) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL DEFAULT 'NONE',
  `quest_vars` int UNSIGNED NOT NULL DEFAULT 0,
  `flags` int NOT NULL DEFAULT 0,
  `complete_count` int UNSIGNED NOT NULL DEFAULT 0,
  `next_repeat_time` timestamp(0) NULL DEFAULT NULL,
  `reward` smallint NULL DEFAULT NULL,
  `complete_time` timestamp(0) NULL DEFAULT NULL,
  PRIMARY KEY (`player_id`, `quest_id`) USING BTREE,
  CONSTRAINT `player_quests_ibfk_1` FOREIGN KEY (`player_id`) REFERENCES `players` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for player_recipes
-- ----------------------------
DROP TABLE IF EXISTS `player_recipes`;
CREATE TABLE `player_recipes`  (
  `player_id` int NOT NULL,
  `recipe_id` int NOT NULL,
  PRIMARY KEY (`player_id`, `recipe_id`) USING BTREE,
  CONSTRAINT `player_recipes_ibfk_1` FOREIGN KEY (`player_id`) REFERENCES `players` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for player_registered_items
-- ----------------------------
DROP TABLE IF EXISTS `player_registered_items`;
CREATE TABLE `player_registered_items`  (
  `player_id` int NOT NULL,
  `item_unique_id` int NOT NULL,
  `item_id` int NOT NULL,
  `expire_time` int NULL DEFAULT NULL,
  `color` int NULL DEFAULT NULL,
  `color_expires` int NOT NULL DEFAULT 0,
  `owner_use_count` int NOT NULL DEFAULT 0,
  `visitor_use_count` int NOT NULL DEFAULT 0,
  `x` float NOT NULL DEFAULT 0,
  `y` float NOT NULL DEFAULT 0,
  `z` float NOT NULL DEFAULT 0,
  `h` smallint NULL DEFAULT NULL,
  `area` enum('NONE','INTERIOR','EXTERIOR','ALL','DECOR') CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL DEFAULT 'NONE',
  `room` tinyint NULL DEFAULT NULL,
  PRIMARY KEY (`player_id`, `item_unique_id`, `item_id`) USING BTREE,
  CONSTRAINT `player_regitems_ibfk_1` FOREIGN KEY (`player_id`) REFERENCES `players` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for player_settings
-- ----------------------------
DROP TABLE IF EXISTS `player_settings`;
CREATE TABLE `player_settings`  (
  `player_id` int NOT NULL,
  `settings_type` tinyint(1) NOT NULL,
  `settings` blob NOT NULL,
  PRIMARY KEY (`player_id`, `settings_type`) USING BTREE,
  CONSTRAINT `ps_pl_fk` FOREIGN KEY (`player_id`) REFERENCES `players` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for player_skills
-- ----------------------------
DROP TABLE IF EXISTS `player_skills`;
CREATE TABLE `player_skills`  (
  `player_id` int NOT NULL,
  `skill_id` int NOT NULL,
  `skill_level` int NOT NULL DEFAULT 1,
  `skill_type` int NOT NULL DEFAULT 0,
  PRIMARY KEY (`player_id`, `skill_id`) USING BTREE,
  CONSTRAINT `player_skills_ibfk_1` FOREIGN KEY (`player_id`) REFERENCES `players` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for player_start
-- ----------------------------
DROP TABLE IF EXISTS `player_start`;
CREATE TABLE `player_start`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `player_id` int NOT NULL,
  `account_id` int NOT NULL,
  `status` int NOT NULL DEFAULT 0,
  `create_date` timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 14 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for player_tasks
-- ----------------------------
DROP TABLE IF EXISTS `player_tasks`;
CREATE TABLE `player_tasks`  (
  `id` int NOT NULL,
  `player_id` int NOT NULL,
  `task_type` varchar(255) CHARACTER SET utf8 COLLATE utf8_unicode_ci NOT NULL,
  `start_time` timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  `end_time` timestamp(0) NOT NULL DEFAULT '0000-00-00 00:00:00',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_unicode_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for player_titles
-- ----------------------------
DROP TABLE IF EXISTS `player_titles`;
CREATE TABLE `player_titles`  (
  `player_id` int NOT NULL,
  `title_id` int NOT NULL,
  `remaining` int NOT NULL DEFAULT 0,
  PRIMARY KEY (`player_id`, `title_id`) USING BTREE,
  CONSTRAINT `player_titles_ibfk_1` FOREIGN KEY (`player_id`) REFERENCES `players` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for player_vars
-- ----------------------------
DROP TABLE IF EXISTS `player_vars`;
CREATE TABLE `player_vars`  (
  `player_id` int NOT NULL,
  `param` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `value` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `time` varchar(200) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  PRIMARY KEY (`player_id`, `param`) USING BTREE,
  CONSTRAINT `player_vars_ibfk_1` FOREIGN KEY (`player_id`) REFERENCES `players` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for players
-- ----------------------------
DROP TABLE IF EXISTS `players`;
CREATE TABLE `players`  (
  `id` int NOT NULL,
  `name` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `account_id` int NOT NULL,
  `account_name` varchar(50) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `exp` bigint NOT NULL DEFAULT 0,
  `recoverexp` bigint NOT NULL DEFAULT 0,
  `x` float NOT NULL,
  `y` float NOT NULL,
  `z` float NOT NULL,
  `heading` int NOT NULL,
  `world_id` int NOT NULL,
  `world_owner` int NOT NULL DEFAULT 0,
  `gender` enum('MALE','FEMALE') CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `race` enum('ASMODIANS','ELYOS') CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `player_class` enum('WARRIOR','GLADIATOR','TEMPLAR','SCOUT','ASSASSIN','RANGER','MAGE','SORCERER','SPIRIT_MASTER','PRIEST','CLERIC','CHANTER','ENGINEER','GUNNER','ARTIST','BARD','RIDER','ALL') CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `creation_date` timestamp(0) NULL DEFAULT NULL,
  `deletion_date` timestamp(0) NULL DEFAULT NULL,
  `last_online` timestamp(0) NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP(0),
  `quest_expands` tinyint(1) NOT NULL DEFAULT 0,
  `npc_expands` tinyint(1) NOT NULL DEFAULT 0,
  `item_expands` tinyint(1) NOT NULL DEFAULT 0,
  `advenced_stigma_slot_size` tinyint(1) NOT NULL DEFAULT 0,
  `wh_npc_expands` tinyint(1) NOT NULL DEFAULT 0,
  `wh_bonus_expands` tinyint(1) NOT NULL DEFAULT 0,
  `mailbox_letters` tinyint UNSIGNED NOT NULL DEFAULT 0,
  `title_id` int NOT NULL DEFAULT -1,
  `bonus_title_id` int NOT NULL DEFAULT -1,
  `dp` int NOT NULL DEFAULT 0,
  `gp` int NOT NULL DEFAULT 0,
  `soul_sickness` tinyint UNSIGNED NOT NULL DEFAULT 0,
  `reposte_energy` bigint NOT NULL DEFAULT 0,
  `online` tinyint(1) NOT NULL DEFAULT 0,
  `note` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL,
  `mentor_flag_time` int NOT NULL DEFAULT 0,
  `last_transfer_time` decimal(20, 0) NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `name_unique`(`name`) USING BTREE,
  INDEX `account_id`(`account_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for portal_cooldowns
-- ----------------------------
DROP TABLE IF EXISTS `portal_cooldowns`;
CREATE TABLE `portal_cooldowns`  (
  `player_id` int NOT NULL,
  `world_id` int NOT NULL,
  `reuse_time` bigint NOT NULL,
  `entry_count` int NOT NULL DEFAULT 0,
  PRIMARY KEY (`player_id`, `world_id`) USING BTREE,
  CONSTRAINT `portal_cooldowns_ibfk_1` FOREIGN KEY (`player_id`) REFERENCES `players` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for reports
-- ----------------------------
DROP TABLE IF EXISTS `reports`;
CREATE TABLE `reports`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `reporter_id` int NOT NULL,
  `reported_id` int NOT NULL,
  `action` enum('REPORT','BAN_ACCOUNT','BAN_CHAT') CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `reason` enum('CHEAT','HARASSMENT','COLLUSION','OTHER') CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL,
  `description` varchar(400) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL DEFAULT '',
  `date` timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  `confirmed` tinyint NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for server_variables
-- ----------------------------
DROP TABLE IF EXISTS `server_variables`;
CREATE TABLE `server_variables`  (
  `key` varchar(30) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `value` varchar(30) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  PRIMARY KEY (`key`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for siege_locations
-- ----------------------------
DROP TABLE IF EXISTS `siege_locations`;
CREATE TABLE `siege_locations`  (
  `id` int NOT NULL,
  `race` enum('ELYOS','ASMODIANS','BALAUR') CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `legion_id` int NOT NULL,
  `occupy_count` tinyint NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for siege_mercenaries
-- ----------------------------
DROP TABLE IF EXISTS `siege_mercenaries`;
CREATE TABLE `siege_mercenaries`  (
  `location_id` int NOT NULL,
  `zone_id` int NOT NULL,
  `race` enum('ELYOS','ASMODIANS') CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  PRIMARY KEY (`location_id`, `zone_id`) USING BTREE,
  CONSTRAINT `siege_mercenaries_ibfk_1` FOREIGN KEY (`location_id`) REFERENCES `siege_locations` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for skill_motions
-- ----------------------------
DROP TABLE IF EXISTS `skill_motions`;
CREATE TABLE `skill_motions`  (
  `motion_name` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL DEFAULT '',
  `skill_id` int NOT NULL,
  `attack_speed` int NOT NULL,
  `weapon_type` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `off_weapon_type` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `race` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `gender` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `time` int NOT NULL DEFAULT 0,
  PRIMARY KEY (`motion_name`, `skill_id`, `attack_speed`, `weapon_type`, `off_weapon_type`, `gender`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for tasks
-- ----------------------------
DROP TABLE IF EXISTS `tasks`;
CREATE TABLE `tasks`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `task_type` enum('SHUTDOWN','RESTART') CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `trigger_type` enum('FIXED_IN_TIME') CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `trigger_param` text CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `exec_param` text CHARACTER SET utf8 COLLATE utf8_general_ci NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for towns
-- ----------------------------
DROP TABLE IF EXISTS `towns`;
CREATE TABLE `towns`  (
  `id` int NOT NULL,
  `level` int NOT NULL DEFAULT 1,
  `points` int NOT NULL DEFAULT 0,
  `race` enum('ELYOS','ASMODIANS') CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL,
  `level_up_date` timestamp(0) NOT NULL DEFAULT '1970-01-01 07:00:01',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for web_reward
-- ----------------------------
DROP TABLE IF EXISTS `web_reward`;
CREATE TABLE `web_reward`  (
  `unique` int NOT NULL AUTO_INCREMENT,
  `item_owner` int NOT NULL,
  `item_id` int NOT NULL,
  `item_count` decimal(20, 0) NOT NULL DEFAULT 1,
  `rewarded` tinyint(1) NOT NULL DEFAULT 0,
  `added` varchar(70) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '',
  `received` varchar(70) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT '',
  PRIMARY KEY (`unique`) USING BTREE,
  INDEX `item_owner`(`item_owner`) USING BTREE,
  CONSTRAINT `web_reward_ibfk_1` FOREIGN KEY (`item_owner`) REFERENCES `players` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for web_shop_requests
-- ----------------------------
DROP TABLE IF EXISTS `web_shop_requests`;
CREATE TABLE `web_shop_requests`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `item_id` int NOT NULL,
  `item_count` bigint NOT NULL,
  `player_id` int NOT NULL,
  `status` int NOT NULL DEFAULT 0,
  `create_date` datetime(0) NOT NULL,
  `end_date` datetime(0) NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Table structure for weddings
-- ----------------------------
DROP TABLE IF EXISTS `weddings`;
CREATE TABLE `weddings`  (
  `id` int UNSIGNED NOT NULL AUTO_INCREMENT,
  `player1` int NOT NULL,
  `player2` int NOT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `player1`(`player1`) USING BTREE,
  INDEX `player2`(`player2`) USING BTREE,
  CONSTRAINT `weddings_ibfk_1` FOREIGN KEY (`player1`) REFERENCES `players` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `weddings_ibfk_2` FOREIGN KEY (`player2`) REFERENCES `players` (`id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = DYNAMIC;

SET FOREIGN_KEY_CHECKS = 1;
