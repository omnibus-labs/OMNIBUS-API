-- 꾸미기를 한 번도 저장하지 않은 문에 기본 손잡이·페인트를 채운다.
--
-- 문 생성(DoorFacade.createDoor)이 기본 꾸미기를 버리고 빈 행만 남겨 왔다. 그래서 저장 이력이 없는 사용자의 문은
-- GET /api/door/by-user/{id} · /api/door/universe · GET /api/mydoor 에서 currentHandle / currentPaint 가
-- null 로 내려가고, 화면마다 서로 다른 클라이언트 fallback 이 그려졌다.
-- 생성 경로는 코드에서 고쳤지만 이미 만들어진 문은 그대로라, 여기서 한 번 채운다.
--
-- 기본값은 시드 카탈로그의 「클래식 손잡이」와 「퍼플 도어」다. 시드는 기본키를 이름에서 유도하므로
-- (UUID.nameUUIDFromBytes('door_decoration:<key>')) 값이 고정이고, 아래 리터럴은 각각
--   클래식_손잡이 -> 6c70bd24-77dd-3381-b83e-319cbdceda46
--   퍼플_도어     -> 0d552a5b-1c00-396f-8e98-6ee20d7f6c61
-- 이다. CurrentHandleParam / CurrentPaintParam 의 기본 id 와 같은 값을 봐야 한다.
--
-- 카탈로그 행이 없는 환경(시드 미적용)에서는 JOIN 이 비어 0 행으로 끝난다. 마이그레이션이 실패하지 않는다.

-- 1) 문은 있는데 꾸미기 행 자체가 없는 경우를 먼저 만든다.
--    현재 코드 경로에서는 나올 수 없지만, 없으면 이어지는 UPDATE 가 이 문을 건너뛴다.
INSERT INTO omnibus.current_door_decoration (`current_door_decoration`)
SELECT d.door_id
FROM omnibus.door d
         LEFT JOIN omnibus.current_door_decoration cdd
                   ON cdd.`current_door_decoration` = d.door_id
WHERE cdd.`current_door_decoration` IS NULL;

-- 2) 손잡이 — 저장된 layout 이 없으므로 카탈로그의 position/size 를 그대로 옮긴다.
--    CurrentHandleParam.toEntity(handle) 가 만드는 JSON 과 같은 모양이어야 응답 계약
--    (HandleLayoutContractTest)이 유지된다.
UPDATE omnibus.current_door_decoration cdd
    JOIN omnibus.door_decoration handle
    ON handle.door_element_id = UNHEX('6c70bd2477dd3381b83e319cbdceda46')
SET cdd.handle_element_id = handle.door_element_id,
    cdd.current_handle_setting = JSON_OBJECT(
            'position', JSON_OBJECT('dx', handle.handle_dx, 'dy', handle.handle_dy),
            'size', COALESCE(handle.`size`, JSON_OBJECT()))
WHERE cdd.handle_element_id IS NULL;

-- 3) 페인트 — 손잡이 이미지는 페인트의 handleColorName 에 맞는 variant 로 고른다.
--    손잡이만 채우고 페인트를 비워 두면 기본 손잡이 이미지와 문 색이 어긋난다.
UPDATE omnibus.current_door_decoration cdd
    JOIN omnibus.door_decoration paint
    ON paint.door_element_id = UNHEX('0d552a5b1c00396f8e986ee20d7f6c61')
SET cdd.paint_element_id = paint.door_element_id,
    cdd.current_paint_setting = JSON_OBJECT(
            'handleColorName', paint.handle_color_name,
            'aspectRatio', paint.paint_aspect_ratio)
WHERE cdd.paint_element_id IS NULL;

-- 이미 꾸민 문은 건드리지 않는다. WHERE 의 IS NULL 이 그 경계다.
-- handle 만 고르고 paint 를 고르지 않은(또는 그 반대) 문은 비어 있는 쪽만 채워진다.
