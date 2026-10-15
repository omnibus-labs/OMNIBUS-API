-- 이미 꾸며 둔 방의 벽 테마 인덱스와 바닥 무늬 인덱스를 카탈로그에서 채운다.
--
-- 앱은 바닥 무늬 「색」을 벽 테마 인덱스로 정한다. 지금까지 방 설정에는 이 값이 없어,
-- 앱이 GET /interior 카탈로그를 따로 받아 wallId 로 되짚어야 했다. 카탈로그를 못 받은
-- 클라이언트(웹·썸네일)와 캐시가 낡은 클라이언트는 전부 0(베이지)으로 그렸고, 그래서
-- 같은 방을 주인과 방문자가 다른 색으로 봤다.
--
-- 이제 저장 시점에 서버가 wallId 로 테마를 붙여 주지만, 그것만으로는 이미 저장된 방이
-- 다시 저장될 때까지 값이 비어 있다. 사용자가 다시 꾸미기를 눌러야 고쳐지는 셈이라
-- 여기서 한 번에 채운다.
--
-- 값의 출처는 카탈로그 한 곳뿐이다. 벽은 interior.wall_ui_properties -> themeIndex,
-- 바닥은 interior.floor_pattern -> floorPatternIndex 다. 벽·바닥은 단일 테이블 상속이라
-- 같은 interior 테이블에 있다.
--
-- 카탈로그에 값이 없으면 0 으로 둔다. 앱이 값을 못 읽었을 때 쓰던 기본값과 같아,
-- 백필 전후로 화면이 달라지지 않는다.
--
-- JSON_SET 은 있는 키를 덮고 없는 키를 만든다. 나머지 키(aspectRatio, name, floorType)는
-- 건드리지 않으므로 여러 번 돌려도 결과가 같다.

UPDATE `current_interior` `ci`
    JOIN `interior` `wall` ON `wall`.`interior_id` = `ci`.`wall_id`
SET `ci`.`current_wall_settings` = JSON_SET(
        COALESCE(`ci`.`current_wall_settings`, JSON_OBJECT()),
        '$.themeIndex',
        CAST(COALESCE(JSON_EXTRACT(`wall`.`wall_ui_properties`, '$.themeIndex'), 0) AS UNSIGNED))
WHERE `ci`.`wall_id` IS NOT NULL;

UPDATE `current_interior` `ci`
    JOIN `interior` `floor` ON `floor`.`interior_id` = `ci`.`floor_id`
SET `ci`.`current_floor_settings` = JSON_SET(
        COALESCE(`ci`.`current_floor_settings`, JSON_OBJECT()),
        '$.floorPatternIndex',
        CAST(COALESCE(JSON_EXTRACT(`floor`.`floor_pattern`, '$.floorPatternIndex'), 0) AS UNSIGNED))
WHERE `ci`.`floor_id` IS NOT NULL;
