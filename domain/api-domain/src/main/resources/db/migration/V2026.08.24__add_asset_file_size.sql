-- 1) asset 에 원본 바이트 수 추가.
--    사용자 저장 용량은 users.used_storage 카운터가 아니라 asset 합계로 산출한다.
--    카운터는 삭제 회수를 한 번만 놓쳐도 영구히 어긋나지만, 합계는 어긋날 여지가 없다.
--
--    소유자는 V2026.08.20 이 추가한 uploader_id 를 그대로 쓴다.
ALTER TABLE omnibus.asset
    ADD COLUMN `file_size` bigint DEFAULT NULL AFTER `uploader_id`;

-- 2) 사용자별 합계 조회 인덱스.
--    V2026.08.20 은 uploader_id 를 단건 비교에만 써서 인덱스를 두지 않았으나,
--    합계는 사용자별 전체 스캔이라 인덱스가 필요하다.
CREATE INDEX `idx_asset_uploader_id` ON omnibus.asset (`uploader_id`);

-- 백필하지 않는다.
-- 기존 asset 은 크기가 기록된 적이 없어 복원할 근거가 없다.
-- uploader_id 가 NULL 인 자산(시드된 STATIC_* 포함)은 합계에서 빠지고,
-- 사용량은 이 배포 이후 업로드분부터 쌓인다.
