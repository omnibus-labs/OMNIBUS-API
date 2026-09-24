package umonaz.omnibus.news.projection;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;
import umonaz.omnibus.news.rdb.constant.NewsContentType;
import umonaz.omnibus.news.rdb.entity.News;

/**
 * 소식 목록에 뜨는 한 줄.
 *
 * <p>본문과 링크는 싣지 않는다. 목록은 제목과 시각만 그리고, WEBVIEW 소식의 링크를 목록에 미리 내려 주면
 * 상세를 열지 않은 사용자에게까지 주소가 나간다.
 *
 * <p>읽음은 {@link #readAt} 하나로 담고 {@link #read()} 로 읽는다. 조회가 왼쪽 조인이라 읽은 기록이 없으면
 * 값이 비는데, 그 자리를 질의에서 참·거짓으로 접으면 DB 마다 다른 불리언 표현에 기대게 된다.
 *
 * @param newsId 소식 id. 상세·읽음·삭제 API 의 경로 값이다
 * @param title 제목
 * @param contentType 상세를 앱이 그릴지 웹뷰로 띄울지
 * @param publishedAt 게시 시각. 목록 정렬 기준이다
 * @param readAt 이 사용자가 읽은 시각. 아직 읽지 않았으면 없다
 */
public record NewsSummary(
        UUID newsId, String title, NewsContentType contentType, LocalDateTime publishedAt, LocalDateTime readAt) {

    public boolean read() {
        return Objects.nonNull(readAt);
    }

    /** 운영자 목록용. 초안까지 보는 화면이라 읽음 개념이 없다. */
    public static NewsSummary of(final News news) {
        return new NewsSummary(news.getId(), news.getTitle(), news.getContentType(), news.getPublishedAt(), null);
    }
}
