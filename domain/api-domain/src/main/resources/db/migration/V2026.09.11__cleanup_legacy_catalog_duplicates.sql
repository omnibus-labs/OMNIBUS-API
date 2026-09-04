-- LSH
-- 무작위 아이디로 심긴 옛 꾸미기 카탈로그 중복 행을 정리하고, 색상 팔레트 첫 자리를 기본색으로 돌린다.
--
-- 1) 왜 중복이 생겼나
--    2026-08-22 이전 시드(seed-launcher)는 행을 넣을 때마다 UUID.randomUUID() 로 기본키를
--    만들고 그냥 INSERT 했다. 같은 카탈로그라도 시드를 돌릴 때마다 기본키가 달라 매번
--    전부 새로 들어갔다. 시드를 n 번 돌린 환경에는 벽·바닥·소품·페인트·손잡이·표지판이
--    n 벌씩 쌓여 있다. asset 도 같은 이유로 n 벌이며 그쪽은 V2026.09.12 가 맡는다.
--
--    지금 시드는 명세(seed/resources.yml)의 key 에서 기본키를 유도해 몇 번을 돌려도 같은
--    행이 된다. 다만 새 시드는 자기가 만든 행만 알고 있어서, 옛 무작위 아이디 행에는
--    손을 대지 못한다. 그래서 여기서 한 번에 걷어낸다.
--
--    증상은 세 가지로 나타났다.
--      - 꾸미기 탭에 같은 아이템이 여러 번 뜬다.
--      - 옛 행은 display_order 가 0(V2026.08.23 이 넣은 기본값)이라 정본과 자리가 겹치고,
--        같은 값끼리는 순서가 보장되지 않아 탭 순서가 재기동마다 달라진다.
--      - GET /api/interior 응답이 실제 카탈로그보다 몇 배로 커진다.
--
-- 2) 무엇을 옛 행으로 보나 — 아이디 목록을 적지 않는다
--    정본의 기본키는 UUID.nameUUIDFromBytes("interior:BOOK_SHELF") 처럼 명세의 key 에서
--    유도한 값이라 고정이다. 하지만 그 30 개를 SQL 에 적어 두면 리뷰어가 값이 맞는지
--    확인할 길이 없고, 명세가 늘면 조용히 낡는다. 그래서 값 대신 성질로 가른다.
--
--    지금 시드는 asset 의 저장 이름을 그 asset 의 아이디로 짓는다.
--
--        storedFileName = assetId.toString() + fileName        (SeedResource#of)
--
--    그래서 「지금 시드가 만든 asset」은 file_name 앞 36 자가 자기 asset_id 와 같다.
--    옛 시드는 아이디와 이름 앞자리를 각각 따로 뽑았으므로(FileCommand#of) 둘이 다르다.
--
--    카탈로그 행은 반드시 asset 을 하나 가리키므로, 이 성질이 그대로 카탈로그에 옮겨붙는다.
--      - 정본 카탈로그 행  -> 정본 asset 을 가리킨다
--      - 옛 카탈로그 행    -> 옛 asset 을 가리킨다
--
--    관리자가 POST /api/interior 로 직접 만든 행은 사용자가 올린 asset(uploader_id 있음)을
--    가리키므로 uploader_id IS NULL 조건에서 빠진다. 운영이 손으로 넣은 것은 건드리지 않는다.
--
-- 3) 지우기 전에 사용자 데이터를 정본으로 옮긴다
--    이미 꾸며 둔 방과 문이 옛 행을 참조하고 있다. 그냥 지우면 외래키에 걸리거나 사용자가
--    골라 둔 벽·소품이 사라진다. 소품과 문 장식은 이름이 그대로라 이름으로 잇는다.
--    벽과 바닥만 이름이 바뀌어("string" -> 베이지, "베이지 체크" -> 체크) 따로 잇는다.
--
-- 4) 색상 팔레트 첫 자리
--    앱은 소품 탭 썸네일을 팔레트 첫 색(colorIndex 0)으로 그리는데, 소품이 들고 있는
--    image 는 기본색(_0)이다. 책상·책장·시계 세 종은 첫 자리가 기본색이 아니어서 탭에 뜨는
--    색과 방에 놓이는 그림의 색이 달랐다. 명세를 고쳤고, 여기서는 이미 들어간 행의 순서와
--    이미 꾸며 둔 방이 저장해 둔 colorIndex 를 같이 옮긴다.
--
-- MySQL 은 한 문장에서 같은 임시 테이블을 두 번 열지 못한다. 그래서 옛 행과 정본을 각각
-- 다른 임시 테이블에 담아, 어느 문장에서도 한 번씩만 참조한다.

-- ---------------------------------------------------------------------------
-- 옛 행과 정본을 가른다.
-- ---------------------------------------------------------------------------
CREATE TEMPORARY TABLE `legacy_interior` (
    `interior_id`   binary(16)  NOT NULL,
    `interior_type` varchar(31) NOT NULL,
    `name`          varchar(255),
    PRIMARY KEY (`interior_id`)
);

INSERT INTO `legacy_interior` (`interior_id`, `interior_type`, `name`)
SELECT `i`.`interior_id`, `i`.`INTERIOR_TYPE`, `i`.`name`
  FROM `interior` `i`
  JOIN `asset` `img` ON `img`.`asset_id` = `i`.`image_id`
 WHERE `img`.`uploader_id` IS NULL
   AND `img`.`file_name` IS NOT NULL
   AND CHAR_LENGTH(`img`.`file_name`) > 36
   AND LEFT(`img`.`file_name`, 36) <> BIN_TO_UUID(`img`.`asset_id`);

CREATE TEMPORARY TABLE `canonical_interior` (
    `interior_id`   binary(16)  NOT NULL,
    `interior_type` varchar(31) NOT NULL,
    `name`          varchar(255),
    `display_order` int         NOT NULL,
    PRIMARY KEY (`interior_id`)
);

INSERT INTO `canonical_interior` (`interior_id`, `interior_type`, `name`, `display_order`)
SELECT `i`.`interior_id`, `i`.`INTERIOR_TYPE`, `i`.`name`, `i`.`display_order`
  FROM `interior` `i`
  JOIN `asset` `img` ON `img`.`asset_id` = `i`.`image_id`
 WHERE `img`.`uploader_id` IS NULL
   AND `img`.`file_name` IS NOT NULL
   AND CHAR_LENGTH(`img`.`file_name`) > 36
   AND LEFT(`img`.`file_name`, 36) = BIN_TO_UUID(`img`.`asset_id`);

CREATE TEMPORARY TABLE `legacy_decoration` (
    `door_element_id`   binary(16)  NOT NULL,
    `door_element_type` varchar(31) NOT NULL,
    `name`              varchar(255),
    PRIMARY KEY (`door_element_id`)
);

INSERT INTO `legacy_decoration` (`door_element_id`, `door_element_type`, `name`)
SELECT `d`.`door_element_id`, `d`.`DOOR_ELEMENT_TYPE`, `d`.`name`
  FROM `door_decoration` `d`
  JOIN `asset` `img` ON `img`.`asset_id` = `d`.`image_id`
 WHERE `img`.`uploader_id` IS NULL
   AND `img`.`file_name` IS NOT NULL
   AND CHAR_LENGTH(`img`.`file_name`) > 36
   AND LEFT(`img`.`file_name`, 36) <> BIN_TO_UUID(`img`.`asset_id`);

CREATE TEMPORARY TABLE `canonical_decoration` (
    `door_element_id`   binary(16)  NOT NULL,
    `door_element_type` varchar(31) NOT NULL,
    `name`              varchar(255),
    PRIMARY KEY (`door_element_id`)
);

INSERT INTO `canonical_decoration` (`door_element_id`, `door_element_type`, `name`)
SELECT `d`.`door_element_id`, `d`.`DOOR_ELEMENT_TYPE`, `d`.`name`
  FROM `door_decoration` `d`
  JOIN `asset` `img` ON `img`.`asset_id` = `d`.`image_id`
 WHERE `img`.`uploader_id` IS NULL
   AND `img`.`file_name` IS NOT NULL
   AND CHAR_LENGTH(`img`.`file_name`) > 36
   AND LEFT(`img`.`file_name`, 36) = BIN_TO_UUID(`img`.`asset_id`);

-- ---------------------------------------------------------------------------
-- 옛 행 -> 정본 대응표.
-- ---------------------------------------------------------------------------
CREATE TEMPORARY TABLE `legacy_catalog_alias` (
    `legacy_id`    binary(16) NOT NULL,
    `canonical_id` binary(16) NOT NULL,
    PRIMARY KEY (`legacy_id`)
);

-- 소품: 이름이 그대로라 이름으로 잇는다.
INSERT IGNORE INTO `legacy_catalog_alias` (`legacy_id`, `canonical_id`)
SELECT `l`.`interior_id`, `c`.`interior_id`
  FROM `legacy_interior` `l`
  JOIN `canonical_interior` `c`
    ON `c`.`interior_type` = `l`.`interior_type`
   AND `c`.`name` = `l`.`name`;

-- 벽·바닥: 이름이 바뀌었다. 옛 이름이 정본 이름을 품고 있으면 그리로 잇는다
-- ("베이지 체크" -> 체크). 이미 이어진 행은 기본키에 걸려 IGNORE 로 넘어간다.
INSERT IGNORE INTO `legacy_catalog_alias` (`legacy_id`, `canonical_id`)
SELECT `l`.`interior_id`, `c`.`interior_id`
  FROM `legacy_interior` `l`
  JOIN `canonical_interior` `c`
    ON `c`.`interior_type` = `l`.`interior_type`
   AND `l`.`name` LIKE CONCAT('%', `c`.`name`, '%')
 WHERE `l`.`interior_type` IN ('wall', 'floor');

-- 그래도 이름으로 잇지 못한 벽·바닥("string")은 그 갈래의 첫 항목으로 보낸다.
-- 첫 항목은 명세가 정한 노출 순서의 맨 앞이며, 벽은 베이지 · 바닥은 무늬 없음이다.
-- 갈래별 첫 자리를 먼저 구한다. canonical_interior 를 한 문장에서 두 번 열 수 없어 단계를 나눈다.
CREATE TEMPORARY TABLE `canonical_head_order` (
    `interior_type` varchar(31) NOT NULL,
    `first_order`   int         NOT NULL,
    PRIMARY KEY (`interior_type`)
);

INSERT INTO `canonical_head_order` (`interior_type`, `first_order`)
SELECT `interior_type`, MIN(`display_order`)
  FROM `canonical_interior`
 WHERE `interior_type` IN ('wall', 'floor')
 GROUP BY `interior_type`;

CREATE TEMPORARY TABLE `canonical_first_of_kind` (
    `interior_type` varchar(31) NOT NULL,
    `interior_id`   binary(16)  NOT NULL,
    PRIMARY KEY (`interior_type`)
);

-- 첫 자리가 여럿이면(정본에는 없지만) 아이디가 작은 쪽으로 정한다. 실행마다 같은 결과가 나와야 한다.
INSERT INTO `canonical_first_of_kind` (`interior_type`, `interior_id`)
SELECT `c`.`interior_type`, MIN(`c`.`interior_id`)
  FROM `canonical_interior` `c`
  JOIN `canonical_head_order` `head`
    ON `head`.`interior_type` = `c`.`interior_type`
   AND `head`.`first_order` = `c`.`display_order`
 GROUP BY `c`.`interior_type`;

INSERT IGNORE INTO `legacy_catalog_alias` (`legacy_id`, `canonical_id`)
SELECT `l`.`interior_id`, `head`.`interior_id`
  FROM `legacy_interior` `l`
  JOIN `canonical_first_of_kind` `head` ON `head`.`interior_type` = `l`.`interior_type`;

-- 문 장식(페인트·손잡이·표지판): 이름이 그대로라 이름으로 잇는다.
INSERT IGNORE INTO `legacy_catalog_alias` (`legacy_id`, `canonical_id`)
SELECT `l`.`door_element_id`, `c`.`door_element_id`
  FROM `legacy_decoration` `l`
  JOIN `canonical_decoration` `c`
    ON `c`.`door_element_type` = `l`.`door_element_type`
   AND `c`.`name` = `l`.`name`;

-- 지울 옛 소품이 물고 있는 색상 변형. interior 를 지운 뒤에는 찾을 길이 없어 먼저 담아 둔다.
CREATE TEMPORARY TABLE `legacy_variant_purge` (
    `interior_variant_id` binary(16) NOT NULL,
    PRIMARY KEY (`interior_variant_id`)
);

INSERT IGNORE INTO `legacy_variant_purge` (`interior_variant_id`)
SELECT `i`.`interior_variant_id`
  FROM `interior` `i`
  JOIN `legacy_interior` `l` ON `l`.`interior_id` = `i`.`interior_id`
 WHERE `i`.`interior_variant_id` IS NOT NULL;

-- ---------------------------------------------------------------------------
-- 사용자 데이터를 정본으로 옮긴다.
-- ---------------------------------------------------------------------------

-- 방의 벽·바닥.
UPDATE `current_interior` `ci`
  JOIN `legacy_catalog_alias` `alias` ON `alias`.`legacy_id` = `ci`.`wall_id`
   SET `ci`.`wall_id` = `alias`.`canonical_id`;

UPDATE `current_interior` `ci`
  JOIN `legacy_catalog_alias` `alias` ON `alias`.`legacy_id` = `ci`.`floor_id`
   SET `ci`.`floor_id` = `alias`.`canonical_id`;

-- 방에 놓인 소품. (prop_id, current_interior_id) 가 기본키라, 같은 방에 정본이 이미 놓여
-- 있거나 같은 소품이 여러 벌 놓여 있으면 한 자리로 모을 수 없다. IGNORE 로 옮길 수 있는
-- 것만 옮기고, 자리를 얻지 못해 옛 행으로 남은 것은 곧바로 버린다. 같은 소품이 한 방에
-- 두 번 놓일 수는 없으므로 버려도 사용자가 잃는 것은 없다.
UPDATE IGNORE `current_prop` `cp`
  JOIN `legacy_catalog_alias` `alias` ON `alias`.`legacy_id` = `cp`.`prop_id`
   SET `cp`.`prop_id` = `alias`.`canonical_id`;

DELETE `cp`
  FROM `current_prop` `cp`
  JOIN `legacy_catalog_alias` `alias` ON `alias`.`legacy_id` = `cp`.`prop_id`;

-- 문에 칠한 페인트와 달린 손잡이.
UPDATE `current_door_decoration` `cdd`
  JOIN `legacy_catalog_alias` `alias` ON `alias`.`legacy_id` = `cdd`.`paint_element_id`
   SET `cdd`.`paint_element_id` = `alias`.`canonical_id`;

UPDATE `current_door_decoration` `cdd`
  JOIN `legacy_catalog_alias` `alias` ON `alias`.`legacy_id` = `cdd`.`handle_element_id`
   SET `cdd`.`handle_element_id` = `alias`.`canonical_id`;

-- 문에 붙인 표지판. 기본키가 (sign_element_id, current_door_decoration) 라 소품과 사정이 같다.
UPDATE IGNORE `current_sign` `cs`
  JOIN `legacy_catalog_alias` `alias` ON `alias`.`legacy_id` = `cs`.`sign_element_id`
   SET `cs`.`sign_element_id` = `alias`.`canonical_id`;

DELETE `cs`
  FROM `current_sign` `cs`
  JOIN `legacy_catalog_alias` `alias` ON `alias`.`legacy_id` = `cs`.`sign_element_id`;

-- ---------------------------------------------------------------------------
-- 옛 카탈로그 행을 지운다. 외래키 때문에 자식부터 지운다.
-- ---------------------------------------------------------------------------
DELETE `hv`
  FROM `handle_variant` `hv`
  JOIN `legacy_decoration` `l` ON `l`.`door_element_id` = `hv`.`handle_id`;

DELETE `option`
  FROM `interior_variant_option` `option`
  JOIN `legacy_variant_purge` `purge` ON `purge`.`interior_variant_id` = `option`.`interior_variant_id`;

DELETE `i`
  FROM `interior` `i`
  JOIN `legacy_interior` `l` ON `l`.`interior_id` = `i`.`interior_id`;

DELETE `variant`
  FROM `interior_variant` `variant`
  JOIN `legacy_variant_purge` `purge` ON `purge`.`interior_variant_id` = `variant`.`interior_variant_id`;

DELETE `d`
  FROM `door_decoration` `d`
  JOIN `legacy_decoration` `l` ON `l`.`door_element_id` = `d`.`door_element_id`;

-- ---------------------------------------------------------------------------
-- 색상 팔레트 첫 자리를 기본색으로 돌린다.
-- ---------------------------------------------------------------------------

-- 자리를 바꿀 세 소품의 색상 변형. 이름으로 고른다 — 소품 이름은 앱과 기획이 함께 쓰는 값이라
-- 아이디보다 확인하기 쉽다.
CREATE TEMPORARY TABLE `palette_reorder_target` (
    `interior_variant_id` binary(16) NOT NULL,
    PRIMARY KEY (`interior_variant_id`)
);

INSERT IGNORE INTO `palette_reorder_target` (`interior_variant_id`)
SELECT `i`.`interior_variant_id`
  FROM `interior` `i`
 WHERE `i`.`INTERIOR_TYPE` = 'prop'
   AND `i`.`interior_variant_id` IS NOT NULL
   AND `i`.`name` IN ('Desk & Chair', 'Book Shelf', 'Wall Clock');

-- 기본색을 첫 자리로 올리고, 첫 자리에 있던 색을 그 다음으로 내린다.
-- 이름으로 자리를 못 박아 두 번 돌려도 결과가 같다.
UPDATE `interior_variant_option` `option`
  JOIN `palette_reorder_target` `target`
    ON `target`.`interior_variant_id` = `option`.`interior_variant_id`
   SET `option`.`option_sort_order` = CASE `option`.`option_name`
        WHEN 'DEFAULT' THEN 0
        WHEN 'BROWN'   THEN 1
        WHEN 'MINT'    THEN 1
        WHEN 'WHITE'   THEN 2
        WHEN 'BEIGE'   THEN 3
        ELSE `option`.`option_sort_order` END;

-- 이미 꾸며 둔 방이 고른 색을 그대로 유지한다.
--
-- 세 소품 모두 0 번과 1 번 자리만 맞바꿨으므로 저장된 colorIndex 도 0 <-> 1 로 뒤집으면 된다
-- (1 - x). 2 번 이상은 자리가 그대로라 건드리지 않는다. colorIndex 는 앱이 쓰는 키라 서버가
-- 만들지 않으므로, 키가 없는 방은 그대로 둔다.
--
-- 이 문장만은 여러 번 돌리면 안 된다(돌릴 때마다 다시 뒤집힌다). 버전이 매겨진
-- 마이그레이션이라 Flyway 가 한 번만 실행한다.
UPDATE `current_prop` `cp`
  JOIN `interior` `prop` ON `prop`.`interior_id` = `cp`.`prop_id`
  JOIN `palette_reorder_target` `target`
    ON `target`.`interior_variant_id` = `prop`.`interior_variant_id`
   SET `cp`.`current_wall_settings` = JSON_SET(
        `cp`.`current_wall_settings`,
        '$.colorIndex',
        1 - CAST(JSON_EXTRACT(`cp`.`current_wall_settings`, '$.colorIndex') AS UNSIGNED))
 WHERE JSON_CONTAINS_PATH(`cp`.`current_wall_settings`, 'one', '$.colorIndex')
   AND CAST(JSON_EXTRACT(`cp`.`current_wall_settings`, '$.colorIndex') AS UNSIGNED) IN (0, 1);

DROP TEMPORARY TABLE `palette_reorder_target`;
DROP TEMPORARY TABLE `legacy_variant_purge`;
DROP TEMPORARY TABLE `canonical_first_of_kind`;
DROP TEMPORARY TABLE `canonical_head_order`;
DROP TEMPORARY TABLE `legacy_catalog_alias`;
DROP TEMPORARY TABLE `canonical_decoration`;
DROP TEMPORARY TABLE `legacy_decoration`;
DROP TEMPORARY TABLE `canonical_interior`;
DROP TEMPORARY TABLE `legacy_interior`;
