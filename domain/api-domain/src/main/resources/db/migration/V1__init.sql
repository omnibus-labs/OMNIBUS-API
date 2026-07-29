-- --------------------------------------------------------
-- 호스트:                          127.0.0.1
-- 서버 버전:                        8.0.37 - MySQL Community Server - GPL
-- 서버 OS:                        Win64
-- HeidiSQL 버전:                  12.6.0.6765
-- --------------------------------------------------------

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET NAMES utf8 */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;


-- 스키마(omnibus)는 Flyway 연결 대상 DB로 이미 존재해야 하므로 CREATE DATABASE/USE는 포함하지 않음
-- (운영 DB 계정에 CREATE DATABASE 권한이 없을 수 있고, JDBC URL이 이미 /omnibus를 가리키고 있어 불필요/충돌 위험)

-- 테이블 omnibus.asset 구조 내보내기
CREATE TABLE IF NOT EXISTS `asset` (
                                       `asset_id` binary(16) NOT NULL,
    `CREATED_AT` datetime(6) NOT NULL,
    `DELETED_AT` datetime(6) DEFAULT NULL,
    `UPDATED_AT` datetime(6) NOT NULL,
    `asset_type` varchar(255) DEFAULT NULL,
    `content_type` varchar(255) DEFAULT NULL,
    `encrypt_file_name` varchar(255) DEFAULT NULL,
    `file_name` varchar(255) DEFAULT NULL,
    `full_uri` varchar(255) DEFAULT NULL,
    PRIMARY KEY (`asset_id`),
    UNIQUE KEY `UK9qnull5xgt5j0v9silsap08bx` (`encrypt_file_name`),
    UNIQUE KEY `UKmp1if8o113d25sd8gnqm5uu9q` (`file_name`),
    UNIQUE KEY `UK24uhmwgayc2vrwkdmv3smq9nd` (`full_uri`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 테이블 omnibus.current_door_decoration 구조 내보내기
CREATE TABLE IF NOT EXISTS `current_door_decoration` (
                                                         `current_door_decoration` binary(16) NOT NULL,
    `current_handle_setting` json DEFAULT NULL,
    `current_paint_setting` json DEFAULT NULL,
    `handle_element_id` binary(16) DEFAULT NULL,
    `paint_element_id` binary(16) DEFAULT NULL,
    PRIMARY KEY (`current_door_decoration`),
    KEY `FK9tc0htiw732t3tp2yp64h4uly` (`handle_element_id`),
    KEY `FK9rtkplgo48hisybbtiuy9t0x5` (`paint_element_id`),
    CONSTRAINT `FK4ov0cayo5yyjsfvkpwfheqk1s` FOREIGN KEY (`current_door_decoration`) REFERENCES `door` (`door_id`),
    CONSTRAINT `FK9rtkplgo48hisybbtiuy9t0x5` FOREIGN KEY (`paint_element_id`) REFERENCES `door_decoration` (`door_element_id`),
    CONSTRAINT `FK9tc0htiw732t3tp2yp64h4uly` FOREIGN KEY (`handle_element_id`) REFERENCES `door_decoration` (`door_element_id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 테이블 omnibus.current_interior 구조 내보내기
CREATE TABLE IF NOT EXISTS `current_interior` (
                                                  `current_interior_id` binary(16) NOT NULL,
    `CREATED_AT` datetime(6) NOT NULL,
    `DELETED_AT` datetime(6) DEFAULT NULL,
    `UPDATED_AT` datetime(6) NOT NULL,
    `current_floor_settings` json DEFAULT NULL,
    `current_wall_settings` json DEFAULT NULL,
    `floor_id` binary(16) DEFAULT NULL,
    `wall_id` binary(16) DEFAULT NULL,
    PRIMARY KEY (`current_interior_id`),
    KEY `FKcnigdmsdxrs1qb9jcaecefw24` (`floor_id`),
    KEY `FK674qnmsscrxq3d2kw59gf43dt` (`wall_id`),
    CONSTRAINT `FK674qnmsscrxq3d2kw59gf43dt` FOREIGN KEY (`wall_id`) REFERENCES `interior` (`interior_id`),
    CONSTRAINT `FK9mfudg9u7dj7vljomft9wn7pe` FOREIGN KEY (`current_interior_id`) REFERENCES `room` (`room_id`),
    CONSTRAINT `FKcnigdmsdxrs1qb9jcaecefw24` FOREIGN KEY (`floor_id`) REFERENCES `interior` (`interior_id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 테이블 omnibus.current_prop 구조 내보내기
CREATE TABLE IF NOT EXISTS `current_prop` (
                                              `prop_id` binary(16) NOT NULL,
    `current_interior_id` binary(16) NOT NULL,
    `CREATED_AT` datetime(6) NOT NULL,
    `DELETED_AT` datetime(6) DEFAULT NULL,
    `UPDATED_AT` datetime(6) NOT NULL,
    `current_wall_settings` json DEFAULT NULL,
    PRIMARY KEY (`prop_id`,`current_interior_id`),
    KEY `FKfbshj0ese8pmcpfsqvoxamm64` (`current_interior_id`),
    CONSTRAINT `FK52a1o5kscyq374k2ct68m1us5` FOREIGN KEY (`prop_id`) REFERENCES `interior` (`interior_id`),
    CONSTRAINT `FKfbshj0ese8pmcpfsqvoxamm64` FOREIGN KEY (`current_interior_id`) REFERENCES `current_interior` (`current_interior_id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 테이블 omnibus.current_sign 구조 내보내기
CREATE TABLE IF NOT EXISTS `current_sign` (
                                              `sign_element_id` binary(16) NOT NULL,
    `current_door_decoration` binary(16) NOT NULL,
    `CREATED_AT` datetime(6) NOT NULL,
    `DELETED_AT` datetime(6) DEFAULT NULL,
    `UPDATED_AT` datetime(6) NOT NULL,
    `current_sign_setting` json DEFAULT NULL,
    PRIMARY KEY (`sign_element_id`,`current_door_decoration`),
    KEY `FK33eutb6k9jqpuqnf9lks7we9w` (`current_door_decoration`),
    CONSTRAINT `FK33eutb6k9jqpuqnf9lks7we9w` FOREIGN KEY (`current_door_decoration`) REFERENCES `current_door_decoration` (`current_door_decoration`),
    CONSTRAINT `FKhoe3tu41jrmeelhr2y1q9wahw` FOREIGN KEY (`sign_element_id`) REFERENCES `door_decoration` (`door_element_id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 테이블 omnibus.doodle 구조 내보내기
CREATE TABLE IF NOT EXISTS `doodle` (
                                        `doodles_id` binary(16) NOT NULL,
    `CREATED_AT` datetime(6) NOT NULL,
    `DELETED_AT` datetime(6) DEFAULT NULL,
    `UPDATED_AT` datetime(6) NOT NULL,
    `doodle_contents` json DEFAULT NULL,
    `version` bigint DEFAULT NULL,
    `author_user_id` binary(16) NOT NULL,
    `owner_door_id` binary(16) NOT NULL,
    PRIMARY KEY (`doodles_id`),
    KEY `FKfmr2yu6hhahq7tlbv0crxinh6` (`author_user_id`),
    KEY `FKoq0jdjcu9vijo4kw5vagsj6cf` (`owner_door_id`),
    CONSTRAINT `FKfmr2yu6hhahq7tlbv0crxinh6` FOREIGN KEY (`author_user_id`) REFERENCES `users` (`id`),
    CONSTRAINT `FKoq0jdjcu9vijo4kw5vagsj6cf` FOREIGN KEY (`owner_door_id`) REFERENCES `door` (`door_id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 테이블 omnibus.door 구조 내보내기
CREATE TABLE IF NOT EXISTS `door` (
                                      `door_id` binary(16) NOT NULL,
    `CREATED_AT` datetime(6) NOT NULL,
    `DELETED_AT` datetime(6) DEFAULT NULL,
    `UPDATED_AT` datetime(6) NOT NULL,
    `eraser_count` int DEFAULT '3',
    `is_inyeon` tinyint(1) DEFAULT '0',
    PRIMARY KEY (`door_id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 테이블 omnibus.door_decoration 구조 내보내기
CREATE TABLE IF NOT EXISTS `door_decoration` (
                                                 `DOOR_ELEMENT_TYPE` varchar(31) NOT NULL,
    `door_element_id` binary(16) NOT NULL,
    `CREATED_AT` datetime(6) NOT NULL,
    `DELETED_AT` datetime(6) DEFAULT NULL,
    `UPDATED_AT` datetime(6) NOT NULL,
    `is_paid` tinyint(1) DEFAULT '0',
    `name` varchar(255) DEFAULT NULL,
    `price` int DEFAULT NULL,
    `handle_dx` double DEFAULT NULL,
    `handle_dy` double DEFAULT NULL,
    `size` json DEFAULT NULL,
    `ui_properties` json DEFAULT NULL,
    `begin_x` double DEFAULT NULL,
    `begin_y` double DEFAULT NULL,
    `colors` json DEFAULT NULL,
    `end_x` double DEFAULT NULL,
    `end_y` double DEFAULT NULL,
    `stops` json DEFAULT NULL,
    `handle_color_name` varchar(255) DEFAULT NULL,
    `paint_aspect_ratio` double DEFAULT NULL,
    `sign_aspect_ratio` double DEFAULT NULL,
    `sign_dx` double DEFAULT NULL,
    `sign_dy` double DEFAULT NULL,
    `sign_width` double DEFAULT NULL,
    `image_id` binary(16) DEFAULT NULL,
    `sign_asset_id` binary(16) DEFAULT NULL,
    PRIMARY KEY (`door_element_id`),
    UNIQUE KEY `UKe427dhp2fh81gt9a2b4sng9sx` (`image_id`),
    KEY `FKaquswdg821d3ar2rj25abqt91` (`sign_asset_id`),
    CONSTRAINT `FKaquswdg821d3ar2rj25abqt91` FOREIGN KEY (`sign_asset_id`) REFERENCES `asset` (`asset_id`),
    CONSTRAINT `FKarftr9qgcl65wtkl9qa1met6f` FOREIGN KEY (`image_id`) REFERENCES `asset` (`asset_id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 테이블 omnibus.handle_variant 구조 내보내기
CREATE TABLE IF NOT EXISTS `handle_variant` (
                                                `handle_id` binary(16) NOT NULL,
    `image_id` binary(16) NOT NULL,
    `CREATED_AT` datetime(6) NOT NULL,
    `DELETED_AT` datetime(6) DEFAULT NULL,
    `UPDATED_AT` datetime(6) NOT NULL,
    `slot` varchar(255) NOT NULL,
    PRIMARY KEY (`handle_id`,`image_id`),
    KEY `FK1fcijkoa2bttxp34w6c9fhmgb` (`image_id`),
    CONSTRAINT `FK1fcijkoa2bttxp34w6c9fhmgb` FOREIGN KEY (`image_id`) REFERENCES `asset` (`asset_id`),
    CONSTRAINT `FKj34xavhywvsemh6wnceit6ifc` FOREIGN KEY (`handle_id`) REFERENCES `door_decoration` (`door_element_id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;


-- 테이블 omnibus.interior 구조 내보내기
CREATE TABLE IF NOT EXISTS `interior` (
                                          `INTERIOR_TYPE` varchar(31) NOT NULL,
    `interior_id` binary(16) NOT NULL,
    `CREATED_AT` datetime(6) NOT NULL,
    `DELETED_AT` datetime(6) DEFAULT NULL,
    `UPDATED_AT` datetime(6) NOT NULL,
    `is_paid` tinyint(1) DEFAULT '0',
    `name` varchar(255) DEFAULT NULL,
    `price` int DEFAULT NULL,
    `floor_aspect_ratio` double DEFAULT NULL,
    `floor_type` enum('CHECK','NONE','STRIPE') DEFAULT NULL,
    `floor_pattern` json DEFAULT NULL,
    `prop_aspect_ratio` double DEFAULT NULL,
    `prop_layer_order` int DEFAULT NULL,
    `prop_dx` double DEFAULT NULL,
    `prop_dy` double DEFAULT NULL,
    `prop_ui_properties` json DEFAULT NULL,
    `prop_width` double DEFAULT NULL,
    `wall_aspect_ratio` double DEFAULT NULL,
    `begin_x` double DEFAULT NULL,
    `begin_y` double DEFAULT NULL,
    `colors` json DEFAULT NULL,
    `end_x` double DEFAULT NULL,
    `end_y` double DEFAULT NULL,
    `stops` json DEFAULT NULL,
    `wall_ui_properties` json DEFAULT NULL,
    `image_id` binary(16) NOT NULL,
    `interior_variant_id` binary(16) DEFAULT NULL,
    PRIMARY KEY (`interior_id`),
    UNIQUE KEY `UKci0weyshnuexf3biw2qq30pao` (`interior_variant_id`),
    KEY `FK9n11bxrqjwulv1egltwx6do3f` (`image_id`),
    CONSTRAINT `FK9n11bxrqjwulv1egltwx6do3f` FOREIGN KEY (`image_id`) REFERENCES `asset` (`asset_id`),
    CONSTRAINT `FKalw7s9091ylc2a15f8i37m1x5` FOREIGN KEY (`interior_variant_id`) REFERENCES `interior_variant` (`interior_variant_id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 테이블 omnibus.interior_variant 구조 내보내기
CREATE TABLE IF NOT EXISTS `interior_variant` (
                                                  `interior_variant_id` binary(16) NOT NULL,
    `CREATED_AT` datetime(6) NOT NULL,
    `DELETED_AT` datetime(6) DEFAULT NULL,
    `UPDATED_AT` datetime(6) NOT NULL,
    `variant_default_option_name` varchar(255) DEFAULT NULL,
    `variant_type` varchar(255) DEFAULT NULL,
    PRIMARY KEY (`interior_variant_id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 테이블 omnibus.interior_variant_option 구조 내보내기
CREATE TABLE IF NOT EXISTS `interior_variant_option` (
                                                         `image_id` binary(16) NOT NULL,
    `interior_variant_id` binary(16) NOT NULL,
    `option_is_paid` tinyint(1) DEFAULT '0',
    `option_name` varchar(255) DEFAULT NULL,
    `option_price` int DEFAULT NULL,
    PRIMARY KEY (`image_id`,`interior_variant_id`),
    KEY `FKog9ij9cwv2pf8vvtkfhnjh7b` (`interior_variant_id`),
    CONSTRAINT `FK6c4kedap3pcw46fq2hwfu2hed` FOREIGN KEY (`image_id`) REFERENCES `asset` (`asset_id`),
    CONSTRAINT `FKog9ij9cwv2pf8vvtkfhnjh7b` FOREIGN KEY (`interior_variant_id`) REFERENCES `interior_variant` (`interior_variant_id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 테이블 omnibus.obituary_contacts 구조 내보내기
CREATE TABLE IF NOT EXISTS `obituary_contacts` (
                                                   `id` binary(16) NOT NULL,
    `CREATED_AT` datetime(6) NOT NULL,
    `DELETED_AT` datetime(6) DEFAULT NULL,
    `UPDATED_AT` datetime(6) NOT NULL,
    `name` varchar(255) NOT NULL,
    `phone_number` varchar(255) DEFAULT NULL,
    `owner_user_id` binary(16) NOT NULL,
    `target_user_id` binary(16) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `FKgtqarkq0gk0b38gv252t1rrrj` (`owner_user_id`),
    KEY `FKot90l53aqi0o0u6ohsgly7yus` (`target_user_id`),
    CONSTRAINT `FKgtqarkq0gk0b38gv252t1rrrj` FOREIGN KEY (`owner_user_id`) REFERENCES `users` (`id`),
    CONSTRAINT `FKot90l53aqi0o0u6ohsgly7yus` FOREIGN KEY (`target_user_id`) REFERENCES `users` (`id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 테이블 omnibus.postIt 구조 내보내기 (PostIt.java @Table(name = "postIt")와 대소문자 일치)
CREATE TABLE IF NOT EXISTS `postIt` (
                                        `postit_id` binary(16) NOT NULL,
    `CREATED_AT` datetime(6) NOT NULL,
    `DELETED_AT` datetime(6) DEFAULT NULL,
    `UPDATED_AT` datetime(6) NOT NULL,
    `color` enum('BLUE','GREEN','ORANGE','PINK','PURPLE','YELLOW') DEFAULT NULL,
    `message` varchar(255) DEFAULT NULL,
    `dx` double DEFAULT NULL,
    `dy` double DEFAULT NULL,
    `status` varchar(255) NOT NULL DEFAULT 'ACTIVE',
    `author_user_id` binary(16) NOT NULL,
    `owner_door_id` binary(16) NOT NULL,
    PRIMARY KEY (`postit_id`),
    KEY `FK4tqwfxncokk2xm1iyyc687win` (`author_user_id`),
    KEY `FKnlnymtj4mwulul3dlutw0nh64` (`owner_door_id`),
    CONSTRAINT `FK4tqwfxncokk2xm1iyyc687win` FOREIGN KEY (`author_user_id`) REFERENCES `users` (`id`),
    CONSTRAINT `FKnlnymtj4mwulul3dlutw0nh64` FOREIGN KEY (`owner_door_id`) REFERENCES `door` (`door_id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 테이블 omnibus.postit_hidden_range 구조 내보내기
CREATE TABLE IF NOT EXISTS `postit_hidden_range` (
                                                     `postit_id` binary(16) NOT NULL,
    `hidden_end` int DEFAULT NULL,
    `hidden_start` int DEFAULT NULL,
    KEY `FK4d5lpvlq3c7r16rqyndmsovnk` (`postit_id`),
    CONSTRAINT `FK4d5lpvlq3c7r16rqyndmsovnk` FOREIGN KEY (`postit_id`) REFERENCES `postIt` (`postit_id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 테이블 omnibus.relation 구조 내보내기
CREATE TABLE IF NOT EXISTS `relation` (
                                          `relation_id` binary(16) NOT NULL,
    `CREATED_AT` datetime(6) NOT NULL,
    `DELETED_AT` datetime(6) DEFAULT NULL,
    `UPDATED_AT` datetime(6) NOT NULL,
    `relation_name` varchar(20) NOT NULL,
    `status` enum('ACCEPTED','PENDING','REJECTED') NOT NULL,
    `relation_target_user_id` binary(16) NOT NULL,
    `relation_owner_user_id` binary(16) NOT NULL,
    PRIMARY KEY (`relation_id`),
    KEY `FKjqigrh23rkqckqs8k0s9nkaog` (`relation_target_user_id`),
    KEY `FKs13e3ff0jgxo14k778ibilxjs` (`relation_owner_user_id`),
    CONSTRAINT `FKjqigrh23rkqckqs8k0s9nkaog` FOREIGN KEY (`relation_target_user_id`) REFERENCES `users` (`id`),
    CONSTRAINT `FKs13e3ff0jgxo14k778ibilxjs` FOREIGN KEY (`relation_owner_user_id`) REFERENCES `users` (`id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 테이블 omnibus.room 구조 내보내기
CREATE TABLE IF NOT EXISTS `room` (
                                      `room_id` binary(16) NOT NULL,
    `CREATED_AT` datetime(6) NOT NULL,
    `DELETED_AT` datetime(6) DEFAULT NULL,
    `UPDATED_AT` datetime(6) NOT NULL,
    PRIMARY KEY (`room_id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;


-- 테이블 omnibus.secrets 구조 내보내기
CREATE TABLE IF NOT EXISTS `secrets` (
                                         `secrets_id` binary(16) NOT NULL,
    `CREATED_AT` datetime(6) NOT NULL,
    `DELETED_AT` datetime(6) DEFAULT NULL,
    `UPDATED_AT` datetime(6) NOT NULL,
    `dx` double DEFAULT NULL,
    `dy` double DEFAULT NULL,
    `text` varchar(255) DEFAULT NULL,
    `type` enum('AUDIO','IMAGE','TEXT','VIDEO') DEFAULT NULL,
    `user_id` binary(16) NOT NULL,
    PRIMARY KEY (`secrets_id`),
    KEY `FKrnmr3bx2t77i1ayvfi9r8eml2` (`user_id`),
    CONSTRAINT `FKrnmr3bx2t77i1ayvfi9r8eml2` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 테이블 omnibus.secrets_image_map 구조 내보내기
CREATE TABLE IF NOT EXISTS `secrets_image_map` (
                                                   `secrets_id` binary(16) NOT NULL,
    `asset_id` binary(16) NOT NULL,
    KEY `FKhss9kwcihyyxnqhaijualn7tj` (`asset_id`),
    KEY `FKg2sd76aj34go7y5y1ug5x6w3b` (`secrets_id`),
    CONSTRAINT `FKg2sd76aj34go7y5y1ug5x6w3b` FOREIGN KEY (`secrets_id`) REFERENCES `secrets` (`secrets_id`),
    CONSTRAINT `FKhss9kwcihyyxnqhaijualn7tj` FOREIGN KEY (`asset_id`) REFERENCES `asset` (`asset_id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 테이블 omnibus.timeline 구조 내보내기
CREATE TABLE IF NOT EXISTS `timeline` (
                                          `timeline_id` binary(16) NOT NULL,
    `CREATED_AT` datetime(6) NOT NULL,
    `DELETED_AT` datetime(6) DEFAULT NULL,
    `UPDATED_AT` datetime(6) NOT NULL,
    `content` varchar(255) DEFAULT NULL,
    `date` varchar(255) DEFAULT NULL,
    `is_favorite` tinyint(1) DEFAULT '0',
    `keyword` varchar(255) DEFAULT NULL,
    `sort_order` bigint DEFAULT NULL,
    `user_id` binary(16) NOT NULL,
    PRIMARY KEY (`timeline_id`),
    KEY `FKtmgghqat5nwgp3ux7lwqy6fyf` (`user_id`),
    CONSTRAINT `FKtmgghqat5nwgp3ux7lwqy6fyf` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 테이블 omnibus.timeline_image_map 구조 내보내기
CREATE TABLE IF NOT EXISTS `timeline_image_map` (
                                                    `timeline_id` binary(16) NOT NULL,
    `asset_id` binary(16) NOT NULL,
    KEY `FKsatpc4b2ymr9beqb2cubi0qr9` (`asset_id`),
    KEY `FK2f75j0n6wdr4f2wpnvai3lary` (`timeline_id`),
    CONSTRAINT `FK2f75j0n6wdr4f2wpnvai3lary` FOREIGN KEY (`timeline_id`) REFERENCES `timeline` (`timeline_id`),
    CONSTRAINT `FKsatpc4b2ymr9beqb2cubi0qr9` FOREIGN KEY (`asset_id`) REFERENCES `asset` (`asset_id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 테이블 omnibus.users 구조 내보내기
CREATE TABLE IF NOT EXISTS `users` (
                                       `id` binary(16) NOT NULL,
    `CREATED_AT` datetime(6) NOT NULL,
    `DELETED_AT` datetime(6) DEFAULT NULL,
    `UPDATED_AT` datetime(6) NOT NULL,
    `birthdate` date DEFAULT NULL,
    `ci_hash` varchar(255) NOT NULL,
    `death_verified_at` datetime(6) DEFAULT NULL,
    `di_hash` varchar(255) NOT NULL,
    `door_open_at` datetime(6) DEFAULT NULL,
    `gender` enum('FEMALE','MALE') NOT NULL,
    `last_login_at` datetime(6) DEFAULT NULL,
    `name` varchar(255) DEFAULT NULL,
    `phone_number` varchar(255) DEFAULT NULL,
    `is_admin` tinyint(1) DEFAULT '0',
    `is_deceased` tinyint(1) DEFAULT '0',
    `is_premium` tinyint(1) DEFAULT '0',
    `role` enum('ADMIN','USER') NOT NULL,
    `allow_phone_search` tinyint(1) DEFAULT '0',
    `marketing_consent` tinyint(1) DEFAULT '0',
    `event_noti` tinyint(1) DEFAULT '0',
    `flyer_deleted` tinyint(1) DEFAULT '0',
    `inyeon_acceptance` tinyint(1) DEFAULT '0',
    `inyeon_request` tinyint(1) DEFAULT '0',
    `new_doodle` tinyint(1) DEFAULT '0',
    `new_memo` tinyint(1) DEFAULT '0',
    `obi_app_noti` tinyint(1) DEFAULT '0',
    `obi_sms_noti` tinyint(1) DEFAULT '0',
    `receive_non_relation_obituary` tinyint(1) DEFAULT '0',
    `total_storage` bigint DEFAULT NULL,
    `used_storage` bigint DEFAULT NULL,
    `user_code` varchar(255) DEFAULT NULL,
    `verification_agency` enum('ETC','KAKAO','NAVER','NICE') NOT NULL,
    `door_id` binary(16) DEFAULT NULL,
    `image_id` binary(16) DEFAULT NULL,
    `room_id` binary(16) DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_users_ci_hash` (`ci_hash`),
    UNIQUE KEY `uk_users_userCode` (`user_code`),
    UNIQUE KEY `UKpnhq2qega8m231s5s6nbe4pws` (`door_id`),
    UNIQUE KEY `UK94dj9ry3k3tmcsyg8eatp7vvn` (`image_id`),
    UNIQUE KEY `UKp83d98m3dr9c8qxrmb2wqlrny` (`room_id`),
    CONSTRAINT `FK1bpouvfw13m2trb7hdfo1ibsa` FOREIGN KEY (`door_id`) REFERENCES `door` (`door_id`),
    CONSTRAINT `FK2axhfgsm6sfmo5q3in7po9vxm` FOREIGN KEY (`image_id`) REFERENCES `asset` (`asset_id`),
    CONSTRAINT `FK6m6tw3us7ssc2ua25ua7ygd2y` FOREIGN KEY (`room_id`) REFERENCES `room` (`room_id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;


/*!40103 SET TIME_ZONE=IFNULL(@OLD_TIME_ZONE, 'system') */;
/*!40101 SET SQL_MODE=IFNULL(@OLD_SQL_MODE, '') */;
/*!40014 SET FOREIGN_KEY_CHECKS=IFNULL(@OLD_FOREIGN_KEY_CHECKS, 1) */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40111 SET SQL_NOTES=IFNULL(@OLD_SQL_NOTES, 1) */;
