-- 이미지가 아닌 것으로 확인된 사용자 업로드 자산을 회수한다.
--
-- 업로드 관문이 요청 헤더의 Content-Type 을 그대로 믿고 저장하던 동안, 조회 응답은 그 값을 헤더로 되돌려
-- 보냈다. text/html 을 적어 올린 파일이 서비스 도메인에서 문서로 렌더링될 수 있었다는 뜻이다.
-- 관문은 코드에서 닫았고 조회 경로에도 방어를 넣었지만, 그 사이에 들어온 행은 DB 에 남아 있다.
--
-- 행을 지우지 않고 deleted_at 만 채운다. asset 의 기존 삭제 방식과 같다. 이 표시 하나로 사용 용량 합계와
-- 조회 대상에서 함께 빠지고, 실제 파일 삭제는 기존 회수 워커가 맡는다. 무엇을 지우려 했는지가 남아야
-- S3 삭제가 실패했을 때 되짚을 수 있다.
--
-- 대상을 두 조건으로 좁힌다.
--
--  1. content_type IS NOT NULL — NULL 은 「이미지가 아니다」가 아니라 「모른다」다. 컬럼이 채워지기 전에
--     올라온 행이 여기 걸리는데, 이것까지 회수하면 멀쩡한 프로필 이미지와 꾸미기 자산이 함께 사라진다.
--     NULL 행은 조회 경로의 Asset.isImage() 가 이미 막고 있어 렌더링되지 않으므로, 되돌릴 수 없는 UPDATE
--     대신 되돌릴 수 있는 거절로 처리한다.
--  2. uploader_id IS NOT NULL — 시드로 넣은 서비스 공용 자산은 업로더가 없다. 시더는 확장자로 MIME 을
--     정하고 이미지가 아닌 파일은 애초에 올리지 않으므로 이 조건에 걸릴 일이 없지만, 사용자 입력이
--     아닌 행을 데이터 정리에서 제외해 두는 편이 안전하다.

UPDATE omnibus.asset
SET deleted_at = CURRENT_TIMESTAMP
WHERE deleted_at IS NULL
  AND uploader_id IS NOT NULL
  AND content_type IS NOT NULL
  AND content_type NOT LIKE 'image/%';
