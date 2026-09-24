-- 기본 꾸미기 백필을 카탈로그 이름 기준으로 한 번 더 돌린다.
--
-- V2026.09.05 는 같은 백필을 id 리터럴(UNHEX('6c70bd24...'), UNHEX('0d552a5b...'))로 했다. 그 값은 시드가 이름에서
-- 유도한 UUID 라(UUID.nameUUIDFromBytes('door_decoration:<key>')) 시드를 거쳐 채운 환경에서만 맞는다. 시드 key 가
-- 바뀌었거나 카탈로그를 다른 경로로 채운 환경에서는 JOIN 이 비어 0 행으로 끝났고, 그런 문은 지금도 꾸미기가 비어 있다.
--
-- 이미 적용된 V2026.09.05 를 고치면 체크섬이 깨지므로 스크립트를 새로 둔다. 이름으로 다시 찾아, 아직 비어 있는 문만 채운다.
-- 이름은 응답과 꾸미기 탭에 그대로 나가는 값이라 DoorFacade 의 DEFAULT_HANDLE_NAME / DEFAULT_PAINT_NAME 과 같은 값을 본다.
--
-- 이름이 같은 행이 둘 이상이면 door_element_id 가 가장 작은 하나로 고정한다. 문마다 다른 손잡이가 붙는 것보다는
-- 하나로 몰리는 편이 낫다. 카탈로그 행이 없으면 서브쿼리가 NULL 이라 UPDATE 가 0 행으로 끝나고, 실패하지 않는다.

-- 1) 문은 있는데 꾸미기 행 자체가 없는 경우를 먼저 만든다. V2026.09.05 이후에 생긴 문을 위한 것이다.
INSERT INTO omnibus.current_door_decoration (`current_door_decoration`)
SELECT d.door_id
FROM omnibus.door d
         LEFT JOIN omnibus.current_door_decoration cdd
                   ON cdd.`current_door_decoration` = d.door_id
WHERE cdd.`current_door_decoration` IS NULL;

-- 2) 손잡이 — 저장된 layout 이 없으므로 카탈로그의 position/size 를 그대로 옮긴다.
--    CurrentHandleParam.toEntity(handle) 가 만드는 JSON 과 같은 모양이어야 응답 계약(HandleLayoutContractTest)이 유지된다.
UPDATE omnibus.current_door_decoration cdd
    JOIN omnibus.door_decoration handle
    ON handle.door_element_id = (SELECT MIN(h.door_element_id)
                                 FROM omnibus.door_decoration h
                                 WHERE h.name = '클래식 손잡이'
                                   AND h.door_element_type = 'handle')
SET cdd.handle_element_id     = handle.door_element_id,
    cdd.current_handle_setting = JSON_OBJECT(
            'position', JSON_OBJECT('dx', handle.handle_dx, 'dy', handle.handle_dy),
            'size', COALESCE(handle.`size`, JSON_OBJECT()))
WHERE cdd.handle_element_id IS NULL;

-- 3) 페인트 — 손잡이 이미지는 페인트의 handleColorName 에 맞는 variant 로 고른다.
--    손잡이만 채우고 페인트를 비워 두면 기본 손잡이 이미지와 문 색이 어긋난다.
UPDATE omnibus.current_door_decoration cdd
    JOIN omnibus.door_decoration paint
    ON paint.door_element_id = (SELECT MIN(p.door_element_id)
                                FROM omnibus.door_decoration p
                                WHERE p.name = '퍼플 도어'
                                  AND p.door_element_type = 'paint')
SET cdd.paint_element_id     = paint.door_element_id,
    cdd.current_paint_setting = JSON_OBJECT(
            'handleColorName', paint.handle_color_name,
            'aspectRatio', paint.paint_aspect_ratio)
WHERE cdd.paint_element_id IS NULL;

-- 이미 꾸민 문은 건드리지 않는다. WHERE 의 IS NULL 이 그 경계다.
-- V2026.09.05 에서 이미 채워진 문도 같은 이유로 그대로 지나간다.
