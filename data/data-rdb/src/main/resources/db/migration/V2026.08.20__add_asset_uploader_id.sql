-- LSH
-- 1) asset 에 업로더 식별자 추가.
--    프로필 이미지 변경(PATCH /api/users/me) 에서 "본인이 올린 에셋인가" 를 검증해야 하는데,
--    지금까지 asset 은 소유자 개념이 없는 서비스 공용 리소스(AssetType.SERVICE) 만 담고 있어 판별할 근거가 없었다.
--    소유자를 모르면 남이 올린 에셋 ID 를 자기 프로필에 연결할 수 있다.
--
--    users 와 FK 로 묶지 않는다. user_consent_history 와 같은 이유로,
--    탈퇴(UserJpaDeleter) 의 삭제 순서에 제약을 만들지 않기 위함이다. 비교는 애플리케이션에서 한다.
--
--    기존 행은 소유자가 없으므로 NULL 을 허용한다.
--    NULL 은 "공용 에셋 = 개인 프로필로 연결 불가" 로 해석한다(EditMyProfileUseCase).
--
--    인덱스는 만들지 않는다. 조회는 항상 asset_id PK 단건이고 uploader_id 는 비교에만 쓰인다.
ALTER TABLE omnibus.asset
    ADD COLUMN `uploader_id` binary(16) DEFAULT NULL AFTER `asset_type`;
