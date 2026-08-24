-- 1) 자산 소유자 / 원본 바이트 수 컬럼 추가.
--    저장 용량은 users.used_storage 카운터가 아니라 asset 합계로 산출한다.
--    카운터는 삭제 누락 한 번이면 영구히 어긋나지만, 합계는 어긋날 여지가 없다.
--    users 와 FK 로 묶지 않는다. 탈퇴(UserJpaDeleter) 의 삭제 순서에 제약을 만들지 않기 위함이다.
ALTER TABLE omnibus.asset
    ADD COLUMN `owner_id`  binary(16) DEFAULT NULL,
    ADD COLUMN `file_size` bigint     DEFAULT NULL;

-- 2) 사용자별 합계 조회 인덱스.
CREATE INDEX `idx_asset_owner_id` ON omnibus.asset (`owner_id`);

-- 백필하지 않는다.
-- 기존 asset 은 업로더도 크기도 기록된 적이 없어 복원할 근거가 없다.
-- owner_id 가 NULL 인 자산(시드된 STATIC_* 포함)은 합계에서 빠지고,
-- 사용량은 이 배포 이후 업로드분부터 쌓인다.
