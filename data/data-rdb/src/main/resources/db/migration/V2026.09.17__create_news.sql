-- 앱 내 알림함(inbox) 중 「소식」 탭 표 두 개 추가.
--
-- 운영 공지를 앱 배포 없이 올리기 위한 표다. content_type 이 상세 화면을 가른다 —
-- 짧은 공지는 앱이 직접 그리고(NATIVE, body), 이벤트 페이지처럼 레이아웃이 있는 것은
-- 웹뷰로 띄운다(WEBVIEW, link_url). 종류에 따라 둘 중 하나만 채운다.
--
-- 게시 여부는 published_at 하나로 판단한다. 상태 컬럼을 따로 두면 「게시됨인데 게시 시각이 없다」
-- 같은 조합이 생기고, 목록 정렬 기준(게시 시각)과 노출 기준(상태)이 갈라진다.
-- NULL 이면 초안, 미래면 아직 뜨지 않는다. 예약 게시가 덤으로 따라온다.
--
-- link_url 은 애플리케이션에서 http · https 스킴과 호스트를 요구한다(News.replaceContent).
-- 앱이 이 값을 그대로 웹뷰에 넘기므로 javascript: · intent: · file: 을 허용하면 소식 한 건으로
-- 웹뷰 안에서 스크립트를 돌리거나 단말의 다른 화면과 로컬 파일을 열 수 있다.
--
--
-- news_reads 는 「이 사람이 이 소식을 읽었다 / 치웠다」를 담는다.
--
-- 소식은 모두에게 같은 한 건이지만 읽음은 사람마다 다르다. 행이 없으면 「아직 안 읽음」이라,
-- 게시할 때 사용자 수만큼 행을 미리 깔지 않아도 되고 나중에 가입한 사람도 규칙이 같다.
--
-- 키를 (news_id, user_id) 복합으로 두고 대리 키를 두지 않는다. 일괄 읽음이 「아직 없는 행을 한
-- 문장으로 채우는」 INSERT ... SELECT 인데, 대리 키가 있으면 그 문장 안에서 UUID 를 만들어야 하고
-- 그 함수가 MySQL(UUID_TO_BIN(UUID()))과 테스트가 쓰는 H2(RANDOM_UUID())에서 다르다.
-- 키가 자연 키면 만들 값이 없어 같은 문장이 양쪽에서 선다. 유니크 키가 연타·재시도의 경합도 함께 막는다.
--
-- 감사 컬럼(CREATED_AT/UPDATED_AT)을 두지 않는다. 이 표에 쓰는 경로는 모두 네이티브 문장이라
-- 감사 리스너를 타지 않고, 시각은 read_at · dismissed_at 이 이미 들고 있다.
--
-- 소식을 지우면 읽음 기록도 함께 지운다(ON DELETE CASCADE). 남겨 둘 이유가 없는 파생 데이터다.
-- 게시 내림(unpublish)은 삭제가 아니므로 이 경로를 타지 않는다 — 다시 올렸을 때 이미 본 사람에게
-- 새 소식이 되지 않아야 한다.
CREATE TABLE IF NOT EXISTS `news` (
    `news_id` binary(16) NOT NULL,
    `CREATED_AT` datetime(6) NOT NULL,
    `UPDATED_AT` datetime(6) NOT NULL,
    `DELETED_AT` datetime(6) DEFAULT NULL,
    `title` varchar(100) NOT NULL,
    `content_type` varchar(20) NOT NULL,
    `body` text,
    `link_url` varchar(2048) DEFAULT NULL,
    `published_at` datetime(6) DEFAULT NULL,
    PRIMARY KEY (`news_id`),
    -- 사용자 목록·미읽음 수가 모두 「게시된 것을 최근 순으로」라 이 하나로 덮인다.
    KEY `idx_news_published` (`published_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `news_reads` (
    `news_id` binary(16) NOT NULL,
    `user_id` binary(16) NOT NULL,
    `read_at` datetime(6) DEFAULT NULL,
    `dismissed_at` datetime(6) DEFAULT NULL,
    PRIMARY KEY (`news_id`,`user_id`),
    -- 미읽음 수는 사용자 한 명의 기록만 훑는다.
    KEY `idx_news_reads_user` (`user_id`),
    CONSTRAINT `fk_news_reads_news` FOREIGN KEY (`news_id`) REFERENCES `news` (`news_id`) ON DELETE CASCADE,
    CONSTRAINT `fk_news_reads_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
