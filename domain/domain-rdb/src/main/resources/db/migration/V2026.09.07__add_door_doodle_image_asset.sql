-- 문에 붙는 낙서를 벡터 스트로크 배열에서 PNG 한 장으로 바꾼다.
--
-- 기존 구조(doodle 테이블 + doodle_contents json)는 지우개를 쓸 수 없다.
-- 지운다는 것이 「투명 스트로크를 하나 더 얹는다」로 표현되기 때문에, 지울수록 데이터가 늘어난다.
-- 문 하나의 낙서가 무한히 커지는데 화면은 점점 비어 가는, 되돌릴 방법이 없는 구조다.
--
-- 클라이언트가 편집 중에만 스트로크를 메모리에 들고, 저장 시점에 기존 PNG 와 편집 결과를 합성한
-- PNG 한 장을 올린다. 지우개는 BlendMode.clear 로 픽셀을 지우므로 합성 결과의 용량이 줄어든다.
-- 서버는 스트로크를 저장하거나 병합하지 않는다. 진실은 PNG 한 장뿐이다.
--
-- 파일 자체는 asset 이 이미 관리한다. 업로드·삭제·CDN URL·사용 용량 집계가 모두 그쪽에 있어
-- 문에는 「어느 asset 이 이 문의 낙서인가」만 둔다. URL 을 문에 복제하면 asset 이 회수될 때
-- 문에 남은 URL 이 깨진 이미지를 가리킨다.
ALTER TABLE omnibus.door
    ADD COLUMN `doodle_image_asset_id` binary(16) DEFAULT NULL AFTER `eraser_count`,
    ADD CONSTRAINT `fk_door_doodle_image_asset` FOREIGN KEY (`doodle_image_asset_id`) REFERENCES `asset` (`asset_id`);

-- UNIQUE 로 두지 않는다.
-- 한 asset 이 두 문의 낙서가 되는 일은 업로드마다 새 asset 을 만들므로 생기지 않지만,
-- UNIQUE 는 NULL 을 여러 개 허용하므로 얻는 보장이 없는 반면 교체 순서에 제약이 생긴다.
-- FK 가 만드는 인덱스만으로 자산 회수 판정(asset 이 아직 쓰이는지)에 필요한 조회는 충분하다.

-- 기존 벡터 낙서는 백필하지 않는다.
-- 스트로크를 PNG 로 바꾸려면 서버가 캔버스를 렌더링해야 하는데, 좌표가 정규화 값이라
-- 클라이언트가 그리던 것과 같은 그림을 서버에서 재현할 근거가 없다(선 끝 처리·안티에일리어싱·문 영역 비율).
-- 낙서가 없는 문과 같은 상태(doodleImageUrl = null)로 두고, 다음 저장부터 PNG 가 쌓인다.
--
-- doodle 테이블은 남겨 둔다.
-- 코드에서 더 이상 읽지 않지만 지금까지 쌓인 사용자 데이터라, 이 배포가 안정된 뒤
-- 별도 마이그레이션으로 지운다. 테이블이 남아 있어도 ddl-auto: validate 는 문제 삼지 않는다.
