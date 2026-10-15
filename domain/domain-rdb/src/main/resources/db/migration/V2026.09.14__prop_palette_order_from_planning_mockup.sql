-- LSH
-- 소품 색상 팔레트를 기획 시안(my room 방 꾸미기 tab1~tab7)의 순서로 옮긴다.
--
-- 1) 무엇이 어긋나 있었나
--    앱은 팔레트의 배열 위치(colorIndex)로 색을 고르고, 소품 탭 썸네일과 방에 놓이는 그림은
--    소품 행의 image_id 하나로 그린다. 그래서 팔레트 첫 자리와 소품의 그림은 늘 같은 색이어야 한다.
--
--    V2026.09.11 이 이 규칙을 세우면서 「첫 자리 = _0 그림 = DEFAULT 옵션」으로 맞췄다. 규칙 자체는
--    맞았지만 맞춘 방향이 기획과 반대였다. 기획이 정한 첫 색은 _0 그림이 아니다.
--
--      소품            기획의 첫 색      지금 첫 자리      바꿀 그림
--      ------------------------------------------------------------------
--      Desk & Chair    갈색 BROWN        검정 DEFAULT      desk_chair_brown
--      Book Shelf      갈색 BROWN        검정 DEFAULT      book_shelf_brown
--      Wall Clock      민트 MINT         검정 DEFAULT      clock_mint
--
--    나머지 네 소품(Address Book · Rug · Floor Lamp · Lamp)은 기획의 첫 색이 _0 그림이라 그대로다.
--
--    옵션 이름 DEFAULT 는 「기본색」이 아니라 _0 그림을 쓰는 색을 가리키는 옛 이름이다. 이름을 바꾸면
--    이미 저장된 방의 selectedColorName 과 어긋나므로 자리만 옮기고 이름은 그대로 둔다.
--
-- 2) 시드(seed-launcher)가 있는데 왜 마이그레이션이 필요한가
--    시드는 카탈로그만 덮는다. 이미 꾸며 둔 방이 저장해 둔 colorIndex 는 시드가 모른다. 자리를 옮기고
--    저장된 값을 그대로 두면, 검정 책상을 골라 둔 사람의 방이 다음 접속에 갈색으로 바뀐다.
--    카탈로그와 사용자 데이터는 같은 시점에 함께 움직여야 해서 둘 다 여기서 한다.
--
--    시드가 아직 돌지 않은 환경에서도 이 파일만으로 결과가 같아야 하므로 카탈로그도 함께 옮긴다.
--    나중에 시드가 돌면 같은 값을 다시 덮는다.
--
-- 3) 아이디를 적지 않는다
--    소품 이름과 옵션 이름으로만 고른다. 이름은 앱·기획·서버가 함께 쓰는 값이라 리뷰어가 눈으로 확인할
--    수 있고, UUID 를 적어 두면 명세가 바뀔 때 조용히 낡는다. V2026.09.11 과 같은 방식이다.

-- ---------------------------------------------------------------------------
-- 자리를 옮길 세 소품의 색상 변형.
-- ---------------------------------------------------------------------------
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

-- ---------------------------------------------------------------------------
-- 1. 팔레트 자리.
--
-- 이름으로 자리를 못 박으므로 두 번 돌려도 결과가 같다. 세 소품 모두 0 번과 1 번만 맞바꾸고
-- 2 번(WHITE) · 3 번(BEIGE)은 그대로 둔다.
-- ---------------------------------------------------------------------------
UPDATE `interior_variant_option` `option`
  JOIN `palette_reorder_target` `target`
    ON `target`.`interior_variant_id` = `option`.`interior_variant_id`
   SET `option`.`option_sort_order` = CASE `option`.`option_name`
        WHEN 'BROWN'   THEN 0
        WHEN 'MINT'    THEN 0
        WHEN 'DEFAULT' THEN 1
        WHEN 'WHITE'   THEN 2
        WHEN 'BEIGE'   THEN 3
        ELSE `option`.`option_sort_order` END;

-- ---------------------------------------------------------------------------
-- 2. 변형의 기본 옵션 이름.
--
-- 방에 소품을 처음 놓을 때 서버가 이 값을 selectedColorName 으로 심는다(CurrentPropParam).
-- 첫 자리와 다른 이름이 남아 있으면 서버가 심는 색과 앱이 그리는 색이 갈린다.
-- ---------------------------------------------------------------------------
UPDATE `interior_variant` `variant`
  JOIN `palette_reorder_target` `target`
    ON `target`.`interior_variant_id` = `variant`.`interior_variant_id`
  JOIN `interior_variant_option` `head`
    ON `head`.`interior_variant_id` = `variant`.`interior_variant_id`
   AND `head`.`option_sort_order` = 0
   SET `variant`.`variant_default_option_name` = `head`.`option_name`;

-- ---------------------------------------------------------------------------
-- 3. 소품 대표 이미지.
--
-- 세 소품만이 아니라 변형이 붙은 소품 전부를 팔레트 첫 색에 맞춘다. 「소품의 그림 = 팔레트 첫 색」이
-- 규칙이고, 규칙대로 쓰면 이미 맞는 행은 제자리를 다시 쓴다. 세 개만 적으면 다음에 어긋나는 소품이
-- 생겼을 때 또 한 벌을 적어야 한다.
-- ---------------------------------------------------------------------------
UPDATE `interior` `prop`
  JOIN `interior_variant_option` `head`
    ON `head`.`interior_variant_id` = `prop`.`interior_variant_id`
   AND `head`.`option_sort_order` = 0
   SET `prop`.`image_id` = `head`.`image_id`
 WHERE `prop`.`INTERIOR_TYPE` = 'prop';

-- ---------------------------------------------------------------------------
-- 4. 이미 꾸며 둔 방이 고른 색.
--
-- 세 소품 모두 0 번과 1 번만 맞바꿨으므로 저장된 colorIndex 도 0 <-> 1 로 뒤집으면(1 - x) 사용자가
-- 보던 색이 그대로 남는다. 2 번 이상은 자리가 그대로라 건드리지 않는다.
--
-- colorIndex 는 앱이 쓰는 키라 서버가 만들지 않는다. 키가 없는 방은 그대로 둔다.
--
-- 이 문장만은 여러 번 돌리면 안 된다(돌릴 때마다 다시 뒤집힌다). 버전이 매겨진 마이그레이션이라
-- Flyway 가 한 번만 실행한다. 1 ~ 3 은 값을 못 박아 여러 번 돌려도 결과가 같다.
-- ---------------------------------------------------------------------------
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

-- ---------------------------------------------------------------------------
-- 함께 저장돼 있는 selectedColorName 은 건드리지 않는다.
--
-- 색 이름은 바뀌지 않았다(BROWN 은 여전히 BROWN 이다). 자리만 옮겼으므로 이름으로 색을 고르는
-- 클라이언트에게는 아무 일도 일어나지 않아야 맞다. 여기서 이름까지 자리에 맞춰 다시 쓰면,
-- 이름으로 그리는 클라이언트에게는 그 순간 사용자가 고른 색이 바뀐다.
--
-- 자리만 옮기면 이름으로 그리는 쪽은 그대로고 자리로 그리는 쪽은 위에서 지켜진다. 서버는
-- selectedColorName 을 소품을 처음 놓을 때 심기만 하고 읽지 않으므로, 값이 자리와 잠시 어긋나도
-- 서버 동작에는 영향이 없다. 다음 저장에서 앱이 두 값을 함께 다시 실어 보낸다.
-- V2026.09.11 도 자리만 옮겼다.
-- ---------------------------------------------------------------------------

DROP TEMPORARY TABLE `palette_reorder_target`;
