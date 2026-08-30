-- 전단지(광고지) 카탈로그와 문에 붙은 전단지 테이블 추가.
--
-- 문 주인이 12시간 동안 접속하지 않으면 그 문에 전단지가 한 장씩 붙는다.
-- 붙은 위치와 이미지는 서버가 정해 저장하며, MyDoor 와 Feed 가 같은 좌표로 그린다.
-- 클라이언트가 좌표를 만들면 화면마다 전단지가 옮겨 다녀 「같은 문」으로 보이지 않는다.
--
-- 세 테이블로 나눈 이유는 유료 광고 도입 때문이다.
--   ad_campaign — 광고주 단위. 예산·가중치·게재 기간이 여기 붙는다.
--   ad_image    — 실제로 붙는 이미지 한 종. 캠페인에 속하거나(유료), 속하지 않는다(운영자 테스트용).
--   door_ad     — 「이 문에 이 이미지가 이 좌표로 붙어 있다」는 한 장. 같은 이미지가 여러 장 붙을 수 있다.
--
-- 1차는 ad_campaign 을 쓰지 않는다. 운영자 테스트 이미지 2종이 campaign 없이 ad_image 로만 들어가고
-- weight 는 전부 1 이라 균등 무작위가 된다. 유료 광고가 붙을 때 스키마를 다시 건드리지 않으려고 미리 만든다.

CREATE TABLE IF NOT EXISTS `ad_campaign` (
    `ad_campaign_id` binary(16) NOT NULL,
    `CREATED_AT` datetime(6) NOT NULL,
    `UPDATED_AT` datetime(6) NOT NULL,
    `DELETED_AT` datetime(6) DEFAULT NULL,
    `name` varchar(100) NOT NULL,
    -- 집행 예산(원). 소진 판정은 정산 기능이 생길 때 붙는다. 1차는 기록만 한다.
    `budget` bigint DEFAULT NULL,
    -- 노출 가중치. 값이 클수록 자주 뽑힌다. 1차는 전부 1 이라 균등하다.
    `weight` int NOT NULL DEFAULT 1,
    -- 게재 기간. 비어 있으면 기간 제한이 없다는 뜻이다.
    `active_from` datetime(6) DEFAULT NULL,
    `active_to` datetime(6) DEFAULT NULL,
    PRIMARY KEY (`ad_campaign_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 붙일 수 있는 전단지 이미지 카탈로그.
--
-- image_id 는 asset 을 가리킨다. 시드가 넣은 서비스 공용 이미지라 uploader 가 없다.
-- 이미지 파일 자체와 URL 은 asset 이 이미 관리하므로 여기에 URL 을 복제하지 않는다.
--
-- active 는 카탈로그에서 빼는 스위치다. 행을 지우면 그 이미지로 이미 붙어 있는 door_ad 의
-- 외래 키가 끊겨 조회가 통째로 깨진다. 내리는 것과 지우는 것은 다르다.
CREATE TABLE IF NOT EXISTS `ad_image` (
    `ad_image_id` binary(16) NOT NULL,
    `CREATED_AT` datetime(6) NOT NULL,
    `UPDATED_AT` datetime(6) NOT NULL,
    `DELETED_AT` datetime(6) DEFAULT NULL,
    `ad_campaign_id` binary(16) DEFAULT NULL,
    `image_id` binary(16) NOT NULL,
    -- 전단지를 눌렀을 때 열 링크. 테스트용 이미지는 비어 있을 수 있다.
    `link_url` varchar(500) DEFAULT NULL,
    `weight` int NOT NULL DEFAULT 1,
    `active` tinyint(1) NOT NULL DEFAULT 1,
    PRIMARY KEY (`ad_image_id`),
    KEY `idx_ad_image_active` (`active`),
    CONSTRAINT `fk_ad_image_campaign` FOREIGN KEY (`ad_campaign_id`) REFERENCES `ad_campaign` (`ad_campaign_id`),
    CONSTRAINT `fk_ad_image_asset` FOREIGN KEY (`image_id`) REFERENCES `asset` (`asset_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 문에 붙은 전단지 한 장.
--
-- 삭제는 hard delete 를 쓰지 않는다. 행이 사라지면 「누가 언제 지웠는지」가 함께 사라져
-- 보상형 광고 정산과 통계의 근거가 없어진다. status 로 목록에서 빼고 행은 남긴다.
-- 부착 배치도 「마지막으로 붙인 시각」을 지워진 행까지 포함해 읽으므로 행이 남아야 주기가 어긋나지 않는다.
-- DELETED_AT 은 BasicTime 이 공통으로 매핑하는 컬럼이라 여기서는 실제 삭제 시각으로 쓴다.
--
-- door_owner_user_id 는 door_id 로 따라갈 수 있는 값이지만 그대로 적어 둔다.
-- 요청서가 삭제 이력에 「삭제 실행자와 문 주인」을 함께 남기라고 했고,
-- 이력은 그 시점의 사실이어야 해서 나중에 문 주인이 바뀌어도 흔들리면 안 된다.
--
-- dx / dy 는 문 영역 기준 상대 좌표(0.0~1.0, 좌상단 원점)이며 전단지 좌상단 모서리를 가리킨다.
-- 한 번 정해지면 삭제될 때까지 바뀌지 않는다. 1차에 위치 수정 API 는 없다.
CREATE TABLE IF NOT EXISTS `door_ad` (
    `door_ad_id` binary(16) NOT NULL,
    `CREATED_AT` datetime(6) NOT NULL,
    `UPDATED_AT` datetime(6) NOT NULL,
    `DELETED_AT` datetime(6) DEFAULT NULL,
    `door_id` binary(16) NOT NULL,
    `door_owner_user_id` binary(16) NOT NULL,
    `ad_image_id` binary(16) NOT NULL,
    `dx` double NOT NULL,
    `dy` double NOT NULL,
    `attached_at` datetime(6) NOT NULL,
    `status` varchar(20) NOT NULL DEFAULT 'ACTIVE',
    `deleted_by_user_id` binary(16) DEFAULT NULL,
    -- 어느 화면에서 지웠는지(MY_DOOR / FEED). 클라이언트가 보내지 않으면 비어 있다.
    `delete_source` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`door_ad_id`),
    -- 문 조회(활성 전단지 목록)와 상한 15장 판정이 함께 타는 인덱스.
    KEY `idx_door_ad_door_status` (`door_id`,`status`),
    -- 배치가 「이 문에 마지막으로 붙인 시각」을 읽는 경로. 지워진 행도 포함해야 해서 status 를 넣지 않는다.
    KEY `idx_door_ad_door_attached` (`door_id`,`attached_at`),
    CONSTRAINT `fk_door_ad_door` FOREIGN KEY (`door_id`) REFERENCES `door` (`door_id`),
    CONSTRAINT `fk_door_ad_owner` FOREIGN KEY (`door_owner_user_id`) REFERENCES `users` (`id`),
    CONSTRAINT `fk_door_ad_image` FOREIGN KEY (`ad_image_id`) REFERENCES `ad_image` (`ad_image_id`),
    CONSTRAINT `fk_door_ad_deleted_by` FOREIGN KEY (`deleted_by_user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 기존 사용자의 미접속 시계를 배포 시점으로 맞춘다.
--
-- last_login_at 은 컬럼만 있고 지금까지 아무도 채우지 않아 전부 NULL 이다.
-- 이 값을 가입일이나 수정일로 채우면, 오래전에 가입하고 접속하지 않은 계정이
-- 배포 직후 상한 15장을 한꺼번에 맞는다. 전단지는 「최근 접속하지 않았다」는 신호이지
-- 「예전에 가입했다」는 신호가 아니다.
--
-- NULL 인 채로 두는 선택지도 있지만, 그러면 부착 배치가 영영 건너뛰는 계정이 남는다.
-- 배포 시각을 기준점으로 주면 모두가 여기서부터 12시간을 새로 센다.
UPDATE `users` SET `last_login_at` = NOW(6) WHERE `last_login_at` IS NULL;
